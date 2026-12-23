// V1 · 2026-12-23 14:51 CST
package atlas;

import java.util.function.ToDoubleFunction;

/** How fast the slope changes, and what that says of a step. */
public class Curvature {
    /** H[i][j]: how fast slope i changes as input j moves. */
    public static double[][] curvature(
            ToDoubleFunction<double[]> f, double[] x, double h) {
        double[][] bend = new double[x.length][x.length];
        for (int j = 0; j < x.length; j++) {
            double[] up = x.clone();
            double[] down = x.clone();
            up[j] += h;
            down[j] -= h;
            double[] after = Gradient.gradient(f, up, h);
            double[] before = Gradient.gradient(f, down, h);
            for (int i = 0; i < x.length; i++) {
                bend[i][j] = (after[i] - before[i]) / (2 * h);
            }
        }
        return bend;
    }

    /** One step of size eta on a parabola of curvature c
     *  multiplies the distance to the bottom by this. */
    public static double shrink(double c, double eta) {
        return Math.abs(1 - eta * c);
    }
}
