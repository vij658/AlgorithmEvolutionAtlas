// V1 · 2026-12-23 16:18 CST
import atlas.MarkovChain;
import java.math.BigInteger;
import java.util.Random;

/**
 * Referee for B-markov-chain. The second model is exact fractions (BigInteger numerator and
 * denominator): the next distribution as the sum rule over where the chain is now, T^n by exact
 * matrix products, and the stationary distribution by exact elimination on pi (T - I) = 0,
 * sum pi = 1. Every chance in the random chains is a multiple of 1/32 (or 1/64 for starts), so
 * the inputs are exact doubles and the fractions are the true values. Bounds derived before the
 * first run, u = 2^-53:
 *  1. one step, k = 1 to 6 states: each q[j] within 1.01 k u q[j] of the exact sum (k
 *     non-negative products, each exact here, summed in k - 1 roundings);
 *  2. n = 1 to 12 steps: the L1 distance to the exact p T^n at most 1.01 n k u, because each row
 *     of T adds to 1, so a step never enlarges an L1 error and adds at most 1.01 k u of its own;
 *  3. the result is a distribution: no entry negative, the total within 1.01 n k u of 1;
 *  4. a row that adds to 1.25, or has a negative entry, is refused;
 *  5. on the page's chain (0.9 and 0.1 are rounded inputs, each off by at most u relative, so
 *     the bound is 1.01 (k + 2) u q[j]): the class meets it, and a broken step that applies T
 *     itself instead of its transpose misses it (so check 1 can fail);
 *  6. stationary, all entries positive: with d the exact contraction factor of T in L1
 *     (1 - min over row pairs of sum_j min(T[i][j], T[i'][j])), the L1 distance to the exact pi
 *     is at most (k tol d + 1.01 k u) / (1 - d) + 2 k u: the next gap shrinks by d each step,
 *     the stop gap is at most tol in each entry, and rounding adds 1.01 k u per step;
 *  7. a chain that cycles with period 2 and whose stationary distribution is not uniform
 *     never settles from the uniform start: stationary refuses;
 *  8. two states leaving with chances a and b: the gap to pi = b / (a + b) shrinks by exactly
 *     1 - a - b each step (within the bound of check 2);
 *  9. simulation: 200000 seeded walks of three steps from state 0 on the page's chain end in
 *     state 0 within six standard deviations of the class's chance (sigma from that chance);
 * 10. the worked numbers: 0.5 / 0.6 = 0.8333 and three steps 0.844, from the exact model.
 */
public class BkMarkovChain {
    static final double U = 0x1p-53;
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-markov-chain " + why);
            System.exit(1);
        }
    }

    /** An exact fraction, always in lowest terms with a positive denominator. */
    static final class Frac {
        final BigInteger n, d;
        Frac(BigInteger n, BigInteger d) {
            if (d.signum() < 0) { n = n.negate(); d = d.negate(); }
            BigInteger g = n.gcd(d);
            if (g.signum() == 0) g = BigInteger.ONE;
            this.n = n.divide(g);
            this.d = d.divide(g);
        }
        static Frac of(long a, long b) { return new Frac(BigInteger.valueOf(a), BigInteger.valueOf(b)); }
        static final Frac ZERO = of(0, 1), ONE = of(1, 1);
        Frac add(Frac o) { return new Frac(n.multiply(o.d).add(o.n.multiply(d)), d.multiply(o.d)); }
        Frac sub(Frac o) { return add(o.neg()); }
        Frac mul(Frac o) { return new Frac(n.multiply(o.n), d.multiply(o.d)); }
        Frac div(Frac o) { return new Frac(n.multiply(o.d), d.multiply(o.n)); }
        Frac neg() { return new Frac(n.negate(), d); }
        int sign() { return n.signum(); }
        double value() { return new java.math.BigDecimal(n).divide(new java.math.BigDecimal(d), java.math.MathContext.DECIMAL128).doubleValue(); }
    }

    /** A random distribution over k states whose chances are multiples of 1/den, all at least min/den. */
    static long[] randomRow(Random r, int k, int den, int min) {
        long[] c = new long[k];
        int left = den - k * min;
        for (int i = 0; i < k; i++) c[i] = min;
        for (int s = 0; s < left; s++) c[r.nextInt(k)]++;
        return c;
    }

    static double[] toDouble(long[] c, int den) {
        double[] x = new double[c.length];
        for (int i = 0; i < c.length; i++) x[i] = (double) c[i] / den;
        return x;
    }

    static Frac[] toFrac(long[] c, int den) {
        Frac[] x = new Frac[c.length];
        for (int i = 0; i < c.length; i++) x[i] = Frac.of(c[i], den);
        return x;
    }

    /** The sum rule over where the chain is now, in fractions. */
    static Frac[] exactStep(Frac[] p, Frac[][] t) {
        int k = t.length;
        Frac[] q = new Frac[k];
        for (int j = 0; j < k; j++) {
            Frac s = Frac.ZERO;
            for (int i = 0; i < k; i++) s = s.add(p[i].mul(t[i][j]));
            q[j] = s;
        }
        return q;
    }

    static Frac[][] exactMul(Frac[][] a, Frac[][] b) {
        int k = a.length;
        Frac[][] c = new Frac[k][k];
        for (int i = 0; i < k; i++)
            for (int j = 0; j < k; j++) {
                Frac s = Frac.ZERO;
                for (int m = 0; m < k; m++) s = s.add(a[i][m].mul(b[m][j]));
                c[i][j] = s;
            }
        return c;
    }

    /** p T^n with T^n built by repeated exact matrix products (a different order from stepping). */
    static Frac[] exactPower(Frac[] p, Frac[][] t, int n) {
        int k = t.length;
        Frac[][] pw = new Frac[k][k];
        for (int i = 0; i < k; i++)
            for (int j = 0; j < k; j++) pw[i][j] = i == j ? Frac.ONE : Frac.ZERO;
        for (int s = 0; s < n; s++) pw = exactMul(pw, t);
        Frac[] q = new Frac[k];
        for (int j = 0; j < k; j++) {
            Frac s = Frac.ZERO;
            for (int i = 0; i < k; i++) s = s.add(p[i].mul(pw[i][j]));
            q[j] = s;
        }
        return q;
    }

    /** The exact stationary distribution: solve pi (T - I) = 0 with the last equation replaced by sum pi = 1. */
    static Frac[] exactStationary(Frac[][] t) {
        int k = t.length;
        Frac[][] a = new Frac[k][k + 1];
        for (int j = 0; j < k; j++) {          // equation j: sum_i pi_i (T[i][j] - [i == j]) = 0
            for (int i = 0; i < k; i++) a[j][i] = t[i][j].sub(i == j ? Frac.ONE : Frac.ZERO);
            a[j][k] = Frac.ZERO;
        }
        for (int i = 0; i < k; i++) a[k - 1][i] = Frac.ONE;
        a[k - 1][k] = Frac.ONE;
        for (int c = 0; c < k; c++) {
            int piv = c;
            while (a[piv][c].sign() == 0) piv++;
            Frac[] h = a[c]; a[c] = a[piv]; a[piv] = h;
            for (int r = 0; r < k; r++) {
                if (r == c || a[r][c].sign() == 0) continue;
                Frac f = a[r][c].div(a[c][c]);
                for (int m = c; m <= k; m++) a[r][m] = a[r][m].sub(f.mul(a[c][m]));
            }
        }
        Frac[] pi = new Frac[k];
        for (int i = 0; i < k; i++) pi[i] = a[i][k].div(a[i][i]);
        return pi;
    }

    /** The exact L1 contraction factor of a stochastic matrix. */
    static Frac contraction(Frac[][] t) {
        int k = t.length;
        Frac worst = Frac.ONE;               // min over pairs of the overlap
        for (int i = 0; i < k; i++)
            for (int i2 = i + 1; i2 < k; i2++) {
                Frac s = Frac.ZERO;
                for (int j = 0; j < k; j++) s = s.add(t[i][j].sub(t[i2][j]).sign() <= 0 ? t[i][j] : t[i2][j]);
                if (s.sub(worst).sign() < 0) worst = s;
            }
        return Frac.ONE.sub(worst);
    }

    static double l1(double[] q, Frac[] e) {
        double s = 0;
        for (int i = 0; i < q.length; i++) s += Math.abs(q[i] - e[i].value());
        return s;
    }

    static boolean refused(double[][] t) {
        try {
            MarkovChain.step(new double[] {0.5, 0.5}, t);
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }

    public static void main(String[] args) {
        boolean show = args.length > 0;
        Random r = new Random(12345L);

        // 1 to 3: random chains with chances in multiples of 1/32
        for (int trial = 0; trial < 600; trial++) {
            int k = 1 + r.nextInt(6);
            double[][] t = new double[k][];
            Frac[][] tf = new Frac[k][];
            for (int i = 0; i < k; i++) {
                long[] c = randomRow(r, k, 32, 0);
                t[i] = toDouble(c, 32);
                tf[i] = toFrac(c, 32);
            }
            long[] pc = randomRow(r, k, 64, 0);
            double[] p = toDouble(pc, 64);
            Frac[] pf = toFrac(pc, 64);
            double[] q = MarkovChain.step(p, t);
            Frac[] qe = exactStep(pf, tf);
            for (int j = 0; j < k; j++) {
                double e = qe[j].value();
                need(Math.abs(q[j] - e) <= 1.01 * k * U * e + Double.MIN_VALUE, "one step, state " + j + " of " + k);
            }
            int n = 1 + r.nextInt(12);
            double[] qn = MarkovChain.markovChain(p, t, n);
            Frac[] en = exactPower(pf, tf, n);
            double bound = 1.01 * n * k * U;
            need(l1(qn, en) <= bound, "n = " + n + " steps, k = " + k + ": L1 " + l1(qn, en) + " > " + bound);
            double tot = 0;
            for (double x : qn) {
                need(x >= 0, "a negative chance after " + n + " steps");
                tot += x;
            }
            need(Math.abs(tot - 1) <= bound + k * U, "the chances after " + n + " steps add to " + tot);
        }

        // 4: rows that are not distributions are refused
        need(refused(new double[][] {{0.5, 0.75}, {0.5, 0.5}}), "a row adding to 1.25 was taken");
        need(refused(new double[][] {{1.25, -0.25}, {0.5, 0.5}}), "a row with a negative chance was taken");
        need(!refused(new double[][] {{0.25, 0.75}, {0.5, 0.5}}), "a good chain was refused");

        // the page's chain: leave 0 with 0.1, leave 1 with 0.5
        double[][] page = {{0.9, 0.1}, {0.5, 0.5}};
        Frac[][] pageF = {{Frac.of(9, 10), Frac.of(1, 10)}, {Frac.of(1, 2), Frac.of(1, 2)}};

        // 5: the broken step (T itself, not its transpose) fails check 1 on the page's chain
        double[] start = {1, 0};
        double[] broken = {page[0][0] * start[0] + page[0][1] * start[1], page[1][0] * start[0] + page[1][1] * start[1]};
        Frac[] right = exactStep(new Frac[] {Frac.ONE, Frac.ZERO}, pageF);
        boolean caught = false;
        for (int j = 0; j < 2; j++) caught |= Math.abs(broken[j] - right[j].value()) > 1.01 * 4 * U * right[j].value();
        need(caught, "the broken step passed check 1");
        double[] good = MarkovChain.step(start, page);
        for (int j = 0; j < 2; j++)
            need(Math.abs(good[j] - right[j].value()) <= 1.01 * 4 * U * right[j].value(), "the page's chain one step, state " + j);

        // 6: stationary against the exact solution, all entries positive
        for (int trial = 0; trial < 120; trial++) {
            int k = 2 + r.nextInt(4);
            double[][] t = new double[k][];
            Frac[][] tf = new Frac[k][];
            for (int i = 0; i < k; i++) {
                long[] c = randomRow(r, k, 32, 2);
                t[i] = toDouble(c, 32);
                tf[i] = toFrac(c, 32);
            }
            double tol = 1e-13;
            double[] pi = MarkovChain.stationary(t, tol, 100000);
            Frac[] pe = exactStationary(tf);
            double dd = contraction(tf).value();
            double bound = (k * tol * dd + 1.01 * k * U) / (1 - dd) + 2 * k * U;
            need(dd < 1, "a positive chain does not contract");
            need(l1(pi, pe) <= bound, "stationary, k = " + k + ": L1 " + l1(pi, pe) + " > " + bound);
            Frac[] back = exactStep(pe, tf);
            for (int j = 0; j < k; j++) need(back[j].sub(pe[j]).sign() == 0, "the exact pi is not stationary");
        }
        Frac[] pagePi = exactStationary(pageF);
        need(pagePi[0].sub(Frac.of(5, 6)).sign() == 0, "the page's chain: pi0 is not 5/6 exactly");

        // 7: a period-2 chain with a non-uniform stationary distribution never settles
        double[][] cyc = {{0, 0.5, 0.5}, {1, 0, 0}, {1, 0, 0}};
        boolean threw = false;
        try {
            MarkovChain.stationary(cyc, 1e-9, 1000);
        } catch (IllegalStateException e) {
            threw = true;
        }
        need(threw, "a cycling chain was said to settle");
        double[] c2 = MarkovChain.markovChain(new double[] {1.0 / 3, 1.0 / 3, 1.0 / 3}, cyc, 2);
        need(Math.abs(c2[0] - 1.0 / 3) <= 8 * U, "the cycling chain does not return after two steps");

        // 8: two states: the gap to pi shrinks by exactly 1 - a - b each step
        for (int trial = 0; trial < 200; trial++) {
            int ai = 1 + r.nextInt(31), bi = 1 + r.nextInt(31);
            double a = ai / 32.0, b = bi / 32.0;
            double[][] t = {{1 - a, a}, {b, 1 - b}};
            Frac pi0 = Frac.of(bi, ai + bi);
            Frac ratio = Frac.of(32 - ai - bi, 32);
            Frac gap = Frac.ONE.sub(pi0);
            for (int n = 1; n <= 10; n++) {
                gap = gap.mul(ratio);
                double q0 = MarkovChain.markovChain(new double[] {1, 0}, t, n)[0];
                need(Math.abs(q0 - pi0.add(gap).value()) <= 1.01 * n * 2 * U + 2 * U,
                        "two states a = " + a + ", b = " + b + ", n = " + n);
            }
        }

        // 9: simulation of the page's chain from state 0, three steps
        int walks = 200000, home = 0;
        Random w = new Random(12345L);
        for (int s = 0; s < walks; s++) {
            int at = 0;
            for (int step = 0; step < 3; step++) {
                double x = w.nextDouble();
                at = x < page[at][0] ? 0 : 1;
            }
            if (at == 0) home++;
        }
        double p3 = MarkovChain.markovChain(start, page, 3)[0];
        double sigma = Math.sqrt(p3 * (1 - p3) / walks);
        double freq = (double) home / walks;
        need(Math.abs(freq - p3) <= 6 * sigma, "simulated " + freq + " against " + p3);

        // 10: the worked numbers from the exact model
        Frac[] e3 = exactPower(new Frac[] {Frac.ONE, Frac.ZERO}, pageF, 3);
        need(String.format("%.4f", pagePi[0].value()).equals("0.8333"), "long run is not 0.8333");
        need(String.format("%.3f", e3[0].value()).equals("0.844"), "three steps is not 0.844");
        double[] st = MarkovChain.stationary(page, 1e-12, 10000);
        need(String.format("%.4f", st[0]).equals("0.8333"), "stationary does not give 0.8333");
        need(String.format("%.3f", p3).equals("0.844"), "markovChain does not give 0.844");

        System.out.println("OK B-markov-chain checks=" + checks);
        if (show) {
            System.out.println("pi0 exact " + pagePi[0].n + "/" + pagePi[0].d + " = " + pagePi[0].value() + ", stationary " + st[0]);
            System.out.println("three steps exact " + e3[0].n + "/" + e3[0].d + " = " + e3[0].value() + ", class " + p3);
            System.out.println("simulated three steps " + freq + " (sigma " + sigma + ")");
        }
    }
}
