<!-- V2 · 2026-12-23 15:49 CST -->
# B-l1-sparsity · The L1 penalty makes zeros

Layer 2 · level 8 · keep or derive: DERIVE

## The pressure

Weight decay makes a useless weight small but never exactly zero. A model with thousands of features keeps every one of them, and you cannot see which matter.

## The block

**Picture.** Each weight drags a brick with friction. A strong pull from the data moves it, and it lags behind by a fixed amount. A weak pull cannot beat the friction, so the brick stays at zero.

**Rule.** `v = w − η ∇L(w)`, then `w_j ← sign(v_j) · max(|v_j| − η λ, 0)`

- the first part is a plain step on the data loss `L`
- the second pulls every weight toward 0 by `η λ`, and stops at 0

Together the steps head for the bottom of `L(w) + λ Σ |w_j|`.

**Cost.** One gradient, then one comparison and a subtraction per weight.

**Breaks when.** Two columns are equal: any split of the weight between them, with one sign, costs the same, so which is zeroed is not settled. And the large weights lose `λ` too.

**Unlocks.** nothing yet in this book.

## Logic, Fact and Story

**Logic** Derived. Take one weight with loss `(w − a)²/2` and add `λ |w|`. Above 0 the slope is `w − a + λ`, zero at `a − λ`, which counts only if `a > λ`. Below 0 the slope is `w − a − λ`, zero at `a + λ`, only if `a < −λ`. Otherwise the total falls toward 0 from both sides, so the answer is exactly 0. With `λ w²/2` in place of `λ |w|` the answer is `a/(1 + λ)`, never 0 unless `a` is. The two-part step solves this problem once for each weight.

**Fact** Tibshirani's 1996 lasso paper reports that bounding the sum of the absolute coefficients tends to set some of them exactly to zero (F-A0-018, read 2026-12-23).

**Story** [label: documented] Tibshirani named his method the lasso in 1996, short for least absolute shrinkage and selection operator, to join the good points of picking a subset of features and of ridge regression. [src: src-lasso-1996]

## In numbers

Take `λ = 0.5`.

- A weak pull, `a = 0.3`: the absolute-value penalty gives 0 (DR-L2a-053), the squared one 0.2 (DR-L2a-054).
- A strong pull, `a = 2`: they give 1.5 (DR-L2a-055) and 1.33 (DR-L2a-056).

## In code

`soft` is the pull toward zero; `l1Sparsity` alternates it with a plain step.

Uses: `GradientDescent`, `Gradient`

```java
package atlas;

import java.util.function.ToDoubleFunction;

/** Step downhill, then pull every weight toward zero by a
 *  fixed amount: small ones land exactly on it. */
public class L1Sparsity {
    /** sign(v)·max(|v| - t, 0): v pulled toward 0 by t. */
    public static double soft(double v, double t) {
        if (v > t) {
            return v - t;
        }
        return v < -t ? v + t : 0;
    }

    /** Steps toward the bottom of loss + lambda·Σ|w_j|. */
    public static double[] l1Sparsity(
            ToDoubleFunction<double[]> loss, double[] w0,
            double eta, double lambda, int steps, double h) {
        double[] w = w0.clone();
        for (int t = 0; t < steps; t++) {
            double[] g = Gradient.gradient(loss, w, h);
            w = GradientDescent.step(w, g, eta);
            for (int i = 0; i < w.length; i++) {
                w[i] = soft(w[i], eta * lambda);
            }
        }
        return w;
    }
}
```

## On the shelf

PyTorch: `torch.nn.functional.softshrink` is the pull, with threshold `η λ`.

## Referee

`BkL1Sparsity`: the soft pull against its formula; on the one-weight problem it beats thousands of trial points and meets the Logic's slope conditions exactly, weak pulls giving exactly 0, while the squared penalty gives a/(1 + λ) and no zero; the two-part walk lands there; equal columns split at equal cost; the numbers 0, 0.2, 1.5 and 1.33.
