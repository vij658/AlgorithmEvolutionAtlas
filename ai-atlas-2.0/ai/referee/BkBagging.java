// V1 · 2026-12-23 16:09 CST
import atlas.Bagging;
import atlas.DecisionTree;
import atlas.SeededRandomness;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;

/**
 * Referee for B-bagging. The second model writes out small worlds completely and reads the forest
 * from outside: with all labels different, a fully grown tree answers label i on row i exactly when
 * its sample held row i. Every bound was derived before the first run.
 *  1. the variance rule, exactly: B yes-or-no answers made alike by a hidden common chance (and,
 *     for rho below 0, balls drawn without putting back), all 2^B patterns written out; the average
 *     keeps the mean, and averageVariance equals its variance; forgetting rho sigma^2 does not;
 *  2. three voters wrong 3 in 10, through vote(): wrong 0.216 if independent, more if they copy
 *     one another; yet if all err together 1 time in 10 and else independently at 2 in 9, the pair
 *     correlation is 7/27 and the majority still does better than 0.216;
 *  3. leftOut(n) against all n^n samples for n up to 7 and against (999/1000)^1000;
 *  4. resample(): every row equally often, the rows missed as often as the exact mean says (6 sd);
 *     someOf(): m different features, every set equally often (6 sd);
 *  5. vote() and disagreement() on forests of hand-made leaves, every pattern of answers;
 *  6. fully grown trees on 60 rows: a row left out answers the label of a neighbour in the sample;
 *     the rows left out and each row's share of the trees fit (1 - 1/n)^n (6 sd);
 *  7. one useful feature of four, m per question: the root asks with chance m / 4, and so does each
 *     child of a root that asked, so the features are drawn afresh for every question (6 sd).
 * Left out: that random features lower rho, which the page states as a tendency.
 */
public class BkBagging {
    static final MathContext MC = new MathContext(40);
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-bagging " + why);
            System.exit(1);
        }
    }

    static long choose(int n, int k) {
        long c = 1;
        for (int i = 1; i <= k; i++) c = c * (n - k + i) / i;
        return c;
    }

    static long pow(long a, int e) {
        long p = 1;
        for (int i = 0; i < e; i++) p *= a;
        return p;
    }

    /** A leaf that answers v. */
    static DecisionTree.Node leaf(int v) {
        DecisionTree.Node node = new DecisionTree.Node();
        node.value = v;
        return node;
    }

    static double wrongMajority(double[] chance) {
        double wrong = 0;
        for (int pattern = 0; pattern < 8; pattern++) {
            DecisionTree.Node[] three = {leaf(pattern & 1), leaf((pattern >> 1) & 1), leaf((pattern >> 2) & 1)};
            if (Bagging.vote(three, new double[0]) == 1) wrong += chance[pattern];     // 1 = this voter errs
        }
        return wrong;
    }

    static double[] independent(double p) {
        double[] out = new double[8];
        for (int pattern = 0; pattern < 8; pattern++) {
            out[pattern] = 1;
            for (int v = 0; v < 3; v++) out[pattern] *= ((pattern >> v) & 1) == 1 ? p : 1 - p;
        }
        return out;
    }

    public static void main(String[] args) {
        // 1. the variance of an average of exchangeable answers
        int floorMatters = 0;
        for (int code = 1; code < 243; code++) {
            int[] w = new int[5];                                       // chance p = a/4 with weight w[a]
            int total = 0;
            for (int a = 0, c = code; a < 5; a++, c /= 3) total += w[a] = c % 3;
            for (int b = 1; b <= 6; b++) {
                long p1 = 0, p2 = 0;                                    // times 4 total and 16 total
                for (int a = 0; a < 5; a++) {
                    p1 += (long) w[a] * a;
                    p2 += (long) w[a] * a * a;
                }
                long first = 0, second = 0;                             // E[k] and E[k^2], times total 4^b
                for (int k = 0; k <= b; k++) {
                    long weight = 0;
                    for (int a = 0; a < 5; a++) weight += (long) w[a] * pow(a, k) * pow(4 - a, b - k);
                    first += choose(b, k) * weight * k;
                    second += choose(b, k) * weight * k * k;
                }
                long den = total * pow(4, b);
                double mean = (double) first / (den * b);
                double var = (double) (second * den - first * first) / ((double) den * den * b * b);
                long s2num = p1 * (4L * total - p1);                    // sigma^2 = pbar (1 - pbar), over 16 total^2
                if (s2num == 0) continue;
                double sigma2 = (double) s2num / (16.0 * total * total);
                double rho = (double) (p2 * total - p1 * p1) / s2num;
                need(Math.abs(mean - (double) p1 / (4 * total)) <= 1e-12, "the average does not keep the mean of one answer");
                need(Math.abs(Bagging.averageVariance(sigma2, rho, b) - var) <= 1e-12 * sigma2, "averageVariance is not the variance of the average");
                if (b > 1 && rho > 0) {
                    need(Math.abs(sigma2 / b - var) > 1e-6, "without the floor the formula still fits: check 1 cannot fail");
                    need(Bagging.averageVariance(sigma2, rho, 1000000) > rho * sigma2 * (1 - 1e-12), "more trees went below rho sigma^2");
                    floorMatters++;
                }
            }
        }
        need(floorMatters > 500, "too few correlated cases");
        for (int n = 2; n <= 9; n++) {                                  // without putting back: rho = -1/(n - 1)
            for (int k = 1; k < n; k++) {
                for (int b = 1; b <= n; b++) {
                    double first = 0, second = 0;
                    for (int j = 0; j <= Math.min(b, k); j++) {
                        if (b - j > n - k) continue;
                        double p = (double) choose(k, j) * choose(n - k, b - j) / choose(n, b);
                        first += p * j / b;
                        second += p * j * j / (b * b);
                    }
                    double sigma2 = (double) k * (n - k) / (n * n), rho = -1.0 / (n - 1);
                    need(Math.abs(Bagging.averageVariance(sigma2, rho, b) - (second - first * first)) <= 1e-12,
                            "averageVariance does not fit drawing without putting back");
                }
            }
        }
        need(Math.abs(Bagging.averageVariance(1, 0.3, 10) - 0.37) <= 1e-12 && Math.abs(Bagging.averageVariance(1, 0.3, 100) - 0.307) <= 1e-12,
                "not 0.37 for ten trees and 0.307 for a hundred");

        // 2. three voters
        double alone = wrongMajority(independent(0.3));
        need(Math.abs(alone - 0.216) <= 1e-12, "three independent voters are not wrong 0.216 of the time");
        for (double copy = 0.1; copy <= 1.001; copy += 0.1) {
            double[] chance = independent(0.3);
            for (int i = 0; i < 8; i++) chance[i] *= 1 - copy;
            chance[7] += copy * 0.3;
            chance[0] += copy * 0.7;
            need(wrongMajority(chance) > alone + 1e-9, "voters who copy one another do not do worse");
        }
        double[] shock = independent(2.0 / 9);
        for (int i = 0; i < 8; i++) shock[i] *= 0.9;
        shock[7] += 0.1;
        double each = 0, pair = 0;
        for (int i = 0; i < 8; i++) {
            if ((i & 1) == 1) each += shock[i];
            if ((i & 3) == 3) pair += shock[i];
        }
        double corr = (pair - each * each) / (each * (1 - each)), together = wrongMajority(shock);
        need(Math.abs(each - 0.3) <= 1e-12 && Math.abs(corr - 7.0 / 27) <= 1e-12, "the shared-error voters are not 0.3 wrong with correlation 7/27");
        need(Math.abs(together - 1557.0 / 7290) <= 1e-12 && together < alone, "shared errors did not leave the majority below 0.216 here");

        // 3. the chance a sample misses a row
        for (int n = 1; n <= 7; n++) {
            long without = 0;
            int[] draw = new int[n];
            for (long code = 0; code < pow(n, n); code++) {
                boolean seen = false;
                long c = code;
                for (int i = 0; i < n; i++, c /= n) seen |= (draw[i] = (int) (c % n)) == 0;
                if (!seen) without++;
            }
            need(without == pow(n - 1, n), "the count of samples without row 0 is not (n - 1)^n");
            need(Math.abs(Bagging.leftOut(n) - (double) without / pow(n, n)) <= 4 * n * 0x1p-53, "leftOut is not the share of samples that miss a row");
        }
        double q1000 = new BigDecimal(BigInteger.valueOf(999).pow(1000)).divide(new BigDecimal(BigInteger.valueOf(1000).pow(1000)), MC).doubleValue();
        need(Math.abs(Bagging.leftOut(1000) - q1000) <= 1e-12 && Math.round(q1000 * 1000) == 368, "not 0.368 for 1000 rows");

        // 4. the random draws
        SeededRandomness rand = new SeededRandomness(12345L);
        int n = 50, times = 4000;
        long[] hits = new long[n];
        long missed = 0;
        for (int t = 0; t < times; t++) {
            boolean[] in = new boolean[n];
            int[] rows = Bagging.resample(n, rand);
            need(rows.length == n, "a sample that is not n rows");
            for (int row : rows) {
                need(row >= 0 && row < n, "a row that does not exist");
                hits[row]++;
                in[row] = true;
            }
            for (boolean b : in) if (!b) missed++;
        }
        for (long h : hits) need(Math.abs(h - times) <= 6 * Math.sqrt(times * (1 - 1.0 / n)), "a row is drawn too often or too seldom");
        double q = Math.pow(1 - 1.0 / n, n), one = n * q;
        double spread = one + n * (n - 1) * Math.pow(1 - 2.0 / n, n) - one * one;
        need(Math.abs((double) missed / times - one) <= 6 * Math.sqrt(spread / times), "samples do not miss rows as often as drawing with putting back does");
        int[] count = new int[64];
        int draws = 40000;
        for (int t = 0; t < draws; t++) {
            int[] some = Bagging.someOf(6, 3, rand);
            int set = 0;
            for (int f : some) set |= 1 << f;
            need(some.length == 3 && Integer.bitCount(set) == 3 && set < 64, "not 3 different features of 6");
            count[set]++;
        }
        for (int set = 0; set < 64; set++) {
            double want = Integer.bitCount(set) == 3 ? draws / 20.0 : 0;
            need(Math.abs(count[set] - want) <= 6 * Math.sqrt(draws * 0.05 * 0.95), "a set of features is drawn too often or too seldom");
        }
        need(Bagging.someOf(5, 5, rand).length == 5, "all the features are not all the features");

        // 5. votes and disagreement
        for (int b = 1; b <= 6; b++) {
            for (long code = 0; code < pow(3, b); code++) {
                DecisionTree.Node[] forest = new DecisionTree.Node[b];
                int[] said = new int[3];
                long c = code;
                int ones = 0;
                for (int t = 0; t < b; t++, c /= 3) {
                    int v = (int) (c % 3);
                    forest[t] = leaf(v);
                    said[v]++;
                    ones += v == 1 ? 1 : 0;
                }
                int best = 0;
                for (int v = 1; v < 3; v++) if (said[v] > said[best]) best = v;
                need(Bagging.vote(forest, new double[0]) == best, "vote is not the most common answer");
                if (said[2] == 0) {
                    double share = (double) ones / b;
                    need(Math.abs(Bagging.disagreement(forest, new double[0]) - share * (1 - share)) <= 1e-12, "disagreement is not the variance of the answers");
                }
            }
        }

        // 6. what a fully grown tree saw
        int rows = 60, trees = 400;
        double[][] line = new double[rows][1];
        int[] name = new int[rows];
        for (int i = 0; i < rows; i++) {
            line[i][0] = i;
            name[i] = i;
        }
        DecisionTree.Node[] forest = Bagging.bagging(line, name, trees, rows, 1, 12345L);
        need(forest.length == trees, "not the number of trees asked for");
        int[] kept = new int[rows];
        long out = 0;
        for (DecisionTree.Node tree : forest) {
            boolean[] in = new boolean[rows];
            for (int i = 0; i < rows; i++) in[i] = DecisionTree.predict(tree, line[i]) == i;
            for (int i = 0; i < rows; i++) {
                if (in[i]) {
                    kept[i]++;
                    continue;
                }
                out++;
                int left = i - 1, right = i + 1;
                while (left >= 0 && !in[left]) left--;
                while (right < rows && !in[right]) right++;
                double said = DecisionTree.predict(tree, line[i]);
                need((left >= 0 && said == left) || (right < rows && said == right), "a row left out does not answer a neighbour in the sample");
            }
        }
        double q60 = Math.pow(1 - 1.0 / rows, rows), mean = rows * q60;
        double var = mean + rows * (rows - 1) * Math.pow(1 - 2.0 / rows, rows) - mean * mean;
        need(Math.abs((double) out / trees - mean) <= 6 * Math.sqrt(var / trees), "the trees did not leave out (1 - 1/n)^n of the rows");
        for (int i = 0; i < rows; i++) need(Math.abs(kept[i] - trees * (1 - q60)) <= 6 * Math.sqrt(trees * q60 * (1 - q60)), "a row is in too many or too few trees");

        // 7. m of p features, drawn afresh for each question
        double[][] four = new double[rows][];
        for (int i = 0; i < rows; i++) four[i] = new double[] {i, 7, 7, 7};
        int many = 800;
        StringBuilder shares = new StringBuilder();
        for (int m = 1; m <= 4; m++) {
            DecisionTree.Node[] f = Bagging.bagging(four, name, many, rows, m, 1000L + m);
            int roots = 0, children = 0, childAsked = 0;
            for (DecisionTree.Node tree : f) {
                if (tree.feature < 0) continue;
                need(tree.feature == 0, "a question about a feature that never splits");
                roots++;
                for (DecisionTree.Node child : new DecisionTree.Node[] {tree.left, tree.right}) {
                    children++;
                    if (child.feature >= 0) childAsked++;
                }
            }
            double share = m / 4.0;
            if (m == 4) {
                need(roots == many && childAsked == children, "with every feature open some question was not asked");
            } else {
                need(Math.abs((double) roots / many - share) <= 6 * Math.sqrt(share * (1 - share) / many), "the root asks with another chance than m / p");
                double sd = Math.sqrt(share * (1 - share) / children);
                need(Math.abs((double) childAsked / children - share) <= 6 * sd, "below a root that asked, the chance is not m / p again");
                need(6 * sd < 1 - share, "too few children to tell a fresh draw from one draw a tree");
            }
            shares.append(' ').append(roots).append('/').append(many).append(',').append(childAsked).append('/').append(children);
        }

        System.out.println("OK B-bagging checks=" + checks);
        if (args.length > 0) {
            System.out.println("majority " + alone + ", with a shared error " + together + " at correlation " + corr);
            System.out.println("rows left out per tree " + (double) out / trees + " vs " + mean + "; roots and children asked" + shares);
        }
    }
}
