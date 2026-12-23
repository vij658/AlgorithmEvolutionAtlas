// V1 · 2026-12-23 15:38 CST
package atlas;

import java.util.function.ToDoubleFunction;

/** Keep a velocity: a running sum of slopes that fades. */
public class Momentum {
    /** One step: v = mu·v + g, then w = w - eta·v.
     *  Returns {new w, new v}. */
    public static double[][] momentum(
            double[] w, double[] v, double[] g,
            double eta, double mu) {
        double[] nv = new double[v.length];
        for (int i = 0; i < v.length; i++) {
            nv[i] = mu * v[i] + g[i];
        }
        return new double[][] {GradientDescent.step(w, nv, eta), nv};
    }

    /** A running average: beta·avg + (1 - beta)·g. */
    public static double[] average(
            double[] avg, double[] g, double beta) {
        double[] out = new double[avg.length];
        for (int i = 0; i < avg.length; i++) {
            out[i] = beta * avg[i] + (1 - beta) * g[i];
        }
        return out;
    }

    /** Steps until the distance to the bottom is at most tol;
     *  mu = 0 is the plain step. -1 if maxSteps is not enough. */
    public static int stepsToReach(
            ToDoubleFunction<double[]> f, double[] start,
            double[] bottom, double eta, double mu, double tol,
            int maxSteps, double h) {
        double[] w = start.clone();
        double[] v = new double[w.length];
        for (int t = 0; t < maxSteps; t++) {
            double[] d = w.clone();
            for (int i = 0; i < d.length; i++) {
                d[i] -= bottom[i];
            }
            if (DotProduct.norm(d) <= tol) {
                return t;
            }
            double[][] wv = momentum(
                    w, v, Gradient.gradient(f, w, h), eta, mu);
            w = wv[0];
            v = wv[1];
        }
        return -1;
    }

    /** For curvatures between m and M: the per-step shrink of
     *  the plain step at its best eta, and of momentum at its
     *  best eta and mu. */
    public static double[] bestRates(double m, double M) {
        double k = M / m;
        double s = Math.sqrt(k);
        return new double[] {(k - 1) / (k + 1), (s - 1) / (s + 1)};
    }

    /** The best eta and mu for curvatures between m and M. */
    public static double[] bestSettings(double m, double M) {
        double s = Math.sqrt(M / m);
        double r = (s - 1) / (s + 1);
        double root = Math.sqrt(M) + Math.sqrt(m);
        return new double[] {4 / (root * root), r * r};
    }

    /** On a parabola, the shrink of the plain step: |1 - eta·c|. */
    public static double plainShrink(double c, double eta) {
        return Curvature.shrink(c, eta);
    }
}
