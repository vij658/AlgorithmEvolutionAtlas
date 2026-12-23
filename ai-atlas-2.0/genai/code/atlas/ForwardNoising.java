// V1 · 2026-12-23 15:25 CST
package atlas;

/** Mix a clean vector with standard normal noise; any step is reached in one jump. */
public class ForwardNoising {
    /** keep[0] = 1 and keep[t] = keep[t-1] * (1 - beta[t-1]): the share of the clean variance left after t steps. */
    public static double[] keep(double[] beta) {
        double[] keep = new double[beta.length + 1];
        keep[0] = 1;
        for (int t = 1; t <= beta.length; t++) {
            keep[t] = keep[t - 1] * (1 - beta[t - 1]);
        }
        return keep;
    }

    /** One small step: shrink x and add a little fresh noise. */
    public static double[] step(double[] x, double beta, double[] noise) {
        return mix(x, Math.sqrt(1 - beta), noise, Math.sqrt(beta));
    }

    /** All t steps at once; keepT is keep[t] and noise is one standard normal draw per number. */
    public static double[] forwardNoising(double[] x0, double keepT, double[] noise) {
        return mix(x0, Math.sqrt(keepT), noise, Math.sqrt(1 - keepT));
    }

    /** a*x + b*y, number by number. */
    public static double[] mix(double[] x, double a, double[] y, double b) {
        double[] out = new double[x.length];
        for (int i = 0; i < x.length; i++) {
            out[i] = a * x[i] + b * y[i];
        }
        return out;
    }
}
