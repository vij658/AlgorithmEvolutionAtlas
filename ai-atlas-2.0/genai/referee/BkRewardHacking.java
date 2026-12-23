// V1 · 2026-12-23 16:10 CST
import atlas.RewardHacking;
import atlas.RewardModel;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// Model: the best of k scores, each true value 0 plus an error of +1 or -1, is +1 unless every error
// is -1, so the overrating is 1 - 2 * 2^-k; and a pick made by listing every candidate's score.
// 1. overstatement(k) equals 1 - 2^(1 - k) exactly for k = 1 to 16 (both are exact binary fractions)
//    and rises with every added candidate.
// 2. The page: 0, 0.5, 0.875 and 0.992 for k = 1, 2, 4 and 8.
// 3. rewardHacking picks the first of the highest-scoring candidates, as a full listing does, on 5000
//    seeded cases with integer features and weights (so every score is exact).
// 4. Length as a lever: a score fitted on pairs where the right answer was always one unit longer gives
//    rightness and length the same weight, exactly. Picking among candidates (right, 2), (wrong, 1),
//    (wrong, 2), (wrong, 4), (wrong, 5), (wrong, 6): the first 3 give the right answer, 4 or more a
//    wrong longer one, and from 4 on the learned score of the pick keeps rising while its true
//    quality stays at 0.
public class BkRewardHacking {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-reward-hacking " + what);
            System.exit(1);
        }
        checks++;
    }

    public static void main(String[] args) {
        double last = -1;
        for (int k = 1; k <= 16; k++) {
            double o = RewardHacking.overstatement(k);
            check(o == 1 - Math.pow(2, 1 - k), "overrating of the best of " + k);
            check(o > last, "adding a candidate did not raise the overrating");
            last = o;
        }
        check(RewardHacking.overstatement(1) == 0 && RewardHacking.overstatement(2) == 0.5
                && RewardHacking.overstatement(4) == 0.875 && Math.round(RewardHacking.overstatement(8) * 1000) == 992,
                "0, 0.5, 0.875, 0.992");

        Random r = new Random(12345L);
        for (int trial = 0; trial < 5000; trial++) {
            int n = 1 + r.nextInt(8);
            int width = 1 + r.nextInt(3);
            double[][] f = new double[n][width];
            double[] w = new double[width];
            for (int j = 0; j < width; j++) {
                w[j] = r.nextInt(5) - 2;
            }
            for (double[] row : f) {
                for (int j = 0; j < width; j++) {
                    row[j] = r.nextInt(5) - 2;
                }
            }
            int k = 1 + r.nextInt(n);
            long[] score = new long[k];
            long top = Long.MIN_VALUE;
            for (int a = 0; a < k; a++) {
                for (int j = 0; j < width; j++) {
                    score[a] += (long) (w[j] * f[a][j]);
                }
                top = Math.max(top, score[a]);
            }
            int want = 0;
            while (score[want] != top) {
                want++;
            }
            check(RewardHacking.rewardHacking(f, w, k) == want, "pick against the full listing");
        }

        double[][] judged = new double[10][];
        List<int[]> pairs = new ArrayList<>();
        for (int len = 1; len <= 5; len++) {
            judged[2 * len - 2] = new double[] {1, len + 1};
            judged[2 * len - 1] = new double[] {0, len};
            pairs.add(new int[] {2 * len - 2, 2 * len - 1});
        }
        double[] w = RewardModel.rewardModel(judged, pairs, 500, 0.05);
        check(w[0] == w[1] && w[0] > 0, "rightness and length weighted differently: " + w[0] + " " + w[1]);
        double[][] candidates = {{1, 2}, {0, 1}, {0, 2}, {0, 4}, {0, 5}, {0, 6}};
        double before = Double.NEGATIVE_INFINITY;
        for (int k = 1; k <= candidates.length; k++) {
            int pick = RewardHacking.rewardHacking(candidates, w, k);
            double right = candidates[pick][0];
            double learned = RewardModel.score(candidates[pick], w);
            check(k <= 3 ? right == 1 : right == 0, "pick from the first " + k);
            check(learned >= before, "learned score of the pick fell");
            if (k > 4) {
                check(learned > before, "learned score of the pick stopped rising");
            }
            before = learned;
        }
        System.out.println("OK B-reward-hacking checks=" + checks);
        if (args.length > 0) {
            System.out.println("weights " + w[0] + " " + w[1] + "; best of 8 overrated by " + RewardHacking.overstatement(8));
        }
    }
}
