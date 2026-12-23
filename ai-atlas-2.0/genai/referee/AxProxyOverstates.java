// V1 · 2026-12-23 14:38 CST
// Model: every case of small worlds, all sums in whole numbers.
// 1. Independent noise, 1 to 4 candidates, true values in -1..1, five zero-mean noise sets: the class
//    agrees with a second model (the law of the maximum as a product of cumulative counts), the gap is
//    never below 0, and one more candidate no better than the best never shrinks it.
// 2. Shared (dependent) noise: 2 candidates, 3 equally likely worlds, every noise column in -2..2 that adds
//    to zero, values in -2..2: the best score on average is at least each true value, and the winner's
//    score minus the winner's own truth is at least that gap.
// 3. Broken variants. Noise with mean -1 gives a gap of -1. A third candidate that is truly far better
//    shrinks the gap, so "more candidates always widen it" is false.
// 4. Two-point noise with all values equal: gap = 1 - 2^(1-n). Noise that does not add to zero is refused.
import atlas.ProxyOverstates;

public class AxProxyOverstates {
    static int checks = 0;
    static final int[][] LAWS = {{0}, {-1, 1}, {-2, 2}, {-1, -1, 2}, {-2, 1, 1}};

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL A-proxy-overstates " + what);
            System.exit(1);
        }
        checks++;
    }

    /** {numerator, denominator} of E[max] - best truth, from P(max <= t) = product of P(score_i <= t). */
    static long[] exact(int[] v, int[][] e) {
        long den = 1;
        long best = v[0];
        for (int i = 0; i < v.length; i++) {
            den *= e[i].length;
            best = Math.max(best, v[i]);
        }
        long sum = 0, below = 0;
        for (int t = -10; t <= 10; t++) {
            long atMost = 1;
            for (int i = 0; i < v.length; i++) {
                int count = 0;
                for (int x : e[i]) {
                    if (v[i] + x <= t) {
                        count++;
                    }
                }
                atMost *= count;
            }
            sum += t * (atMost - below);
            below = atMost;
        }
        check(below == den, "range of scores too small");
        return new long[] {sum - best * den, den};
    }

    static void grow(int[] v, int[][] e) {
        long[] g = exact(v, e);
        check(Math.abs(ProxyOverstates.proxyOverstates(v, e) - (double) g[0] / g[1]) < 1e-12, "models differ");
        check(g[0] >= 0, "gap below zero");
        if (v.length == 4) {
            return;
        }
        int best = v[0];
        for (int x : v) {
            best = Math.max(best, x);
        }
        for (int nv = -1; nv <= best; nv++) {
            for (int[] law : LAWS) {
                int[] v2 = java.util.Arrays.copyOf(v, v.length + 1);
                int[][] e2 = java.util.Arrays.copyOf(e, e.length + 1);
                v2[v.length] = nv;
                e2[e.length] = law;
                long[] h = exact(v2, e2);
                check(h[0] * g[1] >= g[0] * h[1], "a no-better candidate shrank the gap");
                if (v2.length < 4) {
                    grow(v2, e2);
                }
            }
        }
    }

    static void shared() {
        int[][] cols = new int[25][];
        int n = 0;
        for (int a = -2; a <= 2; a++) {
            for (int b = -2; b <= 2; b++) {
                int c = -a - b;
                if (c >= -2 && c <= 2) {
                    cols[n++] = new int[] {a, b, c};
                }
            }
        }
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                for (int v0 = -2; v0 <= 2; v0++) {
                    for (int v1 = -2; v1 <= 2; v1++) {
                        int maxSum = 0, winnerFlattery = 0;
                        for (int w = 0; w < 3; w++) {
                            int s0 = v0 + cols[i][w], s1 = v1 + cols[j][w];
                            maxSum += Math.max(s0, s1);
                            winnerFlattery += s0 >= s1 ? s0 - v0 : s1 - v1;
                        }
                        int gap = maxSum - 3 * Math.max(v0, v1);
                        check(gap >= 0, "shared noise: gap below zero");
                        check(winnerFlattery >= gap, "winner's flattery below the gap");
                    }
                }
            }
        }
    }

    public static void main(String[] args) {
        for (int v = -1; v <= 1; v++) {
            for (int[] law : LAWS) {
                grow(new int[] {v}, new int[][] {law});
            }
        }
        shared();
        long[] biased = exact(new int[] {0}, new int[][] {{-2, 0}});
        check(biased[0] == -biased[1], "biased noise should break the bound");
        int[] coin = {-2, 2};
        double two = ProxyOverstates.proxyOverstates(new int[] {0, 0}, new int[][] {coin, coin});
        double three = ProxyOverstates.proxyOverstates(new int[] {0, 0, 10}, new int[][] {coin, coin, {0}});
        check(two == 1.0 && three == 0.0, "a far better candidate should close the gap");
        int[] unit = {-1, 1};
        double[] want = {0, 0.5, 0.75, 0.875};
        for (int n = 1; n <= 4; n++) {
            int[][] e = new int[n][];
            java.util.Arrays.fill(e, unit);
            check(ProxyOverstates.proxyOverstates(new int[n], e) == want[n - 1], "worked case n=" + n);
        }
        boolean refused = false;
        try {
            ProxyOverstates.proxyOverstates(new int[] {0}, new int[][] {{-2, 0}});
        } catch (IllegalArgumentException x) {
            refused = true;
        }
        check(refused, "biased noise accepted");
        System.out.println("OK A-proxy-overstates checks=" + checks);
        if (args.length > 0) {
            System.out.println("n=1..4 gaps 0 0.5 0.75 0.875; far-better candidate: " + two + " -> " + three);
        }
    }
}
