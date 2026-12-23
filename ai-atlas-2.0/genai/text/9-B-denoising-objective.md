<!-- V2 · 2026-12-23 15:47 CST -->
# B-denoising-objective · Learning to guess the noise

Layer 9 · level 2 · keep or derive: KEEP

## The pressure

Forward noising turns any picture into static, but nothing yet turns static back. A model needs examples with right answers, and nobody has labelled the way from noise to pictures.

## The block

**Picture.** Noise a picture yourself. You then know exactly which noise you added. Show the model the noisy picture and the step number, ask for the noise, and score how far off it is. Every picture gives endless practice pairs.

**Rule.** `L = mean over examples, t and eps of (1/n)·‖eps − model(x_t, t)‖²`, with `x_t = sqrt(keep_t)·x0 + sqrt(1 − keep_t)·eps`. The model returns n numbers for n numbers; t is drawn from 1 to T.

**Cost.** one training example costs one noising (n multiply-adds), one forward and one backward pass of the model.

**Breaks when.** the model is not told t, so it must give one answer for faint noise and for heavy noise; or training draws t from a range that leaves out steps the sampler will later visit.

**Unlocks.** B-reverse-sampling, B-flow-matching.

## Logic, Fact and Story

**Logic** B-forward-noising makes the training pair for free. For squared error the best possible answer is the average of all noises that could have produced this x_t, E[eps | x_t]. The model learns that average, not the one noise that was drawn, so the loss cannot reach zero. One case can be solved by hand: if each clean number is normal with mean 0 and spread s, then `E[eps | x_t] = x_t · sqrt(1 − keep_t) / (keep_t·s² + 1 − keep_t)`, the ratio E[eps·x_t] / E[x_t²]. ai/B-mlp, or a larger network, has to discover such a map from samples.

**Fact** F-S2-038: Ho, Jain and Abbeel tied a reweighted form of their training bound to denoising score matching, as of 2026-12-23.

**Story** [label: documented] The 2020 paper by Ho and others showed that a diffusion model trained with this kind of weighted objective could make good pictures [src: src-ho-2020].

## In numbers

With s = 2 and keep = 0.504 the best weight on x_t is sqrt(0.496) / (0.504 × 4 + 0.496) = 0.2804, and the loss that remains is 1 − 0.496 / 2.512 = 0.8025 (drill DR-L9a-003). A run of 400000 random examples in the program averages 0.8029. A guess of all zeros would score 1.

## In code

Uses: `ForwardNoising`

```java
package atlas;

/** Noise a clean example, ask the model which noise was added, score the squared miss. */
public class DenoisingObjective {
    /** Any network that takes a noisy vector and its step and returns a vector of the same length. */
    public interface Model {
        double[] guess(double[] x, int t);
    }

    /** Mean squared difference. */
    public static double squaredError(double[] guess, double[] truth) {
        double sum = 0;
        for (int i = 0; i < truth.length; i++) {
            sum += (guess[i] - truth[i]) * (guess[i] - truth[i]);
        }
        return sum / truth.length;
    }

    /** The loss of one training example: keep comes from the noising schedule, noise is the known answer. */
    public static double denoisingObjective(double[] x0, int t, double[] keep, double[] noise, Model model) {
        double[] noisy = ForwardNoising.forwardNoising(x0, keep[t], noise);
        return squaredError(model.guess(noisy, t), noise);
    }

    /** The best guess when the clean numbers are normal with mean 0 and spread s: a known answer to test with. */
    public static Model bestForNormalData(double s, double[] keep) {
        return (x, t) -> {
            double weight = Math.sqrt(1 - keep[t]) / (keep[t] * s * s + 1 - keep[t]);
            double[] out = new double[x.length];
            for (int i = 0; i < x.length; i++) {
                out[i] = weight * x[i];
            }
            return out;
        };
    }
}
```

## On the shelf

`torch.nn.functional.mse_loss` between the drawn noise and the model's output.

## Referee

`referee/BkDenoisingObjective.java` noises normal data by hand: the best weight matches the sampled regression slope, the best and all-zero guesses average 0.8025 and 1 within six deviations, the best beats nearby weights, and one weight shared across steps loses more. The page numbers 0.2804 and 0.8025 are computed; its 0.8029 is one seeded run.
