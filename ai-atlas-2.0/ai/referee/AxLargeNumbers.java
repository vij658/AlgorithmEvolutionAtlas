// V1 · 2026-12-23 14:17 CST
import atlas.LargeNumbers;
import java.math.BigInteger;
import java.util.Random;

/*
 * Model: a fair die, values 1 to 6. Exact: μ = 7/2, σ² = 35/12, and the central fourth moment
 * μ4 = E[(X − 7/2)^4] = 707/48 (2·(2.5^4 + 1.5^4 + 0.5^4) / 6).
 * Checked:
 * 1. Exact, n = 1 to 12: the distribution of the sum of n dice by convolution of whole-number counts;
 *    E[sum] = 7n/2 and Var(sum) = 35n/12, so the average has mean μ and variance σ²/n (BigInteger, no rounding).
 * 2. The class's meanAndVariance and standardError against the exact values (tolerance 64 ulp of the value).
 * 3. Simulation, fixed seed, R = 4000 averages for each n in {10, 100, 1000}, drawn with the class:
 *    the mean of the R averages is within 6·sqrt(v/R) of μ, where v = σ²/n;
 *    their variance S (divisor R) is within 6·sqrt((m4 − v²)/R) + v/R of v, where
 *    m4 = (μ4 + 3(n − 1)σ⁴) / n³ is the exact fourth central moment of an average of n independent draws.
 *    Both bands are derived from the formulas before any run: six standard deviations.
 * 4. Broken variant: the claim "standard error σ/n" puts v at σ²/n²; for n = 100 and 1000 the measured S lies far
 *    outside six standard deviations of that claim (its fourth moment taken as 3v², a normal average's).
 */
public class AxLargeNumbers {
    static int checks = 0;

    static void need(boolean ok, String what) {
        checks++;
        if (!ok) {
            System.out.println("FAIL A-large-numbers " + what);
            System.exit(1);
        }
    }

    public static void main(String[] args) {
        boolean show = args.length > 0;
        StringBuilder out = new StringBuilder();
        BigInteger[] c = {BigInteger.ONE};
        for (int n = 1; n <= 12; n++) {
            BigInteger[] next = new BigInteger[c.length + 6];
            java.util.Arrays.fill(next, BigInteger.ZERO);
            for (int s = 0; s < c.length; s++) for (int f = 1; f <= 6; f++) next[s + f] = next[s + f].add(c[s]);
            c = next;
            BigInteger N = BigInteger.ZERO, s1 = BigInteger.ZERO, s2 = BigInteger.ZERO;
            for (int s = 0; s < c.length; s++) {
                BigInteger S = BigInteger.valueOf(s);
                N = N.add(c[s]);
                s1 = s1.add(c[s].multiply(S));
                s2 = s2.add(c[s].multiply(S).multiply(S));
            }
            need(N.equals(BigInteger.valueOf(6).pow(n)), "counts of " + n + " dice");
            need(s1.multiply(BigInteger.TWO).equals(N.multiply(BigInteger.valueOf(7L * n))), "E[sum] = 7n/2 for n = " + n);
            BigInteger nVar = N.multiply(s2).subtract(s1.multiply(s1)); // N^2 · Var(sum)
            need(nVar.multiply(BigInteger.valueOf(12)).equals(N.multiply(N).multiply(BigInteger.valueOf(35L * n))),
                    "Var(sum) = 35n/12 for n = " + n);
        }
        double[] v = {1, 2, 3, 4, 5, 6}, p = new double[6];
        java.util.Arrays.fill(p, 1.0 / 6);
        double mu = 3.5, var = 35.0 / 12, mu4 = 707.0 / 48;
        double[] mv = LargeNumbers.meanAndVariance(v, p);
        need(Math.abs(mv[0] - mu) <= 64 * Math.ulp(mu), "class mean");
        need(Math.abs(mv[1] - var) <= 64 * Math.ulp(var), "class variance");
        Random rng = new Random(12345L);
        int R = 4000;
        for (int n : new int[] {10, 100, 1000}) {
            double se = LargeNumbers.standardError(Math.sqrt(var), n);
            need(Math.abs(se * se - var / n) <= 64 * Math.ulp(var / n), "class standard error for n = " + n);
            double[] a = new double[R];
            double m = 0;
            for (int r = 0; r < R; r++) {
                a[r] = LargeNumbers.largeNumbers(rng, v, p, n);
                m += a[r];
            }
            m /= R;
            double S = 0;
            for (int r = 0; r < R; r++) S += (a[r] - m) * (a[r] - m);
            S /= R;
            double vn = var / n, m4 = (mu4 + 3 * (n - 1) * var * var) / ((double) n * n * n);
            need(Math.abs(m - mu) <= 6 * Math.sqrt(vn / R), "mean of averages for n = " + n + ": " + m);
            double band = 6 * Math.sqrt((m4 - vn * vn) / R) + vn / R;
            need(Math.abs(S - vn) <= band, "variance of averages for n = " + n + ": " + S + " against " + vn);
            if (n >= 100) {
                double wrong = var / ((double) n * n);
                need(Math.abs(S - wrong) > 6 * Math.sqrt(2.0 / R) * wrong + wrong / R,
                        "the broken claim sigma/n was not caught for n = " + n);
            }
            if (show)
                out.append("n=" + n + " standard error " + se + ", measured sd of " + R + " averages "
                        + Math.sqrt(S) + ", mean of averages " + m + "\n");
        }
        System.out.println("OK A-large-numbers checks=" + checks);
        System.out.print(out);
    }
}
