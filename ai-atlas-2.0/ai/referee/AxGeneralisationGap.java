// V1 · 2026-12-23 14:16 CST
import atlas.GeneralisationGap;

import java.util.Random;

/*
 * Referee for A-generalisation-gap (simulation). The model: labels are fair coin flips and K models guess at
 * random, so every model's true error is exactly 1/2. Bounds derived before any run:
 *  - the number a model gets wrong on n examples is Binomial(n, 1/2); the best of K has
 *    P(min >= k) = P(X >= k)^K, which gives its exact mean and variance (summed in doubles);
 *  - a mean of R runs lies within 6 standard deviations of its expectation.
 * Checked:
 *  1. The best model's error on the seen data matches the exact mean of the minimum, within 6 sd of a mean of R runs.
 *  2. Its error on new data matches 1/2, within 6 * sqrt(1/4 / (nNew * R)).
 *  3. The gap between the two is more than 6 sd away from 0: choosing on seen data flatters.
 *  4. Second model: a model picked without looking at the data shows no gap (within 6 sd of 0).
 *  5. Held-out error of a model whose true error is 0.3: over R runs its variance matches 0.3 * 0.7 / n within
 *     6 sd of a sample variance (from the binomial fourth central moment npq(1 + 3(n - 2)pq)), for n = 25, 100,
 *     400, 1600: the standard error halves each time n is multiplied by 4.
 */
public class AxGeneralisationGap {
    static int checks = 0;

    static void ok(boolean cond, String what) {
        checks++;
        if (!cond) {
            System.out.println("FAIL A-generalisation-gap " + what);
            System.exit(1);
        }
    }

    /** exact mean and variance of (min of K Binomial(n,1/2)) / n */
    static double[] minMoments(int k, int n) {
        double[] pmf = new double[n + 1];
        double c = Math.pow(0.5, n);
        for (int i = 0; i <= n; i++) {
            pmf[i] = c;
            c = c * (n - i) / (i + 1);
        }
        double[] tail = new double[n + 2];
        for (int i = n; i >= 0; i--) {
            tail[i] = tail[i + 1] + pmf[i];
        }
        double mean = 0, second = 0;
        for (int v = 0; v <= n; v++) {
            double pv = Math.pow(tail[v], k) - Math.pow(tail[v + 1], k);
            mean += pv * v;
            second += pv * (double) v * v;
        }
        double var = second - mean * mean;
        return new double[] { mean / n, var / ((double) n * n) };
    }

    public static void main(String[] args) {
        boolean show = args.length > 0 && args[0].equals("show");
        int models = 100, nSeen = 50, nNew = 50, runs = 4000;
        Random r = new Random(12345L);
        double sumSeen = 0, sumNew = 0;
        for (int i = 0; i < runs; i++) {
            double[] e = GeneralisationGap.generalisationGap(models, nSeen, nNew, r);
            sumSeen += e[0];
            sumNew += e[1];
        }
        double seen = sumSeen / runs, fresh = sumNew / runs;
        double[] mm = minMoments(models, nSeen);
        double sdSeen = Math.sqrt(mm[1] / runs), sdNew = Math.sqrt(0.25 / ((double) nNew * runs));
        ok(Math.abs(seen - mm[0]) <= 6 * sdSeen, "seen error " + seen + " vs exact " + mm[0]);
        ok(Math.abs(fresh - 0.5) <= 6 * sdNew, "new error " + fresh + " vs 1/2");
        double sdGap = Math.sqrt(sdSeen * sdSeen + sdNew * sdNew);
        ok(fresh - seen > 6 * sdGap, "the gap " + (fresh - seen) + " is not clear of 0");

        // 4: pick model 0 without looking: it is just one Binomial(n,1/2), so no gap
        Random r2 = new Random(999L);
        double s0 = 0, n0 = 0;
        for (int i = 0; i < runs; i++) {
            double[] e = GeneralisationGap.generalisationGap(1, nSeen, nNew, r2);
            s0 += e[0];
            n0 += e[1];
        }
        double gap0 = n0 / runs - s0 / runs;
        double sdGap0 = Math.sqrt(2 * 0.25 / ((double) nSeen * runs));
        ok(Math.abs(gap0) <= 6 * sdGap0, "a model picked blind showed a gap of " + gap0);

        // 5
        double p = 0.3, q = 0.7;
        int reps = 20000;
        Random r3 = new Random(4242L);
        StringBuilder sb = new StringBuilder();
        for (int n : new int[] { 25, 100, 400, 1600 }) {
            double sum = 0, sum2 = 0;
            for (int t = 0; t < reps; t++) {
                boolean[] wrong = new boolean[n];
                for (int i = 0; i < n; i++) {
                    wrong[i] = r3.nextDouble() < p;
                }
                double e = GeneralisationGap.heldOutError(wrong);
                sum += e;
                sum2 += e * e;
            }
            double mean = sum / reps;
            double s2 = (sum2 - reps * mean * mean) / (reps - 1);
            double sigma2 = p * q / n;
            double mu4 = n * p * q * (1 + 3.0 * (n - 2) * p * q) / Math.pow(n, 4);
            double sdS2 = Math.sqrt((mu4 - sigma2 * sigma2 * (reps - 3.0) / (reps - 1)) / reps);
            ok(Math.abs(mean - p) <= 6 * Math.sqrt(sigma2 / reps), "held-out mean " + mean + " at n=" + n);
            ok(Math.abs(s2 - sigma2) <= 6 * sdS2, "held-out variance " + s2 + " vs " + sigma2 + " at n=" + n);
            sb.append("n=").append(n).append(" measured sd=").append(Math.sqrt(s2)).append(" formula=")
                    .append(GeneralisationGap.standardError(p, n)).append('\n');
        }

        System.out.println("OK A-generalisation-gap checks=" + checks);
        if (show) {
            System.out.println("best of " + models + " on " + nSeen + " seen: mean error " + seen + " (exact " + mm[0] + "), on "
                    + nNew + " new: " + fresh + ", over " + runs + " runs");
            System.out.println("one model picked blind: seen " + (s0 / runs) + " new " + (n0 / runs));
            System.out.print(sb);
        }
    }
}
