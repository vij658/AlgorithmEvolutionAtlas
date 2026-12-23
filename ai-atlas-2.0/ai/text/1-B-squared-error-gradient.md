<!-- V2 · 2026-12-23 15:20 CST -->
# B-squared-error-gradient · Gradient of squared error

Layer 1 · level 3 · keep or derive: DERIVE

## The pressure

You have a score, the mean squared error. Which way should each knob turn to lower it? Trying turns at random wastes time, and nudging each knob costs two extra scores per knob.

## The block

**Picture.** Each point pulls the line toward itself, harder the more the line misses it. A point far along x pulls harder on the tilt. Add up the pulls: that shows which way to turn each knob.

**Rule.** With `e_i = ŷ_i − y_i`, the miss on example i:

- `∂L/∂w_j = (2/m) Σ e_i x_ij`, one slope per weight
- `∂L/∂b = (2/m) Σ e_i`, the slope of the shift

Here `x_ij` is input j of example i, and m is the number of examples.

**Cost.** About `2 m n` multiply-adds for n inputs. Nudging every knob would cost about `2 (n + 1) m n`.

**Breaks when.** A miss or an input is so large that a sum overflows to infinity.

**Unlocks.** B-training-loop.

## Logic, Fact and Story

**Logic** One example costs `e_i²`, where `e_i = w·x_i + b − y_i`. The chain rule (A-chain-rule) multiplies the outer slope, `2 e_i`, by the inner one: `x_ij` for `w_j`, and 1 for `b`. Slopes of a sum add, so average over the m examples. The list of all these slopes is the gradient (A-gradient). Where the slope for b is 0, the misses average to 0.

**Fact** none.

**Story** [label: independent] Widrow and Hoff first published their LMS rule in 1960: move the weights downhill on the squared error of one example at a time. A later review that Widrow co-wrote says this minimises the sum of squared errors over the whole training set. [src: src-widrow-lehr-1990]

## In numbers

At `w = 0, b = 0` every prediction is 0. The slopes are −23.5 for w (DR-L1-019) and −8 for b (DR-L1-020). Both are negative, so both knobs should go up.

At the guess `w = 1, b = 1` they are −3.5 (DR-L1-021) and −1 (DR-L1-022): a much better spot, and much flatter.

## In code

Uses: `LinearModel`

```java
package atlas;

/** Which way to turn each knob: the slopes of the error. */
public class SquaredErrorGradient {
    /** One slope per weight, then the slope of the shift. */
    public static double[] squaredErrorGradient(
            double[] w, double b, double[][] x, double[] y) {
        int m = y.length;
        if (m == 0 || x.length != m) {
            throw new IllegalArgumentException("need examples");
        }
        double[] g = new double[w.length + 1];
        for (int i = 0; i < m; i++) {
            double guess = LinearModel.linearModel(w, b, x[i]);
            double miss = guess - y[i];
            for (int j = 0; j < w.length; j++) {
                g[j] += 2 * miss * x[i][j] / m;
            }
            g[w.length] += 2 * miss / m;
        }
        return g;
    }
}
```

## On the shelf

NumPy: `numpy.dot` of the misses with the inputs.

## Referee

`BkSquaredErrorGradient`: the slopes against exact whole-number sums and against slopes measured by nudging the score, where a version without the factor 2 fails; the slope of b is 0 once the misses average 0; a huge miss overflows; the worked numbers.
