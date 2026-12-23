// V1 · 2026-12-23 15:47 CST
import atlas.TensorParallel;
import java.util.Random;

// Model: the two products written as loops over hidden units, on integers, so sums are exact.
// 1. Every device count, also more than h, gives the same output.  2. Multiply-adds of the busiest share,
// counted; page numbers.  3. A normalisation across the hidden width, done per device, is another function.
// Left out: exchange time, and the pass back.
public class BkTensorParallel {
    static int checks = 0;
    static final double EPS = Math.ulp(1.0);

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-tensor-parallel " + what);
            System.exit(1);
        }
        checks++;
    }

    static double[][] ints(Random r, int n, int m) {
        double[][] a = new double[n][m];
        for (double[] row : a) {
            for (int j = 0; j < m; j++) {
                row[j] = r.nextInt(9) - 4;
            }
        }
        return a;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int t = 0; t < 500; t++) {
            int n = 1 + r.nextInt(4), d = 1 + r.nextInt(4), h = 1 + r.nextInt(9);
            double[][] x = ints(r, n, d), w1 = ints(r, h, d), w2 = ints(r, d, h);
            double[][] want = new double[n][d];
            for (int i = 0; i < n; i++) {
                for (int u = 0; u < h; u++) {
                    double hidden = 0;
                    for (int c = 0; c < d; c++) {
                        hidden += x[i][c] * w1[u][c];
                    }
                    for (int c = 0; c < d; c++) {
                        want[i][c] += Math.max(0, hidden) * w2[c][u];
                    }
                }
            }
            for (int k = 1; k <= h + 2; k++) {
                double[][] got = TensorParallel.tensorParallel(x, w1, w2, k);
                for (int i = 0; i < n; i++) {
                    check(java.util.Arrays.equals(got[i], want[i]), "same output");
                }
                long busiest = 0;
                for (int device = 0; device < k; device++) {
                    long count = 0;
                    for (int u = device; u < h; u += k) {
                        count += 2L * n * d;
                    }
                    busiest = Math.max(busiest, count);
                }
                check(TensorParallel.multiplyAdds(n, d, h, k) == busiest, "busiest device");
            }
        }
        check(TensorParallel.multiplyAdds(1024, 512, 2048, 1) == 2147483648L, "page one device");
        check(TensorParallel.multiplyAdds(1024, 512, 2048, 4) == 536870912L, "page four devices");
        // hidden values 1, 2, 3, 6 shared by their own sum: all together, or two and two
        double[] hidden = {1, 2, 3, 6};
        double together = 0, apart = 0;
        for (int i = 0; i < 4; i++) {
            together += hidden[i] / 12;
            apart += hidden[i] / (i < 2 ? 3 : 9);
        }
        check(Math.abs(together - 1) < 1e-12 && Math.abs(apart - 2) < 1e-12, "mixing units needs the whole width");
        System.out.println("OK B-tensor-parallel checks=" + checks);
    }
}
