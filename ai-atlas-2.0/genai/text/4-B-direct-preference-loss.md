<!-- V2 · 2026-12-23 16:10 CST -->
# B-direct-preference-loss · Learning preferences without a reward model

Layer 4 · level 14 · keep or derive: DERIVE

## The pressure

Reward model, value model, frozen copy and sampling loop are four moving parts, and the loop is often unstable. The pairs are already there.

## The block

**Picture.** Skip the judge. Show the cook each pair and tell him: lean toward the chosen dish and away from the other, measured from how you used to cook.

**Rule.** `loss = −ln sigmoid(β [ln(p(y_c)/p0(y_c)) − ln(p(y_r)/p0(y_r))])`, p the model being trained, p0 the frozen reference, β > 0, and ln p(y) the sum of the next-token log chances of answer y.

**Cost.** Two answers through the model and through the reference per pair; no sampling during training.

**Breaks when.** the loss falls while the chance of the chosen answer also falls, because the rejected one fell faster; a program can check this on any batch.

**Unlocks.** nothing yet; a problem of this layer will stand on it.

## Logic, Fact and Story

**Logic** Derivation. `E_p[r] − β KL(p ‖ p0)` is largest at `p* = p0 e^(r/β) / Z` (B-reference-penalty derives it; ai/B-kl-divergence). Solve for the reward: `r = β ln(p*/p0) + β ln Z`. Put r into the Bradley-Terry chance of B-preference-pairs: Z depends only on the prompt, so it cancels in the difference. The log likelihood of the pairs is then the loss above, with the model itself standing in for the reward. ln p(y) is the answer length times B-next-token-loss, negated.

**Fact** F-S1-124: the DPO loss is the negative log sigmoid of β times the gap between the two log probability ratios, as of 2026-12-23.

**Story** [label: documented] Rafailov and others named it direct preference optimisation [src: src-rafailov-2023].

## In numbers

At the start p = p0 and the loss is ln 2, about 0.693. With β = 1, doubling the chosen chance and halving the rejected one gives ln 4 inside the sigmoid and a loss of about 0.223 (drill DR-L4b-006). If chosen goes from 0.25 to 0.2 and rejected from 0.25 to 0.025, the loss still falls, to about 0.118.

## In code

Uses: `NextTokenLoss`, `OutputHead`, `TrainingStep`

```java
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
```

## On the shelf

`torch.nn.functional.logsigmoid`. AWS pointer: training jobs on Amazon SageMaker.

## Referee

`referee/BkDirectPreferenceLoss.java`: the loss against its logistic form; at the best penalised model it equals the Bradley-Terry loss of the true reward, so the constant cancels; a 3 to 1 record fits to ln 3; the first step follows the gradient; log probabilities add; ln 2, 0.223 and 0.118 while the chosen chance fell.
