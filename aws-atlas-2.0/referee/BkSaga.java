// V1 · 2026-12-22 07:22 CST
import java.util.*;

/**
 * Referee for B-saga: a task is split into steps t1 to tn, each with a compensation; when step k fails the earlier
 * ones are undone, last first; every step and compensation is safe to repeat; the step that cannot be undone goes last.
 * Checked here:
 *  1. DR-160 and DR-161: with each step succeeding 99 times in 100, a run of 5 steps needs compensation 1 - 0.99^5 = 4.9
 *     percent of the time and a run of 10 steps 9.6 percent (4,000,000 seeded runs each, within 6 sigma of the value
 *     worked out before the run);
 *  2. every way step k can go wrong, for 3 to 5 steps: a clean failure (nothing done), and a timeout, which is either
 *     "done but the reply was lost" or "not done" (D02: the caller cannot tell). The page's rule compensates k - 1 down
 *     to 1; that leaves the effect of step k behind exactly when the timeout hid a step that was done (n cases of 3n).
 *     Compensating k down to 1, each compensation safe to run when its step was never done, leaves nothing in all 3n;
 *  3. repeats (D07): a compensation message that arrives twice refunds twice when it adds to a balance, and exactly once
 *     when it is keyed by the saga and step (30 percent of 100,000 runs get the message twice, seeded);
 *  4. the step that cannot be undone, such as an email: with it at position p of n and each step failing with chance q,
 *     the chance that it has gone out in a run that is then rolled back is (1 - q)^p - (1 - q)^n by the closed form, matches
 *     the sum over where the run fails, matches the seeded runs, and is exactly 0 when it is last;
 *  5. the order of the compensations: with each step standing on the one before it, every order of undoing 2 to 6 steps
 *     is tried (up to 720); exactly one leaves nothing standing on a gap, and it is last first.
 */
public class BkSaga {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-saga " + why);
            System.exit(1);
        }
    }

    enum Way { CLEAN_FAILURE, TIMEOUT_DONE, TIMEOUT_NOT_DONE }

    /**
     * Steps 1 to k - 1 succeed, step k goes wrong in the given way, and the compensations run, last first. Policy 0 is the
     * page's rule (compensate k - 1 down to 1), policy 1 compensates k down to 1; a compensation cancels the effect if it
     * exists and does nothing if it does not. Returns the number of effects left; the order of the compensations is added
     * to the list.
     */
    static int effectsLeft(int n, int k, Way way, int policy, List<Integer> order) {
        boolean[] done = new boolean[n + 1];
        for (int i = 1; i < k; i++) done[i] = true;
        if (way == Way.TIMEOUT_DONE) done[k] = true;
        for (int i = policy == 0 ? k - 1 : k; i >= 1; i--) { done[i] = false; order.add(i); }
        int left = 0;
        for (int i = 1; i <= n; i++) if (done[i]) left++;
        return left;
    }

    public static void main(String[] args) {
        Random rnd = new Random(1614L);

        // 1. DR-160 and DR-161
        for (int n : new int[]{5, 10}) {
            double p = 1 - Math.pow(0.99, n);
            final int runs = 4_000_000;
            long compensated = 0;
            for (int r = 0; r < runs; r++) {
                boolean failed = false;
                for (int i = 0; i < n && !failed; i++) if (rnd.nextInt(100) == 0) failed = true;
                if (failed) compensated++;
            }
            double mean = runs * p, sd = Math.sqrt(runs * p * (1 - p));
            need(Math.abs(compensated - mean) <= 6 * sd, n + " steps: runs needing compensation " + compensated + " should be near " + mean);
            notes.append(n + " steps: " + String.format("%.2f", 100.0 * compensated / runs) + " percent of runs need compensation (expected " + String.format("%.2f", 100 * p) + ")\n");
        }
        need(Math.round(1000 * (1 - Math.pow(0.99, 5))) == 49 && Math.round(1000 * (1 - Math.pow(0.99, 10))) == 96, "DR-160 and DR-161: 4.9 and 9.6 percent");

        // 2. every way step k can go wrong
        int badPage = 0, badKtoOne = 0, cases = 0;
        for (int n = 3; n <= 5; n++) {
            for (int k = 1; k <= n; k++) {
                for (Way way : Way.values()) {
                    cases++;
                    List<Integer> page = new ArrayList<>(), full = new ArrayList<>();
                    int left0 = effectsLeft(n, k, way, 0, page), left1 = effectsLeft(n, k, way, 1, full);
                    need((left0 == 1) == (way == Way.TIMEOUT_DONE), "n = " + n + ", k = " + k + ", " + way + ": the page's rule should leave an effect exactly when the timeout hid a step that was done");
                    if (left0 > 0) badPage++;
                    if (left1 > 0) badKtoOne++;
                    for (int i = 1; i < page.size(); i++) need(page.get(i) < page.get(i - 1), "compensations should run last first");
                    for (int i = 1; i < full.size(); i++) need(full.get(i) < full.get(i - 1), "compensations should run last first");
                }
            }
        }
        need(badPage == 3 + 4 + 5 && badKtoOne == 0 && cases == 3 * (3 + 4 + 5), "the page's rule should leave an effect in " + (3 + 4 + 5) + " of " + 3 * (3 + 4 + 5) + " cases and the longer rule in none, but " + badPage + " and " + badKtoOne);
        notes.append("steps 1 to k - 1 compensated: effect of step k left in " + badPage + " of " + cases + " cases (exactly the timeouts that hid a step that was done); steps 1 to k compensated: 0\n");

        // 3. a compensation message that arrives twice
        long wrongPlain = 0, wrongKeyed = 0;
        final int sagas = 100_000;
        long twice = 0;
        for (int s = 0; s < sagas; s++) {
            long plain = -100, keyed = -100;                           // the payment took 100; the refund should bring each back to 0
            Set<String> seen = new HashSet<>();
            int arrivals = rnd.nextInt(100) < 30 ? 2 : 1;
            if (arrivals == 2) twice++;
            for (int d = 0; d < arrivals; d++) {
                plain += 100;
                if (seen.add("saga-" + s + "-c3")) keyed += 100;
            }
            if (plain != 0) wrongPlain++;
            if (keyed != 0) wrongKeyed++;
        }
        need(wrongPlain == twice && twice > 0, "a refund that adds each time it arrives should be wrong exactly when the message came twice");
        need(wrongKeyed == 0, "a refund keyed by saga and step should always be right, but was wrong " + wrongKeyed + " times");
        double meanTwice = 0.3 * sagas, sdTwice = Math.sqrt(sagas * 0.3 * 0.7);
        need(Math.abs(twice - meanTwice) <= 6 * sdTwice, "the share of repeated messages should be 30 percent");
        notes.append("repeat of a compensation: " + wrongPlain + " of " + sagas + " sagas refund twice when it adds each time, " + wrongKeyed + " when keyed by saga and step\n");

        // 4. the step that cannot be undone
        double q = 0.01;
        final int n = 5;
        for (int p = 1; p <= n; p++) {
            double closed = Math.pow(1 - q, p) - Math.pow(1 - q, n);
            double sum = 0;
            for (int k = p + 1; k <= n; k++) sum += q * Math.pow(1 - q, k - 1);       // the run fails at step k, after the irreversible step p
            need(Math.abs(closed - sum) < 1e-12, "position " + p + ": the closed form should equal the sum over where the run fails");
            final int runs = 4_000_000;
            long gone = 0;
            for (int r = 0; r < runs; r++) {
                int failsAt = 0;
                for (int i = 1; i <= n && failsAt == 0; i++) if (rnd.nextInt(100) == 0) failsAt = i;
                if (failsAt > p) gone++;                                // the step went out and the run was rolled back
            }
            double mean = runs * closed, sd = Math.sqrt(runs * closed * (1 - closed));
            need(Math.abs(gone - mean) <= 6 * sd + 1e-9, "position " + p + ": runs with a sent email rolled back " + gone + " should be near " + mean);
            if (p == n) need(gone == 0 && closed == 0, "with the irreversible step last nothing can fail after it");
            notes.append("irreversible step at position " + p + " of " + n + ": " + String.format("%.3f", 100.0 * gone / runs) + " percent of runs roll back after it has gone out\n");
        }

        // 5. the order of the compensations: each step stands on the one before it (the room is held under the seat's
        // booking), so a step may be undone only when every step standing on it is already gone. Every order of undoing
        // 2 to 6 steps is tried; last first is the only one that never leaves a step standing on one already undone.
        long factorial = 1;
        for (int m = 2; m <= 6; m++) {
            factorial *= m;
            int[] order = new int[m];
            for (int i = 0; i < m; i++) order[i] = i;
            long all = 0, clean = 0;
            boolean reverseIsClean = false;
            do {
                all++;
                boolean[] stands = new boolean[m];
                Arrays.fill(stands, true);
                boolean ok = true;
                for (int idx = 0; idx < m; idx++) {
                    int undo = order[idx];
                    stands[undo] = false;
                    if (undo + 1 < m && stands[undo + 1]) ok = false;      // step undo + 1 is still there, standing on a gap
                }
                if (ok) {
                    clean++;
                    boolean lastFirst = true;
                    for (int idx = 0; idx < m; idx++) if (order[idx] != m - 1 - idx) lastFirst = false;
                    reverseIsClean = lastFirst;
                }
            } while (nextPermutation(order));
            need(all == factorial, m + " steps: all " + factorial + " orders should be tried, but " + all);
            need(clean == 1 && reverseIsClean, m + " steps: exactly one order should be clean and it should be last first, but " + clean + " are clean");
            notes.append(m + " steps, each standing on the one before: " + clean + " of " + all + " orders of undoing leaves nothing standing on a gap (last first)\n");
        }

        System.out.println("OK B-saga checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }

    static boolean nextPermutation(int[] a) {
        int i = a.length - 2;
        while (i >= 0 && a[i] >= a[i + 1]) i--;
        if (i < 0) return false;
        int j = a.length - 1;
        while (a[j] <= a[i]) j--;
        int t = a[i]; a[i] = a[j]; a[j] = t;
        for (int l = i + 1, r = a.length - 1; l < r; l++, r--) { t = a[l]; a[l] = a[r]; a[r] = t; }
        return true;
    }
}
