// V1 · 2026-12-23 15:41 CST
package atlas;

/** Every knob's slope from one pass forward and one back. */
public class Backprop {
    /** The slopes of the loss in every W, every b and the input. */
    public static class Slopes {
        public double[][][] w;
        public double[][] b;
        public double[] x;
    }

    /** Loss L = Σ (y_i − t_i)² of the network of B-mlp at x.
     *  Walk back: δ = ∂L/∂z of a layer; the layer's W gets
     *  δ times its input, its b gets δ, and the layer below
     *  gets Wᵀ δ times the slope of its bend. */
    public static Slopes backprop(String kind, double[][][] w,
            double[][] b, double[] x, double[] t) {
        double[][] all = Mlp.forward(kind, w, b, x);
        int layers = w.length;
        double[] y = all[2 * layers - 1];
        double[] delta = new double[y.length];
        for (int i = 0; i < y.length; i++) {
            delta[i] = 2 * (y[i] - t[i]); // the last layer is not bent
        }
        Slopes s = new Slopes();
        s.w = new double[layers][][];
        s.b = new double[layers][];
        for (int k = layers - 1; k >= 0; k--) {
            double[] in = k == 0 ? x : all[2 * k - 1];
            s.w[k] = new double[delta.length][in.length];
            for (int i = 0; i < delta.length; i++) {
                for (int j = 0; j < in.length; j++) {
                    s.w[k][i][j] = delta[i] * in[j];
                }
            }
            s.b[k] = delta.clone();
            double[] back = new double[in.length];
            for (int j = 0; j < in.length; j++) {
                for (int i = 0; i < delta.length; i++) {
                    back[j] += w[k][i][j] * delta[i];
                }
            }
            if (k == 0) {
                s.x = back;
            } else {
                double[] z = all[2 * k - 2];
                for (int j = 0; j < back.length; j++) {
                    back[j] *= ActivationFunctions.slope(kind, z[j]);
                }
                delta = back;
            }
        }
        return s;
    }

    /** The same slopes for a tanh network, found by recording
     *  every sum and product on a tape (B-autodiff): a second
     *  model built another way. Order: each layer's W row by
     *  row, then its b. */
    public static double[] byTape(double[][][] w, double[][] b,
            double[] x, double[] t) {
        Autodiff.Tape tape = new Autodiff.Tape();
        int[] h = new int[x.length];
        for (int j = 0; j < x.length; j++) {
            h[j] = tape.input(x[j]);
        }
        int count = 0;
        int[][][] wi = new int[w.length][][];
        int[][] bi = new int[w.length][];
        for (int k = 0; k < w.length; k++) {
            wi[k] = new int[w[k].length][];
            bi[k] = new int[w[k].length];
            for (int i = 0; i < w[k].length; i++) {
                wi[k][i] = new int[w[k][i].length];
                for (int j = 0; j < w[k][i].length; j++) {
                    wi[k][i][j] = tape.input(w[k][i][j]);
                    count++;
                }
                bi[k][i] = tape.input(b[k][i]);
                count++;
            }
        }
        for (int k = 0; k < w.length; k++) {
            int[] next = new int[w[k].length];
            for (int i = 0; i < w[k].length; i++) {
                int z = bi[k][i];
                for (int j = 0; j < h.length; j++) {
                    z = tape.add(z, tape.mul(wi[k][i][j], h[j]));
                }
                next[i] = k == w.length - 1 ? z : tape.tanh(z);
            }
            h = next;
        }
        int loss = tape.input(0);
        int minusOne = tape.input(-1);
        for (int i = 0; i < h.length; i++) {
            int gap = tape.add(h[i], tape.mul(minusOne, tape.input(t[i])));
            loss = tape.add(loss, tape.mul(gap, gap));
        }
        double[] g = Autodiff.autodiff(tape, loss);
        double[] out = new double[count];
        int n = 0;
        for (int k = 0; k < w.length; k++) {
            for (int i = 0; i < w[k].length; i++) {
                for (int j = 0; j < w[k][i].length; j++) {
                    out[n++] = g[wi[k][i][j]];
                }
                out[n++] = g[bi[k][i]];
            }
        }
        return out;
    }

    /** Multiply-adds of the backward pass for one input: δ times
     *  the input for every W, and Wᵀ δ for every layer but the
     *  first, whose input needs no slope for training. */
    public static long backwardMultiplyAdds(long[] widths) {
        long total = 0;
        for (int k = 1; k < widths.length; k++) {
            long cost = widths[k] * widths[k - 1];
            total += k == 1 ? cost : 2 * cost;
        }
        return total;
    }
}
