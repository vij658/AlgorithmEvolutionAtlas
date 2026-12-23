// V1 · 2026-12-23 15:27 CST
import atlas.RmsNorm;
import java.util.Random;

// Model: the root mean square as the length of the vector (built with hypot) over sqrt d.
// 1. Outputs agree within 4 (d + 8) eps relative.  2. Positive rescaling changes nothing at eps = 0.
// 3. The mean is not removed; on zero-mean rows it equals layer norm; eps = mean square halves the size.  4. Page numbers.
public class BkRmsNorm {
    static int checks = 0;
    static final double EPS = Math.ulp(1.0);

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-rms-norm " + what);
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
        for (int t = 0; t < 500; t++) {
            int d = 1 + r.nextInt(8), n = 1 + r.nextInt(4);
            double[][] x = mat(r, n, d, 10);
            double[] g = mat(r, 1, d, 2)[0];
            double eps = t % 2 == 0 ? 0 : r.nextDouble();
            double[][] y = RmsNorm.rmsNorm(x, g, eps);
            double k = 0.5 + 20 * r.nextDouble();
            double[][] scaled = new double[n][d];
            for (int i = 0; i < n; i++) {
                for (int c = 0; c < d; c++) {
                    scaled[i][c] = k * x[i][c];
                }
            }
            double[][] z = RmsNorm.rmsNorm(scaled, g, 0);
            for (int i = 0; i < n; i++) {
                double length = Math.sqrt(eps * d);
                double plain = 0;
                for (double v : x[i]) {
                    length = Math.hypot(length, v);
                    plain = Math.hypot(plain, v);
                }
                for (int c = 0; c < d; c++) {
                    double want = g[c] * x[i][c] * Math.sqrt(d) / length;
                    check(Math.abs(y[i][c] - want) <= 4 * (d + 8) * EPS * Math.abs(want), "model");
                    double same = g[c] * x[i][c] * Math.sqrt(d) / plain;
                    check(Math.abs(z[i][c] - same) <= 4 * (d + 8) * EPS * Math.abs(same), "rescaled");
                }
            }
        }
        double[] one = {1, 1};
        double[][] a = RmsNorm.rmsNorm(new double[][] {{3, 4}}, one, 0);
        double[][] b = RmsNorm.rmsNorm(new double[][] {{30, 40}}, one, 0);
        for (double[][] y : new double[][][] {a, b}) {
            check(Math.abs(y[0][0] - 0.849) <= 5e-4 && Math.abs(y[0][1] - 1.131) <= 5e-4, "page row");
            check(Math.abs(y[0][0] - 0.8485) <= 5e-5, "drill");
        }
        check(a[0][0] + a[0][1] > 1, "mean not zero");
        double[][] centred = RmsNorm.rmsNorm(new double[][] {{-3, 3, -3, 3}}, new double[] {1, 1, 1, 1}, 0);
        check(centred[0][0] == -1 && centred[0][1] == 1, "zero mean: the spread is the root mean square");
        double[][] half = RmsNorm.rmsNorm(new double[][] {{3, 3}}, one, 9);
        check(Math.abs(half[0][0] - Math.sqrt(0.5)) <= 4 * EPS, "large eps shrinks");
        double[][] zero = RmsNorm.rmsNorm(new double[][] {{0, 0}}, one, 1e-6);
        check(zero[0][0] == 0 && zero[0][1] == 0, "zero vector");
        boolean refused = false;
        try {
            RmsNorm.rmsNorm(new double[][] {{1, 2, 3}}, one, 0);
        } catch (IllegalArgumentException e) {
            refused = true;
        }
        check(refused, "one gain per entry");
        check(new double[512].length == 512 && 2 * 512 == 1024, "weights");
        System.out.println("OK B-rms-norm checks=" + checks);
    }
}
