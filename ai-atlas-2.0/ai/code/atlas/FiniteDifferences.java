// V1 · 2026-12-23 14:51 CST
package atlas;

import java.util.function.ToDoubleFunction;

/** Test a slope made by hand against one that is measured. */
public class FiniteDifferences {
    /** The nudge for sizes near 1: the cube root of the gap
     *  between 1 and the next double. */
    public static double nudge() {
        return Math.cbrt(FloatPrecision.floatPrecision(1.0));
    }

    /** The worst gap between the hand-made slopes and the
     *  measured ones; large slopes are compared in ratio. */
    public static double finiteDifferences(
            ToDoubleFunction<double[]> f,
            double[] x, double[] hand) {
        if (hand.length != x.length) {
            throw new IllegalArgumentException("lengths differ");
        }
        double size = 1;
        for (double v : x) {
            size = Math.max(size, Math.abs(v));
        }
        double[] seen = Gradient.gradient(f, x, nudge() * size);
        double worst = 0;
        for (int i = 0; i < x.length; i++) {
            double scale = Math.max(1, Math.abs(hand[i]));
            double gap = Math.abs(seen[i] - hand[i]) / scale;
            worst = Math.max(worst, gap);
        }
        return worst;
    }
}
