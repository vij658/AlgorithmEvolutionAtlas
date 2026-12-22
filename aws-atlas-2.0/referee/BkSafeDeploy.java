// V1 · 2026-12-22 16:56 CST
import java.util.*;

/**
 * Referee for B-safe-deploy: a bad build costs its share of the traffic times its error rate, a rollout in steps keeps the
 * share small while the signal is read, and a format change needs two releases so that a rollback finds records it can read.
 * Model: 1,000 requests a second; the new build fails a tenth of the requests that reach it (p = 0.1); a step trips its
 * signal when the new build has failed 3 requests (c = 3) in that step; a rollback takes 60 seconds, during which the
 * build still serves its share. Bounds worked out before the first run (the run only confirms them):
 *  a. Routing request i to the new build when i mod 100 < s, and failing every tenth request that reaches it, makes
 *     exactly s x 1,000 of 100,000 requests land on it and s x 100 of them fail: s x 100 / 100,000 = s / 1,000, for every
 *     whole percent s from 1 to 100 (0.1 percent at 1, 1 percent at 10, 10 percent at 100: the page's numbers, DR-168).
 *     With random routing and random failure the count of failures is Binomial(N, s x p): mean N x s x p, and within six
 *     standard deviations sqrt(N x s x p x (1 - s x p)) of it.
 *  b. Four steps held 15 minutes each last 60 minutes, and the first step exposes 1/100 of the traffic the last one does.
 *  c. The first failure of a build that fails a tenth of its requests comes after a Geometric number of requests, mean 10
 *     and standard deviation sqrt(0.9) / 0.1 = 9.49; at 1 percent of 1,000 requests a second that is 10 requests, one second,
 *     which is 1 / (share x rate x request rate) with the share counted as requests (0.01 x 0.1 x 1,000 = 1 a second).
 *  d. A step of 1 percent that lasts H seconds sees 10 H requests; it passes without tripping when at most 2 of them fail,
 *     with probability P(Binomial(10 H, 0.1) <= 2): 0.9298 for H = 1, 0.4114 for H = 3 and 0.0530 for H = 6 (sums of three
 *     terms worked out by hand: 0.34868 + 0.38742 + 0.19371, 0.04239 + 0.14130 + 0.22766 and 0.00180 + 0.01198 + 0.03927).
 *     Counts of passes in 20,000 seeded steps lie within six standard deviations of 20,000 x P.
 *     Held 15 minutes (9,000 requests) the pass probability is below e^-900: its largest term is 9,000 choose 2 x 0.1^2 x
 *     0.9^8,998 = e^(17.5 - 4.6 - 948.0), so a step that long cannot let the build through.
 *  e. Blast radius. The failures before the signal plus those during the rollback: with the trip after 3 failures and the
 *     rollback at the same share, a staged rollout stopped at 1 percent suffers T + 60 failures where T, the number of one-second
 *     ticks to reach 3 failures at about 1 a second, is between 3 and 12 (a tick adds at most 10), so its mean lies in [63, 72];
 *     the same build released to everyone at once trips in the first tick (100 failures) and then fails 100 a second for 60
 *     seconds: mean 6,100, with standard deviation sqrt(5,490) = 74 over a run, so the mean of 400 runs lies within 23 of it;
 *     the staged mean of 400 runs lies in [63 - 2.6, 72 + 2.6] (its variance is at most 54 + 20.25 = 74.25, six standard
 *     deviations of a mean of 400 are 2.6). The ratio of the two means therefore lies in [6,077 / 74.6, 6,123 / 60.4] = [81, 102]:
 *     the exposure is exactly 100 times smaller, the failures about that, a little less because the signal has to see 3
 *     failures first. If every step is held only one second, a 1 percent step passes with probability 0.9298 and the build is
 *     stopped at 10 percent, which costs at least 600 failures in the rollback, so the mean is at least 0.9298 x 600 + 0.0702 x 63 =
 *     562, and with six standard deviations of the mean of 400 runs (about 42) not below 520; at most 0.9298 x 702 + 0.0702 x 72
 *     = 658 plus 42, so within [520, 700].
 *  f. A format change as a chain of releases: a release can be rolled back to the one before it only if that one can read
 *     every shape that has been written. In one release (reads and writes the new shape at once) the old build, which reads
 *     only the old shape, cannot read what the new one wrote, so once the new build has written a record it cannot be rolled
 *     back at all; in two releases (first read both and write the old shape, then write the new one) the newest build can always
 *     be rolled back one step. A search over every deploy, write and rollback move confirms this, and shows the limit: one more
 *     step back, from the first release to the original, is stuck after the new shape has been written.
 * Left out: that people choose steps and hold times, and the vendor's own deployment options.
 */
public class BkSafeDeploy {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-safe-deploy " + why);
            System.exit(1);
        }
    }

    static final int RATE = 1_000;                              // requests a second
    static final double BUG = 0.1;                              // share of its requests the new build fails
    static final int TRIP = 3;                                  // failures that trip a step
    static final int ROLLBACK = 60;                             // seconds a rollback takes

    static int binomial(Random rnd, int n, double p) {
        int k = 0;
        for (int i = 0; i < n; i++) if (rnd.nextDouble() < p) k++;
        return k;
    }

    /** P(Binomial(n, p) <= k), by the recurrence of the terms. */
    static double cdf(int n, double p, int k) {
        double term = Math.pow(1 - p, n), sum = term;
        for (int i = 1; i <= k; i++) { term *= (double) (n - i + 1) / i * p / (1 - p); sum += term; }
        return sum;
    }

    /** Failures of one rollout: shares in whole percent per step (the build is rolled back at the first tripped step), each step held hold seconds. */
    static long rollout(Random rnd, int[] shares, int hold) {
        long failures = 0;
        for (int share : shares) {
            int perTick = RATE * share / 100;
            long stepFailures = 0;
            boolean tripped = false;
            for (int t = 0; t < hold && !tripped; t++) {
                int f = binomial(rnd, perTick, BUG);
                failures += f; stepFailures += f;
                if (stepFailures >= TRIP) tripped = true;
            }
            if (tripped) {
                for (int t = 0; t < ROLLBACK; t++) failures += binomial(rnd, perTick, BUG);    // still serving its share until the rollback completes
                return failures;
            }
        }
        return failures;                                        // never tripped: the whole fleet is on the bad build
    }

    // the format chain: versions as (what they read, what they write); shapes are bits 1 = old shape A, 2 = new shape B
    static final int A = 1, B = 2;

    /**
     * Exhaustive search over deploy, write and rollback moves. A state is (running release, newest release ever deployed, shapes written so far).
     * Returns {states in which the newest build cannot be rolled back one step because the release before it cannot read what has been written,
     *          states in which the build one step below the newest cannot be rolled back one more step for the same reason}.
     */
    static int[] search(int[] reads, int[] writes) {
        int versions = reads.length;
        boolean[][][] seen = new boolean[versions][versions][4];
        ArrayDeque<int[]> queue = new ArrayDeque<>();
        int[] start = {0, 0, writes[0] & 3};                    // the first build has written its own shape
        seen[0][0][start[2]] = true;
        queue.add(start);
        int stuckNewest = 0, stuckSecond = 0;
        while (!queue.isEmpty()) {
            int[] s = queue.poll();
            int v = s[0], top = s[1], written = s[2];
            if (v > 0 && (reads[v - 1] & written) != written) {
                if (v == top) stuckNewest++;
                else if (v == top - 1) stuckSecond++;
            }
            List<int[]> next = new ArrayList<>();
            if (v + 1 < versions) next.add(new int[] {v + 1, Math.max(top, v + 1), written});   // deploy the release after the running one
            next.add(new int[] {v, top, written | writes[v]});                                   // the running build writes a record
            if (v > 0) next.add(new int[] {v - 1, top, written});                                // roll back to the release before
            for (int[] n : next) if (!seen[n[0]][n[1]][n[2]]) { seen[n[0]][n[1]][n[2]] = true; queue.add(n); }
        }
        return new int[] {stuckNewest, stuckSecond};
    }

    public static void main(String[] args) {
        // a. overall error = share x bug rate, deterministic and exhaustive over whole percents
        final int N = 100_000;
        for (int share = 1; share <= 100; share++) {
            long onNew = 0, failed = 0;
            for (int i = 0; i < N; i++) {
                if (i % 100 < share) { if (onNew % 10 == 0) failed++; onNew++; }
            }
            need(onNew == 1_000L * share, "share " + share + ": a deterministic run should send " + 1_000L * share + " of 100,000 requests to the new build, but " + onNew);
            need(failed == 100L * share, "share " + share + ": a tenth of them should fail, " + 100L * share + ", but " + failed);
            need(failed * 1_000 == (long) N * share, "share " + share + ": the failing share of all requests should be share x 0.1");
        }
        notes.append("overall error at 1, 10 and 100 percent of the traffic on a build that fails a tenth: 0.1, 1 and 10 percent (exact over every whole percent 1 to 100)\n");
        Random rnd = new Random(20261222);
        for (int share : new int[] {1, 10, 100}) {
            int n = 1_000_000; double q = share / 100.0 * BUG;
            long failed = 0;
            for (int i = 0; i < n; i++) if (rnd.nextDouble() < share / 100.0 && rnd.nextDouble() < BUG) failed++;
            double mean = n * q, sd = Math.sqrt(n * q * (1 - q));
            need(Math.abs(failed - mean) <= 6 * sd, "share " + share + ": random failures " + failed + " should be within six standard deviations of " + mean);
            notes.append("random run at " + share + " percent: " + failed + " failures of " + n + " (mean " + (long) mean + ", six sd " + (long) (6 * sd) + ")\n");
        }

        // b. cost and exposure of the steps
        int[] steps = {1, 10, 50, 100};
        need(steps.length * 15 == 60, "four steps held 15 minutes each should take an hour");
        need(steps[steps.length - 1] / steps[0] == 100, "the first step should expose a hundredth of what the last one does");

        // c. the time to the first failure at 1 percent of the traffic
        int runs = 20_000; double sum = 0;
        for (int i = 0; i < runs; i++) {
            int requests = 1;
            while (rnd.nextDouble() >= BUG) requests++;         // requests until the first failure
            sum += requests;
        }
        double meanFirst = sum / runs, sdMean = Math.sqrt(1 - BUG) / BUG / Math.sqrt(runs);
        need(Math.abs(meanFirst - 10) <= 6 * sdMean, "the mean number of requests to the first failure should be 10, but " + meanFirst);
        double secondsToFirst = meanFirst / (RATE * 0.01);
        need(Math.abs(secondsToFirst - 1 / (0.01 * BUG * RATE)) < 0.1, "at 1 percent of 1,000 requests a second the first failure should come after about 1 second");
        notes.append("mean requests to the first failure " + String.format("%.3f", meanFirst) + " (limit 10 +- " + String.format("%.3f", 6 * sdMean) + "), about " + String.format("%.2f", secondsToFirst) + " seconds at 1 percent\n");

        // d. a step held too short lets a bad build through
        int[] holds = {1, 3, 6};
        double[] expected = {0.9298, 0.4114, 0.0530};
        for (int i = 0; i < holds.length; i++) {
            double p = cdf(10 * holds[i], BUG, TRIP - 1);
            need(Math.abs(p - expected[i]) < 0.0001, "hold " + holds[i] + " s: the pass probability should be " + expected[i] + ", but " + p);
            int passes = 0, trials = 20_000;
            for (int k = 0; k < trials; k++) if (binomial(rnd, 10 * holds[i], BUG) < TRIP) passes++;
            double mean = trials * p, sd = Math.sqrt(trials * p * (1 - p));
            need(Math.abs(passes - mean) <= 6 * sd, "hold " + holds[i] + " s: " + passes + " passes of " + trials + " should be within six standard deviations of " + mean);
            notes.append("hold " + holds[i] + " s at 1 percent: the bad build passes the step " + String.format("%.1f", 100.0 * passes / trials) + " percent of the time (exact " + String.format("%.1f", 100 * p) + ")\n");
        }
        int n = 9_000;                                           // 15 minutes at 10 requests a second
        double lnLargest = Math.log((double) n * (n - 1) / 2) + 2 * Math.log(BUG) + (n - 2) * Math.log(1 - BUG);
        need(lnLargest + Math.log(3) < -900, "held 15 minutes the pass probability (at most three times its largest term) should be below e^-900, but its log is " + (lnLargest + Math.log(3)));
        notes.append("held 15 minutes the bad build passes with probability below e^" + (long) lnLargest + "\n");

        // e. blast radius of a staged rollout against a release to everyone at once
        int rolls = 400;
        double staged = 0, everyone = 0;
        for (int i = 0; i < rolls; i++) {
            staged += rollout(rnd, steps, 15 * 60);
            everyone += rollout(rnd, new int[] {100}, 15 * 60);
        }
        staged /= rolls; everyone /= rolls;
        need(staged >= 63 - 2.6 && staged <= 72 + 2.6, "a staged rollout stopped at 1 percent should fail 63 to 72 requests on average, but " + staged);
        need(Math.abs(everyone - 6_100) <= 23, "a release to everyone at once should fail about 6,100 requests on average, but " + everyone);
        double ratio = everyone / staged;
        need(ratio >= 81 && ratio <= 102, "the blast radius should be 81 to 102 times smaller, but the ratio is " + ratio);
        notes.append("failures until the rollback completes: staged " + String.format("%.1f", staged) + ", everyone at once " + String.format("%.0f", everyone) + ", ratio " + String.format("%.1f", ratio) + "\n");
        // steps held one second each: the 1 percent step passes a bad build most of the time and it is stopped one step later, at 10 percent
        double tooShort = 0;
        for (int i = 0; i < rolls; i++) tooShort += rollout(rnd, steps, 1);
        tooShort /= rolls;
        need(tooShort >= 520 && tooShort <= 700, "steps held one second should let the bad build reach 10 percent and cost 520 to 700 failures on average, but " + tooShort);
        need(tooShort > 5 * staged, "steps held too short should cost several times the failures of steps held long enough");
        notes.append("steps held one second: mean failures " + String.format("%.0f", tooShort) + " against " + String.format("%.1f", staged) + " when each step is held 15 minutes\n");

        // f. the format change: one release against two
        int[] twoReads = {A, A | B, A | B}, twoWrites = {A, A, B};   // V0, V1 (prepare), V2 (activate)
        int[] oneReads = {A, A | B}, oneWrites = {A, B};              // V0, then one release that reads both and writes the new shape
        for (int v = 1; v < oneReads.length; v++) need((oneReads[v - 1] & oneWrites[v]) != oneWrites[v], "in one release the old build should not be able to read what the new one writes");
        for (int v = 1; v < twoReads.length; v++) need((twoReads[v - 1] & twoWrites[v]) == twoWrites[v], "in two releases each build should read what the next writes (step " + v + ")");
        int[] two = search(twoReads, twoWrites), one = search(oneReads, oneWrites);
        need(two[0] == 0, "in two releases the newest build should always be able to roll back one step, but " + two[0] + " states are stuck");
        need(one[0] > 0, "in one release the newest build should be stuck after it has written the new shape");
        need(two[1] > 0, "one step further back, across a written shape, a rollback should be stuck: the bake time between the two releases is what covers it");
        notes.append("states where a rollback of the newest build is stuck: two releases " + two[0] + ", one release " + one[0] + "; one more step back after the new shape is written, two releases: " + two[1] + " stuck\n");

        System.out.println("OK B-safe-deploy checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
