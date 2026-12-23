// V1 · 2026-12-23 14:16 CST
import atlas.ExpectationLinear;

/*
 * Model: X takes two values and Y takes two values; a joint table is four whole-number counts c[i][j],
 * so every expectation times the total N, and every variance times N^2, is an exact integer.
 * Every count table with entries 0 to 3 (255 tables with a positive total), the value sets x in {-1, 2},
 * {0, 5} and y in {0, 3}, {-4, 1}, and every a, b in -2..2.
 * Checked:
 * 1. Exact: N·E[aX + bY] = a·(N·E[X]) + b·(N·E[Y]) for every table, dependent or not.
 * 2. Exact: for every table that is the product of its margins (independent), N^2·Var(X + Y) = N^2·Var X + N^2·Var Y.
 *    The table c[i][j] = r[i]·s[j] has total R·S, so the products stay whole numbers.
 * 3. The class's two sides and its variance agree with the exact values within a derived tolerance:
 *    values are at most |a|·5 + |b|·4 = 18 in size, squares at most 324, sums of 4 terms, a few operations:
 *    error at most 16 · 324 · ulp(1) on a variance and 16 · 18 · ulp(1) on a mean.
 * 4. Broken variants: some dependent table has Var(X + Y) different from Var X + Var Y (variances add only
 *    under independence), and some dependent table has E[XY] different from E[X]·E[Y].
 */
public class AxExpectationLinear {
    static int checks = 0;
    static final double TOL_MEAN = 16 * 18 * Math.ulp(1.0), TOL_VAR = 16 * 324 * Math.ulp(1.0);

    static void need(boolean ok, String what) {
        checks++;
        if (!ok) {
            System.out.println("FAIL A-expectation-linear " + what);
            System.exit(1);
        }
    }

    /** N·E[aX + bY] exactly. */
    static long nMean(long[][] c, long[] x, long[] y, long a, long b) {
        long s = 0;
        for (int i = 0; i < 2; i++) for (int j = 0; j < 2; j++) s += c[i][j] * (a * x[i] + b * y[j]);
        return s;
    }

    /** N^2·Var(aX + bY) = N·Σ c v^2 − (Σ c v)^2 exactly. */
    static long n2Var(long[][] c, long[] x, long[] y, long a, long b, long N) {
        long s1 = 0, s2 = 0;
        for (int i = 0; i < 2; i++)
            for (int j = 0; j < 2; j++) {
                long v = a * x[i] + b * y[j];
                s1 += c[i][j] * v;
                s2 += c[i][j] * v * v;
            }
        return N * s2 - s1 * s1;
    }

    static double[][] probs(long[][] c, long N) {
        double[][] p = new double[2][2];
        for (int i = 0; i < 2; i++) for (int j = 0; j < 2; j++) p[i][j] = (double) c[i][j] / N;
        return p;
    }

    public static void main(String[] args) {
        long[][] xs = {{-1, 2}, {0, 5}}, ys = {{0, 3}, {-4, 1}};
        boolean varBroke = false, prodBroke = false;
        for (int code = 1; code < 256; code++) {
            long[][] c = {{code & 3, code >> 2 & 3}, {code >> 4 & 3, code >> 6 & 3}};
            long N = c[0][0] + c[0][1] + c[1][0] + c[1][1];
            double[][] p = probs(c, N);
            for (long[] x : xs)
                for (long[] y : ys) {
                    double[] xd = {x[0], x[1]}, yd = {y[0], y[1]};
                    for (long a = -2; a <= 2; a++)
                        for (long b = -2; b <= 2; b++) {
                            long lhs = nMean(c, x, y, a, b);
                            need(lhs == a * nMean(c, x, y, 1, 0) + b * nMean(c, x, y, 0, 1), "linearity in integers");
                            double[] two = ExpectationLinear.expectationLinear(p, xd, yd, a, b);
                            need(Math.abs(two[0] - (double) lhs / N) <= TOL_MEAN, "class E[aX+bY]");
                            need(Math.abs(two[1] - (double) lhs / N) <= TOL_MEAN, "class aE[X]+bE[Y]");
                            double v = ExpectationLinear.variance(p, xd, yd, a, b);
                            need(Math.abs(v - (double) n2Var(c, x, y, a, b, N) / ((double) N * N)) <= TOL_VAR, "class variance");
                        }
                    long sum = n2Var(c, x, y, 1, 1, N), vx = n2Var(c, x, y, 1, 0, N), vy = n2Var(c, x, y, 0, 1, N);
                    if (sum != vx + vy) varBroke = true;
                    long exy = 0;
                    for (int i = 0; i < 2; i++) for (int j = 0; j < 2; j++) exy += c[i][j] * x[i] * y[j];
                    if (exy * N != nMean(c, x, y, 1, 0) * nMean(c, x, y, 0, 1)) prodBroke = true;
                }
        }
        // independent tables: c[i][j] = r[i]·s[j]
        for (long r0 = 0; r0 <= 3; r0++)
            for (long r1 = 0; r1 <= 3; r1++)
                for (long s0 = 0; s0 <= 3; s0++)
                    for (long s1 = 0; s1 <= 3; s1++) {
                        if (r0 + r1 == 0 || s0 + s1 == 0) continue;
                        long[][] c = {{r0 * s0, r0 * s1}, {r1 * s0, r1 * s1}};
                        long N = (r0 + r1) * (s0 + s1);
                        double[][] p = probs(c, N);
                        for (long[] x : xs)
                            for (long[] y : ys) {
                                need(n2Var(c, x, y, 1, 1, N) == n2Var(c, x, y, 1, 0, N) + n2Var(c, x, y, 0, 1, N),
                                        "independent variances do not add");
                                double[] xd = {x[0], x[1]}, yd = {y[0], y[1]};
                                double lhs = ExpectationLinear.variance(p, xd, yd, 1, 1);
                                double rhs = ExpectationLinear.variance(p, xd, yd, 1, 0) + ExpectationLinear.variance(p, xd, yd, 0, 1);
                                need(Math.abs(lhs - rhs) <= 3 * TOL_VAR, "class: independent variances do not add");
                            }
                    }
        need(varBroke, "variances added on every dependent table: the broken claim was never caught");
        need(prodBroke, "E[XY] = E[X]E[Y] on every table: the broken claim was never caught");
        System.out.println("OK A-expectation-linear checks=" + checks);
        if (args.length > 0) {
            // the page's example: X a fair coin 0 or 1, and Y = X (as dependent as can be)
            double[][] p = {{0.5, 0}, {0, 0.5}};
            double[] v = {0, 1};
            double[] two = ExpectationLinear.expectationLinear(p, v, v, 1, 1);
            System.out.println("Y = X: E[X+Y] = " + two[0] + ", E[X] + E[Y] = " + two[1]
                    + ", Var(X+Y) = " + ExpectationLinear.variance(p, v, v, 1, 1)
                    + ", Var X + Var Y = " + (ExpectationLinear.variance(p, v, v, 1, 0) + ExpectationLinear.variance(p, v, v, 0, 1)));
            double[][] q = {{0.25, 0.25}, {0.25, 0.25}};
            System.out.println("independent coins: Var(X+Y) = " + ExpectationLinear.variance(q, v, v, 1, 1));
        }
    }
}
