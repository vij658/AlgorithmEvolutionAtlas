// V1 · 2026-12-23 15:38 CST
package atlas;

import java.util.function.ToDoubleFunction;

/** Watch the validation loss after each epoch; keep the best
 *  knobs; stop when it has not improved for a while. */
public class EarlyStopping {
    /** From the validation loss of each epoch (epoch 1 first):
     *  {the epoch training stops at, the best epoch}. It stops
     *  after patience epochs with no new best. */
    public static int[] earlyStopping(
            double[] validationLoss, int patience) {
        int best = 0;
        for (int e = 1; e < validationLoss.length; e++) {
            if (validationLoss[e] < validationLoss[best]) {
                best = e;
            } else if (e - best >= patience) {
                return new int[] {e + 1, best + 1};
            }
        }
        return new int[] {validationLoss.length, best + 1};
    }

    /** Minibatch SGD one epoch at a time, scored on held-out
     *  rows after each; returns the knobs of the best epoch. */
    public static double[] train(
            MinibatchSgd.BatchGradient slope,
            ToDoubleFunction<double[]> validationLoss,
            double[][] x, double[] y, double[] start, double eta,
            int batch, int stepsPerEpoch, int maxEpochs,
            int patience, long seed) {
        double[] knobs = start.clone();
        double[] best = knobs.clone();
        double bestLoss = validationLoss.applyAsDouble(knobs);
        int since = 0;
        for (int e = 0; e < maxEpochs && since < patience; e++) {
            knobs = MinibatchSgd.minibatchSgd(slope, x, y, knobs,
                    eta, batch, stepsPerEpoch, seed + e);
            double loss = validationLoss.applyAsDouble(knobs);
            if (loss < bestLoss) {
                bestLoss = loss;
                best = knobs.clone();
                since = 0;
            } else {
                since++;
            }
        }
        return best;
    }
}
