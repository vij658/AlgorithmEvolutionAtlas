<!-- V2 · 2026-12-23 15:47 CST -->
# B-latent-autoencoder · Squeezing a picture into a code

Layer 9 · level 1 · keep or derive: DERIVE

## The pressure

A colour picture of 512 by 512 pixels is 786432 numbers, and neighbouring pixels mostly repeat each other. Any model that works on all of them pays for the repetition at every step.

## The block

**Picture.** Two halves joined at a narrow waist. The first squeezes each small square of the picture into a few numbers. The second rebuilds the square from those numbers. Both are trained on one demand: what comes out should look like what went in.

**Rule.** `z = E(x)`, `x' = D(z)`, train E and D to make `L = ‖x − D(E(x))‖²` small. x is the picture (h × w × c), z the code (h/k × w/k × m), k the side of a tile and m the numbers kept per tile. The class uses the smallest E: one convolution whose stride equals its width k, with no nonlinearity.

**Cost.** (h·w/k²)·(k²·c)·m = h·w·c·m multiply-adds for each half of the smallest version; k²·c·m weights in each, whatever the picture size.

**Breaks when.** h·w·c / (h·w·m/k²) = k²·c/m is 1 or less, so nothing is squeezed and copying solves the task; or the rebuilding error on held-out pictures is above what the use can accept.

**Unlocks.** B-variational-latent, B-audio-codec-tokens.

## Logic, Fact and Story

**Logic** Start from the demand x' ≈ x with fewer numbers in the middle than at the ends. ai/B-convolution shares the same weights at every place, so one small table serves the whole picture. With one layer each way, `z = E p` and `p' = D z` for a tile p, and the error gradients are `dL/dD = 2 (p' − p) zᵀ` and `dL/dE = 2 Dᵀ (p' − p) pᵀ`; that is the train method. Deeper stacks in the sense of ai/B-mlp, with nonlinearities between convolutions, keep the same loss. Nothing in the loss asks nearby codes to mean nearby pictures: that is the next block.

**Fact** none.

**Story** [label: unknown] Networks that learn to copy their input through a narrow middle are older than picture generation. This page claims no inventor.

## In numbers

One 2 × 2 tile (1, 2, 3, 6), one number per tile. A first guess stores the average, 3, and rebuilds (3, 3, 3, 3), with squared error 4 + 1 + 0 + 9 = 14 (drill DR-L9a-002). After 2000 gradient steps on this one tile the program's error is below 0.000001, which shows only that the code and decoder can fit one example. A 512 × 512 × 3 picture coded as 64 × 64 × 4 holds 48 times fewer numbers.

## In code

Uses: none

```java
package atlas;

/** One strided convolution squeezes each k x k tile into m numbers; its mirror image rebuilds the tile. */
public class LatentAutoencoder {
    /** Tile (row, col) of an (h x w x c) picture as k*k*c numbers, rows first. */
    public static double[] tile(double[][][] image, int k, int row, int col) {
        int c = image[0][0].length;
        double[] out = new double[k * k * c];
        for (int i = 0; i < k; i++) {
            for (int j = 0; j < k; j++) {
                System.arraycopy(image[row * k + i][col * k + j], 0, out, (i * k + j) * c, c);
            }
        }
        return out;
    }

    /** enc is (m x k*k*c), the same weights at every tile; the code is (h/k x w/k x m). */
    public static double[][][] encode(double[][][] image, double[][] enc, int k) {
        double[][][] code = new double[image.length / k][image[0].length / k][];
        for (int r = 0; r < code.length; r++) {
            for (int s = 0; s < code[r].length; s++) {
                code[r][s] = times(enc, tile(image, k, r, s));
            }
        }
        return code;
    }

    /** dec is (k*k*c x m). */
    public static double[][][] decode(double[][][] code, double[][] dec, int k) {
        int c = dec.length / (k * k);
        double[][][] image = new double[code.length * k][code[0].length * k][c];
        for (int r = 0; r < code.length; r++) {
            for (int s = 0; s < code[r].length; s++) {
                double[] t = times(dec, code[r][s]);
                for (int i = 0; i < k; i++) {
                    for (int j = 0; j < k; j++) {
                        System.arraycopy(t, (i * k + j) * c, image[r * k + i][s * k + j], 0, c);
                    }
                }
            }
        }
        return image;
    }

    /** Sum of squared differences between the picture and its rebuilding. */
    public static double latentAutoencoder(double[][][] image, double[][] enc, double[][] dec, int k) {
        double[][][] back = decode(encode(image, enc, k), dec, k);
        double loss = 0;
        for (int i = 0; i < image.length; i++) {
            for (int j = 0; j < image[i].length; j++) {
                for (int c = 0; c < image[i][j].length; c++) {
                    loss += (back[i][j][c] - image[i][j][c]) * (back[i][j][c] - image[i][j][c]);
                }
            }
        }
        return loss;
    }

    /** One gradient step on enc and dec for that loss, in place. */
    public static void train(double[][][] image, double[][] enc, double[][] dec, int k, double rate) {
        double[][] gradEnc = new double[enc.length][enc[0].length];
        double[][] gradDec = new double[dec.length][dec[0].length];
        for (int r = 0; r < image.length / k; r++) {
            for (int s = 0; s < image[0].length / k; s++) {
                double[] p = tile(image, k, r, s);
                double[] z = times(enc, p);
                double[] miss = times(dec, z);
                for (int i = 0; i < p.length; i++) {
                    miss[i] -= p[i];
                    for (int m = 0; m < z.length; m++) {
                        gradDec[i][m] += 2 * miss[i] * z[m];
                    }
                }
                for (int m = 0; m < z.length; m++) {
                    double back = 0;
                    for (int i = 0; i < p.length; i++) {
                        back += dec[i][m] * miss[i];
                    }
                    for (int i = 0; i < p.length; i++) {
                        gradEnc[m][i] += 2 * back * p[i];
                    }
                }
            }
        }
        for (int a = 0; a < enc.length; a++) {
            for (int b = 0; b < enc[a].length; b++) {
                enc[a][b] -= rate * gradEnc[a][b];
            }
        }
        for (int a = 0; a < dec.length; a++) {
            for (int b = 0; b < dec[a].length; b++) {
                dec[a][b] -= rate * gradDec[a][b];
            }
        }
    }

    public static double[] times(double[][] w, double[] x) {
        double[] out = new double[w.length];
        for (int i = 0; i < w.length; i++) {
            for (int j = 0; j < x.length; j++) {
                out[i] += w[i][j] * x[j];
            }
        }
        return out;
    }
}
```

## On the shelf

`torch.nn.Conv2d` with a stride for the squeeze and `torch.nn.ConvTranspose2d` for the rebuild.

## Referee

`referee/BkLatentAutoencoder.java` rebuilds the convolution and its mirror as plain pixel loops, sums the loss directly and checks every weight of the train step against central differences, where a half gradient fails. It also checks that an unsqueezed identity code copies exactly, the error 14, the 48-fold shrink and an error below 0.000001 after 2000 steps.
