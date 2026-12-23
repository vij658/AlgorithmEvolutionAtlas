// V1 · 2026-12-23 14:39 CST
package atlas;

/** An average of values under weights that are never negative and add to one. */
public class SoftLookup {
    public static double softLookup(double[] weight, double[] value) {
        if (weight.length != value.length) {
            throw new IllegalArgumentException("one weight for each value");
        }
        double sum = 0, out = 0;
        for (int i = 0; i < weight.length; i++) {
            if (!(weight[i] >= 0)) {
                throw new IllegalArgumentException("a weight is negative");
            }
            sum += weight[i];
            out += weight[i] * value[i];
        }
        if (!(Math.abs(sum - 1) <= 1e-9)) {
            throw new IllegalArgumentException("weights must add to one");
        }
        return out;
    }
}
