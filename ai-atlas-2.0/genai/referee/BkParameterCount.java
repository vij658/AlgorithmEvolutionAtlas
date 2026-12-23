// V2 · 2026-12-23 15:53 CST
import atlas.ParameterCount;
import atlas.TransformerBlock;
import java.util.Random;

// Model: list every array of the model by its shape and add the sizes one entry at a time.
// 1. Every small shape: formula, walk over real arrays and the list agree, so the head count does not matter.
// 2. 4 d d + 8 d d = 12 d d at dff = 4 d.  3. Page numbers; the toy of 1856 is V 20, d 8, L 2, dff 32 (the page toy).
public class BkParameterCount {
    static int checks = 0;
    static final double EPS = Math.ulp(1.0);

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-parameter-count " + what);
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

    static long listed(int v, int d, int layers, int f, int heads) {
        java.util.List<int[]> shapes = new java.util.ArrayList<>();
        shapes.add(new int[] {v, d});
        for (int l = 0; l < layers; l++) {
            for (int h = 0; h < heads; h++) {
                for (int m = 0; m < 3; m++) {
                    shapes.add(new int[] {d / heads, d});
                }
            }
            for (int[] s : new int[][] {{d, d}, {f, d}, {d, f}, {f, 1}, {d, 1}, {d, 1}, {d, 1}, {d, 1}, {d, 1}}) {
                shapes.add(s);
            }
        }
        shapes.add(new int[] {d, 1});
        shapes.add(new int[] {d, 1});
        long n = 0;
        for (int[] s : shapes) {
            for (int a = 0; a < s[0]; a++) {
                n += s[1];
            }
        }
        return n;
    }

    static TransformerBlock.Weights zeros(int d, int f, int heads) {
        TransformerBlock.Weights w = new TransformerBlock.Weights();
        w.wq = new double[heads][d / heads][d];
        w.wk = new double[heads][d / heads][d];
        w.wv = new double[heads][d / heads][d];
        w.wo = new double[d][d];
        w.g1 = new double[d];
        w.s1 = new double[d];
        w.g2 = new double[d];
        w.s2 = new double[d];
        w.w1 = new double[f][d];
        w.b1 = new double[f];
        w.w2 = new double[d][f];
        w.b2 = new double[d];
        return w;
    }

    static long walked(int v, int d, int layers, int f, int heads) {
        TransformerBlock.Weights[] blocks = new TransformerBlock.Weights[layers];
        for (int l = 0; l < layers; l++) {
            blocks[l] = zeros(d, f, heads);
        }
        return ParameterCount.count(new double[v][d], blocks, new double[d], new double[d]);
    }

    public static void main(String[] args) {
        for (int v = 1; v <= 5; v++) {
            for (int d = 1; d <= 8; d++) {
                for (int layers = 0; layers <= 3; layers++) {
                    for (int f = 1; f <= 5; f++) {
                        for (int heads = 1; heads <= d; heads++) {
                            if (d % heads != 0) {
                                continue;
                            }
                            long n = listed(v, d, layers, f, heads);
                            check(ParameterCount.parameterCount(v, d, layers, f) == n, "formula");
                            check(walked(v, d, layers, f, heads) == n, "walk");
                        }
                    }
                }
            }
        }
        for (long d = 1; d <= 64; d++) {
            check(4 * d * d + 2 * d * (4 * d) == 12 * d * d, "about 12 d squared");
        }
        long n = ParameterCount.parameterCount(50000, 512, 6, 2048);
        check(n == listed(50000, 512, 6, 2048, 8) && n == 44503040L, "page count");
        check(50000L * 512 == 25600000L, "table");
        check(ParameterCount.weightBytes(n, 16) == 89006080L && n * 2 == 89006080L, "bytes");
        for (int bits = 1; bits <= 32; bits++) {
            check(ParameterCount.weightBytes(n, bits) == (n * bits + 7) / 8, "N b / 8 bytes");
        }
        check(ParameterCount.parameterCount(20, 8, 2, 32) == 1856L && walked(20, 8, 2, 32, 2) == 1856L, "toy");
        System.out.println("OK B-parameter-count checks=" + checks);
    }
}
