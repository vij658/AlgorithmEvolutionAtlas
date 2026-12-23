<!-- V2 · 2026-12-23 15:49 CST -->
# B-reverse-sampling · From noise to a picture

Layer 9 · level 3 · keep or derive: DERIVE

## The pressure

The trained model only guesses noise. Removing all of it in one go from pure static gives the average of every picture that could be there, which is a blur.

## The block

**Picture.** Start from static. Ask the model what the noise is, work out what the clean picture would then be, and put back a bit less noise than before. Ask again. The picture sharpens a little at every round.

**Rule.** From step t to an earlier step s: `e = model(x_t, t)`, `x0' = (x_t − sqrt(1 − keep_t)·e) / sqrt(keep_t)`, `x_s = sqrt(keep_s)·x0' + sqrt(1 − keep_s)·e`. Repeat down to s = 0, where keep_0 = 1.

**Cost.** one forward pass of the model per step, so S steps cost S passes; memory is one vector of n numbers beyond the model.

**Breaks when.** keep_t is 0, so the estimate of x0 divides by zero; or the steps are so few that the output still changes noticeably when the count is doubled.

**Unlocks.** B-guidance-strength, B-latent-diffusion.

## Logic, Fact and Story

**Logic** B-denoising-objective gives e, an estimate of E[eps | x_t]. Solve the Rule of B-forward-noising for x0 with eps replaced by e: that is x0'. To move to step s, apply the same Rule with keep_s to the pair (x0', e). This version adds no new randomness, so one start gives one result. The original sampler instead adds a fresh draw of noise at each step; it is a different update with the same model.

**Fact** F-S2-039: the DDIM authors keep the training objective and report sampling 10 to 50 times faster in wall-clock time, as of 2026-12-23.

**Story** [label: documented] Song, Meng and Ermon showed in 2020 that a model trained for the step-by-step random process can also be sampled along a shorter, non-Markovian one [src: src-song-2020].

## In numbers

One step from keep = 0.504 to keep = 0.72 with x = 1 and e = 0.5 gives 1.0389 (drill DR-L9a-005). Now let the data be normal with spread 2, use the best model, the 1000-step schedule and a start of 1. An ideal sampler returns about 2. The program returns 0.0254 in 1 jump, 1.4724 in 5, 1.8545 in 20, 1.9699 in 100 and 1.9969 in 1000.

## In code

Uses: `ForwardNoising`, `DenoisingObjective`

```java
package atlas;

/** Walk back from pure noise: guess the noise, estimate the clean vector, re-noise it a little less. */
public class ReverseSampling {
    /** From step t to an earlier step s, with no fresh randomness. */
    public static double[] step(double[] x, int t, int s, double[] keep, double[] noise) {
        double[] clean = ForwardNoising.mix(x, 1 / Math.sqrt(keep[t]), noise,
                -Math.sqrt(1 - keep[t]) / Math.sqrt(keep[t]));
        return ForwardNoising.forwardNoising(clean, keep[s], noise);
    }

    /** start is standard normal; steps falls from the noisiest step to 0, for example {1000, 750, ..., 0}. */
    public static double[] reverseSampling(double[] start, int[] steps, double[] keep,
            DenoisingObjective.Model model) {
        double[] x = start;
        for (int i = 0; i + 1 < steps.length; i++) {
            x = step(x, steps[i], steps[i + 1], keep, model.guess(x, steps[i]));
        }
        return x;
    }

    /** count jumps of nearly equal size from step last down to 0. */
    public static int[] spaced(int last, int count) {
        int[] steps = new int[count + 1];
        for (int i = 0; i <= count; i++) {
            steps[i] = (int) Math.round((double) last * (count - i) / count);
        }
        return steps;
    }
}
```

## On the shelf

A loop over time steps around the model; there is no single NumPy or PyTorch call.

## Referee

`referee/BkReverseSampling.java` builds noisy vectors from known parts: told the true noise, a step lands exactly on the earlier step and on the clean vector at 0. For normal data it compares with the exact path, which ends near 1.9999, reproduces 0.0254, 1.4724, 1.8545, 1.9699 and 1.9969, each closer, the drill 1.0389, and fails at keep 0.
