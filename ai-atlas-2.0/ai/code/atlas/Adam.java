// V1 · 2026-12-23 15:38 CST
package atlas;

/** Momentum per knob, divided by each knob's own recent size. */
public class Adam {
    /** Step t (from 1) of Adam. m and s are the running averages
     *  of g and of g squared. Returns {new w, new m, new s}. */
    public static double[][] adam(
            double[] w, double[] m, double[] s, double[] g, int t,
            double eta, double b1, double b2, double eps) {
        double[] g2 = new double[g.length];
        for (int i = 0; i < g.length; i++) {
            g2[i] = g[i] * g[i];
        }
        double[] nm = Momentum.average(m, g, b1);
        double[] ns = Momentum.average(s, g2, b2);
        double c1 = 1 - Math.pow(b1, t);
        double c2 = 1 - Math.pow(b2, t);
        double[] nw = w.clone();
        for (int i = 0; i < w.length; i++) {
            double mHat = nm[i] / c1;
            double sHat = ns[i] / c2;
            nw[i] -= eta * mHat / (Math.sqrt(sHat) + eps);
        }
        return new double[][] {nw, nm, ns};
    }

    /** The first step from m = s = 0: eta·g/(|g| + eps) per knob,
     *  about eta in size whatever the size of g. */
    public static double[] firstStep(double[] g, double eta,
            double b1, double b2, double eps) {
        double[] z = new double[g.length];
        double[][] r = adam(z, z, z, g, 1, eta, b1, b2, eps);
        double[] step = new double[g.length];
        for (int i = 0; i < g.length; i++) {
            step[i] = -r[0][i];
        }
        return step;
    }
}
