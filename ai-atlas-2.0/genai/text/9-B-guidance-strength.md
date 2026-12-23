<!-- V2 · 2026-12-23 15:51 CST -->
# B-guidance-strength · Following the request more strongly

Layer 9 · level 4 · keep or derive: KEEP

## The pressure

A model given a request and a noisy picture often leans on the picture and half ignores the request. The result is plausible but not what was asked for.

## The block

**Picture.** Ask the model twice, once with the request and once without. The difference between the answers is what the request adds. Take the answer without it and move along that difference, further than one full length.

**Rule.** `e = e_without + g·(e_with − e_without)`, where the two e are noise guesses of length n for the same x_t and t, and g is the strength: 0 ignores the request, 1 is the model as trained, above 1 pushes past it.

**Cost.** two model passes per sampling step instead of one, plus n multiply-adds.

**Breaks when.** the model never saw training examples with the request left out, so e_without means nothing; or g is so large that outputs leave the range of real data or all look alike.

**Unlocks.** none yet.

## Logic, Fact and Story

**Logic** The Rule is a straight line through two points, taken beyond the second one when g > 1. B-reverse-sampling does not care where e came from, so the combined guess drops into the same loop. The price is variety: results crowd toward what most strongly signals the request. Some write the same line as (1 + w)·e_with − w·e_without, which is g = 1 + w.

**Fact** F-S2-051: Ho and Salimans trained one model both with and without the condition and combined the two, trading diversity for quality with no separate classifier, as of 2026-12-23.

**Story** [label: documented] Their 2022 paper on classifier-free guidance removed the need to train a second network to steer a diffusion model [src: src-ho-2022].

## In numbers

For one number with e_without = 0.2, e_with = 0.5 and g = 3 the combined guess is 0.2 + 3 × 0.3 = 1.1 (drill DR-L9a-007): outside the interval between the two guesses.

## In code

Uses: `ReverseSampling`, `DenoisingObjective`

```java
package atlas;

/** Two guesses of the noise, with and without the request; push further in the direction the request moves it. */
public class GuidanceStrength {
    /** g = 0 ignores the request, g = 1 follows it as trained, g above 1 exaggerates it. */
    public static double[] combine(double[] without, double[] with, double g) {
        double[] out = new double[without.length];
        for (int i = 0; i < out.length; i++) {
            out[i] = without[i] + g * (with[i] - without[i]);
        }
        return out;
    }

    /** A model that can be handed to the sampler; each call runs both models once. */
    public static DenoisingObjective.Model guidanceStrength(DenoisingObjective.Model without,
            DenoisingObjective.Model with, double g) {
        return (x, t) -> combine(without.guess(x, t), with.guess(x, t), g);
    }

    public static double[] sample(double[] start, int[] steps, double[] keep, DenoisingObjective.Model without,
            DenoisingObjective.Model with, double g) {
        return ReverseSampling.reverseSampling(start, steps, keep, guidanceStrength(without, with, g));
    }
}
```

## On the shelf

`torch.lerp` from the unconditional guess to the conditional one with weight g.

## Referee

`referee/BkGuidanceStrength.java` checks that g = 0 and g = 1 give the two guesses, that the line equals the (1 + w) form and leaves the interval when g is above 1, that each sampling step runs both models once, and that sampling equals a loop written by hand. It computes 1.1. The trade of variety for fit needs a trained model and is not decided.
