// V1 · 2026-12-23 15:36 CST
import atlas.GeneralisationGap;
import atlas.TrainValTest;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Random;

/**
 * Referee for B-train-val-test. The second models: a Fisher-Yates shuffle driven by the JDK's own
 * java.util.Random, a hash set of training rows for the leak count, and seeded coin flips for the
 * error rates. Every bound was derived before the first run.
 *  1. one seed gives one split: shuffled(n, seed) equals the JDK-driven shuffle, element for element;
 *  2. it is a permutation of 0..n-1, and the three piles have sizes n-v-t, v, t, share no row and
 *     together hold every row; no room (v + t >= n, or a negative size) is refused;
 *  3. every order is equally likely: the 6 orders of 3 rows over 60000 seeds each come out
 *     10000 +- 6 sd (sd = sqrt(60000 (1/6)(5/6)) = 91.3, so 548), and a broken shuffle
 *     (j drawn from all n places) misses that bound (its orders have chances 4/27 and 5/27);
 *  4. the leak count equals the hash-set count of held rows that also sit in train, counts a row
 *     once however many copies it has, and ignores a near-copy;
 *  5. the held-out rate is the exact count over n, and its standard error squared times n equals
 *     e (1 - e) within 4 roundings;
 *  6. the numbers: about 0.033 on 150 rows and 0.016 on 600, a ratio of 2; simulated, the spread
 *     of the rate on 150 rows is 0.03266 within 3% (6 sd of a sample sd over 20000 runs is
 *     6 / sqrt(40000) = 3%); with 30 memorised copies the mean score is 0.16 (exact: 24 / 150)
 *     and simulated within 6 sd = 0.00124 of it;
 *  7. the Logic: of 20 coin-flip models (true error 0.5), the one with the best score on 100
 *     validation rows scores under 0.45 there (the expected best is about 0.5 - 1.87 x 0.05 =
 *     0.41) while its mean on 100 fresh test rows stays within 6 sd = 0.0042 of 0.5.
 * Left out: the count of n - 1 swaps, which cannot be seen from outside the class; whether rows of
 * one person or one day are spread over piles, which needs knowledge the rows do not carry.
 */
public class BkTrainValTest {
    static final double U = 0x1p-53;
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-train-val-test " + why);
            System.exit(1);
        }
    }

    /** Fisher-Yates on the JDK's own generator. */
    static int[] jdkShuffle(int n, long seed) {
        Random jr = new Random(seed);
        int[] rows = new int[n];
        for (int i = 0; i < n; i++) rows[i] = i;
        for (int i = n - 1; i > 0; i--) {
            int j = (int) (jr.nextDouble() * (i + 1));
            int h = rows[i];
            rows[i] = rows[j];
            rows[j] = h;
        }
        return rows;
    }

    /** The broken variant: every step draws from all n places. */
    static int[] naiveShuffle(int n, Random r) {
        int[] rows = {0, 1, 2};
        for (int i = n - 1; i >= 0; i--) {
            int j = r.nextInt(n);
            int h = rows[i];
            rows[i] = rows[j];
            rows[j] = h;
        }
        return rows;
    }

    static int orderIndex(int[] p) {
        return p[0] * 9 + p[1] * 3 + p[2];
    }

    static boolean uniform(int[] counts, double expect, double bound) {
        int orders = 0;
        for (int c : counts) {
            if (c == 0) continue;
            orders++;
            if (Math.abs(c - expect) > bound) return false;
        }
        return orders == 6;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);

        // 1 and 2. same split as the JDK, a permutation, three clean piles
        for (int trial = 0; trial < 3000; trial++) {
            int n = 2 + r.nextInt(60);
            long seed = r.nextLong();
            int[] mine = TrainValTest.shuffled(n, seed);
            need(Arrays.equals(mine, jdkShuffle(n, seed)), "the shuffle is not the JDK's for the same seed");
            int[] sorted = mine.clone();
            Arrays.sort(sorted);
            for (int i = 0; i < n; i++) need(sorted[i] == i, "the shuffle is not a permutation");
            int v = r.nextInt(n), t = r.nextInt(n - v);
            int[][] p = TrainValTest.trainValTest(n, v, t, seed);
            need(p[0].length == n - v - t && p[1].length == v && p[2].length == t, "pile sizes are wrong");
            boolean[] seen = new boolean[n];
            int k = 0;
            for (int[] pile : p) {
                for (int row : pile) {
                    need(!seen[row], "a row sits in two piles");
                    seen[row] = true;
                    need(row == mine[k++], "the piles are not cuts of the shuffle");
                }
            }
            need(k == n, "a row is missing from every pile");
        }
        int refused = 0;
        int[][] noRoom = {{5, 3, 2}, {5, 5, 0}, {5, -1, 1}, {5, 1, -1}, {1, 0, 1}};
        for (int[] c : noRoom) {
            try {
                TrainValTest.trainValTest(c[0], c[1], c[2], 1L);
            } catch (IllegalArgumentException e) {
                refused++;
            }
        }
        need(refused == noRoom.length, "a split with no room was accepted");

        // 3. every order equally likely, and a broken shuffle fails the same bound
        int seeds = 60000;
        double expect = seeds / 6.0, bound = 6 * Math.sqrt(seeds * (1.0 / 6) * (5.0 / 6));
        int[] good = new int[27], bad = new int[27];
        Random br = new Random(777L);
        for (int s = 0; s < seeds; s++) {
            good[orderIndex(TrainValTest.shuffled(3, r.nextLong()))]++;
            bad[orderIndex(naiveShuffle(3, br))]++;
        }
        need(uniform(good, expect, bound), "the orders of three rows are not equally likely");
        need(!uniform(bad, expect, bound), "the uniformity check cannot fail");

        // 4. the leak count against a hash set
        for (int trial = 0; trial < 2000; trial++) {
            int n = 4 + r.nextInt(40);
            double[][] x = new double[n][2];
            for (double[] row : x) {
                row[0] = r.nextInt(3);
                row[1] = r.nextInt(3);
            }
            int[][] p = TrainValTest.trainValTest(n, 1 + r.nextInt(n / 2), 0, r.nextLong());
            HashSet<String> train = new HashSet<>();
            for (int row : p[0]) train.add(Arrays.toString(x[row]));
            int expected = 0;
            for (int row : p[1]) if (train.contains(Arrays.toString(x[row]))) expected++;
            need(TrainValTest.leaked(x, p[0], p[1]) == expected, "the leak count is wrong");
        }
        double[][] few = {{1, 2}, {1, 2}, {1, 2}, {1, 2.0000001}, {3, 4}};
        need(TrainValTest.leaked(few, new int[] {0, 1, 2}, new int[] {3, 4}) == 0, "a near-copy was counted");
        need(TrainValTest.leaked(few, new int[] {0, 1}, new int[] {2}) == 1, "a row with two copies was counted twice");

        // 5. the held-out rate and its standard error
        for (int trial = 0; trial < 5000; trial++) {
            int n = 1 + r.nextInt(500);
            boolean[] wrong = new boolean[n];
            int c = 0;
            for (int i = 0; i < n; i++) if (wrong[i] = r.nextInt(5) == 0) c++;
            double[] h = TrainValTest.heldOut(wrong);
            need(h[0] == (double) c / n, "the held-out rate is not the count over n");
            double target = h[0] * (1 - h[0]);
            need(Math.abs(h[1] * h[1] * n - target) <= 4 * U * Math.max(target, Double.MIN_NORMAL),
                    "the standard error is not sqrt(e (1 - e) / n)");
        }

        // 6. the numbers
        double se150 = GeneralisationGap.standardError(0.2, 150), se600 = GeneralisationGap.standardError(0.2, 600);
        need(Math.round(se150 * 1000) == 33 && Math.round(se600 * 1000) == 16, "0.033 and 0.016 do not come out");
        need(Math.abs(se150 / se600 - 2) <= 4 * U * 2, "four times the rows do not halve the wobble");
        int runs = 20000;
        double sum = 0, sq = 0, leakSum = 0, cleanSum = 0;
        for (int run = 0; run < runs; run++) {
            boolean[] wrong = new boolean[150];
            boolean[] leak = new boolean[150];
            for (int i = 0; i < 150; i++) {
                wrong[i] = r.nextDouble() < 0.2;
                leak[i] = i >= 30 && r.nextDouble() < 0.2;
            }
            double e = TrainValTest.heldOut(wrong)[0];
            sum += e;
            sq += e * e;
            cleanSum += e;
            leakSum += TrainValTest.heldOut(leak)[0];
        }
        double mean = sum / runs, sd = Math.sqrt((sq - runs * mean * mean) / (runs - 1));
        need(Math.abs(sd / se150 - 1) <= 6 / Math.sqrt(2.0 * runs), "the measured wobble on 150 rows is not 0.033");
        need(120 * 0.2 / 150 == 0.16 && 24 * 25 == 4 * 150, "the leaked score is not 0.16");
        double leakSd = Math.sqrt(120 * 0.2 * 0.8) / 150 / Math.sqrt(runs);
        double cleanSd = Math.sqrt(150 * 0.2 * 0.8) / 150 / Math.sqrt(runs);
        need(Math.abs(leakSum / runs - 0.16) <= 6 * leakSd, "the simulated leaked score is not 0.16");
        need(Math.abs(cleanSum / runs - 0.2) <= 6 * cleanSd, "the simulated clean score is not 0.2");

        // 7. choosing by validation bends the validation score, not the test score
        int trials = 5000, models = 20, rowsPer = 100;
        double valSum = 0, testSum = 0;
        for (int trial = 0; trial < trials; trial++) {
            int best = Integer.MAX_VALUE;
            for (int k = 0; k < models; k++) {
                int w = 0;
                for (int i = 0; i < rowsPer; i++) if (r.nextBoolean()) w++;
                best = Math.min(best, w);
            }
            boolean[] test = new boolean[rowsPer];
            for (int i = 0; i < rowsPer; i++) test[i] = r.nextBoolean();
            valSum += best / (double) rowsPer;
            testSum += TrainValTest.heldOut(test)[0];
        }
        double valMean = valSum / trials, testMean = testSum / trials;
        need(valMean < 0.45, "the winner's validation score is not flattered");
        need(Math.abs(testMean - 0.5) <= 6 * 0.05 / Math.sqrt(trials), "the winner's test score is not its true error");

        System.out.println("OK B-train-val-test checks=" + checks);
        if (args.length > 0) {
            System.out.println("se150 " + se150 + " se600 " + se600 + " measured sd " + sd);
            System.out.println("leaked mean " + leakSum / runs + " clean mean " + cleanSum / runs);
            System.out.println("winner validation " + valMean + " winner test " + testMean);
        }
    }
}
