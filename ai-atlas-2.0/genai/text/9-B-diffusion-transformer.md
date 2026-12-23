<!-- V2 · 2026-12-23 15:56 CST -->
# B-diffusion-transformer · A transformer as the denoiser

Layer 9 · level 9 · keep or derive: DERIVE

## The pressure

A denoiser made of convolutions passes information between far corners only after many layers, and its shape is tied to fixed stages that must be redesigned to make it bigger.

## The block

**Picture.** Treat the noisy code as a small picture: cut it into patches, tell each where it sits and what noise step this is, let them attend to one another, then turn each patch vector back into a patch of noise.

**Rule.** `e = unpatch(W_out · Stack(W_in·patches(z_t) + b + time(t) + positions) + b_out)`. z_t is the noisy code, time(t) is a length-d vector of sines and cosines of the step number, and e has the shape of z_t.

**Cost.** per sampling step one pass of B-patch-transformer on n = (code height × width)/p² patches, plus two linear maps.

**Breaks when.** the step number is left out; or the code sides are not multiples of p; or the output map does not give p²·m numbers per patch, so the guess cannot be put back together.

**Unlocks.** B-video-patches.

## Logic, Fact and Story

**Logic** B-latent-diffusion needs any function from a noisy code and a step to a noise guess. B-patch-transformer is such a function once its patches come from the code and it is told the step. Adding the step vector to every patch, as this class does, is the plainest way; other ways let the step set the gain and shift inside each block. The loss and the sampler are unchanged, so capacity is raised by the usual means: width, depth, or smaller patches.

**Fact** F-S2-042: Peebles and Xie replaced the usual U-Net with a transformer over latent patches and found that more compute per forward pass gave steadily better FID, as of 2026-12-23.

**Story** [label: documented] Their 2022 study asked whether the U-shaped convolutional network was needed, and scaled a transformer in its place [src: src-peebles-2022].

## In numbers

A 32 × 32 × 4 code with patch side 2 makes 256 patches of 16 numbers each; with side 4 it makes 64 (drill DR-L9a-011). The smaller patch scores 16 times as many pairs per head.

## In code

Uses: `LatentDiffusion`, `ImagePatches`, `PositionalEncoding`, `PatchTransformer`, `TransformerBlock`, `DenoisingObjective`

```java
package atlas;

/** The denoiser of latent diffusion, built as a transformer over patches of the noisy code. */
public class DiffusionTransformer {
    /** The code is (rows*p x cols*p x m); into is (d x p*p*m) and back is (p*p*m x d). */
    public static class Weights {
        public int rows;
        public int cols;
        public int p;
        public int m;
        public double[][] into;
        public double[] intoBias;
        public TransformerBlock.Weights[] blocks;
        public double[][] back;
        public double[] backBias;
    }

    /** One vector for the step number, made like a position mark. */
    public static double[] time(int t, int d) {
        double[] out = new double[d];
        for (int i = 0; i < d / 2; i++) {
            out[2 * i] = Math.sin(PositionalEncoding.angle(t, i, d));
            out[2 * i + 1] = Math.cos(PositionalEncoding.angle(t, i, d));
        }
        return out;
    }

    /** The guess of the noise, the same length as the noisy code. */
    public static double[] diffusionTransformer(double[] noisy, int t, Weights w) {
        double[][][] code = LatentDiffusion.shape(noisy, w.rows * w.p, w.cols * w.p, w.m, 1);
        double[][] x = ImagePatches.imagePatches(code, w.p, w.into, w.intoBias);
        double[] mark = time(t, x[0].length);
        for (double[] row : x) {
            for (int c = 0; c < row.length; c++) {
                row[c] += mark[c];
            }
        }
        double[][] out = ImagePatches.linear(PatchTransformer.encode(x, w.blocks), w.back, w.backBias);
        double[][][] guess = ImagePatches.join(out, w.rows, w.cols, w.p);
        double[] flat = new double[noisy.length];
        for (int i = 0; i < flat.length; i++) {
            flat[i] = guess[i / w.m / (w.cols * w.p)][i / w.m % (w.cols * w.p)][i % w.m];
        }
        return flat;
    }

    /** As a model that the sampler of latent diffusion can call. */
    public static DenoisingObjective.Model model(Weights w) {
        return (x, t) -> diffusionTransformer(x, t, w);
    }
}
```

## On the shelf

`torch.nn.TransformerEncoder` between two `torch.nn.Linear` maps.

## Referee

`referee/BkDiffusionTransformer.java` writes the wiring by hand: the code read as squares, the input map, step and position marks, the output map and the way back. With no blocks every part is its own; with blocks it wraps the checked stack. The step changes the guess, a short output map fails, and it counts 256 and 64 patches.
