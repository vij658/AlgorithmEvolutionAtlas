// V1 · 2026-12-23 16:11 CST
import atlas.FeatureMaps;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * Referee for B-feature-maps. The second model lists the exponents of every product itself and
 * solves least squares in exact fractions. Every bound was derived before the first run.
 *  1. with the inputs different primes, featureMaps gives every product of degree 1 to k exactly
 *     once, lowest degree first; count() is C(d + k, k) - 1; lift and predict are the line on them;
 *  2. least squares on lifted rows: the class's knobs are the exact ones, within
 *     2 * 2^(p-1) * 3p * u * kappa * max|theta|, and a polynomial truth is found again;
 *  3. XOR: with the product the knobs are (1, 1, -2, 0) and the error 0; without it they are
 *     (0, 0, 1/2) with error 1/4, and no line with whole-number knobs up to 6 splits the classes;
 *  4. a circle is a straight cut in the squared inputs, and a line in the inputs cannot do it
 *     (its score in the middle is the average of two scores outside);
 *  5. 0-or-1 inputs: the square repeats the input, so the exact normal equations are singular and
 *     the class refuses; crosses() keeps only different products and has one answer;
 *  6. eight knobs on eight rows: no training error, yet one step beyond the rows the squared miss
 *     averages C(16, 8) - 1 times the noise variance (within 6 sd of 200 draws), a line under 1;
 *  7. bestDegree is the first degree with the smallest exact validation error;
 *  8. the page's numbers: 0.25 and 0, five features, 176850.
 */
public class BkFeatureMaps {
    static final double U = 0x1p-53;
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-feature-maps " + why);
            System.exit(1);
        }
    }

    static final class Q {
        final BigInteger n, d;

        Q(BigInteger n, BigInteger d) {
            if (d.signum() < 0) {
                n = n.negate();
                d = d.negate();
            }
            BigInteger g = n.gcd(d);
            if (g.signum() == 0) g = BigInteger.ONE;
            this.n = n.divide(g);
            this.d = d.divide(g);
        }

        static Q of(long v) { return new Q(BigInteger.valueOf(v), BigInteger.ONE); }
        static Q of(long v, long d) { return new Q(BigInteger.valueOf(v), BigInteger.valueOf(d)); }
        Q add(Q o) { return new Q(n.multiply(o.d).add(o.n.multiply(d)), d.multiply(o.d)); }
        Q sub(Q o) { return new Q(n.multiply(o.d).subtract(o.n.multiply(d)), d.multiply(o.d)); }
        Q mul(Q o) { return new Q(n.multiply(o.n), d.multiply(o.d)); }
        Q div(Q o) { return new Q(n.multiply(o.d), d.multiply(o.n)); }
        boolean zero() { return n.signum() == 0; }
        int cmp(Q o) { return n.multiply(o.d).compareTo(o.n.multiply(d)); }
        double val() { return new BigDecimal(n).divide(new BigDecimal(d), MathContext.DECIMAL64).doubleValue(); }
    }

    /** Exact answer of (A^T A) theta = A^T y; null when singular; kappa[0] gets the row-sum condition. */
    static Q[] exact(long[][] a, long[] y, double[] kappa) {
        int m = y.length, p = a[0].length;
        Q[][] g = new Q[p][2 * p + 1];
        double normM = 0;
        for (int i = 0; i < p; i++) {
            double row = 0;
            for (int j = 0; j < p; j++) {
                long s = 0;
                for (int k = 0; k < m; k++) s += a[k][i] * a[k][j];
                g[i][j] = Q.of(s);
                row += Math.abs((double) s);
                g[i][p + 1 + j] = Q.of(i == j ? 1 : 0);
            }
            normM = Math.max(normM, row);
            long s = 0;
            for (int k = 0; k < m; k++) s += a[k][i] * y[k];
            g[i][p] = Q.of(s);
        }
        for (int c = 0; c < p; c++) {
            int piv = -1;
            for (int i = c; i < p && piv < 0; i++) if (!g[i][c].zero()) piv = i;
            if (piv < 0) return null;
            Q[] h = g[piv];
            g[piv] = g[c];
            g[c] = h;
            Q lead = g[c][c];
            for (int j = 0; j <= 2 * p; j++) g[c][j] = g[c][j].div(lead);
            for (int i = 0; i < p; i++) {
                if (i == c || g[i][c].zero()) continue;
                Q f = g[i][c];
                for (int j = 0; j <= 2 * p; j++) g[i][j] = g[i][j].sub(f.mul(g[c][j]));
            }
        }
        Q[] t = new Q[p];
        double normI = 0;
        for (int i = 0; i < p; i++) {
            t[i] = g[i][p];
            double row = 0;
            for (int j = 0; j < p; j++) row += Math.abs(g[i][p + 1 + j].val());
            normI = Math.max(normI, row);
        }
        if (kappa != null) kappa[0] = normM * normI;
        return t;
    }

    static double bound(int p, double kappa, Q[] t) {
        double big = 1;
        for (Q v : t) big = Math.max(big, Math.abs(v.val()));
        return 2 * Math.pow(2, p - 1) * 3 * p * U * kappa * big;
    }

    /** Every exponent vector of total degree 1 to k on d inputs. */
    static List<int[]> exponents(int d, int k) {
        List<int[]> out = new ArrayList<>();
        fill(new int[d], 0, k, out);
        return out;
    }

    static void fill(int[] e, int at, int left, List<int[]> out) {
        if (at == e.length) {
            if (Arrays.stream(e).sum() > 0) out.add(e.clone());
            return;
        }
        for (int v = 0; v <= left; v++) {
            e[at] = v;
            fill(e, at + 1, left - v, out);
        }
        e[at] = 0;
    }

    static long[] ones(long[] row) {
        long[] out = Arrays.copyOf(row, row.length + 1);
        out[row.length] = 1;
        return out;
    }

    /** Whole-number features of the given degree, in the class's order (checked in 1), plus a 1. */
    static long[][] design(long[][] x, int columns, int degree) {
        long[][] a = new long[x.length][];
        for (int i = 0; i < x.length; i++) {
            double[] in = new double[x[i].length];
            for (int j = 0; j < in.length; j++) in[j] = x[i][j];
            double[] phi = FeatureMaps.featureMaps(in, degree);
            long[] row = new long[columns];
            for (int j = 0; j < columns; j++) row[j] = (long) phi[j];
            a[i] = ones(row);
        }
        return a;
    }

    static double[][] d(long[][] v) {
        double[][] out = new double[v.length][];
        for (int i = 0; i < v.length; i++) {
            out[i] = new double[v[i].length];
            for (int j = 0; j < v[i].length; j++) out[i][j] = v[i][j];
        }
        return out;
    }

    static double[] d(long[] v) {
        double[] out = new double[v.length];
        for (int i = 0; i < v.length; i++) out[i] = v[i];
        return out;
    }

    static Q mse(long[][] a, long[] y, Q[] t) {
        Q s = Q.of(0);
        for (int i = 0; i < y.length; i++) {
            Q miss = Q.of(-y[i]);
            for (int j = 0; j < t.length; j++) miss = miss.add(t[j].mul(Q.of(a[i][j])));
            s = s.add(miss.mul(miss));
        }
        return s.div(Q.of(y.length));
    }

    static boolean refuses(double[][] lifted, double[] y) {
        try {
            FeatureMaps.fit(lifted, y);
            return false;
        } catch (IllegalArgumentException refused) {
            return true;
        }
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        long[] primes = {2, 3, 5, 7};

        // 1. every product once
        for (int d = 1; d <= 4; d++) {
            for (int k = 1; k <= 4; k++) {
                double[] x = new double[d];
                for (int j = 0; j < d; j++) x[j] = primes[j];
                double[] phi = FeatureMaps.featureMaps(x, k);
                List<int[]> all = exponents(d, k);
                need(phi.length == all.size() && FeatureMaps.count(d, k) == all.size(), "not as many features as products");
                long[] want = new long[all.size()], got = new long[phi.length];
                for (int i = 0; i < want.length; i++) {
                    long v = 1;
                    for (int j = 0; j < d; j++) for (int e = 0; e < all.get(i)[j]; e++) v *= primes[j];
                    want[i] = v;
                    got[i] = (long) phi[i];
                    need(phi[i] == got[i], "a feature that is not a whole product");
                }
                int last = 1;
                for (long v : got) {
                    int degree = 0;
                    for (long p : primes) while (v % p == 0) {
                        v /= p;
                        degree++;
                    }
                    need(v == 1 && degree >= last, "features are not listed lowest degree first");
                    last = degree;
                }
                Arrays.sort(want);
                Arrays.sort(got);
                need(Arrays.equals(want, got), "featureMaps is not every product up to the degree, each once");
                double[][] rows = {x, x};
                for (double[] row : FeatureMaps.lift(rows, k)) need(Arrays.equals(row, phi), "lift is not featureMaps of every row");
                double[] knobs = new double[phi.length + 1];
                long line = 0;
                for (int i = 0; i <= phi.length; i++) {
                    knobs[i] = r.nextInt(11) - 5;
                    line += (long) knobs[i] * (i < phi.length ? (long) phi[i] : 1);
                }
                need(FeatureMaps.predict(knobs, phi) == line, "predict is not w . phi + b");
            }
        }
        for (int d = 1; d <= 100; d++) {
            for (int k = 1; k <= 4; k++) {
                BigInteger c = BigInteger.ONE;
                for (int i = 1; i <= k; i++) c = c.multiply(BigInteger.valueOf(d + i)).divide(BigInteger.valueOf(i));
                need(c.subtract(BigInteger.ONE).equals(BigInteger.valueOf(FeatureMaps.count(d, k))), "count is not C(d + k, k) - 1");
            }
        }

        // 2. least squares on lifted rows
        int solved = 0, refused = 0;
        for (int trial = 0; trial < 1500; trial++) {
            int d = 1 + r.nextInt(2), k = 1 + r.nextInt(3), p = (int) FeatureMaps.count(d, k);
            int m = p + 2 + r.nextInt(4);
            long[][] x = new long[m][d];
            long[] y = new long[m], truth = new long[p + 1];
            for (int j = 0; j <= p; j++) truth[j] = r.nextInt(7) - 3;
            for (long[] row : x) for (int j = 0; j < d; j++) row[j] = r.nextInt(5) - 2;
            long[][] a = design(x, p, k);
            boolean clean = r.nextBoolean();
            for (int i = 0; i < m; i++) {
                if (!clean) y[i] = r.nextInt(21) - 10;
                else for (int j = 0; j <= p; j++) y[i] += truth[j] * a[i][j];
            }
            double[] kappa = new double[1];
            Q[] t = exact(a, y, kappa);
            double[][] lifted = FeatureMaps.lift(d(x), k);
            if (t == null) {
                need(refuses(lifted, d(y)), "a singular system was given an answer");
                refused++;
                continue;
            }
            if (clean) for (int j = 0; j <= p; j++) need(t[j].cmp(Q.of(truth[j])) == 0, "a polynomial truth is not the exact answer");
            double tol = bound(p + 1, kappa[0], t);
            if (tol > 1e-6) continue;
            double[] got = FeatureMaps.fit(lifted, d(y));
            for (int j = 0; j <= p; j++) need(Math.abs(got[j] - t[j].val()) <= tol, "fit is not the least squares answer on the lifted rows");
            solved++;
        }
        need(solved >= 500 && refused >= 20, "too few solvable or singular cases");

        // 3. XOR
        double[][] square = {{0, 0}, {0, 1}, {1, 0}, {1, 1}};
        long[][] corners = {{0, 0}, {0, 1}, {1, 0}, {1, 1}};
        long[] parity = {0, 1, 1, 0};
        double[][] crossed = new double[4][];
        long[][] crossedExact = new long[4][];
        for (int i = 0; i < 4; i++) {
            crossed[i] = FeatureMaps.crosses(square[i]);
            need(crossed[i].length == 3 && crossed[i][0] == square[i][0] && crossed[i][1] == square[i][1]
                    && crossed[i][2] == square[i][0] * square[i][1], "crosses of two inputs are not x1, x2, x1 x2");
            long[] row = {corners[i][0], corners[i][1], corners[i][0] * corners[i][1]};
            crossedExact[i] = ones(row);
        }
        Q[] with = exact(crossedExact, parity, null);
        long[] wanted = {1, 1, -2, 0};
        for (int j = 0; j < 4; j++) need(with[j].cmp(Q.of(wanted[j])) == 0, "the XOR knobs with the product are not 1, 1, -2, 0");
        need(mse(crossedExact, parity, with).zero(), "the product does not give XOR with no error");
        double[] knobs = FeatureMaps.fit(crossed, d(parity));
        for (int i = 0; i < 4; i++) need(Math.abs(FeatureMaps.predict(knobs, crossed[i]) - parity[i]) <= 1e-12, "the class does not fit XOR with the product");
        long[][] plain = new long[4][];
        for (int i = 0; i < 4; i++) plain[i] = ones(corners[i]);
        Q[] flat = exact(plain, parity, null);
        need(flat[0].zero() && flat[1].zero() && flat[2].cmp(Q.of(1, 2)) == 0, "the best line on XOR is not 0.5 everywhere");
        need(mse(plain, parity, flat).cmp(Q.of(1, 4)) == 0, "the best line on XOR does not have error 0.25");
        for (int w1 = -6; w1 <= 6; w1++) {
            for (int w2 = -6; w2 <= 6; w2++) {
                for (int b = -6; b <= 6; b++) {
                    int right = 0;
                    for (int i = 0; i < 4; i++) {
                        long score = w1 * corners[i][0] + w2 * corners[i][1] + b;
                        right += (score > 0) == (parity[i] == 1) ? 1 : 0;
                    }
                    need(right < 4, "a straight line splits XOR");
                }
            }
        }

        // 4. a circle
        for (int radius = 1; radius <= 5; radius++) {
            double[] cut = new double[6];
            double[] probe = FeatureMaps.featureMaps(new double[] {2, 3}, 2);
            for (int i = 0; i < probe.length; i++) cut[i] = probe[i] == 4 || probe[i] == 9 ? 1 : 0;
            cut[5] = -radius * radius - 0.5;
            for (int a = -6; a <= 6; a++) {
                for (int b = -6; b <= 6; b++) {
                    double score = FeatureMaps.predict(cut, FeatureMaps.featureMaps(new double[] {a, b}, 2));
                    need((score > 0) == (a * a + b * b > radius * radius), "the circle is not a straight cut in the squares");
                }
            }
            long out = radius + 1;
            for (int w1 = -4; w1 <= 4; w1++) {
                for (int b = -20; b <= 20; b++) {
                    need(!(b <= 0 && w1 * out + b > 0 && -w1 * out + b > 0), "a line puts the middle in and both far points out");
                }
            }
        }

        // 5. squares of 0-or-1 inputs repeat them
        for (int d = 2; d <= 4; d++) {
            int m = 1 << d;
            long[][] x = new long[m][d];
            long[] y = new long[m];
            for (int i = 0; i < m; i++) {
                for (int j = 0; j < d; j++) x[i][j] = (i >> j) & 1;
                y[i] = r.nextInt(9);
            }
            int p = (int) FeatureMaps.count(d, 2);
            need(exact(design(x, p, 2), y, null) == null, "repeated columns, yet the exact system has one answer");
            need(refuses(FeatureMaps.lift(d(x), 2), d(y)), "the class answered although columns repeat");
            double[][] pairs = new double[m][];
            long[][] pairsExact = new long[m][];
            for (int i = 0; i < m; i++) {
                pairs[i] = FeatureMaps.crosses(d(x)[i]);
                long[] row = new long[pairs[i].length];
                for (int j = 0; j < row.length; j++) row[j] = (long) pairs[i][j];
                need(row.length == d + d * (d - 1) / 2, "crosses has the wrong length");
                pairsExact[i] = ones(row);
            }
            double[] kappa = new double[1];
            Q[] t = exact(pairsExact, y, kappa);
            need(t != null, "crosses still repeats a column");
            double[] got = FeatureMaps.fit(pairs, d(y));
            double tol = bound(t.length, kappa[0], t);
            for (int j = 0; j < t.length; j++) need(Math.abs(got[j] - t[j].val()) <= tol, "fit on crosses is not the exact answer");
        }

        // 6. as many knobs as rows
        double[][] x = new double[8][1];
        for (int i = 0; i < 8; i++) x[i][0] = -1 + 2.0 * i / 7;
        double[] next = {1 + 2.0 / 7};
        double wiggly = 0, straight = 0;
        int draws = 200;
        for (int t = 0; t < draws; t++) {
            double[] y = new double[8];
            for (int i = 0; i < 8; i++) y[i] = x[i][0] + r.nextGaussian();
            double[] full = FeatureMaps.fit(FeatureMaps.lift(x, 7), y);
            for (int i = 0; i < 8; i++) need(Math.abs(FeatureMaps.predict(full, FeatureMaps.featureMaps(x[i], 7)) - y[i]) <= 1e-6, "eight knobs do not pass through eight rows");
            double a = FeatureMaps.predict(full, FeatureMaps.featureMaps(next, 7)) - next[0];
            double b = FeatureMaps.predict(FeatureMaps.fit(x, y), next) - next[0];
            wiggly += a * a / draws;
            straight += b * b / draws;
        }
        double spread = 6 * Math.sqrt(2.0 / draws);
        need(Math.abs(wiggly / 12869 - 1) <= spread, "the miss beyond the rows is not C(16, 8) - 1 = 12869 times the noise");
        double line = 1.0 / 8 + 20.25 / 42;
        need(straight <= line * (1 + spread) && line * (1 + spread) < 1, "a line one step beyond misses by 1 or more");

        // 7. the degree chosen on validation rows
        int[] chosen = new int[6];
        for (int trial = 0; trial < 300; trial++) {
            int d = 1 + r.nextInt(2), deepest = d == 1 ? 4 : 3, train = d == 1 ? 8 : 12, held = 5;
            long[][] xl = new long[train + held][d];
            long[] y = new long[train + held];
            List<Integer> values = new ArrayList<>();
            for (int v = -6; v <= 6; v++) values.add(v);
            java.util.Collections.shuffle(values, r);
            for (int i = 0; i < train + held; i++) {
                for (int j = 0; j < d; j++) xl[i][j] = d == 1 ? values.get(i) : r.nextInt(7) - 3;
                y[i] = (r.nextBoolean() ? 1 : 0) * xl[i][0] * xl[i][0] + 3 * xl[i][d - 1] + r.nextInt(9) - 4;
            }
            int[] tr = new int[train], va = new int[held];
            for (int i = 0; i < train; i++) tr[i] = i;
            for (int i = 0; i < held; i++) va[i] = train + i;
            int columns = (int) FeatureMaps.count(d, deepest);
            long[][] all = design(xl, columns, deepest);
            boolean full = true, tie = false;
            Q least = null;
            int want = 1;
            for (int k = 1; k <= Math.min(columns, train - 1); k++) {
                long[][] head = new long[train][];
                long[] yt = new long[train];
                for (int i = 0; i < train; i++) {
                    head[i] = ones(Arrays.copyOf(all[i], k));
                    yt[i] = y[i];
                }
                Q[] t = exact(head, yt, null);
                if (t == null) {
                    full = false;
                    break;
                }
                for (int deg = 1; deg <= deepest; deg++) {
                    if (FeatureMaps.count(d, deg) != k) continue;
                    long[][] far = new long[held][];
                    long[] yf = new long[held];
                    for (int i = 0; i < held; i++) {
                        far[i] = ones(Arrays.copyOf(all[train + i], k));
                        yf[i] = y[train + i];
                    }
                    Q e = mse(far, yf, t);
                    if (least != null && Math.abs(e.val() - least.val()) <= 1e-9 * (1 + least.val())) tie = true;
                    if (least == null || e.cmp(least) < 0) {
                        least = e;
                        want = deg;
                    }
                }
            }
            if (!full || tie) continue;
            int got = FeatureMaps.bestDegree(d(xl), d(y), deepest, tr, va);
            need(got == want, "bestDegree is not the first degree with the smallest validation error");
            chosen[got]++;
        }
        need(chosen[1] > 0 && chosen[2] > 0, "only one degree was ever chosen");

        // 8. the page's numbers
        need(FeatureMaps.count(2, 2) == 5 && FeatureMaps.count(100, 3) == 176850, "not 5 and 176850 features");
        double[] page = {1, 1, -2, 0};
        for (int i = 0; i < 4; i++) need(FeatureMaps.predict(page, crossed[i]) == parity[i], "(1, 1, -2, 0) does not give XOR");

        System.out.println("OK B-feature-maps checks=" + checks);
        if (args.length > 0) {
            System.out.println("solved " + solved + ", refused " + refused + ", degrees chosen " + Arrays.toString(chosen));
            System.out.println("one step beyond: eight knobs " + wiggly + ", a line " + straight);
        }
    }
}
