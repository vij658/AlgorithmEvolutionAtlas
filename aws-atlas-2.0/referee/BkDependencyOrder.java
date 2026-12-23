// V1 · 2026-12-22 19:14 CST
import java.util.*;

/*
 * Referee for B-dependency-order: count the needs not yet finished, queue the steps at 0, lower the counts as steps finish, refuse a plan whose queue empties with steps left; with enough
 * workers a run takes as long as the longest chain (12 steps of 5 minutes: 60 minutes one by one, 4 x 5 = 20 with a longest chain of 4).
 * Model: a plan is n steps and, for each step, the set of steps it needs (an edge u -> v means u before v), held as bit masks. The counting rule is the page's. A second view of the same
 * plans is a closure over the edges (which steps reach themselves, which are reached from them) and, for up to four steps, every ordering tried one by one. The run is an event queue: a
 * free worker takes a ready step at once, a step that fails releases nobody, time is whole minutes.
 * Not run, and why: the price of the scheduler and what a real service does with a failed step; the page's claim is the order and the time.
 * Bounds worked out before the first run (the run only confirms them):
 *  a. Every directed graph on n = 1 to 5 steps without self loops (1, 4, 64, 4,096, 1,048,576 of them). The counting rule gets all n steps through exactly when no step reaches itself (the
 *     closure), and the steps it leaves are exactly those on a cycle or reached from one. The acyclic ones number 1, 3, 25, 543, 29,281 (the known counts of labelled acyclic graphs). Trying
 *     every ordering for n <= 4 finds an order exactly for those, and as many as the subset count of the page's rule gives. Each ordering of the n steps is valid for 2 to the n (n - 1) / 2 graphs
 *     (any subset of its forward pairs), so over all acyclic graphs the valid orders add up to n! x 2^(n (n - 1) / 2): 1, 4, 48, 1,536, 122,880.
 *  b. Cycles. A ring of 12 steps, each needing the one before: nothing can start, 0 get through. The 12-step plan of c with one extra need (a step of the first level needs a step of the last
 *     level) closes a cycle through all four levels: the two other first-level steps get through and the other 10 are stuck.
 *  c. The plan of 12 steps in 4 levels of 3, each step needing all 3 steps of the level before, 5 minutes each. A level needs ceil(3 / w) rounds, so 4 x ceil(3 / w) x 5 minutes:
 *     w = 1, 2, 3, 4, 12 take 60, 40, 20, 20, 20. The longest chain is 4 steps, 20 minutes; the work is 60; both are lower bounds (w = 2 needs at least 30 and takes 40). Orderings that respect
 *     the needs: 3! in each of 4 levels, 6^4 = 1,296, out of 12! = 479,001,600 orderings, one in 369,600 (counted by subsets, not by that formula). A scheduler that ignores the needs starts
 *     all 12 at minute 0 and ends at minute 5, and each of the 27 needs (3 x 3 between each pair of levels) is broken.
 *  d. 300 seeded random plans of 12 steps (each pair i < j is a need with chance 1 in 4, durations 1 to 9 minutes) on w = 1, 2, 3, 4, 6, 12 workers: finish time T never beats the longest chain L
 *     nor the work W over w (w T >= W); it never exceeds the greedy limit W / w + (1 - 1/w) L, that is w T <= W + (w - 1) L; w = 1 gives T = W and w = 12 gives T = L exactly.
 *  e. A need left out. db (5) then table (5) then app (5) takes 15 minutes. With the need db -> table not written down, on 3 workers, table starts at 0 while db ends at 5, app ends at 10: 1 need is
 *     broken and the run looks 5 minutes faster than it can be.
 *  f. A step fails. On 12 workers fail the first step of each level of the plan in c. The steps that never start are the later levels, 9, 6, 3, 0; 3, 6, 9, 12 steps start and 2, 5, 8, 11 end well.
 *     A rerun that keeps the finished ones runs 10, 7, 4, 1 steps and the two runs execute 13 in all (n + 1: the failed step twice); a rerun from scratch runs 12 and the totals are 15, 18, 21, 24
 *     (2 n - the steps that never started).
 *  g. Order and state. S1: x = 1, S2: x = 2 x (needs S1), S3: y = y + 3, from x = y = 0. The 3 orders that respect the need all end at (2, 3); the other 3 end at (1, 3).
 */
public class BkDependencyOrder {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-dependency-order " + why);
            System.exit(1);
        }
    }

    /** The page's rule, from a set of steps already finished: returns the steps that got through (not counting the ones finished before). */
    static int counting(int n, int[] needs, int finishedBefore) {
        int[] count = new int[n];
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        for (int v = 0; v < n; v++) {
            if ((finishedBefore >> v & 1) != 0) continue;
            count[v] = Integer.bitCount(needs[v] & ~finishedBefore);
            if (count[v] == 0) queue.add(v);
        }
        int through = 0;
        while (!queue.isEmpty()) {
            int u = queue.poll();
            through |= 1 << u;
            for (int v = 0; v < n; v++) {
                if ((finishedBefore >> v & 1) != 0) continue;
                if ((needs[v] >> u & 1) != 0 && --count[v] == 0) queue.add(v);
            }
        }
        return through;
    }

    /** Which steps each step reaches along the needs, by Warshall's closure. */
    static int[] closure(int n, int[] needs) {
        int[] reach = new int[n];
        for (int v = 0; v < n; v++) for (int u = 0; u < n; u++) if ((needs[v] >> u & 1) != 0) reach[u] |= 1 << v;
        for (int k = 0; k < n; k++) for (int i = 0; i < n; i++) if ((reach[i] >> k & 1) != 0) reach[i] |= reach[k];
        return reach;
    }

    /** Orders of all n steps that respect every need, counted by subsets: ways[s] orders put the steps of s first. */
    static long orders(int n, int[] needs) {
        long[] ways = new long[1 << n];
        ways[0] = 1;
        for (int s = 1; s < (1 << n); s++) {
            long w = 0;
            for (int v = 0; v < n; v++) {
                int rest = s & ~(1 << v);
                if ((s >> v & 1) != 0 && (needs[v] & ~rest) == 0) w += ways[rest];
            }
            ways[s] = w;
        }
        return ways[(1 << n) - 1];
    }

    /** Every ordering tried one by one (n <= 5): how many respect every need. */
    static long tryAll(int n, int[] needs) {
        int[] perm = new int[n];
        for (int i = 0; i < n; i++) perm[i] = i;
        long[] valid = {0};
        permute(perm, 0, needs, valid);
        return valid[0];
    }

    static void permute(int[] perm, int k, int[] needs, long[] valid) {
        int n = perm.length;
        if (k == n) {
            int[] pos = new int[n];
            for (int i = 0; i < n; i++) pos[perm[i]] = i;
            for (int v = 0; v < n; v++) for (int u = 0; u < n; u++) if ((needs[v] >> u & 1) != 0 && pos[u] > pos[v]) return;
            valid[0]++;
            return;
        }
        for (int i = k; i < n; i++) {
            int t = perm[k]; perm[k] = perm[i]; perm[i] = t;
            permute(perm, k + 1, needs, valid);
            t = perm[k]; perm[k] = perm[i]; perm[i] = t;
        }
    }

    /** The run: a free worker takes a ready step at once; a failing step releases nobody. Returns the time of the last finish; start and finish are -1 for steps that never started. */
    static long run(int n, int[] dur, int[] needs, int workers, int failStep, long[] start, long[] finish) {
        int[] count = new int[n];
        ArrayDeque<Integer> ready = new ArrayDeque<>();
        for (int v = 0; v < n; v++) {
            count[v] = Integer.bitCount(needs[v]);
            start[v] = -1;
            finish[v] = -1;
            if (count[v] == 0) ready.add(v);
        }
        PriorityQueue<long[]> running = new PriorityQueue<>((a, b) -> a[0] != b[0] ? Long.compare(a[0], b[0]) : Long.compare(a[1], b[1]));
        long t = 0, last = 0;
        while (true) {
            while (!ready.isEmpty() && running.size() < workers) {
                int v = ready.poll();
                start[v] = t;
                running.add(new long[]{t + dur[v], v});
            }
            if (running.isEmpty()) break;
            long[] e = running.poll();
            t = e[0];
            int u = (int) e[1];
            finish[u] = t;
            last = Math.max(last, t);
            if (u == failStep) continue;
            for (int v = 0; v < n; v++) if ((needs[v] >> u & 1) != 0 && --count[v] == 0) ready.add(v);
        }
        return last;
    }

    /** The plan of c: 4 levels of 3 steps, each step needing all 3 of the level before. */
    static int[] layered() {
        int[] needs = new int[12];
        for (int v = 3; v < 12; v++) needs[v] = 7 << (3 * (v / 3 - 1));
        return needs;
    }

    static int[] fill(int n, int x) { int[] a = new int[n]; Arrays.fill(a, x); return a; }

    public static void main(String[] args) {
        // a. every directed graph on up to 5 steps
        long[] expectDags = {1, 3, 25, 543, 29_281};
        long fact = 1;
        for (int n = 1; n <= 5; n++) {
            fact *= n;
            int m = n * (n - 1);
            int[][] pairs = new int[m][2];
            int e = 0;
            for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) if (i != j) { pairs[e][0] = i; pairs[e][1] = j; e++; }
            int full = (1 << n) - 1;
            long dags = 0, sumOrders = 0;
            for (long mask = 0; mask < (1L << m); mask++) {
                int[] needs = new int[n];
                for (int k = 0; k < m; k++) if ((mask >> k & 1) != 0) needs[pairs[k][1]] |= 1 << pairs[k][0];
                int through = counting(n, needs, 0);
                int[] reach = closure(n, needs);
                boolean acyclic = true;
                int stuck = 0;
                for (int u = 0; u < n; u++) if ((reach[u] >> u & 1) != 0) { acyclic = false; stuck |= reach[u]; }
                need((through == full) == acyclic, "n = " + n + ", graph " + mask + ": the counting rule and the closure should agree on whether there is a cycle");
                need(through == (full & ~stuck), "n = " + n + ", graph " + mask + ": the steps left should be those on a cycle or reached from one");
                if (n <= 4) {
                    long tried = tryAll(n, needs);
                    need((tried > 0) == acyclic, "n = " + n + ", graph " + mask + ": some ordering should respect the needs exactly when there is no cycle");
                    if (acyclic) need(tried == orders(n, needs), "n = " + n + ", graph " + mask + ": trying every ordering should match the subset count");
                }
                if (acyclic) { dags++; sumOrders += orders(n, needs); }
            }
            long expectOrders = fact * (1L << (n * (n - 1) / 2));
            need(dags == expectDags[n - 1], "n = " + n + " should have " + expectDags[n - 1] + " acyclic graphs, but " + dags);
            need(sumOrders == expectOrders, "n = " + n + " should have " + expectOrders + " orders over all acyclic graphs, but " + sumOrders);
            notes.append("a. n = " + n + ": " + (1L << m) + " graphs, " + dags + " acyclic, " + sumOrders + " valid orders in all\n");
        }

        // b. cycles are refused before anything runs
        int[] ring = new int[12];
        for (int v = 0; v < 12; v++) ring[v] = 1 << ((v + 11) % 12);
        need(counting(12, ring, 0) == 0, "in a ring of 12 nothing should be able to start");
        int[] closed = layered();
        closed[0] |= 1 << 9;     // a first-level step needs a last-level step
        int through = counting(12, closed, 0);
        need(through == 0b110 && Integer.bitCount((~through) & 0xFFF) == 10, "with the extra need the other two first-level steps get through and 10 are stuck, but " + Integer.toBinaryString(through));
        need(counting(12, layered(), 0) == 0xFFF, "the clean plan should get all 12 through");
        notes.append("b. ring of 12: 0 start; the plan with one need closing a cycle: 2 get through, 10 stuck\n");

        // c. the plan of 12 steps
        int[] plan = layered();
        int[] five = fill(12, 5);
        long[] st = new long[12], fi = new long[12];
        long[] expectTime = {60, 40, 20, 20, 20};
        int[] workers = {1, 2, 3, 4, 12};
        for (int i = 0; i < workers.length; i++) {
            long t = run(12, five, plan, workers[i], -1, st, fi);
            long predicted = 4L * ((3 + workers[i] - 1) / workers[i]) * 5;
            need(predicted == expectTime[i], "the closed form should give " + expectTime[i] + " for " + workers[i] + " workers");
            need(t == expectTime[i], workers[i] + " workers should take " + expectTime[i] + " minutes, but " + t);
            need(t >= 20 && workers[i] * t >= 60, "the time should never beat the longest chain (20) or the work over the workers");
            for (int v = 3; v < 12; v++) for (int u = 0; u < 12; u++) if ((plan[v] >> u & 1) != 0) need(st[v] >= fi[u], "step " + v + " should not start before step " + u + " ends");
        }
        need(orders(12, plan) == 1_296, "the plan should have 1,296 valid orders, but " + orders(12, plan));
        long all = 1;
        for (int i = 2; i <= 12; i++) all *= i;
        need(all == 479_001_600L && all % 1_296 == 0 && all / 1_296 == 369_600, "one valid order in 369,600");
        need(orders(12, new int[12]) == all, "with no needs every one of the 12! orders should be valid");
        long ignore = run(12, five, new int[12], 12, -1, st, fi);
        int broken = 0;
        for (int v = 3; v < 12; v++) for (int u = 0; u < 12; u++) if ((plan[v] >> u & 1) != 0 && st[v] < fi[u]) broken++;
        need(ignore == 5 && broken == 27, "a scheduler that ignores the needs should end at 5 with 27 needs broken, but " + ignore + " and " + broken);
        notes.append("c. 12 steps in 4 levels: 60, 40, 20, 20, 20 minutes on 1, 2, 3, 4, 12 workers; 1,296 valid orders of 12!, one in 369,600; ignoring the needs breaks 27\n");

        // d. random plans against the bounds
        Random rnd = new Random(20261222L);
        int[] ws = {1, 2, 3, 4, 6, 12};
        long worstSlack = Long.MAX_VALUE;
        for (int round = 0; round < 300; round++) {
            int[] needs = new int[12];
            int[] dur = new int[12];
            for (int j = 0; j < 12; j++) {
                dur[j] = 1 + rnd.nextInt(9);
                for (int i = 0; i < j; i++) if (rnd.nextInt(4) == 0) needs[j] |= 1 << i;
            }
            long work = 0;
            long[] chain = new long[12];
            long longest = 0;
            for (int j = 0; j < 12; j++) {
                long best = 0;
                for (int i = 0; i < j; i++) if ((needs[j] >> i & 1) != 0) best = Math.max(best, chain[i]);
                chain[j] = best + dur[j];
                longest = Math.max(longest, chain[j]);
                work += dur[j];
            }
            for (int w : ws) {
                long t = run(12, dur, needs, w, -1, st, fi);
                need(t >= longest, "round " + round + ", w = " + w + ": the time " + t + " should not beat the longest chain " + longest);
                need(w * t >= work, "round " + round + ", w = " + w + ": the time " + t + " should not beat the work over the workers");
                need(w * t <= work + (w - 1) * longest, "round " + round + ", w = " + w + ": the time " + t + " should stay within the greedy limit");
                worstSlack = Math.min(worstSlack, work + (w - 1) * longest - w * t);
                if (w == 1) need(t == work, "one worker should take the whole work");
                if (w == 12) need(t == longest, "12 workers should take exactly the longest chain");
                for (int v = 0; v < 12; v++) for (int u = 0; u < 12; u++) if ((needs[v] >> u & 1) != 0) need(st[v] >= fi[u], "round " + round + ": step " + v + " should not start before step " + u + " ends");
            }
        }
        notes.append("d. 300 random plans of 12 steps on 1 to 12 workers: within the longest chain, the work and the greedy limit; tightest slack " + worstSlack + "\n");

        // e. a need left out
        {
            int[] dur = {5, 5, 5};
            int[] truth = {0, 1, 2};          // table needs db, app needs table
            int[] written = {0, 0, 2};        // db -> table not written down
            long t = run(3, dur, truth, 3, -1, st, fi);
            need(t == 15, "the true plan should take 15 minutes");
            long[] s2 = new long[3], f2 = new long[3];
            long t2 = run(3, dur, written, 3, -1, s2, f2);
            int brokenNeeds = 0;
            for (int v = 0; v < 3; v++) for (int u = 0; u < 3; u++) if ((truth[v] >> u & 1) != 0 && s2[v] < f2[u]) brokenNeeds++;
            need(t2 == 10 && brokenNeeds == 1 && s2[1] == 0 && f2[0] == 5, "with a need missing the run should take 10 minutes with 1 need broken, but " + t2 + " and " + brokenNeeds);
            notes.append("e. a need left out: 10 minutes instead of 15, table starts at 0 while db ends at 5\n");
        }

        // f. a step fails
        {
            int[] expectStarted = {3, 6, 9, 12};
            int[] expectBlocked = {9, 6, 3, 0};
            int[] expectRerun = {10, 7, 4, 1};
            int[] expectScratch = {15, 18, 21, 24};
            for (int level = 0; level < 4; level++) {
                int fail = 3 * level;
                run(12, five, plan, 12, fail, st, fi);
                int started = 0, blocked = 0, endedWell = 0, finishedMask = 0;
                for (int v = 0; v < 12; v++) {
                    if (st[v] >= 0) started++; else blocked++;
                    if (st[v] >= 0 && v != fail) { endedWell++; finishedMask |= 1 << v; }
                }
                need(started == expectStarted[level] && blocked == expectBlocked[level] && endedWell == expectStarted[level] - 1, "level " + level + ": started " + started + ", blocked " + blocked + ", ended well " + endedWell);
                int[] reach = closure(12, plan);
                int downstream = reach[fail];
                need(Integer.bitCount(downstream) == blocked, "level " + level + ": the steps that never start should be exactly those downstream of the failed step");
                for (int v = 0; v < 12; v++) if ((downstream >> v & 1) != 0) need(st[v] == -1, "step " + v + " needs the failed step and must not start");
                int rerun = Integer.bitCount(counting(12, plan, finishedMask));
                need(rerun == expectRerun[level] && rerun == 12 - endedWell, "level " + level + ": a rerun that keeps the finished ones should run " + expectRerun[level] + ", but " + rerun);
                need(started + rerun == 13, "level " + level + ": the two runs should execute 13 steps in all");
                need(started + 12 == expectScratch[level] && expectScratch[level] == 24 - blocked, "level " + level + ": a rerun from scratch should total " + expectScratch[level]);
            }
            notes.append("f. a failed step: later levels never start (9, 6, 3, 0); a rerun that keeps the finished ones totals 13 executions, from scratch 15, 18, 21, 24\n");
        }

        // g. order and state
        {
            int[][] orders = {{1, 2, 3}, {1, 3, 2}, {3, 1, 2}, {2, 1, 3}, {2, 3, 1}, {3, 2, 1}};
            int right = 0, wrong = 0;
            for (int[] o : orders) {
                int x = 0, y = 0;
                int posS1 = -1, posS2 = -1;
                for (int i = 0; i < 3; i++) {
                    if (o[i] == 1) { x = 1; posS1 = i; }
                    if (o[i] == 2) { x = 2 * x; posS2 = i; }
                    if (o[i] == 3) y = y + 3;
                }
                if (posS1 < posS2) { right++; need(x == 2 && y == 3, "an order that respects the need should end at (2, 3), but (" + x + ", " + y + ")"); }
                else { wrong++; need(x == 1 && y == 3, "an order that breaks the need should end at (1, 3), but (" + x + ", " + y + ")"); }
            }
            need(right == 3 && wrong == 3, "3 orders should respect the need and 3 break it");
            notes.append("g. 6 orders of three steps: the 3 that respect the need end at (2, 3), the other 3 at (1, 3)\n");
        }

        System.out.println("OK B-dependency-order checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
