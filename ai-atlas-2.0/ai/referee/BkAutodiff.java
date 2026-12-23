// V1 · 2026-12-23 16:00 CST
import atlas.Autodiff;
import atlas.ChainRule;
import java.util.Random;

/**
 * Referee for B-autodiff. The second model is forward mode built here: every number carries its
 * slope in one chosen input, one run per input (n runs where the tape needs one walk back). On
 * whole numbers it runs in exact long arithmetic; with tanh steps it runs in doubles on the very
 * same local slopes, so only the order of the sums differs. Every bound was derived before the
 * first run.
 *  1. random graphs of add and mul on small whole numbers: the tape's slope of the output in every
 *     input equals the exact forward-mode slope (every value and slope stays under 2^50, so the
 *     doubles hold them exactly; a trial that would leave that range is skipped and counted);
 *  2. graphs with tanh steps: tape and forward mode agree within 2 gamma(2L) A, where L is the
 *     tape length (no path is longer) and A is the sum over paths of the product of |local slope|,
 *     itself computed by forward mode on absolute values;
 *  3. a broken walk (each step hands back only to its first input) gives a different slope on a
 *     graph where a number is used twice, so check 1 can fail;
 *  4. the tape grows by exactly one entry per step: a loop of N steps on k inputs holds N + k;
 *  5. forward(): on a chain of whole-number linear maps it equals the exact product of the
 *     matrices, and row c of that product equals the tape's slopes of c . (A2 A1 x);
 *  6. gap(): on f(x, y) = (x y + x)^2 the tape's slopes are within 32 u 64 / h of nudged ones
 *     (f is a quadratic in each input, so central differences have no truncation error; each of
 *     the two values of f near the point is a few rounded operations on numbers up to about 64,
 *     which gives 4 u 64 / h, taken with a factor 8 of room), while a doubled slope shows a gap of
 *     at least 0.4 (exactly 0.5 in exact arithmetic);
 *  7. the worked numbers at x = 2, y = 3: u = 6, v = 8, f = 64, g_v = 16, g_u = 16, g_y = 32,
 *     g_x = 64.
 */
public class BkAutodiff {
    static final double U = 0x1p-53;
    static final long LIMIT = 1L << 50;
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-autodiff " + why);
            System.exit(1);
        }
    }

    static double gamma(int n) {
        return n * U / (1 - n * U);
    }

    /** A random graph: op 0 add, 1 mul, 2 tanh; arguments are earlier numbers. */
    static int[][] graph(Random r, int inputs, int steps, boolean withTanh) {
        int[][] g = new int[steps][3];
        for (int s = 0; s < steps; s++) {
            int have = inputs + s;
            g[s][0] = withTanh ? r.nextInt(3) : r.nextInt(2);
            g[s][1] = r.nextInt(have);
            g[s][2] = r.nextInt(have);
        }
        return g;
    }

    static int record(Autodiff.Tape t, double[] x, int[][] g) {
        int last = -1;
        for (double v : x) last = t.input(v);
        for (int[] s : g) {
            if (s[0] == 0) last = t.add(s[1], s[2]);
            else if (s[0] == 1) last = t.mul(s[1], s[2]);
            else last = t.tanh(s[1]);
        }
        return last;
    }

    /** Exact forward mode in longs; null if a value leaves the range. */
    static long[] exactForward(long[] x, int[][] g) {
        int n = x.length;
        long[] slopes = new long[n];
        for (int seed = 0; seed < n; seed++) {
            long[] v = new long[n + g.length], d = new long[n + g.length];
            for (int i = 0; i < n; i++) {
                v[i] = x[i];
                d[i] = i == seed ? 1 : 0;
            }
            try {
                for (int s = 0; s < g.length; s++) {
                    int a = g[s][1], b = g[s][2], o = n + s;
                    if (g[s][0] == 0) {
                        v[o] = Math.addExact(v[a], v[b]);
                        d[o] = Math.addExact(d[a], d[b]);
                    } else {
                        v[o] = Math.multiplyExact(v[a], v[b]);
                        d[o] = Math.addExact(Math.multiplyExact(d[a], v[b]), Math.multiplyExact(v[a], d[b]));
                    }
                    if (Math.abs(v[o]) > LIMIT || Math.abs(d[o]) > LIMIT) return null;
                }
            } catch (ArithmeticException e) {
                return null;
            }
            slopes[seed] = d[n + g.length - 1];
        }
        return slopes;
    }

    /** Forward mode in doubles, on the same local slopes as the tape; abs = true gives A. */
    static double[] floatForward(double[] x, int[][] g, boolean abs) {
        int n = x.length;
        double[] slopes = new double[n];
        for (int seed = 0; seed < n; seed++) {
            double[] v = new double[n + g.length], d = new double[n + g.length];
            for (int i = 0; i < n; i++) {
                v[i] = x[i];
                d[i] = i == seed ? 1 : 0;
            }
            for (int s = 0; s < g.length; s++) {
                int a = g[s][1], b = g[s][2], o = n + s;
                if (g[s][0] == 0) {
                    v[o] = v[a] + v[b];
                    d[o] = d[a] + d[b];
                } else if (g[s][0] == 1) {
                    v[o] = v[a] * v[b];
                    d[o] = abs ? d[a] * Math.abs(v[b]) + Math.abs(v[a]) * d[b] : d[a] * v[b] + v[a] * d[b];
                } else {
                    double t = Math.tanh(v[a]);
                    v[o] = t;
                    double sl = 1 - t * t;
                    d[o] = (abs ? Math.abs(sl) : sl) * d[a];
                }
            }
            slopes[seed] = d[n + g.length - 1];
        }
        return slopes;
    }

    /** The broken walk: each step hands its share only to its first input. */
    static double[] brokenWalk(double[] x, int[][] g) {
        int n = x.length, size = n + g.length;
        double[] v = new double[size];
        for (int i = 0; i < n; i++) v[i] = x[i];
        for (int s = 0; s < g.length; s++) {
            int a = g[s][1], b = g[s][2];
            v[n + s] = g[s][0] == 0 ? v[a] + v[b] : v[a] * v[b];
        }
        double[] gr = new double[size];
        gr[size - 1] = 1;
        for (int s = g.length - 1; s >= 0; s--) {
            int a = g[s][1], b = g[s][2], o = n + s;
            gr[a] += gr[o] * (g[s][0] == 0 ? 1 : v[b]);
        }
        return gr;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);

        // 1. exact graphs of add and mul
        int exactTrials = 0, skipped = 0;
        for (int trial = 0; trial < 30000; trial++) {
            int n = 1 + r.nextInt(4), steps = 1 + r.nextInt(12);
            int[][] g = graph(r, n, steps, false);
            long[] x = new long[n];
            double[] xd = new double[n];
            for (int i = 0; i < n; i++) {
                x[i] = r.nextInt(7) - 3;
                xd[i] = x[i];
            }
            long[] want = exactForward(x, g);
            if (want == null) {
                skipped++;
                continue;
            }
            exactTrials++;
            Autodiff.Tape t = new Autodiff.Tape();
            int out = record(t, xd, g);
            double[] got = Autodiff.autodiff(t, out);
            for (int i = 0; i < n; i++) need(got[i] == want[i], "the tape's slope is not the exact slope");
        }
        need(exactTrials > 20000, "too few exact trials ran");

        // 2. graphs with tanh steps
        for (int trial = 0; trial < 20000; trial++) {
            int n = 1 + r.nextInt(4), steps = 1 + r.nextInt(12);
            int[][] g = graph(r, n, steps, true);
            double[] x = new double[n];
            for (int i = 0; i < n; i++) x[i] = r.nextGaussian();
            Autodiff.Tape t = new Autodiff.Tape();
            int out = record(t, x, g);
            double[] got = Autodiff.autodiff(t, out);
            double[] fwd = floatForward(x, g, false), a = floatForward(x, g, true);
            int len = n + steps;
            for (int i = 0; i < n; i++) {
                double bound = 2 * gamma(2 * len) * a[i] * (1 + gamma(2 * len));
                need(Math.abs(got[i] - fwd[i]) <= bound, "the tape and forward mode disagree past the bound");
            }
        }

        // 3. the check can fail: x used twice
        int[][] twice = {{1, 0, 0}};
        Autodiff.Tape tw = new Autodiff.Tape();
        int o = record(tw, new double[] {3}, twice);
        double right = Autodiff.autodiff(tw, o)[0], broken = brokenWalk(new double[] {3}, twice)[0];
        need(right == 6 && broken == 3, "the broken walk is not caught");

        // 4. one entry per step
        for (int k = 1; k <= 5; k++) {
            int steps = 1 + r.nextInt(500);
            Autodiff.Tape t = new Autodiff.Tape();
            int last = -1;
            for (int i = 0; i < k; i++) last = t.input(r.nextGaussian());
            for (int s = 0; s < steps; s++) last = t.add(last, s % k);
            need(t.size() == steps + k, "the tape does not grow by one entry per step");
        }

        // 5. forward() on whole-number linear chains, against the product and the tape
        for (int trial = 0; trial < 5000; trial++) {
            int n = 1 + r.nextInt(4);
            final long[][] a1 = new long[n][n], a2 = new long[n][n];
            for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) {
                a1[i][j] = r.nextInt(11) - 5;
                a2[i][j] = r.nextInt(11) - 5;
            }
            ChainRule.Step[] chain = {linear(a1), linear(a2)};
            double[] x = new double[n];
            for (int i = 0; i < n; i++) x[i] = r.nextInt(11) - 5;
            double[][] jac = Autodiff.forward(chain, x);
            long[][] prod = new long[n][n];
            for (int i = 0; i < n; i++) for (int j = 0; j < n; j++)
                for (int l = 0; l < n; l++) prod[i][j] += a2[i][l] * a1[l][j];
            for (int i = 0; i < n; i++) for (int j = 0; j < n; j++)
                need(jac[i][j] == prod[i][j], "forward() is not the product of the Jacobians");
            int row = r.nextInt(n);
            Autodiff.Tape t = new Autodiff.Tape();
            int[] in = new int[n];
            for (int i = 0; i < n; i++) in[i] = t.input(x[i]);
            int[] mid = matTape(t, a1, in), top = matTape(t, a2, mid);
            int outIdx = top[row];
            double[] gr = Autodiff.autodiff(t, outIdx);
            for (int j = 0; j < n; j++) need(gr[in[j]] == prod[row][j], "reverse and forward mode differ on a chain");
        }

        // 6 and 7. the worked numbers and gap()
        Autodiff.Tape t = new Autodiff.Tape();
        int x = t.input(2), y = t.input(3);
        int u = t.mul(x, y), v = t.add(u, x), f = t.mul(v, v);
        double[] g = Autodiff.autodiff(t, f);
        need(t.value(u) == 6 && t.value(v) == 8 && t.value(f) == 64, "the worked values are not 6, 8 and 64");
        need(g[v] == 16 && g[u] == 16, "g_v and g_u are not 16");
        need(g[y] == 32, "g_y is not 32");
        need(g[x] == 64, "g_x is not 64");
        java.util.function.ToDoubleFunction<double[]> fn = p -> {
            double q = p[0] * p[1] + p[0];
            return q * q;
        };
        double h = Math.cbrt(0x1p-52) * 3;
        double small = Autodiff.gap(fn, new double[] {2, 3}, new double[] {64, 32});
        need(small <= 32 * U * 64 / h, "the tape's slopes do not match nudged ones");
        double big = Autodiff.gap(fn, new double[] {2, 3}, new double[] {128, 32});
        need(big >= 0.4, "a doubled slope is not caught by gap()");

        System.out.println("OK B-autodiff checks=" + checks);
        if (args.length > 0) System.out.println("exact trials " + exactTrials + ", skipped " + skipped
                + "; gap " + small + ", broken gap " + big);
    }

    static int[] matTape(Autodiff.Tape t, long[][] a, int[] in) {
        int n = in.length;
        int[] out = new int[n];
        for (int i = 0; i < n; i++) {
            int acc = t.mul(t.input(a[i][0]), in[0]);
            for (int j = 1; j < n; j++) acc = t.add(acc, t.mul(t.input(a[i][j]), in[j]));
            out[i] = acc;
        }
        return out;
    }

    static ChainRule.Step linear(final long[][] a) {
        final int n = a.length;
        return new ChainRule.Step() {
            public double[] value(double[] x) {
                double[] y = new double[n];
                for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) y[i] += a[i][j] * x[j];
                return y;
            }

            public double[][] jacobian(double[] x) {
                double[][] j = new double[n][n];
                for (int i = 0; i < n; i++) for (int k = 0; k < n; k++) j[i][k] = a[i][k];
                return j;
            }
        };
    }
}
