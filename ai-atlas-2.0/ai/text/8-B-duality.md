<!-- V1 · 2026-12-23 16:23 CST -->
# B-duality · Duality and the KKT conditions

Layer 8 · level 4 · keep or derive: DERIVE

## The pressure

B-lagrange-multipliers finds a price for one equality, but it cannot tell how close a guess is to the best value, and it says nothing when the limit is an inequality that may not even touch the answer.

## The block

**Picture.** A seller and a buyer. The buyer minimises cost under the limit; the seller sets a price on the limit and asks the least the buyer could pay at that price. Every price gives a floor, and the highest floor meets the true cost.

**Rule.**

- the Lagrangian `ℒ(x, λ) = f(x) − λ (a·x − b)`; the dual `g(λ) = min over x of ℒ(x, λ)`
- weak duality: `g(λ) ≤ f(x)` for every allowed x and every λ, so `f(x) − g(λ)` bounds how far x is from best
- for `Σ c_i x_i²/2` with `a·x = b`: `g(λ) = λ b − λ² S / 2`, `S = Σ a_i²/c_i`; its top is at `λ = b/S` with value `b²/(2S)`, the best value itself
- KKT for `a·x ≥ b`: the price λ ≥ 0, and `λ (a·x − b) = 0`: a slack limit has price 0

**Cost.** Evaluating g is one inner minimisation; for the quadratic, n multiply-adds.

**Breaks when.** The goal is not convex: then the highest floor can stay below the best value (a duality gap), and the prices no longer certify an answer.

**Unlocks.** B-linear-programming.

## Logic, Fact and Story

**Logic** For an allowed x, `a·x − b = 0`, so `ℒ(x, λ) = f(x)`; the minimum over all x can only be lower, which is weak duality. For the quadratic, the inner minimum sets `c_i x_i = λ a_i`, giving `x_i = λ a_i/c_i` and the formula for g. Setting the slope of g to zero, `b − λ S = 0`, gives the multiplier of B-lagrange-multipliers, and `g = b²/(2S)` equals the best value: no gap. With `a·x ≥ b`, the free best point is 0; if it obeys the limit the price is 0, otherwise the limit is tight and the price is the multiplier.

**Fact** F-S2-041 (as of 2026-12-23): Kjeldsen's 2000 history treats the Kuhn and Tucker conditions as a multiple discovery: Karush's unpublished 1939 thesis, Fritz John in 1948, and Kuhn and Tucker in 1950, whose paper started nonlinear programming as a field.

**Story** [label: independent] The conditions were found three times: by Karush in a 1939 thesis nobody published, by Fritz John in 1948, and by Kuhn and Tucker in 1950, whose paper launched the field. That is why they are now called the KKT conditions. [src: src-kuhn-tucker-history-2000]

## In numbers

Minimise `x² + y²` with `x + y = 1`: the price 0.5 gives a floor of 0.375 under the best value (DR-L8-015), and the best price 1 gives 0.5 (DR-L8-016), the best value itself. With `x + y ≥ −1` instead, `kkt` returns x = 0 and price 0.

## In code

`duality` is g; `gap` measures how far a price is from the best; `kkt` handles the inequality.

Uses: `LagrangeMultipliers`

```java
package atlas;

/** A second problem over the prices: every price gives a
 *  floor under the best value, and the best price meets it. */
public class Duality {
    /** The dual of: minimise Σ c[i]·x[i]²/2 with a·x = b.
     *  For a price lambda the best x of goal - lambda·(a·x - b)
     *  is x[i] = lambda·a[i]/c[i], which gives
     *  g(lambda) = lambda·b - lambda²·S/2, S = Σ a[i]²/c[i]. */
    public static double duality(
            double[] c, double[] a, double b, double lambda) {
        double s = 0;
        for (int i = 0; i < c.length; i++) {
            s += a[i] * a[i] / c[i];
        }
        return lambda * b - lambda * lambda * s / 2;
    }

    /** The best value itself, from the multiplier solution. */
    public static double primal(double[] c, double[] a, double b) {
        double[] xl = LagrangeMultipliers.lagrangeMultipliers(c, a, b);
        return LagrangeMultipliers.goal(
                c, java.util.Arrays.copyOf(xl, c.length));
    }

    /** The gap between the best value and the floor that the
     *  price lambda gives: never below 0, and 0 at the best
     *  price. */
    public static double gap(
            double[] c, double[] a, double b, double lambda) {
        return primal(c, a, b) - duality(c, a, b, lambda);
    }

    /** With the limit a·x ≥ b instead (the KKT case): if the
     *  free best point x = 0 already obeys it (b ≤ 0) the price
     *  is 0; otherwise the limit is tight and the price is the
     *  multiplier. Returns {x..., lambda}; lambda·(a·x - b) = 0
     *  either way. */
    public static double[] kkt(double[] c, double[] a, double b) {
        if (b <= 0) {
            return new double[c.length + 1];
        }
        return LagrangeMultipliers.lagrangeMultipliers(c, a, b);
    }
}
```

## On the shelf

No NumPy or PyTorch name; dual prices appear in support vector machines and in constrained training as the weight on a penalty.

## Referee

none: cited
