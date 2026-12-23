// V1 · 2026-12-23 15:34 CST
package atlas;

import java.util.ArrayList;
import java.util.List;

/** Training continued on conversations with good answers, shown on a table of next-token scores. */
public class SupervisedTuning {
    /** Every {token, next token} pair of one templated conversation. */
    public static List<int[]> pairs(List<Integer> ids) {
        List<int[]> out = new ArrayList<>();
        for (int i = 1; i < ids.size(); i++) {
            out.add(new int[] {ids.get(i - 1), ids.get(i)});
        }
        return out;
    }

    /**
     * The toy model: weights[a * v + b] is the score of token b after token a. The loss is the mean
     * -ln probability of the true next token; the gradient of one row is (p - truth) / pairs.
     */
    public static TrainingStep.Objective objective(List<int[]> pairs, int v) {
        return (w, gradient) -> {
            double loss = 0;
            java.util.Arrays.fill(gradient, 0);
            for (int[] pair : pairs) {
                double[] p = row(w, v, pair[0]);
                loss -= Math.log(p[pair[1]]);
                for (int b = 0; b < v; b++) {
                    gradient[pair[0] * v + b] += (p[b] - (b == pair[1] ? 1 : 0)) / pairs.size();
                }
            }
            return loss / pairs.size();
        };
    }

    /** The next-token probabilities after token a. */
    public static double[] row(double[] weights, int v, int a) {
        double[] p = java.util.Arrays.copyOfRange(weights, a * v, (a + 1) * v);
        OutputHead.softmax(p);
        return p;
    }

    /** Starts from the pretrained weights, which stay unchanged, with a fresh optimiser state. */
    public static double[] supervisedTuning(double[] pretrained, TrainingStep.Objective objective,
            int steps, double rate) {
        double[] weights = pretrained.clone();
        TrainingStep.State state = new TrainingStep.State(weights.length);
        for (int s = 0; s < steps; s++) {
            TrainingStep.trainingStep(weights, objective, state, rate, 0);
        }
        return weights;
    }
}
