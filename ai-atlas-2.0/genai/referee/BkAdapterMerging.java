// V1 · 2026-12-23 15:45 CST
import atlas.AdapterMerging;
import atlas.LowRankAdapter;
import java.util.Arrays;
import java.util.Random;

// Model: integers, where (W + BA) x = W x + B (A x) holds with no rounding, and counted loops.
// 1. Seeded integers: merged equals the two paths exactly; removal restores W; gap is 0.
// 2. Seeded doubles in [-1, 1], in <= 6, r <= 3: each output sums at most 24 terms of size at
//    most 1 in under 100 operations, so the two ways differ by less than 1e-11.
// 3. Rounding the merged weights to quarters, or serving a second adapter, breaks equality.
// 4. Multiply-adds: out in r to merge, r (in + out) saved per token, so width / 2 tokens.
// 5. The page numbers: (7, -1), rows (3, 2) and (-1, 0), 2048.
public class BkAdapterMerging {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-adapter-merging " + what);
            System.exit(1);
        }
        checks++;
    }

    static double[][] fill(Random r, int rows, int cols, boolean whole) {
        double[][] m = new double[rows][cols];
        for (double[] row : m) {
            for (int j = 0; j < cols; j++) {
                row[j] = whole ? r.nextInt(9) - 4 : 2 * r.nextDouble() - 1;
            }
        }
        return m;
    }

    static double[][] apply(double[][] w, double[][] x) {
        double[][] y = new double[x.length][w.length];
        for (int i = 0; i < x.length; i++) {
            for (int j = 0; j < w.length; j++) {
                for (int c = 0; c < x[i].length; c++) {
                    y[i][j] += w[j][c] * x[i][c];
                }
            }
        }
        return y;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        int rounded = 0;
        int other = 0;
        for (int trial = 0; trial < 1000; trial++) {
            boolean whole = trial % 2 == 0;
            int in = 1 + r.nextInt(6);
            int out = 1 + r.nextInt(6);
            int k = 1 + r.nextInt(3);
            double slack = whole ? 0 : 1e-11;
            double[][] w = fill(r, out, in, whole);
            double[][] a = fill(r, k, in, whole);
            double[][] b = fill(r, out, k, whole);
            double[][] x = fill(r, 4, in, whole);
            double[][] w0 = new double[out][];
            for (int j = 0; j < out; j++) {
                w0[j] = w[j].clone();
            }
            double[][] two = apply(w, x);
            double[][] side = apply(b, apply(a, x));
            double[][] merged = AdapterMerging.adapterMerging(w, a, b, 1);
            double[][] one = apply(merged, x);
            for (int i = 0; i < x.length; i++) {
                for (int j = 0; j < out; j++) {
                    check(Math.abs(one[i][j] - two[i][j] - side[i][j]) <= slack, "merged output");
                }
            }
            double[][] back = AdapterMerging.adapterMerging(merged, a, b, -1);
            for (int j = 0; j < out; j++) {
                check(Arrays.equals(w[j], w0[j]), "input changed");
                for (int c = 0; c < in; c++) {
                    check(Math.abs(back[j][c] - w[j][c]) <= slack, "removal");
                }
            }
            check(AdapterMerging.gap(x, w, a, b) <= slack, "gap");
            if (!whole) {
                double[][] low = new double[out][in];
                for (int j = 0; j < out; j++) {
                    for (int c = 0; c < in; c++) {
                        low[j][c] = Math.rint(merged[j][c] * 4) / 4;
                    }
                }
                double[][] y = apply(low, x);
                rounded += Math.abs(y[0][0] - one[0][0]) > 1e-6 ? 1 : 0;
                double[][] second = LowRankAdapter.lowRankAdapter(x, w, fill(r, k, in, false), fill(r, out, k, false));
                other += Math.abs(second[0][0] - one[0][0]) > 1e-6 ? 1 : 0;
            }
        }
        check(rounded > 400, "rounding should show " + rounded);
        check(other > 400, "a second adapter should differ " + other);
        for (int width = 8; width <= 64; width *= 2) {
            int k = 2;
            long merge = 0;
            long token = 0;
            for (int j = 0; j < width; j++) {
                for (int c = 0; c < width; c++) {
                    for (int h = 0; h < k; h++) {
                        merge++;
                    }
                }
            }
            for (int h = 0; h < k; h++) {
                for (int c = 0; c < width; c++) {
                    token++;
                }
            }
            for (int j = 0; j < width; j++) {
                for (int h = 0; h < k; h++) {
                    token++;
                }
            }
            check(merge == token * (width / 2), "break even at " + width);
        }
        check(4096L * 4096 * 8 / (8L * (4096 + 4096)) == 2048, "2048 tokens");
        double[][] w = {{1, 0}, {0, 1}};
        double[][] a = {{1, 1}};
        double[][] b = {{2}, {-1}};
        double[][] x = {{1, 2}};
        double[][] m = AdapterMerging.adapterMerging(w, a, b, 1);
        check(Arrays.equals(m[0], new double[] {3, 2}) && Arrays.equals(m[1], new double[] {-1, 0}), "page rows");
        check(Arrays.equals(apply(m, x)[0], new double[] {7, -1}), "page merged");
        check(Arrays.equals(LowRankAdapter.lowRankAdapter(x, w, a, b)[0], new double[] {7, -1}), "page two paths");
        System.out.println("OK B-adapter-merging checks=" + checks);
        if (args.length > 0) {
            System.out.println("rounded " + rounded + " other " + other);
        }
    }
}
