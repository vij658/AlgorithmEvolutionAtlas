<!-- V1 · 2026-12-23 16:02 CST -->
# PR-P9-002 · Noise it and take it back

## The ask

A clean value is 2. Two noising steps each have variance 0.1, and one noise draw is fixed at minus 1. Jump to step 2 in one go, then take one sampling step straight back to step 0 with the true noise as the guess. Separately, if clean values are normal with spread 2, what loss does the best possible noise guess leave at step 2, and why is it higher than at a noisier step?

## The walk

B-forward-noising gives the share of the clean variance left and the jump to any step. B-reverse-sampling estimates the clean value from a noisy one and a noise guess. B-denoising-objective scores the guess, and its best guess for normal data is known in closed form.

## The answer

```java
import atlas.*;

public class NoiseAndBack {
    public static void main(String[] args) {
        double[] keep = ForwardNoising.keep(new double[] {0.1, 0.1});
        double[] clean = {2};
        double[] noise = {-1};
        double[] noisy = ForwardNoising.forwardNoising(clean, keep[2], noise);
        System.out.println(keep[2]);
        System.out.println(noisy[0]);
        System.out.println(ReverseSampling.step(noisy, 2, 0, keep, noise)[0]);
        DenoisingObjective.Model zero = (x, t) -> new double[x.length];
        System.out.println(DenoisingObjective.denoisingObjective(clean, 2, keep, noise, zero));
        DenoisingObjective.Model best = DenoisingObjective.bestForNormalData(2, keep);
        java.util.Random r = new java.util.Random(1);
        double sum = 0;
        int n = 2000000;
        for (int i = 0; i < n; i++) {
            double[] x0 = {2 * r.nextGaussian()};
            double[] e = {r.nextGaussian()};
            sum += DenoisingObjective.denoisingObjective(x0, 2, keep, e, best);
        }
        System.out.println(sum / n);
    }
}
```

After two steps the share left is 0.81 (drill DR-P9-007), and the jump turns 2 into 1.3641101056459328 (drill DR-P9-008). The sampling step removes the scaled noise and divides by the square root of the share, which gives back 2 exactly (drill DR-P9-009). A model that always guesses zero scores 1 on this example.

For normal data of spread 2 the best guess leaves 0.9446064139941691 (drill DR-P9-010). The program's average over two million random examples prints 0.9449, close to it. At the noisier share 0.504 the same guess leaves 0.8025 (drill DR-L9a-003).

That looks backwards but is not. The model guesses the noise, not the picture. When little noise has been added, the noisy value is mostly picture, and the small noise inside it is hard to pull out. So a loss figure cannot be compared across steps; compare guesses at the same step only.
