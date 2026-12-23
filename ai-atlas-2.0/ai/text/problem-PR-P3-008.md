<!-- V1 · 2026-12-23 16:15 CST -->
# PR-P3-008 · The test network is the average of the thinned ones

## The ask

A network takes 4 inputs to 8 ReLU units and then to one output. In training each hidden unit is dropped with chance 0.5 and the kept ones are doubled; at test time the full network runs unchanged. Run 100,000 thinned passes on one input, average their outputs, and compare with the test-time output. Then say why the doubling makes them agree.

## The walk

- B-mlp gives the network that runs at test time.
- B-initialisation draws its weights, gain 2 for the ReLU layer.
- B-dropout silences units at random during training and divides the kept ones by 1 − p; `meanOverMasks` gives the exact mean of one unit over its two outcomes.

## The answer

Each kept unit is scaled by 1 / (1 − 0.5) = 2 (DR-P3-037). A unit with value h is 0 with chance 0.5 and 2h with chance 0.5, so its mean is h: the class prints the exact means of (3, 0, 1.5) as (3, 0, 1.5). On average 4 of the 8 units are on in a pass (DR-P3-039), and there are 2⁸ = 256 different thinned networks (DR-P3-038).

The output layer is linear in the hidden units, so the mean of the output over all masks is the output computed from the mean of each unit, which is the full network. The class prints the test-time output and the average of the 100,000 thinned outputs, and they agree to within a few thousandths. That is the size to expect: each thinned output spreads by about 0.8 around the mean, and averaging 100,000 of them leaves an uncertainty of about 0.0025 (DR-P3-036).

With a bend after the dropped layer, or dropout in several layers, the full network is only close to the average of the thinned ones, not equal to it, since a bend does not pass a mean through unchanged. In practice the gap is small and the test pass is one cheap run instead of hundreds.

The spread is the point of dropout. Every training pass sees a different network, so no unit can count on a particular partner being there, and the network cannot store one example in one fragile combination of units.

Keep in memory: scale the kept units by 1 / (1 − p) in training, and use the full network at test.

```java
import atlas.*;
import java.util.Arrays;
import java.util.Random;

/** PR-P3-008: the network seen at test time is the average of the
 *  thinned networks seen in training. */
public class DropoutAverages {
    public static void main(String[] args) {
        Random r = new Random(2);
        double[][][] w = {Initialisation.initialisation(r, 8, 4, 2),
                          Initialisation.initialisation(r, 1, 8, 1)};
        double[][] b = {new double[8], new double[1]};
        double[] x = {0.5, -1, 2, 0.3};
        double p = 0.5;
        System.out.println("test-time output " + Dropout.atTest("relu", w, b, x)[0]);
        SeededRandomness s = new SeededRandomness(8);
        int draws = 100000;
        double sum = 0, sumSq = 0;
        for (int i = 0; i < draws; i++) {
            double o = Dropout.forward("relu", w, b, x, p, s, true)[0];
            sum += o;
            sumSq += o * o;
        }
        double mean = sum / draws;
        System.out.println("mean of " + draws + " thinned outputs " + mean
                + ", their spread " + Math.sqrt(sumSq / draws - mean * mean));
        double[] h = {3, 0, 1.5};
        System.out.println("exact mean over the masks of (3, 0, 1.5): "
                + Arrays.toString(Dropout.meanOverMasks(h, p)));
    }
}
```

Uses: `Initialisation`, `Dropout`.
