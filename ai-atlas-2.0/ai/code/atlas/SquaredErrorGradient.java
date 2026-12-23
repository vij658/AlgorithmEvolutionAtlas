// V1 · 2026-12-23 14:55 CST
package atlas;

/** Which way to turn each knob: the slopes of the error. */
public class SquaredErrorGradient {
    /** One slope per weight, then the slope of the shift. */
    public static double[] squaredErrorGradient(
            double[] w, double b, double[][] x, double[] y) {
        int m = y.length;
        if (m == 0 || x.length != m) {
            throw new IllegalArgumentException("need examples");
        }
        double[] g = new double[w.length + 1];
        for (int i = 0; i < m; i++) {
            double guess = LinearModel.linearModel(w, b, x[i]);
            double miss = guess - y[i];
            for (int j = 0; j < w.length; j++) {
                g[j] += 2 * miss * x[i][j] / m;
            }
            g[w.length] += 2 * miss / m;
        }
        return g;
    }
}
