// V1 · 2026-12-23 15:44 CST
package atlas;

import java.util.Random;

/** Add each block's input back to its output. */
public class ResidualConnection {
    /** y = x + F(x), where F is a small network of B-mlp whose
     *  output has as many numbers as its input. */
    public static double[] residualConnection(String kind,
            double[][][] w, double[][] b, double[] x) {
        double[] f = Mlp.mlp(kind, w, b, x);
        if (f.length != x.length) {
            throw new IllegalArgumentException("F(x) and x differ in size");
        }
        double[] y = new double[x.length];
        for (int i = 0; i < x.length; i++) {
            y[i] = x[i] + f[i];
        }
        return y;
    }

    /** One step x → [x +] tanh(W x), with its Jacobian. */
    public static ChainRule.Step step(double[][] w, boolean skip) {
        return new ChainRule.Step() {
            public double[] value(double[] x) {
                double[] y = new double[w.length];
                for (int i = 0; i < w.length; i++) {
                    double z = 0;
                    for (int j = 0; j < x.length; j++) {
                        z += w[i][j] * x[j];
                    }
                    y[i] = (skip ? x[i] : 0) + Math.tanh(z);
                }
                return y;
            }

            public double[][] jacobian(double[] x) {
                double[][] jac = new double[w.length][x.length];
                for (int i = 0; i < w.length; i++) {
                    double z = 0;
                    for (int j = 0; j < x.length; j++) {
                        z += w[i][j] * x[j];
                    }
                    double t = Math.tanh(z);
                    for (int j = 0; j < x.length; j++) {
                        jac[i][j] = (1 - t * t) * w[i][j]
                                + (skip && i == j ? 1 : 0);
                    }
                }
                return jac;
            }
        };
    }

    /** The size (root of the sum of squares) of the Jacobian of
     *  a stack of `depth` steps, plain or with the skip, with
     *  weights drawn evenly from [−scale, scale]. */
    public static double depthSlope(int depth, int width,
            double scale, long seed, boolean skip) {
        Random r = new Random(seed);
        ChainRule.Step[] steps = new ChainRule.Step[depth];
        for (int k = 0; k < depth; k++) {
            double[][] w = new double[width][width];
            for (int i = 0; i < width; i++) {
                for (int j = 0; j < width; j++) {
                    w[i][j] = (2 * r.nextDouble() - 1) * scale;
                }
            }
            steps[k] = step(w, skip);
        }
        double[] x = new double[width];
        for (int j = 0; j < width; j++) {
            x[j] = 2 * r.nextDouble() - 1;
        }
        double[][] jac = ChainRule.chainRule(steps, x);
        double sum = 0;
        for (double[] row : jac) {
            for (double v : row) {
                sum += v * v;
            }
        }
        return Math.sqrt(sum);
    }

    /** The one-number version: a slope factor f per block,
     *  without and with the skip. */
    public static double[] chains(double f, int depth) {
        return new double[] {VanishingGradient.chain(f, depth),
                VanishingGradient.chain(1 + f, depth)};
    }
}
