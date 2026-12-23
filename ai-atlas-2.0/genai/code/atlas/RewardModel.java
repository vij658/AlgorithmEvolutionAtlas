// V1 · 2026-12-23 15:43 CST
package atlas;

import java.util.Arrays;
import java.util.List;

/** A score w . x of an answer's features, fitted so that chosen answers score above rejected ones. */
public class RewardModel {
    public static double score(double[] features, double[] w) {
        double s = 0;
        for (int k = 0; k < w.length; k++) {
            s += w[k] * features[k];
        }
        return s;
    }

    /** Mean -ln sigmoid(score(chosen) - score(rejected)) over pairs {chosen, rejected}; fills gradient. */
    public static TrainingStep.Objective objective(double[][] features, List<int[]> pairs) {
        return (w, gradient) -> {
            double loss = 0;
            Arrays.fill(gradient, 0);
            for (int[] pair : pairs) {
                double gap = score(features[pair[0]], w) - score(features[pair[1]], w);
                double p = 1 / (1 + Math.exp(-gap));
                loss -= Math.log(p);
                for (int k = 0; k < w.length; k++) {
                    gradient[k] -= (1 - p) * (features[pair[0]][k] - features[pair[1]][k]) / pairs.size();
                }
            }
            return loss / pairs.size();
        };
    }

    /** Fits the weights from zero. */
    public static double[] rewardModel(double[][] features, List<int[]> pairs, int steps, double rate) {
        double[] w = new double[features[0].length];
        TrainingStep.Objective objective = objective(features, pairs);
        TrainingStep.State state = new TrainingStep.State(w.length);
        for (int s = 0; s < steps; s++) {
            TrainingStep.trainingStep(w, objective, state, rate, 0);
        }
        return w;
    }
}
