// V1 · 2026-12-23 15:27 CST
import atlas.ForwardOperationCount;
import atlas.ParameterCount;
import java.util.Random;

// Model: walk the pass token by token and head by head and add one for each multiply-add of a matrix product.
// 1. Every small shape: the walk equals the formula.  2. Last position only, or grouped keys, gives another count.
// 3. Page numbers, matrix weights and the share of the pairs.
public class BkForwardOperationCount {
    static int checks = 0;
    static final double EPS = Math.ulp(1.0);

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-forward-operation-count " + what);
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

    static long walk(int n, int v, int d, int layers, int f, int heads, int keyHeads, boolean lastOnly) {
        long work = 0;
        int dh = d / heads;
        for (int l = 0; l < layers; l++) {
            for (int i = 0; i < n; i++) {
                for (int h = 0; h < heads; h++) {
                    work += (long) dh * d;
                }
                for (int h = 0; h < keyHeads; h++) {
                    work += 2L * dh * d;
                }
                for (int h = 0; h < heads; h++) {
                    for (int j = 0; j <= i; j++) {
                        work += dh;
                        work += dh;
                    }
                }
                work += (long) d * d;
                work += (long) f * d + (long) d * f;
            }
        }
        for (int i = lastOnly ? n - 1 : 0; i < n; i++) {
            work += (long) v * d;
        }
        return work;
    }

    public static void main(String[] args) {
        for (int n = 1; n <= 6; n++) {
            for (int v = 1; v <= 4; v++) {
                for (int d = 2; d <= 8; d += 2) {
                    for (int layers = 0; layers <= 3; layers++) {
                        for (int f = 1; f <= 4; f++) {
                            long want = walk(n, v, d, layers, f, 2, 2, false);
                            check(ForwardOperationCount.forwardOperationCount(n, v, d, layers, f) == want, "walk");
                            check(walk(n, v, d, layers, f, 1, 1, false) == want, "head count drops out");
                            long matrices = (long) v * d + layers * (4L * d * d + 2L * d * f);
                            check(ForwardOperationCount.matrixWeights(v, d, layers, f) == matrices, "matrix weights");
                            check(want == n * matrices + (long) layers * d * n * (n + 1), "weights plus pairs");
                            if (n > 1) {
                                check(walk(n, v, d, layers, f, 2, 2, true) < want, "last position only");
                            }
                            if (layers > 0) {
                                check(walk(n, v, d, layers, f, 2, 1, false) < want, "grouped heads");
                            }
                        }
                    }
                }
            }
        }
        check(ForwardOperationCount.forwardOperationCount(1000, 50000, 512, 6, 2048) == 47549440000L, "page count");
        check(ForwardOperationCount.matrixWeights(50000, 512, 6, 2048) == 44474368L, "page matrix weights");
        long pairs = 6L * 512 * 1000 * 1001;
        check(pairs == 3075072000L && 44474368000L + pairs == 47549440000L, "page parts");
        check(Math.round(100.0 * pairs / 47549440000L) == 6, "about 6 percent");
        check(ParameterCount.parameterCount(50000, 512, 6, 2048) == 44503040L, "same model");
        System.out.println("OK B-forward-operation-count checks=" + checks);
    }
}
