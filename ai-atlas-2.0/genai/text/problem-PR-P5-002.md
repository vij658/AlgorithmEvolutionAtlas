<!-- V1 · 2026-12-23 15:53 CST -->
# PR-P5-002 · Four bits a weight, and where to put the ends

## The ask

Store weights in 4 signed bits, with one scale per group. First, a row holds 0.5, -0.25, 1.0 and 8.0: what happens to the small values when the scale must hold the 8? Second, a sample of a thousand inputs, 999 spread evenly from -1 to 1 and one at 8: which clipping limit among 8, 4, 2 and 1 gives the least squared error? Third, what does 4 bits with a scale per 64 weights save on a model of 7 billion weights?

## The walk

B-weight-quantisation maps each value to a whole number from -7 to 7 times a shared scale, and gives the bytes of the result. B-quantisation-calibration tries candidate limits on sample data and keeps the one with the least error.

## The answer

```java
import atlas.*;

public class FewBits {
    public static void main(String[] args) {
        double[] samples = new double[1000];
        for (int i = 0; i < 999; i++) {
            samples[i] = -1 + 2.0 * i / 998;
        }
        samples[999] = 8.0;
        double[] limits = {8.0, 4.0, 2.0, 1.0};
        for (double limit : limits) {
            System.out.println(limit + " " + QuantisationCalibration.error(samples, limit, 4));
        }
        System.out.println(QuantisationCalibration.quantisationCalibration(samples, limits, 4));
        double[][] row = {{0.5, -0.25, 1.0, 8.0}};
        System.out.println(WeightQuantisation.scale(row[0], 4) + " " + java.util.Arrays.toString(WeightQuantisation.weightQuantisation(row, 4)[0]));
        long weights = 7_000_000_000L;
        System.out.println(WeightQuantisation.bytes(weights, 16, 0) + " " + WeightQuantisation.bytes(weights, 4, weights / 64));
    }
}
```

To hold the 8, the scale must be about 1.143 per level (drill DR-P5-009). Then 0.5 and -0.25 both round to zero and 1.0 comes back as one step, about 1.143: one large value has wiped out the small ones. That is the case for calibration.

On the sample of a thousand, the program picks the limit 2. Its step is about 0.286 (drill DR-P5-010), fine enough for the values between -1 and 1. Clipping the 8 down to 2 costs 0.036 of mean squared error from that one value alone (drill DR-P5-011), and the finer steps win back more than that on the other 999. The limit of 8 keeps the outlier exact but rounds everything else coarsely, and the limit of 1 clips the 8 so hard that its one error outweighs the finer steps. The answer depends on the data, so the limit comes from real inputs and not from the largest value.

For the whole model, two bytes a weight take 14000000000 bytes (drill DR-P5-012). Four bits plus one 32-bit scale per 64 weights take 3937500000 bytes (drill DR-P5-013), about 3.56 times less (drill DR-P5-014). Each decoding step then reads that many fewer bytes, which matters because reading the weights sets the pace of writing. Whether the model still answers as well is a separate question, to be measured on held-out text.
