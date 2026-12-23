// V1 · 2026-12-23 15:55 CST
import atlas.AudioCodecTokens;
import atlas.AudioSpectrogram;
import java.util.Arrays;
import java.util.Random;

// Model: the codec written again here with whole-number data, so every distance and sum is exact: distances
// in long arithmetic by the expanded form |b|^2 - 2 b.z + |z|^2, the encoder and decoder as explicit sums.
// 1. nearest() equals the first row of least distance, ties included.
// 2. audioCodecTokens(): floor(len / hop) chunks, B ids each, equal to the model's residual rule.
// 3. decode() equals D times the sum of the named rows, chunk by chunk.
// 4. With a zero row in every book, each further book never leaves a larger remainder.
// 5. learn() equals a mean-of-choosers step, leaves an unused row alone, and never raises the total squared
//    distance; a broken variant (sum, not mean) does raise it, so the check can fail.
// 6. loss(): zero for the same wave; for a tone on an exact column, a quarter-period shift leaves the
//    spectrogram loss at rounding size while the wave itself is changed by its whole energy.
// 7. Page numbers: 24000 samples in chunks of 320 give 75 chunks; 8 books of 1024 rows give 10 bits an id and
//    6000 bits a second, against 384000; my own two books name (5, 3) as ids 1 and 1 and rebuild it exactly.
// Left out: joint training of E, D and the books, which the class does not include.
public class BkAudioCodecTokens {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-audio-codec-tokens " + what);
            System.exit(1);
        }
        checks++;
    }

    static int first(double[][] book, double[] z) {
        long zz = 0;
        for (double v : z) {
            zz += (long) v * (long) v;
        }
        int best = -1;
        long bestD = Long.MAX_VALUE;
        for (int e = 0; e < book.length; e++) {
            long bb = 0;
            long bz = 0;
            for (int c = 0; c < z.length; c++) {
                bb += (long) book[e][c] * (long) book[e][c];
                bz += (long) book[e][c] * (long) z[c];
            }
            long dist = bb - 2 * bz + zz;
            if (dist < bestD) {
                bestD = dist;
                best = e;
            }
        }
        return best;
    }

    static double[] apply(double[][] w, double[] x) {
        double[] out = new double[w.length];
        for (int i = 0; i < w.length; i++) {
            double s = 0;
            for (int j = 0; j < x.length; j++) {
                s += w[i][j] * x[j];
            }
            out[i] = s;
        }
        return out;
    }

    static double[][] ints(Random r, int a, int b, int span) {
        double[][] m = new double[a][b];
        for (double[] row : m) {
            for (int c = 0; c < b; c++) {
                row[c] = r.nextInt(2 * span + 1) - span;
            }
        }
        return m;
    }

    static double dist2(double[] a, double[] b) {
        double s = 0;
        for (int c = 0; c < a.length; c++) {
            s += (a[c] - b[c]) * (a[c] - b[c]);
        }
        return s;
    }

    static double total(double[][] book, double[][] z) {
        double s = 0;
        for (double[] v : z) {
            s += dist2(v, book[first(book, v)]);
        }
        return s;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        // 1. nearest.
        for (int t = 0; t < 4000; t++) {
            int m = 1 + r.nextInt(4);
            double[][] book = ints(r, 1 + r.nextInt(9), m, 3);
            double[] z = ints(r, 1, m, 4)[0];
            check(AudioCodecTokens.nearest(book, z) == first(book, z), "nearest");
        }
        // 2, 3 and 4. Tokens, decode and the shrinking remainder.
        for (int t = 0; t < 600; t++) {
            int hop = 1 + r.nextInt(4);
            int m = 1 + r.nextInt(3);
            int books = 1 + r.nextInt(3);
            int size = 1 + r.nextInt(6);
            double[] wave = ints(r, 1, hop * r.nextInt(6) + r.nextInt(hop), 5)[0];
            double[][] enc = ints(r, m, hop, 2);
            double[][] dec = ints(r, hop, m, 2);
            double[][][] bk = new double[books][][];
            for (int b = 0; b < books; b++) {
                bk[b] = ints(r, size, m, 6);
                if (t % 2 == 0) {
                    Arrays.fill(bk[b][r.nextInt(size)], 0);
                }
            }
            int[][] ids = AudioCodecTokens.audioCodecTokens(wave, hop, enc, bk);
            check(ids.length == wave.length / hop, "chunk count");
            for (int f = 0; f < ids.length; f++) {
                check(ids[f].length == books, "ids per chunk");
                double[] left = apply(enc, Arrays.copyOfRange(wave, f * hop, f * hop + hop));
                double before = dist2(left, new double[m]);
                for (int b = 0; b < books; b++) {
                    int want = first(bk[b], left);
                    check(ids[f][b] == want, "residual id");
                    for (int c = 0; c < m; c++) {
                        left[c] -= bk[b][want][c];
                    }
                    double after = dist2(left, new double[m]);
                    if (t % 2 == 0) {
                        check(after <= before, "a further book never leaves more");
                    }
                    before = after;
                }
            }
            double[] back = AudioCodecTokens.decode(ids, dec, bk);
            check(back.length == ids.length * hop, "decoded length");
            for (int f = 0; f < ids.length; f++) {
                double[] z = new double[m];
                for (int b = 0; b < books; b++) {
                    for (int c = 0; c < m; c++) {
                        z[c] += bk[b][ids[f][b]][c];
                    }
                }
                double[] want = apply(dec, z);
                for (int i = 0; i < hop; i++) {
                    check(back[f * hop + i] == want[i], "decode");
                }
            }
        }
        // 5. learn: a mean-of-choosers step that never raises the total, and a broken variant that does.
        int brokenRaised = 0;
        for (int t = 0; t < 400; t++) {
            int m = 1 + r.nextInt(3);
            double[][] z = ints(r, 3 + r.nextInt(20), m, 8);
            double[][] book = ints(r, 2 + r.nextInt(5), m, 8);
            double[][] old = new double[book.length][];
            for (int e = 0; e < book.length; e++) {
                old[e] = book[e].clone();
            }
            double[][] sum = new double[book.length][m];
            int[] count = new int[book.length];
            for (double[] v : z) {
                int e = first(old, v);
                count[e]++;
                for (int c = 0; c < m; c++) {
                    sum[e][c] += v[c];
                }
            }
            double before = total(old, z);
            AudioCodecTokens.learn(book, z);
            for (int e = 0; e < book.length; e++) {
                for (int c = 0; c < m; c++) {
                    double want = count[e] == 0 ? old[e][c] : sum[e][c] / count[e];
                    check(book[e][c] == want, "learn row " + e);
                }
            }
            // The total after the step, measured with the nearest rows: a mean is the least-squares centre of
            // its choosers and choosing again can only lower each distance, so it cannot rise. Exact sums of
            // whole numbers divided once: allow 1e-9 relative for that one division per row.
            double after = 0;
            for (double[] v : z) {
                double best = Double.POSITIVE_INFINITY;
                for (double[] row : book) {
                    best = Math.min(best, dist2(v, row));
                }
                after += best;
            }
            check(after <= before * (1 + 1e-9), "learn never raises the total");
            double[][] broken = new double[book.length][m];
            for (int e = 0; e < book.length; e++) {
                for (int c = 0; c < m; c++) {
                    broken[e][c] = count[e] == 0 ? old[e][c] : sum[e][c];
                }
            }
            double brokenAfter = 0;
            for (double[] v : z) {
                double best = Double.POSITIVE_INFINITY;
                for (double[] row : broken) {
                    best = Math.min(best, dist2(v, row));
                }
                brokenAfter += best;
            }
            brokenRaised += brokenAfter > before ? 1 : 0;
        }
        check(brokenRaised > 0, "the sum-not-mean variant raises the total at least once");

        // 6. loss.
        double[] tone = new double[256];
        double[] shifted = new double[256];
        double energy = 0;
        double waveGap = 0;
        for (int i = 0; i < 256; i++) {
            tone[i] = Math.cos(2 * Math.PI * 8 * i / 64.0);
            shifted[i] = Math.cos(2 * Math.PI * 8 * i / 64.0 + Math.PI / 2);
            energy += tone[i] * tone[i];
            waveGap += (tone[i] - shifted[i]) * (tone[i] - shifted[i]);
        }
        check(AudioCodecTokens.loss(tone, tone, 64, 16) == 0, "loss of a wave against itself");
        double[][] s = AudioSpectrogram.audioSpectrogram(tone, 64, 16);
        double[][] s2 = AudioSpectrogram.audioSpectrogram(shifted, 64, 16);
        double mine = 0;
        for (int f = 0; f < s.length; f++) {
            for (int k = 0; k < s[f].length; k++) {
                mine += (s[f][k] - s2[f][k]) * (s[f][k] - s2[f][k]);
            }
        }
        mine /= s.length * s[0].length;
        double shiftLoss = AudioCodecTokens.loss(tone, shifted, 64, 16);
        check(Math.abs(shiftLoss - mine) <= 1e-20 + 1e-12 * mine, "loss is the mean squared spectrogram gap");
        // Column 8 of n = 64 is exact, so the magnitudes do not depend on the phase (see BkAudioSpectrogram):
        // each magnitude near n/4 = 16 is off by at most about 8 * 64 * 64 * eps, so its square gap is below
        // 1e-20. The two waves differ by their whole energy: the quarter shift turns cos into -sin.
        check(shiftLoss <= 1e-20, "a quarter-period shift is nearly silent to the loss");
        check(Math.abs(waveGap - 2 * energy) <= 1e-9 * energy, "the wave changes by twice its energy");

        // 7. Page numbers and the small example.
        int chunks = 0;
        for (int at = 0; at + 320 <= 24000; at += 320) {
            chunks++;
        }
        int bits = 0;
        while ((1 << bits) < 1024) {
            bits++;
        }
        double[][] enc = ints(r, 2, 320, 1);
        double[][][] eight = new double[8][][];
        for (int b = 0; b < 8; b++) {
            eight[b] = ints(r, 1024, 2, 20);
        }
        int[][] second = AudioCodecTokens.audioCodecTokens(new double[24000], 320, enc, eight);
        check(chunks == 75 && second.length == 75 && second[0].length == 8 && bits == 10, "75 chunks, 10 bits");
        check(chunks * 8 * bits == 6000 && 24000 * 16 == 384000, "6000 against 384000 bits a second");
        double[][] identity = {{1, 0}, {0, 1}};
        double[][][] two = {{{0, 0}, {4, 4}}, {{0, 0}, {1, -1}}};
        int[][] named = AudioCodecTokens.audioCodecTokens(new double[] {5, 3}, 2, identity, two);
        double[] rebuilt = AudioCodecTokens.decode(named, identity, two);
        check(named[0][0] == 1 && named[0][1] == 1 && rebuilt[0] == 5 && rebuilt[1] == 3, "(5, 3) rebuilt");

        System.out.println("OK B-audio-codec-tokens checks=" + checks);
        if (args.length > 0) {
            System.out.println("chunks=" + chunks + " bits=" + bits + " shift_loss=" + shiftLoss + " wave_gap="
                    + waveGap + " broken_raised=" + brokenRaised);
        }
    }
}
