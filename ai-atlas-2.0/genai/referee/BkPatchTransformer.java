// V1 · 2026-12-23 15:55 CST
import atlas.ImagePatches;
import atlas.PatchTransformer;
import atlas.TransformerBlock;
import java.util.Random;

// Model: one block written out in this file with plain loops (its own norm, softmax without a shift, heads, residuals,
// ReLU feed-forward) and its own sine and cosine marks, counting every multiply-add.
// 1. block equals the hand block with no mask, and encode equals marks plus the hand stack (to 1e-9 relative).
// 2. The hand block's count of multiply-adds equals 4 n d^2 + 2 n^2 d + 2 n d dff exactly.
// 3. Without marks, shuffling the patches shuffles the outputs the same way (to 1e-9); with marks some output moves.
// 4. With no mask, changing the last patch changes the first output; the masked block of the language model leaves
//    the first output unchanged ("Breaks when": early tiles cannot see later ones). The change is a random vector,
//    since a shift of every coordinate by one amount is removed by the norm; widths are at least 4, because with
//    width 2 the norm keeps only a sign.
// 5. patchTransformer equals encode of imagePatches.
// 6. Page: side 16 on 224 x 224 gives 196 patches and 38416 pairs; side 8 gives 784 and 614656, 16 times as many.
public class BkPatchTransformer {
    static int checks = 0;
    static long ops = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-patch-transformer " + what);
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

    static double[] vec(Random r, int a, double s) {
        return mat(r, 1, a, s)[0];
    }

    static TransformerBlock.Weights weights(Random r, int d, int heads, int dff) {
        TransformerBlock.Weights w = new TransformerBlock.Weights();
        int dh = d / heads;
        w.wq = new double[heads][][];
        w.wk = new double[heads][][];
        w.wv = new double[heads][][];
        for (int h = 0; h < heads; h++) {
            w.wq[h] = mat(r, dh, d, 0.5);
            w.wk[h] = mat(r, dh, d, 0.5);
            w.wv[h] = mat(r, dh, d, 0.5);
        }
        w.wo = mat(r, d, d, 0.4);
        w.g1 = vec(r, d, 0.3);
        w.s1 = vec(r, d, 0.3);
        w.g2 = vec(r, d, 0.3);
        w.s2 = vec(r, d, 0.3);
        for (int i = 0; i < d; i++) {
            w.g1[i] += 1;
            w.g2[i] += 1;
        }
        w.w1 = mat(r, dff, d, 0.4);
        w.b1 = vec(r, dff, 0.2);
        w.w2 = mat(r, d, dff, 0.4);
        w.b2 = vec(r, d, 0.2);
        return w;
    }

    static double[] norm(double[] x, double[] g, double[] s) {
        double mean = 0, var = 0;
        for (double v : x) {
            mean += v;
        }
        mean /= x.length;
        for (double v : x) {
            var += (v - mean) * (v - mean);
        }
        var /= x.length;
        double[] out = new double[x.length];
        for (int i = 0; i < x.length; i++) {
            out[i] = g[i] * (x[i] - mean) / Math.sqrt(var + 1e-5) + s[i];
        }
        return out;
    }

    static double[] times(double[][] w, double[] x) {
        double[] out = new double[w.length];
        for (int i = 0; i < w.length; i++) {
            for (int j = 0; j < x.length; j++) {
                out[i] += w[i][j] * x[j];
                ops++;
            }
        }
        return out;
    }

    static double[][] hand(double[][] x, TransformerBlock.Weights w) {
        int n = x.length, d = x[0].length, heads = w.wq.length, dh = w.wq[0].length;
        double[][] nx = new double[n][];
        for (int i = 0; i < n; i++) {
            nx[i] = norm(x[i], w.g1, w.s1);
        }
        double[][] cat = new double[n][heads * dh];
        for (int h = 0; h < heads; h++) {
            double[][] q = new double[n][], k = new double[n][], v = new double[n][];
            for (int i = 0; i < n; i++) {
                q[i] = times(w.wq[h], nx[i]);
                k[i] = times(w.wk[h], nx[i]);
                v[i] = times(w.wv[h], nx[i]);
            }
            for (int i = 0; i < n; i++) {
                double[] e = new double[n];
                double total = 0;
                for (int j = 0; j < n; j++) {
                    double dot = 0;
                    for (int c = 0; c < dh; c++) {
                        dot += q[i][c] * k[j][c];
                        ops++;
                    }
                    e[j] = Math.exp(dot / Math.sqrt(dh));
                    total += e[j];
                }
                for (int j = 0; j < n; j++) {
                    for (int c = 0; c < dh; c++) {
                        cat[i][h * dh + c] += e[j] / total * v[j][c];
                        ops++;
                    }
                }
            }
        }
        double[][] out = new double[n][];
        for (int i = 0; i < n; i++) {
            double[] mixed = times(w.wo, cat[i]), mid = new double[d];
            for (int c = 0; c < d; c++) {
                mid[c] = x[i][c] + mixed[c];
            }
            double[] hid = times(w.w1, norm(mid, w.g2, w.s2));
            for (int c = 0; c < hid.length; c++) {
                hid[c] = Math.max(0, hid[c] + w.b1[c]);
            }
            double[] back = times(w.w2, hid);
            out[i] = new double[d];
            for (int c = 0; c < d; c++) {
                out[i][c] = mid[c] + back[c] + w.b2[c];
            }
        }
        return out;
    }

    static double[][] marked(double[][] x) {
        int d = x[0].length;
        double[][] out = new double[x.length][d];
        for (int pos = 0; pos < x.length; pos++) {
            for (int i = 0; i < d / 2; i++) {
                double a = pos / Math.pow(10000.0, 2.0 * i / d);
                out[pos][2 * i] = x[pos][2 * i] + Math.sin(a);
                out[pos][2 * i + 1] = x[pos][2 * i + 1] + Math.cos(a);
            }
        }
        return out;
    }

    static boolean close(double[] a, double[] b, double tol) {
        for (int i = 0; i < a.length; i++) {
            if (Math.abs(a[i] - b[i]) > tol * (1 + Math.abs(b[i]))) {
                return false;
            }
        }
        return true;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int trial = 0; trial < 60; trial++) {
            int heads = 1 + r.nextInt(3), d = 2 * heads * (2 + r.nextInt(2)), dff = 2 + r.nextInt(6), n = 2 + r.nextInt(6);
            double[][] x = mat(r, n, d, 1);
            TransformerBlock.Weights w = weights(r, d, heads, dff);
            // 1 and 2
            ops = 0;
            double[][] want = hand(x, w), got = PatchTransformer.block(x, w);
            check(ops == 4L * n * d * d + 2L * n * n * d + 2L * n * d * dff, "multiply-adds per block");
            for (int i = 0; i < n; i++) {
                check(close(got[i], want[i], 1e-9), "block is the hand block without a mask");
            }
            TransformerBlock.Weights w2 = weights(r, d, heads, dff);
            double[][] enc = PatchTransformer.encode(x, new TransformerBlock.Weights[] {w, w2});
            double[][] stack = hand(hand(marked(x), w), w2);
            for (int i = 0; i < n; i++) {
                check(close(enc[i], stack[i], 1e-9), "encode is marks plus the stack");
            }
            // 3
            int[] perm = new int[n];
            for (int i = 0; i < n; i++) {
                perm[i] = i;
            }
            for (int i = n - 1; i > 0; i--) {
                int j = r.nextInt(i + 1), t = perm[i];
                perm[i] = perm[j];
                perm[j] = t;
            }
            double[][] shuffled = new double[n][];
            for (int i = 0; i < n; i++) {
                shuffled[i] = x[perm[i]];
            }
            double[][] outS = PatchTransformer.block(shuffled, w);
            for (int i = 0; i < n; i++) {
                check(close(outS[i], got[perm[i]], 1e-9), "without marks a shuffle only reorders");
            }
            double[][] swapped = x.clone();
            swapped[0] = x[1];
            swapped[1] = x[0];
            double[][] encS = PatchTransformer.encode(swapped, new TransformerBlock.Weights[] {w});
            double[][] encX = PatchTransformer.encode(x, new TransformerBlock.Weights[] {w});
            check(!close(encS[0], encX[1], 1e-6), "with marks a swap changes outputs");
            // 4
            double[][] changed = new double[n][];
            for (int i = 0; i < n; i++) {
                changed[i] = x[i].clone();
            }
            for (int c = 0; c < d; c++) {
                changed[n - 1][c] += 1.5 * r.nextGaussian();
            }
            check(!close(PatchTransformer.block(changed, w)[0], got[0], 1e-6), "the first patch sees the last");
            check(close(TransformerBlock.transformerBlock(changed, w)[0], TransformerBlock.transformerBlock(x, w)[0], 1e-12),
                    "with the mask left on the first patch cannot see the last");
            // 5
            int p = 1 + r.nextInt(2), rows = 1 + r.nextInt(2), cols = 1 + r.nextInt(2), c = 1 + r.nextInt(2);
            double[][][] image = new double[rows * p][cols * p][c];
            for (double[][] a : image) {
                for (double[] b : a) {
                    for (int i = 0; i < c; i++) {
                        b[i] = r.nextGaussian();
                    }
                }
            }
            double[][] into = mat(r, d, p * p * c, 0.5);
            double[] bias = vec(r, d, 0.5);
            double[][] whole = PatchTransformer.patchTransformer(image, p, into, bias, new TransformerBlock.Weights[] {w});
            double[][] parts = PatchTransformer.encode(ImagePatches.imagePatches(image, p, into, bias), new TransformerBlock.Weights[] {w});
            for (int i = 0; i < whole.length; i++) {
                check(close(whole[i], parts[i], 0), "patchTransformer is encode of the patches");
            }
        }
        long n16 = (224 / 16) * (224 / 16), n8 = (224 / 8) * (224 / 8);
        check(n16 == 196 && n16 * n16 == 38416, "side 16");
        check(n8 == 784 && n8 * n8 == 614656 && n8 * n8 == 16 * n16 * n16, "side 8, 16 times the pairs");
        System.out.println("OK B-patch-transformer checks=" + checks);
        if (args.length > 0) {
            System.out.println(n16 + " patches, " + n16 * n16 + " pairs; " + n8 + " patches, " + n8 * n8 + " pairs");
        }
    }
}
