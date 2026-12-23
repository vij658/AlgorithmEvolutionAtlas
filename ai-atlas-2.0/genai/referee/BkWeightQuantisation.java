// V1 · 2026-12-23 15:36 CST
import atlas.DecoderLanguageModel;
import atlas.TransformerBlock;
import atlas.WeightQuantisation;
import java.util.Arrays;
import java.util.Random;

// Model: weights are whole numbers over 8, so the nearest mark is found exactly in integers, and the marks are
// searched one by one. 1. Every vector of 1 to 3 weights from -9/8 to 9/8, 2 to 6 bits: q is a nearest mark,
// inside the range, and the error is at most s / 2. 2. Random weights the same within rounding; matrices by row.
// 3. bytes() equals bits laid end to end. 4. A large weight sends small ones to 0.
// 5. A model's loss moves under a coarse table and hardly at all under 31 bits. 6. Page numbers.
public class BkWeightQuantisation {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-weight-quantisation " + what);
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

    /** One block of one head and width d, every weight uniform in [-1, 1). */
    static TransformerBlock.Weights weights(Random r, int d) {
        TransformerBlock.Weights w = new TransformerBlock.Weights();
        w.wq = new double[][][] {mat(r, d, d)};
        w.wk = new double[][][] {mat(r, d, d)};
        w.wv = new double[][][] {mat(r, d, d)};
        w.wo = mat(r, d, d);
        w.g1 = mat(r, 1, d)[0];
        w.s1 = mat(r, 1, d)[0];
        w.g2 = mat(r, 1, d)[0];
        w.s2 = mat(r, 1, d)[0];
        w.w1 = mat(r, 2 * d, d);
        w.b1 = mat(r, 1, 2 * d)[0];
        w.w2 = mat(r, d, 2 * d);
        w.b2 = mat(r, 1, d)[0];
        return w;
    }

    static void vector(int[] k, int bits) {
        int top = (1 << (bits - 1)) - 1, most = 0;
        for (int v : k) {
            most = Math.max(most, Math.abs(v));
        }
        double[] w = new double[k.length];
        for (int i = 0; i < k.length; i++) {
            w[i] = k[i] / 8.0;
        }
        double s = WeightQuantisation.scale(w, bits);
        check(most == 0 ? s == 1 : Math.abs(s - most / 8.0 / top) <= 1e-15 * s, "scale");
        int[] q = WeightQuantisation.quantise(w, s, bits);
        double[] back = WeightQuantisation.dequantise(q, s);
        for (int i = 0; i < k.length; i++) {
            // distance to mark m, in units of 1 / (8 top)
            long best = Long.MAX_VALUE;
            for (int m = -top; m <= top; m++) {
                best = Math.min(best, Math.abs((long) k[i] * top - (long) m * most));
            }
            check(most == 0 ? q[i] == 0
                    : Math.abs(q[i]) <= top && Math.abs((long) k[i] * top - (long) q[i] * most) == best, "nearest");
            check(2 * best <= most && Math.abs(w[i] - back[i]) <= s / 2 + 1e-12, "half a step");
        }
    }

    public static void main(String[] args) {
        for (int bits = 2; bits <= 6; bits++) {
            for (int a = -9; a <= 9; a++) {
                vector(new int[] {a}, bits);
                for (int b = -9; b <= 9; b++) {
                    vector(new int[] {a, b}, bits);
                    for (int c = -9; c <= 9; c++) {
                        vector(new int[] {a, b, c}, bits);
                    }
                }
            }
        }
        Random r = new Random(12345L);
        for (int trial = 0; trial < 2000; trial++) {
            int bits = 2 + r.nextInt(15);
            double[][] m = mat(r, 3, 1 + r.nextInt(8));
            double[][] out = WeightQuantisation.weightQuantisation(m, bits);
            for (int i = 0; i < m.length; i++) {
                double most = 0;
                for (double v : m[i]) {
                    most = Math.max(most, Math.abs(v));
                }
                double s = most / ((1 << (bits - 1)) - 1);
                for (int j = 0; j < m[i].length; j++) {
                    check(Math.abs(out[i][j] - m[i][j]) <= s / 2 + 1e-12, "row error");
                }
            }
        }
        for (int n = 0; n <= 40; n++) {
            for (int bits = 1; bits <= 16; bits++) {
                for (int groups = 0; groups <= 4; groups++) {
                    long at = (long) n * bits, bytes = 0;
                    while (bytes * 8 < at) {
                        bytes++;
                    }
                    check(WeightQuantisation.bytes(n, bits, groups) == bytes + 4 * groups, "bytes");
                }
            }
        }
        double[] wide = {0.01, -0.02, 0.03, 100};
        check(Arrays.equals(WeightQuantisation.quantise(wide, WeightQuantisation.scale(wide, 4), 4),
                new int[] {0, 0, 0, 7}), "stretched scale");
        double coarse = 0;
        for (int trial = 0; trial < 50; trial++) {
            double[][] table = mat(r, 6, 4);
            TransformerBlock.Weights[] blocks = {weights(r, 4)};
            double[] gain = mat(r, 1, 4)[0], shift = mat(r, 1, 4)[0];
            int[] ids = {r.nextInt(6), r.nextInt(6), r.nextInt(6), r.nextInt(6), r.nextInt(6)};
            double fine = WeightQuantisation.lossChange(ids, table, blocks, gain, shift, 31);
            double rough = WeightQuantisation.lossChange(ids, table, blocks, gain, shift, 2);
            check(Math.abs(fine) <= 1e-6, "31 bits " + fine);
            double direct = DecoderLanguageModel.loss(ids, WeightQuantisation.weightQuantisation(table, 2), blocks,
                    gain, shift) - DecoderLanguageModel.loss(ids, table, blocks, gain, shift);
            check(rough == direct, "loss change");
            coarse = Math.max(coarse, Math.abs(rough));
        }
        check(coarse > 0.01, "coarse table changes nothing");
        double[] page = {0.8, -0.31, 0.05, -1.27};
        double s = WeightQuantisation.scale(page, 4);
        long bytes = WeightQuantisation.bytes(5165252608L, 4, (5165252608L + 31) / 32);
        check(Math.round(s * 10000) == 1814
                && Arrays.equals(WeightQuantisation.quantise(page, s, 4), new int[] {4, -2, 0, -7})
                && bytes == 3228282880L, "page " + s + " " + bytes);
        System.out.println("OK B-weight-quantisation checks=" + checks);
        if (args.length > 0) {
            System.out.println(s + " " + bytes + " coarse " + coarse);
        }
    }
}
