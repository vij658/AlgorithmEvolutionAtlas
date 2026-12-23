// V1 · 2026-12-23 16:03 CST
import atlas.ActivationFunctions;
import atlas.Backprop;
import atlas.Mlp;
import java.util.Random;

/**
 * Referee for B-backprop. The second model is forward mode, one run per knob: nudge one knob by a
 * symbolic dε, carry dz and dh up the layers, and read dL = Σ 2 (y - t) dy. On whole numbers it
 * runs in exact longs; for tanh it runs in doubles on the same sums and bends that Mlp.forward
 * kept, so only the order of the products and sums differs from the walk back. Every bound was
 * derived before the first run.
 *  1. random relu and straight networks on whole numbers (1 to 3 layers, widths 1 to 4): every
 *     slope in W, b and x equals the exact forward-mode slope; relu takes slope 0 at 0 in both;
 *  2. random tanh networks: backprop and forward mode agree within 2 gamma(N) A, where
 *     N = (L + 1)(w + 4) bounds the rounded operations on any one path and sum (L layers, widest
 *     layer w) and A is the forward-mode slope taken with absolute values throughout;
 *  3. the same knobs walked with no bend (the linear kind) give other input slopes than the exact
 *     relu slopes on many networks with a hidden unit at or below zero, so check 1 can fail;
 *  4. byTape on networks with no hidden layer (no tanh on the tape) equals the exact slopes, in
 *     the stated order: each W row by row, then its b;
 *  5. the cost: backwardMultiplyAdds equals the multiplications counted in the exact model's walk
 *     (every W's delta times input, and W^T delta for every layer but the first); 784 to 100 to 10
 *     costs 80400, which over the forward 79400 is 1.0125944584382871; nudging needs 2 times
 *     79510 = 159020 passes;
 *  6. the kink: in the XOR network at (0.5, 0.5) the second unit's sum is exactly 0; the
 *     one-sided differences of the loss in its shift, with h = 2^-10 (exact in binary), are 0 and
 *     -4 + 4 h, and backprop takes 0, one of the two;
 *  7. the worked numbers at (2, 1), target 0: z1 = (3, 2), y = -1, L = 1, delta2 = -2,
 *     dW2 = (-6, -4), W2^T delta2 = (-2, 4), dW1 = [[-4, -2], [8, 4]].
 */
public class BkBackprop {
    static final double U = 0x1p-53;
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-backprop " + why);
            System.exit(1);
        }
    }

    static double gamma(int n) {
        return n * U / (1 - n * U);
    }

    /** Exact forward-mode slope of L in one knob: layer kk, row ii, column jj (jj = -1 is the
     *  shift); kk = -1 means input jj. */
    static long exactSlope(String kind, long[][][] w, long[][] b, long[] x, long[] t, int kk, int ii, int jj,
            long[] mults) {
        long[] h = x.clone(), dh = new long[x.length];
        if (kk == -1) dh[jj] = 1;
        for (int k = 0; k < w.length; k++) {
            int m = w[k].length;
            long[] z = new long[m], dz = new long[m];
            for (int i = 0; i < m; i++) {
                z[i] = b[k][i];
                for (int j = 0; j < h.length; j++) {
                    z[i] += w[k][i][j] * h[j];
                    dz[i] += w[k][i][j] * dh[j];
                }
                if (k == kk && i == ii) dz[i] += jj == -1 ? 1 : h[jj];
            }
            boolean last = k == w.length - 1;
            for (int i = 0; i < m; i++) {
                if (!last && kind.equals("relu")) {
                    dz[i] = z[i] > 0 ? dz[i] : 0;
                    z[i] = Math.max(0, z[i]);
                }
            }
            h = z;
            dh = dz;
        }
        long s = 0;
        for (int i = 0; i < h.length; i++) s += 2 * (h[i] - t[i]) * dh[i];
        return s;
    }

    /** Forward mode in doubles on the values Mlp.forward kept; abs = true gives A. */
    static double floatSlope(String kind, double[][][] w, double[][] b, double[] x, double[] t,
            int kk, int ii, int jj, boolean abs) {
        double[][] all = Mlp.forward(kind, w, b, x);
        double[] dh = new double[x.length];
        if (kk == -1) dh[jj] = 1;
        double[] hPrev = x;
        for (int k = 0; k < w.length; k++) {
            int m = w[k].length;
            double[] dz = new double[m];
            for (int i = 0; i < m; i++) {
                for (int j = 0; j < hPrev.length; j++) dz[i] += (abs ? Math.abs(w[k][i][j]) : w[k][i][j]) * dh[j];
                if (k == kk && i == ii) dz[i] += jj == -1 ? 1 : (abs ? Math.abs(hPrev[jj]) : hPrev[jj]);
            }
            boolean last = k == w.length - 1;
            if (!last) {
                double[] z = all[2 * k];
                for (int i = 0; i < m; i++) {
                    double sl = ActivationFunctions.slope(kind, z[i]);
                    dz[i] *= abs ? Math.abs(sl) : sl;
                }
            }
            dh = dz;
            hPrev = all[2 * k + 1];
        }
        double s = 0;
        for (int i = 0; i < dh.length; i++) {
            double e = 2 * (hPrev[i] - t[i]);
            s += (abs ? Math.abs(e) : e) * dh[i];
        }
        return s;
    }

    static double[][][] d(long[][][] w) {
        double[][][] o = new double[w.length][][];
        for (int k = 0; k < w.length; k++) {
            o[k] = new double[w[k].length][];
            for (int i = 0; i < w[k].length; i++) {
                o[k][i] = new double[w[k][i].length];
                for (int j = 0; j < w[k][i].length; j++) o[k][i][j] = w[k][i][j];
            }
        }
        return o;
    }

    static double[][] d(long[][] b) {
        double[][] o = new double[b.length][];
        for (int k = 0; k < b.length; k++) {
            o[k] = new double[b[k].length];
            for (int i = 0; i < b[k].length; i++) o[k][i] = b[k][i];
        }
        return o;
    }

    static double[] d(long[] v) {
        double[] o = new double[v.length];
        for (int i = 0; i < v.length; i++) o[i] = v[i];
        return o;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        int brokenCaught = 0;

        for (int trial = 0; trial < 6000; trial++) {
            int layers = 1 + r.nextInt(3);
            int[] widths = new int[layers + 1];
            for (int k = 0; k <= layers; k++) widths[k] = 1 + r.nextInt(4);
            long[][][] w = new long[layers][][];
            long[][] b = new long[layers][];
            for (int k = 0; k < layers; k++) {
                w[k] = new long[widths[k + 1]][widths[k]];
                b[k] = new long[widths[k + 1]];
                for (int i = 0; i < widths[k + 1]; i++) {
                    b[k][i] = r.nextInt(7) - 3;
                    for (int j = 0; j < widths[k]; j++) w[k][i][j] = r.nextInt(7) - 3;
                }
            }
            long[] x = new long[widths[0]], t = new long[widths[layers]];
            for (int j = 0; j < x.length; j++) x[j] = r.nextInt(7) - 3;
            for (int j = 0; j < t.length; j++) t[j] = r.nextInt(7) - 3;

            // 1. exact slopes, relu and straight
            for (String kind : new String[] {"relu", "linear"}) {
                Backprop.Slopes s = Backprop.backprop(kind, d(w), d(b), d(x), d(t));
                for (int k = 0; k < layers; k++)
                    for (int i = 0; i < widths[k + 1]; i++) {
                        need(s.b[k][i] == exactSlope(kind, w, b, x, t, k, i, -1, null), "a shift's slope is not exact");
                        for (int j = 0; j < widths[k]; j++)
                            need(s.w[k][i][j] == exactSlope(kind, w, b, x, t, k, i, j, null), "a weight's slope is not exact");
                    }
                for (int j = 0; j < widths[0]; j++)
                    need(s.x[j] == exactSlope(kind, w, b, x, t, -1, 0, j, null), "an input's slope is not exact");
            }

            // 3. a walk with no bend differs from the exact relu slopes when a hidden unit is off
            if (layers >= 2) {
                Backprop.Slopes lin = Backprop.backprop("linear", d(w), d(b), d(x), d(t));
                boolean differs = false;
                for (int j = 0; j < widths[0]; j++)
                    if (lin.x[j] != exactSlope("relu", w, b, x, t, -1, 0, j, null)) differs = true;
                if (differs) brokenCaught++;
            }

            // 4. byTape with no hidden layer is exact, in its order
            if (layers == 1) {
                double[] tape = Backprop.byTape(d(w), d(b), d(x), d(t));
                int n = 0;
                for (int i = 0; i < widths[1]; i++) {
                    for (int j = 0; j < widths[0]; j++)
                        need(tape[n++] == exactSlope("linear", w, b, x, t, 0, i, j, null), "byTape's weight slope is wrong");
                    need(tape[n++] == exactSlope("linear", w, b, x, t, 0, i, -1, null), "byTape's shift slope is wrong");
                }
                need(n == tape.length, "byTape has the wrong number of slopes");
            }

            // 5. the cost, counted from the walk of the exact model
            long counted = 0;
            for (int k = 0; k < layers; k++) {
                counted += (long) widths[k + 1] * widths[k];
                if (k > 0) counted += (long) widths[k + 1] * widths[k];
            }
            long[] wl = new long[layers + 1];
            for (int k = 0; k <= layers; k++) wl[k] = widths[k];
            need(Backprop.backwardMultiplyAdds(wl) == counted, "the backward cost is not the counted one");
        }
        need(brokenCaught > 100, "the broken walk was never caught");

        // 2. tanh networks in doubles
        for (int trial = 0; trial < 4000; trial++) {
            int layers = 1 + r.nextInt(4);
            int[] widths = new int[layers + 1];
            int widest = 0;
            for (int k = 0; k <= layers; k++) {
                widths[k] = 1 + r.nextInt(5);
                widest = Math.max(widest, widths[k]);
            }
            double[][][] w = new double[layers][][];
            double[][] b = new double[layers][];
            for (int k = 0; k < layers; k++) {
                w[k] = new double[widths[k + 1]][widths[k]];
                b[k] = new double[widths[k + 1]];
                for (int i = 0; i < widths[k + 1]; i++) {
                    b[k][i] = r.nextGaussian();
                    for (int j = 0; j < widths[k]; j++) w[k][i][j] = r.nextGaussian();
                }
            }
            double[] x = new double[widths[0]], t = new double[widths[layers]];
            for (int j = 0; j < x.length; j++) x[j] = r.nextGaussian();
            for (int j = 0; j < t.length; j++) t[j] = r.nextGaussian();
            Backprop.Slopes s = Backprop.backprop("tanh", w, b, x, t);
            int nOps = (layers + 1) * (widest + 4);
            double g = gamma(nOps);
            for (int k = 0; k < layers; k++)
                for (int i = 0; i < widths[k + 1]; i++) {
                    for (int j = -1; j < widths[k]; j++) {
                        double fwd = floatSlope("tanh", w, b, x, t, k, i, j, false);
                        double a = floatSlope("tanh", w, b, x, t, k, i, j, true);
                        double got = j == -1 ? s.b[k][i] : s.w[k][i][j];
                        need(Math.abs(got - fwd) <= 2 * g * a * (1 + g), "backprop and forward mode disagree on tanh");
                    }
                }
            for (int j = 0; j < widths[0]; j++) {
                double fwd = floatSlope("tanh", w, b, x, t, -1, 0, j, false);
                double a = floatSlope("tanh", w, b, x, t, -1, 0, j, true);
                need(Math.abs(s.x[j] - fwd) <= 2 * g * a * (1 + g), "an input's slope disagrees on tanh");
            }
        }

        // 5. the worked cost
        long[] big = {784, 100, 10};
        need(Backprop.backwardMultiplyAdds(big) == 80400, "784 to 100 to 10 does not cost 80400 backwards");
        need(Backprop.backwardMultiplyAdds(big) / (double) Mlp.multiplyAdds(big) == 1.0125944584382871,
                "the backward over forward ratio is not 1.0125944584382871");
        need(2 * Mlp.parameters(big) == 159020, "nudging does not need 159020 passes");

        // 6 and 7. the XOR network
        double[][][] xw = {{{1, 1}, {1, 1}}, {{1, -2}}};
        double[][] xb = {{0, -1}, {0}};
        double h = 0x1p-10;
        double base = loss(xw, xb, new double[] {0.5, 0.5}, 0);
        double[][] up = {{0, -1 + h}, {0}}, down = {{0, -1 - h}, {0}};
        double right = (loss(xw, up, new double[] {0.5, 0.5}, 0) - base) / h;
        double left = (base - loss(xw, down, new double[] {0.5, 0.5}, 0)) / h;
        double chosen = Backprop.backprop("relu", xw, xb, new double[] {0.5, 0.5}, new double[] {0}).b[0][1];
        need(Mlp.forward("relu", xw, xb, new double[] {0.5, 0.5})[0][1] == 0, "the second unit is not at its kink");
        need(left == 0 && right == -4 + 4 * h && right != left, "the one-sided slopes at the kink do not differ");
        need(chosen == left, "backprop does not take one of the two one-sided slopes");

        double[][] all = Mlp.forward("relu", xw, xb, new double[] {2, 1});
        need(all[0][0] == 3 && all[0][1] == 2 && all[3][0] == -1, "the worked forward pass is not z1 = (3, 2), y = -1");
        need(loss(xw, xb, new double[] {2, 1}, 0) == 1, "the worked loss is not 1");
        Backprop.Slopes s = Backprop.backprop("relu", xw, xb, new double[] {2, 1}, new double[] {0});
        need(s.b[1][0] == -2, "delta2 is not -2");
        need(s.w[1][0][0] == -6 && s.w[1][0][1] == -4, "dW2 is not (-6, -4)");
        need(s.b[0][0] == -2 && s.b[0][1] == 4, "delta1 is not (-2, 4)");
        need(s.w[0][0][0] == -4 && s.w[0][0][1] == -2 && s.w[0][1][0] == 8 && s.w[0][1][1] == 4,
                "dW1 is not [[-4, -2], [8, 4]]");

        System.out.println("OK B-backprop checks=" + checks);
        if (args.length > 0) System.out.println("broken walks caught " + brokenCaught + "; kink slopes left "
                + left + " right " + right + " chosen " + chosen);
    }

    static double loss(double[][][] w, double[][] b, double[] x, double t) {
        double y = Mlp.mlp("relu", w, b, x)[0] - t;
        return y * y;
    }
}
