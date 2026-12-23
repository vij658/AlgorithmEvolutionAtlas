<!-- V2 · 2026-12-23 16:05 CST -->
# B-learning-rate-schedule · Warmup and decay of the step

Layer 3 · level 5 · keep or derive: DERIVE

## The pressure

With a fixed step, minibatch SGD never settles. At the best line the slope of a single row is still not 0 (layer 2 found 1.2, DR-L2a-040), so the knobs keep jittering around the bottom. At the very start, with knobs set at random, the full step can be too long and blow the loss up.

## The block

**Picture.** Driving to an address: creep out of the parking space, go fast on the open road, slow down as you get near, and crawl into the spot. The step size follows the same plan.

**Rule.** For step t (counting from 0), a ramp of W steps, T steps in all, a peak `η_max` and a floor `η_min`:

- ramp: `η_t = η_max (t + 1) / W` while t < W
- decay: `η_t = η_min + (η_max − η_min) (1 + cos(π (t − W) / (T − W))) / 2` while W ≤ t < T
- then the usual step: `w ← w − η_t g_t`

**Cost.** One cosine per step; nothing else changes.

**Breaks when.** The peak is too large for the curvature c of some direction: once `η c > 2` that direction grows each step (B-curvature) and no ramp saves it; a program can test `η_max · c_max < 2`. Or T is shorter than the real run, so the rest is spent at the floor.

**Unlocks.** none yet in this tree.

## Logic, Fact and Story

**Logic** Take a parabola of curvature c and a noisy slope `g = c w + ξ` with `Var(ξ) = σ²`, the noise of minibatch SGD. One step gives `w' = (1 − ηc) w − η ξ`. Once the jitter has settled, its variance V obeys `V = (1 − ηc)² V + η² σ²`, so `V = η σ² / (c (2 − ηc))`. For small η the jitter is proportional to η: with a fixed batch, shrinking the step is the way to shrink it. Big steps early cover the distance; the decay buys the final precision. The ramp keeps `ηc < 2` while the random start sits where the curvature is large.

**Fact** F-S1-092 and F-S1-093 (both as of 2026-12-23) back the Story.

**Story** [label: documented] In 2016 Loshchilov and Hutter let the step fall along half a cosine and then restart, and reported comparable results in two to four times fewer epochs [src: src-sgdr-2016]. In 2017 Goyal and colleagues trained on ImageNet with batches of 8192; jumping straight to the large step made the training error spike, so they raised it gradually over the first 5 epochs [src: src-goyal-2017].

## In numbers

With a ramp of 100 steps to a peak of 0.1, step 50 uses 0.05 (DR-L3c-007). On a parabola of curvature 2 with slope noise of variance 4, a fixed step of 0.1 leaves the knob jittering with variance about 0.111 (DR-L3c-008); a step of 0.05 brings it down to about 0.053 (DR-L3c-009).

## In code

`learningRateSchedule` gives the step for each step number; `train` is minibatch SGD that asks it before every step.

Uses: `MinibatchSgd`, `SeededRandomness`, `GradientDescent`

```java
package atlas;

/** The step size as a function of the step number: up a ramp,
 *  then down half a cosine to a floor. */
public class LearningRateSchedule {
    /** The step size for step t, counting from 0. */
    public static double learningRateSchedule(
            int t, int warmup, int total, double peak, double floor) {
        if (t < warmup) {
            return peak * (t + 1) / warmup;
        }
        if (t >= total) {
            return floor;
        }
        double done = (double) (t - warmup) / (total - warmup);
        return floor
                + (peak - floor) * (1 + Math.cos(Math.PI * done)) / 2;
    }

    /** Minibatch SGD whose step follows the schedule. */
    public static double[] train(
            MinibatchSgd.BatchGradient slope, double[][] x,
            double[] y, double[] start, int warmup, int total,
            double peak, double floor, int batch, long seed) {
        SeededRandomness r = new SeededRandomness(seed);
        double[] knobs = start.clone();
        for (int t = 0; t < total; t++) {
            int[] rows = MinibatchSgd.draw(r, y.length, batch);
            double[][] xs = new double[batch][];
            double[] ys = new double[batch];
            for (int i = 0; i < batch; i++) {
                xs[i] = x[rows[i]];
                ys[i] = y[rows[i]];
            }
            double eta = learningRateSchedule(
                    t, warmup, total, peak, floor);
            knobs = GradientDescent.step(
                    knobs, slope.at(knobs, xs, ys), eta);
        }
        return knobs;
    }

    /** On a parabola of curvature c with slope noise of variance
     *  s2, the spread of the knob a fixed step eta settles to. */
    public static double noiseFloor(double c, double s2, double eta) {
        return eta * s2 / (c * (2 - eta * c));
    }
}
```

## On the shelf

PyTorch: `torch.optim.lr_scheduler.LinearLR` for the ramp and `CosineAnnealingLR` for the half cosine (its `eta_min` is the floor), joined by `SequentialLR` at the end of the ramp.

## Referee

`BkLearningRateSchedule`: the ramp against η_max (t + 1) / W and the decay against the same curve by the half-angle identity; the scheduled walk replayed by hand; the jitter 0.111 and 0.053 from the variance recursion and a seeded run; the knob shrinks whenever η_max c < 2 and grows at the peak when it is above 2.
