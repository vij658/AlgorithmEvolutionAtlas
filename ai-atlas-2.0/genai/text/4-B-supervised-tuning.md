<!-- V3 · 2026-12-23 15:44 CST -->
# B-supervised-tuning · Tuning on examples of good answers

Layer 4 · level 12 · keep or derive: KEEP

## The pressure

A pretrained model continues whatever it sees. Given a question it may well write three more questions, because that is what often follows one.

## The block

**Picture.** Keep training, on a much smaller pile: conversations where the answer is the kind you want. The weights start where pretraining left them.

**Rule.** `w = w_pretrained; repeat: w = step(w, loss on templated examples)`, where `loss = mean −ln p(true next token)`. The pretrained copy is kept.

**Cost.** A full training step per update on every weight, plus optimiser memory and one stored copy of the weights per task.

**Breaks when.** the examples use another template than the one used later; or the examples are few and narrow, so that other skills drift.

**Unlocks.** B-answer-only-loss, B-low-rank-adapter, B-distillation, B-worked-steps, B-preference-pairs.

## Logic, Fact and Story

**Logic** The objective is that of pretraining (B-pretraining-objective) and the update is one optimiser step (B-training-step). Only the data changes, and the starting point. Any probability the wanted continuation gains is taken from the others, since each distribution adds to 1. The toy class uses a table of next-token scores, where the gradient of a row is `p − truth`, so the effect can be followed by hand.

**Fact** F-S1-033: Wei and others fine-tuned a model on many tasks written as instructions and reported much better results on tasks it had not been tuned on, as of 2026-12-23.

**Story** [label: documented] Instruction tuning was studied by Wei and others [src: src-wei-2021].

## In numbers

Three tokens: question, more-question, answer. Before tuning, after `question` the chance of `more-question` is 0.8 and of `answer` 0.1, so the loss on the pair (question, answer) is ln 10, about 2.303. After 100 steps at rate 0.1 the chance of `answer` is about 0.987 and the loss about 0.013 (drill DR-L4a-003).

## In code

Uses: `TrainingStep`, `OutputHead`

```java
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
```

## On the shelf

`torch.optim.AdamW` on a pretrained model. AWS pointer: the model customisation features of Amazon Bedrock and training jobs on Amazon SageMaker.

## Referee

`referee/BkSupervisedTuning.java`: loss and gradient against central differences; tuning against a second Adam; pretrained weights and unseen rows unchanged; each row adds to 1; the page numbers. Drift of other skills is not tested.
