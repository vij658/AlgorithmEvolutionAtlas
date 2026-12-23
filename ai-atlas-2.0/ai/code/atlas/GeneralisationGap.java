// V1 · 2026-12-23 14:16 CST
package atlas;

import java.util.Random;

/** A-generalisation-gap: error measured on the data that chose a model flatters it; held-out error does not. */
public class GeneralisationGap {

    /**
     * The labels are fair coin flips and each of K models guesses at random, so every model's true error is 1/2.
     * Pick the model with the fewest mistakes on nSeen examples; return its error there and on nNew fresh ones.
     */
    public static double[] generalisationGap(int models, int nSeen, int nNew, Random r) {
        int best = Integer.MAX_VALUE;
        for (int k = 0; k < models; k++) {
            int wrong = 0;
            for (int i = 0; i < nSeen; i++) {
                if (r.nextBoolean() != r.nextBoolean()) {
                    wrong++;
                }
            }
            best = Math.min(best, wrong);
        }
        int wrongNew = 0;
        for (int i = 0; i < nNew; i++) {
            if (r.nextBoolean() != r.nextBoolean()) {
                wrongNew++;
            }
        }
        return new double[] { (double) best / nSeen, (double) wrongNew / nNew };
    }

    /** The error rate on a held-out sample, given which of its examples the model got wrong. */
    public static double heldOutError(boolean[] wrong) {
        int c = 0;
        for (boolean w : wrong) {
            if (w) {
                c++;
            }
        }
        return (double) c / wrong.length;
    }

    /** The standard error of a held-out error rate p measured on n examples: sqrt(p(1 - p) / n). */
    public static double standardError(double p, int n) {
        return Math.sqrt(p * (1 - p) / n);
    }
}
