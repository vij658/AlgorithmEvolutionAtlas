// V1 · 2026-12-23 15:45 CST
import atlas.KlDivergence;
import atlas.MaximumLikelihood;
import java.util.Random;

/**
 * Referee for B-maximum-likelihood. The second model works example by example: a seeded sequence
 * of outcomes, and its log-likelihood summed one example at a time, with no counts and no shares.
 * Every bound was derived before the first run (u = 2^-53; Math.log within 1 ulp, at most 2u):
 *  1. the average negative log-likelihood of the class equals -(1/n) sum over the examples of
 *     ln q[x_i], within 2u (n + k + 4) sum p |ln q| (n logs and n - 1 additions on one side; k logs,
 *     k products, the shares and k - 1 additions on the other; then doubled);
 *  2. the shares are the best: on a grid of 1001 chances for two outcomes, the example-by-example
 *     likelihood is highest exactly at counts / n, for every n that divides 1000 and every count
 *     (every seventh count, and the ends, for n of 500 and 1000, to keep the run short);
 *     neighbouring grid points differ by at least about (1/1000)^2 / 2 in the loss, far above the
 *     rounding;
 *  3. any other q costs more by exactly KL(shares || q): within the bounds of 1 and of the
 *     divergence referee; add-one smoothing is always worse than the shares on the data it was
 *     fitted to, which check 2 would catch;
 *  4. a product of 2000 chances of 0.5 underflows to 0, and the sum of their logs is 2000 ln 2;
 *  5. an outcome never seen gets chance 0, and a new example of it makes the loss infinite;
 *  6. a q that is no distribution is refused;
 *  7. the worked numbers: 7 heads in 10 give 0.7, a loss of 0.6109 at 0.7 and 0.6931 at 0.5.
 * Left out: the page's remark that squared error is the bell curve's likelihood belongs to
 * B-gaussian, which this block does not stand on.
 */
public class BkMaximumLikelihood {
    static final double U = 0x1p-53;
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-maximum-likelihood " + why);
            System.exit(1);
        }
    }

    /** -(1/n) sum of ln q[x_i], one example at a time. */
    static double perExample(int[] xs, double[] q) {
        double s = 0;
        for (int x : xs) s -= Math.log(q[x]);
        return s / xs.length;
    }

    static double[] randomDist(Random r, int k) {
        double[] q = new double[k];
        double t = 0;
        for (int i = 0; i < k; i++) t += q[i] = Math.pow(r.nextDouble() + 1e-3, 2);
        for (int i = 0; i < k; i++) q[i] /= t;
        return q;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        int smoothCaught = 0, smoothTries = 0;

        for (int trial = 0; trial < 3000; trial++) {
            int k = 2 + r.nextInt(10), n = 1 + r.nextInt(400);
            double[] truth = randomDist(r, k);
            int[] xs = new int[n], counts = new int[k];
            for (int i = 0; i < n; i++) {
                double u = r.nextDouble(), acc = 0;
                int x = k - 1;
                for (int j = 0; j < k; j++) {
                    acc += truth[j];
                    if (u < acc) { x = j; break; }
                }
                xs[i] = x;
                counts[x]++;
            }
            double[] shares = MaximumLikelihood.maximumLikelihood(counts);
            double[] q = randomDist(r, k);
            // 1. against the example-by-example likelihood
            double spl = 0;
            for (int j = 0; j < k; j++) spl += shares[j] * Math.abs(Math.log(q[j]));
            double b = 2 * U * (n + k + 4) * spl;
            double nll = MaximumLikelihood.averageNegLogLikelihood(counts, q);
            need(Math.abs(nll - perExample(xs, q)) <= b, "the loss is not the example-by-example likelihood");
            // 3. the gap is KL(shares || q)
            double best = MaximumLikelihood.averageNegLogLikelihood(counts, shares);
            double sb = 0, skl = 0;
            for (int j = 0; j < k; j++) if (shares[j] > 0) {
                sb += shares[j] * Math.abs(Math.log(shares[j]));
                skl += shares[j] * Math.abs(Math.log(shares[j] / q[j]));
            }
            double bb = 2 * U * (n + k + 4) * sb, bk = 2 * U * (k + 3) * (1 + skl);
            need(Math.abs((nll - best) - KlDivergence.klDivergence(shares, q)) <= b + bb + bk + 4 * U * (nll + best),
                    "the extra loss of q is not KL(shares || q)");
            need(nll >= best - b - bb, "some q beats the shares");
            // add-one smoothing on the same data
            double[] smooth = new double[k];
            for (int j = 0; j < k; j++) smooth[j] = (counts[j] + 1.0) / (n + k);
            double ns = MaximumLikelihood.averageNegLogLikelihood(counts, smooth);
            double gap = KlDivergence.klDivergence(shares, smooth);
            if (gap > 10 * (b + bb + bk)) {
                smoothTries++;
                if (ns > best) smoothCaught++;
            }
        }
        need(smoothTries > 1000 && smoothCaught == smoothTries, "smoothing should always fit the data worse");

        // 2. the grid search
        int[] ns = {1, 2, 4, 5, 8, 10, 20, 25, 40, 50, 100, 125, 200, 250, 500, 1000};
        for (int n : ns)
            for (int heads = 0; heads <= n; heads += n >= 500 && heads != n - 1 ? Math.min(7, Math.max(1, n - 1 - heads)) : 1) {
                int[] xs = new int[n];
                for (int i = 0; i < heads; i++) xs[i] = 0;
                for (int i = heads; i < n; i++) xs[i] = 1;
                int bestAt = -1;
                double bestLoss = Double.POSITIVE_INFINITY;
                for (int g = 0; g <= 1000; g++) {
                    double t = g / 1000.0;
                    double loss = perExample(xs, new double[] {t, 1 - t});
                    if (loss < bestLoss) { bestLoss = loss; bestAt = g; }
                }
                double share = MaximumLikelihood.maximumLikelihood(new int[] {heads, n - heads})[0];
                need(bestAt == heads * (1000 / n) && share == bestAt / 1000.0,
                        "with " + heads + " of " + n + " the grid's best is " + bestAt + "/1000, not the share " + share);
            }

        // 4. the product underflows, the sum does not
        double prod = 1;
        for (int i = 0; i < 2000; i++) prod *= 0.5;
        need(prod == 0, "the product of 2000 halves should underflow");
        int[] half = new int[2000];
        for (int i = 0; i < 2000; i++) half[i] = i % 2;
        need(Math.abs(perExample(half, new double[] {0.5, 0.5}) * 2000 - 2000 * Math.log(2)) <= 2000 * 4 * U * 2000,
                "the sum of logs should be 2000 ln 2");
        need(MaximumLikelihood.averageNegLogLikelihood(new int[] {1000, 1000}, new double[] {0.5, 0.5}) == Math.log(2),
                "the average loss of fair tosses at 0.5 should be ln 2");

        // 5. an outcome never seen
        double[] fit = MaximumLikelihood.maximumLikelihood(new int[] {3, 0});
        need(fit[0] == 1 && fit[1] == 0, "3 heads and no tails should give 1 and 0");
        need(MaximumLikelihood.averageNegLogLikelihood(new int[] {3, 1}, fit) == Double.POSITIVE_INFINITY,
                "a tail after that should be infinitely surprising");

        // 6. no distribution
        boolean refused = false;
        try {
            MaximumLikelihood.averageNegLogLikelihood(new int[] {1, 1}, new double[] {0.6, 0.6});
        } catch (IllegalArgumentException e) {
            refused = true;
        }
        need(refused, "a q adding to 1.2 should be refused");

        // 7. the worked numbers
        int[] seven = {7, 3};
        need(MaximumLikelihood.maximumLikelihood(seven)[0] == 0.7, "7 of 10 should give 0.7");
        double at7 = MaximumLikelihood.averageNegLogLikelihood(seven, new double[] {0.7, 0.3});
        double at5 = MaximumLikelihood.averageNegLogLikelihood(seven, new double[] {0.5, 0.5});
        int[] tosses = {0, 0, 0, 0, 0, 0, 0, 1, 1, 1};
        need(Math.abs(at7 - perExample(tosses, new double[] {0.7, 0.3})) <= 64 * U, "0.7 against the tosses");
        need(Math.round(at7 * 1e4) == 6109 && Math.round(at5 * 1e4) == 6931, "the losses should be 0.6109 and 0.6931");
        need(at7 < at5, "the fair coin should fit worse");

        System.out.println("OK B-maximum-likelihood checks=" + checks);
        if (args.length > 0) System.out.println("smoothing worse in " + smoothCaught + " of " + smoothTries + "; 7 of 10: " + at7 + " vs " + at5);
    }
}
