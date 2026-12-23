<!-- V2 · 2026-12-23 15:27 CST -->
# B-rms-norm · Scaling by the root mean square

Layer 2 · level 1 · keep or derive: DERIVE

## The pressure

Deep stacks need every vector kept at a steady size. Layer normalisation does it by finding a mean, subtracting it, then finding a spread. The mean costs work, and it turned out to matter little.

## The block

**Picture.** Measure how big the vector is, divide by that, and let a learned gain per entry set the size it should have. Nothing is centred.

**Rule.** `y_c = g_c · x_c / √(mean(x²) + ε)` for one vector x of length d, a learned gain g of length d and a small ε that keeps a zero vector from dividing by zero.

**Cost.** about 2·d multiply-adds and one square root per vector, and d weights.

**Breaks when.** the next step relies on each vector having mean zero; or ε is as large as the mean square, so the result is no longer at a steady size.

**Unlocks.** none yet.

## Logic, Fact and Story

**Logic** ai/B-layer-norm computes `g · (x − μ) / σ + s`. Drop μ and the shift s. Then σ, the spread around the mean, becomes the root mean square, the spread around zero. The result keeps the direction of x, so multiplying x by a positive number changes almost nothing.

**Fact** F-S1-013: Zhang and Sennrich proposed scaling by the root mean square alone, without the mean subtraction, as of 2026-12-23.

**Story** [label: documented] Zhang and Sennrich proposed this as a simpler form of layer normalisation [src: src-zhang-2019].

## In numbers

With gain 1 and ε = 0 the row (3, 4) becomes about (0.849, 1.131), and so does (30, 40). The first entry is 3 / √((9 + 16)/2) = 0.8485 (drill DR-L2b-001). At width 512 there are 512 weights, where a gain and a shift would be 1024.

## In code

Uses: none

```java
package atlas;

/** Each vector is divided by the root mean square of its entries, then scaled by a learned gain. */
public class RmsNorm {
    /** x is (n x d), gain has length d; eps keeps a zero vector from dividing by zero. */
    public static double[][] rmsNorm(double[][] x, double[] gain, double eps) {
        double[][] out = new double[x.length][gain.length];
        for (int i = 0; i < x.length; i++) {
            if (x[i].length != gain.length) {
                throw new IllegalArgumentException("need one gain per entry");
            }
            double squares = 0;
            for (double value : x[i]) {
                squares += value * value;
            }
            double scale = Math.sqrt(squares / gain.length + eps);
            for (int c = 0; c < gain.length; c++) {
                out[i][c] = gain[c] * x[i][c] / scale;
            }
        }
        return out;
    }
}
```

## On the shelf

`torch.nn.RMSNorm`.

## Referee

`BkRmsNorm`: outputs match the vector length over √d; rescaling changes nothing at ε = 0; the mean stays; a large ε shrinks; the page rows.
