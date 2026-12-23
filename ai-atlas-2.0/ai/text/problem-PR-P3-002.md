<!-- V1 · 2026-12-23 16:09 CST -->
# PR-P3-002 · A twenty-layer network whose first layers never move

## The ask

A network of twenty sigmoid layers, 32 units wide, trains: its loss falls at first, then stalls. The top layers' weights change; the first layers' weights hardly change at all. Measure how large the slope of the loss is in each layer, explain the gap, and compare three cures: ReLU in place of the sigmoid, weights scaled for ReLU, and a skip around each layer.

## The walk

- B-vanishing-gradient: the slope that reaches layer 1 is the slope at the top multiplied by one factor per layer in between, so depth turns a factor a little below 1 into almost nothing.
- B-activation-functions sets one part of that factor, the slope of the bend: never above 0.25 for the sigmoid, exactly 1 or 0 for ReLU.
- B-initialisation sets the other part, the size of the weights: variance gain / width per weight, with gain 2 for ReLU.
- B-residual-connection adds each layer's input to its output, so each factor becomes 1 plus the layer's own slope.

## The answer

The class measures the length of the slope in each layer's shifts for one random input. With the sigmoid and gain 1 the slope at layer 1 is about a trillionth of the slope at layer 20. The floor of that is plain arithmetic: 19 layers sit above layer 1, and each multiplies the signal by a sigmoid slope of at most 0.25, so even at the steepest point the factor is 0.25¹⁹, about 3.6 × 10⁻¹² (DR-P3-007). The weights cannot rescue it, since they would have to be large enough to push the sums into the flat tails, where the slope is smaller still.

The first cure swaps in ReLU, whose slope is 1 on the units that are on. The class shows the gap shrinking to about a thousandth, but not closing. ReLU switches off about half of the units, so with gain 1 the mean square of the signal halves per layer: after 20 layers it is (1/2)²⁰, about 9.5 × 10⁻⁷ of where it began (DR-P3-008). The slopes going back shrink the same way.

The second cure keeps ReLU and draws the weights with gain 2, twice the variance. That puts back the half that ReLU removes, so the factor per layer is 1 on average: (2/2)²⁰ = 1 (DR-P3-009). The class prints a slope at layer 1 within a few percent of the slope at layer 20, and a mean square that stays the same size from layer 1 to layer 20 rather than a million times smaller.

The third cure is the skip. In a plain stack of small tanh layers the class finds the product of the Jacobians at about 10⁻¹⁵; with the input added back after each layer it is a number of ordinary size. The one-number version says why: a block whose own slope is 0.25 passes 1.25 with the skip, not 0.25, and 19 such blocks give 1.25¹⁹, about 69 (DR-P3-010) instead of 3.6 × 10⁻¹². The skip guarantees a path whose factor is 1, so the slope at the bottom cannot vanish; it can grow, which is why skip networks still need sensible weights and normalisation.

Keep in memory: depth multiplies; make the factor per layer close to 1.

```java
import atlas.*;

/** PR-P3-002: twenty sigmoid layers, then the three cures. */
public class DeepNetThatWillNotLearn {
    static void show(String label, double[] norms) {
        System.out.printf("%-26s first %.3e  last %.3e  ratio %.3e%n",
                label, norms[0], norms[norms.length - 1],
                norms[0] / norms[norms.length - 1]);
    }

    public static void main(String[] args) {
        int depth = 20, width = 32;
        long seed = 7;
        show("sigmoid, gain 1",
                VanishingGradient.vanishingGradient("sigmoid", depth, width, 1, seed));
        show("relu, gain 1",
                VanishingGradient.vanishingGradient("relu", depth, width, 1, seed));
        show("relu, gain 2",
                VanishingGradient.vanishingGradient("relu", depth, width, 2, seed));
        double[] sq = Initialisation.spread("relu", depth, width, 2, seed);
        System.out.printf("relu gain 2 mean square: layer 1 %.3f, layer 20 %.3f%n",
                sq[0], sq[depth - 1]);
        System.out.printf("plain stack Jacobian %.3e, with skips %.3e%n",
                ResidualConnection.depthSlope(depth, width, 0.05, seed, false),
                ResidualConnection.depthSlope(depth, width, 0.05, seed, true));
        double[] c = ResidualConnection.chains(0.25, 19);
        System.out.printf("one number per block, f = 0.25: plain %.3e, skip %.3e%n",
                c[0], c[1]);
    }
}
```

Uses: `VanishingGradient`, `Initialisation`, `ResidualConnection`.
