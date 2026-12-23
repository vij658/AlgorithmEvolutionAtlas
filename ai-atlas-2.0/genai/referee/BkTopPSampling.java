// V1 · 2026-12-23 15:19 CST
import atlas.TopPSampling;

// Model: p is integer weights over S. The size is the fewest members of any subset (all subsets tried) whose
// weight reaches mass = a/20, compared in integers: 20*weight >= a*S. No sorting.
// 1. Every weight vector of length 1 to 5 over 0..4 (not all 0), a = 1..20: the class gives that size.
// 2. Draws: every slot gives the token of a draw among the k heaviest (equal ones earlier first).
// 3. Mass near 0 is one token; 0 or above 1 is refused. Page numbers: 18 of twenty, 1, 2 and 3 at T = 2, 0.737.
// 4. True behaviour noted: the rounding allowance 1e-12 lets mass 1 cut a token whose probability is below it.
public class BkTopPSampling {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-top-p-sampling " + what);
            System.exit(1);
        }
        checks++;
    }

    public static void main(String[] args) {
        for (int len = 1; len <= 5; len++) {
            for (int code = 1; code < Math.pow(5, len); code++) {
                int[] w = new int[len];
                int sum = 0;
                int c = code;
                for (int i = 0; i < len; i++, c /= 5) {
                    w[i] = c % 5;
                    sum += w[i];
                }
                double[] p = new double[len];
                for (int i = 0; i < len; i++) {
                    p[i] = (double) w[i] / sum;
                }
                for (int a = 1; a <= 20; a++) {
                    int fewest = len;
                    for (int set = 1; set < (1 << len); set++) {
                        int weight = 0;
                        for (int i = 0; i < len; i++) {
                            weight += (set >> i & 1) * w[i];
                        }
                        if (20 * weight >= a * sum) {
                            fewest = Math.min(fewest, Integer.bitCount(set));
                        }
                    }
                    check(TopPSampling.size(p, a / 20.0) == fewest, "size " + code + " a " + a);
                    if (a % 5 != 0) {
                        continue;
                    }
                    int[] q = new int[len];
                    int total = 0;
                    for (int t = 0; t < len; t++) {
                        int ahead = 0;
                        for (int o = 0; o < len; o++) {
                            ahead += w[o] > w[t] || (w[o] == w[t] && o < t) ? 1 : 0;
                        }
                        q[t] = ahead < fewest ? w[t] : 0;
                        total += q[t];
                    }
                    int i = 0;
                    int upTo = q[0];
                    for (int j = 0; j < total; j++) {
                        while (j >= upTo) {
                            upTo += q[++i];
                        }
                        check(TopPSampling.topPSampling(p, a / 20.0, (j + 0.5) / total) == i, "draw " + code);
                    }
                }
            }
        }
        for (double m : new double[] {0, -0.1, 1.01, Double.NaN}) {
            boolean refused = false;
            try {
                TopPSampling.size(new double[] {1}, m);
            } catch (IllegalArgumentException x) {
                refused = true;
            }
            check(refused, "mass " + m);
        }
        double[] page = {0.5, 0.3, 0.2};
        check(TopPSampling.size(page, 1e-15) == 1, "mass near 0");
        double[] flat = new double[20];
        java.util.Arrays.fill(flat, 0.05);
        check(TopPSampling.size(flat, 0.9) == 18, "18 of twenty");
        check(TopPSampling.size(new double[] {0.95, 0.03, 0.02}, 0.9) == 1, "one token");
        double sum = 0;
        double[] warm = new double[3];
        for (int i = 0; i < 3; i++) {
            warm[i] = Math.sqrt(page[i]);
            sum += warm[i];
        }
        for (int i = 0; i < 3; i++) {
            warm[i] /= sum;
        }
        check(Math.round((warm[0] + warm[1]) * 1000) == 737, "0.737");
        check(TopPSampling.size(page, 0.8) == 2 && TopPSampling.size(warm, 0.8) == 3, "2 then 3");
        check(TopPSampling.size(new double[] {1 - 1e-13, 1e-13}, 1.0) == 1, "rounding allowance");
        System.out.println("OK B-top-p-sampling checks=" + checks);
        if (args.length > 0) {
            System.out.println("top two at T=2 " + (warm[0] + warm[1]));
        }
    }
}
