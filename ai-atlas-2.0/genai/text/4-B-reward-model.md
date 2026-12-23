<!-- V2 · 2026-12-23 16:07 CST -->
# B-reward-model · A score learned from comparisons

Layer 4 · level 14 · keep or derive: KEEP

## The pressure

People can judge only a tiny share of the answers a model can write. Training needs a number for any answer, including ones nobody has seen.

## The block

**Picture.** A trainee judge watches which dish the experts picked, over and over, then scores new dishes alone. Only the gaps between the scores ever had to be right.

**Rule.** `loss = mean −ln sigmoid(r(x, y_c) − r(x, y_r))`, where r is a model with weights w that reads prompt x and answer y and returns one number. In the toy class `r = w · features(y)`.

**Cost.** One forward and backward pass for each of the two answers in every pair; a second model to store, often as large as the one being tuned.

**Breaks when.** one answer of every pair can be told apart by w: then the gaps grow without bound as training goes on. Or new answers are unlike the judged ones, and the score is guesswork.

**Unlocks.** B-answer-reinforcement, B-reward-hacking.

## Logic, Fact and Story

**Logic** The loss is the negative log likelihood of the observed choices under the Bradley-Terry model (ai/B-maximum-likelihood), with the logistic function (ai/B-activation-functions) turning a gap into a chance. Its gradient is `−(1 − p)(f_c − f_r)`, with p the predicted chance of the choice that was made and f the features: surprising choices teach most. A deep scorer replaces w · f, with the same loss.

**Fact** F-S1-129: InstructGPT fitted its reward model to ranked pairs with this log sigmoid loss, as of 2026-12-23.

**Story** [label: documented] Ouyang and others used a learned reward of this kind to tune InstructGPT [src: src-ouyang-2022].

## In numbers

Answer A is chosen over B three times in four. The best gap is r_A − r_B = ln 3, about 1.0986, and the class reaches it (drill DR-L4b-002). If A wins every time, the gap is about 2.97 after 100 steps at rate 0.05 and 6.38 after 1000: it never settles.

## In code

Uses: `TrainingStep`

```java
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
```

## On the shelf

`torch.nn.functional.logsigmoid` of the score difference. AWS pointer: training jobs on Amazon SageMaker.

## Referee

`referee/BkRewardModel.java`: the loss against the exponential form and its gradient against differences; a shift shared by all answers changes neither; a 3 to 1 record fits to ln 3, as Newton finds; with one answer always chosen the gap keeps rising (2.97, 6.38) and the loss never reaches zero.
