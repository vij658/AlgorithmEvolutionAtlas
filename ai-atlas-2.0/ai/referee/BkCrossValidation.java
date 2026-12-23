// V2 · 2026-12-23 15:42 CST
import atlas.CrossValidation;
import atlas.TrainValTest;
import java.util.Random;

/**
 * Referee for B-cross-validation. The second models: the folds rebuilt by hand from the seeded
 * shuffle, a hand-written leave-one-out loop, and, for the model that answers the training mean,
 * the closed form of its leave-one-out error, (n / (n - 1))^2 times its training error, which
 * needs no refitting at all. Every bound was derived before the first run.
 *  1. the folds are cuts of the seeded shuffle, sizes within one of each other, together every row
 *     once; k under 2 or over n is refused;
 *  2. each turn's training rows and held-out rows share nothing and together are every row; the
 *     score is called k times; every row is held out exactly once;
 *  3. with k = n and the mean model, the class's CV equals the closed form within 16 (n + 4) u
 *     times it (a sum of n squared misses of a sum of n terms);
 *  4. the worked numbers: training error 2.5; leaving out the 2 costs 64 / 9 = 7.11, the 3
 *     16 / 9 = 1.78; the average is 40 / 9 = 4.44 (within 8 u of the rationals);
 *  5. 100 rows in 5 folds train on 80 each, and 10 settings take 50 fits (calls counted);
 *  6. the Logic's caution: with k of 3 or more any two training sets share rows, so the k scores
 *     are not independent; and the Breaks-when: with rows in pairs that share a group id, a random
 *     cut of 40 rows into 5 folds puts some pair into two folds (a scan of the group ids finds it).
 */
public class BkCrossValidation {
    static final double U = 0x1p-53;
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-cross-validation " + why);
            System.exit(1);
        }
    }

    static double meanOf(double[] y, int[] rows) {
        double s = 0;
        for (int i : rows) s += y[i];
        return s / rows.length;
    }

    static double meanModelScore(double[] y, int[] train, int[] held) {
        double c = meanOf(y, train), s = 0;
        for (int i : held) s += (y[i] - c) * (y[i] - c);
        return s / held.length;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);

        // 1 and 2. the folds and the turns
        for (int trial = 0; trial < 3000; trial++) {
            int n = 2 + r.nextInt(60), k = 2 + r.nextInt(n - 1);
            long seed = r.nextLong();
            int[][] folds = CrossValidation.folds(n, k, seed);
            int[] order = TrainValTest.shuffled(n, seed);
            need(folds.length == k, "the fold count is not k");
            int at = 0, small = n / k;
            for (int[] f : folds) {
                need(f.length == small || f.length == small + 1, "fold sizes differ by more than one");
                for (int row : f) need(row == order[at++], "a fold is not a cut of the seeded shuffle");
            }
            need(at == n, "the folds do not hold every row");
            int[] heldCount = new int[n];
            int[] calls = {0};
            CrossValidation.crossValidation(n, k, seed, (train, held) -> {
                calls[0]++;
                boolean[] in = new boolean[n];
                for (int row : train) in[row] = true;
                for (int row : held) {
                    need(!in[row], "a held-out row is also a training row");
                    in[row] = true;
                    heldCount[row]++;
                }
                for (boolean b : in) need(b, "a row is in neither part of a turn");
                need(train.length + held.length == n, "a turn has more than n rows");
                return 0;
            });
            need(calls[0] == k, "the score was not called k times");
            for (int c : heldCount) need(c == 1, "a row was not held out exactly once");
        }
        int refused = 0;
        int[][] bad = {{5, 1}, {5, 6}, {1, 2}, {5, 0}};
        for (int[] b : bad) {
            try {
                CrossValidation.folds(b[0], b[1], 1L);
            } catch (IllegalArgumentException e) {
                refused++;
            }
        }
        need(refused == bad.length, "a k outside 2 to n was accepted");

        // 3. leave-one-out of the mean model against its closed form
        for (int trial = 0; trial < 3000; trial++) {
            int n = 2 + r.nextInt(50);
            double[] y = new double[n];
            for (int i = 0; i < n; i++) y[i] = 10 * r.nextGaussian();
            double cv = CrossValidation.crossValidation(n, n, r.nextLong(), (tr, he) -> meanModelScore(y, tr, he));
            int[] all = new int[n];
            for (int i = 0; i < n; i++) all[i] = i;
            double closed = Math.pow((double) n / (n - 1), 2) * meanModelScore(y, all, all);
            need(Math.abs(cv - closed) <= 16 * (n + 4) * U * closed, "leave-one-out is not (n/(n-1))^2 times the training error");
        }

        // 4. the worked numbers
        double[] t = {2, 3, 5, 6};
        int[] all = {0, 1, 2, 3};
        need(meanModelScore(t, all, all) == 2.5, "the training error is not 2.5");
        double out2 = meanModelScore(t, new int[] {1, 2, 3}, new int[] {0});
        double out3 = meanModelScore(t, new int[] {0, 2, 3}, new int[] {1});
        need(Math.abs(out2 - 64.0 / 9) <= 8 * U * 64.0 / 9 && Math.round(out2 * 100) == 711, "leaving out the 2 does not cost 7.11");
        need(Math.abs(out3 - 16.0 / 9) <= 8 * U * 16.0 / 9 && Math.round(out3 * 100) == 178, "leaving out the 3 does not cost 1.78");
        double loo = CrossValidation.crossValidation(4, 4, 7L, (tr, he) -> meanModelScore(t, tr, he));
        need(Math.abs(loo - 40.0 / 9) <= 8 * U * 40.0 / 9 && Math.round(loo * 100) == 444, "the average is not 4.44");

        // 5. costs
        int[] sizes = new int[5];
        int[] at = {0};
        CrossValidation.crossValidation(100, 5, 3L, (tr, he) -> {
            sizes[at[0]++] = tr.length;
            return 0;
        });
        for (int s : sizes) need(s == 80, "100 rows in 5 folds do not train on 80");
        int[] fits = {0};
        for (int setting = 0; setting < 10; setting++)
            CrossValidation.crossValidation(100, 5, 3L, (tr, he) -> ++fits[0]);
        need(fits[0] == 50, "10 settings with 5 folds are not 50 fits");

        // 6. overlapping training sets, and a group split over folds
        for (int trial = 0; trial < 500; trial++) {
            int n = 6 + r.nextInt(40), k = 3 + r.nextInt(n / 2 - 2);
            boolean[][] trainOf = new boolean[k][n];
            int[] turn = {0};
            CrossValidation.crossValidation(n, k, r.nextLong(), (tr, he) -> {
                for (int row : tr) trainOf[turn[0]][row] = true;
                turn[0]++;
                return 0;
            });
            for (int a = 0; a < k; a++) {
                for (int b = a + 1; b < k; b++) {
                    boolean shared = false;
                    for (int i = 0; i < n; i++) shared |= trainOf[a][i] && trainOf[b][i];
                    need(shared, "two training sets share no row");
                }
            }
        }
        int[][] folds = CrossValidation.folds(40, 5, 99L);
        int[] foldOf = new int[40];
        for (int f = 0; f < 5; f++) for (int row : folds[f]) foldOf[row] = f;
        boolean split = false;
        for (int g = 0; g < 20; g++) split |= foldOf[2 * g] != foldOf[2 * g + 1];
        need(split, "the group scan finds no group split over folds");

        System.out.println("OK B-cross-validation checks=" + checks);
        if (args.length > 0) System.out.println("out2 " + out2 + " out3 " + out3 + " loo " + loo);
    }
}
