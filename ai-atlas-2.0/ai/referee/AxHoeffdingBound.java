// V1 · 2026-12-23 14:18 CST
import atlas.HoeffdingBound;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;

/*
 * Model: exact tails, in whole numbers, of the sum of n independent values in [0, 1].
 *  (a) Coins: value 1 with chance a/20 (a = 1..19), else 0; n = 1..150. P(sum = k) = C(n,k)·a^k·(20−a)^(n−k) / 20^n.
 *  (b) Three values 0, 1/2, 1 with whole-number weights; n = 1..80; the sum counted in halves by convolution.
 * The tail P(|average − mean| >= eps) is a step function of eps, so it is enough to test eps at every distance
 * that the average can take (the worst point of each step); distances are compared as whole numbers.
 * Checked:
 * 1. Every exact two-sided tail is at most the class's 2·exp(−2n·eps²), and every one-sided upper tail at most
 *    exp(−2n·eps²). The exact tail is turned into a double with 30 digits, so the comparison allows a relative
 *    1e-12 for the rounding of exp and of the conversion.
 * 2. samplesFor: at n = samplesFor(eps, delta) the bound is at most delta, and at n − 1 it is more (a grid of eps, delta).
 * 3. Broken variant: the stronger claim 2·exp(−4n·eps²) is beaten by some exact tail, so the check can fail.
 */
public class AxHoeffdingBound {
    static int checks = 0;
    static final MathContext MC = new MathContext(30);
    static boolean brokenCaught = false;

    static void need(boolean ok, String what) {
        checks++;
        if (!ok) {
            System.out.println("FAIL A-hoeffding-bound " + what);
            System.exit(1);
        }
    }

    static double ratio(BigInteger a, BigInteger b) {
        return new BigDecimal(a).divide(new BigDecimal(b), MC).doubleValue();
    }

    /**
     * counts[k]: weight of the support point k; dist[k]: signed distance of its average from the mean, in units u,
     * so that eps = |dist| · u. Tests every distance.
     */
    static void judge(BigInteger[] counts, long[] dist, double u, int n, String what) {
        BigInteger total = BigInteger.ZERO;
        for (BigInteger c : counts) total = total.add(c);
        java.util.TreeSet<Long> ds = new java.util.TreeSet<>();
        for (long d : dist) if (d != 0) ds.add(Math.abs(d));
        for (long d : ds) {
            BigInteger two = BigInteger.ZERO, up = BigInteger.ZERO;
            for (int k = 0; k < counts.length; k++) {
                if (Math.abs(dist[k]) >= d) two = two.add(counts[k]);
                if (dist[k] >= d) up = up.add(counts[k]);
            }
            double eps = d * u, t2 = ratio(two, total), t1 = ratio(up, total);
            double b2 = HoeffdingBound.hoeffdingBound(n, eps), b1 = HoeffdingBound.oneSided(n, eps);
            need(t2 <= b2 * (1 + 1e-12), what + " n=" + n + " eps=" + eps + ": tail " + t2 + " > bound " + b2);
            need(t1 <= b1 * (1 + 1e-12), what + " one-sided n=" + n + " eps=" + eps + ": tail " + t1 + " > " + b1);
            if (t2 > 2 * Math.exp(-4.0 * n * eps * eps) * (1 + 1e-12)) brokenCaught = true;
        }
    }

    public static void main(String[] args) {
        for (int a = 1; a <= 19; a++) {
            BigInteger A = BigInteger.valueOf(a), B = BigInteger.valueOf(20 - a);
            for (int n = 1; n <= 150; n++) {
                BigInteger[] c = new BigInteger[n + 1];
                long[] dist = new long[n + 1];
                BigInteger binom = BigInteger.ONE;
                for (int k = 0; k <= n; k++) {
                    if (k > 0) binom = binom.multiply(BigInteger.valueOf(n - k + 1)).divide(BigInteger.valueOf(k));
                    c[k] = binom.multiply(A.pow(k)).multiply(B.pow(n - k));
                    dist[k] = 20L * k - (long) n * a; // average − mean, in units of 1/(20n)
                }
                judge(c, dist, 1.0 / (20.0 * n), n, "coin a/20=" + a + "/20");
            }
        }
        long[][] weights = {{1, 1, 1}, {1, 4, 1}, {2, 1, 5}, {0, 1, 0}, {5, 2, 1}};
        for (long[] w : weights) {
            long W = w[0] + w[1] + w[2], meanHalves = w[1] + 2 * w[2]; // mean = meanHalves / (2W)
            BigInteger[] c = {BigInteger.ONE};
            for (int n = 1; n <= 80; n++) {
                BigInteger[] next = new BigInteger[c.length + 2];
                java.util.Arrays.fill(next, BigInteger.ZERO);
                for (int h = 0; h < c.length; h++)
                    for (int v = 0; v <= 2; v++) next[h + v] = next[h + v].add(c[h].multiply(BigInteger.valueOf(w[v])));
                c = next;
                long[] dist = new long[c.length];
                for (int h = 0; h < c.length; h++) dist[h] = h * W - n * meanHalves; // in units of 1/(2nW)
                judge(c, dist, 1.0 / (2.0 * n * W), n, "three values " + java.util.Arrays.toString(w));
            }
        }
        double[] epss = {0.01, 0.03, 0.05, 0.1, 0.2}, deltas = {0.001, 0.01, 0.05, 0.1};
        for (double e : epss)
            for (double dl : deltas) {
                int n = HoeffdingBound.samplesFor(e, dl);
                need(HoeffdingBound.hoeffdingBound(n, e) <= dl, "samplesFor is too few for eps=" + e + " delta=" + dl);
                need(n == 1 || HoeffdingBound.hoeffdingBound(n - 1, e) > dl, "samplesFor is not the fewest for eps=" + e);
            }
        need(brokenCaught, "the broken bound 2·exp(−4n·eps²) was never beaten");
        System.out.println("OK A-hoeffding-bound checks=" + checks);
        if (args.length > 0) {
            BigInteger t = BigInteger.ZERO, binom = BigInteger.ONE;
            for (int k = 0; k <= 100; k++) {
                if (k > 0) binom = binom.multiply(BigInteger.valueOf(100 - k + 1)).divide(BigInteger.valueOf(k));
                if (Math.abs(k - 50) >= 10) t = t.add(binom);
            }
            System.out.println("fair coin, n=100, eps=0.1: exact tail " + ratio(t, BigInteger.TWO.pow(100))
                    + ", bound " + HoeffdingBound.hoeffdingBound(100, 0.1));
            System.out.println("samplesFor(0.05, 0.05) = " + HoeffdingBound.samplesFor(0.05, 0.05)
                    + ", samplesFor(0.01, 0.05) = " + HoeffdingBound.samplesFor(0.01, 0.05));
        }
    }
}
