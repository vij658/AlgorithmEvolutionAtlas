// V1 · 2026-12-23 15:17 CST
import atlas.MultiHeadAttention;
import atlas.SelfAttention;
import java.util.Random;

// Model: each head by its own causal attention written here, then Wo times the joined row as a sum over heads.
// 1. Outputs agree within 8 (n + d + 8) eps (1 + d^2)^2 d (entries in [-1, 1]).
// 2. Weights: 4 d^2 for every h dividing d, counted from the arrays; h (d/h) != d otherwise.
// 3. One token, integers, loss half |Y|^2: L is quadratic in Wv, so (L(w+1) - L(w-1)) / 2 is its gradient exactly.
//    Heads that start alike get equal gradients when their columns of Wo are alike, and different ones when not.
// 4. Page toy and 4 * 512 * 512 = 1048576.
// Left out: what a trained head learns.
public class BkMultiHeadAttention {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-multi-head-attention " + what);
            System.exit(1);
        }
        checks++;
    }

    static double[][] mat(Random r, int n, int m) {
        double[][] a = new double[n][m];
        for (double[] row : a) {
            for (int j = 0; j < m; j++) {
                row[j] = 2 * r.nextDouble() - 1;
            }
        }
        return a;
    }

    static double[] map(double[][] w, double[] x) {
        double[] out = new double[w.length];
        for (int a = 0; a < w.length; a++) {
            for (int c = 0; c < x.length; c++) {
                out[a] += w[a][c] * x[c];
            }
        }
        return out;
    }

    static double[] head(double[][] x, int i, double[][] wq, double[][] wk, double[][] wv) {
        double[] q = map(wq, x[i]);
        double[] y = new double[wv.length];
        double sum = 0;
        for (int j = 0; j <= i; j++) {
            double[] k = map(wk, x[j]), v = map(wv, x[j]);
            double s = 0;
            for (int c = 0; c < q.length; c++) {
                s += q[c] * k[c];
            }
            double e = Math.exp(s / Math.sqrt(q.length));
            sum += e;
            for (int c = 0; c < y.length; c++) {
                y[c] += e * v[c];
            }
        }
        for (int c = 0; c < y.length; c++) {
            y[c] /= sum;
        }
        return y;
    }

    /** Gradient of the loss in the one row of head h's Wv, by exact central differences. */
    static double[] gradient(double[] x, double[][][] wq, double[][][] wk, double[][][] wv, double[][] wo, int h) {
        double[] g = new double[x.length];
        for (int c = 0; c < x.length; c++) {
            double[] loss = new double[2];
            for (int side = 0; side < 2; side++) {
                double[][][] w = wv.clone();
                w[h] = new double[][] {wv[h][0].clone()};
                w[h][0][c] += side == 0 ? 1 : -1;
                double[][] y = MultiHeadAttention.multiHeadAttention(new double[][] {x}, wq, wk, w, wo);
                for (double v : y[0]) {
                    loss[side] += v * v / 2;
                }
            }
            g[c] = (loss[0] - loss[1]) / 2;
        }
        return g;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int t = 0; t < 300; t++) {
            int h = 1 + r.nextInt(3), dh = 1 + r.nextInt(3), d = h * dh, n = 1 + r.nextInt(6);
            double[][] x = mat(r, n, d), wo = mat(r, d, d);
            double[][][] wq = new double[h][][], wk = new double[h][][], wv = new double[h][][];
            for (int a = 0; a < h; a++) {
                wq[a] = mat(r, dh, d);
                wk[a] = mat(r, dh, d);
                wv[a] = mat(r, dh, d);
            }
            double[][] y = MultiHeadAttention.multiHeadAttention(x, wq, wk, wv, wo);
            check(y.length == n && y[0].length == d, "shape n by d");
            double tol = 8 * (n + d + 8) * Math.ulp(1.0) * (1.0 + d * d) * (1.0 + d * d) * d;
            for (int i = 0; i < n; i++) {
                double[] want = new double[d];
                for (int a = 0; a < h; a++) {
                    double[] part = head(x, i, wq[a], wk[a], wv[a]);
                    for (int out = 0; out < d; out++) {
                        for (int c = 0; c < dh; c++) {
                            want[out] += wo[out][a * dh + c] * part[c];
                        }
                    }
                }
                for (int out = 0; out < d; out++) {
                    check(Math.abs(y[i][out] - want[out]) <= tol, "model");
                }
            }
            double[][][] alike = new double[h][][];
            java.util.Arrays.fill(alike, SelfAttention.selfAttention(x, wq[0], wk[0], wv[0]));
            double[][] joined = MultiHeadAttention.concat(alike);
            for (int i = 0; i < n; i++) {
                for (int c = dh; c < d; c++) {
                    check(joined[i][c] == joined[i][c - dh], "same weights, same head output");
                }
            }
        }
        for (int h : new int[] {1, 2, 4, 8, 16}) {
            int d = 512;
            long maps = 0;
            for (int a = 0; a < h; a++) {
                maps += 3L * new double[d / h][d].length * d;
            }
            check(h * (d / h) == d && maps == 3L * d * d && maps + (long) d * d == 1048576L, "4 d^2 for h " + h);
        }
        check(3 * (512 / 3) != 512, "h that does not divide d");

        double[][][] q = {{{1, 0}}, {{1, 0}}};
        double[][][] v = {{{1, 1}}, {{1, 1}}};
        double[] x = {1, 2};
        double[][] mixed = {{1, 1}, {0, 1}};
        double[][] alike = {{1, 1}, {2, 2}};
        double[] a0 = gradient(x, q, q, v, alike, 0), a1 = gradient(x, q, q, v, alike, 1);
        check(java.util.Arrays.equals(a0, a1), "alike columns of Wo keep the heads copies");
        double[] m0 = gradient(x, q, q, v, mixed, 0), m1 = gradient(x, q, q, v, mixed, 1);
        // Y = (6, 3); the gradient is (column of Wo . Y) x.
        check(m0[0] == 6 && m0[1] == 12 && m1[0] == 9 && m1[1] == 18, "different columns part the heads");

        double[][][] first = {{{1, 0}}, {{0, 1}}};
        double[][] identity = {{1, 0}, {0, 1}};
        double[][] y = MultiHeadAttention.multiHeadAttention(new double[][] {{1, 0}, {0, 1}, {1, 1}},
                first, first, first, identity);
        double[][] want = {{1, 0}, {0.5, 0.7311}, {0.8446, 0.8446}};
        for (int i = 0; i < 3; i++) {
            for (int c = 0; c < 2; c++) {
                check(Math.abs(y[i][c] - want[i][c]) <= 5e-5, "page toy");
            }
        }
        System.out.println("OK B-multi-head-attention checks=" + checks);
        if (args.length > 0) {
            System.out.println("gradients, Wo columns differ: " + java.util.Arrays.toString(m0) + " "
                    + java.util.Arrays.toString(m1));
        }
    }
}
