// V1 · 2026-12-23 16:17 CST
import atlas.DiscreteSampling;
import atlas.SeededRandomness;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Random;

/**
 * Referee for B-discrete-sampling. The second model works in 60-digit decimals: the exact chances
 * softmax(s / tau) (each e^(z - max) by a Taylor series after halving ten times, over their exact
 * sum) and their exact running totals C[0..k]; the uniform u comes from the JDK's own
 * java.util.Random with the same seed, which the specification says yields the same doubles.
 * Bounds derived before the first run, u0 = 2^-53, z = s / tau:
 *  1. chances, k = 1 to 30 scores in [-50, 50], tau in [0.05, 20]: each within
 *     2 u0 (|ln q| + 2k + 4 + 2 max|z|) q + 2^-1000 of the exact one: the bound of a rounded softmax
 *     (gaps only count: one division, k roundings in the sum, one division) plus the rounding of
 *     each s / tau, a relative u0 on z, which moves ln q by at most 2 u0 max|z|;
 *  2. every chance is at least 0 and they add to 1 within 2 k u0;
 *  3. each draw lands in its exact segment: index i is returned only if u lies in
 *     [C[i-1] - w, C[i] + w), w = sum of the chance bounds of check 1 plus k u0 for the running
 *     sum, and the last index only if u >= C[k-1] - w (3000 draws on each of 200 score lists);
 *  4. a broken temperature (s times tau) misses check 1 on scores 2, 1, 0 at tau 0.5;
 *  5. only gaps count: scores s and s + 7 give the same chances within the bound of check 1;
 *  6. temperature: on scores 2, 1, 0 the top chance rises as tau falls from 4 through 2, 1, 0.5,
 *     0.25 and 0.1 (exactly in the model, and in the class); at tau = 0.001 the top chance is
 *     at least 1 - 2 e^-1000 - 1e-300, the shares of the rest below 1e-300; scores of 1000 and
 *     999 at tau 0.01 give no NaN and the sigmoid of 100;
 *  7. shares(s, 1, 1, 100000) on 2, 1, 0: the same counts as the model's draws (u from the JDK
 *     generator, index from the exact segments), and each share within six standard deviations
 *     sqrt(q (1 - q) / n) of the exact chance; ten seeds give shares within six deviations too;
 *  8. the worked numbers: 0.6652, 0.8668, 0.5065 from the exact model and from the class; the
 *     shares 0.6664, 0.2440, 0.0896.
 * Left out: the Breaks-when of chances that do not add to one, which softmax never produces.
 */
public class BkDiscreteSampling {
    static final double U = 0x1p-53, FLOOR = 0x1p-1000;
    static final MathContext MC = new MathContext(60, RoundingMode.HALF_EVEN);
    static final BigDecimal TINY = new BigDecimal("1e-70");
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-discrete-sampling " + why);
            System.exit(1);
        }
    }

    /** e^x for x <= 0: halve ten times, Taylor series, square ten times. */
    static BigDecimal expBig(BigDecimal x) {
        BigDecimal q = x.divide(BigDecimal.valueOf(1024), MC);
        BigDecimal term = BigDecimal.ONE, sum = BigDecimal.ONE;
        for (int n = 1; n < 200; n++) {
            term = term.multiply(q, MC).divide(BigDecimal.valueOf(n), MC);
            sum = sum.add(term, MC);
            if (term.abs().compareTo(TINY) < 0) break;
        }
        for (int i = 0; i < 10; i++) sum = sum.multiply(sum, MC);
        return sum;
    }

    /** The exact chances of softmax(s / tau), as decimals. */
    static BigDecimal[] exact(double[] s, double tau) {
        BigDecimal t = new BigDecimal(tau);
        BigDecimal[] z = new BigDecimal[s.length];
        BigDecimal m = null;
        for (int i = 0; i < s.length; i++) {
            z[i] = new BigDecimal(s[i]).divide(t, MC);
            if (m == null || z[i].compareTo(m) > 0) m = z[i];
        }
        BigDecimal sum = BigDecimal.ZERO;
        BigDecimal[] e = new BigDecimal[s.length];
        for (int i = 0; i < s.length; i++) {
            e[i] = expBig(z[i].subtract(m, MC));
            sum = sum.add(e[i], MC);
        }
        for (int i = 0; i < s.length; i++) e[i] = e[i].divide(sum, MC);
        return e;
    }

    static double bound(double q, int k, double maxZ) {
        double lnq = q > 0 ? -Math.log(q) : 1500;
        return 2 * U * (lnq + 2 * k + 4 + 2 * maxZ) * q + FLOOR;
    }

    static double maxAbs(double[] s, double tau) {
        double m = 0;
        for (double v : s) m = Math.max(m, Math.abs(v / tau));
        return m;
    }

    /** Check 1 and 2 on one list; returns the summed bound w of check 3. */
    static double checkChances(double[] s, double tau, String what) {
        int k = s.length;
        double[] q = DiscreteSampling.chances(s, tau);
        BigDecimal[] e = exact(s, tau);
        double mz = maxAbs(s, tau), w = k * U, tot = 0;
        for (int i = 0; i < k; i++) {
            double ex = e[i].doubleValue(), b = bound(ex, k, mz);
            need(Math.abs(q[i] - ex) <= b, what + ": chance " + i + " is " + q[i] + ", the model says " + ex);
            need(q[i] >= 0, what + ": a negative chance");
            w += b;
            tot += q[i];
        }
        need(Math.abs(tot - 1) <= 2 * k * U, what + ": the chances add to " + tot);
        return w;
    }

    /** The index whose exact segment holds u. */
    static int segment(BigDecimal[] e, double u) {
        BigDecimal x = new BigDecimal(u), run = BigDecimal.ZERO;
        for (int i = 0; i < e.length - 1; i++) {
            run = run.add(e[i], MC);
            if (x.compareTo(run) < 0) return i;
        }
        return e.length - 1;
    }

    public static void main(String[] args) {
        boolean show = args.length > 0;
        Random r = new Random(12345L);

        // 1 to 3: random score lists
        for (int trial = 0; trial < 200; trial++) {
            int k = 1 + r.nextInt(30);
            double[] s = new double[k];
            for (int i = 0; i < k; i++) s[i] = -50 + 100 * r.nextDouble();
            double tau = Math.exp(Math.log(0.05) + r.nextDouble() * Math.log(400));
            String what = "k = " + k + ", tau = " + tau;
            double w = checkChances(s, tau, what);
            BigDecimal[] e = exact(s, tau);
            BigDecimal run = BigDecimal.ZERO;
            BigDecimal[] cum = new BigDecimal[k + 1];
            cum[0] = BigDecimal.ZERO;
            for (int i = 0; i < k; i++) {
                run = run.add(e[i], MC);
                cum[i + 1] = run;
            }
            long seed = r.nextLong();
            SeededRandomness judged = new SeededRandomness(seed);
            Random model = new Random(seed);
            BigDecimal wd = new BigDecimal(w);
            for (int d = 0; d < 3000; d++) {
                int got = DiscreteSampling.discreteSampling(s, tau, judged);
                BigDecimal u = new BigDecimal(model.nextDouble());
                boolean lowOk = u.compareTo(cum[got].subtract(wd)) >= 0;
                boolean highOk = got == k - 1 || u.compareTo(cum[got + 1].add(wd)) < 0;
                need(lowOk && highOk, what + ": index " + got + " drawn outside its segment");
            }
        }

        double[] page = {2, 1, 0};

        // 4: a broken temperature misses check 1
        double[] wrong = DiscreteSampling.chances(new double[] {2 * 0.5 * 0.5, 1 * 0.5 * 0.5, 0}, 1);
        BigDecimal[] right = exact(page, 0.5);
        boolean caught = false;
        for (int i = 0; i < 3; i++) {
            double ex = right[i].doubleValue();
            caught |= Math.abs(wrong[i] - ex) > bound(ex, 3, 4);
        }
        need(caught, "a temperature that multiplies would pass check 1");

        // 5: only gaps count
        for (int trial = 0; trial < 50; trial++) {
            int k = 2 + r.nextInt(8);
            double[] s = new double[k], t = new double[k];
            for (int i = 0; i < k; i++) {
                s[i] = -10 + 20 * r.nextDouble();
                t[i] = s[i] + 7;
            }
            double[] a = DiscreteSampling.chances(s, 1), b = DiscreteSampling.chances(t, 1);
            BigDecimal[] e = exact(s, 1);
            for (int i = 0; i < k; i++) {
                double ex = e[i].doubleValue();
                need(Math.abs(a[i] - b[i]) <= bound(ex, k, 10) + bound(ex, k, 17), "adding 7 to every score moved chance " + i);
            }
        }

        // 6: temperature sharpens and flattens
        double[] taus = {4, 2, 1, 0.5, 0.25, 0.1};
        BigDecimal prevE = BigDecimal.ZERO;
        double prev = 0;
        for (double tau : taus) {
            BigDecimal top = exact(page, tau)[0];
            double got = DiscreteSampling.chances(page, tau)[0];
            need(top.compareTo(prevE) > 0, "the model's top chance did not rise at tau = " + tau);
            need(got > prev, "the class's top chance did not rise at tau = " + tau);
            prevE = top;
            prev = got;
        }
        double[] cold = DiscreteSampling.chances(page, 0.001);
        need(cold[0] >= 1 - 2 * Math.exp(-1000) - 1e-300 && cold[1] < 1e-300 && cold[2] < 1e-300, "tau = 0.001 is not the top score");
        double[] big = DiscreteSampling.chances(new double[] {1000, 999}, 0.01);
        need(!Double.isNaN(big[0]) && !Double.isNaN(big[1]), "scores 1000 and 999 at tau 0.01 overflow");
        double sig = 1 / (1 + Math.exp(-100));
        need(Math.abs(big[0] - sig) <= bound(sig, 2, 100000), "scores 1000 and 999 at tau 0.01: not the sigmoid of 100");

        // 7: shares against the model's own draws and the exact chances
        BigDecimal[] e1 = exact(page, 1);
        int n = 100000;
        double[] sh = DiscreteSampling.shares(page, 1, 1, n);
        int[] count = new int[3];
        Random model = new Random(1);
        for (int d = 0; d < n; d++) count[segment(e1, model.nextDouble())]++;
        for (int i = 0; i < 3; i++) {
            // shares adds 1/n n times: within n u0 of count / n
            need(Math.abs(sh[i] - (double) count[i] / n) <= n * U, "share " + i + " is not the model's count " + count[i]);
            double q = e1[i].doubleValue();
            need(Math.abs(sh[i] - q) <= 6 * Math.sqrt(q * (1 - q) / n), "share " + i + " is " + sh[i] + ", chance " + q);
        }
        for (long seed = 2; seed < 12; seed++) {
            double[] s2 = DiscreteSampling.shares(page, 1, seed, 20000);
            for (int i = 0; i < 3; i++) {
                double q = e1[i].doubleValue();
                need(Math.abs(s2[i] - q) <= 6 * Math.sqrt(q * (1 - q) / 20000) + 20000 * U, "seed " + seed + ", share " + i);
            }
        }

        // 8: the worked numbers
        need(String.format("%.4f", e1[0].doubleValue()).equals("0.6652"), "tau 1: not 0.6652");
        need(String.format("%.4f", exact(page, 0.5)[0].doubleValue()).equals("0.8668"), "tau 0.5: not 0.8668");
        need(String.format("%.4f", exact(page, 2)[0].doubleValue()).equals("0.5065"), "tau 2: not 0.5065");
        need(String.format("%.4f", DiscreteSampling.chances(page, 1)[0]).equals("0.6652"), "class at tau 1: not 0.6652");
        need(String.format("%.4f", DiscreteSampling.chances(page, 0.5)[0]).equals("0.8668"), "class at tau 0.5: not 0.8668");
        need(String.format("%.4f", DiscreteSampling.chances(page, 2)[0]).equals("0.5065"), "class at tau 2: not 0.5065");
        String[] want = {"0.6664", "0.2440", "0.0896"};
        for (int i = 0; i < 3; i++) {
            need(String.format("%.4f", (double) count[i] / n).equals(want[i]), "the model's share " + i + " is not " + want[i]);
            need(String.format("%.4f", sh[i]).equals(want[i]), "share " + i + " is not " + want[i]);
        }

        System.out.println("OK B-discrete-sampling checks=" + checks);
        if (show) {
            System.out.println("exact chances at tau 1: " + e1[0].doubleValue() + " " + e1[1].doubleValue() + " " + e1[2].doubleValue());
            System.out.println("model counts " + count[0] + " " + count[1] + " " + count[2] + "; shares " + sh[0] + " " + sh[1] + " " + sh[2]);
        }
    }
}
