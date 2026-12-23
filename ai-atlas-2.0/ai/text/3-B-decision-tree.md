<!-- V2 · 2026-12-23 16:07 CST -->
# B-decision-tree · Decision trees

Layer 3 · level 2 · keep or derive: DERIVE

## The pressure

Say yes when both numbers are above 2.5: the yes region is a corner box. With noes at (2, 4) and (4, 2), the yes at (3, 3) lies halfway between them, so no straight line can keep the two noes on one side and it on the other.

## The block

**Picture.** A game of twenty questions. Each question splits the crowd in two. Pick the one whose answer tells you most, then ask again inside each part, until the parts agree.

**Rule.** `gain = H(node) − (n_L/n)·H(left) − (n_R/n)·H(right)`; take the question with the largest gain, then repeat on each side.

- node: the n rows that reached this point
- left: its `n_L` rows with `x_j <= c`; right: the other `n_R`
- `H`: the entropy of the labels there (A-entropy)

Stop at the depth limit, or when no question has a gain above zero. A leaf answers with its most common label.

**Cost.** This class recounts both sides for every cut: about `p·n²` work at a node with n rows and p features. Running counts along sorted values bring it to about `p·n·log n`. Answering takes at most one comparison per level.

**Breaks when.** No single question helps although a pair would. On XOR every first question has gain 0, so this greedy tree asks nothing. A program can test it: the largest gain is 0 while the labels still differ. And with no depth limit the tree can give each distinct row its own leaf: then zero training error says nothing, so choose the depth on validation rows (B-train-val-test).

**Unlocks.** B-boosting, B-bagging, B-inductive-bias.

## Logic, Fact and Story

**Logic** Derived from A-entropy. Before the question the labels carry `H(node)` bits of surprise. After it you know which side a row went to, and what surprise is left is the average of the two sides, weighted by size. The difference is what the answer told you. It is never negative: `−p·log2 p` curves downward, so a mixture is at least as surprising as the average of its parts. Trying every tree is hopeless, so take the best single question each time. That shortcut is called greedy, and XOR shows that it can fail.

**Fact** none.

**Story** [label: documented] In 1986, in volume 1 of the journal Machine Learning, Quinlan summarised how decision trees can be built from examples. He described his ID3 system in detail and discussed ways to cope with noisy or incomplete data. [src: src-quinlan-1986]

## In numbers

Nine rows of `(x1, x2)`. Noes: (1,1), (1,3), (1,4), (2,4), (3,1), (4,2). Yeses: (3,3), (4,4), (5,3).

- Surprise at the start, 3 yes in 9: 0.918 bits (DR-L3a-008).
- Asking `x1 <= 2.5` removes 0.379 bits (DR-L3a-009); asking `x2 <= 2.5` removes 0.252 (DR-L3a-010). The first wins: its left side, 4 rows, is all no.
- The right side, 5 rows, still holds 0.971 bits (DR-L3a-011). Asking `x2 <= 2.5` there leaves both parts pure.

So the tree says yes exactly when `x1 > 2.5` and `x2 > 2.5`: the box. On XOR every first question removes 0 bits (DR-L3a-012).

## In code

`grow` is the whole idea: it takes the impurity measure, the leaf's answer and the features a question may use, so boosting and forests reuse it. `decisionTree` is the labelled case, `gain` scores one question and `chooseDepth` picks the depth on validation rows.

Uses: `Entropy`, `TrainValTest`

```java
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
```

## On the shelf

No NumPy or PyTorch name.

## Referee

`BkDecisionTree`: at every node the question has the largest gain (compared in whole numbers) and a leaf appears only at the limit or where nothing gains; gain is never negative; XOR asks nothing; unweighted gain does worse; one node reads about p·n² labels; the depth choice; memorised coin labels fail on fresh ones; the nine rows.
