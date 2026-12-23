<!-- V2 · 2026-12-23 16:02 CST -->
# B-early-stopping · Early stopping

Layer 3 · level 5 · keep or derive: DERIVE

## The pressure

Run minibatch SGD on a flexible model and the training loss falls epoch after epoch. The validation loss falls too, then flattens, then climbs: past that turn every extra epoch fits the noise of the training rows. Training longer was making the model worse.

## The block

**Picture.** You bake bread and taste a slice every few minutes, keeping the best slice so far. When several tastings in a row are no better, you stop, and the slice you keep is the best one, not the last.

**Rule.**

- after each epoch e, compute the validation loss `V_e`
- keep the knobs with the lowest V so far: `w*` and its epoch `e*`
- stop when `e − e* ≥ p` (the patience p) or when the budget of epochs runs out
- return `w*`, not the last knobs

**Cost.** One pass over the validation rows per epoch, one stored copy of the knobs, and p epochs trained past the best.

**Breaks when.** The validation pile is small, so one noisy epoch looks like the turn and a patience of 1 stops too soon; or the validation loss falls again after a long flat stretch. A program can train past the stop and check whether a lower loss came later.

**Unlocks.** none yet in this tree.

## Logic, Fact and Story

**Logic** The number of epochs is a hyperparameter like any other, chosen on the validation rows (B-train-val-test). Early stopping searches it for free: every epoch is a trial you have already paid for. It also acts like a penalty. On a parabola of curvature c, plain steps from 0 cover the fraction `1 − (1 − ηc)^t` of the way to the bottom after t steps, so directions of small curvature, the ones the data pins down least, have barely moved when training stops; weight decay keeps the same directions small. The best of many epochs flatters its own validation score, so the honest number is still the test score.

**Fact** F-S1-095 (as of 2026-12-23): in Prechelt's 1,296 runs, slower stopping rules gained about 4% in generalisation on average for about four times the training time.

**Story** [label: documented] Lutz Prechelt's 1998 chapter observed that people chose their stopping rule by habit and compared rules over many small networks and problems. Waiting longer helped a little and cost a lot of time. [src: src-prechelt-2012]

## In numbers

Take validation losses 0.90, 0.62, 0.48, 0.41, 0.39, 0.40, 0.43 over seven epochs and a patience of 2: `earlyStopping` returns {7, 5}. The best was epoch 5, so training stops at epoch 7 (DR-L3c-003) and keeps the knobs of epoch 5. Against a budget of 20 epochs, 0.65 of it is never spent (DR-L3c-004).

## In code

`earlyStopping` reads a list of losses; `train` runs minibatch SGD one epoch at a time and keeps the best knobs.

Uses: `MinibatchSgd`

```java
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
```

## On the shelf

No NumPy or PyTorch name: the check is a few lines in your own training loop, saving the knobs (for example with `torch.save`) whenever the validation loss improves.

## Referee

`BkEarlyStopping`: the Rule written as a scan and run on every loss sequence of up to seven epochs, patience 1 to 4; the page's {7, 5} and 0.65; patience 1 misses a later lower loss far more often than 3; the training loop replayed epoch by epoch; plain steps covering 1 − (1 − ηc)^t of the way, exactly.
