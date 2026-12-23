<!-- V2 · 2026-12-23 15:45 CST -->
# B-low-rank-adapter · Small added matrices

Layer 4 · level 13 · keep or derive: KEEP

## The pressure

Tuning every weight needs optimiser memory for every weight, and every task leaves a full copy of the model behind.

## The block

**Picture.** Leave the big machine sealed. Bolt a narrow side pipe beside it: squeeze the input down to a few numbers, stretch them back, add the result to the machine's output. Only the pipe is adjusted.

**Rule.** `y = W x + B (A x)`, with W: (out × in) frozen, A: (r × in) and B: (out × r) trained, r much smaller than in and out. B starts at zero, so the start is exactly the old model.

**Cost.** `r (in + out)` trained weights in place of `in · out`; the same number of extra multiply-adds per input.

**Breaks when.** the change the task needs has a higher rank than r: the loss then stops above zero however long you train.

**Unlocks.** B-adapter-merging.

## Logic, Fact and Story

**Logic** BA has rank at most r (ai/B-low-rank-factorisation), so training A and B searches only the changes of that rank. The frozen W still takes part in the forward and backward passes, but needs no gradient of its own and no optimiser state. If both A and B started at zero, both gradients would be zero and nothing would move; so A starts non-zero. One small pair per task can share one W.

**Fact** F-A0-007: LoRA freezes the pretrained weights and trains added low-rank matrices, so far fewer parameters change during fine-tuning, as of 2026-12-23.

**Story** [label: documented] Hu and others proposed this as LoRA [src: src-hu-2021].

## In numbers

One square matrix of width 4096 holds 16777216 weights; an adapter of rank 8 holds 65536 (drill DR-A0-005), under four in a thousand (drill DR-L4a-005). In a 2 × 2 toy, a wanted change of rank 1 is fitted by r = 1 with loss near 0; a change of rank 2 leaves a loss of about 0.23.

## In code

Uses: `QueryKeyValue`, `TrainingStep`

```java
package atlas;

/** y = W x + B (A x): W stays frozen, only the thin A (r x in) and B (out x r) are trained. */
public class LowRankAdapter {
    /** One input per row of x; one output per row of the result. */
    public static double[][] lowRankAdapter(double[][] x, double[][] w, double[][] a, double[][] b) {
        double[][] out = QueryKeyValue.linear(x, w);
        double[][] side = QueryKeyValue.linear(QueryKeyValue.linear(x, a), b);
        for (int i = 0; i < out.length; i++) {
            for (int j = 0; j < out[i].length; j++) {
                out[i][j] += side[i][j];
            }
        }
        return out;
    }

    /** Trains a and b in place toward the targets under half the mean squared error; returns the last loss. */
    public static double train(double[][] x, double[][] target, double[][] w, double[][] a, double[][] b,
            int steps, double rate) {
        int r = a.length;
        int in = a[0].length;
        double[] packed = new double[r * in + b.length * r];
        for (int k = 0; k < r; k++) {
            System.arraycopy(a[k], 0, packed, k * in, in);
        }
        for (int j = 0; j < b.length; j++) {
            System.arraycopy(b[j], 0, packed, r * in + j * r, r);
        }
        TrainingStep.Objective objective = (p, gradient) -> {
            unpack(p, a, b);
            java.util.Arrays.fill(gradient, 0);
            double[][] h = QueryKeyValue.linear(x, a);
            double[][] y = lowRankAdapter(x, w, a, b);
            double loss = 0;
            for (int i = 0; i < x.length; i++) {
                for (int j = 0; j < b.length; j++) {
                    double miss = y[i][j] - target[i][j];
                    double g = miss / x.length;
                    loss += 0.5 * miss * miss / x.length;
                    for (int k = 0; k < r; k++) {
                        gradient[r * in + j * r + k] += g * h[i][k];
                        for (int c = 0; c < in; c++) {
                            gradient[k * in + c] += b[j][k] * g * x[i][c];
                        }
                    }
                }
            }
            return loss;
        };
        TrainingStep.State state = new TrainingStep.State(packed.length);
        for (int s = 0; s < steps; s++) {
            TrainingStep.trainingStep(packed, objective, state, rate, 0);
        }
        return objective.lossAndGradient(packed, new double[packed.length]);
    }

    private static void unpack(double[] p, double[][] a, double[][] b) {
        int r = a.length;
        int in = a[0].length;
        for (int k = 0; k < r; k++) {
            System.arraycopy(p, k * in, a[k], 0, in);
        }
        for (int j = 0; j < b.length; j++) {
            System.arraycopy(p, r * in + j * r, b[j], 0, r);
        }
    }
}
```

## On the shelf

No NumPy or PyTorch name. AWS pointer: training jobs on Amazon SageMaker.

## Referee

`referee/BkLowRankAdapter.java`: output against one summed matrix; rank at most r; only A and B move; a zero start stays; the toy's rank 1 change fits, its rank 2 change stops at (5 − √13)/6; the counts.
