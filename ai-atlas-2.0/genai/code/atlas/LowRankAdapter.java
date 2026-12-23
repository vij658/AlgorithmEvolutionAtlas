// V1 · 2026-12-23 15:34 CST
package atlas;

/** y = W x + B (A x): W stays frozen, only the thin A (r x in) and B (out x r) are trained. */
public class LowRankAdapter {
    /** One input per row of x; one output per row of the result. */
    public static double[][] lowRankAdapter(double[][] x, double[][] w, double[][] a, double[][] b) {
        double[][] out = QueryKeyValue.linear(x, w);
        double[][] side = QueryKeyValue.linear(QueryKeyValue.linear(x, a), b);
        for (int i = 0; i < out.length; i++) {
            for (int j = 0; j < out[i].length; j++) {
                out[i][j] += side[i][j];
            }
        }
        return out;
    }

    /** Trains a and b in place toward the targets under half the mean squared error; returns the last loss. */
    public static double train(double[][] x, double[][] target, double[][] w, double[][] a, double[][] b,
            int steps, double rate) {
        int r = a.length;
        int in = a[0].length;
        double[] packed = new double[r * in + b.length * r];
        for (int k = 0; k < r; k++) {
            System.arraycopy(a[k], 0, packed, k * in, in);
        }
        for (int j = 0; j < b.length; j++) {
            System.arraycopy(b[j], 0, packed, r * in + j * r, r);
        }
        TrainingStep.Objective objective = (p, gradient) -> {
            unpack(p, a, b);
            java.util.Arrays.fill(gradient, 0);
            double[][] h = QueryKeyValue.linear(x, a);
            double[][] y = lowRankAdapter(x, w, a, b);
            double loss = 0;
            for (int i = 0; i < x.length; i++) {
                for (int j = 0; j < b.length; j++) {
                    double miss = y[i][j] - target[i][j];
                    double g = miss / x.length;
                    loss += 0.5 * miss * miss / x.length;
                    for (int k = 0; k < r; k++) {
                        gradient[r * in + j * r + k] += g * h[i][k];
                        for (int c = 0; c < in; c++) {
                            gradient[k * in + c] += b[j][k] * g * x[i][c];
                        }
                    }
                }
            }
            return loss;
        };
        TrainingStep.State state = new TrainingStep.State(packed.length);
        for (int s = 0; s < steps; s++) {
            TrainingStep.trainingStep(packed, objective, state, rate, 0);
        }
        return objective.lossAndGradient(packed, new double[packed.length]);
    }

    private static void unpack(double[] p, double[][] a, double[][] b) {
        int r = a.length;
        int in = a[0].length;
        for (int k = 0; k < r; k++) {
            System.arraycopy(p, k * in, a[k], 0, in);
        }
        for (int j = 0; j < b.length; j++) {
            System.arraycopy(p, r * in + j * r, b[j], 0, r);
        }
    }
}
