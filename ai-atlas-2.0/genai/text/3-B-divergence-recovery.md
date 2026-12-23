<!-- V2 · 2026-12-23 15:47 CST -->
# B-divergence-recovery · Watching a run and rolling back

Layer 3 · level 13 · keep or derive: DERIVE

## The pressure

A loss that jumps, or turns into not-a-number, does not heal by itself: the update it caused is in the weights and in the averages, and every later step starts from there.

## The block

**Picture.** A climber checks each hold. When one breaks, go back to the last anchor, leave that hold alone and climb on by the others.

**Rule.** `bad = not finite(loss) or loss > φ · usual`: usual is a running mean of recent good losses, φ > 1. On bad: restore the last save, mark this batch as skipped, continue from the saved position.

**Cost.** the replayed steps since the last save, plus one save every `every` steps.

**Breaks when.** the harm came before the last save (the save itself is poisoned, so keep older ones); the loss drifts up slowly and never crosses φ; or the cause is not the batch, and skipping batches does not help.

**Unlocks.** none yet.

## Logic, Fact and Story

**Logic** From B-run-checkpointing, restoring returns weights, averages and position exactly, so the replay repeats the good steps. From B-gradient-clipping, a gradient that is not finite stops the update, and a large one is shortened, which lowers the risk but does not remove it. Each rollback marks one more batch, so with finitely many batches the loop ends.

**Fact** F-S1-117: the PaLM team saw about twenty spikes in the loss and recovered by restarting from a checkpoint roughly 100 steps earlier and skipping batches near the spike, as of 2026-12-23.

**Story** [label: documented] During the PaLM run loss spikes appeared, and going back and skipping nearby data got past them [src: src-chowdhery-2022].

## In numbers

Ten batches on a toy loss, a save every 4, and batch 6 (counting from 0) pulls toward a far target. The class rolls back to position 4, replays 2 good batches (drill DR-L3b-010), and returns 6 as the only skipped position.

## In code

Uses: `GradientClipping`, `RunCheckpointing`, `TrainingStep`

```java
package atlas;

/** Watch the loss; on a jump or a non-number, return to the last save and leave that batch out. */
public class DivergenceRecovery {
    public static boolean diverged(double loss, double usual, double factor) {
        return Double.isNaN(loss) || Double.isInfinite(loss) || loss > factor * usual;
    }

    /** Trains over the batches from run.position and returns the positions left out. Losses must be positive. */
    public static java.util.Set<Integer> divergenceRecovery(RunCheckpointing.Run run,
            TrainingStep.Objective[] batches, double rate, double decay, double limit, int every, double factor) {
        java.util.Set<Integer> skipped = new java.util.TreeSet<>();
        byte[] saved = RunCheckpointing.runCheckpointing(run);
        double usual = Double.POSITIVE_INFINITY;
        double savedUsual = usual;
        RunCheckpointing.Run now = run;
        while (now.position < batches.length) {
            int at = now.position;
            if (!skipped.contains(at)) {
                double loss;
                try {
                    loss = GradientClipping.step(now.weights, batches[at], now.state, rate, decay, limit);
                } catch (ArithmeticException notFinite) {
                    loss = Double.NaN;
                }
                if (diverged(loss, usual, factor)) {
                    skipped.add(at);
                    now = RunCheckpointing.restore(saved);
                    usual = savedUsual;
                    continue;
                }
                usual = Double.isInfinite(usual) ? loss : 0.9 * usual + 0.1 * loss;
            }
            now.position = at + 1;
            if (now.position % every == 0) {
                saved = RunCheckpointing.runCheckpointing(now);
                savedUsual = usual;
            }
        }
        System.arraycopy(now.weights, 0, run.weights, 0, run.weights.length);
        run.state = now.state;
        run.position = now.position;
        return skipped;
    }
}
```

## On the shelf

no NumPy or PyTorch name.

## Referee

`BkDivergenceRecovery` (identity): 500 runs with bad batches end bit for bit like runs without them, replays counted, the page case, and two break cases: a poisoned save and slow drift.
