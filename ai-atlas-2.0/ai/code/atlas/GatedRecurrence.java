// V1 · 2026-12-23 16:19 CST
package atlas;

/** A recurrent cell with a memory line that gates guard. */
public class GatedRecurrence {
    /** The state of a long short-term memory cell: h is what it
     *  shows, c what it keeps. */
    public static class State {
        public double[] h;
        public double[] c;
    }

    /** One step. Each of wf, wi, wo, wg is (h × (h + n)) and acts
     *  on z = [h_(t−1); x_t]:
     *  f = σ(W_f z + b_f) keeps, i = σ(W_i z + b_i) writes,
     *  o = σ(W_o z + b_o) reads, g = tanh(W_g z + b_g) is new;
     *  c_t = f ⊙ c_(t−1) + i ⊙ g and h_t = o ⊙ tanh(c_t). */
    public static State gatedRecurrence(double[][][] w, double[][] b,
            State s, double[] x) {
        double[] z = RecurrentNetwork.join(s.h, x);
        double[] f = ActivationFunctions.activationFunctions("sigmoid", w[0], b[0], z);
        double[] in = ActivationFunctions.activationFunctions("sigmoid", w[1], b[1], z);
        double[] o = ActivationFunctions.activationFunctions("sigmoid", w[2], b[2], z);
        double[] g = ActivationFunctions.activationFunctions("tanh", w[3], b[3], z);
        State next = new State();
        next.c = new double[f.length];
        next.h = new double[f.length];
        for (int k = 0; k < f.length; k++) {
            next.c[k] = f[k] * s.c[k] + in[k] * g[k];
            next.h[k] = o[k] * Math.tanh(next.c[k]);
        }
        return next;
    }

    /** Every step from h = 0, c = 0; returns the last state. */
    public static State run(double[][][] w, double[][] b,
            double[][] xs) {
        State s = new State();
        s.h = new double[w[0].length];
        s.c = new double[w[0].length];
        for (double[] x : xs) {
            s = gatedRecurrence(w, b, s, x);
        }
        return s;
    }

    /** Along the memory line alone, ∂c_T / ∂c_0 is the product of
     *  the keep gates f_t, number by number: no weight matrix and
     *  no squashing slope between steps, so a keep gate near 1
     *  carries the slope far. */
    public static double memorySlope(double keep, int steps) {
        return VanishingGradient.chain(keep, steps);
    }

    /** Knobs: four blocks of the size of a plain cell. */
    public static long parameters(long h, long n) {
        return 4 * RecurrentNetwork.parameters(h, n);
    }
}
