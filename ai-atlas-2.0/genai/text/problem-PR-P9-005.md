<!-- V1 · 2026-12-23 16:02 CST -->
# PR-P9-005 · Squeeze first and the denoiser shrinks

## The ask

A colour picture is 256 by 256 pixels with 3 channels. An autoencoder squeezes each 8 by 8 tile into 4 numbers, and the denoiser is a transformer that cuts the code into squares of 2 by 2 cells. How many numbers does the code hold, how many times fewer than the picture, how many tokens does the denoiser see and how long is each? And what does the pull toward a standard shape cost if every code number has mean one half and variance 1?

## The walk

B-latent-autoencoder makes the code. B-variational-latent makes it a cloud that can be sampled and prices the pull with a KL term. B-latent-diffusion moves the denoising into the code. B-diffusion-transformer treats the noisy code as patches; it reuses the cutting of B-image-patches.

## The answer

```java
import atlas.*;

public class SqueezeThenDenoise {
    public static void main(String[] args) {
        double[][][] picture = new double[256][256][3];
        double[][] enc = new double[4][8 * 8 * 3];
        double[][][] code = LatentAutoencoder.encode(picture, enc, 8);
        System.out.println(code.length + " x " + code[0].length + " x " + code[0][0].length);
        double[][] tokens = ImagePatches.patches(code, 2);
        System.out.println(tokens.length + " tokens of " + tokens[0].length);
        double[] mean = new double[4096];
        double[] logVar = new double[4096];
        System.out.println(VariationalLatent.kl(mean, logVar));
        java.util.Arrays.fill(mean, 0.5);
        System.out.println(VariationalLatent.kl(mean, logVar));
    }
}
```

The code is 32 by 32 by 4, which is 4096 numbers (drill DR-P9-018). The picture holds 48 times as many (drill DR-P9-019); the factor is the tile area times the channels over the numbers kept, so it does not depend on the picture size.

The denoiser sees 256 tokens (drill DR-P9-020) of 16 numbers each (drill DR-P9-021). That is the same count as the pixel picture of PR-P9-001 cut at side 16, but each token carries 16 numbers instead of 768, and the work of every sampling step is spent on the code.

A code at the standard shape, all means 0 and all log variances 0, costs a KL of 0, as the program prints. With every mean at one half it costs 512 nats (drill DR-P9-022): one eighth of a nat for each of the 4096 numbers. A KL weight that is too large pushes the means to 0 and the code stops carrying the picture; too small, and the gaps between codes come back.

The squeeze does not come free. Whatever the decoder cannot rebuild, the denoiser cannot draw, so test the rebuilding error before training the denoiser.
