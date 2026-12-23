// V1 · 2026-12-23 15:43 CST
package atlas;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Small trees added one by one, each fitted to what the ones
 *  before it still get wrong. */
public class Boosting {

    /** A first guess, then trees, each shrunk by rate. */
    public static class Model {
        public double start;
        public double rate;
        public final List<DecisionTree.Node> trees =
                new ArrayList<>();
    }

    /** Gradient boosting for squared error. */
    public static Model boosting(double[][] x, double[] y,
            int stages, int depth, double rate) {
        Model m = new Model();
        m.rate = rate;
        m.start = mean(y, DecisionTree.all(y.length));
        double[] guess = new double[y.length];
        Arrays.fill(guess, m.start);
        for (int s = 0; s < stages; s++) {
            double[] left = residuals(guess, y);
            DecisionTree.Node tree =
                    regressionTree(x, left, depth);
            m.trees.add(tree);
            for (int i = 0; i < y.length; i++) {
                guess[i] += rate
                        * DecisionTree.predict(tree, x[i]);
            }
        }
        return m;
    }

    /** Minus the slope of (guess - y)²/2 at each row's guess:
     *  y - guess, what is still wrong. For a squared loss any
     *  nudge measures the slope exactly, up to rounding. */
    public static double[] residuals(
            double[] guess, double[] y) {
        double[] left = new double[y.length];
        for (int i = 0; i < y.length; i++) {
            double target = y[i];
            left[i] = -Gradient.gradient(
                    g -> (g[0] - target) * (g[0] - target) / 2,
                    new double[] {guess[i]}, 0.5)[0];
        }
        return left;
    }

    /** A tree for numbers: a leaf answers with the mean of
     *  its rows, a question cuts the squared error most. */
    public static DecisionTree.Node regressionTree(
            double[][] x, double[] t, int depth) {
        return DecisionTree.grow(x, DecisionTree.all(t.length),
                depth, rows -> spread(t, rows),
                rows -> mean(t, rows),
                DecisionTree.every(x[0].length));
    }

    /** The first guess plus every tree, shrunk. */
    public static double predict(Model m, double[] x) {
        double out = m.start;
        for (DecisionTree.Node tree : m.trees) {
            out += m.rate * DecisionTree.predict(tree, x);
        }
        return out;
    }

    /** Mean squared error on the rows after 0, 1, ... all
     *  the trees. */
    public static double[] errors(
            Model m, double[][] x, double[] y) {
        double[][] guess = new double[y.length][1];
        for (double[] g : guess) {
            g[0] = m.start;
        }
        double[] out = new double[m.trees.size() + 1];
        for (int s = 0; s <= m.trees.size(); s++) {
            out[s] = MeanSquaredError.meanSquaredError(
                    new double[] {1}, 0, guess, y);
            if (s < m.trees.size()) {
                for (int i = 0; i < y.length; i++) {
                    guess[i][0] += m.rate * DecisionTree
                            .predict(m.trees.get(s), x[i]);
                }
            }
        }
        return out;
    }

    private static double mean(double[] t, int[] rows) {
        double sum = 0;
        for (int r : rows) {
            sum += t[r];
        }
        return sum / rows.length;
    }

    /** The mean squared error of the rows round their mean:
     *  the impurity a question should lower. */
    private static double spread(double[] t, int[] rows) {
        double[] value = new double[rows.length];
        for (int i = 0; i < rows.length; i++) {
            value[i] = t[rows[i]];
        }
        return MeanSquaredError.meanSquaredError(
                new double[0], mean(t, rows),
                new double[rows.length][0], value);
    }
}
