<!-- V2 · 2026-12-23 15:36 CST -->
# B-warmup-and-decay · Warmup and decay over a long run

Layer 3 · level 12 · keep or derive: DERIVE

## The pressure

At the first steps the optimiser averages rest on one or two batches, yet the moves are nearly full size. At the end, full-size moves keep jumping around the low point.

## The block

**Picture.** Walk slowly out of the door, stride in the middle, and take small steps as you arrive.

**Rule.** `η_t = η_max·(t+1)/W` for t < W; after that `η_t = η_min + (η_max − η_min)·(1 + cos(π·(t − W)/(T − W)))/2`, with t the step from 0, W the warmup length, T the total, and η_min after T.

**Cost.** a few operations per step; no memory beyond the step count.

**Breaks when.** a resumed run restarts t at 0 and warms up again; or T is shorter than the run, which then sits at η_min.

**Unlocks.** none yet.

## Logic, Fact and Story

**Logic** B-training-step shows that the first Adam move is almost η for every weight with a slope, however noisy that slope is; a small η limits the harm while m and v fill. Near a low point the noise of a mini-batch gradient keeps the weights moving by an amount that grows with η, so lowering η lets them settle. The straight climb and the cosine are choices, not laws; ai/B-learning-rate-schedule holds others. W, T and η_max are found by trial.

**Fact** F-S1-022: the first GPT paper raised its rate linearly over 2000 updates and then lowered it along a cosine, as of 2026-12-23. F-S1-023: Goyal and others raised the rate over the first five epochs because an abrupt jump made large-batch training error spike, as of 2026-12-23.

**Story** [label: documented] Goyal and others used warmup for large batches in 2017, and the first GPT paper used warmup with cosine decay [src: src-goyal-2017, src-radford-2018].

## In numbers

Take η_max = 0.0003, η_min = 0.00003, W = 1000, T = 10000. The class gives 0.0001503 at t = 500, the peak at t = 999, the midpoint 0.000165 at t = 5500 (drill DR-L3a-009), and η_min from t = 10000 on.

## In code

Uses: `TrainingStep`

```java
package atlas;

/** The step size of update t: a straight climb, then half a cosine down to a floor. */
public class WarmupAndDecay {
    /** t counts from 0. Needs 0 < warmup < total. */
    public static double warmupAndDecay(int t, double peak, int warmup, int total, double floor) {
        if (warmup < 1 || total <= warmup || t < 0) {
            throw new IllegalArgumentException("need t >= 0 and 0 < warmup < total");
        }
        if (t < warmup) {
            return peak * (t + 1) / warmup;
        }
        double done = Math.min(1.0, (double) (t - warmup) / (total - warmup));
        return floor + (peak - floor) * (1 + Math.cos(Math.PI * done)) / 2;
    }

    /** One training step at the size the schedule gives; the optimiser state knows how many were taken. */
    public static double step(double[] weights, TrainingStep.Objective objective, TrainingStep.State state,
            double peak, int warmup, int total, double floor, double decay) {
        double rate = warmupAndDecay(state.steps, peak, warmup, total, floor);
        return TrainingStep.trainingStep(weights, objective, state, rate, decay);
    }
}
```

## On the shelf

`torch.optim.lr_scheduler`.

## Referee

`BkWarmupAndDecay` (exhaustive): every step of random schedules against a second form, rise then fall then floor, the update using the optimiser step count, warming again after a reset, and the page rates.
