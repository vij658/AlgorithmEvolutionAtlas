// V1 · 2026-12-22 18:51 CST
import java.util.*;

/*
 * Referee for B-dead-letter: a message that never succeeds costs 86,400 / 30 = 2,880 attempts a day, 100 of them 288,000, and a limit of N tries caps each at N (500 for N = 5);
 * a limit that is too small sends good messages to the tray in a short outage; a poison head blocks its lane; an unwatched tray loses everything; a send-back repeats earlier effects.
 * Model (the assumptions are the model's own, not claims about any service): time is whole seconds; a delivery that fails is redelivered one period later; a delivery fails if the
 * message is poison or the consumer is down (outage from T0 for D seconds, the half-open range [T0, T0 + D)); the Nth failed delivery moves the message to the tray with the reason
 * of that failure; a message in the main queue expires one retention after its first arrival and is then lost with no trace; the tray keeps a message until its arrival plus the tray
 * retention (the clock does not restart on the move, the harder case for the last bullet). The simulator is an event queue ordered by time; the closed forms below are worked out apart from it.
 * Not run, and why: the exact moment a real service counts a try, what its retention clock does on a move, and the price of a queue; the model fixes the first two and says so.
 * Bounds worked out before the first run (the run only confirms them):
 *  a. No limit, retention one day (86,400 s), 100 poison messages arriving at seconds 0 to 99, period 30. The attempts at arrival + 30k run while the next one is before arrival + 86,400,
 *     so k = 0 to 2,879: 2,880 attempts each, the last at arrival + 86,370, 288,000 in all, and all 100 are lost in the main queue (none done, none in the tray). The closed form
 *     retention / period gives 8,640 for period 10, 2,880 for 30 and 1,440 for 60.
 *  b. Limit N, same 100 messages: exactly N attempts each (100 N in all), all 100 in the tray, each landing at arrival + 30 (N - 1), none lost, reason bad-format. N = 5: 500 attempts,
 *     and 288,000 / 500 = 576 times fewer. A limit above retention / period is no limit: N = 2,880 lands at arrival + 86,370 (tray 100, 288,000 attempts); N = 2,881 never reaches
 *     its count before the message expires (tray 0, lost 100, 288,000 attempts).
 *  c. A ten-minute outage (T0 = 1,000, D = 600) with good messages arriving one a second at seconds 0 to 2,999, period P, limit N. A message arriving at t >= T0 fails at t, t + P and so on while
 *     the time is before T0 + D; it reaches the tray only if all N tries fall inside, t + P (N - 1) < T0 + D. So the tray holds the arrivals T0 <= t < T0 + D - P (N - 1), that is
 *     max(0, 600 - P (N - 1)) messages, and nothing else is hurt: every other message succeeds, those arriving before T0 at once. P = 30: N = 1 gives 600, 5 gives 480 (the first
 *     eight minutes of the window, 80 percent), 10 gives 330, 20 gives 30, 21 gives 0, and N = 1 to 25 follow the formula. The 120 that arrive at 1,480 to 1,599 fail 4, 3, 2 and
 *     1 times (30 each, so 5, 4, 3 and 2 deliveries) and succeed. N = 5 with P = 10, 30, 60 gives 560, 480, 360; the least N that loses none is 600 / P + 1 = 61, 21, 11. Ten messages a second
 *     (30,000) at N = 5, P = 30 put 4,800 in the tray. Every tray entry carries the reason timeout.
 *  d. No outage, 1,000 messages at seconds 0 to 999, every tenth poison, N = 5: the tray holds exactly the 100 poison ones (reason bad-format), the 900 good ones succeed at the first
 *     delivery, 1,400 attempts in all (900 + 500).
 *  e. Head of a lane. One consumer takes messages in order; a poison message arrives at 0 and 50 good ones at 1 to 50. With no limit the head is retried until it expires at 86,400, so each
 *     good one waits 86,400 - arrival: 86,399 down to 86,350, 4,318,725 in all (50 x 86,400 - 1,275). With N = 5 the head leaves at the fifth try, second 120, and each good one waits
 *     120 - arrival: 119 down to 70, 4,725 in all (6,000 - 1,275). With no poison message every wait is 0.
 *  f. Tray retention. The 100 poison messages land at arrival + 120. A tray that keeps a message 600 s from its arrival leaves 600 - 120 = 480 s to look, one that keeps it 1,800 s
 *     leaves 1,680. Looked at in second 1,000, the first holds 0 of the 100 (arrival + 600 is at most 699) and the second holds all 100.
 *  g. Watching. Ten poison messages arrive at 0, 100, ..., 900, N = 5 (they land at 120, 220, ..., 1,020), the tray keeps 1,000 s from arrival (they leave at 1,000, 1,100, ..., 1,900).
 *     Held at second E: E = 119, 120, 500, 1,000, 1,500, 1,899, 1,900, 2,000 give 0, 1, 4, 8, 4, 1, 0, 0, so a tray nobody looks at loses all ten. Three messages arrive at 0, 100, 200
 *     (landing at 120, 220, 320): an alarm on size >= 1, 2, 3 fires at 120, 220, 320 and on size >= 4 never; an alarm on the oldest age >= 100, 600, 999 fires at 120, 600, 999 and on age
 *     >= 1,000 never, since the message is gone at age 1,000.
 *  h. Send back. Cause fixed, the 100 messages return as new arrivals and each succeeds at its first delivery. A consumer that writes before it fails writes 5 times per message while
 *     they fail and once more on success: 500, then 600 (duplicates 500), against 100 for one that skips an id it has applied. Cause not fixed: 5 more attempts each, all 100 back in the
 *     tray, 1,000 writes in all.
 */
public class BkDeadLetter {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-dead-letter " + why);
            System.exit(1);
        }
    }

    static final long DAY = 86_400;

    /** One message: it arrives, is delivered, and is delivered again one period later while it fails. */
    static final class Msg {
        final int id;
        final long arrive;
        final boolean poison;
        int tries = 0;
        long last = -1;        // second of the latest delivery
        long landed = -1;      // second it moved to the tray, or -1
        String reason = "";
        Msg(int id, long arrive, boolean poison) { this.id = id; this.arrive = arrive; this.poison = poison; }
    }

    /** The settings of one run. limit 0 means no limit; outageLen 0 means the consumer is never down. */
    static final class Cfg {
        final int limit;
        final long period, retention, outageStart, outageLen;
        final boolean writesBeforeFailing;
        Cfg(int limit, long period, long retention, long outageStart, long outageLen, boolean writesBeforeFailing) {
            this.limit = limit; this.period = period; this.retention = retention;
            this.outageStart = outageStart; this.outageLen = outageLen; this.writesBeforeFailing = writesBeforeFailing;
        }
    }

    /** What the consumer has changed in the world: one entry per write. An idempotent consumer skips an id it has already applied. */
    static final class Store {
        final boolean idempotent;
        final List<Integer> log = new ArrayList<>();
        final Set<Integer> applied = new HashSet<>();
        Store(boolean idempotent) { this.idempotent = idempotent; }
        void apply(int id) {
            boolean first = applied.add(id);
            if (idempotent && !first) return;
            log.add(id);
        }
    }

    static final class Run {
        long attempts = 0;
        final List<Msg> done = new ArrayList<>(), tray = new ArrayList<>(), lost = new ArrayList<>();
    }

    /** The queue under test: an event queue ordered by time, one event per delivery. */
    static Run simulate(List<Msg> msgs, Cfg c, Store store) {
        Run run = new Run();
        PriorityQueue<long[]> q = new PriorityQueue<>((x, y) -> x[0] != y[0] ? Long.compare(x[0], y[0]) : Long.compare(x[1], y[1]));
        long seq = 0;
        for (int i = 0; i < msgs.size(); i++) q.add(new long[]{msgs.get(i).arrive, seq++, i});
        while (!q.isEmpty()) {
            long[] e = q.poll();
            long now = e[0];
            Msg m = msgs.get((int) e[2]);
            run.attempts++;
            m.tries++;
            m.last = now;
            boolean down = now >= c.outageStart && now < c.outageStart + c.outageLen;
            if (!m.poison && !down) {
                store.apply(m.id);
                run.done.add(m);
                continue;
            }
            if (c.writesBeforeFailing) store.apply(m.id);
            m.reason = m.poison ? "bad-format" : "timeout";
            if (c.limit > 0 && m.tries == c.limit) {
                m.landed = now;
                run.tray.add(m);
                continue;
            }
            long next = now + c.period;
            if (next >= m.arrive + c.retention) {
                run.lost.add(m);
                continue;
            }
            q.add(new long[]{next, seq++, e[2]});
        }
        return run;
    }

    /** count poison messages arriving every spacing seconds from second 0. */
    static List<Msg> poison(int count, long spacing) {
        List<Msg> l = new ArrayList<>();
        for (int i = 0; i < count; i++) l.add(new Msg(i, i * spacing, true));
        return l;
    }

    /** One consumer, messages taken in order, second by second. Returns the second each message leaves the lane (done, moved to the tray, or expired). */
    static long[] lane(long[] arrive, boolean[] poison, int limit, long period, long retention, long horizon) {
        int n = arrive.length;
        long[] leave = new long[n];
        Arrays.fill(leave, -1);
        int[] tries = new int[n];
        long[] nextTry = new long[n];
        int h = 0;
        for (long t = 0; t <= horizon && h < n; t++) {
            while (h < n) {
                if (arrive[h] > t) break;
                if (t >= arrive[h] + retention) { leave[h++] = t; continue; }
                if (t < nextTry[h]) break;
                tries[h]++;
                if (!poison[h]) { leave[h++] = t; }
                else if (limit > 0 && tries[h] == limit) { leave[h++] = t; }
                else nextTry[h] = t + period;
            }
        }
        return leave;
    }

    /** How many messages the tray holds at second t: landed, and not yet past arrival + trayRetention. */
    static int inTray(List<Msg> tray, long trayRetention, long t) {
        int n = 0;
        for (Msg m : tray) if (m.landed <= t && t < m.arrive + trayRetention) n++;
        return n;
    }

    /** First second the tray holds at least minSize messages; -1 if never. */
    static long sizeAlarm(List<Msg> tray, long trayRetention, int minSize, long horizon) {
        for (long t = 0; t <= horizon; t++) if (inTray(tray, trayRetention, t) >= minSize) return t;
        return -1;
    }

    /** First second a message in the tray is at least minAge seconds past its arrival; -1 if never. */
    static long ageAlarm(List<Msg> tray, long trayRetention, long minAge, long horizon) {
        for (long t = 0; t <= horizon; t++) {
            for (Msg m : tray) if (m.landed <= t && t < m.arrive + trayRetention && t - m.arrive >= minAge) return t;
        }
        return -1;
    }

    static long sum(long[] a) { long s = 0; for (long x : a) s += x; return s; }

    public static void main(String[] args) {
        // a. no limit: a message that never succeeds is retried until it expires
        for (long p : new long[]{10, 30, 60}) {
            List<Msg> one = poison(1, 0);
            Run r = simulate(one, new Cfg(0, p, DAY, -1, 0, false), new Store(false));
            need(one.get(0).tries == DAY / p, "one poison message with period " + p + " should cost " + (DAY / p) + " attempts a day, but " + one.get(0).tries);
            need(r.lost.size() == 1 && r.done.isEmpty() && r.tray.isEmpty(), "with no limit the message should expire unseen (period " + p + ")");
        }
        need(DAY / 10 == 8_640 && DAY / 30 == 2_880 && DAY / 60 == 1_440, "the closed forms should be 8,640, 2,880 and 1,440");
        List<Msg> hundred = poison(100, 1);
        Run noLimit = simulate(hundred, new Cfg(0, 30, DAY, -1, 0, false), new Store(false));
        for (Msg m : hundred) {
            need(m.tries == 2_880, "poison message " + m.id + " should have 2,880 attempts, but " + m.tries);
            need(m.last == m.arrive + 86_370, "its last attempt should be at arrival + 86,370, but " + (m.last - m.arrive));
        }
        need(noLimit.attempts == 288_000, "100 poison messages should cost 288,000 attempts, but " + noLimit.attempts);
        need(noLimit.lost.size() == 100 && noLimit.done.isEmpty() && noLimit.tray.isEmpty(), "all 100 should be lost in the main queue and none done or in the tray");
        notes.append("a. no limit: " + noLimit.attempts + " attempts for 100 messages, 2,880 each, all 100 lost unseen\n");

        // b. a limit of N tries
        long perN5 = 0;
        for (int n = 1; n <= 10; n++) {
            List<Msg> ms = poison(100, 1);
            Run r = simulate(ms, new Cfg(n, 30, DAY, -1, 0, false), new Store(false));
            need(r.attempts == 100L * n, "limit " + n + " should cost " + (100 * n) + " attempts, but " + r.attempts);
            need(r.tray.size() == 100 && r.lost.isEmpty() && r.done.isEmpty(), "limit " + n + " should put all 100 in the tray");
            for (Msg m : ms) {
                need(m.tries == n, "limit " + n + ": message " + m.id + " should have " + n + " tries, but " + m.tries);
                need(m.landed == m.arrive + 30L * (n - 1), "limit " + n + ": message should land at arrival + " + (30 * (n - 1)) + ", but " + (m.landed - m.arrive));
                need(m.reason.equals("bad-format"), "the tray entry should keep the reason bad-format");
            }
            if (n == 5) perN5 = r.attempts;
        }
        need(perN5 == 500 && noLimit.attempts / perN5 == 576 && noLimit.attempts % perN5 == 0, "a limit of 5 should cost 500 attempts, 576 times fewer than 288,000");
        for (int n : new int[]{2_880, 2_881}) {
            List<Msg> ms = poison(100, 1);
            Run r = simulate(ms, new Cfg(n, 30, DAY, -1, 0, false), new Store(false));
            need(r.attempts == 288_000, "limit " + n + " should still cost 288,000 attempts, but " + r.attempts);
            if (n == 2_880) {
                need(r.tray.size() == 100 && r.lost.isEmpty(), "limit 2,880 should land all 100 in the tray");
                need(ms.get(0).landed == ms.get(0).arrive + 86_370, "limit 2,880 should land at arrival + 86,370");
            } else {
                need(r.tray.isEmpty() && r.lost.size() == 100, "limit 2,881 should never be reached: all 100 expire first");
            }
        }
        notes.append("b. limit N: exactly N attempts each; N = 5 costs " + perN5 + " (576 times fewer); a limit above 2,880 is no limit\n");

        // c. a short outage and good messages
        long[] expectC = {600, 570, 540, 510, 480, 450, 420, 390, 360, 330, 300, 270, 240, 210, 180, 150, 120, 90, 60, 30, 0, 0, 0, 0, 0};
        for (int n = 1; n <= 25; n++) {
            List<Msg> ms = new ArrayList<>();
            for (int t = 0; t < 3_000; t++) ms.add(new Msg(t, t, false));
            Run r = simulate(ms, new Cfg(n, 30, DAY, 1_000, 600, false), new Store(false));
            long predicted = Math.max(0, 600 - 30L * (n - 1));
            need(predicted == expectC[n - 1], "the formula should give " + expectC[n - 1] + " for N = " + n + ", but " + predicted);
            need(r.tray.size() == predicted, "N = " + n + " should send " + predicted + " good messages to the tray, but " + r.tray.size());
            need(r.done.size() == 3_000 - predicted && r.lost.isEmpty(), "N = " + n + ": every other message should succeed");
            for (Msg m : r.tray) {
                need(m.reason.equals("timeout") && m.arrive >= 1_000 && m.arrive < 1_000 + predicted, "N = " + n + ": a tray entry should be an arrival in [1,000, " + (1_000 + predicted) + ") with reason timeout");
            }
            if (n == 5) {
                int[] byTries = new int[7];
                for (Msg m : ms) {
                    byTries[m.tries]++;
                    if (m.arrive < 1_000 || m.arrive >= 1_600) need(m.tries == 1, "a message outside the outage should succeed at its first delivery");
                }
                need(byTries[5] == 480 + 30 && byTries[4] == 30 && byTries[3] == 30 && byTries[2] == 30, "tries at N = 5 should be 5 (480 moved and 30 late successes), 4, 3, 2 for 30 each");
                int moved = 0, lateDone = 0;
                for (Msg m : r.done) if (m.tries > 1) { lateDone++; need(m.arrive >= 1_480 && m.arrive < 1_600, "only arrivals 1,480 to 1,599 should fail and then succeed"); }
                moved = r.tray.size();
                need(moved == 480 && lateDone == 120, "N = 5: 480 in the tray and 120 that fail 1 to 4 times and succeed");
                notes.append("c. N = 5, P = 30, ten-minute outage, 600 arrivals: " + moved + " good messages in the tray (80 percent), " + lateDone + " fail and then succeed\n");
            }
        }
        long[] expectP = {560, 480, 360};
        long[] safeN = {61, 21, 11};
        int pi = 0;
        for (long p : new long[]{10, 30, 60}) {
            int firstSafe = -1;
            for (int n = 1; n <= 70 && firstSafe < 0; n++) {
                List<Msg> ms = new ArrayList<>();
                for (int t = 0; t < 3_000; t++) ms.add(new Msg(t, t, false));
                Run r = simulate(ms, new Cfg(n, p, DAY, 1_000, 600, false), new Store(false));
                if (n == 5) need(r.tray.size() == expectP[pi], "N = 5, P = " + p + " should send " + expectP[pi] + " to the tray, but " + r.tray.size());
                if (r.tray.isEmpty()) firstSafe = n;
            }
            need(firstSafe == safeN[pi] && firstSafe == 600 / p + 1, "the least N that loses none at P = " + p + " should be " + safeN[pi] + ", but " + firstSafe);
            pi++;
        }
        List<Msg> busy = new ArrayList<>();
        for (int t = 0; t < 3_000; t++) for (int j = 0; j < 10; j++) busy.add(new Msg(10 * t + j, t, false));
        Run busyRun = simulate(busy, new Cfg(5, 30, DAY, 1_000, 600, false), new Store(false));
        need(busyRun.tray.size() == 4_800 && busyRun.done.size() == 25_200, "ten a second should put 4,800 in the tray, but " + busyRun.tray.size());
        notes.append("c. N = 5 with retry 10, 30, 60 s: tray 560, 480, 360 of 600; least N that loses none 61, 21, 11; ten a second: 4,800 in the tray\n");

        // d. mixed traffic, no outage
        List<Msg> mixed = new ArrayList<>();
        for (int i = 0; i < 1_000; i++) mixed.add(new Msg(i, i, i % 10 == 0));
        Run mixedRun = simulate(mixed, new Cfg(5, 30, DAY, -1, 0, false), new Store(false));
        need(mixedRun.tray.size() == 100 && mixedRun.done.size() == 900 && mixedRun.lost.isEmpty(), "the tray should hold the 100 poison messages and 900 should succeed");
        for (Msg m : mixedRun.tray) need(m.id % 10 == 0 && m.reason.equals("bad-format") && m.tries == 5, "a tray entry should be a poison message with 5 tries and the reason bad-format");
        for (Msg m : mixedRun.done) need(m.id % 10 != 0 && m.tries == 1, "a good message should succeed at its first delivery");
        need(mixedRun.attempts == 1_400, "the attempts should be 900 + 500 = 1,400, but " + mixedRun.attempts);
        notes.append("d. 1,000 messages, every tenth poison: tray holds exactly the 100 poison ones, 1,400 attempts\n");

        // e. a poison head blocks its lane
        long[] arrive = new long[51];
        boolean[] bad = new boolean[51];
        for (int i = 0; i < 51; i++) arrive[i] = i;
        bad[0] = true;
        long[] leaveNone = lane(arrive, bad, 0, 30, DAY, 90_000);
        long[] leaveFive = lane(arrive, bad, 5, 30, DAY, 90_000);
        long[] leaveClean = lane(arrive, new boolean[51], 0, 30, DAY, 90_000);
        need(leaveNone[0] == 86_400 && leaveFive[0] == 120, "the head should leave at 86,400 with no limit and at 120 with N = 5");
        long waitNone = 0, waitFive = 0, minNone = Long.MAX_VALUE, maxNone = 0, minFive = Long.MAX_VALUE, maxFive = 0;
        for (int i = 1; i < 51; i++) {
            long a = leaveNone[i] - arrive[i], b = leaveFive[i] - arrive[i];
            waitNone += a; waitFive += b;
            minNone = Math.min(minNone, a); maxNone = Math.max(maxNone, a);
            minFive = Math.min(minFive, b); maxFive = Math.max(maxFive, b);
            need(leaveClean[i] == arrive[i], "with no poison message every message should leave at once");
        }
        need(waitNone == 4_318_725 && minNone == 86_350 && maxNone == 86_399, "with no limit the waits should be 86,350 to 86,399 and sum 4,318,725, but " + minNone + " to " + maxNone + " and " + waitNone);
        need(waitFive == 4_725 && minFive == 70 && maxFive == 119, "with N = 5 the waits should be 70 to 119 and sum 4,725, but " + minFive + " to " + maxFive + " and " + waitFive);
        need(sum(leaveClean) == sum(arrive), "with no poison message the waits should all be 0");
        notes.append("e. poison head, 50 good behind it: wait 86,350 to 86,399 s with no limit, 70 to 119 s with N = 5\n");

        // f. tray retention
        List<Msg> keep = poison(100, 1);
        Run keepRun = simulate(keep, new Cfg(5, 30, DAY, -1, 0, false), new Store(false));
        for (Msg m : keepRun.tray) need(m.landed == m.arrive + 120, "a poison message should land at arrival + 120");
        need(600 - 120 == 480 && 1_800 - 120 == 1_680, "the windows to look should be 480 and 1,680");
        need(inTray(keepRun.tray, 600, 1_000) == 0, "a tray keeping 600 s should be empty at second 1,000");
        need(inTray(keepRun.tray, 1_800, 1_000) == 100, "a tray keeping 1,800 s should still hold all 100 at second 1,000");
        need(inTray(keepRun.tray, 600, 219) == 100 && inTray(keepRun.tray, 600, 698) == 1 && inTray(keepRun.tray, 600, 699) == 0, "a tray keeping 600 s should hold 100 at 219, 1 at 698 and 0 at 699");
        notes.append("f. tray keeping 600 s: 480 s to look and empty from 699; keeping 1,800 s: 1,680 s to look, all 100 still there at 1,000\n");

        // g. watching the tray
        List<Msg> slow = poison(10, 100);
        Run slowRun = simulate(slow, new Cfg(5, 30, DAY, -1, 0, false), new Store(false));
        long[] looks = {119, 120, 500, 1_000, 1_500, 1_899, 1_900, 2_000};
        int[] held = {0, 1, 4, 8, 4, 1, 0, 0};
        for (int i = 0; i < looks.length; i++) {
            need(inTray(slowRun.tray, 1_000, looks[i]) == held[i], "looking at second " + looks[i] + " should find " + held[i] + " in the tray, but " + inTray(slowRun.tray, 1_000, looks[i]));
        }
        need(sizeAlarm(slowRun.tray, 1_000, 1, 3_000) == 120, "an alarm on size >= 1 should fire at 120");
        List<Msg> three = poison(3, 100);
        Run threeRun = simulate(three, new Cfg(5, 30, DAY, -1, 0, false), new Store(false));
        long[] sizeFire = {120, 220, 320, -1};
        for (int s = 1; s <= 4; s++) need(sizeAlarm(threeRun.tray, 1_000, s, 3_000) == sizeFire[s - 1], "an alarm on size >= " + s + " should fire at " + sizeFire[s - 1] + ", but " + sizeAlarm(threeRun.tray, 1_000, s, 3_000));
        long[] ages = {100, 600, 999, 1_000};
        long[] ageFire = {120, 600, 999, -1};
        for (int i = 0; i < ages.length; i++) need(ageAlarm(threeRun.tray, 1_000, ages[i], 3_000) == ageFire[i], "an alarm on age >= " + ages[i] + " should fire at " + ageFire[i] + ", but " + ageAlarm(threeRun.tray, 1_000, ages[i], 3_000));
        notes.append("g. ten messages 100 s apart: tray holds 0, 1, 4, 8, 4, 1, 0, 0 at 119, 120, 500, 1,000, 1,500, 1,899, 1,900, 2,000; an age alarm at 1,000 never fires\n");

        // h. send back: the cost is repeated effects
        for (boolean idem : new boolean[]{false, true}) {
            Store st = new Store(idem);
            List<Msg> ms = poison(100, 1);
            Cfg cf = new Cfg(5, 30, DAY, -1, 0, true);
            Run first = simulate(ms, cf, st);
            need(first.tray.size() == 100, "the first round should put all 100 in the tray");
            need(st.log.size() == (idem ? 100 : 500), "after the first round the writes should be " + (idem ? 100 : 500) + ", but " + st.log.size());
            List<Msg> back = new ArrayList<>();
            for (Msg m : first.tray) back.add(new Msg(m.id, 1_000, false));
            Run second = simulate(back, cf, st);
            need(second.done.size() == 100 && second.attempts == 100 && second.tray.isEmpty(), "with the cause fixed all 100 should succeed at once after the send back");
            need(st.log.size() == (idem ? 100 : 600) && st.applied.size() == 100, "after the send back the writes should be " + (idem ? 100 : 600) + " for 100 messages, but " + st.log.size());
            if (!idem) {
                Store st2 = new Store(false);
                Run r1 = simulate(poison(100, 1), cf, st2);
                List<Msg> back2 = new ArrayList<>();
                for (Msg m : r1.tray) back2.add(new Msg(m.id, 1_000, true));
                Run r2 = simulate(back2, cf, st2);
                need(r2.attempts == 500 && r2.tray.size() == 100 && st2.log.size() == 1_000, "with the cause not fixed all 100 should come back to the tray after 500 more attempts, 1,000 writes in all");
            }
        }
        notes.append("h. send back: writes 500 then 600 for 100 messages (duplicates 500) against 100 for an idempotent consumer; cause not fixed: back in the tray, 1,000 writes\n");

        System.out.println("OK B-dead-letter checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
