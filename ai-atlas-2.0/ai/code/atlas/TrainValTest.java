// V1 · 2026-12-23 15:12 CST
package atlas;

import java.util.Arrays;

/** Split once, by seed; the test rows shape no choice. */
public class TrainValTest {
    /** The numbers 0 to n-1, shuffled by the seed. */
    public static int[] shuffled(int n, long seed) {
        SeededRandomness r = new SeededRandomness(seed);
        int[] rows = new int[n];
        for (int i = 0; i < n; i++) {
            rows[i] = i;
        }
        for (int i = n - 1; i > 0; i--) {
            int j = (int) (r.nextDouble() * (i + 1));
            int held = rows[i];
            rows[i] = rows[j];
            rows[j] = held;
        }
        return rows;
    }

    /** {train, validation, test}: three lists of row numbers
     *  with no row in two of them. */
    public static int[][] trainValTest(
            int n, int validation, int test, long seed) {
        if (validation < 0 || test < 0
                || validation + test >= n) {
            throw new IllegalArgumentException("no room");
        }
        int[] rows = shuffled(n, seed);
        int train = n - validation - test;
        return new int[][] {
            Arrays.copyOfRange(rows, 0, train),
            Arrays.copyOfRange(rows, train, train + validation),
            Arrays.copyOfRange(rows, train + validation, n)
        };
    }

    /** The leak check: held-out rows that also sit, value for
     *  value, among the training rows. */
    public static int leaked(
            double[][] x, int[] train, int[] held) {
        int found = 0;
        for (int h : held) {
            for (int t : train) {
                if (Arrays.equals(x[h], x[t])) {
                    found++;
                    break;
                }
            }
        }
        return found;
    }

    /** {error rate, its standard error} on a held-out set. */
    public static double[] heldOut(boolean[] wrong) {
        double e = GeneralisationGap.heldOutError(wrong);
        double se = GeneralisationGap.standardError(
                e, wrong.length);
        return new double[] {e, se};
    }
}
