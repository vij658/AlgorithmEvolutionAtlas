// V1 · 2026-12-23 16:09 CST
import atlas.Boosting;
import atlas.DecisionTree;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.util.Random;

/**
 * Referee for B-boosting. The second model replays every stage in exact fractions: the class's tree
 * must be a best greedy tree for the exact residuals, and the loop must add eta times that tree.
 * Every bound was derived before the first run.
 *  1. the start is the mean; at every stage each question of the tree lowers the squared error and
 *     no question lowers it more (within 1e-9 of it, the rounding of equal questions), a leaf stands
 *     at the depth limit or where nothing lowers it, and answers the mean residual of its rows. One
 *     case is left open: where the residuals of a node are exactly equal, the class's rounded values
 *     differ in the last bits and the grower may still ask a question that changes nothing;
 *  2. predict() and errors() equal the replay (1e-9), and M trees of the given depth are built;
 *  3. exactly: adding eta times the tree changes the sum of squared residuals by
 *     -(2 eta - eta^2) sum h^2, so training error never rises for eta in (0, 2) and does rise at 5/2;
 *  4. residuals() is y - guess within 16 u (|guess| + |y| + 1)^2;
 *  5. beyond the data each input answers as at its edge, bit for bit;
 *  6. a sum of one-question trees has f(0,0) + f(1,1) = f(0,1) + f(1,0) (rounding only), so XOR is
 *     out of reach and the class stays at 0.5; two-question trees on AND break the identity;
 *  7. noise only, trees deep enough for every row, eta = 1/2: the fit is y - 2^-k (y - mean), so
 *     training error falls fourfold a stage while the error on fresh noise, 1 + mean F^2, rises;
 *  8. the numbers of the page from the replay: 2.5, -1.5 and 1.5, 3.25, 0.81, 0.39, the tie, 0.199,
 *     0.25 for one question and 5.27 at x = 10.
 */
public class BkBoosting {
    static final double U = 0x1p-53;
    static long checks = 0;
    static int noiseQuestions = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-boosting " + why);
            System.exit(1);
        }
    }

    static final class Q {
        final BigInteger n, d;

        Q(BigInteger n, BigInteger d) {
            if (d.signum() < 0) {
                n = n.negate();
                d = d.negate();
            }
            BigInteger g = n.gcd(d);
            if (g.signum() == 0) g = BigInteger.ONE;
            this.n = n.divide(g);
            this.d = d.divide(g);
        }

        static Q of(long v) { return new Q(BigInteger.valueOf(v), BigInteger.ONE); }
        static Q of(long v, long d) { return new Q(BigInteger.valueOf(v), BigInteger.valueOf(d)); }
        Q add(Q o) { return new Q(n.multiply(o.d).add(o.n.multiply(d)), d.multiply(o.d)); }
        Q sub(Q o) { return new Q(n.multiply(o.d).subtract(o.n.multiply(d)), d.multiply(o.d)); }
        Q mul(Q o) { return new Q(n.multiply(o.n), d.multiply(o.d)); }
        Q div(Q o) { return new Q(n.multiply(o.d), d.multiply(o.n)); }
        int cmp(Q o) { return n.multiply(o.d).compareTo(o.n.multiply(d)); }
        boolean same(Q o) { return n.equals(o.n) && d.equals(o.d); }
        double val() { return new BigDecimal(n).divide(new BigDecimal(d), MathContext.DECIMAL64).doubleValue(); }
    }

    static Q sum(Q[] t, int[] rows) {
        Q s = Q.of(0);
        for (int r : rows) s = s.add(t[r]);
        return s;
    }

    /** The sum of squared misses of the rows round their mean. */
    static Q spread(Q[] t, int[] rows) {
        Q s = Q.of(0), ss = Q.of(0);
        for (int r : rows) {
            s = s.add(t[r]);
            ss = ss.add(t[r].mul(t[r]));
        }
        return ss.sub(s.mul(s).div(Q.of(rows.length)));
    }

    static int[] side(double[][] x, int[] rows, int j, double cut, boolean low) {
        int k = 0;
        for (int r : rows) if (x[r][j] <= cut == low) k++;
        int[] out = new int[k];
        int o = 0;
        for (int r : rows) if (x[r][j] <= cut == low) out[o++] = r;
        return out;
    }

    /** The smallest spread any question x_j <= v leaves (null when there is no question). */
    static Q best(double[][] x, Q[] t, int[] rows) {
        Q best = null;
        for (int j = 0; j < x[0].length; j++) {
            for (int r : rows) {
                int[] a = side(x, rows, j, x[r][j], true), b = side(x, rows, j, x[r][j], false);
                if (b.length == 0) continue;
                Q left = spread(t, a).add(spread(t, b));
                if (best == null || left.cmp(best) < 0) best = left;
            }
        }
        return best;
    }

    /** Check 1 for one node; leaf[r] gets the exact mean residual of the leaf that row r reaches. */
    static void walk(DecisionTree.Node node, double[][] x, Q[] t, int[] rows, int depth, Q[] leaf) {
        Q here = spread(t, rows), best = best(x, t, rows);
        double slack = 1e-9 * (1 + here.val());
        if (node.feature < 0) {
            Q mean = sum(t, rows).div(Q.of(rows.length));
            need(depth == 0 || best == null || here.sub(best).val() <= slack, "a leaf although a question still lowers the error");
            need(Math.abs(node.value - mean.val()) <= 1e-9 * (1 + Math.abs(mean.val())), "a leaf does not answer the mean residual");
            for (int r : rows) leaf[r] = mean;
            return;
        }
        need(depth > 0, "a tree deeper than asked");
        int[] a = side(x, rows, node.feature, node.cut, true), b = side(x, rows, node.feature, node.cut, false);
        need(a.length > 0 && b.length > 0, "a question with an empty side");
        Q mine = spread(t, a).add(spread(t, b));
        if (here.n.signum() == 0) {
            noiseQuestions++;            // equal residuals: the class's floats differ by rounding only
        } else {
            need(mine.cmp(here) < 0, "a question that does not lower the squared error");
        }
        need(mine.sub(best).val() <= slack, "a question that another one beats");
        walk(node.left, x, t, a, depth - 1, leaf);
        walk(node.right, x, t, b, depth - 1, leaf);
    }

    static Q square(Q[] t) {
        Q s = Q.of(0);
        for (Q v : t) s = s.add(v.mul(v));
        return s;
    }

    static double[] d(long[] v) {
        double[] out = new double[v.length];
        for (int i = 0; i < v.length; i++) out[i] = v[i];
        return out;
    }

    static double[][] d(long[][] v) {
        double[][] out = new double[v.length][];
        for (int i = 0; i < v.length; i++) out[i] = d(v[i]);
        return out;
    }

    /** Replays a model in fractions, checking it; returns the exact residuals after the last tree. */
    static Q[] replay(Boosting.Model m, double[][] x, long[] y, int depth, Q eta) {
        int n = y.length;
        int[] rows = DecisionTree.all(n);
        Q total = Q.of(0);
        for (long v : y) total = total.add(Q.of(v));
        Q start = total.div(Q.of(n));
        need(Math.abs(m.start - start.val()) <= 1e-12 * (1 + Math.abs(start.val())), "the first guess is not the mean");
        Q[] r = new Q[n];
        for (int i = 0; i < n; i++) r[i] = Q.of(y[i]).sub(start);
        double[] errors = Boosting.errors(m, x, d(y));
        need(errors.length == m.trees.size() + 1, "errors() does not list the error after each tree");
        need(Math.abs(errors[0] - square(r).div(Q.of(n)).val()) <= 1e-9 * (1 + errors[0]), "the error before the first tree is not the replay's");
        for (int s = 0; s < m.trees.size(); s++) {
            Q[] h = new Q[n];
            walk(m.trees.get(s), x, r, rows, depth, h);
            Q before = square(r), hh = square(h);
            Q[] next = new Q[n];
            for (int i = 0; i < n; i++) next[i] = r[i].sub(eta.mul(h[i]));
            Q factor = Q.of(2).mul(eta).sub(eta.mul(eta));
            need(square(next).sub(before).same(Q.of(0).sub(factor.mul(hh))), "the change is not -(2 eta - eta^2) sum h^2");
            r = next;
            need(Math.abs(errors[s + 1] - square(r).div(Q.of(n)).val()) <= 1e-9 * (1 + errors[s + 1]), "errors() is not the replay's error");
            if (factor.cmp(Q.of(0)) > 0) need(errors[s + 1] <= errors[s] + 1e-9 * (1 + errors[s]), "training error rose with eta in (0, 2)");
            else if (hh.cmp(Q.of(0)) > 0) need(errors[s + 1] > errors[s], "eta above 2 did not raise the error");
        }
        for (int i = 0; i < n; i++) {
            Q fit = Q.of(y[i]).sub(r[i]);
            need(Math.abs(Boosting.predict(m, x[i]) - fit.val()) <= 1e-9 * (1 + Math.abs(fit.val())), "predict() is not the replay");
        }
        return r;
    }

    static int height(DecisionTree.Node node) {
        return node.feature < 0 ? 0 : 1 + Math.max(height(node.left), height(node.right));
    }

    static double largestLeaf(DecisionTree.Node node) {
        return node.feature < 0 ? Math.abs(node.value) : Math.max(largestLeaf(node.left), largestLeaf(node.right));
    }

    /** f(0,0) + f(1,1) - f(0,1) - f(1,0). */
    static double cross(Boosting.Model m) {
        return Boosting.predict(m, new double[] {0, 0}) + Boosting.predict(m, new double[] {1, 1})
                - Boosting.predict(m, new double[] {0, 1}) - Boosting.predict(m, new double[] {1, 0});
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        long[][] etas = {{1, 4}, {1, 2}, {1, 1}, {3, 2}, {7, 4}, {5, 2}};

        // 1 to 3 and 5. random small data replayed in fractions
        for (int trial = 0; trial < 600; trial++) {
            int n = 2 + r.nextInt(8), p = 1 + r.nextInt(2), stages = 1 + r.nextInt(5), depth = 1 + r.nextInt(3);
            long[][] e = {etas[r.nextInt(etas.length)]};
            double rate = (double) e[0][0] / e[0][1];
            long[][] xl = new long[n][p];
            long[] y = new long[n];
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < p; j++) xl[i][j] = r.nextInt(7);
                y[i] = r.nextInt(15) - 5;
            }
            double[][] x = d(xl);
            Boosting.Model m = Boosting.boosting(x, d(y), stages, depth, rate);
            need(m.trees.size() == stages && m.rate == rate, "not the number of trees or the step asked for");
            for (DecisionTree.Node tree : m.trees) need(height(tree) <= depth, "a tree with more questions than asked");
            replay(m, x, y, depth, Q.of(e[0][0], e[0][1]));
            for (int probe = 0; probe < 5; probe++) {
                double[] far = new double[p], edge = new double[p];
                for (int j = 0; j < p; j++) {
                    far[j] = (r.nextInt(2000) - 1000) + r.nextDouble();
                    double lo = x[0][j], hi = x[0][j];
                    for (double[] row : x) {
                        lo = Math.min(lo, row[j]);
                        hi = Math.max(hi, row[j]);
                    }
                    edge[j] = Math.max(lo, Math.min(hi, far[j]));
                }
                need(Boosting.predict(m, far) == Boosting.predict(m, edge), "beyond the data the answer is not the edge's");
            }
        }

        // 4. the residual is the slope of the squared loss
        for (int trial = 0; trial < 20000; trial++) {
            double[] guess = {100 * r.nextGaussian(), r.nextGaussian()}, y = {100 * r.nextGaussian(), r.nextInt(5)};
            double[] left = Boosting.residuals(guess, y);
            for (int i = 0; i < 2; i++) {
                double size = Math.abs(guess[i]) + Math.abs(y[i]) + 1;
                need(Math.abs(left[i] - (y[i] - guess[i])) <= 16 * U * size * size, "residuals() is not y - guess");
            }
        }

        // 6. one-question trees add one-feature effects
        double[][] square = {{0, 0}, {0, 1}, {1, 0}, {1, 1}};
        for (int trial = 0; trial < 500; trial++) {
            int n = 4 + r.nextInt(6), stages = 1 + r.nextInt(8);
            double[][] x = new double[n][];
            double[] y = new double[n];
            for (int i = 0; i < n; i++) {
                x[i] = square[i < 4 ? i : r.nextInt(4)];
                y[i] = r.nextInt(11);
            }
            Boosting.Model m = Boosting.boosting(x, y, stages, 1, 0.5);
            double size = Math.abs(m.start);
            for (DecisionTree.Node tree : m.trees) size += 0.5 * largestLeaf(tree);
            need(Math.abs(cross(m)) <= 8 * (stages + 2) * U * size, "one-question trees do not add up");
        }
        double[] parity = {0, 1, 1, 0};
        Boosting.Model flat = Boosting.boosting(square, parity, 50, 1, 0.5);
        for (double[] corner : square) need(Boosting.predict(flat, corner) == 0.5, "one-question trees moved on XOR");
        for (double error : Boosting.errors(flat, square, parity)) need(error == 0.25, "the XOR error moved from 0.25");
        need(parity[0] + parity[3] != parity[1] + parity[2], "XOR satisfies the identity: the check says nothing");
        Boosting.Model both = Boosting.boosting(square, new double[] {0, 0, 0, 1}, 20, 2, 0.5);
        need(Math.abs(cross(both) - 1) < 1e-3, "two-question trees on AND keep the one-question identity");

        // 7. noise only: more trees, lower training error, higher error on fresh noise
        int n = 40, stages = 10;
        double[][] line = new double[n][1];
        double[] noise = new double[n];
        double mean = 0;
        for (int i = 0; i < n; i++) {
            line[i][0] = i;
            noise[i] = r.nextGaussian();
            mean += noise[i] / n;
        }
        Boosting.Model deep = Boosting.boosting(line, noise, stages, n, 0.5);
        double[] train = Boosting.errors(deep, line, noise);
        double fresh = 0, first = 0;
        for (int k = 0; k <= stages; k++) {
            Boosting.Model cut = Boosting.boosting(line, noise, k, n, 0.5);
            double expected = 1;
            for (int i = 0; i < n; i++) {
                double f = Boosting.predict(cut, line[i]);
                need(Math.abs(f - (noise[i] - Math.pow(0.5, k) * (noise[i] - mean))) <= 1e-9, "the deep fit is not y - 2^-k (y - mean)");
                expected += f * f / n;
            }
            need(Math.abs(train[k] - train[0] * Math.pow(0.25, k)) <= 1e-9 * train[0], "training error does not fall fourfold a tree");
            if (k > 0) need(expected > fresh && train[k] < train[k - 1], "fresh error did not rise while training error fell");
            else first = expected;
            fresh = expected;
        }
        need(fresh - first > 0.5 * train[0], "the fresh error barely rose: the check says nothing");

        // 8. the page's four points
        double[][] four = {{1}, {2}, {3}, {4}};
        long[] y = {2, 3, 5, 6};
        Boosting.Model m = Boosting.boosting(four, d(y), 3, 1, 0.5);
        replay(m, four, y, 1, Q.of(1, 2));
        double[] e = Boosting.errors(m, four, d(y));
        Q[] t = {Q.of(-2), Q.of(-1), Q.of(1), Q.of(2)};
        need(m.start == 4 && e[0] == 2.5, "the first guess is not 4 with error 2.5");
        need(m.trees.get(0).cut == 2.5 && m.trees.get(0).left.value == -1.5 && m.trees.get(0).right.value == 1.5, "the first stump is not 2.5: -1.5 and 1.5");
        need(Math.abs(Boosting.predict(Boosting.boosting(four, d(y), 1, 1, 0.5), four[0]) - 3.25) <= 1e-12, "F1(1) is not 3.25");
        need(Math.abs(e[1] - 13.0 / 16) <= 1e-12 && m.trees.get(1).cut == 2.5 && Math.abs(e[2] - 25.0 / 64) <= 1e-12, "not 0.81 and then 0.39 at the same cut");
        need(m.trees.get(2).cut == 1.5 && Math.abs(e[3] - 51.0 / 256) <= 1e-12, "the third stump is not at 1.5 with 0.199");
        Q[] third = replay(Boosting.boosting(four, d(y), 2, 1, 0.5), four, y, 1, Q.of(1, 2));
        int[] one = {0}, rest = {1, 2, 3}, two = {0, 1}, last = {2, 3}, three = {0, 1, 2}, end = {3};
        Q at15 = spread(third, one).add(spread(third, rest)), at25 = spread(third, two).add(spread(third, last));
        Q at35 = spread(third, three).add(spread(third, end));
        need(at15.same(at35) && at15.cmp(at25) < 0, "no tie between the cuts at 1.5 and 3.5");
        need(best(four, t, DecisionTree.all(4)).div(Q.of(4)).same(Q.of(1, 4)), "the best single question does not leave 0.25");
        double at10 = Boosting.predict(m, new double[] {10}), at4 = Boosting.predict(m, new double[] {4});
        need(at10 == at4 && Math.abs(at4 - 253.0 / 48) <= 1e-12 && Math.round(at4 * 100) == 527, "not 5.27 at x = 10 as at x = 4");

        System.out.println("OK B-boosting checks=" + checks);
        if (args.length > 0) {
            System.out.println("errors " + java.util.Arrays.toString(e) + ", at 10: " + at10);
            System.out.println("questions asked on rounding noise: " + noiseQuestions);
            System.out.println("noise: training " + train[0] + " -> " + train[stages] + ", fresh " + first + " -> " + fresh);
        }
    }
}
