// V1 · 2026-12-23 15:38 CST
package atlas;

import java.math.BigInteger;
import java.util.Arrays;

/** Knobs the slope cannot turn: try settings at random, keep
 *  the one that does best on the validation rows. */
public class HyperparameterSearch {
    /** The validation error of one setting of the knobs. */
    public interface Score {
        double validationError(double[] setting);
    }

    /** Trials a full grid needs: values per knob, to the power
     *  of the number of knobs. */
    public static BigInteger gridTrials(int values, int knobs) {
        return CountingSequences.countingSequences(values, knobs);
    }

    /** One draw between lo and hi. On a log scale, 0.001 to 0.01
     *  gets as many draws as 0.01 to 0.1. */
    public static double draw(
            SeededRandomness r, double lo, double hi, boolean log) {
        double u = r.nextDouble();
        if (log) {
            double a = Math.log(lo);
            return Math.exp(a + u * (Math.log(hi) - a));
        }
        return lo + u * (hi - lo);
    }

    /** Random search: the best setting of the trials drawn by
     *  the seed, with its validation error added at the end. */
    public static double[] hyperparameterSearch(
            Score score, double[] lo, double[] hi, boolean[] log,
            int trials, long seed) {
        if (trials < 1) {
            throw new IllegalArgumentException("no trials");
        }
        SeededRandomness r = new SeededRandomness(seed);
        double[] best = null;
        double bestError = Double.POSITIVE_INFINITY;
        for (int t = 0; t < trials; t++) {
            double[] s = new double[lo.length];
            for (int k = 0; k < lo.length; k++) {
                s[k] = draw(r, lo[k], hi[k], log[k]);
            }
            double e = score.validationError(s);
            if (best == null || e < bestError) {
                best = s;
                bestError = e;
            }
        }
        double[] out = Arrays.copyOf(best, best.length + 1);
        out[best.length] = bestError;
        return out;
    }

    /** {train, validation, test}: search on validation, and
     *  score only the winner, once, on test. */
    public static int[][] splits(
            int n, int validation, int test, long seed) {
        return TrainValTest.trainValTest(n, validation, test, seed);
    }

    /** The chance that at least one of n random trials lands in
     *  a region that holds the fraction q of the space. */
    public static double hitChance(double q, int n) {
        return 1 - Math.pow(1 - q, n);
    }
}
