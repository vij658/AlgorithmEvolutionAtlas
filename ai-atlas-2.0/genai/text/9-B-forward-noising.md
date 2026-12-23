<!-- V2 · 2026-12-23 15:45 CST -->
# B-forward-noising · Adding noise in steps

Layer 9 · level 1 · keep or derive: KEEP

## The pressure

A text model builds its output one token at a time from a short list of choices. A picture has hundreds of thousands of numbers that must agree, and no obvious order in which to choose them. Making one from nothing is hard; destroying one is easy.

## The block

**Picture.** Take a clean picture and, step by step, fade it a little and sprinkle on random noise. After many steps only noise is left. Any step can be reached in one jump, without doing the ones before it.

**Rule.** `x_t = sqrt(keep_t) · x0 + sqrt(1 − keep_t) · eps`, where `keep_t = (1 − β1)·…·(1 − βt)`. x0 is the clean vector (n numbers), eps is n independent standard normal draws, β is the small noise variance of each step, and keep_t is the share of the clean variance left after t steps.

**Cost.** one jump costs n multiply-adds and n random draws, whatever t is; the table keep has T + 1 numbers.

**Breaks when.** some β is outside 0 to 1, so a square root has no value; or keep_T is not near 0, so the last step still shows the picture and sampling cannot honestly start from pure noise; or x0 is not scaled to about size 1, so the schedule means something else.

**Unlocks.** B-denoising-objective, B-flow-matching.

## Logic, Fact and Story

**Logic** One step is `x_t = sqrt(1 − βt)·x_(t−1) + sqrt(βt)·e`. Do two. The clean part is multiplied by sqrt((1 − β1)(1 − β2)). The two noises are independent, so by ai/A-expectation-linear their variances add: (1 − β2)·β1 + β2 = 1 − (1 − β1)(1 − β2). A sum of normal draws is normal, so the pair equals one draw with that variance. Repeat for t steps and the Rule appears. ai/B-monte-carlo-estimate then lets training pick a random t and a random eps for each example and still be right on average.

**Fact** none.

**Story** [label: documented] Sohl-Dickstein and co-authors borrowed from physics far from equilibrium in 2015: destroy the structure of data gradually, then learn to run the process backwards [src: src-sohl-dickstein-2015].

## In numbers

Take β = 0.1, 0.2, 0.3. Then keep_3 = 0.9 × 0.8 × 0.7 = 0.504 (drill DR-L9a-001), so x_3 holds 0.7099 of x0 plus 0.7043 of a standard normal draw. With 1000 steps and β rising evenly from 0.0001 to 0.02, the program gets keep_1000 = 0.000040: the clean signal is multiplied by 0.0064.

## In code

Uses: none

```java
package atlas;

/** Mix a clean vector with standard normal noise; any step is reached in one jump. */
public class ForwardNoising {
    /** keep[0] = 1 and keep[t] = keep[t-1] * (1 - beta[t-1]): the share of the clean variance left after t steps. */
    public static double[] keep(double[] beta) {
        double[] keep = new double[beta.length + 1];
        keep[0] = 1;
        for (int t = 1; t <= beta.length; t++) {
            keep[t] = keep[t - 1] * (1 - beta[t - 1]);
        }
        return keep;
    }

    /** One small step: shrink x and add a little fresh noise. */
    public static double[] step(double[] x, double beta, double[] noise) {
        return mix(x, Math.sqrt(1 - beta), noise, Math.sqrt(beta));
    }

    /** All t steps at once; keepT is keep[t] and noise is one standard normal draw per number. */
    public static double[] forwardNoising(double[] x0, double keepT, double[] noise) {
        return mix(x0, Math.sqrt(keepT), noise, Math.sqrt(1 - keepT));
    }

    /** a*x + b*y, number by number. */
    public static double[] mix(double[] x, double a, double[] y, double b) {
        double[] out = new double[x.length];
        for (int i = 0; i < x.length; i++) {
            out[i] = a * x[i] + b * y[i];
        }
        return out;
    }
}
```

## On the shelf

`torch.randn_like` draws eps in the shape of x0; the rest is two multiplications and one addition.

## Referee

`referee/BkForwardNoising.java` runs the small steps one by one: two steps equal one jump exactly, 200000 seeded copies match the mean and variance of the Rule within six deviations while a jump that forgets to shrink fails, a beta above 1 has no value, and it computes keep 0.504 and 0.000040.
