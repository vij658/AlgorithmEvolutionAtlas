// V1 · 2026-12-23 15:18 CST
import atlas.TopKSampling;

// Model: p is integer weights over their sum. Token t is kept if fewer than k tokens rank ahead of it (larger, or
// equal and earlier). After T = 1/e the kept chances are weight^e; the draw is counted in integer slots of [0,1).
// 1. Every weight vector of length 1 to 5 over 0..3 (not all 0), k = 1..5, T = 1, 1/2: every slot gives the
//    model's token, so q_t = p_t / kept mass, and the cut is the same before or after the temperature.
// 2. k = 1 is greedy at any T; k at least the number of nonzero tokens cuts nothing. k = 0 is refused.
// 3. Page numbers: tail chance 0.1 with all 13 tokens, 1 - 0.9^20 = 0.878, and 0 with k = 3.
public class BkTopKSampling {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-top-k-sampling " + what);
            System.exit(1);
        }
        checks++;
    }

    public static void main(String[] args) {
        for (int len = 1; len <= 5; len++) {
            for (int code = 1; code < (1 << (2 * len)); code++) {
                int[] w = new int[len];
                int sum = 0;
                int nonzero = 0;
                for (int i = 0; i < len; i++) {
                    w[i] = (code >> (2 * i)) & 3;
                    sum += w[i];
                    nonzero += w[i] > 0 ? 1 : 0;
                }
                double[] p = new double[len];
                int top = 0;
                for (int i = 0; i < len; i++) {
                    p[i] = (double) w[i] / sum;
                    top = w[i] > w[top] ? i : top;
                }
                for (int k = 1; k <= 5; k++) {
                    for (int e = 1; e <= 2; e++) {
                        long[] q = new long[len];
                        long total = 0;
                        for (int t = 0; t < len; t++) {
                            int ahead = 0;
                            for (int o = 0; o < len; o++) {
                                ahead += w[o] > w[t] || (w[o] == w[t] && o < t) ? 1 : 0;
                            }
                            q[t] = ahead < k || k >= nonzero ? (e == 1 ? w[t] : (long) w[t] * w[t]) : 0;
                            total += q[t];
                        }
                        int i = 0;
                        long upTo = q[0];
                        for (long j = 0; j < total; j++) {
                            while (j >= upTo) {
                                upTo += q[++i];
                            }
                            int got = TopKSampling.topKSampling(p, k, 1.0 / e, (j + 0.5) / total);
                            check(got == i && (k > 1 || got == top), "slot " + code + " k " + k + " e " + e);
                        }
                    }
                }
                for (double t : new double[] {0, 0.1, 1, 50}) {
                    check(TopKSampling.topKSampling(p, 1, t, 0.999) == top, "k=1 " + code);
                }
            }
        }
        boolean refused = false;
        try {
            TopKSampling.keep(new double[] {1}, 0);
        } catch (IllegalArgumentException x) {
            refused = true;
        }
        check(refused, "k=0");
        double[] page = {0.5, 0.3, 0.1, .01, .01, .01, .01, .01, .01, .01, .01, .01, .01};
        int all = 0;
        int three = 0;
        for (int j = 0; j < 100; j++) {
            all += TopKSampling.topKSampling(page, 13, 1, (j + 0.5) / 100) >= 3 ? 1 : 0;
            three += TopKSampling.topKSampling(page, 3, 1, (j + 0.5) / 100) >= 3 ? 1 : 0;
        }
        double twenty = 1 - Math.pow(1 - all / 100.0, 20);
        check(all == 10 && three == 0 && Math.round(twenty * 1000) == 878, "page " + all + " " + three);
        System.out.println("OK B-top-k-sampling checks=" + checks);
        if (args.length > 0) {
            System.out.println("tail slots " + all + "/100, k=3 " + three + ", in 20 draws " + twenty);
        }
    }
}
