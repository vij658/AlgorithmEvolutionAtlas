// V1 · 2026-12-23 15:56 CST
import atlas.AudioCodecTokens;
import atlas.TextToSpeech;
import atlas.TransformerBlock;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.function.Function;

// Model: the writing loop written again here from the Rule, run against scripted models whose next-token
// scores come from a seeded random draw keyed on the ids so far; and a decoder language model written here with
// its own matrix product, layer norm, positions, masked attention and feed-forward block.
// 1. token(): the B books' ranges follow the text ids, one id each, with no gap and no overlap.
// 2. write(): the frames equal the model loop's; every call sees the text followed by the ids written so far;
//    calls = frames x B, plus one when stop ends it; stop is taken only between frames; cap is respected.
// 3. model(): the distribution equals the second decoder language model within a derived tolerance.
// 4. textToSpeech() equals decode(write()); the page example writes two frames, stops and gives four samples.
// 5. Page numbers: 24000 / 320 = 75 frames a second, 8 books, 10 seconds: 6000 ids and 6000 calls.
// Left out: whether a trained model's sound is speech, or whose voice it is.
public class BkTextToSpeech {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-text-to-speech " + what);
            System.exit(1);
        }
        checks++;
    }

    // A scripted model: scores drawn from a generator seeded by the ids so far, and every call recorded.
    static Function<int[], double[]> scripted(int vocab, long salt, double stopBias, int stop, List<int[]> calls) {
        return ids -> {
            calls.add(ids.clone());
            Random g = new Random(salt * 1_000_003L + Arrays.hashCode(ids));
            double[] p = new double[vocab];
            for (int v = 0; v < vocab; v++) {
                p[v] = g.nextInt(1000);
            }
            p[stop] += stopBias;
            return p;
        };
    }

    // The loop, from the Rule: book b picks the likeliest row of its own range; stop, only before book 0.
    static int[][] loop(Function<int[], double[]> model, int[] text, int textSize, int books, int size, int stop,
            int cap) {
        List<int[]> frames = new ArrayList<>();
        int[] ids = text.clone();
        while (frames.size() < cap) {
            int[] frame = new int[books];
            for (int b = 0; b < books; b++) {
                double[] p = model.apply(ids);
                int lo = textSize + b * size;
                int best = 0;
                for (int e = 1; e < size; e++) {
                    if (p[lo + e] > p[lo + best]) {
                        best = e;
                    }
                }
                if (b == 0 && p[stop] > p[lo + best]) {
                    return frames.toArray(new int[0][]);
                }
                frame[b] = best;
                ids = Arrays.copyOf(ids, ids.length + 1);
                ids[ids.length - 1] = lo + best;
            }
            frames.add(frame);
        }
        return frames.toArray(new int[0][]);
    }

    // ---- a decoder language model written here ----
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

    static double[] lm(int[] ids, double[][] table, TransformerBlock.Weights[] blocks, double[] gain,
            double[] shift) {
        int d = table[0].length;
        double[][] h = new double[ids.length][d];
        for (int i = 0; i < ids.length; i++) {
            for (int c = 0; c < d; c++) {
                double angle = i / Math.pow(10000.0, (double) (c - c % 2) / d);
                h[i][c] = table[ids[i]][c] + (c % 2 == 0 ? Math.sin(angle) : Math.cos(angle));
            }
        }
        for (TransformerBlock.Weights w : blocks) {
            h = block(h, w);
        }
        return softmax(lin(new double[][] {norm(h, gain, shift)[ids.length - 1]}, table)[0]);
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
        // 1. token ranges.
        for (int textSize = 0; textSize <= 5; textSize++) {
            for (int size = 1; size <= 5; size++) {
                for (int books = 1; books <= 4; books++) {
                    boolean[] used = new boolean[textSize + books * size];
                    for (int b = 0; b < books; b++) {
                        for (int e = 0; e < size; e++) {
                            int id = TextToSpeech.token(textSize, size, b, e);
                            check(id >= textSize && id < used.length && !used[id], "ranges");
                            used[id] = true;
                        }
                    }
                }
            }
        }
        // 2. write against the loop with scripted models.
        int stopped = 0;
        int capped = 0;
        for (int t = 0; t < 1500; t++) {
            int textSize = 1 + r.nextInt(5);
            int books = 1 + r.nextInt(3);
            int size = 1 + r.nextInt(5);
            int stop = textSize + books * size;
            int vocab = stop + 1;
            int cap = r.nextInt(7);
            int[] text = new int[1 + r.nextInt(4)];
            for (int i = 0; i < text.length; i++) {
                text[i] = r.nextInt(textSize);
            }
            double bias = r.nextInt(3) * 150.0;
            List<int[]> calls = new ArrayList<>();
            int[][] got = TextToSpeech.write(scripted(vocab, t, bias, stop, calls), text, textSize, books, size,
                    stop, cap);
            int[][] want = loop(scripted(vocab, t, bias, stop, new ArrayList<>()), text, textSize, books, size,
                    stop, cap);
            check(Arrays.deepEquals(got, want), "frames, case " + t);
            check(got.length <= cap, "cap");
            boolean ended = got.length < cap;
            stopped += ended ? 1 : 0;
            capped += ended ? 0 : 1;
            check(calls.size() == got.length * books + (ended ? 1 : 0), "calls = frames x books (+1 at stop)");
            for (int c = 0; c < calls.size(); c++) {
                int[] in = calls.get(c);
                check(in.length == text.length + c, "each call one id longer");
                check(Arrays.equals(Arrays.copyOf(in, text.length), text), "text first");
                for (int j = text.length; j < in.length; j++) {
                    int k = j - text.length;
                    int b = k % books;
                    check(in[j] == TextToSpeech.token(textSize, size, b, got[k / books][b]), "ids so far");
                }
            }
        }
        check(stopped > 0 && capped > 0, "both endings were met");
        // Stop is taken only between frames: a model that favours stop only after book 0 never stops.
        int textSize = 2;
        int books = 3;
        int size = 2;
        int stop = textSize + books * size;
        Function<int[], double[]> lateStop = ids -> {
            double[] p = new double[stop + 1];
            int written = ids.length - 1;
            p[stop] = written % books == 0 ? 0 : 9;
            p[TextToSpeech.token(textSize, size, written % books, 1)] = 5;
            return p;
        };
        int[][] full = TextToSpeech.write(lateStop, new int[] {0}, textSize, books, size, stop, 4);
        check(full.length == 4, "stop ignored inside a frame");
        // 3. model() against the second decoder language model.
        for (int t = 0; t < 40; t++) {
            int d = 4 + 2 * r.nextInt(2);
            int vocab = 5 + r.nextInt(6);
            double[][] table = mat(r, vocab, d, 1.0);
            TransformerBlock.Weights[] blocks = {weights(r, d), weights(r, d)};
            double[] gain = vec(r, d, 1, 0.2);
            double[] shift = vec(r, d, 0, 0.2);
            Function<int[], double[]> m = TextToSpeech.model(table, blocks, gain, shift);
            for (int len = 1; len <= 6; len++) {
                int[] ids = new int[len];
                for (int i = 0; i < len; i++) {
                    ids[i] = r.nextInt(vocab);
                }
                double[] a = m.apply(ids);
                double[] b = lm(ids, table, blocks, gain, shift);
                // Probabilities are in [0, 1] and come from a few hundred roundings through two layer norms;
                // two orders of summation differ by far less than 1e-9 (derived as in BkSpeechToText).
                double worst = 0;
                for (int v = 0; v < vocab; v++) {
                    worst = Math.max(worst, Math.abs(a[v] - b[v]));
                }
                check(a.length == vocab && worst <= 1e-9, "model distribution");
            }
        }
        // 4. textToSpeech and the page example: two frames, then stop, four samples.
        int[] script = {TextToSpeech.token(3, 2, 0, 1), TextToSpeech.token(3, 2, 0, 0), 5};
        Function<int[], double[]> twoFrames = ids -> {
            double[] p = new double[6];
            p[script[ids.length - 2]] = 1;
            return p;
        };
        double[][] dec = {{1, 2}, {-1, 3}};
        double[][][] book = {{{1, 0}, {0, 2}}};
        double[] sound = TextToSpeech.textToSpeech(twoFrames, new int[] {0, 2}, 3, 5, 10, dec, book);
        int[][] frames = TextToSpeech.write(twoFrames, new int[] {0, 2}, 3, 1, 2, 5, 10);
        double[] want = AudioCodecTokens.decode(frames, dec, book);
        check(frames.length == 2 && frames[0][0] == 1 && frames[1][0] == 0, "two frames then stop");
        // Frame 0 is row (0, 2): dec gives (4, 6); frame 1 is row (1, 0): (1, -1).
        check(sound.length == 4 && sound[0] == 4 && sound[1] == 6 && sound[2] == 1 && sound[3] == -1,
                "four samples");
        check(Arrays.equals(sound, want), "textToSpeech is decode of write");
        // 5. Page numbers.
        int perSecond = 0;
        for (int at = 0; at + 320 <= 24000; at += 320) {
            perSecond++;
        }
        int ids = perSecond * 8 * 10;
        check(perSecond == 75 && ids == 6000, "6000 ids for ten seconds");
        List<int[]> calls = new ArrayList<>();
        Function<int[], double[]> never = scripted(3 + 8 * 2 + 1, 7, -1e9, 3 + 8 * 2, calls);
        int[][] tenSeconds = TextToSpeech.write(never, new int[] {0}, 3, 8, 2, 3 + 8 * 2, 750);
        check(tenSeconds.length == 750 && calls.size() == 6000, "6000 calls without a stop");

        System.out.println("OK B-text-to-speech checks=" + checks);
        if (args.length > 0) {
            System.out.println("ids=" + ids + " calls=" + calls.size() + " stopped=" + stopped + " capped="
                    + capped);
        }
    }
}
