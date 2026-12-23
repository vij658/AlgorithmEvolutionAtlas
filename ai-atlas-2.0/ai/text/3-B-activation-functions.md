<!-- V2 · 2026-12-23 15:59 CST -->
# B-activation-functions · Activation functions

Layer 3 · level 3 · keep or derive: KEEP

## The pressure

B-linear-layer broke on XOR: its value at a midpoint is the average of its values at the two ends, and XOR needs 0 at one pair of corners and 1 at the other, around the same midpoint. Stacking a second linear layer does not help, because A-matrix-as-map makes the stack one matrix.

## The block

**Picture.** A hinge. Before the hinge the line lies flat at zero; after it, the line climbs. Put hinges at different places, weight them and add them, and straight pieces can trace a bent path.

**Rule.** `h = σ(W x + b)`, with σ applied to each of the m sums on its own.

- `relu(z) = max(0, z)`, slope 1 for `z > 0` and 0 otherwise
- `sigmoid(z) = 1 / (1 + e^(−z))`, slope `s (1 − s)`
- `tanh(z)`, slope `1 − tanh(z)²`

**Cost.** m bends after the `m n` multiply-adds of the linear layer.

**Breaks when.** A sigmoid or tanh unit sits far from zero: its slope is close to 0 and its knobs stop moving. A ReLU unit whose sum is at or below zero on every training row has slope 0 on all of them and never learns; a program can count such dead units.

**Unlocks.** B-mlp, B-gated-recurrence.

## Logic, Fact and Story

**Logic** Without a bend, two layers collapse: `W₂(W₁ x + b₁) + b₂ = (W₂W₁) x + (W₂b₁ + b₂)`, which `collapse` computes. A bend breaks the midpoint rule: `relu` is 0 at −1 and 1 at 1, so the average of the ends is 0.5, while its value at the midpoint 0 is 0. With that rule gone, XOR is in reach. The sigmoid's slope `s (1 − s)` is largest when `s = 0.5`, at `z = 0`.

**Fact** F-S1-036 (as of 2026-12-23): the 2011 rectifier report below.

**Story** [label: documented] In 2011 Glorot, Bordes and Bengio reported that the plain rectifier, with its kink at zero, matched or beat tanh in deep networks and let them train well on large labelled sets without unsupervised pre-training (F-S1-036). That report marks the rectifier's rise in deep nets, not the first bent unit. [src: src-glorot-2011]

## In numbers

Two hinges solve XOR: `h₁ = relu(x + y)`, `h₂ = relu(x + y − 1)`, output `h₁ − 2 h₂`.

- (0, 0): 0 (DR-L3b-004)
- (0, 1): 1 (DR-L3b-005)
- (1, 0): 1 (DR-L3b-006)
- (1, 1): `2 − 2 · 1 = 0` (DR-L3b-007)

Take the bends out and the same knobs give the plane `2 − x − y`, which is 2 at (0, 0) (DR-L3b-008). The sigmoid's slope at zero is 0.25 (DR-L3b-003).

## In code

`apply` and `slope` give a bend and its slope, `activationFunctions` bends one linear layer, and `collapse` shows two unbent layers as one matrix.

Uses: `LinearLayer`, `MatrixAsMap`

```java
package atlas;

/** A bend between two linear layers, one number at a time. */
public class ActivationFunctions {
    /** kind is "relu", "sigmoid", "tanh" or "linear". */
    public static double apply(String kind, double z) {
        switch (kind) {
            case "relu": return Math.max(0, z);
            case "sigmoid": return 1 / (1 + Math.exp(-z));
            case "tanh": return Math.tanh(z);
            case "linear": return z;
            default: throw new IllegalArgumentException(kind);
        }
    }

    /** The slope of the bend at z. ReLU takes slope 0 at 0. */
    public static double slope(String kind, double z) {
        switch (kind) {
            case "relu": return z > 0 ? 1 : 0;
            case "sigmoid":
                double s = apply("sigmoid", z);
                return s * (1 - s);
            case "tanh":
                double t = Math.tanh(z);
                return 1 - t * t;
            case "linear": return 1;
            default: throw new IllegalArgumentException(kind);
        }
    }

    /** One bent layer: the bend applied to W x + b. */
    public static double[] activationFunctions(String kind,
            double[][] w, double[] b, double[] x) {
        double[] z = LinearLayer.linearLayer(w, b, x);
        for (int i = 0; i < z.length; i++) {
            z[i] = apply(kind, z[i]);
        }
        return z;
    }

    /** Two linear maps with no bend between are one map:
     *  W2 (W1 x) = (W2 W1) x. */
    public static double[][] collapse(
            double[][] w2, double[][] w1) {
        return MatrixAsMap.compose(w2, w1);
    }
}
```

## On the shelf

PyTorch: `torch.nn.ReLU`, `torch.nn.Sigmoid` and `torch.nn.Tanh`. NumPy: `np.maximum(0, z)` and `np.tanh`.

## Referee

`BkActivationFunctions`: relu, sigmoid and tanh against other formulas; each slope against a central difference with a derived bound; the sigmoid slope is 0.25 at zero, largest there and fades like e^(−|z|); dead units counted by a sign test; the bent layer and the collapse against exact whole-number sums; relu breaks the midpoint rule; the XOR numbers.
