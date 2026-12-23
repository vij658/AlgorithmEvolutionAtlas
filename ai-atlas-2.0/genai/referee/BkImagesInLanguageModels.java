// V1 · 2026-12-23 15:58 CST
import atlas.ImagesInLanguageModels;
import atlas.TransformerBlock;
import java.util.Arrays;
import java.util.Random;

// Model: the sequence and the decoder written again here from the Rule, with their own matrix product, layer
// norm, sine-cosine positions, masked attention, feed-forward block and output head.
// 1. sequence(): n + T rows; the first n are W P + b plus positions, the rest the word rows plus positions.
// 2. imagesInLanguageModels(): every row equals the second model within a derived tolerance.
// 3. Picture first: changing the picture moves the word rows; changing a word leaves every earlier row exactly
//    as it was. A picture-last variant (the second model with the picture after the words) leaves the word rows
//    blind to the picture, so the check can fail.
// 4. Cost: the mask allows (n + T)(n + T + 1) / 2 pairs, counted.
// 5. Page numbers: 336 / 14 = 24 patches a side, 576 positions; three picture rows and two words give five
//    output rows, and a new picture changes the last one.
// Left out: training the adapter, and whether answers use the picture well.
public class BkImagesInLanguageModels {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-images-in-language-models " + what);
            System.exit(1);
        }
        checks++;
    }

    // ---- the second model ----
    static double[][] lin(double[][] x, double[][] w) {
        double[][] out = new double[x.length][w.length];
        for (int i = 0; i < x.length; i++) {
            for (int r = 0; r < w.length; r++) {
                for (int c = 0; c < x[i].length; c++) {
                    out[i][r] += x[i][c] * w[r][c];
                }
            }
        }
        return out;
    }

    static double[][] plus(double[][] a, double[][] b) {
        double[][] out = new double[a.length][a[0].length];
        for (int i = 0; i < a.length; i++) {
            for (int c = 0; c < a[i].length; c++) {
                out[i][c] = a[i][c] + b[i][c];
            }
        }
        return out;
    }

    static double[][] norm(double[][] x, double[] g, double[] s) {
        double[][] out = new double[x.length][x[0].length];
        for (int i = 0; i < x.length; i++) {
            double mean = Arrays.stream(x[i]).average().getAsDouble();
            double var = 0;
            for (double v : x[i]) {
                var += (v - mean) * (v - mean);
            }
            var /= x[i].length;
            for (int c = 0; c < x[i].length; c++) {
                out[i][c] = g[c] * (x[i][c] - mean) / Math.sqrt(var + 1e-5) + s[c];
            }
        }
        return out;
    }

    static double[] softmax(double[] s) {
        double top = Arrays.stream(s).max().getAsDouble();
        double[] e = new double[s.length];
        double sum = 0;
        for (int j = 0; j < s.length; j++) {
            e[j] = Math.exp(s[j] - top);
            sum += e[j];
        }
        for (int j = 0; j < s.length; j++) {
            e[j] /= sum;
        }
        return e;
    }

    static double[][] block(double[][] x, TransformerBlock.Weights w) {
        double[][] n = norm(x, w.g1, w.s1);
        int heads = w.wq.length;
        int dv = w.wv[0].length;
        double[][] joined = new double[x.length][heads * dv];
        for (int h = 0; h < heads; h++) {
            double[][] q = lin(n, w.wq[h]);
            double[][] k = lin(n, w.wk[h]);
            double[][] v = lin(n, w.wv[h]);
            for (int i = 0; i < x.length; i++) {
                double[] s = new double[i + 1];
                for (int j = 0; j <= i; j++) {
                    for (int c = 0; c < q[i].length; c++) {
                        s[j] += q[i][c] * k[j][c];
                    }
                    s[j] /= Math.sqrt(q[i].length);
                }
                double[] a = softmax(s);
                for (int j = 0; j <= i; j++) {
                    for (int c = 0; c < dv; c++) {
                        joined[i][h * dv + c] += a[j] * v[j][c];
                    }
                }
            }
        }
        double[][] y = plus(x, lin(joined, w.wo));
        double[][] hid = lin(norm(y, w.g2, w.s2), w.w1);
        for (double[] row : hid) {
            for (int c = 0; c < row.length; c++) {
                row[c] = Math.max(0, row[c] + w.b1[c]);
            }
        }
        double[][] out = lin(hid, w.w2);
        for (double[] row : out) {
            for (int c = 0; c < row.length; c++) {
                row[c] += w.b2[c];
            }
        }
        return plus(y, out);
    }

    static double[][] rows(double[][] patches, double[][] project, double[] bias, int[] ids, double[][] table,
            boolean pictureFirst) {
        int n = patches.length;
        int d = table[0].length;
        double[][] x = new double[n + ids.length][d];
        for (int i = 0; i < n; i++) {
            int at = pictureFirst ? i : ids.length + i;
            for (int k = 0; k < d; k++) {
                double v = bias[k];
                for (int c = 0; c < patches[i].length; c++) {
                    v += project[k][c] * patches[i][c];
                }
                x[at][k] = v;
            }
        }
        for (int i = 0; i < ids.length; i++) {
            x[pictureFirst ? n + i : i] = table[ids[i]].clone();
        }
        for (int i = 0; i < x.length; i++) {
            for (int k = 0; k < d; k++) {
                double angle = i / Math.pow(10000.0, (double) (k - k % 2) / d);
                x[i][k] += k % 2 == 0 ? Math.sin(angle) : Math.cos(angle);
            }
        }
        return x;
    }

    static double[][] second(double[][] x, double[][] table, TransformerBlock.Weights[] blocks, double[] gain,
            double[] shift) {
        double[][] h = x;
        for (TransformerBlock.Weights w : blocks) {
            h = block(h, w);
        }
        double[][] score = lin(norm(h, gain, shift), table);
        double[][] out = new double[score.length][];
        for (int i = 0; i < score.length; i++) {
            out[i] = softmax(score[i]);
        }
        return out;
    }

    static double gap(double[] a, double[] b) {
        double worst = 0;
        for (int c = 0; c < a.length; c++) {
            worst = Math.max(worst, Math.abs(a[c] - b[c]));
        }
        return worst;
    }

    static double[][] mat(Random r, int a, int b, double scale) {
        double[][] m = new double[a][b];
        for (double[] row : m) {
            for (int c = 0; c < b; c++) {
                row[c] = scale * r.nextGaussian();
            }
        }
        return m;
    }

    static double[] vec(Random r, int a, double base, double scale) {
        double[] v = new double[a];
        for (int c = 0; c < a; c++) {
            v[c] = base + scale * r.nextGaussian();
        }
        return v;
    }

    static TransformerBlock.Weights weights(Random r, int d) {
        TransformerBlock.Weights w = new TransformerBlock.Weights();
        w.wq = new double[][][] {mat(r, 2, d, 0.7), mat(r, 2, d, 0.7)};
        w.wk = new double[][][] {mat(r, 2, d, 0.7), mat(r, 2, d, 0.7)};
        w.wv = new double[][][] {mat(r, 2, d, 0.7), mat(r, 2, d, 0.7)};
        w.wo = mat(r, d, 4, 0.5);
        w.g1 = vec(r, d, 1, 0.2);
        w.s1 = vec(r, d, 0, 0.2);
        w.g2 = vec(r, d, 1, 0.2);
        w.s2 = vec(r, d, 0, 0.2);
        w.w1 = mat(r, 6, d, 0.5);
        w.b1 = vec(r, 6, 0, 0.2);
        w.w2 = mat(r, d, 6, 0.5);
        w.b2 = vec(r, d, 0, 0.2);
        return w;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        // Tolerance as in BkTextToSpeech: probabilities in [0, 1] from a few hundred roundings through layer
        // norms; the two programs sum in different orders, far below 1e-9.
        double tol = 1e-9;
        for (int t = 0; t < 80; t++) {
            int n = 1 + r.nextInt(4);
            int dv = 1 + r.nextInt(4);
            int d = 4 + 2 * r.nextInt(2);
            int vocab = 4 + r.nextInt(6);
            int[] ids = new int[1 + r.nextInt(4)];
            for (int i = 0; i < ids.length; i++) {
                ids[i] = r.nextInt(vocab);
            }
            double[][] patches = mat(r, n, dv, 1.0);
            double[][] project = mat(r, d, dv, 0.8);
            double[] bias = vec(r, d, 0, 0.3);
            double[][] table = mat(r, vocab, d, 1.0);
            TransformerBlock.Weights[] blocks = {weights(r, d), weights(r, d)};
            double[] gain = vec(r, d, 1, 0.2);
            double[] shift = vec(r, d, 0, 0.2);
            double[][] seq = ImagesInLanguageModels.sequence(patches, project, bias, ids, table);
            double[][] mine = rows(patches, project, bias, ids, table, true);
            check(seq.length == n + ids.length, "rows n + T");
            for (int i = 0; i < seq.length; i++) {
                check(gap(seq[i], mine[i]) <= 1e-12, "sequence row " + i);
            }
            double[][] out = ImagesInLanguageModels.imagesInLanguageModels(patches, project, bias, ids, table,
                    blocks, gain, shift);
            double[][] want = second(mine, table, blocks, gain, shift);
            check(out.length == n + ids.length, "output rows");
            for (int i = 0; i < out.length; i++) {
                check(gap(out[i], want[i]) <= tol, "output row " + i);
            }
            // A new picture moves the word rows; a new last word leaves every earlier row exactly the same.
            double[][] other = mat(r, n, dv, 1.0);
            double[][] moved = ImagesInLanguageModels.imagesInLanguageModels(other, project, bias, ids, table,
                    blocks, gain, shift);
            check(gap(moved[out.length - 1], out[out.length - 1]) > 1e-9, "words see the picture");
            int[] changed = ids.clone();
            changed[ids.length - 1] = (changed[ids.length - 1] + 1) % vocab;
            double[][] later = ImagesInLanguageModels.imagesInLanguageModels(patches, project, bias, changed, table,
                    blocks, gain, shift);
            for (int i = 0; i < out.length - 1; i++) {
                check(Arrays.equals(later[i], out[i]), "earlier rows untouched by a later word");
            }
            // The broken variant: picture after the words. The word rows cannot see it.
            double[][] last = second(rows(patches, project, bias, ids, table, false), table, blocks, gain, shift);
            double[][] lastMoved = second(rows(other, project, bias, ids, table, false), table, blocks, gain, shift);
            for (int i = 0; i < ids.length; i++) {
                check(Arrays.equals(last[i], lastMoved[i]), "picture-last variant: words blind to the picture");
            }
        }
        // 4. Pairs allowed by the mask.
        for (int n = 0; n <= 10; n++) {
            for (int words = 0; words <= 10; words++) {
                long pairs = 0;
                for (int i = 0; i < n + words; i++) {
                    for (int j = 0; j <= i; j++) {
                        pairs++;
                    }
                }
                check(pairs == (long) (n + words) * (n + words + 1) / 2, "pairs");
            }
        }
        // 5. Page numbers.
        int side = 0;
        for (int at = 0; at + 14 <= 336; at += 14) {
            side++;
        }
        check(side == 24 && side * side == 576, "576 positions");
        int d = 4;
        double[][] table = mat(r, 6, d, 1.0);
        TransformerBlock.Weights[] blocks = {weights(r, d)};
        double[] gain = vec(r, d, 1, 0.2);
        double[] shift = vec(r, d, 0, 0.2);
        double[][] project = mat(r, d, 3, 0.8);
        double[] bias = vec(r, d, 0, 0.3);
        double[][] one = ImagesInLanguageModels.imagesInLanguageModels(mat(r, 3, 3, 1.0), project, bias,
                new int[] {2, 5}, table, blocks, gain, shift);
        double[][] two = ImagesInLanguageModels.imagesInLanguageModels(mat(r, 3, 3, 1.0), project, bias,
                new int[] {2, 5}, table, blocks, gain, shift);
        check(one.length == 5 && gap(one[4], two[4]) > 1e-9, "five rows, the last one moves");

        System.out.println("OK B-images-in-language-models checks=" + checks);
        if (args.length > 0) {
            System.out.println("positions=" + side * side + " rows=" + one.length + " last_gap=" + gap(one[4], two[4]));
        }
    }
}
