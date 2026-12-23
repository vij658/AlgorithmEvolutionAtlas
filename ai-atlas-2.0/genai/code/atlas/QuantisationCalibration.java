// V1 · 2026-12-23 15:26 CST
package atlas;

/** Pick the clipping limit that rounds a sample of real inputs with the least squared error. */
public class QuantisationCalibration {
    /** Mean squared error of rounding the samples to levels that end at plus and minus limit. */
    public static double error(double[] samples, double limit, int bits) {
        double scale = limit / WeightQuantisation.top(bits);
        double[] back = WeightQuantisation.dequantise(WeightQuantisation.quantise(samples, scale, bits), scale);
        double sum = 0;
        for (int i = 0; i < samples.length; i++) {
            sum += (samples[i] - back[i]) * (samples[i] - back[i]);
        }
        return sum / samples.length;
    }

    /** The candidate limit with the smallest error; the first one wins a tie. */
    public static double quantisationCalibration(double[] samples, double[] limits, int bits) {
        double best = limits[0];
        for (double limit : limits) {
            if (error(samples, limit, bits) < error(samples, best, bits)) {
                best = limit;
            }
        }
        return best;
    }
}
