// V1 · 2026-12-23 15:46 CST
package atlas;

import java.util.function.Function;

/** The same rows, different habits, different answers where
 *  there are no rows. The rows cannot choose between them. */
public class InductiveBias {

    /** {straight line, polynomial of the degree, tree} at one
     *  new input, all learned from the same rows. */
    public static double[] inductiveBias(double[][] x,
            double[] y, int degree, double[] at) {
        return new double[] {
            polynomial(x, y, 1, at),
            polynomial(x, y, degree, at),
            DecisionTree.predict(tree(x, y), at)};
    }

    /** Least squares on all products up to the degree. */
    public static double polynomial(double[][] x, double[] y,
            int degree, double[] at) {
        double[] knobs = FeatureMaps.fit(
                FeatureMaps.lift(x, degree), y);
        return FeatureMaps.predict(
                knobs, FeatureMaps.featureMaps(at, degree));
    }

    /** A tree for numbers, grown as deep as the rows go. */
    public static DecisionTree.Node tree(
            double[][] x, double[] y) {
        return DecisionTree.grow(x, DecisionTree.all(y.length),
                y.length, rows -> spread(y, rows),
                rows -> mean(y, rows),
                DecisionTree.every(x[0].length));
    }

    /** The tree as a learner of A-no-free-lunch: shown the
     *  labels of inputs 0..t-1, it labels t..m-1. */
    public static Function<int[], int[]> treeLearner(int m) {
        return seen -> {
            double[][] x = new double[seen.length][];
            for (int i = 0; i < seen.length; i++) {
                x[i] = new double[] {i};
            }
            DecisionTree.Node tree = DecisionTree.decisionTree(
                    x, seen, seen.length);
            int[] guess = new int[m - seen.length];
            for (int i = 0; i < guess.length; i++) {
                double[] next = {seen.length + i};
                guess[i] = (int) DecisionTree.predict(tree, next);
            }
            return guess;
        };
    }

    /** {right guesses, guesses made} of the tree on unseen
     *  inputs, over the given labellings of m inputs. */
    public static long[] treeScore(int m, int t, long[] worlds) {
        return NoFreeLunch.score(m, t, treeLearner(m), worlds);
    }

    /** Labellings that step from 0 to 1 once, at any place
     *  from 0 to m: a world that suits the tree. Bit i of a
     *  labelling is the label of input i. */
    public static long[] steps(int m) {
        long[] out = new long[m + 1];
        for (int c = 0; c <= m; c++) {
            for (int i = c; i < m; i++) {
                out[c] |= 1L << i;
            }
        }
        return out;
    }

    private static double mean(double[] y, int[] rows) {
        double sum = 0;
        for (int r : rows) {
            sum += y[r];
        }
        return sum / rows.length;
    }

    private static double spread(double[] y, int[] rows) {
        double[] value = new double[rows.length];
        for (int i = 0; i < rows.length; i++) {
            value[i] = y[rows[i]];
        }
        return MeanSquaredError.meanSquaredError(
                new double[0], mean(y, rows),
                new double[rows.length][0], value);
    }
}
