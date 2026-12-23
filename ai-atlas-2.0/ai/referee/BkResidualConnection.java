// V1 · 2026-12-23 16:12 CST
import atlas.ChainRule;
import atlas.ResidualConnection;
import java.util.Random;

/**
 * Referee for B-residual-connection. Second models: the block in exact whole numbers; the step's
 * slope measured by central differences; and the expansion of a product of (I + J_k) into the sum,
 * over every subset of blocks, of the product of their J_k, done in exact longs. Every bound was
 * derived before the first run.
 *  1. residualConnection on whole numbers equals x plus the exact relu network F(x); an F whose
 *     output has another size is refused; with F at zero the block is the identity, exactly;
 *  2. the Jacobian of a step against central differences, h = 2^-17: truncation at most
 *     h^2 |w_ij|^3 / 3 (tanh''' is at most 2 in size) plus rounding at most
 *     2 (n + 4) u (|x_i| + 1 + sum |w x|) / (2 h); the skip step's Jacobian is the plain one plus the
 *     identity, within u (1 + |entry|);
 *  3. for whole-number matrices J_1 .. J_d (d up to 5), the product of the (I + J_k) equals the sum
 *     over all 2^d subsets of the ordered products of their J_k, exactly; the empty subset is the
 *     identity, the path that skips every block; with every J_k = 0 the product is I, while the plain
 *     product is 0;
 *  4. chains: 0.1^10 is 1e-10 and 1.1^10 is 2.5937424601000023, within 1e-12 of the drills;
 *  5. the page's measured numbers for depthSlope(50, 16, 0.2, s, ...) with seeds 1 to 3: plain between
 *     1e-19 and 1e-15 (my reading of "near 1e-16 to 1e-18"), with the skip between 15 and 50.
 */
public class BkResidualConnection {
    static final double U = 0x1p-53;
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-residual-connection " + why);
            System.exit(1);
        }
    }

    static long[][] mul(long[][] a, long[][] b) {
        int n = a.length;
        long[][] c = new long[n][n];
        for (int i = 0; i < n; i++) for (int k = 0; k < n; k++) for (int j = 0; j < n; j++) c[i][j] += a[i][k] * b[k][j];
        return c;
    }

    static long[][] eye(int n) {
        long[][] e = new long[n][n];
        for (int i = 0; i < n; i++) e[i][i] = 1;
        return e;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);

        // 1. the block in whole numbers
        for (int trial = 0; trial < 20000; trial++) {
            int n = 1 + r.nextInt(5), hidden = 1 + r.nextInt(5);
            long[][] w1 = new long[hidden][n], w2 = new long[n][hidden];
            long[] b1 = new long[hidden], b2 = new long[n], x = new long[n];
            for (int i = 0; i < hidden; i++) {
                b1[i] = r.nextInt(7) - 3;
                for (int j = 0; j < n; j++) w1[i][j] = r.nextInt(7) - 3;
            }
            for (int i = 0; i < n; i++) {
                b2[i] = r.nextInt(7) - 3;
                x[i] = r.nextInt(7) - 3;
                for (int j = 0; j < hidden; j++) w2[i][j] = r.nextInt(7) - 3;
            }
            double[][][] w = new double[2][][];
            double[][] b = new double[2][];
            w[0] = new double[hidden][n];
            w[1] = new double[n][hidden];
            b[0] = new double[hidden];
            b[1] = new double[n];
            double[] xd = new double[n];
            for (int i = 0; i < hidden; i++) {
                b[0][i] = b1[i];
                for (int j = 0; j < n; j++) w[0][i][j] = w1[i][j];
            }
            for (int i = 0; i < n; i++) {
                b[1][i] = b2[i];
                xd[i] = x[i];
                for (int j = 0; j < hidden; j++) w[1][i][j] = w2[i][j];
            }
            double[] y = ResidualConnection.residualConnection("relu", w, b, xd);
            long[] h = new long[hidden];
            for (int i = 0; i < hidden; i++) {
                long s = b1[i];
                for (int j = 0; j < n; j++) s += w1[i][j] * x[j];
                h[i] = Math.max(0, s);
            }
            for (int i = 0; i < n; i++) {
                long f = b2[i];
                for (int j = 0; j < hidden; j++) f += w2[i][j] * h[j];
                need(y[i] == x[i] + f, "y is not x + F(x)");
            }
            double[][][] zw = {new double[hidden][n], new double[n][hidden]};
            double[][] zb = {new double[hidden], new double[n]};
            double[] same = ResidualConnection.residualConnection("relu", zw, zb, xd);
            for (int i = 0; i < n; i++) need(same[i] == xd[i], "with F at zero the block is not the identity");
        }
        boolean refused = false;
        try {
            ResidualConnection.residualConnection("relu", new double[][][] {{{1, 1}}}, new double[][] {{0}}, new double[] {1, 2});
        } catch (IllegalArgumentException e) {
            refused = true;
        }
        need(refused, "an F that changes the size was accepted");

        // 2. a step's Jacobian against central differences
        double h = 0x1p-17;
        for (int trial = 0; trial < 3000; trial++) {
            int n = 1 + r.nextInt(6);
            double[][] w = new double[n][n];
            for (double[] row : w) for (int j = 0; j < n; j++) row[j] = r.nextGaussian();
            double[] x = new double[n];
            for (int j = 0; j < n; j++) x[j] = r.nextGaussian();
            ChainRule.Step plain = ResidualConnection.step(w, false), skip = ResidualConnection.step(w, true);
            double[][] jp = plain.jacobian(x), js = skip.jacobian(x);
            for (int j = 0; j < n; j++) {
                double[] up = x.clone(), down = x.clone();
                up[j] += h;
                down[j] -= h;
                double[] vu = skip.value(up), vd = skip.value(down);
                for (int i = 0; i < n; i++) {
                    double fd = (vu[i] - vd[i]) / (2 * h);
                    double mag = Math.abs(x[i]) + 1 + h;
                    for (int k = 0; k < n; k++) mag += Math.abs(w[i][k] * x[k]) + Math.abs(w[i][k]) * h;
                    double wij = Math.abs(w[i][j]);
                    double tol = h * h * wij * wij * wij / 3 + 2 * (n + 4) * U * mag / (2 * h);
                    need(Math.abs(js[i][j] - fd) <= tol, "the skip step's Jacobian disagrees with nudging");
                    double want = jp[i][j] + (i == j ? 1 : 0);
                    need(Math.abs(js[i][j] - want) <= U * (1 + Math.abs(want)), "the skip Jacobian is not I + J_F");
                }
            }
        }

        // 3. the expansion over subsets
        for (int trial = 0; trial < 3000; trial++) {
            int n = 1 + r.nextInt(3), d = 1 + r.nextInt(5);
            long[][][] j = new long[d][n][n];
            for (int k = 0; k < d; k++) for (int a = 0; a < n; a++) for (int c = 0; c < n; c++) j[k][a][c] = r.nextInt(7) - 3;
            long[][] product = eye(n);
            for (int k = 0; k < d; k++) {
                long[][] step = eye(n);
                for (int a = 0; a < n; a++) for (int c = 0; c < n; c++) step[a][c] += j[k][a][c];
                product = mul(step, product); // later blocks on the left
            }
            long[][] expansion = new long[n][n];
            for (int mask = 0; mask < (1 << d); mask++) {
                long[][] term = eye(n);
                for (int k = 0; k < d; k++) if ((mask >> k & 1) == 1) term = mul(j[k], term);
                for (int a = 0; a < n; a++) for (int c = 0; c < n; c++) expansion[a][c] += term[a][c];
            }
            for (int a = 0; a < n; a++) for (int c = 0; c < n; c++)
                need(product[a][c] == expansion[a][c], "the product of (I + J) is not the sum over subsets");
        }
        double[][] zero = new double[3][3];
        double[] x0 = {0.3, -0.2, 0.9};
        double[][] withSkip = ChainRule.chainRule(new ChainRule.Step[] {ResidualConnection.step(zero, true),
            ResidualConnection.step(zero, true)}, x0);
        double[][] noSkip = ChainRule.chainRule(new ChainRule.Step[] {ResidualConnection.step(zero, false),
            ResidualConnection.step(zero, false)}, x0);
        for (int a = 0; a < 3; a++) for (int c = 0; c < 3; c++) {
            need(withSkip[a][c] == (a == c ? 1 : 0), "with every J = 0 the skip product is not I");
            need(noSkip[a][c] == 0, "with every J = 0 the plain product is not 0");
        }

        // 4. chains
        double[] ch = ResidualConnection.chains(0.1, 10);
        need(Math.abs(ch[0] - 1e-10) <= 1e-12, "0.1^10 is not 1e-10");
        need(Math.abs(ch[1] - 2.5937424601000023) <= 1e-12, "1.1^10 is not 2.5937424601000023");
        need(Math.abs(ch[1] - 25937424601.0 / 1e10) <= 20 * U * ch[1], "1.1^10 is not 25937424601 / 10^10");

        // 5. the page's measured numbers
        double[] seen = new double[6];
        for (long seed = 1; seed <= 3; seed++) {
            double plain = ResidualConnection.depthSlope(50, 16, 0.2, seed, false);
            double skip = ResidualConnection.depthSlope(50, 16, 0.2, seed, true);
            seen[(int) seed - 1] = plain;
            seen[(int) seed + 2] = skip;
            need(plain >= 1e-19 && plain <= 1e-15, "50 plain steps are not near 1e-16 to 1e-18");
            need(skip >= 15 && skip <= 50, "50 steps with the skip are not between 15 and 50");
        }

        System.out.println("OK B-residual-connection checks=" + checks);
        if (args.length > 0) System.out.println("plain, then skip: " + java.util.Arrays.toString(seen));
    }
}
