// V1 · 2026-12-23 15:42 CST
package atlas;

import java.util.Arrays;
import java.util.function.Supplier;
import java.util.function.ToDoubleFunction;

/** Ask about one feature at a time: keep the question that
 *  removes most surprise, then ask again on each side. */
public class DecisionTree {

    /** A question x[feature] <= cut with two sides below it,
     *  or a leaf (feature -1) that answers value. */
    public static class Node {
        public int feature = -1;
        public double cut;
        public double value;
        public Node left;
        public Node right;
    }

    /** A tree of entropy questions, at most depth deep, for
     *  labels y = 0, 1, 2, ... */
    public static Node decisionTree(
            double[][] x, int[] y, int depth) {
        return grow(x, all(y.length), depth,
                surprise(y), majority(y), every(x[0].length));
    }

    /** The greedy grower. impurity and answer read a list of
     *  row numbers; asked lists the features one question may
     *  use. Boosting and forests swap these three. */
    public static Node grow(double[][] x, int[] rows,
            int depth, ToDoubleFunction<int[]> impurity,
            ToDoubleFunction<int[]> answer,
            Supplier<int[]> asked) {
        Node node = new Node();
        node.value = answer.applyAsDouble(rows);
        if (depth == 0) {
            return node;
        }
        double here = impurity.applyAsDouble(rows);
        double best = 1e-12 * here;
        int[] low = null;
        int[] high = null;
        for (int j : asked.get()) {
            for (double cut : cuts(x, rows, j)) {
                int[] a = side(x, rows, j, cut, true);
                int[] b = side(x, rows, j, cut, false);
                double gain = here - after(impurity, a, b);
                if (gain > best) {
                    best = gain;
                    node.feature = j;
                    node.cut = cut;
                    low = a;
                    high = b;
                }
            }
        }
        if (low != null) {
            node.left = grow(x, low, depth - 1,
                    impurity, answer, asked);
            node.right = grow(x, high, depth - 1,
                    impurity, answer, asked);
        }
        return node;
    }

    /** Follow the answers down to a leaf. */
    public static double predict(Node node, double[] x) {
        while (node.feature >= 0) {
            node = x[node.feature] <= node.cut
                    ? node.left : node.right;
        }
        return node.value;
    }

    /** Bits of surprise removed by the one question
     *  x[feature] <= cut, asked about all the rows. */
    public static double gain(double[][] x, int[] y,
            int feature, double cut) {
        int[] rows = all(y.length);
        ToDoubleFunction<int[]> h = surprise(y);
        return h.applyAsDouble(rows) - after(h,
                side(x, rows, feature, cut, true),
                side(x, rows, feature, cut, false));
    }

    /** The entropy, in bits, of the labels on some rows. */
    public static ToDoubleFunction<int[]> surprise(int[] y) {
        int kinds = kinds(y);
        return rows -> {
            int[] count = new int[kinds];
            for (int r : rows) {
                count[y[r]]++;
            }
            double[] share = new double[kinds];
            for (int c = 0; c < kinds; c++) {
                share[c] = (double) count[c] / rows.length;
            }
            return Entropy.entropy(share);
        };
    }

    /** The most common label on some rows (a tie goes to the
     *  smaller label). */
    public static ToDoubleFunction<int[]> majority(int[] y) {
        int kinds = kinds(y);
        return rows -> {
            int[] count = new int[kinds];
            for (int r : rows) {
                count[y[r]]++;
            }
            int best = 0;
            for (int c = 1; c < kinds; c++) {
                if (count[c] > count[best]) {
                    best = c;
                }
            }
            return best;
        };
    }

    /** The depth, 0 to deepest, with the fewest mistakes on
     *  validation rows that the seed holds out. */
    public static int chooseDepth(double[][] x, int[] y,
            int deepest, int held, long seed) {
        int[][] part = TrainValTest.trainValTest(
                y.length, held, 0, seed);
        int best = 0;
        double least = 2;
        for (int d = 0; d <= deepest; d++) {
            Node tree = grow(x, part[0], d, surprise(y),
                    majority(y), every(x[0].length));
            boolean[] wrong = new boolean[part[1].length];
            for (int i = 0; i < wrong.length; i++) {
                int r = part[1][i];
                wrong[i] = predict(tree, x[r]) != y[r];
            }
            double error = TrainValTest.heldOut(wrong)[0];
            if (error < least) {
                least = error;
                best = d;
            }
        }
        return best;
    }

    /** The numbers 0 to n-1. */
    public static int[] all(int n) {
        int[] rows = new int[n];
        for (int i = 0; i < n; i++) {
            rows[i] = i;
        }
        return rows;
    }

    /** Every feature, for every question. */
    public static Supplier<int[]> every(int features) {
        return () -> all(features);
    }

    private static int kinds(int[] y) {
        int top = 0;
        for (int v : y) {
            top = Math.max(top, v);
        }
        return top + 1;
    }

    /** The impurity left after a question: each side weighed
     *  by its share of the rows. */
    private static double after(ToDoubleFunction<int[]> f,
            int[] a, int[] b) {
        double n = a.length + b.length;
        return (a.length * f.applyAsDouble(a)
                + b.length * f.applyAsDouble(b)) / n;
    }

    /** Halfway points between neighbouring distinct values. */
    private static double[] cuts(
            double[][] x, int[] rows, int j) {
        double[] v = new double[rows.length];
        for (int i = 0; i < rows.length; i++) {
            v[i] = x[rows[i]][j];
        }
        Arrays.sort(v);
        double[] mid = new double[v.length];
        int k = 0;
        for (int i = 1; i < v.length; i++) {
            if (v[i] > v[i - 1]) {
                double m = v[i - 1] + (v[i] - v[i - 1]) / 2;
                mid[k++] = m < v[i] ? m : v[i - 1];
            }
        }
        return Arrays.copyOf(mid, k);
    }

    private static int[] side(double[][] x, int[] rows,
            int j, double cut, boolean low) {
        int[] out = new int[rows.length];
        int k = 0;
        for (int r : rows) {
            if (x[r][j] <= cut == low) {
                out[k++] = r;
            }
        }
        return Arrays.copyOf(out, k);
    }
}
