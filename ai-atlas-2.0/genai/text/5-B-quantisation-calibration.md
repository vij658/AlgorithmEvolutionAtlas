<!-- V2 · 2026-12-23 15:35 CST -->
# B-quantisation-calibration · Choosing scales from sample data

Layer 5 · level 11 · keep or derive: DERIVE

## The pressure

Take 999 values spread between −1 and 1 and a single 8. A scale that reaches 8 at 4 bits has steps wider than 1, so most of the ordinary values collapse onto three marks.

## The block

**Picture.** Slide the end of the ruler inward. Near values get finer marks; the few values beyond the end are flattened onto it. Stop where the total damage on real inputs is smallest.

**Rule.** `limit* = argmin over candidate limits of mean (x − x')^2`, where x' is x rounded with `s = limit / (2^(bits−1) − 1)` and clipped, and the x are values recorded from sample inputs.

**Cost.** One rounding pass over the samples per candidate. It is paid once, before serving.

**Breaks when.** live inputs leave the range of the samples, so values clip that never clipped before; or the rare large values matter far more than their count, which squared error does not see.

**Unlocks.** nothing yet; a problem of this layer will stand on it.

## Logic, Fact and Story

**Logic** Derive it from B-weight-quantisation. A larger limit means a larger s, and rounding error grows with s. A smaller limit clips more values, and clipping error grows with their distance past the limit. The two pull opposite ways, so the best limit can lie between. Weights are known in advance; activations exist only when data flows, which is why samples are needed.

**Fact** F-S1-060: Xiao and others found very large activation outliers in big language models and chose scales from a few hundred sample sentences, as of 2026-12-23.

**Story** [label: documented] SmoothQuant met those outliers when it tried to store activations in 8 bits [src: src-xiao-2022].

## In numbers

For the values above at 4 bits, keeping the 8 gives s = 1.1429 (drill DR-L5a-012) and a mean squared error of 0.1232. The limits 1, 1.5, 2 and 4 give 0.0507, 0.0462, 0.0428 and 0.0461, so the program picks 2: neither the maximum nor the edge of the bulk.

## In code

Uses: `WeightQuantisation`

```java
package atlas;

/** Pick the clipping limit that rounds a sample of real inputs with the least squared error. */
public class QuantisationCalibration {
    /** Mean squared error of rounding the samples to levels that end at plus and minus limit. */
    public static double error(double[] samples, double limit, int bits) {
        double scale = limit / WeightQuantisation.top(bits);
        double[] back = WeightQuantisation.dequantise(WeightQuantisation.quantise(samples, scale, bits), scale);
        double sum = 0;
        for (int i = 0; i < samples.length; i++) {
            sum += (samples[i] - back[i]) * (samples[i] - back[i]);
        }
        return sum / samples.length;
    }

    /** The candidate limit with the smallest error; the first one wins a tie. */
    public static double quantisationCalibration(double[] samples, double[] limits, int bits) {
        double best = limits[0];
        for (double limit : limits) {
            if (error(samples, limit, bits) < error(samples, best, bits)) {
                best = limit;
            }
        }
        return best;
    }
}
```

## On the shelf

`torch.ao.quantization.observer.MinMaxObserver` and `HistogramObserver` record ranges from sample inputs in PyTorch.

## Referee

`BkQuantisationCalibration`: each sample rounded by trying every mark; the chosen limit has the least squared error, first on a tie; live values past the samples cost more; the page numbers.
