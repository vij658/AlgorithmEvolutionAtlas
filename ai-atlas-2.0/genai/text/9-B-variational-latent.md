<!-- V2 · 2026-12-23 15:49 CST -->
# B-variational-latent · A code that can be sampled

Layer 9 · level 2 · keep or derive: DERIVE

## The pressure

A plain autoencoder puts its codes wherever rebuilding is easiest. They form islands with gaps between, and a code picked at random lands in a gap and decodes to nothing sensible.

## The block

**Picture.** Instead of one point, the encoder names a small cloud for each code number: a middle and a width. The decoder must cope with any draw from the cloud. A penalty pulls every cloud toward the same standard shape, so the clouds crowd together and fill the gaps.

**Rule.** `L = ‖x − D(z)‖² + β·KL`, with `z = mean + exp(logVar/2)·eps` and `KL = Σ ½·(mean² + exp(logVar) − 1 − logVar)`. mean and logVar come from the encoder, have the shape of the code, and eps is standard normal. β sets how hard the pull is.

**Cost.** a second set of encoder weights for logVar, then one random draw and a few operations per code number.

**Breaks when.** the KL of a code number is near 0 for every picture, so it carries nothing and the decoder ignores it; or β is 0, and the widths shrink until this is a plain autoencoder again.

**Unlocks.** B-latent-diffusion.

## Logic, Fact and Story

**Logic** ai/B-kl-divergence measures the pull, E_q[ln q(z) − ln p(z)]. For one number with q normal (mean μ, variance v) and p standard normal, ln q − ln p = −½ ln v − (z − μ)²/(2v) + z²/2. Under q the average of (z − μ)²/v is 1 and the average of z² is μ² + v. So the result is ½·(μ² + v − 1 − ln v). It is 0 only when μ = 0 and v = 1. Writing the draw as mean plus width times eps keeps z a smooth function of the encoder's outputs, so gradients pass through B-latent-autoencoder's two halves although the draw is random.

**Fact** F-S2-049: Kingma and Welling rewrote the lower bound so that ordinary stochastic gradients can optimise it, as of 2026-12-23.

**Story** [label: documented] Kingma and Welling's 2013 paper on variational Bayes is where this way of drawing the code, and training through the draw, comes from [src: src-kingma-2013].

## In numbers

A code number with mean 1 and variance 0.25 costs ½·(1 + 0.25 − 1 − ln 0.25) = 0.8181 nats (drill DR-L9a-004). A draw with eps = 2 gives z = 1 + 0.5 × 2 = 2.

## In code

Uses: `LatentAutoencoder`

```java
package atlas;

/** The encoder names a small cloud for each code number; a draw from it is decoded. */
public class VariationalLatent {
    /** mean + spread * noise, so the draw stays a smooth function of mean and logVar. */
    public static double[] sample(double[] mean, double[] logVar, double[] noise) {
        double[] z = new double[mean.length];
        for (int i = 0; i < mean.length; i++) {
            z[i] = mean[i] + Math.exp(logVar[i] / 2) * noise[i];
        }
        return z;
    }

    /** KL from the normal (mean, exp(logVar)) to the standard normal, summed over the numbers, in nats. */
    public static double kl(double[] mean, double[] logVar) {
        double sum = 0;
        for (int i = 0; i < mean.length; i++) {
            sum += 0.5 * (mean[i] * mean[i] + Math.exp(logVar[i]) - 1 - logVar[i]);
        }
        return sum;
    }

    /** Rebuilding error of a sampled code plus beta times the KL; noise has the shape of the code. */
    public static double variationalLatent(double[][][] image, double[][] encMean, double[][] encLogVar,
            double[][] dec, int k, double[][][] noise, double beta) {
        double[][][] mean = LatentAutoencoder.encode(image, encMean, k);
        double[][][] logVar = LatentAutoencoder.encode(image, encLogVar, k);
        double penalty = 0;
        for (int r = 0; r < mean.length; r++) {
            for (int s = 0; s < mean[r].length; s++) {
                penalty += kl(mean[r][s], logVar[r][s]);
                mean[r][s] = sample(mean[r][s], logVar[r][s], noise[r][s]);
            }
        }
        double[][][] back = LatentAutoencoder.decode(mean, dec, k);
        double miss = 0;
        for (int i = 0; i < image.length; i++) {
            for (int j = 0; j < image[i].length; j++) {
                for (int c = 0; c < image[i][j].length; c++) {
                    miss += (back[i][j][c] - image[i][j][c]) * (back[i][j][c] - image[i][j][c]);
                }
            }
        }
        return miss + beta * penalty;
    }
}
```

## On the shelf

`torch.randn_like` draws eps in the shape of the mean; the KL is one line of arithmetic on the two outputs.

## Referee

`referee/BkVariationalLatent.java` integrates q·ln(q/p) on a grid and matches the KL formula, while a version without the logarithm fails. Seeded draws have the right mean and variance and move smoothly with mean and logVar, the whole loss is rebuilt tile by tile, beta 0 leaves only the rebuilding error, and it computes 0.8181 nats and z = 2.
