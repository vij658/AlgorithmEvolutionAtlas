// V1 · 2026-12-23 15:13 CST
package atlas;

import java.util.Arrays;
import java.util.function.ToDoubleBiFunction;

/** Rotate the held-out part and average the scores. */
public class CrossValidation {
    /** k folds of the rows 0 to n-1, sizes within one of each
     *  other, in a seeded random order. */
    public static int[][] folds(int n, int k, long seed) {
        if (k < 2 || k > n) {
            throw new IllegalArgumentException("need 2 to n");
        }
        int[] rows = TrainValTest.shuffled(n, seed);
        int[][] out = new int[k][];
        int from = 0;
        for (int f = 0; f < k; f++) {
            int size = n / k + (f < n % k ? 1 : 0);
            out[f] = Arrays.copyOfRange(rows, from, from + size);
            from += size;
        }
        return out;
    }

    /** The mean of the k held-out scores. Each turn hands the
     *  score its training rows and its held-out rows. */
    public static double crossValidation(
            int n, int k, long seed,
            ToDoubleBiFunction<int[], int[]> score) {
        int[][] fold = folds(n, k, seed);
        double total = 0;
        for (int f = 0; f < k; f++) {
            int[] train = new int[n - fold[f].length];
            int at = 0;
            for (int g = 0; g < k; g++) {
                if (g != f) {
                    System.arraycopy(
                            fold[g], 0, train, at, fold[g].length);
                    at += fold[g].length;
                }
            }
            total += score.applyAsDouble(train, fold[f]);
        }
        return total / k;
    }
}
