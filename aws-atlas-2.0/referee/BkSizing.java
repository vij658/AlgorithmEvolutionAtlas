// V1 · 2026-12-22 23:54 CST
/*
 * B-sizing referee (layer 1). Standard library only, fixed seeds, no clock, no files, no network.
 *
 * What the page says: a day's total spread evenly over its seconds is the average rate; the peak rate is that average
 * times a peak factor; the requests inside the system are the rate times the time each one takes; a year of storage
 * is events a day times bytes each times 365; the inputs are guesses and may be out by a factor of two. With ten
 * million users doing twenty things each, the average is 2,314.8 a second (DR-001), a launch day at ten times that is
 * 23,148, and one machine serving 500 turns that into 47 machines where the average alone suggests 5. Fact F719 is the
 * vendor's rule that capacity units are billed after each item is rounded up to the next unit.
 *
 * Model, in four independent pieces:
 *   A. Exact integer arithmetic on the page's inputs, with machines counted one at a time against the closed ceiling.
 *   B. A seeded log: 399,900 users whose action counts cycle through 5 to 35 (mean exactly 20), each action placed in
 *      a second of the day by a day shape of 24 hourly weights (sum 154, largest 16 in hours 19 and 20), kept in
 *      per-second, per-minute and per-hour buckets.
 *   C. A tick run: Poisson arrivals at the page's rate in 1 ms ticks, each request staying a fixed number of ticks;
 *      the requests in flight are counted two ways (a window sum and a ledger of departures).
 *   D. A year of days of two kinds, tallied day by day, and item sizes rounded up to billing units.
 *
 * Checks (every number was derived before the first run, by hand or by a separate Python program; none was widened):
 *  1. 200,000,000 actions a day over 86,400 s is 2,314 and 70,400 left over, 2,314.814815 in millionths (DR-001's
 *     printed value), 2,314.8 and 2,314.81 rounded; ten times is 23,148 (nearest); machines at 500 each: 47 for the launch day and 5 for the average,
 *     counted one at a time and as a ceiling for factors 1 to 30 at capacities 100, 250, 500 and 1,000; 5 machines
 *     carry 108 thousandths of the launch-day peak; requests in flight at 0.2 s are 463; a factor-of-two error on the
 *     launch day leaves 93 machines or 24, neither 1 nor 100.
 *  2. The log: events = 399,900 x 20 = 7,998,000 and the per-second buckets add up to them; every minute and hour bucket
 *     equals the sum of its seconds; each of 24 hours holds events x weight / 154 within 6 binomial standard deviations
 *     (hour 19: 830,961 and 862.9); the average is 92.569 a second, the peak factor of the shape is 24 x 16 / 154 =
 *     192 / 77 = 2.4935, so a second in a busiest hour expects 230.82 events; the busiest second of the log is at
 *     least 230.82 and at most 230.82 + 6 x sqrt(230.82) = 321.98 (a luck failure of the upper bound has probability
 *     6.1e-5; of the lower 0.4959 to the 7,200); the busiest minute times 60 is at least the busiest hour, the busiest
 *     second times 60 at least the busiest minute, and the busiest hour holds more than a tenth of the day (a flat
 *     day gives one twenty-fourth; the shape gives 16 / 154 = 10.39 percent).
 *  3. Requests in flight for service times of 100, 200 and 400 ticks (mean 231.48, 462.96, 925.93): the mean of the
 *     draws is within 6 standard errors of the rate per tick (0.0371); the window sum and the ledger agree at every
 *     measured tick; every measured tick lies within mean +- 6 sqrt(mean) (for 200 ticks: 333.86 to 592.06; the union
 *     bound on a luck failure over the three runs is 9.0e-4); the time average lies within 6 standard deviations of
 *     the mean, with the deviation 0.62096, 1.24157 and 2.48176 from the exact overlap of the windows (derived apart);
 *     the broken rule, rate times twice the service time, is refused by the same band (372 deviations away).
 *  4. Storage: 100 busy days of 1,000 events of 100 bytes and 265 quiet days of 100 events of 1,000 bytes tally to
 *     36,500,000 bytes over 126,500 events; averaging the two columns separately instead of weighting by events
 *     gives 2.611 times the true total (2,611 thousandths).
 *  5. Units (the unit sizes and the half price of an eventually consistent read are the vendor's; code cannot decide
 *     them, so only rounding up is played): counting units one by one equals the ceiling for sizes 1 to 3u + 1 at
 *     u = 1,000, 1,024, 4,000 and 4,096; an item of 1 byte, of u, u + 1, 2u and 2u + 1 costs 1, 1, 2, 2 and 3 units; for
 *     100,000 seeded sizes the units billed times u are at least the bytes and fewer than bytes plus one unit per
 *     item; over items longer than one unit the worst under-count of bytes-over-unit sizing is 1,998 thousandths
 *     (2u / (u + 1) at u = 1,024).
 */
import java.util.Random;

public class BkSizing {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-sizing " + why);
            System.exit(1);
        }
    }

    static void eq(String what, long got, long want) {
        need(got == want, what + ": got " + got + ", want " + want);
    }

    static void near(String what, double got, double want, double tol) {
        need(Math.abs(got - want) <= tol, what + ": got " + got + ", want " + want + " within " + tol);
    }

    static void note(String s) {
        notes.append(s).append('\n');
    }

    static final long DAY = 86400;

    // ---------- piece A: the page's arithmetic ----------
    static long machinesOneByOne(long rateNum, long rateDen, long perMachine) {
        long k = 0;
        while (k * perMachine * rateDen < rateNum) k++;
        return k;
    }

    static long machinesCeiling(long rateNum, long rateDen, long perMachine) {
        long cap = perMachine * rateDen;
        return (rateNum + cap - 1) / cap;
    }

    static void partPage() {
        final long total = 10_000_000L * 20;
        eq("1a whole requests a second", total / DAY, 2314);
        eq("1b left over, in requests a day", total % DAY, 70400);
        eq("1c millionths of a request a second (DR-001 prints 2,314.814815)", (2 * total * 1_000_000L + DAY) / (2 * DAY), 2_314_814_815L);
        eq("1e tenths (the page prints 2,314.8)", (2 * total * 10 + DAY) / (2 * DAY), 23148);
        eq("1f hundredths (the page prints 2,314.81)", (2 * total * 100 + DAY) / (2 * DAY), 231481);
        final long launch = total * 10;
        eq("1g launch day, nearest whole request a second", (2 * launch + DAY) / (2 * DAY), 23148);
        eq("1h machines for the launch day at 500 each", machinesOneByOne(launch, DAY, 500), 47);
        eq("1i machines for the average at 500 each", machinesOneByOne(total, DAY, 500), 5);
        long off = 0;
        long[] caps = {100, 250, 500, 1000};
        for (int f = 1; f <= 30; f++)
            for (long c : caps)
                if (machinesOneByOne(total * f, DAY, c) != machinesCeiling(total * f, DAY, c)) off++;
        eq("1j factors and capacities where counting one by one differs from the ceiling", off, 0);
        eq("1k thousandths of the launch-day peak that 5 machines carry", 5L * 500 * DAY * 1000 / launch, 108);
        long flightNum = total * 2, flightDen = DAY * 10;
        eq("1l requests in flight at 0.2 s, nearest whole", (2 * flightNum + flightDen) / (2 * flightDen), 463);
        eq("1m machines if the launch day is twice as big as thought", machinesOneByOne(launch * 2, DAY, 500), 93);
        eq("1n machines if the launch day is half as big as thought", machinesOneByOne(launch, DAY * 2, 500), 24);
        note("page: 2,314.8 a second on average, 23,148 at ten times, " + machinesOneByOne(launch, DAY, 500) + " machines against "
                + machinesOneByOne(total, DAY, 500) + " (5 carry 10.8 percent of the peak), 463 in flight at 0.2 s; a factor of two either way leaves 24 to 93 machines");
    }

    // ---------- piece B: the seeded log ----------
    static void partLog() {
        final int users = 399_900;
        final int[] w = {1, 1, 1, 1, 1, 2, 4, 6, 8, 8, 7, 7, 6, 6, 6, 7, 8, 9, 12, 16, 16, 12, 6, 3};
        int wsum = 0, maxW = 0;
        for (int x : w) {
            wsum += x;
            maxW = Math.max(maxW, x);
        }
        int[] hourOf = new int[wsum];
        int fill = 0;
        for (int h = 0; h < 24; h++) for (int k = 0; k < w[h]; k++) hourOf[fill++] = h;
        Random rnd = new Random(20261222L);
        int[] bySecond = new int[86400], byMinute = new int[1440], byHour = new int[24];
        long events = 0;
        for (int u = 0; u < users; u++) {
            int actions = 5 + (u * 7) % 31;
            for (int k = 0; k < actions; k++) {
                int t = hourOf[rnd.nextInt(wsum)] * 3600 + rnd.nextInt(3600);
                bySecond[t]++;
                byMinute[t / 60]++;
                byHour[t / 3600]++;
                events++;
            }
        }
        eq("2a events logged against users x 20", events, 20L * users);
        long sum = 0;
        for (int c : bySecond) sum += c;
        eq("2b the per-second buckets add up to every event", sum, events);
        long off = 0;
        for (int m = 0; m < 1440; m++) {
            int s = 0;
            for (int k = 0; k < 60; k++) s += bySecond[m * 60 + k];
            if (s != byMinute[m]) off++;
        }
        for (int h = 0; h < 24; h++) {
            int s = 0;
            for (int k = 0; k < 3600; k++) s += bySecond[h * 3600 + k];
            if (s != byHour[h]) off++;
        }
        eq("2c minute and hour buckets that differ from the sum of their seconds", off, 0);
        long bad = 0;
        for (int h = 0; h < 24; h++) {
            double p = (double) w[h] / wsum, mean = events * p, sd = Math.sqrt(events * p * (1 - p));
            if (Math.abs(byHour[h] - mean) > 6 * sd) bad++;
        }
        eq("2d hours whose count is over six standard deviations from the shape", bad, 0);
        double lambdaMax = (double) events * maxW / ((double) wsum * 3600);
        int busiest = 0, busiestMinute = 0, busiestHour = 0;
        for (int c : bySecond) busiest = Math.max(busiest, c);
        for (int c : byMinute) busiestMinute = Math.max(busiestMinute, c);
        for (int c : byHour) busiestHour = Math.max(busiestHour, c);
        need(busiest >= lambdaMax, "2e busiest second " + busiest + " is below the " + lambdaMax + " a busiest-hour second expects");
        need(busiest <= lambdaMax + 6 * Math.sqrt(lambdaMax), "2f busiest second " + busiest + " is above six deviations over " + lambdaMax);
        need((long) busiest * 60 >= busiestMinute, "2g a busiest minute holds more than 60 busiest seconds");
        need((long) busiestMinute * 60 >= busiestHour, "2h a busiest hour holds more than 60 busiest minutes");
        need(10L * busiestHour > events, "2i the busiest hour carries no more than a tenth of the day");
        double avg = (double) events / DAY;
        note("log: " + events + " events, average " + String.format("%.3f", avg) + " a second; peak factor of the shape " + String.format("%.4f", 24.0 * maxW / wsum)
                + " so a busiest-hour second expects " + String.format("%.2f", lambdaMax) + "; busiest second " + busiest + " ("
                + String.format("%.2f", busiest / avg) + " times the average); busiest minute " + busiestMinute + ", hour " + busiestHour
                + " (" + String.format("%.2f", 100.0 * busiestHour / events) + " percent of the day); the busiest second stands "
                + String.format("%.1f", (busiest - avg) / Math.sqrt(avg)) + " standard deviations of a flat day over the average");
    }

    // ---------- piece C: requests in flight ----------
    static int poisson(Random rnd, double r, double p0) {
        double u = rnd.nextDouble(), p = p0, cdf = p0;
        int k = 0;
        while (u > cdf && k < 100) {
            k++;
            p *= r / k;
            cdf += p;
        }
        return k;
    }

    static void partFlight() {
        final int ticks = 60000, maxHold = 400;
        final double r = 200_000_000.0 / DAY / 1000.0;
        final int draws = ticks + maxHold - 1, lowX = maxHold - 1, highX = draws - 1;
        Random rnd = new Random(20261223L);
        double p0 = StrictMath.exp(-r);
        int[] n = new int[draws];
        long sumN = 0;
        for (int i = 0; i < draws; i++) {
            n[i] = poisson(rnd, r, p0);
            sumN += n[i];
        }
        near("3a mean arrivals a tick against the rate", (double) sumN / draws, r, 6 * Math.sqrt(r / draws));
        int[] holds = {100, 200, 400};
        double[] sigmaApart = {0.6209574509, 1.2415696685, 2.4817578792};
        long modelsDiffer = 0, outOfBand = 0, averageOut = 0;
        double avg200 = 0, sigma200 = 0;
        StringBuilder line = new StringBuilder("in flight (mean, run average, sigma of the average):");
        for (int hi = 0; hi < holds.length; hi++) {
            int h = holds[hi];
            long[] dep = new long[draws + h + 1];
            long cur = 0, area = 0;
            double lam = r * h, band = 6 * Math.sqrt(lam);
            for (int x = 0; x < draws; x++) {
                cur += n[x] - dep[x];
                dep[x + h] += n[x];
                if (x >= lowX) {
                    long win = 0;
                    for (int j = 0; j < h; j++) win += n[x - j];
                    if (win != cur) modelsDiffer++;
                    if (Math.abs(win - lam) > band) outOfBand++;
                    area += win;
                }
            }
            double avg = (double) area / ticks, sumC2 = 0;
            for (int i = 0; i < draws; i++) {
                long c = Math.min(highX, i + h - 1) - Math.max(lowX, i) + 1;
                if (c > 0) sumC2 += (double) c * c;
            }
            double sigma = Math.sqrt(r * sumC2) / ticks;
            near("3d sigma of the time average for " + h + " ticks (derived apart)", sigma, sigmaApart[hi], 1e-6);
            if (Math.abs(avg - lam) > 6 * sigma) averageOut++;
            if (h == 200) {
                avg200 = avg;
                sigma200 = sigma;
            }
            line.append(String.format(" [%d ticks: %.2f, %.2f, %.3f]", h, lam, avg, sigma));
        }
        eq("3b measured ticks where the window sum and the ledger differ", modelsDiffer, 0);
        eq("3c measured ticks outside mean +- 6 sqrt(mean)", outOfBand, 0);
        eq("3e runs whose time average is over six deviations from rate x time", averageOut, 0);
        need(Math.abs(avg200 - 2 * r * 200) > 6 * sigma200, "3f the band does not refuse rate x twice the service time");
        note(line.toString());
    }

    // ---------- piece D: a year of storage, and billing units ----------
    static void partStored() {
        long tally = 0, events = 0, sumEach = 0;
        for (int day = 0; day < 365; day++) {
            boolean busy = day < 100;
            long ev = busy ? 1000 : 100, each = busy ? 100 : 1000;
            tally += ev * each;
            events += ev;
            sumEach += each;
        }
        eq("4a bytes stored in the year, tallied day by day", tally, 36_500_000L);
        eq("4b events in the year", events, 126_500L);
        long shortcut = events * sumEach * 1000 / (365 * tally);
        eq("4c averaging each column on its own, in thousandths of the true total", shortcut, 2611);
        note("storage: the year tallies to " + tally + " bytes over " + events + " events; mean events a day times the plain mean of the daily bytes each gives "
                + String.format("%.3f", shortcut / 1000.0) + " times that");
    }

    static long unitsOneByOne(long size, long unit) {
        long b = 0;
        for (long left = size; left > 0; left -= unit) b++;
        return b;
    }

    static long unitsCeiling(long size, long unit) {
        return (size + unit - 1) / unit;
    }

    static void partUnits() {
        long[] units = {1000, 1024, 4000, 4096};
        long differ = 0, anchorsOff = 0;
        for (long u : units) {
            for (long s = 1; s <= 3 * u + 1; s++) if (unitsOneByOne(s, u) != unitsCeiling(s, u)) differ++;
            long[] at = {1, u, u + 1, 2 * u, 2 * u + 1};
            long[] want = {1, 1, 2, 2, 3};
            for (int i = 0; i < 5; i++) if (unitsOneByOne(at[i], u) != want[i]) anchorsOff++;
        }
        eq("5a sizes where counting units one by one differs from the ceiling", differ, 0);
        eq("5b boundary sizes that cost the wrong number of units", anchorsOff, 0);
        final int count = 100_000;
        final long u = 1024;
        Random rnd = new Random(20261224L);
        long billed = 0, bytes = 0;
        for (int i = 0; i < count; i++) {
            long s = 1 + rnd.nextInt(20000);
            bytes += s;
            billed += unitsOneByOne(s, u);
        }
        need(billed * u >= bytes, "5c units billed fall short of bytes over unit");
        need((billed - count) * u < bytes, "5d rounding adds a whole unit or more to some item");
        long worst = 0;
        for (long s = u + 1; s <= 40 * u; s++) worst = Math.max(worst, unitsOneByOne(s, u) * u * 1000 / s);
        eq("5e worst under-count for items over one unit, in thousandths", worst, 1998);
        note("units: seeded sizes bill " + billed + " units for " + bytes + " bytes (" + String.format("%.3f", (double) bytes / u) + " by plain division); an item of u + 1 bytes costs "
                + String.format("%.3f", worst / 1000.0) + " times what the division says; a 1-byte item costs " + u + " times");
    }

    public static void main(String[] args) {
        partPage();
        partLog();
        partFlight();
        partStored();
        partUnits();
        System.out.println("OK B-sizing checks=" + checks);
        if (args.length > 0 && args[0].equals("show")) System.out.print(notes);
    }
}
