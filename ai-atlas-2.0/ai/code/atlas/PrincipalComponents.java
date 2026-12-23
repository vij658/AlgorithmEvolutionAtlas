// V1 · 2026-12-23 16:19 CST
package atlas;

/** Keep the few directions along which the data varies most. */
public class PrincipalComponents {
    /** The rows of x minus the mean of each column. */
    public static double[][] centred(double[][] x) {
        double[] mean = FeatureScaling.fit(x)[0];
        double[][] c = new double[x.length][];
        for (int i = 0; i < x.length; i++) {
            c[i] = new double[x[i].length];
            for (int j = 0; j < x[i].length; j++) {
                c[i][j] = x[i][j] - mean[j];
            }
        }
        return c;
    }

    /** The first r principal directions of x, one unit row each,
     *  and in row r the variance along each (σ² / number of rows).
     *  Each direction is the top right direction of the centred
     *  data after the earlier directions are taken out. */
    public static double[][] principalComponents(double[][] x, int r,
            int rounds) {
        double[][] c = centred(x);
        int m = c.length, d = c[0].length;
        double[][] out = new double[r + 1][];
        out[r] = new double[r];
        for (int k = 0; k < r; k++) {
            double[] top = LowRankFactorisation.topDirection(c, rounds);
            double[] v = java.util.Arrays.copyOfRange(top, 1, d + 1);
            out[k] = v;
            out[r][k] = top[0] * top[0] / m;
            for (double[] row : c) {           // take this direction out
                double along = 0;
                for (int j = 0; j < d; j++) {
                    along += row[j] * v[j];
                }
                for (int j = 0; j < d; j++) {
                    row[j] -= along * v[j];
                }
            }
        }
        return out;
    }

    /** The variance of all columns together: Σ of squared
     *  entries of the centred data over the number of rows. */
    public static double totalVariance(double[][] x) {
        double[][] c = centred(x);
        double sum = 0;
        for (double[] row : c) {
            for (double v : row) {
                sum += v * v;
            }
        }
        return sum / c.length;
    }

    /** What r directions miss: total variance minus the kept
     *  variance. It is the mean squared error per row of the best
     *  rebuilding of x from r numbers by a flat map. */
    public static double droppedVariance(double[][] x, int r, int rounds) {
        double[] kept = principalComponents(x, r, rounds)[r];
        double sum = 0;
        for (double v : kept) {
            sum += v;
        }
        return totalVariance(x) - sum;
    }

    /** The same directions on standardised columns, for features
     *  measured in different units. */
    public static double[][] onScaledFeatures(double[][] x, int r, int rounds) {
        return principalComponents(FeatureScaling.featureScaling(x, FeatureScaling.fit(x)), r, rounds);
    }
}
