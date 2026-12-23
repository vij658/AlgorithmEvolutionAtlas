// V2 · 2026-12-23 15:53 CST
import atlas.GatedFeedForward;
import java.util.Random;

// Model: one output entry at a time, with silu(u) written as u (1 + tanh(u/2)) / 2.
// 1. Outputs agree within 16 (d + h + 8) eps h (1 + d)^2 (entries in [-1, 1]).  2. A shut gate gives exactly 0.
// 3. 3 d h weights; h = 2 dff / 3 matches the plain block; h = dff costs half as much again.  4. Page numbers and toy.
public class BkGatedFeedForward {
    static int checks = 0;
    static final double EPS = Math.ulp(1.0);

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-gated-feed-forward " + what);
            System.exit(1);
        }
        checks++;
    }

    static double[][] mat(Random r, int n, int m, double scale) {
        double[][] a = new double[n][m];
        for (double[] row : a) {
            for (int j = 0; j < m; j++) {
                row[j] = scale * (2 * r.nextDouble() - 1);
            }
        }
        return a;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int t = 0; t < 400; t++) {
            int n = 1 + r.nextInt(4), d = 1 + r.nextInt(4), h = 1 + r.nextInt(6);
            double[][] x = mat(r, n, d, 1), up = mat(r, h, d, 1), gate = mat(r, h, d, 1), down = mat(r, d, h, 1);
            double[][] y = GatedFeedForward.gatedFeedForward(x, up, gate, down);
            check(y.length == n && y[0].length == d, "shape");
            double tol = 16 * (d + h + 8) * EPS * h * (1.0 + d) * (1.0 + d);
            for (int i = 0; i < n; i++) {
                double[] want = new double[d];
                long work = 0;
                int products = 0;
                for (int j = 0; j < h; j++) {
                    double u = 0, g = 0;
                    for (int c = 0; c < d; c++) {
                        u += up[j][c] * x[i][c];
                        g += gate[j][c] * x[i][c];
                        work += 2;
                    }
                    double bent = u * (1 + Math.tanh(u / 2)) / 2 * g;
                    products++;
                    for (int a = 0; a < d; a++) {
                        want[a] += down[a][j] * bent;
                        work++;
                    }
                }
                for (int a = 0; a < d; a++) {
                    check(Math.abs(y[i][a] - want[a]) <= tol, "model");
                }
                check(work == 3L * d * h && products == h, "cost per position");
            }
            check((long) up.length * d + (long) gate.length * d + (long) down.length * h == 3L * d * h, "weights");
            double[][] shut = GatedFeedForward.gatedFeedForward(x, up, new double[h][d], down);
            for (double[] row : shut) {
                for (double v : row) {
                    check(v == 0, "shut gate");
                }
            }
        }
        double width = 2.0 * 2048 / 3;
        check(Math.abs(width - 1365.3) < 0.05, "hidden width");
        check(3L * 512 * 1365 == 2096640L && 2L * 512 * 2048 == 2097152L, "page weights");
        check(2 * (3L * 512 * 2048) == 3 * 2097152L, "same width costs half as much again");
        double[][] toy = GatedFeedForward.gatedFeedForward(new double[][] {{2, 0}, {2, 1}},
                new double[][] {{1, 0}}, new double[][] {{0, 1}}, new double[][] {{1}, {1}});
        for (int c = 0; c < 2; c++) {
            check(toy[0][c] == 0 && Math.abs(toy[1][c] - 1.762) <= 5e-4, "page toy");
        }
        System.out.println("OK B-gated-feed-forward checks=" + checks);
    }
}
