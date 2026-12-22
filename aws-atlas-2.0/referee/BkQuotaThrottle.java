// V1 · 2026-12-22 11:44 CST
import java.util.*;

/**
 * Referee for B-quota-throttle: a token bucket with a rate of 100 requests a second and a burst of 200, the page's own example
 * (1,000 requests at once; 200 go through and 800 are refused; 8 s with a full bucket, 10 s with an empty one).
 * Model: time runs in ticks of 10 ms, so the rate is exactly one token a tick. At tick 0 the bucket holds its start level (full = 200,
 * or empty); at every later tick the tap first adds one token (never above the burst), then each request that arrives in that tick
 * takes a token if there is one and is refused if there is not. Nothing is scaled down; only time is cut into ticks.
 * A second model, built differently: the time-stamp form of the same rule. TAT is the time the next request would be due at a steady
 * rate and tau = burst - 1 ticks; a request at time t is on time if TAT - t <= tau, and then TAT becomes max(t, TAT) + 1. It keeps no
 * token count (tokens = burst - max(0, TAT - t)), so agreeing with the bucket request by request is a real check.
 *
 * Worked out by hand before any run (n = requests in the batch, m = n - start level when that is positive, else 0):
 *  1. 1,000 at tick 0 on a full bucket: 200 accepted, 800 refused.
 *  2. Held, not refused (each request waits for its token): the k-th goes at tick max(0, k - 200), so the last goes at tick n - 200 = 800,
 *     which is 8.00 s; from an empty bucket the last goes at tick n = 1,000, which is 10.00 s. In general the last goes at tick m.
 *  3. Retried at once (every refused request tries again at every tick): tick 0 has n attempts; ticks 1..m have m, m-1, ..., 1 attempts
 *     and one success each. Attempts = n + m(m+1)/2: 1,000 + 800 x 801 / 2 = 321,400 on a full bucket, 1,000 + 1,000 x 1,001 / 2 =
 *     501,500 on an empty one. It ends at tick m, the same tick as the held version: retrying buys no time, only traffic.
 *     A caller that spreads its work (the burst at tick 0, then one request a tick, never looking at the server) makes exactly n attempts
 *     and none is refused, and it ends at tick m too. One that sends 2 a tick after the burst: 800 left / 2 = 400 ticks, of which the bucket
 *     serves 1 a tick, so 400 served and 400 refused (refused requests are dropped here), 600 served in all.
 *  4. Five callers, each with one request every 4 ticks (25 a second, a quarter of the limit); caller i fires at ticks = i mod 4, so tick 4c
 *     has two requests (callers 0 and 4) and the other three ticks of the cycle one each: 5 a cycle, 7,500 in 6,000 ticks (60 s).
 *     The first cycle has no refill at tick 0: 200 + 3 - 5 = 198 left. Every later cycle refills 4 and spends 5, so the level at the end of
 *     cycle c is 198 - c, and the double tick of cycle c needs a level of at least 1 before it: cycles 0..198 are served whole
 *     (199 x 5 = 995). From cycle 199 the level is 0 at the start and each cycle serves 4 and refuses 1: cycles 199..1499 are 1,301,
 *     so 5,204 served and 1,301 refused. Served 6,199 = 200 + 5,999 refills: every token ever made is spent, and the bound of item 7 is
 *     met exactly. One caller alone, or four callers (100 a second, exactly the rate): never refused.
 *  5. The same five callers retrying at once. From tick 796 the level is 0 and every tick serves one request, so before tick t = 4c + r the
 *     number waiting is the arrivals 5c + (0, 2, 3, 4)[r] less the 199 + t served, which is c - 199 + (0 if r = 0, else 1). Attempts =
 *     7,500 first tries + the sum of those waiting counts over ticks 796..5999 = 7,500 + sum over c = 199..1499 of (4 (c - 199) + 3)
 *     = 7,500 + 4 x (1,300 x 1,301 / 2) + 3 x 1,301 = 7,500 + 3,382,600 + 3,903 = 3,394,003. After tick 5999, c = 1,500 and r = 0 give
 *     1,301 still waiting. Four callers: 6,000 attempts, none waiting.
 *  6. After a wall empties the bucket at tick 0, k quiet ticks give back k tokens and no more than 200: a wall at tick k is served
 *     min(200, k): 100 after one quiet second (k = 100), 200 after two (k = 200), 200 after five.
 *  7. For any arrivals, the number served in w consecutive ticks is at most burst + w - 1: the bucket holds at most 200 when the window
 *     opens, and each later tick adds at most one token. Checked window by window on seeded random streams. A tap that never stops filling
 *     (no cap) serves an idle 400 ticks followed by a wall of 1,000 with 200 + 400 = 600 against 200, so the bound must fail there.
 */
public class BkQuotaThrottle {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-quota-throttle " + why);
            System.exit(1);
        }
    }

    /** The bucket under test. capped = false is the broken tap that never stops filling. */
    static final class Bucket {
        final int burst;
        final boolean capped;
        int level;

        Bucket(int burst, int start, boolean capped) {
            this.burst = burst;
            this.level = start;
            this.capped = capped;
        }

        void tick() { level = capped ? Math.min(burst, level + 1) : level + 1; }

        boolean take() {
            if (level >= 1) { level--; return true; }
            return false;
        }
    }

    /** The time-stamp form of the same rule; it keeps no count of tokens. */
    static final class Stamp {
        final long tau;
        long tat;

        Stamp(int burst, int start) {
            tau = burst - 1;
            tat = burst - start;
        }

        boolean offer(long t) {
            if (tat - t > tau) return false;
            tat = Math.max(t, tat) + 1;
            return true;
        }
    }

    /** Held, not refused: each request waits for its token, the head of the line first. Returns the tick of the last release. */
    static int heldLast(int n, int burst, int start) {
        Bucket b = new Bucket(burst, start, true);
        int left = n, last = 0;
        for (int t = 0; left > 0; t++) {
            if (t > 0) b.tick();
            while (left > 0 && b.take()) { left--; last = t; }
        }
        return last;
    }

    /** Every refused request tries again at every tick. Returns {attempts, tick of the last success, still waiting at the end}. */
    static long[] retryBatch(int n, int burst, int start) {
        Bucket b = new Bucket(burst, start, true);
        long pending = n, attempts = 0, last = 0;
        for (int t = 0; pending > 0; t++) {
            if (t > 0) b.tick();
            long now = pending;
            for (long j = 0; j < now; j++) {
                attempts++;
                if (b.take()) { pending--; last = t; }
            }
        }
        return new long[]{attempts, last, pending};
    }

    /**
     * A caller that never looks at the server: the start level at tick 0, then perTick requests a tick until n are sent.
     * Refused requests are dropped. Returns {served, refused, tick of the last success}.
     */
    static long[] spread(int n, int burst, int start, int perTick) {
        Bucket b = new Bucket(burst, start, true);
        int left = n;
        long served = 0, refused = 0, last = 0;
        for (int t = 0; left > 0; t++) {
            if (t > 0) b.tick();
            int send = Math.min(left, t == 0 ? start : perTick);
            left -= send;
            for (int j = 0; j < send; j++) {
                if (b.take()) { served++; last = t; } else refused++;
            }
        }
        return new long[]{served, refused, last};
    }

    /** Callers fire once every 4 ticks, caller i at ticks = i mod 4. Returns {attempts, served, refused, still waiting at the end}. */
    static long[] shared(int callers, int ticks, boolean retry) {
        Bucket b = new Bucket(200, 200, true);
        long attempts = 0, served = 0, refused = 0, pending = 0;
        for (int t = 0; t < ticks; t++) {
            if (t > 0) b.tick();
            int fresh = 0;
            for (int i = 0; i < callers; i++) if (t % 4 == i % 4) fresh++;
            long tries = (retry ? pending : 0) + fresh;
            pending = 0;
            for (long j = 0; j < tries; j++) {
                attempts++;
                if (b.take()) served++;
                else if (retry) pending++;
                else refused++;
            }
        }
        return new long[]{attempts, served, refused, pending};
    }

    /** Empty the bucket at tick 0, stay quiet until tick k, then send a wall of 1,000: how many are served. */
    static int secondWall(int k) {
        Bucket b = new Bucket(200, 200, true);
        while (b.take()) { }
        for (int t = 1; t <= k; t++) b.tick();
        int served = 0;
        for (int j = 0; j < 1000; j++) if (b.take()) served++;
        return served;
    }

    /** Serves a stream of per-tick arrival counts from a full bucket and returns the number served at each tick. */
    static int[] serve(int[] arrivals, int burst, boolean capped) {
        Bucket b = new Bucket(burst, burst, capped);
        int[] out = new int[arrivals.length];
        for (int t = 0; t < arrivals.length; t++) {
            if (t > 0) b.tick();
            for (int j = 0; j < arrivals[t]; j++) if (b.take()) out[t]++;
        }
        return out;
    }

    /** The windows s..e in which more were served than burst + (e - s) allows. */
    static long badWindows(int[] served, int burst) {
        int n = served.length;
        long[] p = new long[n + 1];
        for (int i = 0; i < n; i++) p[i + 1] = p[i] + served[i];
        long bad = 0;
        for (int s = 0; s < n; s++)
            for (int e = s; e < n; e++)
                if (p[e + 1] - p[s] > burst + (e - s)) bad++;
        return bad;
    }

    /** Requests on which the bucket and the time-stamp model give different answers. */
    static long disagreements(int[] arrivals, int burst, int start, boolean capped) {
        Bucket b = new Bucket(burst, start, capped);
        Stamp s = new Stamp(burst, start);
        long diff = 0;
        for (int t = 0; t < arrivals.length; t++) {
            if (t > 0) b.tick();
            for (int j = 0; j < arrivals[t]; j++) if (b.take() != s.offer(t)) diff++;
        }
        return diff;
    }

    static int[] pattern(int kind, int ticks, long seed) {
        Random rnd = new Random(seed);
        int[] a = new int[ticks];
        for (int t = 0; t < ticks; t++) {
            switch (kind) {
                case 0: a[t] = rnd.nextInt(2); break;                                    // light: 0 or 1 a tick, mean 0.5
                case 1: a[t] = rnd.nextInt(150) == 0 ? 1 + rnd.nextInt(600) : 0; break;   // rare bursts of up to 600
                case 2: a[t] = rnd.nextInt(6); break;                                    // heavy: 0 to 5 a tick, mean 2.5
                default: a[t] = (t > 0 && t % 400 == 0) ? 1000 : 0;                      // a wall of 1,000 after 399 quiet ticks
            }
        }
        return a;
    }

    public static void main(String[] args) {
        final int B = 200;

        // 1. the page's batch: 1,000 at once on a full bucket, against both models
        Bucket b0 = new Bucket(B, B, true);
        Stamp s0 = new Stamp(B, B);
        int acc = 0, ref = 0, accStamp = 0;
        for (int j = 0; j < 1000; j++) {
            if (b0.take()) acc++; else ref++;
            if (s0.offer(0)) accStamp++;
        }
        need(acc == 200 && ref == 800, "1,000 at once on a full bucket of 200: 200 through and 800 refused, but " + acc + " and " + ref);
        need(accStamp == 200, "the time-stamp model must let the same 200 through, but " + accStamp);
        notes.append(String.format("batch of 1,000 at once, burst 200: %d through, %d refused%n", acc, ref));

        // 2. held, not refused: 8 s and 10 s, then every (n, start) pair of a grid against the closed form
        int full = heldLast(1000, B, B), empty = heldLast(1000, B, 0);
        need(full == 800, "held on a full bucket the last of 1,000 goes at tick 800 (8 s), but " + full);
        need(empty == 1000, "held on an empty bucket the last of 1,000 goes at tick 1,000 (10 s), but " + empty);
        int[] ns = {1, 2, 10, 99, 100, 199, 200, 201, 500, 1000, 1001};
        int[] starts = {0, 1, 100, 200};
        boolean heldOk = true, retryOk = true, spreadOk = true;
        for (int n : ns) {
            for (int s : starts) {
                long m = Math.max(0, n - s);
                if (heldLast(n, B, s) != m) heldOk = false;
                long[] r = retryBatch(n, B, s);
                if (r[0] != n + m * (m + 1) / 2 || r[1] != m || r[2] != 0) retryOk = false;
                long[] p = spread(n, B, s, 1);
                if (p[0] != n || p[1] != 0 || p[2] != m) spreadOk = false;
            }
        }
        need(heldOk, "held: the last of n goes at tick max(0, n - start) over the whole grid");
        notes.append(String.format("held: last of 1,000 at tick %d (%.2f s) from full, tick %d (%.2f s) from empty%n", full, full / 100.0, empty, empty / 100.0));

        // 3. retried at once against the closed form n + m(m+1)/2, and the spread-out caller
        long[] storm = retryBatch(1000, B, B), stormEmpty = retryBatch(1000, B, 0);
        need(storm[0] == 321400 && storm[1] == 800 && storm[2] == 0, "retried at once on a full bucket: 321,400 attempts ending at tick 800, but " + Arrays.toString(storm));
        need(stormEmpty[0] == 501500 && stormEmpty[1] == 1000, "retried at once on an empty bucket: 501,500 attempts ending at tick 1,000, but " + Arrays.toString(stormEmpty));
        need(retryOk, "retried at once: attempts = n + m(m+1)/2 and the last success at tick m over the whole grid");
        need(storm[1] == full && stormEmpty[1] == empty, "retrying at once must end at the same tick as holding the requests");
        long[] calm = spread(1000, B, B, 1);
        need(calm[0] == 1000 && calm[1] == 0 && calm[2] == 800, "spread out: 1,000 served, none refused, the last at tick 800, but " + Arrays.toString(calm));
        need(spreadOk, "spread out: n attempts, none refused, the last at tick m over the whole grid");
        long[] rushed = spread(1000, B, B, 2);
        need(rushed[0] == 600 && rushed[1] == 400, "2 a tick after the burst: 600 served and 400 refused, but " + Arrays.toString(rushed));
        notes.append(String.format("retried at once: %,d attempts for 1,000 items (%.1f each) from full, %,d from empty; both end with the held version%n", storm[0], storm[0] / 1000.0, stormEmpty[0]));
        notes.append(String.format("spread out: %d served, %d refused; sending 2 a tick after the burst: %d served, %d refused%n", calm[0], calm[1], rushed[0], rushed[1]));

        // 4. five callers, each under the limit, over it together
        long[] five = shared(5, 6000, false), four = shared(4, 6000, false), one = shared(1, 6000, false);
        need(five[0] == 7500 && five[1] == 6199 && five[2] == 1301, "five callers over 60 s: 7,500 attempts, 6,199 served, 1,301 refused, but " + Arrays.toString(five));
        need(five[1] == B + 5999, "every token ever made is spent: served must be 200 + 5,999, but " + five[1]);
        need(one[2] == 0 && one[0] == 1500, "one caller alone at 25 a second is never refused, but " + Arrays.toString(one));
        need(four[2] == 0 && four[0] == 6000, "four callers (exactly 100 a second) are never refused, but " + Arrays.toString(four));
        notes.append(String.format("five callers at 25 a second each, 60 s: %,d attempts, %,d served, %,d refused; one caller alone %d refused; four callers %d refused%n", five[0], five[1], five[2], one[2], four[2]));

        // 5. the same callers retrying at once
        long[] fiveRetry = shared(5, 6000, true), fourRetry = shared(4, 6000, true);
        need(fiveRetry[0] == 3394003 && fiveRetry[1] == 6199 && fiveRetry[3] == 1301, "five callers retrying at once: 3,394,003 attempts, 6,199 served, 1,301 still waiting, but " + Arrays.toString(fiveRetry));
        need(fourRetry[0] == 6000 && fourRetry[3] == 0, "four callers retrying at once: 6,000 attempts, none waiting, but " + Arrays.toString(fourRetry));
        notes.append(String.format("five callers retrying at once, 60 s: %,d attempts (%.0f times the %,d first tries), %,d served, %,d still waiting%n", fiveRetry[0], fiveRetry[0] / 7500.0, 7500, fiveRetry[1], fiveRetry[3]));

        // 6. the burst comes back at the rate of the tap
        boolean refillOk = true;
        int[] quiet = {1, 50, 100, 199, 200, 201, 500};
        for (int k : quiet) if (secondWall(k) != Math.min(B, k)) refillOk = false;
        need(refillOk, "a wall after k quiet ticks is served min(200, k) for every k tried");
        need(secondWall(100) == 100 && secondWall(200) == 200 && secondWall(500) == 200, "one quiet second gives back 100, two give back the full 200, five no more than 200");
        notes.append(String.format("second wall after 1 s: %d, 2 s: %d, 5 s: %d%n", secondWall(100), secondWall(200), secondWall(500)));

        // 7. the bound on any window, and the same check against the broken tap
        final int ticks = 3000;
        boolean windowsOk = true, agreeOk = true;
        long[] badCapped = new long[4];
        for (int kind = 0; kind < 4; kind++) {
            int[] a = pattern(kind, ticks, 700L + kind);
            badCapped[kind] = badWindows(serve(a, B, true), B);
            if (badCapped[kind] != 0) windowsOk = false;
            for (int start : new int[]{B, 0, 100}) if (disagreements(a, B, start, true) != 0) agreeOk = false;
        }
        need(windowsOk, "no window of any length may serve more than 200 + (its length - 1): " + Arrays.toString(badCapped));
        need(agreeOk, "the bucket and the time-stamp model must agree on every request, full, empty and half full");
        int[] wall = new int[401];
        wall[400] = 1000;
        int wallCapped = serve(wall, B, true)[400], wallUncapped = serve(wall, B, false)[400];
        need(wallCapped == 200 && wallUncapped == 600, "an idle 400 ticks and a wall of 1,000: 200 served with the cap, 600 without, but " + wallCapped + " and " + wallUncapped);
        int[] walls = pattern(3, ticks, 703L);
        long badUncapped = badWindows(serve(walls, B, false), B);
        need(badUncapped > 0, "the bound must fail for a tap with no cap, but it held");
        need(disagreements(walls, B, B, false) > 0, "the broken tap must disagree with the time-stamp model, but it did not");
        notes.append(String.format("window bound on 4 seeded streams of %d ticks: violations with the cap %s, without it %d (wall after 400 idle ticks: %d served against %d)%n",
                ticks, Arrays.toString(badCapped), badUncapped, wallUncapped, wallCapped));

        System.out.println("OK B-quota-throttle checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
