<!-- V2 · 2026-12-23 15:53 CST -->
# B-image-patches · A picture as a sequence of patches

Layer 9 · level 5 · keep or derive: KEEP

## The pressure

A transformer compares every item with every other. A picture of 224 by 224 pixels has 50176 pixels, so one such table would hold over two billion scores.

## The block

**Picture.** Cut the picture into equal squares, like tiles. Read each tile's colours into one long list and pass it through the same small linear map. The picture is now a row of vectors, one per tile, just as a sentence is a row of token vectors.

**Rule.** `row i = W·patch_i + b`, for patches taken left to right, then top to bottom. The picture is (h × w × c), the patch side is p, a flattened patch has p²·c numbers, W is (d × p²·c), and the result is (n × d) with n = h·w/p².

**Cost.** n·p²·c·d = h·w·c·d multiply-adds; d·p²·c + d weights, independent of the picture size.

**Breaks when.** h or w is not a multiple of p, so tiles do not fit; or what must be told apart is smaller than a patch and the map W loses it.

**Unlocks.** B-patch-transformer.

## Logic, Fact and Story

**Logic** B-token-embedding turns each id into a vector by looking up a table. A patch has no id, since there are too many possible tiles to list, so ai/B-linear-layer computes its vector from its content. After that nothing downstream needs to know whether a vector came from a word or a tile. Halving p makes four times as many patches and sixteen times as many pairs.

**Fact** F-S2-047: the Vision Transformer of Dosovitskiy and others feeds image patches straight into a plain transformer, as of 2026-12-23.

**Story** [label: documented] The 2020 paper named its picture after words of 16 by 16 pixels and questioned whether seeing needs convolutions at all [src: src-dosovitskiy-2020].

## In numbers

A 224 × 224 × 3 picture with p = 16 gives 196 patches of 768 numbers each (drill DR-L9a-009). Attention over them scores 38416 pairs, 65536 times fewer than over the 50176 single pixels.

## In code

Uses: none

```java
package atlas;

/** Cut a picture into squares, flatten each and map it to a token-sized vector. */
public class ImagePatches {
    /** image is (h x w x c) with h and w multiples of p; row i of the result is patch i, p*p*c long. */
    public static double[][] patches(double[][][] image, int p) {
        int h = image.length;
        int w = image[0].length;
        int c = image[0][0].length;
        if (h % p != 0 || w % p != 0) {
            throw new IllegalArgumentException("sides must be multiples of the patch side");
        }
        double[][] out = new double[h / p * (w / p)][p * p * c];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                System.arraycopy(image[y][x], 0, out[y / p * (w / p) + x / p], (y % p * p + x % p) * c, c);
            }
        }
        return out;
    }

    /** The reverse of patches, for a picture that is rows x cols patches. */
    public static double[][][] join(double[][] patches, int rows, int cols, int p) {
        int c = patches[0].length / (p * p);
        double[][][] image = new double[rows * p][cols * p][c];
        for (int y = 0; y < rows * p; y++) {
            for (int x = 0; x < cols * p; x++) {
                System.arraycopy(patches[y / p * cols + x / p], (y % p * p + x % p) * c, image[y][x], 0, c);
            }
        }
        return image;
    }

    /** y = w x + b on every row; w is (d x in). */
    public static double[][] linear(double[][] x, double[][] w, double[] b) {
        double[][] out = new double[x.length][w.length];
        for (int i = 0; i < x.length; i++) {
            for (int r = 0; r < w.length; r++) {
                out[i][r] = b[r];
                for (int j = 0; j < w[r].length; j++) {
                    out[i][r] += w[r][j] * x[i][j];
                }
            }
        }
        return out;
    }

    /** (n x d), ready to be treated like the vectors of n tokens. */
    public static double[][] imagePatches(double[][][] image, int p, double[][] w, double[] b) {
        return linear(patches(image, p), w, b);
    }
}
```

## On the shelf

`torch.nn.Unfold` cuts the tiles; `torch.nn.Conv2d` with stride equal to its width does the cut and the map together.

## Referee

`referee/BkImagePatches.java` cuts each square out by walking it, left to right then top to bottom, and checks the class against that, its join as an exact inverse, and the map against a strided convolution. Sides that are not multiples of p are refused, and it counts 196 patches of 768, 38416 against 2517630976 pairs, and 16 times the pairs at half the side.
