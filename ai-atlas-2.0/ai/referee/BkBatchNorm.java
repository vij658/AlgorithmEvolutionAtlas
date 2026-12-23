// V1 · 2026-12-23 16:07 CST
import atlas.BatchNorm;
import atlas.SeededRandomness;
import java.util.Random;

/**
 * Referee for B-batch-norm. The second model works from exact whole-number sums: for a column z of
 * m whole numbers with S = sum z and Q = sum (m z - S)^2, the scaled value is (m z_i - S) / sqrt(Q / m)
 * when eps = 0; and the slopes come from the explicit Jacobian
 * d xhat_i / d z_k = (delta_ik - 1/m - xhat_i xhat_k / m) / s, multiplied out entry by entry,
 * not from the page's folded formula. Batches have m a power of two, so means and variances of
 * small whole numbers are exact in doubles. Every bound was derived before the first run.
 *  1. normalise with eps = 0 equals the exact value within 4 u |xhat| (one square root and one
 *     division, each rounded once; the mean and variance are exact); each column then has mean 0
 *     and mean square 1 within (2 m + 8) u;
 *  2. batchNorm with gamma = sqrt(var + eps) and beta = mean gives the batch back within
 *     8 u (|z| + |mean|);
 *  3. backward equals the Jacobian product within 2 gamma(2 m + 16) A_k, where A_k is the same sum
 *     taken with absolute values; each column of dx sums to 0 (shifting a column does not change
 *     xhat) and, when eps = 0, has zero dot product with xhat (nor does stretching it; with eps > 0
 *     stretching does change xhat, so that test is left out), within 4 gamma(2 m + 16) times the
 *     absolute sums; a slope with the two correction terms left out fails the sum test, so the
 *     check can fail;
 *  4. a batch of one row with eps = 1e-5 gives exactly beta for any input: two different rows give
 *     the same output;
 *  5. running: with m = 1/2 and whole numbers the update is exact; k steps toward a constant c leave
 *     c + (1 - m)^k (kept - c) within 4 k u (|kept| + |c|);
 *  6. atTest on a row with the batch's own mean and variance equals that row of batchNorm within
 *     4 u |gamma xhat| + 2 u |y|;
 *  7. batchOf returns rows of x itself, as many as asked, the same for the same seed;
 *  8. the worked numbers for 1, 2, 3, 6: mean 3 and variance 3.5 exactly, the 6 scales to
 *     3 / sqrt(3.5) = 1.6035674514745464 within 1e-12, and a batch of one row gives 0.
 */
public class BkBatchNorm {
    static final double U = 0x1p-53;
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-batch-norm " + why);
            System.exit(1);
        }
    }

    static double gamma(int n) {
        return n * U / (1 - n * U);
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        int[] sizes = {2, 4, 8, 16};

        for (int trial = 0; trial < 20000; trial++) {
            int m = sizes[r.nextInt(4)], n = 1 + r.nextInt(4);
            long[][] z = new long[m][n];
            double[][] zd = new double[m][n];
            for (int i = 0; i < m; i++) for (int j = 0; j < n; j++) {
                z[i][j] = r.nextInt(17) - 8;
                zd[i][j] = z[i][j];
            }
            boolean flat = false;
            long[] sum = new long[n], q = new long[n];
            for (int j = 0; j < n; j++) {
                for (int i = 0; i < m; i++) sum[j] += z[i][j];
                for (int i = 0; i < m; i++) q[j] += (m * z[i][j] - sum[j]) * (m * z[i][j] - sum[j]);
                if (q[j] == 0) flat = true;
            }
            if (flat) continue;

            // 1. the scaled values against the exact ones
            double[][] xh = BatchNorm.normalise(zd, 0);
            for (int j = 0; j < n; j++) {
                double meanX = 0, meanSq = 0;
                for (int i = 0; i < m; i++) {
                    double exact = (m * z[i][j] - sum[j]) / Math.sqrt(q[j] / (double) m);
                    need(Math.abs(xh[i][j] - exact) <= 4 * U * Math.abs(exact), "xhat is not the exact scaled value");
                    meanX += xh[i][j] / m;
                    meanSq += xh[i][j] * xh[i][j] / m;
                }
                need(Math.abs(meanX) <= (2 * m + 8) * U * Math.sqrt(m), "a scaled column does not have mean 0");
                need(Math.abs(meanSq - 1) <= (2 * m + 8) * U, "a scaled column does not have mean square 1");
            }

            // 2. gamma = s and beta = mean give the batch back
            double eps = r.nextBoolean() ? 0 : 0.25;
            double[] g = new double[n], b = new double[n];
            for (int j = 0; j < n; j++) {
                double mean = sum[j] / (double) m, var = q[j] / ((double) m * m * m);
                g[j] = Math.sqrt(var + eps);
                b[j] = mean;
            }
            double[][] back = BatchNorm.batchNorm(zd, g, b, eps);
            for (int i = 0; i < m; i++) for (int j = 0; j < n; j++)
                need(Math.abs(back[i][j] - zd[i][j]) <= 8 * U * (Math.abs(zd[i][j]) + Math.abs(b[j])),
                        "gamma = s and beta = mean do not give the input back");

            // 3. backward against the explicit Jacobian
            double[] gam = new double[n];
            double[][] dy = new double[m][n];
            for (int j = 0; j < n; j++) gam[j] = r.nextGaussian();
            for (int i = 0; i < m; i++) for (int j = 0; j < n; j++) dy[i][j] = r.nextGaussian();
            double[][] dx = BatchNorm.backward(zd, gam, eps, dy);
            double[][] xe = BatchNorm.normalise(zd, eps);
            double gm = gamma(2 * m + 16);
            for (int j = 0; j < n; j++) {
                double s = Math.sqrt(q[j] / ((double) m * m * m) + eps);
                double colSum = 0, colAbs = 0, dot = 0, dotAbs = 0;
                for (int k = 0; k < m; k++) {
                    double jac = 0, abs = 0;
                    for (int i = 0; i < m; i++) {
                        double entry = ((i == k ? 1 : 0) - 1.0 / m - xe[i][j] * xe[k][j] / m) / s;
                        double entryAbs = ((i == k ? 1 : 0) + 1.0 / m + Math.abs(xe[i][j] * xe[k][j]) / m) / s;
                        jac += gam[j] * dy[i][j] * entry;
                        abs += Math.abs(gam[j] * dy[i][j]) * entryAbs;
                    }
                    need(Math.abs(dx[k][j] - jac) <= 2 * gm * abs * (1 + gm), "backward is not the Jacobian product");
                    colSum += dx[k][j];
                    colAbs += abs;
                    dot += dx[k][j] * xe[k][j];
                    dotAbs += abs * Math.abs(xe[k][j]);
                }
                need(Math.abs(colSum) <= 4 * gm * colAbs, "a column of dx does not sum to 0");
                if (eps == 0) need(Math.abs(dot) <= 4 * gm * dotAbs, "a column of dx is not at right angles to xhat");
                // the broken slope: gamma / s times dy, with no correction terms
                double brokenSum = 0;
                for (int k = 0; k < m; k++) brokenSum += gam[j] / s * dy[k][j];
                double dySum = 0;
                for (int k = 0; k < m; k++) dySum += dy[k][j];
                if (Math.abs(dySum) > 1e-3) need(Math.abs(brokenSum) > 4 * gm * colAbs, "the sum test cannot fail");
            }

            // 6. test time with the batch's own statistics
            double[] gg = new double[n], bb = new double[n], mu = new double[n], var = new double[n];
            for (int j = 0; j < n; j++) {
                gg[j] = r.nextGaussian();
                bb[j] = r.nextGaussian();
                mu[j] = sum[j] / (double) m;
                var[j] = q[j] / ((double) m * m * m);
            }
            double[][] y = BatchNorm.batchNorm(zd, gg, bb, eps);
            double[][] xs = BatchNorm.normalise(zd, eps);
            for (int i = 0; i < m; i++) {
                double[] t = BatchNorm.atTest(zd[i], mu, var, gg, bb, eps);
                for (int j = 0; j < n; j++)
                    need(Math.abs(t[j] - y[i][j]) <= 4 * U * Math.abs(gg[j] * xs[i][j]) + 2 * U * Math.abs(y[i][j]),
                            "test time does not match the batch's own scaling");
            }
        }

        // 4. a batch of one row
        double[] beta = {0.75, -2};
        double[][] one = BatchNorm.batchNorm(new double[][] {{5, 9}}, new double[] {3, 4}, beta, 1e-5);
        double[][] other = BatchNorm.batchNorm(new double[][] {{-7, 1e6}}, new double[] {3, 4}, beta, 1e-5);
        need(one[0][0] == beta[0] && one[0][1] == beta[1], "a batch of one row does not give beta");
        need(other[0][0] == one[0][0] && other[0][1] == one[0][1], "two single rows gave different outputs");

        // 5. running averages
        double[] kept = {4, -6};
        double[] r1 = BatchNorm.running(kept, new double[] {8, 2}, 0.5);
        need(r1[0] == 6 && r1[1] == -2, "the running update is not (1 - m) kept + m seen");
        for (int trial = 0; trial < 1000; trial++) {
            double k0 = r.nextGaussian() * 10, c = r.nextGaussian() * 10, mom = 0.01 + 0.98 * r.nextDouble();
            int steps = 1 + r.nextInt(200);
            double[] k = {k0};
            for (int s = 0; s < steps; s++) k = BatchNorm.running(k, new double[] {c}, mom);
            double want = c + Math.pow(1 - mom, steps) * (k0 - c);
            need(Math.abs(k[0] - want) <= 4 * steps * U * (Math.abs(k0) + Math.abs(c)) + 4 * U * Math.abs(c),
                    "the running average does not close in geometrically");
        }

        // 7. batchOf
        double[][] x = new double[10][];
        for (int i = 0; i < 10; i++) x[i] = new double[] {i};
        double[][] bt = BatchNorm.batchOf(new SeededRandomness(99L), x, 6);
        double[][] bt2 = BatchNorm.batchOf(new SeededRandomness(99L), x, 6);
        need(bt.length == 6, "batchOf does not give the size asked for");
        for (int i = 0; i < 6; i++) {
            boolean isRow = false;
            for (double[] row : x) if (row == bt[i]) isRow = true;
            need(isRow, "batchOf gave a row that is not a row of x");
            need(bt[i] == bt2[i], "batchOf gave another batch for the same seed");
        }

        // 8. the worked numbers
        double[][] col = {{1}, {2}, {3}, {6}};
        double[] mean = atlas.FeatureScaling.fit(col)[0];
        double[] v = BatchNorm.variances(col, mean);
        need(mean[0] == 3 && v[0] == 3.5, "the worked mean and variance are not 3 and 3.5");
        double six = BatchNorm.normalise(col, 0)[3][0];
        need(Math.abs(six - 1.6035674514745464) <= 1e-12, "the 6 does not scale to 1.6035674514745464");
        need(Math.abs(six - 3 / Math.sqrt(3.5)) <= 4 * U * six, "the 6 does not scale to 3 / sqrt(3.5)");
        need(BatchNorm.normalise(new double[][] {{5}}, 1e-5)[0][0] == 0, "a batch of one row does not give 0");

        System.out.println("OK B-batch-norm checks=" + checks);
        if (args.length > 0) System.out.println("the 6 scales to " + six);
    }
}
