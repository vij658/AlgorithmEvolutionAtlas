// V1 · 2026-12-23 16:21 CST
import atlas.MarkovChainMonteCarlo;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.util.Random;

/**
 * Referee for B-markov-chain-monte-carlo. The second model is exact fractions on rings of k = 3
 * to 6 states with whole, distinct weights: the walk's transition matrix built from the Rule,
 * its long run w / sum w, the contraction factor d of T^m (m = 2k), and the walk's long-run
 * variance from the fundamental matrix Z = (I - T + Pi)^-1; the walk itself is replayed with the
 * JDK's own java.util.Random and exact comparisons u w[old] < w[new]. Bounds derived before the
 * first run, u0 = 2^-53:
 *  1. transitions(w): each entry within 4 u0 of the exact one (one rounded division, one product
 *     by 1/2, at most two rounded additions on the diagonal); rows add to 1 within 6 u0;
 *  2. balance of flows: w[i] T[i][j] = w[j] T[j][i] exactly in the model; in the class within
 *     4 u0 (w[i] + w[j]); a proposal that goes right with 3/4 and left with 1/4 breaks the
 *     balance in the model and its exact long run is not w / sum w (so check 2 can fail);
 *  3. longRun(w): the L1 distance to w / sum w at most
 *     m (k tol + 1.01 k u0 + 4 k u0) / (1 - d) + 2 k u0, tol = 1e-13: after the stop the next gaps
 *     shrink by d every m steps and never grow, rounding adds 1.01 k u0 a step, and the class's
 *     own T differs from the exact one by at most 4 u0 an entry;
 *  4. the walk replayed: markovChainMonteCarlo gives the replay's counts over n, within n u0;
 *     weights times 1024 give exactly the same shares (only ratios enter);
 *  5. the shares settle on w / sum w: each within six long-run deviations
 *     sqrt(pi (2 Z[j][j] - 1 - pi) / n) of pi, plus the burn-in bias, at most
 *     2 m d^floor(burn / m) / ((1 - d) n);
 *  6. the worked numbers: 0.4 and 0.25; shares 0.0996, 0.1986, 0.2977, 0.4040 with seed 1;
 *     longRun 0.1, 0.2, 0.3, 0.4.
 * Left out: the Breaks-when of separate peaks and of a too timid or too bold proposal, which are
 * about how long a run must be, not about a value the class returns.
 */
public class BkMarkovChainMonteCarlo {
    static final double U = 0x1p-53;
    static final MathContext MC = new MathContext(40);
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-markov-chain-monte-carlo " + why);
            System.exit(1);
        }
    }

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
        Frac sub(Frac o) { return new Frac(n.multiply(o.d).subtract(o.n.multiply(d)), d.multiply(o.d)); }
        Frac mul(Frac o) { return new Frac(n.multiply(o.n), d.multiply(o.d)); }
        Frac div(Frac o) { return new Frac(n.multiply(o.d), d.multiply(o.n)); }
        int cmp(Frac o) { return sub(o).n.signum(); }
        Frac min(Frac o) { return cmp(o) <= 0 ? this : o; }
        double value() { return new BigDecimal(n).divide(new BigDecimal(d), MC).doubleValue(); }
    }

    /** The Rule's matrix in fractions, proposing right with chance right and left with 1 - right. */
    static Frac[][] exactT(long[] w, Frac right) {
        int k = w.length;
        Frac[][] t = new Frac[k][k];
        for (int i = 0; i < k; i++) for (int j = 0; j < k; j++) t[i][j] = Frac.ZERO;
        for (int i = 0; i < k; i++) {
            int[] to = {(i + k - 1) % k, (i + 1) % k};
            Frac[] g = {Frac.ONE.sub(right), right};
            for (int s = 0; s < 2; s++) {
                Frac move = g[s].mul(Frac.ONE.min(Frac.of(w[to[s]], w[i])));
                t[i][to[s]] = t[i][to[s]].add(move);
                t[i][i] = t[i][i].add(g[s].sub(move));
            }
        }
        return t;
    }

    static Frac[][] mul(Frac[][] a, Frac[][] b) {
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

    static Frac contraction(Frac[][] t) {
        int k = t.length;
        Frac worst = Frac.ONE;
        for (int i = 0; i < k; i++)
            for (int i2 = i + 1; i2 < k; i2++) {
                Frac s = Frac.ZERO;
                for (int j = 0; j < k; j++) s = s.add(t[i][j].min(t[i2][j]));
                worst = worst.min(s);
            }
        return Frac.ONE.sub(worst);
    }

    /** Solve pi T = pi, sum pi = 1, exactly. */
    static Frac[] stationary(Frac[][] t) {
        int k = t.length;
        Frac[][] a = new Frac[k][k + 1];
        for (int j = 0; j < k; j++) {
            for (int i = 0; i < k; i++) a[j][i] = t[i][j].sub(i == j ? Frac.ONE : Frac.ZERO);
            a[j][k] = Frac.ZERO;
        }
        for (int i = 0; i < k; i++) a[k - 1][i] = Frac.ONE;
        a[k - 1][k] = Frac.ONE;
        return solve(a);
    }

    static Frac[] solve(Frac[][] a) {
        int k = a.length, cols = a[0].length;
        for (int c = 0; c < k; c++) {
            int piv = c;
            while (a[piv][c].n.signum() == 0) piv++;
            Frac[] h = a[c]; a[c] = a[piv]; a[piv] = h;
            for (int r = 0; r < k; r++) {
                if (r == c || a[r][c].n.signum() == 0) continue;
                Frac f = a[r][c].div(a[c][c]);
                for (int m = c; m < cols; m++) a[r][m] = a[r][m].sub(f.mul(a[c][m]));
            }
        }
        Frac[] x = new Frac[k];
        for (int i = 0; i < k; i++) x[i] = a[i][cols - 1].div(a[i][i]);
        return x;
    }

    /** Z[j][j] of the fundamental matrix (I - T + Pi)^-1: column j solves (I - T + Pi) z = e_j. */
    static Frac zjj(Frac[][] t, Frac[] pi, int j) {
        int k = t.length;
        Frac[][] a = new Frac[k][k + 1];
        for (int r = 0; r < k; r++) {
            for (int c = 0; c < k; c++) a[r][c] = (r == c ? Frac.ONE : Frac.ZERO).sub(t[r][c]).add(pi[c]);
            a[r][k] = r == j ? Frac.ONE : Frac.ZERO;
        }
        return solve(a)[j];
    }

    static long[] weights(Random r, int k) {
        long[] w = new long[k];
        boolean[] used = new boolean[41];
        for (int i = 0; i < k; i++) {
            int v;
            do v = 1 + r.nextInt(40); while (used[v]);
            used[v] = true;
            w[i] = v;
        }
        return w;
    }

    static double[] toD(long[] w, long scale) {
        double[] x = new double[w.length];
        for (int i = 0; i < w.length; i++) x[i] = (double) (w[i] * scale);
        return x;
    }

    /** The walk replayed with the JDK generator and exact comparisons; counts after burn-in. */
    static long[] replay(long[] w, long seed, int burn, int n) {
        int k = w.length, state = 0;
        long[] c = new long[k];
        Random r = new Random(seed);
        for (int s = 0; s < burn + n; s++) {
            int next = (state + (r.nextDouble() < 0.5 ? k - 1 : 1)) % k;
            BigDecimal u = new BigDecimal(r.nextDouble());
            if (w[next] >= w[state] || u.multiply(BigDecimal.valueOf(w[state])).compareTo(BigDecimal.valueOf(w[next])) < 0) state = next;
            if (s >= burn) c[state]++;
        }
        return c;
    }

    public static void main(String[] args) {
        boolean show = args.length > 0;
        Random r = new Random(12345L);
        Frac half = Frac.of(1, 2);

        for (int trial = 0; trial < 40; trial++) {
            int k = 3 + r.nextInt(4);
            long[] w = weights(r, k);
            double[] wd = toD(w, 1);
            String what = "ring " + java.util.Arrays.toString(w);
            Frac[][] te = exactT(w, half);
            double[][] t = MarkovChainMonteCarlo.transitions(wd);
            long total = 0;
            for (long v : w) total += v;

            // 1 and 2
            for (int i = 0; i < k; i++) {
                double row = 0;
                for (int j = 0; j < k; j++) {
                    need(Math.abs(t[i][j] - te[i][j].value()) <= 4 * U, what + ": T[" + i + "][" + j + "]");
                    row += t[i][j];
                    need(Frac.of(w[i], 1).mul(te[i][j]).cmp(Frac.of(w[j], 1).mul(te[j][i])) == 0, what + ": the model's flows do not balance");
                    need(Math.abs(w[i] * t[i][j] - w[j] * t[j][i]) <= 4 * U * (w[i] + w[j]), what + ": the class's flows do not balance");
                }
                need(Math.abs(row - 1) <= 6 * U, what + ": row " + i + " adds to " + row);
            }
            Frac[] skewPi = stationary(exactT(w, Frac.of(3, 4)));
            boolean differs = false;
            for (int i = 0; i < k; i++) differs |= skewPi[i].cmp(Frac.of(w[i], total)) != 0;
            need(differs, what + ": a lopsided proposal still gives w / sum w");

            // 3
            int m = 2 * k;
            Frac[][] pw = te;
            for (int s = 1; s < m; s++) pw = mul(pw, te);
            double d = contraction(pw).value();
            need(d < 1, what + ": T^" + m + " does not contract");
            double[] lr = MarkovChainMonteCarlo.longRun(wd);
            double l1 = 0;
            for (int i = 0; i < k; i++) l1 += Math.abs(lr[i] - (double) w[i] / total);
            double bound = m * (k * 1e-13 + 1.01 * k * U + 4 * k * U) / (1 - d) + 2 * k * U;
            need(l1 <= bound, what + ": longRun is " + l1 + " from w / sum w, bound " + bound);

            // 4 and 5
            long seed = r.nextLong();
            int burn = 200 + r.nextInt(800), n = 20000 + r.nextInt(30000);
            double[] sh = MarkovChainMonteCarlo.markovChainMonteCarlo(wd, seed, burn, n);
            long[] c = replay(w, seed, burn, n);
            double[] sh2 = MarkovChainMonteCarlo.markovChainMonteCarlo(toD(w, 1024), seed, burn, n);
            Frac[] pi = new Frac[k];
            for (int i = 0; i < k; i++) pi[i] = Frac.of(w[i], total);
            double bias = 2 * m * Math.pow(d, Math.floor((double) burn / m)) / ((1 - d) * n);
            for (int j = 0; j < k; j++) {
                need(Math.abs(sh[j] - (double) c[j] / n) <= n * U, what + ": share " + j + " is not the replay's " + c[j] + "/" + n);
                need(sh2[j] == sh[j], what + ": weights times 1024 changed share " + j);
                double p = pi[j].value();
                double avar = pi[j].mul(zjj(te, pi, j).mul(Frac.of(2, 1)).sub(Frac.ONE).sub(pi[j])).value();
                need(avar > 0, what + ": long-run variance is not positive");
                need(Math.abs(sh[j] - p) <= 6 * Math.sqrt(avar / n) + bias, what + ": share " + j + " is " + sh[j] + ", pi " + p);
            }
        }

        // 6: the worked numbers
        long[] page = {1, 2, 3, 4};
        double[] pd = toD(page, 1);
        need(String.format("%.1f", 4.0 / (1 + 2 + 3 + 4)).equals("0.4"), "the long-run share of weight 4 is not 0.4");
        Frac acc = Frac.ONE.min(Frac.of(1, 4));
        need(acc.cmp(Frac.of(1, 4)) == 0, "accepting 4 to 1 is not 0.25 in the model");
        double[][] pt = MarkovChainMonteCarlo.transitions(pd);
        need(Math.abs(pt[3][0] - 0.5 * 0.25) <= 4 * U, "the class does not move from weight 4 to weight 1 with 0.5 times 0.25");
        double[] s1 = MarkovChainMonteCarlo.markovChainMonteCarlo(pd, 1, 1000, 100000);
        long[] c1 = replay(page, 1, 1000, 100000);
        String[] want = {"0.0996", "0.1986", "0.2977", "0.4040"};
        for (int j = 0; j < 4; j++) {
            need(String.format("%.4f", s1[j]).equals(want[j]), "seed 1 share " + j + " is not " + want[j]);
            need(String.format("%.4f", c1[j] / 100000.0).equals(want[j]), "the replay's share " + j + " is not " + want[j]);
        }
        double[] lr = MarkovChainMonteCarlo.longRun(pd);
        String[] wantL = {"0.1", "0.2", "0.3", "0.4"};
        for (int j = 0; j < 4; j++) need(String.format("%.1f", lr[j]).equals(wantL[j]), "longRun " + j + " is not " + wantL[j]);

        System.out.println("OK B-markov-chain-monte-carlo checks=" + checks);
        if (show) {
            System.out.println("seed 1 shares " + java.util.Arrays.toString(s1));
            System.out.println("replay counts " + java.util.Arrays.toString(c1));
            System.out.println("longRun " + java.util.Arrays.toString(lr));
        }
    }
}
