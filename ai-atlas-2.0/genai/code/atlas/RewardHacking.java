// V1 · 2026-12-23 15:43 CST
package atlas;

/** Picking by a learned score: the harder the pick, the more the score's errors are what gets picked. */
public class RewardHacking {
    /** The candidate, among the first k, that the fitted score ranks highest. */
    public static int rewardHacking(double[][] features, double[] w, int k) {
        int best = 0;
        for (int a = 1; a < k; a++) {
            if (RewardModel.score(features[a], w) > RewardModel.score(features[best], w)) {
                best = a;
            }
        }
        return best;
    }

    /** k equally good candidates, each scored with an error of +1 or -1: the expected overstatement. */
    public static double overstatement(int k) {
        int[][] noise = new int[k][];
        for (int i = 0; i < k; i++) {
            noise[i] = new int[] {-1, 1};
        }
        return ProxyOverstates.proxyOverstates(new int[k], noise);
    }
}
