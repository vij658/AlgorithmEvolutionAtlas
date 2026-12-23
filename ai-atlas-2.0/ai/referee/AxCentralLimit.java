// V1 · 2026-12-23 14:21 CST
import atlas.CentralLimit;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;

/*
 * Model: exact distributions, in whole-number counts, of the sum of n independent draws, for
 *  a fair die (1..6), n = 1..150; a coin with chance 1/4 (0 or 1), n = 1..300; a fair coin, n = 1..300;
 *  and three values 0, 1, 5 with weights 2, 1, 1, n = 1..100.
 * The referee's own bell curve is Marsaglia's series Φ(x) = 1/2 + φ(x)·Σ x^(2k+1)/(1·3·5···(2k+1)), whose terms
 * all have one sign (no cancellation), and |x| > 9 is taken as 0 or 1 (the error is below 1e-18).
 * D_n = sup |F_n − Φ| over x, where F_n is the step function of the standardised sum; it is reached at a jump,
 * just before or at it, so every support point is tested on both sides.
 * Checked:
 * 1. The class's normalCdf against the series on x = −9 to 9 in steps of 0.01, and the series against Simpson's
 *    rule with step 1e-3 on the same grid (Simpson's error is below |x|·h^4·max|φ''''|/180, about 6e-14; summing adds
 *    under 1e-12): tolerances 1e-13 and 1e-11.
 * 2. The class's sumDistribution against the exact counts, entry by entry: at most n·(number of values) roundings
 *    on numbers at most 1, so 1e-12 absolutely.
 * 3. The class's centralLimit D_n against the referee's own D_n from the exact counts: tolerance 1e-10 (the sum of
 *    the entry errors, at most 1500·1e-13, plus the bell-curve error).
 * 4. The rate: sqrt(n)·D_n·σ³/ρ (ρ = E|X − μ|³) is at most 0.4690 for every n, the published constant for
 *    identically distributed draws in Fact F-S1-013 (recorded by seat S1; on its branch, not yet on the line).
 *    The constant is read from that Fact row, not from memory.
 * 5. Broken variant: dividing the centred sum by σ·n^0.4 instead of σ·n^0.5 breaks the same bound for some n.
 */
public class AxCentralLimit {
    static int checks = 0;
    static final double C = 0.4690; // F-S1-013
    static final MathContext MC = new MathContext(25);
    static boolean brokenCaught = false;
    static StringBuilder out = new StringBuilder();

    static void need(boolean ok, String what) {
        checks++;
        if (!ok) {
            System.out.println("FAIL A-central-limit " + what);
            System.exit(1);
        }
    }

    static double phiSeries(double x) {
        if (x > 9) return 1;
        if (x < -9) return 0;
        double term = x, sum = x;
        for (int k = 1; k < 400; k++) {
            term *= x * x / (2 * k + 1);
            sum += term;
            if (Math.abs(term) < 1e-18 * Math.abs(sum)) break;
        }
        return 0.5 + Math.exp(-x * x / 2) / Math.sqrt(2 * Math.PI) * sum;
    }

    static double simpson(double x) {
        double a = Math.abs(x);
        int m = Math.max(2, (int) Math.ceil(a / 1e-3));
        if (m % 2 == 1) m++;
        double h = a / m, s = 0;
        for (int i = 0; i <= m; i++) {
            double t = i * h, f = Math.exp(-t * t / 2) / Math.sqrt(2 * Math.PI);
            s += (i == 0 || i == m) ? f : (i % 2 == 1 ? 4 * f : 2 * f);
        }
        double half = s * h / 3;
        return x >= 0 ? 0.5 + half : 0.5 - half;
    }

    static double ratio(BigInteger a, BigInteger b) {
        return new BigDecimal(a).divide(new BigDecimal(b), MC).doubleValue();
    }

    static void run(String name, int[] v, long[] w, int maxN) {
        long W = 0;
        for (long x : w) W += x;
        double[] p = new double[v.length];
        double mu = 0, var = 0, rho = 0;
        for (int k = 0; k < v.length; k++) { p[k] = (double) w[k] / W; mu += p[k] * v[k]; }
        for (int k = 0; k < v.length; k++) {
            var += p[k] * (v[k] - mu) * (v[k] - mu);
            rho += p[k] * Math.pow(Math.abs(v[k] - mu), 3);
        }
        double ratio = Math.pow(var, 1.5) / rho, worstK = 0, leastK = Double.MAX_VALUE;
        int top = 0;
        for (int x : v) top = Math.max(top, x);
        BigInteger[] c = {BigInteger.ONE};
        BigInteger total = BigInteger.ONE, Wb = BigInteger.valueOf(W);
        for (int n = 1; n <= maxN; n++) {
            BigInteger[] next = new BigInteger[c.length + top];
            java.util.Arrays.fill(next, BigInteger.ZERO);
            for (int s = 0; s < c.length; s++)
                if (c[s].signum() != 0)
                    for (int k = 0; k < v.length; k++) next[s + v[k]] = next[s + v[k]].add(c[s].multiply(BigInteger.valueOf(w[k])));
            c = next;
            total = total.multiply(Wb);
            double[] d = CentralLimit.sumDistribution(v, p, n);
            need(d.length == c.length, name + " length of the sum's table");
            BigInteger cum = BigInteger.ZERO;
            double D = 0, Dbroken = 0, scale = Math.sqrt(var * n), scaleBroken = Math.sqrt(var) * Math.pow(n, 0.4);
            for (int s = 0; s < c.length; s++) {
                double exact = ratio(c[s], total);
                need(Math.abs(d[s] - exact) <= 1e-12, name + " n=" + n + " P(sum=" + s + ")");
                if (c[s].signum() == 0) continue;
                double before = ratio(cum, total);
                cum = cum.add(c[s]);
                double after = ratio(cum, total);
                double ph = phiSeries((s - n * mu) / scale), pb = phiSeries((s - n * mu) / scaleBroken);
                D = Math.max(D, Math.max(Math.abs(before - ph), Math.abs(after - ph)));
                Dbroken = Math.max(Dbroken, Math.max(Math.abs(before - pb), Math.abs(after - pb)));
            }
            double Dclass = CentralLimit.centralLimit(v, p, n);
            need(Math.abs(Dclass - D) <= 1e-10, name + " n=" + n + ": class D " + Dclass + ", exact " + D);
            double K = Math.sqrt(n) * D * ratio;
            worstK = Math.max(worstK, K);
            leastK = Math.min(leastK, K);
            need(K <= C, name + " n=" + n + ": K = sqrt(n) D sigma^3/rho = " + K + " is above " + C);
            if (Math.sqrt(n) * Dbroken * ratio > C) brokenCaught = true;
            if (n == 1 || n == 10 || n == 100) out.append(name + " n=" + n + ": D = " + D + ", K = " + K + "\n");
        }
        out.append(name + ": largest K = sqrt(n) D sigma^3/rho over n = 1.." + maxN + " is " + worstK + ", smallest " + leastK + "\n");
    }

    public static void main(String[] args) {
        for (int i = -900; i <= 900; i++) {
            double x = i / 100.0, s = phiSeries(x);
            need(Math.abs(CentralLimit.normalCdf(x) - s) <= 1e-13, "normalCdf at " + x);
            need(Math.abs(simpson(x) - s) <= 1e-11, "the series against Simpson at " + x);
        }
        run("die", new int[] {1, 2, 3, 4, 5, 6}, new long[] {1, 1, 1, 1, 1, 1}, 150);
        run("coin 1/4", new int[] {0, 1}, new long[] {3, 1}, 300);
        run("fair coin", new int[] {0, 1}, new long[] {1, 1}, 300);
        run("0,1,5 weights 2,1,1", new int[] {0, 1, 5}, new long[] {2, 1, 1}, 100);
        need(brokenCaught, "the broken scaling n^0.4 never broke the bound");
        System.out.println("OK A-central-limit checks=" + checks);
        if (args.length > 0) System.out.print(out);
    }
}
