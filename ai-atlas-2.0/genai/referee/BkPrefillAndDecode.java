// V1 · 2026-12-23 15:36 CST
import atlas.DecoderLanguageModel;
import atlas.PrefillAndDecode;
import atlas.TransformerBlock;
import java.util.Arrays;
import java.util.Random;

// Model: a pass is counted, not computed: each weight is fetched once and does two operations for every token;
// the clock is the slower of the two counts. A written answer is re-read by one pass over prompt plus answer.
// 1. passFloor equals the counted time, P and n to 30. 2. balanceTokens is the first n where arithmetic is as slow.
// 3. prefill(prompt up to i) is row i of one pass over the whole prompt, bit for bit.
// 4. Every written token is the likeliest one of the single later pass; changing one changes what follows.
// 5. Page numbers: 0.14 s, 0.014 s, 100 tokens. Left out: cache traffic and the growth of attention with length.
public class BkPrefillAndDecode {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-prefill-and-decode " + what);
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

    public static void main(String[] args) {
        for (int p = 1; p <= 30; p++) {
            for (int n = 1; n <= 30; n++) {
                for (int b = 1; b <= 4; b++) {
                    long ops = 0, bytes = 0;
                    for (int weight = 0; weight < p; weight++) {
                        bytes += b;
                        for (int token = 0; token < n; token++) {
                            ops += 2;
                        }
                    }
                    for (int rate = 1; rate <= 5; rate++) {
                        for (int band = 1; band <= 5; band++) {
                            double want = ops * (long) band > bytes * (long) rate ? (double) ops / rate
                                    : (double) bytes / band;
                            double got = PrefillAndDecode.passFloor(n, p, b, rate, band);
                            check(Math.abs(got - want) <= 1e-12 * want, "floor " + p + " " + n);
                        }
                    }
                }
            }
        }
        for (int b = 1; b <= 4; b++) {
            for (int rate = 1; rate <= 40; rate++) {
                for (int band = 1; band <= 5; band++) {
                    long first = 1;
                    while (2L * first * band < (long) b * rate) {
                        first++;
                    }
                    double n = PrefillAndDecode.balanceTokens(b, rate, band);
                    check(first == Math.max(1, (long) Math.ceil(n - 1e-9)), "balance " + b + " " + rate + " " + band);
                }
            }
        }
        Random r = new Random(12345L);
        int changed = 0;
        for (int trial = 0; trial < 200; trial++) {
            int d = 4, vocabulary = 5, n = 1 + r.nextInt(6), m = 1 + r.nextInt(6);
            double[][] table = mat(r, vocabulary, d);
            TransformerBlock.Weights[] blocks = {weights(r, d), weights(r, d)};
            double[] gain = mat(r, 1, d)[0], shift = mat(r, 1, d)[0];
            int[] prompt = new int[n];
            for (int i = 0; i < n; i++) {
                prompt[i] = r.nextInt(vocabulary);
            }
            double[][] rows = DecoderLanguageModel.decoderLanguageModel(prompt, table, blocks, gain, shift);
            for (int i = 0; i < n; i++) {
                double[] one = PrefillAndDecode.prefill(Arrays.copyOf(prompt, i + 1), table, blocks, gain, shift);
                check(Arrays.equals(one, rows[i]), "parallel row " + i);
            }
            int[] out = PrefillAndDecode.prefillAndDecode(prompt, m, table, blocks, gain, shift);
            check(out.length == m, "length");
            int[] all = Arrays.copyOf(prompt, n + m);
            System.arraycopy(out, 0, all, n, m);
            double[][] whole = DecoderLanguageModel.decoderLanguageModel(all, table, blocks, gain, shift);
            for (int i = 0; i < m; i++) {
                int best = 0;
                for (int t = 1; t < vocabulary; t++) {
                    best = whole[n - 1 + i][t] > whole[n - 1 + i][best] ? t : best;
                }
                check(best == out[i], "written token " + i);
            }
            if (m > 1) {
                int[] other = all.clone();
                other[n] = (other[n] + 1) % vocabulary;
                double[][] next = DecoderLanguageModel.decoderLanguageModel(other, table, blocks, gain, shift);
                changed += Arrays.equals(next[n], whole[n]) ? 0 : 1;
                check(!Arrays.equals(next[n], whole[n]), "token 2 ignores token 1");
            }
        }
        check(changed > 100, "series cases " + changed);
        double read = PrefillAndDecode.passFloor(1000, 7_000_000_000L, 2, 1e14, 1e12);
        double write = PrefillAndDecode.passFloor(1, 7_000_000_000L, 2, 1e14, 1e12);
        double meet = PrefillAndDecode.balanceTokens(2, 1e14, 1e12);
        check(Math.abs(read - 0.14) < 1e-12 && Math.abs(write - 0.014) < 1e-12 && meet == 100, "page");
        System.out.println("OK B-prefill-and-decode checks=" + checks);
        if (args.length > 0) {
            System.out.println(read + " " + write + " " + meet);
        }
    }
}
