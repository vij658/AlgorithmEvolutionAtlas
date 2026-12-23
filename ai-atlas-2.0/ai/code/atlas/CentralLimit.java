// V1 · 2026-12-23 14:21 CST
package atlas;

/** How far the standardised sum of n independent draws is from the bell curve (whole-number values only). */
public class CentralLimit {
    /** Φ(x), the bell curve's cumulative chance: 0.5·erfc(−x/√2). */
    public static double normalCdf(double x) {
        double z = -x / Math.sqrt(2);
        return 0.5 * (z >= 0 ? erfc(z) : 2 - erfc(-z));
    }

    /** erfc(z) for z >= 0: the series of erf below 2.5, a continued fraction above. */
    static double erfc(double z) {
        if (z < 2.5) {
            double term = z, sum = z;
            for (int k = 1; k < 200 && Math.abs(term) > 1e-17 * Math.abs(sum); k++) {
                term *= -z * z / k;
                sum += term / (2 * k + 1);
            }
            return 1 - 2 / Math.sqrt(Math.PI) * sum;
        }
        double t = z;
        for (int k = 200; k >= 1; k--) t = z + (k / 2.0) / t;
        return Math.exp(-z * z) / (Math.sqrt(Math.PI) * t);
    }

    /** The chances of the sum of n draws: entry s is P(sum = s). values must be whole numbers 0 or more. */
    public static double[] sumDistribution(int[] values, double[] probs, int n) {
        int top = 0;
        for (int v : values) top = Math.max(top, v);
        double[] d = {1};
        for (int i = 0; i < n; i++) {
            double[] next = new double[d.length + top];
            for (int s = 0; s < d.length; s++)
                if (d[s] != 0) for (int k = 0; k < values.length; k++) next[s + values[k]] += d[s] * probs[k];
            d = next;
        }
        return d;
    }

    /** sup over x of |P(standardised sum <= x) − Φ(x)|, read at every jump of the step function. */
    public static double centralLimit(int[] values, double[] probs, int n) {
        double mu = 0, var = 0;
        for (int k = 0; k < values.length; k++) mu += probs[k] * values[k];
        for (int k = 0; k < values.length; k++) var += probs[k] * (values[k] - mu) * (values[k] - mu);
        double[] d = sumDistribution(values, probs, n);
        double cum = 0, worst = 0, scale = Math.sqrt(var * n);
        for (int s = 0; s < d.length; s++) {
            if (d[s] == 0) continue;
            double phi = normalCdf((s - n * mu) / scale);
            worst = Math.max(worst, Math.abs(cum - phi));
            cum += d[s];
            worst = Math.max(worst, Math.abs(cum - phi));
        }
        return worst;
    }
}
