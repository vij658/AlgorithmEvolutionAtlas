// V1 · 2026-12-22 19:41 CST
import java.util.*;

/*
 * Referee for B-time-window: tumbling windows are fixed and do not overlap (60 s); sliding windows overlap (60 s long every 10 s), so each event falls in 60 / 10 = 6 windows and costs six updates, and 1,000 events a second is
 * 6,000 updates a second; the watermark is the stream's best guess of how far event time has got and a window closes when it passes the window's end plus the lateness allowance; an event later than that is dropped or corrected in
 * a separate step; waiting for stragglers delays every answer by the allowance, a short allowance drops more events, and windows need memory (DR-146: 1,000,000 keys x 6 windows x 100 bytes = 600 MB); it breaks when the event time
 * itself is wrong (a phone an hour out) or the watermark is read as a promise.
 * Model: events carry an event time and an arrival second and are processed in arrival order (ties by event time). The watermark is the latest event time processed so far; a tumbling window [60 w, 60 w + 60) is closed when the
 * watermark is at least its end plus the allowance, and an event for a closed window is dropped. Sliding windows start at every multiple of 10 from 0 and are 60 long.
 * Not run, and why: a real stream engine's watermark generators and its handling of late data; the claims here are the counts, the delay and the memory.
 * Bounds worked out before the first run (the run only confirms them):
 *  a. Windows per event. Starting a window every s seconds (each 60 long) puts an event at second e in floor(e / s) + 1 windows while e < 60 - s and in exactly 60 / s from there on: 12, 6, 3, 2 and 1 for s = 5, 10, 20, 30
 *     and 60 (s = 60 is the tumbling window, so always 1). For s = 10 that is 1 for 0 to 9, up to 5 for 40 to 49 and exactly 6 from e = 50 on. At 1,000 events a second over event seconds 0 to 599 that is
 *     1,000 x (10 x (1 + 2 + 3 + 4 + 5) + 550 x 6) = 3,450,000 updates, 150,000 under 600 x 6,000 = 3,600,000 because of the start; 6,000 a second from second 50 on; tumbling 600,000.
 *  b. Memory. One key with an event every second from 0 to 1,999. After the event at second t and the closing, the windows still open are those with a start s (a multiple of 10) in (t - 60 - A, t]: exactly (60 + A) / 10 of them
 *     once t >= 60 + A: 6, 12 and 36 for A = 0, 60 and 300 s. For 1,000,000 keys at 100 bytes that is 600,000,000 bytes (600 MB, DR-146), 1,200 MB and 3,600 MB.
 *  c. Allowance and drops. 4,400 events, event time i, arriving at i except that those with i < 4,200 and i divisible by 7 (600 stragglers, 3,800 on time) arrive 100 s late. When straggler i arrives the watermark is i + 99 (the
 *     event i + 99 is not divisible by 7 and has arrived), and the window of i = 60 w + r ends at 60 w + 60, so it is dropped exactly when r + 39 >= A. Each r from 0 to 59 occurs 10 times among the stragglers (7 k mod 60 takes
 *     every value in 60 steps, and 600 = 10 x 60). Dropped = 10 x (60 - clamp(A - 39, 0, 60)): A = 0, 30, 39, 40, 59, 60, 99, 100, 300 give 600, 600, 600, 590, 400, 390, 0, 0, 0. No on-time event is ever dropped (the watermark
 *     before it is at most its time - 1, under its window's end). By arrival time a straggler (100 s late, more than a window) always lands in another window than its event time gives: 600 misplaced, none of the 3,800 on time.
 *  d. Delay. A window ending at end closes when the watermark first reaches t* = end + A, at the arrival of the event with that time, which is second t* unless t* < 4,200 and divisible by 7, when the next event closes it at t* + 1:
 *     the delay is A, or A + 1 in that case only. Windows that close inside the stream (watermark up to 4,399): 73, 72 and 68 for A = 0, 60 and 300 s. So results are late by the allowance: 300 or 301 s for 5 minutes.
 *  e. A clock an hour out. The 4,400 on-time events plus one stamped 3,600 s ahead (event time 4,600) that arrives at second 1,000, processed after the on-time event of that second. The watermark jumps to 4,600, so every event
 *     from 1,001 on whose window end plus A is at most 4,600 is dropped: A = 0 drops all of 1,001 to 4,399 (3,399); A = 300 drops those with end <= 4,300, which is 1,001 to 4,259 (3,259); A = 3,600 drops none (every end after
 *     1,000 is at least 1,020, above 4,600 - 3,600 = 1,000).
 */
public class BkTimeWindow {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-time-window " + why);
            System.exit(1);
        }
    }

    static final class Ev {
        final int time, arrival;
        Ev(int time, int arrival) { this.time = time; this.arrival = arrival; }
    }

    static List<Ev> processed(List<Ev> evs) {
        List<Ev> sorted = new ArrayList<>(evs);
        sorted.sort(Comparator.comparingInt((Ev e) -> e.arrival).thenComparingInt(e -> e.time));
        return sorted;
    }

    /** 4,400 events at event time i; those below 4,200 and divisible by 7 arrive 100 s late. */
    static List<Ev> stragglers() {
        List<Ev> evs = new ArrayList<>();
        for (int i = 0; i < 4_400; i++) evs.add(new Ev(i, i < 4_200 && i % 7 == 0 ? i + 100 : i));
        return processed(evs);
    }

    /** Tumbling windows of 60 s by event time; the watermark is the latest event time processed. Returns {late events dropped (arrival after time), others dropped}. */
    static int[] drops(List<Ev> sorted, int allowance) {
        int watermark = -1, late = 0, other = 0;
        for (Ev e : sorted) {
            int end = 60 * (e.time / 60 + 1);
            if (watermark >= end + allowance) {
                if (e.arrival > e.time) late++; else other++;
            }
            watermark = Math.max(watermark, e.time);
        }
        return new int[]{late, other};
    }

    /** For each tumbling window that closes inside the stream: {its end, the arrival second at which the watermark first reaches end + allowance, minus the end}. */
    static List<int[]> closes(List<Ev> sorted, int allowance) {
        List<int[]> out = new ArrayList<>();
        int watermark = -1, next = 0;
        for (Ev e : sorted) {
            watermark = Math.max(watermark, e.time);
            while (60 * (next + 1) + allowance <= watermark) {
                out.add(new int[]{60 * (next + 1), e.arrival - 60 * (next + 1)});
                next++;
            }
        }
        return out;
    }

    /** Windows 60 long that start at every multiple of step: how many contain event second e. */
    static int windowsOf(int e, int step) {
        int n = 0;
        for (int s = 0; s <= e; s += step) if (e < s + 60) n++;
        return n;
    }

    /** One key with an event every second from 0 to 1,999: the sliding windows still open after the event at t and the closing, given the allowance. */
    static int[] openWindows(int allowance) {
        Set<Integer> open = new HashSet<>();
        int[] counts = new int[2_000];
        for (int t = 0; t < 2_000; t++) {
            for (int s = 0; s <= t; s += 10) if (t < s + 60) open.add(s);
            final int watermark = t;
            open.removeIf(s -> s + 60 + allowance <= watermark);
            counts[t] = open.size();
        }
        return counts;
    }

    public static void main(String[] args) {
        // a. windows per event
        long updates = 0, tumbling = 0;
        for (int step : new int[]{5, 10, 20, 30, 60}) {
            for (int e = 0; e < 600; e++) {
                int n = windowsOf(e, step), expect = e < 60 - step ? e / step + 1 : 60 / step;
                need(n == expect, "starting a window every " + step + " s, an event at second " + e + " should be in " + expect + " windows, but " + n);
                if (step == 10) updates += 1_000L * n;
                if (step == 60) tumbling += 1_000L * n;
            }
        }
        need(updates == 3_450_000 && 600L * 6_000 - updates == 150_000, "600 s at 1,000 events a second should cost 3,450,000 sliding updates, but " + updates);
        need(tumbling == 600_000, "600 s at 1,000 events a second should cost 600,000 tumbling updates, but " + tumbling);
        need(1_000 * windowsOf(300, 10) == 6_000 && 60 / 10 == 6, "from second 50 on, 1,000 events a second should cost 6,000 updates a second");
        notes.append("a. starting a window every 5, 10, 20, 30 and 60 s puts an event in 12, 6, 3, 2 and 1 windows once past the start: 3,450,000 sliding updates in 600 s (6,000 a second at the full rate) against 600,000 tumbling\n");

        // b. memory
        int[] allowancesB = {0, 60, 300};
        long[] expectMb = {600, 1_200, 3_600};
        for (int i = 0; i < allowancesB.length; i++) {
            int a = allowancesB[i];
            int[] open = openWindows(a);
            for (int t = 60 + a; t < 2_000; t++) need(open[t] == 6 + a / 10, "allowance " + a + " at second " + t + ": the open windows should be " + (6 + a / 10) + ", but " + open[t]);
            long bytes = 1_000_000L * open[1_999] * 100;
            need(bytes / 1_000_000 == expectMb[i], "1,000,000 keys with allowance " + a + " should hold " + expectMb[i] + " MB, but " + bytes / 1_000_000);
            notes.append("b. allowance " + a + " s: " + open[1_999] + " windows open per key, " + bytes / 1_000_000 + " MB for 1,000,000 keys\n");
        }

        // c. allowance and drops
        List<Ev> st = stragglers();
        int lateCount = 0;
        for (Ev e : st) if (e.arrival > e.time) lateCount++;
        need(lateCount == 600 && st.size() - lateCount == 3_800, "there should be 600 stragglers and 3,800 on time, but " + lateCount);
        int[] allowances = {0, 30, 39, 40, 59, 60, 99, 100, 300};
        int[] expectDropped = {600, 600, 600, 590, 400, 390, 0, 0, 0};
        for (int i = 0; i < allowances.length; i++) {
            int a = allowances[i];
            int[] d = drops(st, a);
            need(d[0] == expectDropped[i] && d[1] == 0, "allowance " + a + " should drop " + expectDropped[i] + " stragglers and no on-time event, but " + d[0] + " and " + d[1]);
            need(expectDropped[i] == 10 * (60 - Math.max(0, Math.min(60, a - 39))), "allowance " + a + ": the closed form should give " + expectDropped[i]);
        }
        int misplacedLate = 0, misplacedOther = 0;
        for (Ev e : st) if (e.arrival / 60 != e.time / 60) { if (e.arrival > e.time) misplacedLate++; else misplacedOther++; }
        need(misplacedLate == 600 && misplacedOther == 0, "by arrival time 600 stragglers and no on-time event should land in the wrong window, but " + misplacedLate + " and " + misplacedOther);
        notes.append("c. 600 stragglers 100 s late: dropped 600 with no allowance, 590 at 40 s, 400 at 59 s, 390 at 60 s, none from 99 s; by arrival time all 600 land in the wrong window\n");

        // d. delay
        int[] allowancesD = {0, 60, 300};
        int[] expectClosed = {73, 72, 68};
        for (int i = 0; i < allowancesD.length; i++) {
            int a = allowancesD[i];
            List<int[]> closed = closes(st, a);
            need(closed.size() == expectClosed[i], "allowance " + a + ": " + expectClosed[i] + " windows should close inside the stream, but " + closed.size());
            int minDelay = Integer.MAX_VALUE, maxDelay = -1;
            for (int[] c : closed) {
                int tStar = c[0] + a;
                int expectDelay = a + (tStar < 4_200 && tStar % 7 == 0 ? 1 : 0);
                need(c[1] == expectDelay, "allowance " + a + ", window ending at " + c[0] + ": the delay should be " + expectDelay + ", but " + c[1]);
                minDelay = Math.min(minDelay, c[1]);
                maxDelay = Math.max(maxDelay, c[1]);
            }
            need(minDelay == a && maxDelay == a + 1, "allowance " + a + ": delays should run from " + a + " to " + (a + 1) + ", but " + minDelay + " to " + maxDelay);
            notes.append("d. allowance " + a + " s: " + closed.size() + " windows closed, delays " + minDelay + " to " + maxDelay + " s\n");
        }

        // e. a clock an hour out
        List<Ev> clean = new ArrayList<>();
        for (int i = 0; i < 4_400; i++) clean.add(new Ev(i, i));
        clean.add(new Ev(4_600, 1_000));
        List<Ev> bad = processed(clean);
        int[] allowancesE = {0, 300, 3_600};
        int[] expectBad = {3_399, 3_259, 0};
        for (int i = 0; i < allowancesE.length; i++) {
            int[] d = drops(bad, allowancesE[i]);
            need(d[0] + d[1] == expectBad[i], "with one event stamped an hour ahead and allowance " + allowancesE[i] + " " + expectBad[i] + " events should be dropped, but " + (d[0] + d[1]));
        }
        notes.append("e. one event stamped an hour ahead: 3,399 later events dropped with no allowance, 3,259 with 5 minutes, none only when the allowance is as big as the error\n");

        System.out.println("OK B-time-window checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
