// V1 · 2026-12-23 15:56 CST
import atlas.DiffusionTransformer;
import atlas.ImagePatches;
import atlas.PatchTransformer;
import atlas.TransformerBlock;
import java.util.Random;

// Model: the wiring of the Rule written out in this file: the flat noisy code read as (rows*p x cols*p x m) in the
// order row, column, number; each p x p square walked into a patch; W_in, bias and the step's sines and cosines
// (pos / 10000^(2i/d), written here) added; the stack; W_out and bias; the patches put back. With no blocks every
// part is this file's own; with blocks the stack is the judged PatchTransformer.encode, whose own referee is
// BkPatchTransformer, so what is decided here is the wiring around it.
// 1. time(t, d) equals the hand sines and cosines (to 1e-12).
// 2. With an empty stack the guess equals the hand pipeline, positions included (to 1e-9 relative); with one or two
//    blocks it equals the hand pipeline around encode (to 1e-9 relative). The guess has the length of the code.
// 3. The step changes the guess (steps 1 and 500 differ), so a denoiser that is not told it is a different function.
// 4. model(w) gives the same guess as the direct call.
// 5. An output map that gives one number too few per patch cannot be put back ("Breaks when"); one too many is not
//    caught by the class at side 1, where the extra number is dropped.
// 6. Page: a 32 x 32 x 4 code makes 256 patches of 16 numbers at side 2 and 64 at side 4: 16 times the pairs.
public class BkDiffusionTransformer {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-diffusion-transformer " + what);
            System.exit(1);
        }
        checks++;
    }

    static double[][] mat(Random r, int a, int b, double s) {
        double[][] m = new double[a][b];
        for (double[] row : m) {
            for (int j = 0; j < b; j++) {
                row[j] = r.nextGaussian() * s;
            }
        }
        return m;
    }

    static TransformerBlock.Weights block(Random r, int d, int dff) {
        TransformerBlock.Weights w = new TransformerBlock.Weights();
        w.wq = new double[][][] {mat(r, d, d, 0.4)};
        w.wk = new double[][][] {mat(r, d, d, 0.4)};
        w.wv = new double[][][] {mat(r, d, d, 0.4)};
        w.wo = mat(r, d, d, 0.4);
        w.g1 = mat(r, 1, d, 0.2)[0];
        w.s1 = mat(r, 1, d, 0.2)[0];
        w.g2 = mat(r, 1, d, 0.2)[0];
        w.s2 = mat(r, 1, d, 0.2)[0];
        w.w1 = mat(r, dff, d, 0.4);
        w.b1 = mat(r, 1, dff, 0.2)[0];
        w.w2 = mat(r, d, dff, 0.4);
        w.b2 = mat(r, 1, d, 0.2)[0];
        return w;
    }

    static double angle(int pos, int i, int d) {
        return pos / Math.pow(10000.0, 2.0 * i / d);
    }

    static double[] hand(double[] noisy, int t, DiffusionTransformer.Weights w, boolean useStack) {
        int side = w.p, rows = w.rows, cols = w.cols, m = w.m, d = w.into.length, w2 = cols * side;
        double[][] x = new double[rows * cols][d];
        for (int a = 0; a < rows; a++) {
            for (int b = 0; b < cols; b++) {
                double[] patch = new double[side * side * m];
                int k = 0;
                for (int i = 0; i < side; i++) {
                    for (int j = 0; j < side; j++) {
                        for (int c = 0; c < m; c++) {
                            patch[k++] = noisy[((a * side + i) * w2 + (b * side + j)) * m + c];
                        }
                    }
                }
                double[] row = x[a * cols + b];
                for (int q = 0; q < d; q++) {
                    row[q] = w.intoBias[q];
                    for (int j = 0; j < patch.length; j++) {
                        row[q] += w.into[q][j] * patch[j];
                    }
                }
                for (int i = 0; i < d / 2; i++) {
                    row[2 * i] += Math.sin(angle(t, i, d));
                    row[2 * i + 1] += Math.cos(angle(t, i, d));
                }
            }
        }
        double[][] h;
        if (useStack) {
            h = PatchTransformer.encode(x, w.blocks);
        } else {
            h = new double[x.length][d];
            for (int pos = 0; pos < x.length; pos++) {
                for (int i = 0; i < d / 2; i++) {
                    h[pos][2 * i] = x[pos][2 * i] + Math.sin(angle(pos, i, d));
                    h[pos][2 * i + 1] = x[pos][2 * i + 1] + Math.cos(angle(pos, i, d));
                }
            }
        }
        double[] flat = new double[noisy.length];
        for (int a = 0; a < rows; a++) {
            for (int b = 0; b < cols; b++) {
                double[] out = new double[side * side * m];
                for (int q = 0; q < out.length; q++) {
                    out[q] = w.backBias[q];
                    for (int j = 0; j < d; j++) {
                        out[q] += w.back[q][j] * h[a * cols + b][j];
                    }
                }
                int k = 0;
                for (int i = 0; i < side; i++) {
                    for (int j = 0; j < side; j++) {
                        for (int c = 0; c < m; c++) {
                            flat[((a * side + i) * w2 + (b * side + j)) * m + c] = out[k++];
                        }
                    }
                }
            }
        }
        return flat;
    }

    static boolean close(double[] a, double[] b, double tol) {
        if (a.length != b.length) {
            return false;
        }
        for (int i = 0; i < a.length; i++) {
            if (Math.abs(a[i] - b[i]) > tol * (1 + Math.abs(b[i]))) {
                return false;
            }
        }
        return true;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int t = 0; t < 50; t++) {
            int d = 2 * (1 + r.nextInt(5)), step = r.nextInt(1000);
            double[] got = DiffusionTransformer.time(step, d);
            for (int i = 0; i < d / 2; i++) {
                check(Math.abs(got[2 * i] - Math.sin(angle(step, i, d))) <= 1e-12
                        && Math.abs(got[2 * i + 1] - Math.cos(angle(step, i, d))) <= 1e-12, "step marks");
            }
        }
        for (int trial = 0; trial < 80; trial++) {
            DiffusionTransformer.Weights w = new DiffusionTransformer.Weights();
            w.rows = 1 + r.nextInt(3);
            w.cols = 1 + r.nextInt(3);
            w.p = 1 + r.nextInt(2);
            w.m = 1 + r.nextInt(3);
            int d = 2 * (2 + r.nextInt(2)), each = w.p * w.p * w.m;
            w.into = mat(r, d, each, 0.5);
            w.intoBias = mat(r, 1, d, 0.3)[0];
            w.back = mat(r, each, d, 0.5);
            w.backBias = mat(r, 1, each, 0.3)[0];
            int len = w.rows * w.p * w.cols * w.p * w.m;
            double[] noisy = mat(r, 1, len, 1)[0];
            int step = 1 + r.nextInt(999);
            w.blocks = new TransformerBlock.Weights[0];
            double[] got = DiffusionTransformer.diffusionTransformer(noisy, step, w);
            check(got.length == len, "guess has the length of the code");
            check(close(got, hand(noisy, step, w, false), 1e-9), "empty stack: the whole pipeline by hand");
            w.blocks = new TransformerBlock.Weights[1 + r.nextInt(2)];
            for (int b = 0; b < w.blocks.length; b++) {
                w.blocks[b] = block(r, d, 4);
            }
            got = DiffusionTransformer.diffusionTransformer(noisy, step, w);
            check(close(got, hand(noisy, step, w, true), 1e-9), "with blocks: the wiring around the stack");
            check(!close(DiffusionTransformer.diffusionTransformer(noisy, 1, w), DiffusionTransformer.diffusionTransformer(noisy, 500, w), 1e-6),
                    "the step changes the guess");
            check(close(DiffusionTransformer.model(w).guess(noisy, step), got, 0), "model is the direct call");
            if (each > 1) {
                double[][] keepBack = w.back;
                w.back = mat(r, each - 1, d, 0.5);
                w.backBias = mat(r, 1, each - 1, 0.3)[0];
                boolean broken = false;
                try {
                    DiffusionTransformer.diffusionTransformer(noisy, step, w);
                } catch (RuntimeException wrong) {
                    broken = true;
                }
                check(broken, "a short output count cannot be put back");
                w.back = keepBack;
            }
        }
        double[][] p2 = ImagePatches.patches(new double[32][32][4], 2), p4 = ImagePatches.patches(new double[32][32][4], 4);
        check(p2.length == 256 && p2[0].length == 16 && p4.length == 64, "256 and 64 patches");
        check((long) p2.length * p2.length == 16L * p4.length * p4.length, "16 times the pairs");
        System.out.println("OK B-diffusion-transformer checks=" + checks);
        if (args.length > 0) {
            System.out.println(p2.length + " patches of " + p2[0].length + " at side 2, " + p4.length + " at side 4");
        }
    }
}
