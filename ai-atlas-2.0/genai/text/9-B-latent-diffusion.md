<!-- V2 · 2026-12-23 15:52 CST -->
# B-latent-diffusion · Diffusion in the small code

Layer 9 · level 4 · keep or derive: DERIVE

## The pressure

Each sampling step runs the model over every number of the picture, and there are many steps. Much of that work goes on fine detail that a decoder can fill in once.

## The block

**Picture.** First train the squeezer and rebuilder. Then do all the noising and denoising on the small code instead of the pixels. Only when the code is finished, turn it into a picture, once.

**Rule.** Training: `z = E(x)/size`, then the denoising loss on z. Generation: `z = reverse sampling from noise`, `x = D(size·z)`. size is the typical spread of a code number, so that z is about size 1, which the noise schedule assumes.

**Cost.** S model passes on h·w·m/k² numbers plus one decode, in place of S passes on h·w·c numbers.

**Breaks when.** the decoder's own rebuilding error is already too large, since no denoiser can do better than what D can draw; or the codes are far from size 1 and size is left at 1.

**Unlocks.** B-diffusion-transformer, B-text-conditioning.

## Logic, Fact and Story

**Logic** B-variational-latent gives a code whose neighbours decode to similar pictures and whose values stay near a standard normal, which is a fit starting place for noise. B-reverse-sampling never asked what its numbers stand for, so it works on codes unchanged. The two parts train one after the other: first E and D, then the denoiser with E and D frozen.

**Fact** F-S2-040: Rombach and others ran diffusion in the code space of a pretrained autoencoder to cut the cost of training and sampling while keeping image quality, as of 2026-12-23.

**Story** [label: documented] The 2021 latent diffusion paper separated squeezing the picture from generating it, so that each could be done well on its own [src: src-rombach-2021].

## In numbers

Take a 512 × 512 × 3 picture, a 64 × 64 × 4 code and 50 steps. The denoiser handles 50 × 16384 = 819200 numbers instead of 50 × 786432 = 39321600, which is 48 times fewer (drill DR-L9a-008). This counts numbers passed through, not the model's operations.

## In code

Uses: `LatentAutoencoder`, `DenoisingObjective`, `ReverseSampling`

```java
package atlas;

/** Denoise the small code, then decode it once. */
public class LatentDiffusion {
    /** The code of a picture as one long vector, divided by its typical size so that noise of size 1 suits it. */
    public static double[] flatCode(double[][][] image, double[][] enc, int k, double size) {
        double[][][] code = LatentAutoencoder.encode(image, enc, k);
        int m = enc.length;
        double[] out = new double[code.length * code[0].length * m];
        for (int r = 0; r < code.length; r++) {
            for (int s = 0; s < code[r].length; s++) {
                for (int c = 0; c < m; c++) {
                    out[(r * code[r].length + s) * m + c] = code[r][s][c] / size;
                }
            }
        }
        return out;
    }

    /** The inverse shape: (rows x cols x m), multiplied back by size. */
    public static double[][][] shape(double[] flat, int rows, int cols, int m, double size) {
        double[][][] code = new double[rows][cols][m];
        for (int i = 0; i < flat.length; i++) {
            code[i / m / cols][i / m % cols][i % m] = flat[i] * size;
        }
        return code;
    }

    /** Training: the denoising loss of the code, not of the pixels. */
    public static double loss(double[][][] image, double[][] enc, int k, double size, int t, double[] keep,
            double[] noise, DenoisingObjective.Model model) {
        return DenoisingObjective.denoisingObjective(flatCode(image, enc, k, size), t, keep, noise, model);
    }

    /** Generation: start has rows*cols*m standard normal numbers; the decoder runs once, at the end. */
    public static double[][][] latentDiffusion(double[] start, int[] steps, double[] keep,
            DenoisingObjective.Model model, double[][] dec, int k, int rows, int cols, double size) {
        double[] code = ReverseSampling.reverseSampling(start, steps, keep, model);
        return LatentAutoencoder.decode(shape(code, rows, cols, dec[0].length, size), dec, k);
    }
}
```

## On the shelf

No NumPy or PyTorch name: it is a way of joining an autoencoder and a sampling loop.

## Referee

`referee/BkLatentDiffusion.java` builds the code with its own tile loops, writes the loss and the sampler by hand and checks that generation is sampling followed by one decode. Codes of spread 5 come back at 5 times the exact path when divided by 5, and cost the denoiser far more when left at size 1. It computes 16384 code numbers and the 48-fold count.
