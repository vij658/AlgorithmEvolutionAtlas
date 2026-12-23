// V1 · 2026-12-23 16:16 CST
import atlas.MonteCarloEstimate;
import java.math.BigDecimal;
import java.math.MathContext;
import java.util.Random;

/**
 * Referee for B-monte-carlo-estimate. Two second models: (a) the JDK's own java.util.Random with
 * the same seed throws the same darts, counted in integers, and the mean and the error are worked
 * exactly from the count (variance count (n - count) / (n (n - 1)), square root in 40-digit
 * decimals); (b) the known moments of a fair die and of a yes-or-no draw, against which many
 * seeded estimates are judged. Bounds derived before the first run, u = 2^-53:
 *  1. quarterCircle(seed, n) for 60 seeds and sizes: the mean equals count / n exactly (a sum of
 *     zeros and ones is exact below 2^53); the error is within 1.01 (e / 2 + 3u) of the exact one,
 *     relative, where e = 4u m / (1 - m) + 2u bounds the variance's relative error (n m m carries
 *     4u, the cancelling subtraction turns it into that, the division adds u);
 *  2. the same seed gives the same answer twice; a different seed gives a different mean;
 *  3. unbiased: 4000 estimates of a die's mean from 25 throws each: their average within six
 *     standard deviations sigma / sqrt(25 * 4000) of 3.5;
 *  4. the spread of those estimates is sigma^2 / n: their sample variance within six standard
 *     deviations of 35/12/25, the deviation derived from the fourth central moment of a mean of
 *     n throws, (mu4 + 3 (n - 1) sigma^4) / n^3; a broken error of s / n is outside that band;
 *  5. the error the class reports is right on average: the mean of the reported error squared,
 *     times n, within six standard deviations of 35/12 (Var(s^2) = mu4 / n - sigma^4 (n - 3) /
 *     (n (n - 1)));
 *  6. the error does not grow with the number of dimensions: an event of chance one half in
 *     d = 1, 2, 10 and 50 dimensions (every coordinate below 0.5^(1/d)), 2000 estimates of 100
 *     draws each: the sample variance within six deviations of p (1 - p) / 100 in every d;
 *  7. four times the draws halve the error: the exact errors at 10000 and 40000 for p = pi/4;
 *  8. the worked numbers: 0.0041 and 0.0021; quarterCircle(1, 10000) gives 0.7845 and 0.0041, and
 *     4 times its mean is 3.138.
 * Left out: the Rule's failure when f has infinite variance (a statement about all n).
 */
public class BkMonteCarloEstimate {
    static final double U = 0x1p-53;
    static final MathContext MC = new MathContext(40);
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-monte-carlo-estimate " + why);
            System.exit(1);
        }
    }

    /** Darts with the JDK's generator: how many land under the quarter circle. */
    static int darts(long seed, int n) {
        Random r = new Random(seed);
        int c = 0;
        for (int i = 0; i < n; i++) {
            double x = r.nextDouble(), y = r.nextDouble();
            if (x * x + y * y < 1) c++;
        }
        return c;
    }

    /** The exact standard error from a count of ones among n. */
    static double exactError(long c, long n) {
        BigDecimal v = new BigDecimal(c * (n - c)).divide(new BigDecimal(n * (n - 1)), MC);
        return v.divide(new BigDecimal(n), MC).sqrt(MC).doubleValue();
    }

    /** Sample mean and sample variance (divisor m - 1) of an array. */
    static double[] meanVar(double[] x) {
        double m = 0;
        for (double v : x) m += v;
        m /= x.length;
        double s = 0;
        for (double v : x) s += (v - m) * (v - m);
        return new double[] {m, s / (x.length - 1)};
    }

    /** The standard deviation of the sample variance of R values whose central moments are var and mu4. */
    static double sdOfVariance(double var, double mu4, int r) {
        return Math.sqrt((mu4 - var * var * (r - 3.0) / (r - 1.0)) / r);
    }

    public static void main(String[] args) {
        boolean show = args.length > 0;

        // 1 and 2: identity against the JDK's darts
        long[] sizes = {2, 3, 10, 97, 1000, 10000, 33333};
        for (int s = 0; s < 60; s++) {
            long seed = 7L * s + 1;
            int n = (int) sizes[s % sizes.length];
            double[] got = MonteCarloEstimate.quarterCircle(seed, n);
            int c = darts(seed, n);
            need(got[0] == (double) c / n, "seed " + seed + ", n = " + n + ": mean " + got[0] + " is not " + c + "/" + n);
            if (c == 0 || c == n) {
                need(got[1] == 0, "all darts alike, but an error is reported");
                continue;
            }
            double m = (double) c / n;
            double e = 4 * U * m / (1 - m) + 2 * U;
            double ex = exactError(c, n);
            need(Math.abs(got[1] - ex) <= 1.01 * (e / 2 + 3 * U) * ex, "seed " + seed + ", n = " + n + ": error " + got[1] + " against " + ex);
            double[] again = MonteCarloEstimate.quarterCircle(seed, n);
            need(again[0] == got[0] && again[1] == got[1], "one seed gave two answers");
        }
        need(MonteCarloEstimate.quarterCircle(1, 10000)[0] != MonteCarloEstimate.quarterCircle(2, 10000)[0],
                "two seeds gave the same mean");

        // 3 to 5: a fair die, mean 3.5, variance 35/12
        double mu = 3.5, var = 35.0 / 12, mu4 = 0;
        for (int k = 1; k <= 6; k++) mu4 += Math.pow(k - mu, 4) / 6;
        int n = 25, runs = 4000;
        Random seeds = new Random(12345L);
        double[] est = new double[runs], err2 = new double[runs];
        for (int i = 0; i < runs; i++) {
            double[] g = MonteCarloEstimate.monteCarloEstimate(r -> 1 + (int) (r.nextDouble() * 6), seeds.nextLong(), n);
            est[i] = g[0];
            err2[i] = g[1] * g[1] * n;
        }
        double[] mv = meanVar(est);
        need(Math.abs(mv[0] - mu) <= 6 * Math.sqrt(var / ((double) n * runs)), "the average estimate " + mv[0] + " is biased");
        double vMean = var / n;
        double mu4Mean = (mu4 + 3 * (n - 1) * var * var) / Math.pow(n, 3);
        double sdV = sdOfVariance(vMean, mu4Mean, runs);
        need(Math.abs(mv[1] - vMean) <= 6 * sdV, "the spread of the estimates " + mv[1] + " is not sigma^2 / n = " + vMean);
        need(Math.abs(mv[1] - var / ((double) n * n)) > 6 * sdV, "a broken error of s / n would pass check 4");
        double avgErr2 = meanVar(err2)[0];
        double varS2 = mu4 / n - var * var * (n - 3.0) / (n * (n - 1.0));
        need(Math.abs(avgErr2 - var) <= 6 * Math.sqrt(varS2 / runs), "the reported errors average " + avgErr2 + ", not " + var);

        // 6: the same spread in 1, 2, 10 and 50 dimensions
        int[] dims = {1, 2, 10, 50};
        double[] spread = new double[dims.length];
        for (int t = 0; t < dims.length; t++) {
            final int dd = dims[t];
            final double cut = Math.pow(0.5, 1.0 / dd);
            double p = Math.pow(cut, dd);
            int m = 100, rr = 2000;
            double[] e = new double[rr];
            for (int i = 0; i < rr; i++) {
                e[i] = MonteCarloEstimate.monteCarloEstimate(r -> {
                    boolean in = true;
                    for (int j = 0; j < dd; j++) in &= r.nextDouble() < cut;
                    return in ? 1 : 0;
                }, seeds.nextLong(), m)[0];
            }
            double[] v = meanVar(e);
            spread[t] = v[1];
            double pv = p * (1 - p);
            double bm = pv / m;
            double m4 = (pv * (1 - 3 * pv) + 3 * (m - 1) * pv * pv) / Math.pow(m, 3);
            need(Math.abs(v[1] - bm) <= 6 * sdOfVariance(bm, m4, rr), "d = " + dd + ": spread " + v[1] + " against " + bm);
            need(Math.abs(v[0] - p) <= 6 * Math.sqrt(bm / rr), "d = " + dd + ": mean " + v[0] + " against " + p);
        }

        // 7 and 8: the worked numbers
        double p = Math.PI / 4;
        double se1 = Math.sqrt(p * (1 - p) / 10000), se4 = Math.sqrt(p * (1 - p) / 40000);
        need(Math.abs(se4 * 2 - se1) <= 4 * U * se1, "four times the draws do not halve the error");
        need(String.format("%.4f", se1).equals("0.0041"), "10000 darts: error is not 0.0041");
        need(String.format("%.4f", se4).equals("0.0021"), "40000 darts: error is not 0.0021");
        double[] page = MonteCarloEstimate.quarterCircle(1, 10000);
        int c1 = darts(1, 10000);
        need(String.format("%.4f", (double) c1 / 10000).equals("0.7845"), "seed 1: the JDK's darts do not give 0.7845");
        need(String.format("%.4f", page[0]).equals("0.7845"), "quarterCircle(1, 10000) is not 0.7845");
        need(String.format("%.4f", page[1]).equals("0.0041"), "quarterCircle(1, 10000) error is not 0.0041");
        need(String.format("%.3f", 4 * page[0]).equals("3.138"), "4 times the mean is not 3.138");

        System.out.println("OK B-monte-carlo-estimate checks=" + checks);
        if (show) {
            System.out.println("die: average " + mv[0] + ", spread " + mv[1] + " (sigma^2/n " + vMean + ", sd " + sdV + "), reported " + avgErr2);
            for (int t = 0; t < dims.length; t++) System.out.println("d = " + dims[t] + ": spread " + spread[t]);
            System.out.println("seed 1: " + c1 + " of 10000, mean " + page[0] + ", error " + page[1]);
        }
    }
}
