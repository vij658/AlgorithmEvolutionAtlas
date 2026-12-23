// V1 · 2026-12-23 14:16 CST
package atlas;

/** Expectation over a joint table: p[i][j] is the chance that X = x[i] and Y = y[j]. */
public class ExpectationLinear {
    /** E[f], where f[i][j] is the value of the quantity when X = x[i] and Y = y[j]. */
    public static double mean(double[][] p, double[][] f) {
        double s = 0;
        for (int i = 0; i < p.length; i++)
            for (int j = 0; j < p[i].length; j++) s += p[i][j] * f[i][j];
        return s;
    }

    /** The table of a·X + b·Y. */
    public static double[][] combine(double[] x, double[] y, double a, double b) {
        double[][] f = new double[x.length][y.length];
        for (int i = 0; i < x.length; i++)
            for (int j = 0; j < y.length; j++) f[i][j] = a * x[i] + b * y[j];
        return f;
    }

    /** E[X] and E[Y] read through the joint table (row i is X = x[i], column j is Y = y[j]). */
    public static double meanX(double[][] p, double[] x, double[] y) { return mean(p, combine(x, y, 1, 0)); }
    public static double meanY(double[][] p, double[] x, double[] y) { return mean(p, combine(x, y, 0, 1)); }

    /** Var(a·X + b·Y) = E[(aX + bY)^2] − (E[aX + bY])^2. */
    public static double variance(double[][] p, double[] x, double[] y, double a, double b) {
        double[][] f = combine(x, y, a, b), g = new double[x.length][y.length];
        for (int i = 0; i < x.length; i++)
            for (int j = 0; j < y.length; j++) g[i][j] = f[i][j] * f[i][j];
        double m = mean(p, f);
        return mean(p, g) - m * m;
    }

    /** Both sides of the law: { E[aX + bY] summed over the table, a·E[X] + b·E[Y] }. */
    public static double[] expectationLinear(double[][] p, double[] x, double[] y, double a, double b) {
        return new double[] {mean(p, combine(x, y, a, b)), a * meanX(p, x, y) + b * meanY(p, x, y)};
    }
}
