// V1 · 2026-12-22 12:04 CST
import java.time.*;
import java.time.zone.*;
import java.util.*;

/**
 * Referee for B-delayed-work: work is stored with its due time, a scheduler finds what is due and hands it to a queue, workers do it.
 * The page says: a million timers all due at one instant against workers that take 2,000 a second need 500 s, and spread over 10
 * minutes they come at 1,667 a second and fit; a timer fires after the scheduler's scan interval plus the wait in the queue; and on
 * the night the clocks go forward 02:30 never happens, on the night they go back 01:30 happens twice.
 *
 * Models. (1) Ticks of one second: workers take C = 2,000 items a tick, the oldest due item first; item i of N = 1,000,000 is due in
 * tick floor(i w / N), so w is the number of ticks the due times are spread over; an item served in tick s and due in tick d is s - d
 * ticks late. (2) A scheduler wakes every S seconds and hands every item due since its last wake to the queue in one go; the queue is
 * served at mu = 2,000 items a second, one after the other; the items are due evenly over T = 600 s, so lambda = N / T = 1,666.67 a
 * second and rho = lambda / mu = 5/6. An item is late by (the time it finishes) - (its due time). (3) java.time with the zone rules
 * of America/Chicago for 2026.
 *
 * Worked out by hand before any run:
 *  1. All due in one tick (w = 1): item i is served in tick floor(i / 2000), ticks 0 to 499, so the work ends after 1,000,000 / 2,000
 *     = 500 ticks; the lateness of an item is its tick, mean (0 + 1 + ... + 499) / 500 = 124,750 / 500 = 249.5, largest 499; the
 *     backlog after tick 0 is 1,000,000 - 2,000 = 998,000.
 *  2. Spread over w ticks with w < 500: the arrivals per tick N / w exceed 2,000, the backlog never empties before the last arrival,
 *     so ticks 0 to 499 all run at full speed and the last item (due in tick w - 1) is served in tick 499: lateness 499 - (w - 1) =
 *     500 - w; the backlog peaks after tick w - 1 at N - 2,000 w. For w >= 500 nothing waits. So the work ends at max(w, 500) ticks
 *     and the largest lateness is max(0, 500 - w): w = 10: 490; 100: 400; 300: 200; 480: 20; 499: 1; 500, 600, 1,000: 0. With peaks
 *     980,000; 800,000; 400,000; 40,000; 2,000; 0.
 *  3. Spread over 600 ticks: due in tick t are ceil(N (t + 1) / 600) - ceil(N t / 600) items, the pattern 1,667, 1,667, 1,666 (5,000
 *     in every three ticks), so 400 ticks of 1,667 and 200 of 1,666, in all 666,800 + 333,200 = 1,000,000. Each tick the workers
 *     clear it, nothing waits, the work ends at 600. The load is 1,666.67 / 2,000 = 5/6; 333 a second to spare. Put the due times
 *     at random over the 600 ticks instead of evenly: an average of 1,666.67 with a spread of sqrt(1,666.67) = 40.8, so 2,000 is
 *     8.2 spreads above, nothing waits (and the busiest tick stays under 2,000). Random over w = 400: 2,500 a tick, the backlog
 *     never empties, the last item is served in tick 499 and it is due in tick 399 (some item is due in it): exactly 100 late.
 *  4. The scan. Items are due at x = (q + 0.5) / lambda after the start of a batch's interval (q = 0, 1, ...), the batch holds
 *     m = lambda S items, and all of them are handed over at the end of the interval; item q (the oldest first) finishes (q + 1) / mu
 *     after that. Its lateness is S - (q + 0.5) / lambda + (q + 1) / mu. S = 60: m = 100,000; mean = S - (m / 2) / lambda +
 *     (m + 1) / (2 mu) = 60 - 30 + 25.00025 = 55.00025 (the formula (1 + rho) S / 2 = 55 plus a bit); largest (q = 0) = 60 -
 *     0.0003 + 0.0005 = 60.0002; smallest (q = m - 1) = 60 - 59.9997 + 50 = 50.0003. Every timer is between rho S = 50 and S = 60
 *     seconds late: a burst of m items takes m / mu = 50 s to clear. S = 30: m = 50,000, mean 15 + 12.50025 = 27.50025, largest
 *     30.0002, smallest 25.0003: the mean is half. S = 1: the mean is 0.5 + 1,667.67 / 4,000 = 0.9169, the largest about 1.0005.
 *     The newest first: item q finishes (m - q) / mu after the hand-over: the mean is the same 55.00025, the largest (q = 0) is
 *     S - 0.0003 + m / mu = 109.9997 = (1 + rho) S, the smallest (q = m - 1) 60 - 59.9997 + 0.0005 = 0.0008. The same mean, a much
 *     worse worst case. Due times at random instead of evenly: the mean is the same 55 (the sizes of the batches add up to N, so only
 *     the average of u = (scan - due) varies, with a spread of S / sqrt(12 N) = 0.0173, so the bound is 6 x 0.0173 = 0.104); the
 *     largest and the smallest move by the spread of a batch size, sqrt(100,000 x 0.9) = 300 items, which is 0.15 s.
 *  5. The clock. America/Chicago goes forward at 02:00 on Sunday 8 March 2026 (to 03:00) and back at 02:00 on Sunday 1 November
 *     2026 (to 01:00). Local 02:30 on 8 March has no instant; local 01:30 on 1 November has two, 3,600 s apart; the days are 82,800
 *     s (8 March) and 90,000 s (1 November) long, the others 86,400. Of the 365 x 1,440 = 525,600 minutes of the local year 60
 *     never happen and 60 happen twice, so 525,480 happen once. A job at "02:30 every day" with the usual rule (a time that does
 *     not exist moves forward by the gap) fires 365 times, 364 gaps: 362 of 86,400 s, one of 82,800 s (from 03:30 on 8 March to
 *     02:30 on 9 March), one of 90,000 s (31 October to 1 November), and on 8 March it fires at 03:30 on the wall clock. A job fixed at
 *     08:30 in universal time (02:30 in winter) reads 03:30 on the wall clock from 8 March to 31 October: 238 days, and 02:30 on
 *     the other 127.
 */
public class BkDelayedWork {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-delayed-work " + why);
            System.exit(1);
        }
    }

    static boolean near(double got, double want, double within) { return Math.abs(got - want) <= within; }

    static long ceilDiv(long a, long b) { return (a + b - 1) / b; }

    /** Items due in each tick when n items are due evenly over w ticks: item i is due in tick floor(i w / n). */
    static long[] evenDue(long n, int w) {
        long[] due = new long[w];
        long before = 0;
        for (int t = 0; t < w; t++) {
            long upTo = ceilDiv(n * (t + 1), w);
            due[t] = upTo - before;
            before = upTo;
        }
        return due;
    }

    /**
     * Workers take cap items a tick, the oldest due first. Returns {ticks until the last item is done, largest lateness in ticks,
     * sum of the lateness in ticks, largest backlog after a tick, items served}.
     */
    static long[] drain(long[] dueIn, long cap) {
        long n = 0;
        for (long d : dueIn) n += d;
        int size = dueIn.length + (int) (n / cap) + 5;
        long[] due = Arrays.copyOf(dueIn, size);
        long[] left = due.clone();
        int oldest = 0;
        long served = 0, arrived = 0, sumLate = 0, maxLate = 0, peak = 0, finish = 0;
        for (int t = 0; t < size && served < n; t++) {
            arrived += due[t];
            long room = cap;
            while (room > 0 && oldest <= t) {
                if (left[oldest] == 0) { oldest++; continue; }
                long take = Math.min(room, left[oldest]);
                left[oldest] -= take;
                room -= take;
                served += take;
                long late = t - oldest;
                sumLate += take * late;
                if (late > maxLate) maxLate = late;
            }
            peak = Math.max(peak, arrived - served);
            if (served == n) finish = t + 1;
        }
        return new long[]{finish, maxLate, sumLate, peak, served};
    }

    /**
     * A scheduler wakes every s seconds, hands the items due since its last wake to a queue (oldest first, or newest first), and the
     * queue serves mu items a second. x is sorted. Returns {mean lateness, smallest, largest}.
     */
    static double[] lateness(double[] x, double s, double mu, boolean oldestFirst) {
        int n = x.length;
        double sum = 0, min = Double.MAX_VALUE, max = 0;
        int i = 0;
        while (i < n) {
            long k = (long) Math.floor(x[i] / s);
            int j = i;
            while (j < n && (long) Math.floor(x[j] / s) == k) j++;
            double scan = (k + 1) * s;
            int m = j - i;
            for (int q = 0; q < m; q++) {
                int pos = oldestFirst ? q : m - 1 - q;
                double late = scan + (pos + 1) / mu - x[i + q];
                sum += late;
                if (late < min) min = late;
                if (late > max) max = late;
            }
            i = j;
        }
        return new double[]{sum / n, min, max};
    }

    static int idx(LocalDateTime t, long startMinute) { return (int) (t.toEpochSecond(ZoneOffset.UTC) / 60 - startMinute); }

    public static void main(String[] args) {
        final long N = 1_000_000, C = 2_000;

        // 1. everything due at once
        long[] once = drain(evenDue(N, 1), C);
        need(once[0] == 500, "a million items due at once, 2,000 a second, should end after 500 s, but " + once[0]);
        need(once[1] == 499, "the last of them should be 499 ticks late, but " + once[1]);
        need(once[2] == 249_500_000L, "the lateness should add up to 249,500,000 ticks, but " + once[2]);
        need(once[3] == 998_000, "the backlog after the first tick should be 998,000, but " + once[3]);
        need(once[4] == N, "every item should be served, but " + once[4]);
        notes.append(String.format("all due at once: ends after %d s, mean %.1f ticks late, largest %d, backlog %,d%n",
                once[0], once[2] / (double) N, once[1], once[3]));

        // 2. spread over w ticks: the work ends at max(w, 500), the largest lateness is max(0, 500 - w), the backlog peaks at N - 2,000 w
        int[] ws = {1, 10, 100, 300, 480, 499, 500, 501, 600, 1000};
        boolean spreadOk = true;
        StringBuilder spread = new StringBuilder();
        for (int w : ws) {
            long[] r = drain(evenDue(N, w), C);
            long wantEnd = Math.max(w, 500), wantLate = Math.max(0, 500 - w), wantPeak = Math.max(0, N - C * w);
            if (r[0] != wantEnd || r[1] != wantLate || r[3] != wantPeak || r[4] != N) spreadOk = false;
            spread.append(String.format(" w=%d: ends %d, largest lateness %d, peak %,d;", w, r[0], r[1], r[3]));
        }
        need(spreadOk, "spread over w ticks: the end should be max(w, 500), the largest lateness max(0, 500 - w), the peak N - 2,000 w, but" + spread);
        notes.append("spread evenly over w ticks:").append(spread).append(String.format("%n"));

        // 3. spread over 10 minutes
        long[] ten = evenDue(N, 600);
        long c1667 = 0, c1666 = 0, sum = 0, max = 0;
        for (long d : ten) { sum += d; max = Math.max(max, d); if (d == 1667) c1667++; if (d == 1666) c1666++; }
        need(c1667 == 400 && c1666 == 200 && sum == N && max == 1667, "10 minutes: 400 ticks of 1,667 and 200 of 1,666, but " + c1667 + " and " + c1666 + " and the largest " + max);
        long[] tenRun = drain(ten, C);
        need(tenRun[1] == 0 && tenRun[3] == 0 && tenRun[0] == 600, "spread over 10 minutes nothing should wait and the work should end at 600, but late " + tenRun[1] + ", peak " + tenRun[3] + ", end " + tenRun[0]);
        double rho = (N / 600.0) / C;
        need(near(rho, 5.0 / 6.0, 1e-12) && near(C - N / 600.0, 333.33, 0.01), "the load should be 5/6 with 333 a second to spare, but " + rho);
        // the same with the due times drawn at random
        for (int w : new int[]{600, 400}) {
            Random r = new Random(1000 + w);
            long[] due = new long[w];
            for (int i = 0; i < N; i++) due[r.nextInt(w)]++;
            long busiest = 0;
            for (long d : due) busiest = Math.max(busiest, d);
            long[] run = drain(due, C);
            if (w == 600) {
                need(busiest < C && run[1] == 0 && run[3] == 0, "random over 600 ticks: the busiest tick (" + busiest + ") should stay under 2,000 and nothing should wait, but late " + run[1]);
            } else {
                need(run[1] == 100 && run[0] == 500, "random over 400 ticks: the last item should be exactly 100 ticks late and the work should end at 500, but late " + run[1] + ", end " + run[0]);
            }
            notes.append(String.format("random due times over %d ticks: busiest tick %,d, largest lateness %d ticks, end %d%n", w, busiest, run[1], run[0]));
        }

        // 4. the scan interval
        final double T = 600, mu = 2000, lambda = N / T;
        double[] reg = new double[(int) N];
        for (int i = 0; i < N; i++) reg[i] = (i + 0.5) / lambda;
        double[] s60 = lateness(reg, 60, mu, true), s30 = lateness(reg, 30, mu, true), s1 = lateness(reg, 1, mu, true);
        double[] s60new = lateness(reg, 60, mu, false);
        need(near(s60[0], 55.00025, 0.001), "scan every 60 s: mean lateness should be 55.00025, but " + s60[0]);
        need(near(s60[2], 60.0002, 0.001), "scan every 60 s: the largest lateness should be 60.0002, but " + s60[2]);
        need(near(s60[1], 50.0003, 0.001), "scan every 60 s: the smallest lateness should be 50.0003 (every timer is late), but " + s60[1]);
        need(near(s30[0], 27.50025, 0.001) && near(s30[2], 30.0002, 0.001) && near(s30[1], 25.0003, 0.001),
                "scan every 30 s: mean 27.50025, largest 30.0002, smallest 25.0003, but " + Arrays.toString(s30));
        need(near(s60[0] / s30[0], 2.0, 0.001), "halving the scan interval should halve the mean lateness, but the ratio is " + s60[0] / s30[0]);
        need(near(s1[0], 0.9169, 0.002) && s1[2] > 0.999 && s1[2] < 1.001, "scan every second: mean about 0.9169 and largest about 1.0005, but " + Arrays.toString(s1));
        need(near(s60new[0], 55.00025, 0.001), "newest first: the mean should not change (55.00025), but " + s60new[0]);
        need(near(s60new[2], 109.9997, 0.001), "newest first: the largest lateness should be (1 + rho) S = 109.9997, but " + s60new[2]);
        need(s60new[1] >= 0 && s60new[1] < 0.002, "newest first: the smallest should be 0.0008, but " + s60new[1]);
        notes.append(String.format("scan every 60 s, oldest first (regular stream): mean %.5f, smallest %.4f, largest %.4f; newest first: mean %.5f, smallest %.4f, largest %.4f%n",
                s60[0], s60[1], s60[2], s60new[0], s60new[1], s60new[2]));
        notes.append(String.format("scan every 30 s: mean %.5f, smallest %.4f, largest %.4f; every 1 s: mean %.5f, largest %.4f%n", s30[0], s30[1], s30[2], s1[0], s1[2]));

        // the same with random due times: the same mean within 6 x S / sqrt(12 N), the extremes within a batch-size spread
        Random rnd = new Random(77);
        double[] ran = new double[(int) N];
        for (int i = 0; i < N; i++) ran[i] = rnd.nextDouble() * T;
        Arrays.sort(ran);
        double[] r60 = lateness(ran, 60, mu, true), r60new = lateness(ran, 60, mu, false);
        double bound = 6 * 60 / Math.sqrt(12.0 * N) + 0.001;
        need(near(r60[0], 55.0, bound + 0.0005), "random due times, scan every 60 s: mean should be 55 within " + bound + ", but " + r60[0]);
        need(r60[2] > 59.99 && r60[2] < 60.01, "random due times: the largest lateness (oldest first) should be about 60, but " + r60[2]);
        need(r60[1] > 49.0 && r60[1] < 51.0, "random due times: the smallest lateness (oldest first) should be about 50, but " + r60[1]);
        need(near(r60new[0], 55.0, bound + 0.0005) && r60new[2] > 109.0 && r60new[2] < 111.0, "random due times, newest first: mean 55 and largest about 110, but " + Arrays.toString(r60new));
        notes.append(String.format("random due times, scan every 60 s: oldest first mean %.4f (bound %.3f), smallest %.3f, largest %.4f; newest first mean %.4f, largest %.3f%n",
                r60[0], bound, r60[1], r60[2], r60new[0], r60new[2]));

        // 5. the clock
        ZoneId chi = ZoneId.of("America/Chicago");
        ZoneRules rules = chi.getRules();
        LocalDateTime gapAt = LocalDateTime.of(2026, 3, 8, 2, 30), backAt = LocalDateTime.of(2026, 11, 1, 1, 30);
        ZoneOffsetTransition fwd = rules.getTransition(gapAt), back = rules.getTransition(backAt);
        need(rules.getValidOffsets(gapAt).isEmpty() && fwd != null && fwd.isGap() && fwd.getDuration().getSeconds() == 3600,
                "02:30 on 8 March 2026 should not exist (a gap of one hour)");
        List<ZoneOffset> two = rules.getValidOffsets(backAt);
        need(two.size() == 2 && back != null && back.isOverlap() && back.getDuration().getSeconds() == -3600,
                "01:30 on 1 November 2026 should happen twice (an overlap of one hour)");
        long first = backAt.toEpochSecond(two.get(0)), second = backAt.toEpochSecond(two.get(1));
        need(Math.abs(first - second) == 3600, "the two 01:30 should be 3,600 s apart, but " + Math.abs(first - second));
        long spring = Duration.between(LocalDate.of(2026, 3, 8).atStartOfDay(chi), LocalDate.of(2026, 3, 9).atStartOfDay(chi)).getSeconds();
        long autumn = Duration.between(LocalDate.of(2026, 11, 1).atStartOfDay(chi), LocalDate.of(2026, 11, 2).atStartOfDay(chi)).getSeconds();
        long plain = Duration.between(LocalDate.of(2026, 1, 15).atStartOfDay(chi), LocalDate.of(2026, 1, 16).atStartOfDay(chi)).getSeconds();
        need(spring == 82_800 && autumn == 90_000 && plain == 86_400, "days should be 82,800 s, 90,000 s and 86,400 s, but " + spring + ", " + autumn + ", " + plain);

        // every local minute of 2026, and every minute of the universal clock over the same year
        LocalDateTime start = LocalDateTime.of(2026, 1, 1, 0, 0);
        int minutes = 365 * 1440;
        long startMinute = start.toEpochSecond(ZoneOffset.UTC) / 60;
        int zero = 0, once1 = 0, twice = 0;
        LocalDateTime t = start;
        for (int i = 0; i < minutes; i++) {
            int c = rules.getValidOffsets(t).size();
            if (c == 0) zero++; else if (c == 2) twice++; else once1++;
            t = t.plusMinutes(1);
        }
        int[] seen = new int[minutes];
        long startSecond = start.toEpochSecond(ZoneOffset.ofHours(-6));
        for (int i = 0; i < minutes; i++) {
            long sec = startSecond + 60L * i;
            int off = rules.getOffset(Instant.ofEpochSecond(sec)).getTotalSeconds();
            seen[(int) ((sec + off) / 60 - startMinute)]++;
        }
        int seen0 = 0, seen1 = 0, seen2 = 0;
        for (int v : seen) { if (v == 0) seen0++; else if (v == 1) seen1++; else if (v == 2) seen2++; }
        need(zero == 60 && twice == 60 && once1 == 525_480, "local minutes of 2026: 60 never, 60 twice, 525,480 once, but " + zero + ", " + twice + ", " + once1);
        need(seen0 == 60 && seen2 == 60 && seen1 == 525_480, "universal minutes of 2026 read on the wall clock: 60 never, 60 twice, 525,480 once, but " + seen0 + ", " + seen2 + ", " + seen1);
        need(seen[idx(gapAt, startMinute)] == 0 && seen[idx(backAt, startMinute)] == 2 && seen[idx(LocalDateTime.of(2026, 3, 8, 3, 30), startMinute)] == 1
                && seen[idx(LocalDateTime.of(2026, 11, 1, 2, 30), startMinute)] == 1,
                "02:30 on 8 March should be read 0 times, 01:30 on 1 November twice, 03:30 on 8 March and 02:30 on 1 November once");

        // a job at 02:30 local every day, and a job fixed in universal time
        TreeMap<Long, Integer> gaps = new TreeMap<>();
        Instant prev = null, springRun = null;
        for (int d = 0; d < 365; d++) {
            LocalDate day = LocalDate.of(2026, 1, 1).plusDays(d);
            Instant at = ZonedDateTime.of(day, LocalTime.of(2, 30), chi).toInstant();
            if (prev != null) gaps.merge(at.getEpochSecond() - prev.getEpochSecond(), 1, Integer::sum);
            prev = at;
            if (day.equals(LocalDate.of(2026, 3, 8))) springRun = at;
        }
        need(gaps.equals(Map.of(86_400L, 362, 82_800L, 1, 90_000L, 1)), "02:30 local every day: 362 gaps of 86,400 s, one of 82,800 s, one of 90,000 s, but " + gaps);
        need(springRun != null && springRun.atZone(chi).toLocalTime().equals(LocalTime.of(3, 30)), "on 8 March the 02:30 job should fire at 03:30 on the wall clock");
        Instant base = Instant.parse("2026-01-01T08:30:00Z");
        int shifted = 0, same = 0;
        boolean fixedGaps = true;
        for (int d = 0; d < 365; d++) {
            Instant at = base.plusSeconds(86_400L * d);
            LocalTime lt = at.atZone(chi).toLocalTime();
            if (lt.equals(LocalTime.of(3, 30))) shifted++; else if (lt.equals(LocalTime.of(2, 30))) same++; else fixedGaps = false;
        }
        need(fixedGaps && shifted == 238 && same == 127, "a job fixed at 08:30 universal time should read 03:30 for 238 days and 02:30 for 127, but " + shifted + " and " + same);
        notes.append(String.format("clock: 8 March has %d s, 1 November %d s; local minutes of 2026 never %d, twice %d, once %d; 02:30 job gaps %s, fires at %s on 8 March; fixed universal job reads 03:30 on %d days%n",
                spring, autumn, zero, twice, once1, gaps, springRun.atZone(chi).toLocalTime(), shifted));

        System.out.println("OK B-delayed-work checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
