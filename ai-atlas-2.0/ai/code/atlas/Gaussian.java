// V1 · 2026-12-23 15:18 CST
package atlas;

/** The bell curve with centre mu and spread sigma. */
public class Gaussian {
    /** p(x) = exp(−(x − mu)² / (2 sigma²)) / (sigma sqrt(2 pi)). */
    public static double gaussian(double x, double mu, double sigma) {
        double z = (x - mu) / sigma;
        return Math.exp(-z * z / 2) / (sigma * Math.sqrt(2 * Math.PI));
    }

    /** −ln p(x): half a squared error, scaled, plus a constant. */
    public static double negLogDensity(
            double x, double mu, double sigma) {
        double z = (x - mu) / sigma;
        return z * z / 2 + Math.log(sigma * Math.sqrt(2 * Math.PI));
    }

    /** The maximum-likelihood fit {mu, sigma²}: the mean, and the
     *  mean squared distance from it (divided by n, not n − 1). */
    public static double[] fit(double[] xs) {
        double m = 0;
        for (double x : xs) m += x / xs.length;
        double v = 0;
        for (double x : xs) v += (x - m) * (x - m) / xs.length;
        return new double[] {m, v};
    }

    /** The chance of landing within k sigmas of the centre. */
    public static double within(double k) {
        return CentralLimit.normalCdf(k) - CentralLimit.normalCdf(-k);
    }
}
