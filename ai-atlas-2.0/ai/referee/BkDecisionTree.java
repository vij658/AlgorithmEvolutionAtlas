// V1 · 2026-12-23 16:06 CST
import atlas.DecisionTree;
import atlas.TrainValTest;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.ToDoubleFunction;

/**
 * Referee for B-decision-tree. The second model tries every question and compares gains in whole
 * numbers, with no logarithm: n times the entropy left after a question is log2 of
 * nL^nL nR^nR / (the product of c^c over the label counts c on both sides), so the question with
 * the smallest such fraction has the largest gain. Every bound was derived before the first run.
 *  1. every class tree, node by node: a question is one of those with the largest exact gain and
 *     that gain is above zero; a leaf stands at the depth limit or where no question gains, and
 *     answers with its most common label (ties to the smaller); predict follows the path;
 *  2. gain() equals the exact gain within 1e-12;
 *  3. every split of every label count up to 16 rows (two labels) and 9 rows (three): the gain is
 *     never negative, and zero exactly when both sides have the node's label shares;
 *  4. XOR: every first question gains exactly 0, so the tree asks nothing;
 *  5. weighting is needed: a gain that forgets nL / n picks a worse question on many data sets;
 *  6. the cost: at one node with all values distinct the impurity reads n + p n (n - 1) labels;
 *  7. chooseDepth: the first depth with the fewest mistakes on the rows the seed holds out,
 *     counted here from the trees checked in 1;
 *  8. a tree with no real depth limit on 200 distinct rows with coin labels makes no training
 *     mistake and is wrong on half of fresh labels (within 6 sd);
 *  9. the page's nine rows: 0.918, 0.379, 0.252 and 0.971 bits, the corner box, and the middle point.
 */
public class BkDecisionTree {
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-decision-tree " + why);
            System.exit(1);
        }
    }

    /** 2^(n times the entropy left), as the whole-number fraction {num, den}. */
    static BigInteger[] left(int[] y, int[] rows, boolean[] side) {
        BigInteger num = BigInteger.ONE, den = BigInteger.ONE;
        for (int s = 0; s < 2; s++) {
            int[] count = new int[8];
            int n = 0;
            for (int i = 0; i < rows.length; i++) {
                if ((side[i] ? 0 : 1) == s) {
                    count[y[rows[i]]]++;
                    n++;
                }
            }
            if (n > 0) num = num.multiply(BigInteger.valueOf(n).pow(n));
            for (int c : count) if (c > 0) den = den.multiply(BigInteger.valueOf(c).pow(c));
        }
        return new BigInteger[] {num, den};
    }

    /** The node with no question: every row on one side. */
    static BigInteger[] unsplit(int[] y, int[] rows) {
        boolean[] all = new boolean[rows.length];
        java.util.Arrays.fill(all, true);
        return left(y, rows, all);
    }

    static int compare(BigInteger[] a, BigInteger[] b) {
        return a[0].multiply(b[1]).compareTo(b[0].multiply(a[1]));
    }

    static double log2(BigInteger v) {
        int drop = Math.max(0, v.bitLength() - 52);
        return Math.log(v.shiftRight(drop).doubleValue()) / Math.log(2) + drop;
    }

    /** Bits of gain of a split of these rows, from the exact fractions. */
    static double bits(BigInteger[] node, BigInteger[] after, int n) {
        return (log2(node[0]) - log2(node[1]) - log2(after[0]) + log2(after[1])) / n;
    }

    /** Every question x_j <= v with both sides filled, as the side of each row. */
    static List<boolean[]> questions(double[][] x, int[] rows) {
        List<boolean[]> out = new ArrayList<>();
        for (int j = 0; j < x[0].length; j++) {
            for (int r : rows) {
                double v = x[r][j];
                boolean[] side = new boolean[rows.length];
                int low = 0;
                for (int i = 0; i < rows.length; i++) if (side[i] = x[rows[i]][j] <= v) low++;
                if (low < rows.length) out.add(side);
            }
        }
        return out;
    }

    static int[] pick(int[] rows, boolean[] side, boolean want) {
        int k = 0;
        for (boolean s : side) if (s == want) k++;
        int[] out = new int[k];
        for (int i = 0, o = 0; i < rows.length; i++) if (side[i] == want) out[o++] = rows[i];
        return out;
    }

    static int common(int[] y, int[] rows) {
        int[] count = new int[8];
        for (int r : rows) count[y[r]]++;
        int best = 0;
        for (int c = 1; c < 8; c++) if (count[c] > count[best]) best = c;
        return best;
    }

    /** Checks 1: the tree the class grew on these rows, with this much depth left. */
    static void walk(DecisionTree.Node node, double[][] x, int[] y, int[] rows, int depth) {
        BigInteger[] whole = unsplit(y, rows);
        BigInteger[] best = null;
        List<boolean[]> all = questions(x, rows);
        for (boolean[] q : all) {
            BigInteger[] after = left(y, rows, q);
            if (best == null || compare(after, best) < 0) best = after;
        }
        boolean gains = best != null && compare(best, whole) < 0;
        if (node.feature < 0) {
            need(depth == 0 || !gains, "a leaf although the depth is free and a question still gains");
            need(node.value == common(y, rows), "a leaf does not answer with its most common label");
            return;
        }
        need(depth > 0, "a tree deeper than its limit");
        boolean[] side = new boolean[rows.length];
        for (int i = 0; i < rows.length; i++) side[i] = x[rows[i]][node.feature] <= node.cut;
        int[] low = pick(rows, side, true), high = pick(rows, side, false);
        need(low.length > 0 && high.length > 0, "a question that leaves one side empty");
        BigInteger[] mine = left(y, rows, side);
        need(gains && compare(mine, best) == 0, "the question asked is not one with the largest gain");
        walk(node.left, x, y, low, depth - 1);
        walk(node.right, x, y, high, depth - 1);
    }

    /** The answer for x by following the questions. */
    static double follow(DecisionTree.Node node, double[] x) {
        while (node.feature >= 0) node = x[node.feature] <= node.cut ? node.left : node.right;
        return node.value;
    }

    static int height(DecisionTree.Node node) {
        return node.feature < 0 ? 0 : 1 + Math.max(height(node.left), height(node.right));
    }

    static double[][] data(Random r, int n, int p, int values) {
        double[][] x = new double[n][p];
        for (double[] row : x) for (int j = 0; j < p; j++) row[j] = r.nextInt(values);
        return x;
    }

    static int[] labels(Random r, int n, int kinds) {
        int[] y = new int[n];
        for (int i = 0; i < n; i++) y[i] = r.nextInt(kinds);
        return y;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);

        // 1 and 2. random small data, many ties on purpose
        int asked = 0, stalled = 0, unweightedWorse = 0;
        for (int trial = 0; trial < 1500; trial++) {
            int n = 1 + r.nextInt(14), p = 1 + r.nextInt(3), depth = r.nextInt(5);
            double[][] x = data(r, n, p, 2 + r.nextInt(4));
            int[] y = labels(r, n, 2 + r.nextInt(2));
            DecisionTree.Node tree = DecisionTree.decisionTree(x, y, depth);
            int[] rows = DecisionTree.all(n);
            walk(tree, x, y, rows, depth);
            need(height(tree) <= depth, "an answer takes more comparisons than the depth limit");
            if (tree.feature >= 0) asked++;
            BigInteger[] whole = unsplit(y, rows);
            if (tree.feature < 0 && depth > 0 && compare(whole, new BigInteger[] {BigInteger.ONE, BigInteger.ONE}) > 0) stalled++;
            for (double[] probe : data(r, 8, p, 6)) need(DecisionTree.predict(tree, probe) == follow(tree, probe), "predict does not follow the questions");
            for (int j = 0; j < p; j++) {
                for (double cut = 0.5; cut < 5; cut++) {
                    boolean[] side = new boolean[n];
                    for (int i = 0; i < n; i++) side[i] = x[i][j] <= cut;
                    need(Math.abs(DecisionTree.gain(x, y, j, cut) - bits(whole, left(y, rows, side), n)) <= 1e-12, "gain() is not the exact gain");
                }
            }

            // 5. forget the weights: H(node) - (H(left) + H(right)) / 2
            List<boolean[]> all = questions(x, rows);
            boolean[] loose = null;
            double looseGain = 0;
            BigInteger[] best = null;
            for (boolean[] q : all) {
                double sides = 0;
                for (boolean want : new boolean[] {true, false}) {
                    int[] part = pick(rows, q, want);
                    BigInteger[] u = unsplit(y, part);
                    sides += (log2(u[0]) - log2(u[1])) / part.length;
                }
                double g = (log2(whole[0]) - log2(whole[1])) / n - sides / 2;
                if (g > looseGain + 1e-12) {
                    looseGain = g;
                    loose = q;
                }
                BigInteger[] after = left(y, rows, q);
                if (best == null || compare(after, best) < 0) best = after;
            }
            if (loose != null && compare(left(y, rows, loose), best) != 0) unweightedWorse++;
        }
        need(asked >= 500 && stalled >= 10, "the random data never asked or never stalled");
        need(unweightedWorse >= 50, "a gain without the weights never picks a worse question: check 1 cannot fail");

        // 3. every split of every label count
        for (int kinds = 2; kinds <= 3; kinds++) {
            int most = kinds == 2 ? 16 : 9;
            for (int n = 2; n <= most; n++) {
                for (int a = 0; a <= n; a++) {
                    for (int b = 0; a + b <= n; b++) {
                        int c = n - a - b;
                        if (kinds == 2 && c > 0) continue;
                        int[] y = new int[n];
                        for (int i = 0; i < n; i++) y[i] = i < a ? 0 : i < a + b ? 1 : 2;
                        int[] rows = DecisionTree.all(n);
                        BigInteger[] whole = unsplit(y, rows);
                        for (int a1 = 0; a1 <= a; a1++) {
                            for (int b1 = 0; b1 <= b; b1++) {
                                for (int c1 = 0; c1 <= c; c1++) {
                                    int low = a1 + b1 + c1;
                                    if (low == 0 || low == n) continue;
                                    boolean[] side = new boolean[n];
                                    for (int i = 0; i < a1; i++) side[i] = true;
                                    for (int i = 0; i < b1; i++) side[a + i] = true;
                                    for (int i = 0; i < c1; i++) side[a + b + i] = true;
                                    int cmp = compare(left(y, rows, side), whole);
                                    boolean sameShares = a1 * n == a * low && b1 * n == b * low && c1 * n == c * low;
                                    need(cmp <= 0 && (cmp == 0) == sameShares, "a gain below zero, or zero although the shares differ");
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. XOR
        double[][] xor = {{0, 0}, {0, 1}, {1, 0}, {1, 1}};
        int[] parity = {0, 1, 1, 0};
        int[] four = DecisionTree.all(4);
        for (boolean[] q : questions(xor, four)) need(compare(left(parity, four, q), unsplit(parity, four)) == 0, "a first question on XOR gains something");
        DecisionTree.Node stuck = DecisionTree.decisionTree(xor, parity, 10);
        need(stuck.feature < 0, "the greedy tree asked a question on XOR");
        need(DecisionTree.gain(xor, parity, 0, 0.5) == 0 && DecisionTree.gain(xor, parity, 1, 0.5) == 0, "gain() on XOR is not 0");

        // 6. what one node costs: count the labels the impurity reads
        for (int trial = 0; trial < 50; trial++) {
            int n = 2 + r.nextInt(30), p = 1 + r.nextInt(4);
            double[][] x = new double[n][p];
            for (double[] row : x) for (int j = 0; j < p; j++) row[j] = r.nextGaussian();
            int[] y = labels(r, n, 2);
            y[0] = 0;
            y[1] = 1;
            long[] read = {0};
            ToDoubleFunction<int[]> h = DecisionTree.surprise(y);
            DecisionTree.grow(x, DecisionTree.all(n), 1, rows -> {
                read[0] += rows.length;
                return h.applyAsDouble(rows);
            }, DecisionTree.majority(y), DecisionTree.every(p));
            need(read[0] == n + (long) p * n * (n - 1), "one node does not read n + p n (n - 1) labels");
        }

        // 7. the depth chosen on validation rows
        int shallower = 0, deeper = 0;
        for (int trial = 0; trial < 300; trial++) {
            int n = 12 + r.nextInt(20), held = n / 3, deepest = 4;
            double[][] x = data(r, n, 2, 6);
            int[] y = new int[n];
            for (int i = 0; i < n; i++) y[i] = (x[i][0] > 2 && x[i][1] > 2) ^ r.nextInt(8) == 0 ? 1 : 0;
            long seed = r.nextInt(100000);
            int[][] part = TrainValTest.trainValTest(n, held, 0, seed);
            double[][] tx = new double[part[0].length][];
            int[] ty = new int[part[0].length];
            for (int i = 0; i < part[0].length; i++) {
                tx[i] = x[part[0][i]];
                ty[i] = y[part[0][i]];
            }
            int want = 0, fewest = Integer.MAX_VALUE;
            for (int d = 0; d <= deepest; d++) {
                DecisionTree.Node tree = DecisionTree.decisionTree(tx, ty, d);
                walk(tree, tx, ty, DecisionTree.all(ty.length), d);
                int wrong = 0;
                for (int row : part[1]) if (follow(tree, x[row]) != y[row]) wrong++;
                if (wrong < fewest) {
                    fewest = wrong;
                    want = d;
                }
            }
            int got = DecisionTree.chooseDepth(x, y, deepest, held, seed);
            need(got == want, "chooseDepth is not the first depth with the fewest validation mistakes");
            if (got < deepest) shallower++;
            if (got > 0) deeper++;
        }
        need(shallower > 0 && deeper > 0, "every chosen depth was the same end: the check says little");

        // 8. memorising
        int rows = 200;
        double[][] line = new double[rows][1];
        int[] coin = labels(r, rows, 2);
        for (int i = 0; i < rows; i++) line[i][0] = i;
        DecisionTree.Node all = DecisionTree.decisionTree(line, coin, rows);
        int seen = 0, fresh = 0;
        for (int i = 0; i < rows; i++) {
            if (follow(all, line[i]) != coin[i]) seen++;
            if (follow(all, line[i]) != r.nextInt(2)) fresh++;
        }
        need(seen == 0, "a tree with no real depth limit missed a training row on a line");
        need(Math.abs((double) fresh / rows - 0.5) <= 6 * Math.sqrt(0.25 / rows), "fresh coin labels are not wrong half the time");

        // 9. the page's rows
        double[][] x = {{1, 1}, {1, 3}, {1, 4}, {2, 4}, {3, 1}, {4, 2}, {3, 3}, {4, 4}, {5, 3}};
        int[] y = {0, 0, 0, 0, 0, 0, 1, 1, 1};
        int[] nine = DecisionTree.all(9);
        BigInteger[] top = unsplit(y, nine);
        need(Math.round((log2(top[0]) - log2(top[1])) / 9 * 1000) == 918, "3 yes in 9 is not 0.918 bits");
        boolean[] first = new boolean[9], second = new boolean[9];
        for (int i = 0; i < 9; i++) {
            first[i] = x[i][0] <= 2.5;
            second[i] = x[i][1] <= 2.5;
        }
        need(Math.round(bits(top, left(y, nine, first), 9) * 1000) == 379, "asking x1 does not remove 0.379 bits");
        need(Math.round(bits(top, left(y, nine, second), 9) * 1000) == 252, "asking x2 does not remove 0.252 bits");
        for (boolean[] q : questions(x, nine)) need(compare(left(y, nine, first), left(y, nine, q)) <= 0, "some question beats x1 <= 2.5");
        int[] lowSide = pick(nine, first, true), highSide = pick(nine, first, false);
        need(lowSide.length == 4 && common(y, lowSide) == 0 && compare(unsplit(y, lowSide), new BigInteger[] {BigInteger.ONE, BigInteger.ONE}) == 0
                && java.util.Arrays.stream(lowSide).allMatch(i -> y[i] == 0), "the left side is not 4 rows, all no");
        BigInteger[] five = unsplit(y, highSide);
        need(highSide.length == 5 && Math.round((log2(five[0]) - log2(five[1])) / 5 * 1000) == 971, "the right side does not hold 0.971 bits");
        DecisionTree.Node tree = DecisionTree.decisionTree(x, y, 9);
        walk(tree, x, y, nine, 9);
        need(tree.feature == 0 && tree.cut == 2.5 && tree.left.feature < 0 && tree.right.feature == 1 && tree.right.cut == 2.5
                && tree.right.left.feature < 0 && tree.right.right.feature < 0, "the tree of the nine rows is not x1 then x2 at 2.5");
        for (double a = 0; a <= 6; a += 0.25) {
            for (double b = 0; b <= 6; b += 0.25) {
                need(follow(tree, new double[] {a, b}) == (a > 2.5 && b > 2.5 ? 1 : 0), "the tree is not the corner box");
            }
        }
        // (3, 3) is halfway between the noes (2, 4) and (4, 2): a line's score there is the average of theirs
        for (int j = 0; j < 2; j++) need(2 * x[6][j] == x[3][j] + x[5][j], "(3, 3) is not halfway between (2, 4) and (4, 2)");

        System.out.println("OK B-decision-tree checks=" + checks);
        if (args.length > 0) {
            System.out.println("trees that ask " + asked + ", stalled with mixed labels " + stalled + ", unweighted gain worse " + unweightedWorse);
            System.out.println("depth chosen below the deepest " + shallower + ", above none " + deeper + "; fresh coin error " + (double) fresh / rows);
        }
    }
}
