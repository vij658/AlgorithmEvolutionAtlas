// V1 · 2026-12-22 11:51 CST
import java.util.*;

/**
 * Referee for B-resource-pool: a fixed set of ids is handed out and handed back. The page's example is a database that gets 3,000
 * queries a second, each holding a connection 0.02 s, so 3,000 x 0.02 = 60 connections are out on average (Little's law, Q03); with a
 * slow dependency (0.5 s) the same rate needs 3,000 x 0.5 = 1,500.
 * Models. (1) The pool under test hands out the lowest free id from a min-heap, as the page says (LC-1845, LC-0379); a plain scan of an
 * array of flags is the second model, built differently. (2) A free list used as a stack (the id that came back last goes out first) is
 * the other policy the page allows, and a pool that never reuses an id is the broken one. (3) Meeting rooms (LC-0253): meetings are
 * half-open [start, end), so a meeting that starts when another ends can take its room; the second model counts the meetings that cover
 * each whole-number instant. (4) Random demand: Poisson arrivals of 3,000 a second, holding time 0.02 s fixed, or exponential with the
 * same mean. (5) A leak: each use fails to give its id back with chance p.
 *
 * Worked out by hand before any run:
 *  1. Lowest free: with ids 1, 2, 3 out and then 1 and 3 handed back, the heap hands out 1 next and the stack hands out 3 (the last
 *     one back). Over random sequences of reserve and unreserve on 50 ids the heap and the scan must agree on every answer.
 *  2. The ids ever made (the high-water mark) equal the most meetings that overlap at one moment, for any policy that reuses a free id
 *     before making a new one. LC-0253's [0,30], [5,10], [15,20] need 2 (two overlap during 5..10 and during 15..20, never three);
 *     [7,10], [2,4] need 1; [0,10], [10,20] need 1 (they only touch); five meetings [0,10] need 5; ten back to back, [0,10], [10,20],
 *     ..., [90,100], need 1. A pool that never reuses an id makes one per meeting: 2 for the touching pair, 10 for the ten.
 *  3. Demand. With Poisson arrivals at 3,000 a second and a holding time S whatever its shape, the number out at once is Poisson with
 *     mean 3,000 x E[S] = 60 (the queue with no limit on servers): mean 60, variance 60. Samples 0.1 s apart are almost independent
 *     (exponential holding correlates them by e^-5 = 0.0067, which inflates the variance of a mean by 1.4 percent). With K = 10,000
 *     samples the mean is within 6 x sqrt(60 / K x 1.02) = 0.47 of 60; the sample variance has variance 3,600 x (2 / (K - 1) + 1 / (60 K)) =
 *     0.73, so it is within 6 x 0.85 = 5.2 of 60. Of the sum, P(N <= 60) = 1/2 + (2/3) / sqrt(2 pi 60) = 0.534, so a pool of exactly
 *     60 finds demand above it P(N > 60) = 0.466 of the time (band 0.455 to 0.478): the margin the page asks for is not optional. The margin
 *     for 1 moment in 1,000: z = 3.09, c = 60 + 3.09 sqrt(60) + (z^2 - 1) / 6 = 60 + 23.9 + 1.4 = 85.4, so the smallest pool is 84 to 87,
 *     that is about 40 percent over the average of 60.
 *  4. A pool of c ids that turns away what it cannot serve (the loss share B, Erlang B; it does not depend on the shape of S). For c = a = 60:
 *     B = P(N = 60) / P(N <= 60) = (1 / sqrt(2 pi 60)) (1 - 1/720) / 0.534 = 0.0514 / 0.534 = 0.0963 (band 0.092 to 0.101); the simulated
 *     share for both shapes of S must be within 6 sqrt(B (1 - B) / (T / (2 S))) + 0.001 of the exact figure (one correlation time is
 *     about S, so T / 2S independent samples). For the slow case c = 60, a = 1,500: no more than 60 can be carried, so B >= 1 - 60 / 1,500 =
 *     0.96, and the idle ids are about (c/a) / (1 - c/a) = 0.0417 on average, so B = 1 - (60 - 0.0416) / 1,500 = 0.96003 (band 0.9600 to
 *     0.9601): a pool of 60 turns 96 requests in 100 away, "empty within a moment".
 *  5. Leak. Each use gives its id back with chance 1 - p; the pool is empty at the c-th leak, after a negative binomial number of uses with
 *     mean c / p and standard deviation sqrt(c (1 - p)) / p. For c = 60, p = 0.01: mean 6,000 uses (2 s at 3,000 a second), sd 771;
 *     the mean of 200 runs is within 6 x 771 / sqrt(200) = 327 of 6,000. At every step free ids + lost ids = 60.
 */
public class BkResourcePool {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-resource-pool " + why);
            System.exit(1);
        }
    }

    /** The second model: an array of flags and a scan for the first one that is free. */
    static final class Scan {
        final boolean[] taken;

        Scan(int n) { taken = new boolean[n + 1]; }

        int take() {
            for (int i = 1; i < taken.length; i++) if (!taken[i]) { taken[i] = true; return i; }
            return -1;
        }

        void give(int id) { taken[id] = false; }
    }

    /** A fixed set of ids 1..n and a min-heap of the free ones. */
    static final class HeapSet {
        final PriorityQueue<Integer> free = new PriorityQueue<>();

        HeapSet(int n) { for (int i = 1; i <= n; i++) free.add(i); }

        int take() { Integer id = free.poll(); return id == null ? -1 : id; }

        void give(int id) { free.add(id); }
    }

    /** Ids made on demand. Policy 0: lowest free (heap). 1: last one back first (stack). 2: never reuse (the broken pool). */
    static final class Grow {
        final int policy;
        int made = 0;
        final PriorityQueue<Integer> heap = new PriorityQueue<>();
        final ArrayDeque<Integer> stack = new ArrayDeque<>();

        Grow(int policy) { this.policy = policy; }

        int take() {
            if (policy == 0 && !heap.isEmpty()) return heap.poll();
            if (policy == 1 && !stack.isEmpty()) return stack.pop();
            return ++made;
        }

        void give(int id) {
            if (policy == 0) heap.add(id);
            else if (policy == 1) stack.push(id);
        }
    }

    /** Rooms made for meetings [start, end) taken in the order of their starts. Sets doubled[0] if a room is given out while it is in use. */
    static int roomsByPool(int[][] meetings, int policy, boolean[] doubled) {
        int[][] s = meetings.clone();
        Arrays.sort(s, (x, y) -> x[0] != y[0] ? Integer.compare(x[0], y[0]) : Integer.compare(x[1], y[1]));
        Grow g = new Grow(policy);
        PriorityQueue<int[]> busy = new PriorityQueue<>((x, y) -> Integer.compare(x[0], y[0]));   // {end, room}
        Set<Integer> inUse = new HashSet<>();
        for (int[] m : s) {
            while (!busy.isEmpty() && busy.peek()[0] <= m[0]) {
                int room = busy.poll()[1];
                inUse.remove(room);
                g.give(room);
            }
            int room = g.take();
            if (!inUse.add(room)) doubled[0] = true;
            busy.add(new int[]{m[1], room});
        }
        return g.made;
    }

    /** The second model: the most meetings that cover one whole-number instant. */
    static int mostAtOneMoment(int[][] meetings, int horizon) {
        int best = 0;
        for (int t = 0; t <= horizon; t++) {
            int c = 0;
            for (int[] m : meetings) if (m[0] <= t && t < m[1]) c++;
            best = Math.max(best, c);
        }
        return best;
    }

    /** Samples of the number out at once when the pool has no limit: Poisson arrivals, fixed or exponential holding. */
    static int[] demand(double lambda, double meanHold, boolean exponential, int samples, double step, double t0, long seed) {
        Random rnd = new Random(seed);
        int[] diff = new int[samples + 2];
        double end = t0 + samples * step, t = 0;
        while (true) {
            t += -Math.log(1 - rnd.nextDouble()) / lambda;
            if (t >= end) break;
            double hold = exponential ? -Math.log(1 - rnd.nextDouble()) * meanHold : meanHold;
            long first = Math.max(0, (long) Math.ceil((t - t0) / step));
            long last = Math.min(samples - 1, (long) Math.ceil((t + hold - t0) / step) - 1);
            if (first <= last) { diff[(int) first]++; diff[(int) last + 1]--; }
        }
        int[] n = new int[samples];
        int cur = 0;
        for (int k = 0; k < samples; k++) { cur += diff[k]; n[k] = cur; }
        return n;
    }

    /** Poisson probabilities 0..max for the given mean. */
    static double[] poisson(double mean, int max) {
        double[] p = new double[max + 1];
        p[0] = Math.exp(-mean);
        for (int k = 1; k <= max; k++) p[k] = p[k - 1] * mean / k;
        return p;
    }

    /** Erlang B by the recursion B(k) = a B(k-1) / (k + a B(k-1)). */
    static double erlangB(int c, double a) {
        double b = 1;
        for (int k = 1; k <= c; k++) b = a * b / (k + a * b);
        return b;
    }

    /** The share of arrivals turned away by a pool of c ids; arrivals before warm are not counted. */
    static double blockedShare(int c, double lambda, double meanHold, boolean exponential, double seconds, double warm, long seed) {
        Random rnd = new Random(seed);
        PriorityQueue<Double> out = new PriorityQueue<>();
        double t = 0;
        long n = 0, blocked = 0;
        while (true) {
            t += -Math.log(1 - rnd.nextDouble()) / lambda;
            if (t >= seconds) break;
            while (!out.isEmpty() && out.peek() <= t) out.poll();
            boolean counted = t >= warm;
            if (counted) n++;
            if (out.size() >= c) { if (counted) blocked++; continue; }
            out.add(t + (exponential ? -Math.log(1 - rnd.nextDouble()) * meanHold : meanHold));
        }
        return blocked / (double) n;
    }

    /** Uses until a pool of c ids is empty when each use loses its id with chance p. Sets bad[0] if free + lost is ever not c. */
    static long usesToEmpty(int c, double p, Random rnd, boolean[] bad) {
        int free = c, lost = 0;
        long uses = 0;
        while (free > 0) {
            free--;                          // an id goes out
            uses++;
            if (rnd.nextDouble() < p) lost++; else free++;
            if (free + lost != c) bad[0] = true;
        }
        return uses;
    }

    public static void main(String[] args) {
        // 1. the lowest free id: the heap against the scan, then the stack
        Random r1 = new Random(11);
        HeapSet heap = new HeapSet(50);
        Scan scan = new Scan(50);
        List<Integer> out = new ArrayList<>();
        boolean same = true, sawFull = false;
        for (int i = 0; i < 20000; i++) {
            if (r1.nextBoolean() || out.isEmpty()) {
                int a = heap.take(), b = scan.take();
                if (a != b) same = false;
                if (a == -1) sawFull = true; else out.add(a);
            } else {
                int id = out.remove(r1.nextInt(out.size()));
                heap.give(id);
                scan.give(id);
            }
        }
        need(same, "the min-heap and the scan of flags must hand out the same id every time");
        need(sawFull, "the random run must have emptied the 50 ids at least once, or it did not test an empty pool");
        Grow lowest = new Grow(0), stack = new Grow(1);
        for (Grow g : new Grow[]{lowest, stack}) { g.take(); g.take(); g.take(); g.give(1); g.give(3); }
        int nextLowest = lowest.take(), nextStack = stack.take();
        need(nextLowest == 1 && nextStack == 3, "ids 1, 2, 3 out, then 1 and 3 back: the heap gives 1 and the stack gives 3, but " + nextLowest + " and " + nextStack);

        // 2. rooms for meetings: the pool against the most at one moment
        int[][][] cases = {
            {{0, 30}, {5, 10}, {15, 20}}, {{7, 10}, {2, 4}}, {{0, 10}, {10, 20}},
            {{0, 10}, {0, 10}, {0, 10}, {0, 10}, {0, 10}},
            {{0, 10}, {10, 20}, {20, 30}, {30, 40}, {40, 50}, {50, 60}, {60, 70}, {70, 80}, {80, 90}, {90, 100}}
        };
        int[] want = {2, 1, 1, 5, 1}, wantNever = {3, 2, 2, 5, 10};
        boolean[] doubled = new boolean[1];
        boolean handOk = true, neverOk = true;
        for (int i = 0; i < cases.length; i++) {
            if (roomsByPool(cases[i], 0, doubled) != want[i] || roomsByPool(cases[i], 1, doubled) != want[i]) handOk = false;
            if (mostAtOneMoment(cases[i], 100) != want[i]) handOk = false;
            if (roomsByPool(cases[i], 2, doubled) != wantNever[i]) neverOk = false;
        }
        need(handOk, "rooms for the five hand cases must be 2, 1, 1, 5, 1 by the heap, the stack and the count at one moment");
        need(neverOk, "a pool that never reuses a room makes one per meeting: 3, 2, 2, 5, 10");
        Random r2 = new Random(22);
        boolean roomsOk = true;
        int lists = 2000, mostRooms = 0;
        for (int i = 0; i < lists; i++) {
            int n = 1 + r2.nextInt(60);
            int[][] m = new int[n][];
            for (int j = 0; j < n; j++) { int s = r2.nextInt(100); m[j] = new int[]{s, s + 1 + r2.nextInt(30)}; }
            int moment = mostAtOneMoment(m, 140);
            mostRooms = Math.max(mostRooms, moment);
            if (roomsByPool(m, 0, doubled) != moment || roomsByPool(m, 1, doubled) != moment || roomsByPool(m, 2, doubled) != n) roomsOk = false;
        }
        need(roomsOk, "on 2,000 random lists the heap and the stack must make as many rooms as the most at one moment, and the pool that never reuses one per meeting");
        need(!doubled[0], "no room may be given out while it is in use");
        notes.append(String.format("rooms: hand cases %s by heap, stack and count; 2,000 random lists agree (most rooms needed %d)%n", Arrays.toString(want), mostRooms));

        // 3. Little's law and the demand around the average
        need(Math.abs(3000 * 0.02 - 60) < 1e-9 && Math.abs(3000 * 0.5 - 1500) < 1e-9, "3,000 a second x 0.02 s = 60 and x 0.5 s = 1,500");
        double[] pm = poisson(60, 400);
        double tail60 = 0;
        for (int k = 61; k <= 400; k++) tail60 += pm[k];
        need(tail60 > 0.455 && tail60 < 0.478, "P(N > 60) for Poisson 60 should be about 0.466, but " + tail60);
        int margin = 60;
        double tail = 0;
        for (int k = margin + 1; k <= 400; k++) tail += pm[k];
        while (tail > 0.001) { margin++; tail -= pm[margin]; }
        need(margin >= 84 && margin <= 87, "the smallest pool that is short 1 moment in 1,000 should be 84 to 87, but " + margin);
        notes.append(String.format("demand is Poisson with mean 60: short at a pool of 60 %.4f of the time; 1 in 1,000 needs %d ids (%.0f%% over the average)%n", tail60, margin, 100.0 * (margin - 60) / 60));
        final int K = 10000;
        for (int shape = 0; shape < 2; shape++) {
            int[] n = demand(3000, 0.02, shape == 1, K, 0.1, 1.0, 300L + shape);
            double sum = 0, sq = 0;
            int above = 0;
            for (int v : n) { sum += v; if (v > 60) above++; }
            double mean = sum / K;
            for (int v : n) sq += (v - mean) * (v - mean);
            double var = sq / (K - 1), frac = above / (double) K;
            String name = shape == 0 ? "fixed" : "exponential";
            need(Math.abs(mean - 60) <= 6 * Math.sqrt(60.0 / K * 1.02), name + " holding: the mean out at once should be 60, but " + mean);
            need(Math.abs(var - 60) <= 5.2, name + " holding: the variance of the number out should be 60, but " + var);
            need(Math.abs(frac - tail60) <= 6 * Math.sqrt(tail60 * (1 - tail60) / K * 1.02) + 0.001, name + " holding: the share above 60 should be " + tail60 + ", but " + frac);
            notes.append(String.format("%s holding: mean out %.3f, variance %.2f, above 60 in %.4f of the samples%n", name, mean, var, frac));
        }

        // 4. the share turned away
        double b60 = erlangB(60, 60), b1500 = erlangB(60, 1500), b85 = erlangB(85, 60);
        need(b60 > 0.092 && b60 < 0.101, "a pool of 60 at an average of 60 out turns away about 0.0963, but " + b60);
        need(b1500 > 0.9600 && b1500 < 0.9601, "a pool of 60 at an average of 1,500 turns away 0.96003, but " + b1500);
        int c001 = 60;
        while (erlangB(c001, 60) > 0.001) c001++;
        need(c001 >= 79 && c001 <= 85, "the smallest pool that turns away fewer than 1 in 1,000 should be 79 to 85, but " + c001);
        need(b85 < 0.001, "a pool of 85 should turn away under 1 in 1,000, but " + b85);
        double seconds = 800, warm = 1;
        double effective = (seconds - warm) / (2 * 0.02);
        double[] simulated = new double[2];
        for (int shape = 0; shape < 2; shape++) {
            simulated[shape] = blockedShare(60, 3000, 0.02, shape == 1, seconds, warm, 500L + shape);
            double sd = Math.sqrt(b60 * (1 - b60) / effective);
            need(Math.abs(simulated[shape] - b60) <= 6 * sd + 0.001, (shape == 0 ? "fixed" : "exponential") + " holding: the share turned away should be " + b60 + ", but " + simulated[shape]);
        }
        notes.append(String.format("pool of 60 at 60 out on average: exact share turned away %.4f; run, fixed holding %.4f, exponential %.4f%n", b60, simulated[0], simulated[1]));
        notes.append(String.format("pool of 60 at 1,500 out on average: %.5f turned away; smallest pool under 1 in 1,000 at 60: %d (B = %.5f at 85)%n", b1500, c001, b85));

        // 5. a leak
        Random r5 = new Random(55);
        boolean[] bad = new boolean[1];
        int runs = 200;
        double total = 0;
        for (int i = 0; i < runs; i++) total += usesToEmpty(60, 0.01, r5, bad);
        double mean = total / runs;
        need(!bad[0], "free ids + lost ids must always be 60");
        need(Math.abs(mean - 6000) <= 327, "60 ids and a leak of 1 use in 100: the pool should be empty after about 6,000 uses, but " + mean);
        notes.append(String.format("leak of 1 use in 100: empty after %.0f uses on average (%.2f s at 3,000 a second)%n", mean, mean / 3000));

        System.out.println("OK B-resource-pool checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
