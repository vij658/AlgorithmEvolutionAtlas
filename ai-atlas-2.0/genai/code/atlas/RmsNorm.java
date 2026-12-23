// V1 · 2026-12-23 15:16 CST
package atlas;

/** Each vector is divided by the root mean square of its entries, then scaled by a learned gain. */
public class RmsNorm {
    /** x is (n x d), gain has length d; eps keeps a zero vector from dividing by zero. */
    public static double[][] rmsNorm(double[][] x, double[] gain, double eps) {
        double[][] out = new double[x.length][gain.length];
        for (int i = 0; i < x.length; i++) {
            if (x[i].length != gain.length) {
                throw new IllegalArgumentException("need one gain per entry");
            }
            double squares = 0;
            for (double value : x[i]) {
                squares += value * value;
            }
            double scale = Math.sqrt(squares / gain.length + eps);
            for (int c = 0; c < gain.length; c++) {
                out[i][c] = gain[c] * x[i][c] / scale;
            }
        }
        return out;
    }
}
