// V1 · 2026-12-23 14:18 CST
package atlas;

import java.util.function.Function;

/**
 * A-no-free-lunch: on m inputs with yes-or-no labels, a learner sees the labels of the first t inputs and
 * predicts the other m - t. Averaged over all 2^m labellings, every learner is right on exactly half of them.
 */
public class NoFreeLunch {

    /** The labels of labelling number code: bit i is the label of input i. */
    public static int[] labels(int m, long code) {
        int[] y = new int[m];
        for (int i = 0; i < m; i++) {
            y[i] = (int) ((code >>> i) & 1L);
        }
        return y;
    }

    /**
     * Correct off-training predictions summed over the given labellings, and how many predictions were made.
     * The learner gets the t training labels and returns m - t predictions.
     */
    public static long[] score(int m, int t, Function<int[], int[]> learner, long[] targets) {
        long correct = 0, total = 0;
        for (long code : targets) {
            int[] y = labels(m, code);
            int[] train = java.util.Arrays.copyOf(y, t);
            int[] guess = learner.apply(train);
            for (int i = t; i < m; i++) {
                if (guess[i - t] == y[i]) {
                    correct++;
                }
                total++;
            }
        }
        return new long[] { correct, total };
    }

    /** The same score over every one of the 2^m labellings. */
    public static long[] noFreeLunch(int m, int t, Function<int[], int[]> learner) {
        long[] all = new long[1 << m];
        for (int c = 0; c < all.length; c++) {
            all[c] = c;
        }
        return score(m, t, learner, all);
    }
}
