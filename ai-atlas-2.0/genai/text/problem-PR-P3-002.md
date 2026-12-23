<!-- V1 · 2026-12-23 15:45 CST -->
# PR-P3-002 · One update from two uneven slices

## The ask

A batch has one document with 3 tokens to predict and another with 1, and it is run in two slices. Make the update the same as for the whole batch, keep one wild gradient from doing harm, and change the step size over the run.

## The walk

B-pretraining-objective is the mean surprise per predicted token. B-gradient-accumulation joins the slice gradients by token count. B-gradient-clipping caps the length of the joined gradient. B-warmup-and-decay sets the rate, and B-training-step's optimiser makes the update.

## The answer

```java
import atlas.*;
import java.util.*;

public class OneUpdate {
    public static void main(String[] args) {
        TransformerBlock.Weights[] none = new TransformerBlock.Weights[0];
        double[] gain = {1, 1, 1, 1};
        double[] shift = new double[4];
        int[] longer = {0, 1, 2, 3};
        int[] shorter = {4, 0};
        TrainingStep.Objective a = TrainingStep.differences(
                TrainingStep.tableLoss(List.of(longer), 4, none, gain, shift), 1e-5);
        TrainingStep.Objective b = TrainingStep.differences(
                TrainingStep.tableLoss(List.of(shorter), 4, none, gain, shift), 1e-5);
        TrainingStep.Objective both = TrainingStep.differences(
                TrainingStep.tableLoss(List.of(longer, shorter), 4, none, gain, shift), 1e-5);
        double[] table = new double[20];
        System.out.println(PretrainingObjective.pretrainingObjective(
                List.of(longer, shorter), new double[5][4], none, gain, shift));
        double[] joined = new double[20];
        GradientAccumulation.accumulate(table, new TrainingStep.Objective[] {a, b}, new int[] {3, 1}, joined);
        double[] whole = new double[20];
        both.lossAndGradient(table, whole);
        double gap = 0;
        for (int i = 0; i < 20; i++) {
            gap = Math.max(gap, Math.abs(joined[i] - whole[i]));
        }
        System.out.println(gap < 1e-8);
        TrainingStep.State state = new TrainingStep.State(20);
        double before = both.lossAndGradient(table, new double[20]);
        for (int t = 0; t < 40; t++) {
            double[] g = new double[20];
            GradientAccumulation.accumulate(table, new TrainingStep.Objective[] {a, b}, new int[] {3, 1}, g);
            GradientClipping.gradientClipping(g, 1.0);
            double rate = WarmupAndDecay.warmupAndDecay(state.steps, 0.05, 10, 40, 0.005);
            TrainingStep.update(table, g, state, rate, 0.01);
        }
        System.out.println(both.lossAndGradient(table, new double[20]) < before);
        for (int t : new int[] {0, 9, 25, 40}) {
            System.out.println(WarmupAndDecay.warmupAndDecay(t, 0.05, 10, 40, 0.005));
        }
    }
}
```

The model is the smallest possible: a table of 5 tokens of width 4 and no transformer blocks. With the table all zero every token gets the same chance, so the first number printed is ln 5, about 1.609 (drill DR-P2-014).

The joint gradient matches the gradient of the whole batch, because each slice mean is weighted by its tokens. A plain average of the two means would give the single token too much say: for slice gradients 2 and 6 the right value is 3, not 4 (drill DR-L3a-006). Clip once, after joining, and take the rate once per update, not once per slice.

The rate starts at 0.005 (drill DR-P3-006), reaches the peak of 0.05 at the tenth step, is 0.0275 halfway down (drill DR-P3-007) and ends at the floor of 0.005. After 40 updates the program confirms that the loss fell.

Gradients here come from central differences, a stand-in that is only usable on a toy.
