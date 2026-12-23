<!-- V1 · 2026-12-23 15:45 CST -->
# PR-P3-004 · The gradient that became zero

## The ask

A short format has 11 significant bits and exponents from -14 to 15. Three gradients are 0.00000001, 0.001 and 100. Get all three through it.

## The walk

B-mixed-precision rounds into the short format and keeps wide weights for the update. B-loss-scaling multiplies before rounding and divides after, halving the factor when something overflows.

## The answer

```java
import atlas.*;

public class SmallGradients {
    public static void main(String[] args) {
        MixedPrecision.Format f = new MixedPrecision.Format(11, -14, 15);
        double[] g = {1e-8, 0.001, 100};
        System.out.println(MixedPrecision.round(g, f)[0]);
        double factor = 1024;
        double[] back = LossScaling.lossScaling(g, factor, f);
        while (back == null) {
            factor /= 2;
            back = LossScaling.lossScaling(g, factor, f);
        }
        System.out.println(factor + " " + (back[0] > 0));
        System.out.println(back[0]);
        double[] wide = {1.0};
        double narrow = 1.0;
        for (int t = 0; t < 100; t++) {
            wide[0] += 0.0001;
            narrow = MixedPrecision.round(narrow + 0.0001, f);
        }
        System.out.println(narrow + " " + wide[0]);
        LossScaling.Scale scale = new LossScaling.Scale(1024);
        double[] master = {1.0, 1.0, 1.0};
        TrainingStep.Objective fixed = (w, out) -> {
            System.arraycopy(g, 0, out, 0, g.length);
            return 1.0;
        };
        TrainingStep.State state = new TrainingStep.State(3);
        boolean first = LossScaling.step(master, fixed, state, 0.001, 0, f, scale, 1000);
        boolean second = LossScaling.step(master, fixed, state, 0.001, 0, f, scale, 1000);
        System.out.println(first + " " + second + " " + scale.factor + " " + state.steps);
    }
}
```

Rounded as it is, the first gradient becomes 0. At a scale of 1024 the large one passes 65504, the largest number of the format (drill DR-P3-015), so the step is refused. Halving once gives 512: the large one becomes 51200 (drill DR-P3-016) and fits, and the tiny one comes back as about 0.000000010012 (drill DR-P3-017), not zero.

The second part of the program shows why the weights stay wide. A weight of 1 given 0.0001 a hundred times never leaves 1.0 in the short format, while the wide copy reaches 1.01 (drill DR-P3-018).

In the last part the first call skips the update and halves the factor, and the second takes it, so the optimiser counts one step. The factor found is the largest power of two tried that did not overflow for this gradient; a later, smaller gradient would allow it to grow again.
