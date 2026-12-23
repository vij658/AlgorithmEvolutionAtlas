// V2 · 2026-12-23 15:44 CST
package atlas;

import java.util.Arrays;

/** Many deep trees, each grown on a resample of the rows,
 *  that answer together. */
public class Bagging {

    /** n row numbers drawn at random, with replacement. */
    public static int[] resample(int n, SeededRandomness r) {
        int[] rows = new int[n];
        for (int i = 0; i < n; i++) {
            rows[i] = (int) (r.nextDouble() * n);
        }
        return rows;
    }

    /** m of the features 0 to p-1, no two the same: all that
     *  one question of a random forest may look at. */
    public static int[] someOf(
            int p, int m, SeededRandomness r) {
        int[] all = DecisionTree.all(p);
        for (int i = 0; i < m; i++) {
            int j = i + (int) (r.nextDouble() * (p - i));
            int held = all[i];
            all[i] = all[j];
            all[j] = held;
        }
        return Arrays.copyOf(all, m);
    }

    /** Trees on resamples. Each question sees m features:
     *  m = all of them is plain bagging. */
    public static DecisionTree.Node[] bagging(double[][] x,
            int[] y, int trees, int depth, int m, long seed) {
        SeededRandomness r = new SeededRandomness(seed);
        DecisionTree.Node[] forest =
                new DecisionTree.Node[trees];
        for (int t = 0; t < trees; t++) {
            int[] rows = resample(y.length, r);
            forest[t] = DecisionTree.grow(x, rows, depth,
                    DecisionTree.surprise(y),
                    DecisionTree.majority(y),
                    () -> someOf(x[0].length, m, r));
        }
        return forest;
    }

    /** The label most trees give (a tie goes to the smaller
     *  label). Labels are 0, 1, 2, ... */
    public static int vote(
            DecisionTree.Node[] forest, double[] x) {
        int top = 0;
        double[] said = answers(forest, x);
        for (double a : said) {
            top = Math.max(top, (int) a);
        }
        int[] count = new int[top + 1];
        for (double a : said) {
            count[(int) a]++;
        }
        int best = 0;
        for (int c = 1; c <= top; c++) {
            if (count[c] > count[best]) {
                best = c;
            }
        }
        return best;
    }

    /** The variance of the single trees' answers at x,
     *  for labels 0 and 1. */
    public static double disagreement(
            DecisionTree.Node[] forest, double[] x) {
        double[] said = answers(forest, x);
        double mean = 0;
        for (double a : said) {
            mean += a / said.length;
        }
        return BiasVariance.missFrom(mean, said);
    }

    /** Variance of the average of many trees, each answer of
     *  variance sigma2, any two of correlation rho. */
    public static double averageVariance(
            double sigma2, double rho, int trees) {
        double se = LargeNumbers.standardError(
                Math.sqrt(sigma2), trees);
        return rho * sigma2 + (1 - rho) * se * se;
    }

    /** The chance that one resample of n rows leaves a given
     *  row out: (1 - 1/n)^n. */
    public static double leftOut(int n) {
        return Math.pow(1 - 1.0 / n, n);
    }

    private static double[] answers(
            DecisionTree.Node[] forest, double[] x) {
        double[] said = new double[forest.length];
        for (int t = 0; t < forest.length; t++) {
            said[t] = DecisionTree.predict(forest[t], x);
        }
        return said;
    }
}
