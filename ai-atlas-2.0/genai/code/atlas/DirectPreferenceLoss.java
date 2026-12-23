// V1 · 2026-12-23 15:43 CST
package atlas;

import java.util.Arrays;
import java.util.List;

/** A loss on preference pairs that moves the model itself, against a frozen reference. */
public class DirectPreferenceLoss {
    /** ln of the probability of a whole answer: q[i] is the model's distribution at the answer's place i. */
    public static double logProbability(double[][] q, int[] answer) {
        return -answer.length * NextTokenLoss.nextTokenLoss(q, answer);
    }

    /** -ln sigmoid(beta ((lnC - refC) - (lnR - refR))), c the chosen answer and r the rejected one. */
    public static double directPreferenceLoss(double lnC, double lnR, double refC, double refR, double beta) {
        double z = beta * ((lnC - refC) - (lnR - refR));
        return Math.log1p(Math.exp(-z));
    }

    /** Toy model with one score per whole answer; starts at the reference scores; returns the new ones. */
    public static double[] train(double[] reference, List<int[]> pairs, double beta, int steps, double rate) {
        double[] theta = reference.clone();
        double[] ref = reference.clone();
        OutputHead.softmax(ref);
        TrainingStep.Objective objective = (w, gradient) -> {
            double[] p = w.clone();
            OutputHead.softmax(p);
            Arrays.fill(gradient, 0);
            double loss = 0;
            for (int[] pair : pairs) {
                int c = pair[0];
                int r = pair[1];
                double one = directPreferenceLoss(Math.log(p[c]), Math.log(p[r]),
                        Math.log(ref[c]), Math.log(ref[r]), beta);
                loss += one / pairs.size();
                double pull = beta * (1 - Math.exp(-one)) / pairs.size();
                gradient[c] -= pull;
                gradient[r] += pull;
            }
            return loss;
        };
        TrainingStep.State state = new TrainingStep.State(theta.length);
        for (int s = 0; s < steps; s++) {
            TrainingStep.trainingStep(theta, objective, state, rate, 0);
        }
        return theta;
    }
}
