// V1 · 2026-12-23 15:54 CST
import atlas.AudioSpectrogram;
import atlas.EncoderDecoder;
import atlas.SpeechToText;
import atlas.TransformerBlock;
import java.util.Arrays;
import java.util.Random;

// Model: a second speech-to-text written here from the page's Rule alone, with its own matrix product, layer
// norm, sine-cosine positions, attention (with and without the causal mask), feed-forward block, cross-attention,
// output head and greedy loop; only the spectrogram is taken from AudioSpectrogram, a need.
// 1. frames(): floor(frames / stack) rows, each the stacked log columns mapped to width d, equal to the model.
// 2. listen(): equals the model's unmasked encoder after positions; an early row moves when the last frame
//    changes, while a masked variant (the decoder's own block) leaves it still, so the check can fail.
// 3. speechToText(): on random small models the ids equal the model's greedy loop; the result never holds the
//    begin or end id, has at most cap ids, and a shorter cap gives a prefix.
// 4. The words depend on the sound: the same decoder writes different words for different memories.
// 5. Page numbers: stacking in twos quarters the pairs; 3000 frames give 1500, 2250000 encoder pairs per head,
//    and 100 words add 150000 cross pairs.
// Left out: whether a trained model writes the right words, and the silence test, which need training data.
public class BkSpeechToText {
    static int checks = 0;
    static int skipped = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-speech-to-text " + what);
            System.exit(1);
        }
        checks++;
    }

    // ---- the second model ----
    static double[][] lin(double[][] x, double[][] w) { // (n x d) times w^T with w (k x d)
        double[][] out = new double[x.length][w.length];
        for (int i = 0; i < x.length; i++) {
            for (int r = 0; r < w.length; r++) {
                double s = 0;
                for (int c = 0; c < x[i].length; c++) {
                    s += x[i][c] * w[r][c];
                }
                out[i][r] = s;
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

    static double[][] positions(int n, int d) {
        double[][] p = new double[n][d];
        for (int pos = 0; pos < n; pos++) {
            for (int c = 0; c < d; c++) {
                double angle = pos / Math.pow(10000.0, (double) (c - c % 2) / d);
                p[pos][c] = c % 2 == 0 ? Math.sin(angle) : Math.cos(angle);
            }
        }
        return p;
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

    static double[][] attention(double[][] q, double[][] k, double[][] v, boolean causal) {
        double[][] out = new double[q.length][v[0].length];
        for (int i = 0; i < q.length; i++) {
            int seen = causal ? i + 1 : k.length;
            double[] s = new double[seen];
            for (int j = 0; j < seen; j++) {
                for (int c = 0; c < q[i].length; c++) {
                    s[j] += q[i][c] * k[j][c];
                }
                s[j] /= Math.sqrt(q[i].length);
            }
            double[] w = softmax(s);
            for (int j = 0; j < seen; j++) {
                for (int c = 0; c < v[j].length; c++) {
                    out[i][c] += w[j] * v[j][c];
                }
            }
        }
        return out;
    }

    static double[][] heads(double[][] x, TransformerBlock.Weights w, boolean causal) {
        int h = w.wq.length;
        int dv = w.wv[0].length;
        double[][] joined = new double[x.length][h * dv];
        for (int a = 0; a < h; a++) {
            double[][] o = attention(lin(x, w.wq[a]), lin(x, w.wk[a]), lin(x, w.wv[a]), causal);
            for (int i = 0; i < x.length; i++) {
                System.arraycopy(o[i], 0, joined[i], a * dv, dv);
            }
        }
        return lin(joined, w.wo);
    }

    static double[][] ffn(double[][] x, TransformerBlock.Weights w) {
        double[][] hid = lin(x, w.w1);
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
        return out;
    }

    static double[][] block(double[][] x, TransformerBlock.Weights w, boolean causal) {
        double[][] y = plus(x, heads(norm(x, w.g1, w.s1), w, causal));
        return plus(y, ffn(norm(y, w.g2, w.s2), w));
    }

    static double[][] modelFrames(double[] wave, int n, int hop, int stack, double[][] into) {
        double[][] s = AudioSpectrogram.audioSpectrogram(wave, n, hop);
        int bins = s[0].length;
        double[][] joined = new double[s.length / stack][stack * bins];
        for (int r = 0; r < joined.length; r++) {
            for (int j = 0; j < stack; j++) {
                for (int k = 0; k < bins; k++) {
                    joined[r][j * bins + k] = Math.log(s[r * stack + j][k] + 1e-6);
                }
            }
        }
        return lin(joined, into);
    }

    static double[][] modelListen(double[][] x, TransformerBlock.Weights[] enc, boolean causal) {
        double[][] m = plus(x, positions(x.length, x[0].length));
        for (TransformerBlock.Weights w : enc) {
            m = block(m, w, causal);
        }
        return m;
    }

    // Returns the ids, or null when a step's top two scores are closer than the rounding could separate.
    static int[] modelWrite(double[][] memory, int begin, int end, int cap, double[][] table,
            TransformerBlock.Weights[] dec, EncoderDecoder.Cross[] cross, double[] gain, double[] shift) {
        int[] ids = {begin};
        while (ids.length <= cap) {
            double[][] h = new double[ids.length][];
            for (int i = 0; i < ids.length; i++) {
                h[i] = table[ids[i]].clone();
            }
            h = plus(h, positions(ids.length, table[0].length));
            for (int l = 0; l < dec.length; l++) {
                h = plus(h, heads(norm(h, dec[l].g1, dec[l].s1), dec[l], true));
                EncoderDecoder.Cross c = cross[l];
                double[][] q = lin(norm(h, c.g, c.s), c.wq);
                h = plus(h, attention(q, lin(memory, c.wk), lin(memory, c.wv), false));
                h = plus(h, ffn(norm(h, dec[l].g2, dec[l].s2), dec[l]));
            }
            double[] score = lin(new double[][] {norm(h, gain, shift)[ids.length - 1]}, table)[0];
            int best = 0;
            for (int v = 1; v < score.length; v++) {
                best = score[v] > score[best] ? v : best;
            }
            for (int v = 0; v < score.length; v++) {
                // Tie guard derived before the runs: scores are sums of a few dozen products of size at most
                // about 10, so the two programs can differ by about 1e-12; a gap under 1e-9 cannot be trusted.
                if (v != best && score[best] - score[v] < 1e-9) {
                    return null;
                }
            }
            if (best == end) {
                break;
            }
            ids = Arrays.copyOf(ids, ids.length + 1);
            ids[ids.length - 1] = best;
        }
        return Arrays.copyOfRange(ids, 1, ids.length);
    }

    // ---- random weights ----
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

    static TransformerBlock.Weights weights(Random r, int d, int heads, int dv, int dff) {
        TransformerBlock.Weights w = new TransformerBlock.Weights();
        w.wq = new double[heads][][];
        w.wk = new double[heads][][];
        w.wv = new double[heads][][];
        for (int h = 0; h < heads; h++) {
            w.wq[h] = mat(r, dv, d, 0.7);
            w.wk[h] = mat(r, dv, d, 0.7);
            w.wv[h] = mat(r, dv, d, 0.7);
        }
        w.wo = mat(r, d, heads * dv, 0.5);
        w.g1 = vec(r, d, 1, 0.2);
        w.s1 = vec(r, d, 0, 0.2);
        w.g2 = vec(r, d, 1, 0.2);
        w.s2 = vec(r, d, 0, 0.2);
        w.w1 = mat(r, dff, d, 0.5);
        w.b1 = vec(r, dff, 0, 0.2);
        w.w2 = mat(r, d, dff, 0.5);
        w.b2 = vec(r, d, 0, 0.2);
        return w;
    }

    static EncoderDecoder.Cross cross(Random r, int d) {
        EncoderDecoder.Cross c = new EncoderDecoder.Cross();
        c.wq = mat(r, d, d, 0.7);
        c.wk = mat(r, d, d, 0.7);
        c.wv = mat(r, d, d, 0.7);
        c.g = vec(r, d, 1, 0.2);
        c.s = vec(r, d, 0, 0.2);
        return c;
    }

    static double gap(double[][] a, double[][] b) {
        double worst = a.length == b.length ? 0 : Double.POSITIVE_INFINITY;
        for (int i = 0; i < a.length && i < b.length; i++) {
            if (a[i].length != b[i].length) {
                return Double.POSITIVE_INFINITY;
            }
            for (int c = 0; c < a[i].length; c++) {
                worst = Math.max(worst, Math.abs(a[i][c] - b[i][c]));
            }
        }
        return worst;
    }

    static long pairs(long m) {
        long p = 0;
        for (long i = 0; i < m; i++) {
            p += m;
        }
        return p;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        // Tolerance for values, derived before the runs: inputs are below about 20 in size (log columns of
        // a wave below 1 are between log 1e-6 and log 16), each value is a chain of at most a few hundred
        // roundings of relative size 1.1e-16 through layer norms that rescale by at most 1/sqrt(1e-5), so
        // 1e-9 is a safe absolute bound for both programs computing the same sums in different orders.
        double tol = 1e-9;
        int words = 0;
        for (int trial = 0; trial < 60; trial++) {
            int n = 8 + 2 * r.nextInt(4);
            int hop = 2 + r.nextInt(4);
            int stack = 1 + r.nextInt(3);
            int d = 4 + 2 * r.nextInt(2);
            int samples = n + hop * (2 * stack + r.nextInt(8));
            double[] wave = new double[samples];
            for (int i = 0; i < samples; i++) {
                wave[i] = 2 * r.nextDouble() - 1;
            }
            int bins = n / 2 + 1;
            double[][] into = mat(r, d, stack * bins, 0.1);
            double[][] x = SpeechToText.frames(wave, n, hop, stack, into);
            int frames = 1 + (samples - n) / hop;
            check(x.length == frames / stack && x[0].length == d, "frames shape");
            check(gap(x, modelFrames(wave, n, hop, stack, into)) <= tol, "frames values");

            TransformerBlock.Weights[] enc = {weights(r, d, 2, 2, 6), weights(r, d, 1, 3, 5)};
            double[][] memory = SpeechToText.listen(x, enc);
            check(gap(memory, modelListen(x, enc, false)) <= tol, "listen equals unmasked encoder");
            if (x.length >= 2) {
                double[][] moved = new double[x.length][];
                for (int i = 0; i < x.length; i++) {
                    moved[i] = x[i].clone();
                }
                // One coordinate only: a shift of every coordinate would be removed by the layer norm.
                moved[x.length - 1][0] += 1.0;
                double[][] after = SpeechToText.listen(moved, enc);
                check(gap(new double[][] {memory[0]}, new double[][] {after[0]}) > 1e-6,
                        "row 0 sees the last frame");
                // The broken variant: the decoder's masked block in place of the encoder's.
                double[][] masked = modelListen(x, enc, true);
                double[][] maskedAfter = modelListen(moved, enc, true);
                check(gap(new double[][] {masked[0]}, new double[][] {maskedAfter[0]}) <= tol,
                        "masked variant blind to the last frame");
            }

            int vocab = 6 + r.nextInt(4);
            double[][] table = mat(r, vocab, d, 1.0);
            TransformerBlock.Weights[] dec = {weights(r, d, 2, 2, 6)};
            EncoderDecoder.Cross[] cr = {cross(r, d)};
            double[] gain = vec(r, d, 1, 0.2);
            double[] shift = vec(r, d, 0, 0.2);
            int begin = 0;
            int end = 1;
            int[] previous = null;
            for (int cap = 0; cap <= 7; cap++) {
                int[] got = SpeechToText.speechToText(memory, begin, end, cap, table, dec, cr, gain, shift);
                int[] want = modelWrite(memory, begin, end, cap, table, dec, cr, gain, shift);
                if (want == null) {
                    skipped++;
                    continue;
                }
                check(Arrays.equals(got, want), "greedy ids, trial " + trial + " cap " + cap);
                check(got.length <= cap, "cap");
                for (int id : got) {
                    check(id != end, "no end id in the result");
                }
                if (previous != null && previous.length == cap - 1) {
                    check(Arrays.equals(previous, Arrays.copyOf(got, previous.length)), "prefix");
                }
                previous = got;
                words += got.length;
            }
        }
        // 4. The words depend on the sound.
        int d = 6;
        double[][] table = mat(r, 8, d, 1.0);
        TransformerBlock.Weights[] dec = {weights(r, d, 2, 3, 6)};
        EncoderDecoder.Cross[] cr = {cross(r, d)};
        double[] gain = vec(r, d, 1, 0.2);
        double[] shift = vec(r, d, 0, 0.2);
        java.util.Set<String> seen = new java.util.HashSet<>();
        for (int t = 0; t < 30; t++) {
            double[][] memory = mat(r, 5, d, 3.0);
            seen.add(Arrays.toString(SpeechToText.speechToText(memory, 0, 1, 4, table, dec, cr, gain, shift)));
        }
        check(seen.size() >= 2, "different sounds give different words");

        // 5. Page numbers by counting.
        for (long m = 2; m <= 64; m += 2) {
            check(pairs(m / 2) * 4 == pairs(m), "two frames stacked quarter the pairs");
        }
        long encoderPairs = pairs(3000 / 2);
        long crossPairs = 0;
        for (int word = 0; word < 100; word++) {
            crossPairs += 1500;
        }
        check(3000 / 2 == 1500 && encoderPairs == 2250000L && crossPairs == 150000L, "page numbers");

        // 480 cases were tried; a run that could judge fewer than half of them proves little.
        check(480 - skipped >= 240, "too many near ties to judge");
        System.out.println("OK B-speech-to-text checks=" + checks);
        if (args.length > 0) {
            System.out.println("encoder_pairs=" + encoderPairs + " cross_pairs=" + crossPairs + " words=" + words
                    + " skipped=" + skipped + " transcripts=" + seen.size());
        }
    }
}
