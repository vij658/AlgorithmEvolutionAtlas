// V1 · 2026-12-21 18:45 CST
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Referee for Q08, serial work caps speed-up.
 * Model: a job of unit tasks with dependencies (a serial chain plus tasks that can run side by side), run step by step
 * on n workers by a greedy scheduler that starts every ready task it has a worker for.
 */
public class Q08SpeedUp {
    static long checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL Q08 " + what);
            System.exit(1);
        }
        checks++;
    }

    /** Simulates the schedule and returns the finish time in steps. deps.get(i) lists the tasks task i waits for. */
    static int schedule(List<int[]> deps, int workers) {
        int m = deps.size();
        int[] doneAt = new int[m];
        java.util.Arrays.fill(doneAt, -1);
        int finished = 0, step = 0;
        while (finished < m) {
            int used = 0;
            List<Integer> startNow = new ArrayList<>();
            for (int i = 0; i < m && used < workers; i++) {
                if (doneAt[i] >= 0) continue;
                boolean ready = true;
                for (int d : deps.get(i)) if (doneAt[d] < 0 || doneAt[d] > step) { ready = false; break; }
                if (ready) { startNow.add(i); used++; }
            }
            step++;
            for (int i : startNow) { doneAt[i] = step; finished++; }
        }
        return step;
    }

    /** Longest chain of dependent tasks, by dynamic programming over task order (deps always point to earlier tasks). */
    static int criticalPath(List<int[]> deps) {
        int[] len = new int[deps.size()];
        int best = 0;
        for (int i = 0; i < deps.size(); i++) {
            len[i] = 1;
            for (int d : deps.get(i)) len[i] = Math.max(len[i], len[d] + 1);
            best = Math.max(best, len[i]);
        }
        return best;
    }

    public static void main(String[] args) {
        // shape 1: s serial tasks, then p tasks that each wait for the chain and nothing else
        for (int s = 1; s <= 12; s++) {
            for (int p = 0; p <= 60; p += 3) {
                List<int[]> deps = new ArrayList<>();
                for (int i = 0; i < s; i++) deps.add(i == 0 ? new int[0] : new int[] {i - 1});
                for (int j = 0; j < p; j++) deps.add(new int[] {s - 1});
                int total = s + p;
                for (int n : new int[] {1, 2, 3, 4, 5, 7, 8, 16, 61, 1000}) {
                    long finish = schedule(deps, n);
                    // speed-up = total / finish. Formula: total / (s + p/n). Compare cross-multiplied, in integers.
                    long formulaDenTimesN = (long) s * n + p;              // n * (s + p/n)
                    check(finish * n >= formulaDenTimesN, "s=" + s + " p=" + p + " n=" + n + " beat the speed-up formula");
                    check((finish * n == formulaDenTimesN) == (p % n == 0), "s=" + s + " p=" + p + " n=" + n + " matches the formula only when n divides p");
                    check(finish == s + (p + n - 1) / n, "s=" + s + " p=" + p + " n=" + n + " finish " + finish);
                    // cap: speed-up total/finish never above total/s, and strictly below it while any parallel work is left
                    check(finish >= s, "finished before the serial part");
                    if (p > 0) check(finish > s, "no worker count removed the parallel work entirely");
                }
                check(schedule(deps, 1) == total, "one worker did not take the whole job");
            }
        }

        // shape 2: random jobs where free tasks hang off random points of the chain; the cap is total over the critical path
        Random rnd = new Random(20261221L);
        for (int trial = 0; trial < 400; trial++) {
            int s = 1 + rnd.nextInt(15), p = rnd.nextInt(120);
            List<int[]> deps = new ArrayList<>();
            for (int i = 0; i < s; i++) deps.add(i == 0 ? new int[0] : new int[] {i - 1});
            for (int j = 0; j < p; j++) deps.add(rnd.nextBoolean() ? new int[0] : new int[] {rnd.nextInt(s)});
            int total = s + p, path = criticalPath(deps);
            for (int n = 1; n <= 40; n += 1 + rnd.nextInt(5)) {
                int finish = schedule(deps, n);
                check(finish >= path, "trial " + trial + " n=" + n + " beat the critical path");
                check((long) finish * n >= total, "trial " + trial + " n=" + n + " beat perfect sharing");
            }
            check(schedule(deps, total) == path, "trial " + trial + " unlimited workers did not reach the critical path");
        }
        System.out.println("OK Q08 checks=" + checks);
    }
}
