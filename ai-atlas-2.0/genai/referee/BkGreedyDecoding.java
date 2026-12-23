// V1 · 2026-12-23 15:16 CST
import atlas.GreedyDecoding;
import java.util.Arrays;
import java.util.function.Function;

// Model: chances are integer weights; the pick is the first position holding the maximum of the weights.
// 1. Every weight vector of length 1 to 5 with entries 0 to 3: the class picks that position (lowest id on a tie).
// 2. Every 3-token table over weights {1,2,3}, each row a context of one token: the text is the walked table.
// 3. Those texts, fixed context of one token: once a token returns, the cycle repeats for ever.
// 4. Page numbers: from A greedy writes B A B A; product 0.1764.
// 5. Greedy need not give the likeliest text: a case found by trying all texts of 2 tokens.
public class BkGreedyDecoding {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-greedy-decoding " + what);
            System.exit(1);
        }
        checks++;
    }

    static int first(int[] w) {
        int top = Arrays.stream(w).max().getAsInt();
        int i = 0;
        while (w[i] != top) {
            i++;
        }
        return i;
    }

    public static void main(String[] args) {
        for (int len = 1; len <= 5; len++) {
            for (int code = 0; code < (1 << (2 * len)); code++) {
                int[] w = new int[len];
                double[] p = new double[len];
                for (int i = 0; i < len; i++) {
                    w[i] = (code >> (2 * i)) & 3;
                    p[i] = w[i] / 16.0;
                }
                check(GreedyDecoding.greedyDecoding(p) == first(w), "pick " + Arrays.toString(w));
            }
        }
        for (int code = 0; code < 19683; code++) {
            int[][] w = new int[3][3];
            double[][] p = new double[3][3];
            int c = code;
            for (int a = 0; a < 9; a++, c /= 3) {
                w[a / 3][a % 3] = 1 + c % 3;
            }
            for (int a = 0; a < 3; a++) {
                int sum = w[a][0] + w[a][1] + w[a][2];
                for (int b = 0; b < 3; b++) {
                    p[a][b] = (double) w[a][b] / sum;
                }
            }
            Function<int[], double[]> model = s -> p[s[s.length - 1]];
            int[] got = GreedyDecoding.generate(model, new int[] {0}, 9);
            int at = 0;
            boolean same = got.length == 10 && got[0] == 0;
            for (int i = 1; i < 10; i++) {
                at = first(w[at]);
                same &= got[i] == at;
            }
            check(same, "text of table " + code);
            // 3 tokens: some token among the first 4 returns; from then on the text is periodic
            int from = -1;
            int period = 0;
            for (int j = 1; j < 4 && from < 0; j++) {
                for (int i = 0; i < j; i++) {
                    if (got[i] == got[j]) {
                        from = i;
                        period = j - i;
                        break;
                    }
                }
            }
            boolean cycles = from >= 0;
            for (int i = from; cycles && i + period < 10; i++) {
                cycles = got[i] == got[i + period];
            }
            check(cycles, "cycle of table " + code);
        }
        double[][] page = {{0.4, 0.6}, {0.7, 0.3}};
        int[] text = GreedyDecoding.generate(s -> page[s[s.length - 1]], new int[] {0}, 4);
        check(Arrays.equals(text, new int[] {0, 1, 0, 1, 0}), "B A B A");
        double product = 1;
        for (int i = 1; i < text.length; i++) {
            product *= page[text[i - 1]][text[i]];
        }
        check(Math.abs(product - 0.1764) < 1e-12, "product " + product);
        double[] start = {0.6, 0.4};
        double[][] next = {{0.55, 0.45}, {0.9, 0.1}};
        Function<int[], double[]> two = s -> s.length == 0 ? start : next[s[s.length - 1]];
        int[] g = GreedyDecoding.generate(two, new int[0], 2);
        double best = 0;
        for (int a = 0; a < 2; a++) {
            for (int b = 0; b < 2; b++) {
                best = Math.max(best, start[a] * next[a][b]);
            }
        }
        check(start[g[0]] * next[g[0]][g[1]] < best - 0.02, "greedy misses the best text");
        System.out.println("OK B-greedy-decoding checks=" + checks);
        if (args.length > 0) {
            System.out.println("text " + Arrays.toString(text) + " product " + product);
        }
    }
}
