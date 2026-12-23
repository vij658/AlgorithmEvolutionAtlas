// V1 · 2026-12-23 15:17 CST
package atlas;

/** Expected squared error, split into three parts. */
public class BiasVariance {
    /** The average squared miss of the number c from values. */
    public static double missFrom(double c, double[] values) {
        double[][] noInputs = new double[values.length][0];
        return MeanSquaredError.meanSquaredError(
                new double[0], c, noInputs, values);
    }

    /** guesses[i]: what a model fitted on training set i says
     *  at one input, every set equally likely; truth: the mean
     *  target there; noise: the variance of a target round it.
     *  Returns {bias squared, variance, noise, expected error}.
     *  The last is computed apart, as a check of the others. */
    public static double[] biasVariance(
            double[] guesses, double truth, double noise) {
        int k = guesses.length;
        double[][] chance = new double[1][k];
        double[][] value = new double[1][k];
        for (int i = 0; i < k; i++) {
            chance[0][i] = 1.0 / k;
            value[0][i] = guesses[i];
        }
        double mean = ExpectationLinear.mean(chance, value);
        double bias = mean - truth;
        double variance = missFrom(mean, guesses);
        double expected = missFrom(truth, guesses) + noise;
        return new double[] {
            bias * bias, variance, noise, expected};
    }
}
