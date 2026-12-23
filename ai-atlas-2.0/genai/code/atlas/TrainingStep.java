// V1 · 2026-12-23 15:26 CST
package atlas;

import java.util.List;
import java.util.function.ToDoubleFunction;

/** Loss and gradient, then one Adam update with weight decay applied apart from the gradient. */
public class TrainingStep {
    /** Fills gradient (same length as the weights) and returns the loss. */
    public interface Objective {
        double lossAndGradient(double[] weights, double[] gradient);
    }

    /** What the optimiser remembers between steps. */
    public static class State {
        public final double[] m;
        public final double[] v;
        public int steps;

        public State(int size) {
            m = new double[size];
            v = new double[size];
        }
    }

    /** Changes the weights in place and returns the loss they had before the change. */
    public static double trainingStep(double[] weights, Objective objective, State state, double rate, double decay) {
        double[] gradient = new double[weights.length];
        double loss = objective.lossAndGradient(weights, gradient);
        update(weights, gradient, state, rate, decay);
        return loss;
    }

    public static void update(double[] weights, double[] gradient, State state, double rate, double decay) {
        double b1 = 0.9;
        double b2 = 0.999;
        state.steps++;
        for (int i = 0; i < weights.length; i++) {
            state.m[i] = b1 * state.m[i] + (1 - b1) * gradient[i];
            state.v[i] = b2 * state.v[i] + (1 - b2) * gradient[i] * gradient[i];
            double m = state.m[i] / (1 - Math.pow(b1, state.steps));
            double v = state.v[i] / (1 - Math.pow(b2, state.steps));
            weights[i] -= rate * decay * weights[i] + rate * m / (Math.sqrt(v) + 1e-8);
        }
    }

    /** A slow stand-in for backprop on toy models: central differences, two losses per weight. */
    public static Objective differences(ToDoubleFunction<double[]> loss, double h) {
        return (w, g) -> {
            for (int i = 0; i < w.length; i++) {
                double keep = w[i];
                w[i] = keep + h;
                double up = loss.applyAsDouble(w);
                w[i] = keep - h;
                double down = loss.applyAsDouble(w);
                w[i] = keep;
                g[i] = (up - down) / (2 * h);
            }
            return loss.applyAsDouble(w);
        };
    }

    /** The pretraining loss of the decoder model as a function of its token table, laid out row by row. */
    public static ToDoubleFunction<double[]> tableLoss(List<int[]> documents, int width,
            TransformerBlock.Weights[] blocks, double[] gain, double[] shift) {
        return w -> {
            double[][] table = new double[w.length / width][];
            for (int t = 0; t < table.length; t++) {
                table[t] = java.util.Arrays.copyOfRange(w, t * width, (t + 1) * width);
            }
            return PretrainingObjective.pretrainingObjective(documents, table, blocks, gain, shift);
        };
    }
}
