// V1 · 2026-12-23 16:23 CST
import atlas.HiddenMarkovModel;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.util.Random;

/**
 * Referee for B-hidden-markov-model. The second model is the sum over every hidden path in exact
 * fractions (start, transition and emission chances are multiples of 1/16, so the doubles are
 * exact), giving P(signals) and the last state's posterior P(s_T = i | signals); for 2000
 * signals, a normalised forward pass in 40-digit decimals. Bounds derived before the first run,
 * u = 2^-53, L = the largest |ln| of any predicted chance, emission chance or step total in the
 * exact model:
 *  1. ln P: the class within T (2k + 10) u (1 + L) of ln of the exact path sum: each step takes
 *     two logs (u each, scaled by their size), log-sum-exp adds (k + 2) u (1 + |max|), the
 *     exponential and the division of the correction add 2u, and the belief carried in brings the
 *     previous steps' error, which the normalisation keeps additive;
 *  2. the belief after the last signal: each entry within the same bound of the exact posterior,
 *     no entry negative, the total within 2k u + the bound of 1;
 *  3. bruteForce: within 1.01 (2T + k^T) u P of the exact sum (2T rounded products a path,
 *     k^T rounded additions);
 *  4. a broken pass that skips the predict step misses check 1 on the page's two umbrellas;
 *  5. long runs: the signals umbrella, umbrella, none repeated (none first) for 2000 days: the
 *     plain product of the step totals is exactly 0 in doubles, the class gives a finite ln P
 *     within 2000 (2k + 10) u (1 + L) + 2000 * 2u (1 + |ln total|) of the decimal forward pass, and
 *     that is -1544.78;
 *  6. the worked numbers: P(both umbrellas) = 0.3515 by the exact path sum, by bruteForce and by
 *     exp of the class's ln P; P(rain on day 2 | both) = 0.8834; 5^20 = 95367431640625 paths
 *     against 5 * 5 * 20 = 500 products.
 * Not decided here: the page's link to A-principle-of-optimality, a comparison of method, not a value.
 */
public class BkHiddenMarkovModel {
    static final double U = 0x1p-53;
    static final MathContext MC = new MathContext(40);
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-hidden-markov-model " + why);
            System.exit(1);
        }
    }

    static final class Frac {
        final BigInteger n, d;
        Frac(BigInteger n, BigInteger d) {
            BigInteger g = n.gcd(d);
            if (g.signum() == 0) g = BigInteger.ONE;
            this.n = n.divide(g);
            this.d = d.divide(g);
        }
        static Frac of(long a, long b) { return new Frac(BigInteger.valueOf(a), BigInteger.valueOf(b)); }
        static final Frac ZERO = of(0, 1), ONE = of(1, 1);
        Frac add(Frac o) { return new Frac(n.multiply(o.d).add(o.n.multiply(d)), d.multiply(o.d)); }
        Frac mul(Frac o) { return new Frac(n.multiply(o.n), d.multiply(o.d)); }
        Frac div(Frac o) { return new Frac(n.multiply(o.d), d.multiply(o.n)); }
        BigDecimal dec() { return new BigDecimal(n).divide(new BigDecimal(d), MC); }
        double value() { return dec().doubleValue(); }
        /** ln of a positive fraction, good to about 1e-15 relative: logs of numerator and denominator by bit length. */
        double ln() {
            return lnBig(n) - lnBig(d);
        }
        static double lnBig(BigInteger x) {
            int shift = Math.max(0, x.bitLength() - 60);
            return Math.log(x.shiftRight(shift).doubleValue()) + shift * Math.log(2);
        }
    }

    /** {P(signals), the alpha of the last step by state} as an exact sum over every hidden path. */
    static Frac[] pathSum(Frac[] init, Frac[][] t, Frac[][] e, int[] obs) {
        int k = init.length, n = obs.length;
        long paths = 1;
        for (int s = 0; s < n; s++) paths *= k;
        Frac[] last = new Frac[k + 1];
        for (int i = 0; i <= k; i++) last[i] = Frac.ZERO;
        for (long code = 0; code < paths; code++) {
            long c = code;
            int prev = -1, st = 0;
            Frac pr = Frac.ONE;
            for (int s = 0; s < n; s++) {
                st = (int) (c % k);
                c /= k;
                pr = pr.mul(prev < 0 ? init[st] : t[prev][st]).mul(e[st][obs[s]]);
                prev = st;
            }
            last[0] = last[0].add(pr);
            last[1 + st] = last[1 + st].add(pr);
        }
        return last;
    }

    /** L of the bound: the largest |ln| of a predicted chance, an emission or a step total, from exact normalised forward. */
    static double bigL(Frac[] init, Frac[][] t, Frac[][] e, int[] obs) {
        int k = init.length;
        Frac[] b = init.clone();
        double l = 0;
        for (int s = 0; s < obs.length; s++) {
            Frac[] pred = new Frac[k];
            for (int j = 0; j < k; j++) {
                if (s == 0) { pred[j] = b[j]; continue; }
                Frac x = Frac.ZERO;
                for (int i = 0; i < k; i++) x = x.add(b[i].mul(t[i][j]));
                pred[j] = x;
            }
            Frac tot = Frac.ZERO;
            Frac[] joint = new Frac[k];
            for (int i = 0; i < k; i++) {
                joint[i] = pred[i].mul(e[i][obs[s]]);
                tot = tot.add(joint[i]);
                l = Math.max(l, Math.abs(pred[i].ln()));
                l = Math.max(l, Math.abs(e[i][obs[s]].ln()));
            }
            l = Math.max(l, Math.abs(tot.ln()));
            for (int i = 0; i < k; i++) b[i] = joint[i].div(tot);
        }
        return l;
    }

    static Frac[] rowF(Random r, int k) {
        long[] c = new long[k];
        for (int i = 0; i < k; i++) c[i] = 1;
        for (int s = 0; s < 16 - k; s++) c[r.nextInt(k)]++;
        Frac[] f = new Frac[k];
        for (int i = 0; i < k; i++) f[i] = Frac.of(c[i], 16);
        return f;
    }

    static double[] d(Frac[] f) {
        double[] x = new double[f.length];
        for (int i = 0; i < f.length; i++) x[i] = f[i].value();
        return x;
    }

    static double[][] d(Frac[][] f) {
        double[][] x = new double[f.length][];
        for (int i = 0; i < f.length; i++) x[i] = d(f[i]);
        return x;
    }

    /** A pass that never moves the chain: the belief is only corrected. */
    static double brokenLogLik(double[] init, double[][] e, int[] obs) {
        double[] b = init.clone();
        double ll = 0;
        for (int o : obs) {
            double tot = 0;
            for (int i = 0; i < b.length; i++) tot += b[i] * e[i][o];
            for (int i = 0; i < b.length; i++) b[i] = b[i] * e[i][o] / tot;
            ll += Math.log(tot);
        }
        return ll;
    }

    public static void main(String[] args) {
        boolean show = args.length > 0;
        Random r = new Random(12345L);

        // 1 to 3 on random small models
        for (int trial = 0; trial < 300; trial++) {
            int k = 1 + r.nextInt(4), m = 1 + r.nextInt(3);
            int len = 1 + r.nextInt(k <= 2 ? 9 : 6);
            Frac[] init = rowF(r, k);
            Frac[][] t = new Frac[k][], e = new Frac[k][];
            for (int i = 0; i < k; i++) {
                t[i] = rowF(r, k);
                e[i] = rowF(r, m);
            }
            int[] obs = new int[len];
            for (int s = 0; s < len; s++) obs[s] = r.nextInt(m);
            Frac[] ex = pathSum(init, t, e, obs);
            double L = bigL(init, t, e, obs);
            double bound = len * (2 * k + 10) * U * (1 + L);
            double[] got = HiddenMarkovModel.hiddenMarkovModel(d(init), d(t), d(e), obs);
            String what = "k = " + k + ", m = " + m + ", T = " + len;
            need(Math.abs(got[0] - ex[0].ln()) <= bound + 4 * U * (1 + L), what + ": ln P " + got[0] + " against " + ex[0].ln());
            double tot = 0;
            for (int i = 0; i < k; i++) {
                double post = ex[1 + i].div(ex[0]).value();
                need(Math.abs(got[1 + i] - post) <= bound, what + ": belief " + i + " is " + got[1 + i] + ", posterior " + post);
                need(got[1 + i] >= 0, what + ": a negative belief");
                tot += got[1 + i];
            }
            need(Math.abs(tot - 1) <= 2 * k * U + bound, what + ": the belief adds to " + tot);
            long paths = 1;
            for (int s = 0; s < len; s++) paths *= k;
            double bf = HiddenMarkovModel.bruteForce(d(init), d(t), d(e), obs);
            double p = ex[0].value();
            need(Math.abs(bf - p) <= 1.01 * (2 * len + paths) * U * p, what + ": bruteForce " + bf + " against " + p);
        }

        // the page's model: state 0 rain, 1 dry; signal 0 umbrella, 1 none
        Frac[] initF = {Frac.of(1, 2), Frac.of(1, 2)};
        Frac[][] tF = {{Frac.of(7, 10), Frac.of(3, 10)}, {Frac.of(3, 10), Frac.of(7, 10)}};
        Frac[][] eF = {{Frac.of(9, 10), Frac.of(1, 10)}, {Frac.of(2, 10), Frac.of(8, 10)}};
        double[] init = {0.5, 0.5};
        double[][] t = {{0.7, 0.3}, {0.3, 0.7}}, e = {{0.9, 0.1}, {0.2, 0.8}};
        int[] two = {0, 0};
        Frac[] ex2 = pathSum(initF, tF, eF, two);
        double L2 = bigL(initF, tF, eF, two);
        // 0.7, 0.3, 0.9, 0.1, 0.2, 0.8 are rounded inputs (u relative each): 2T more roundings a path
        double b2 = 2 * (2 * 2 + 10) * U * (1 + L2) + 8 * U;
        double[] got2 = HiddenMarkovModel.hiddenMarkovModel(init, t, e, two);
        need(Math.abs(got2[0] - ex2[0].ln()) <= b2, "two umbrellas: ln P " + got2[0]);

        // 4: the broken pass misses
        need(Math.abs(brokenLogLik(init, e, two) - ex2[0].ln()) > b2, "a pass without the predict step passed check 1");

        // 5: 2000 signals
        int n = 2000;
        int[] obs = new int[n];
        for (int s = 0; s < n; s++) obs[s] = s % 3 == 0 ? 1 : 0;
        double plain = 1;
        double[] alpha = init.clone();
        for (int s = 0; s < n; s++) {                       // unnormalised forward in doubles
            double[] pred = new double[2];
            for (int j = 0; j < 2; j++) pred[j] = s == 0 ? alpha[j] : alpha[0] * t[0][j] + alpha[1] * t[1][j];
            for (int j = 0; j < 2; j++) alpha[j] = pred[j] * e[j][obs[s]];
        }
        plain = alpha[0] + alpha[1];
        need(plain == 0.0, "the plain product over 2000 signals is " + plain + ", not 0");
        BigDecimal[] b = {new BigDecimal("0.5"), new BigDecimal("0.5")};
        BigDecimal[][] tb = {{new BigDecimal("0.7"), new BigDecimal("0.3")}, {new BigDecimal("0.3"), new BigDecimal("0.7")}};
        BigDecimal[][] eb = {{new BigDecimal("0.9"), new BigDecimal("0.1")}, {new BigDecimal("0.2"), new BigDecimal("0.8")}};
        double lnP = 0, lnErr = 0, bigLong = 0;
        for (int s = 0; s < n; s++) {
            BigDecimal[] pred = new BigDecimal[2];
            for (int j = 0; j < 2; j++)
                pred[j] = s == 0 ? b[j] : b[0].multiply(tb[0][j], MC).add(b[1].multiply(tb[1][j], MC), MC);
            BigDecimal j0 = pred[0].multiply(eb[0][obs[s]], MC), j1 = pred[1].multiply(eb[1][obs[s]], MC);
            BigDecimal tot = j0.add(j1, MC);
            double lt = Math.log(tot.doubleValue());
            lnP += lt;
            lnErr += 2 * U * (1 + Math.abs(lt));
            for (int j = 0; j < 2; j++) bigLong = Math.max(bigLong, Math.abs(Math.log(pred[j].doubleValue())));
            bigLong = Math.max(bigLong, Math.max(Math.abs(lt), Math.abs(Math.log(0.1))));
            b[0] = j0.divide(tot, MC);
            b[1] = j1.divide(tot, MC);
        }
        double[] longRun = HiddenMarkovModel.hiddenMarkovModel(init, t, e, obs);
        double bLong = n * (2 * 2 + 10) * U * (1 + bigLong) + lnErr + 8 * n * U;
        need(Double.isFinite(longRun[0]), "2000 signals: ln P is not finite");
        need(Math.abs(longRun[0] - lnP) <= bLong, "2000 signals: ln P " + longRun[0] + " against the decimal pass " + lnP);
        need(String.format("%.2f", lnP).equals("-1544.78"), "2000 signals: the decimal pass gives " + lnP);
        need(String.format("%.2f", longRun[0]).equals("-1544.78"), "2000 signals: the class gives " + longRun[0]);

        // 6: the worked numbers
        need(String.format("%.4f", ex2[0].value()).equals("0.3515"), "both umbrellas is not 0.3515 exactly");
        need(ex2[0].n.equals(BigInteger.valueOf(703)) && ex2[0].d.equals(BigInteger.valueOf(2000)), "both umbrellas is not 703/2000");
        need(String.format("%.4f", HiddenMarkovModel.bruteForce(init, t, e, two)).equals("0.3515"), "bruteForce is not 0.3515");
        need(String.format("%.4f", Math.exp(got2[0])).equals("0.3515"), "the class's ln P is not ln 0.3515");
        need(String.format("%.4f", ex2[1].div(ex2[0]).value()).equals("0.8834"), "rain on day 2 is not 0.8834 exactly");
        need(String.format("%.4f", got2[1]).equals("0.8834"), "the class's rain on day 2 is not 0.8834");
        need(BigInteger.valueOf(5).pow(20).equals(new BigInteger("95367431640625")), "5^20");
        need(5 * 5 * 20 == 500, "5 * 5 * 20");

        System.out.println("OK B-hidden-markov-model checks=" + checks);
        if (show) {
            System.out.println("two umbrellas: exact " + ex2[0].n + "/" + ex2[0].d + ", class ln P " + got2[0] + ", rain " + got2[1]);
            System.out.println("2000 signals: class " + longRun[0] + ", decimal pass " + lnP + ", bound " + bLong);
        }
    }
}
