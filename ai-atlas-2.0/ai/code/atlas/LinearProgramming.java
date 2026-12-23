// V1 · 2026-12-23 16:21 CST
package atlas;

/** A straight goal with straight limits: the best is at a
 *  corner. Two knobs here, so every corner is where two lines
 *  cross. */
public class LinearProgramming {
    /** Maximise c·x with a[i]·x ≤ b[i] and x ≥ 0, x of length 2,
     *  by trying every corner. Returns {x0, x1, value}, or null
     *  if no corner is allowed. */
    public static double[] linearProgramming(
            double[][] a, double[] b, double[] c) {
        int m = a.length;
        double[][] rows = new double[m + 2][];
        double[] rhs = new double[m + 2];
        for (int i = 0; i < m; i++) {
            rows[i] = a[i];
            rhs[i] = b[i];
        }
        rows[m] = new double[] {-1, 0};
        rows[m + 1] = new double[] {0, -1};
        double[] best = null;
        for (int i = 0; i < m + 2; i++) {
            for (int j = i + 1; j < m + 2; j++) {
                double det = rows[i][0] * rows[j][1]
                        - rows[i][1] * rows[j][0];
                if (Math.abs(det) < 1e-12) {
                    continue;
                }
                double x0 = (rhs[i] * rows[j][1]
                        - rows[i][1] * rhs[j]) / det;
                double x1 = (rows[i][0] * rhs[j]
                        - rhs[i] * rows[j][0]) / det;
                if (!allowed(rows, rhs, x0, x1)) {
                    continue;
                }
                double v = c[0] * x0 + c[1] * x1;
                if (best == null || v > best[2]) {
                    best = new double[] {x0, x1, v};
                }
            }
        }
        return best;
    }

    static boolean allowed(double[][] rows, double[] rhs,
            double x0, double x1) {
        for (int k = 0; k < rows.length; k++) {
            if (rows[k][0] * x0 + rows[k][1] * x1 > rhs[k] + 1e-9) {
                return false;
            }
        }
        return true;
    }

    /** The dual: prices y ≥ 0 with every column of a priced at
     *  least its c. Returns b·y, a ceiling on the best value, or
     *  NaN if y is not allowed. */
    public static double dualValue(
            double[][] a, double[] b, double[] c, double[] y) {
        double v = 0;
        for (int i = 0; i < y.length; i++) {
            if (y[i] < 0) {
                return Double.NaN;
            }
            v += b[i] * y[i];
        }
        for (int j = 0; j < c.length; j++) {
            double price = 0;
            for (int i = 0; i < y.length; i++) {
                price += a[i][j] * y[i];
            }
            if (price < c[j] - 1e-9) {
                return Double.NaN;
            }
        }
        return v;
    }
}
