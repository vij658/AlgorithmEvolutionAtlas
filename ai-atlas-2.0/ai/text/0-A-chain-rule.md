<!-- V1 · 2026-12-23 14:26 CST -->
# A-chain-rule · Chain rule

Axiom · family vectors · keep or derive: KEEP

## The statement

Do one function f, then another, g, on the result. The slope of the whole is the product of the two slopes, each taken at the point that its own step receives:

```
h(x)   = g(f(x))
h'(x)  = g'(f(x)) f'(x)         one number in
J_h(x) = J_g(f(x)) J_f(x)       many numbers in
(m × n) = (m × k) (k × n)
```

A step's Jacobian J has in row i, column j the slope of output i when only input j moves. The later step stands on the left, the same order as the composition.

## Why it needs nothing earlier

It is calculus, with the matrix product written out as sums.

## The proof or the check

**One number.** Near x, f(x + d) = f(x) + Δ, where Δ = f'(x) d plus something that vanishes faster than d. Then g(f(x) + Δ) = g(f(x)) + g'(f(x)) Δ plus something that vanishes faster than Δ, so faster than d. Put Δ in: the change of h is g'(f(x)) f'(x) d, plus terms that vanish faster than d.

**Many numbers.** The change of output i of g is the sum over the middle values k of (J_g)_ik times the change of value k, and each of those is the sum over j of (J_f)_kj d_j. Swapping the two sums gives the matrix product J_g J_f.

Worked: h(x) = (x²)³ = x⁶. At x = 3 the inner slope is 6, the outer slope is taken at 9, where it is 243, and 243 × 6 = 1458, which is 6x⁵. Taking the outer slope at x itself gives 27 × 6 = 162: the classic mistake.

**Many steps.** Slopes multiply, so long chains fade or blow up: thirty steps of slope 1/2 pass on less than a billionth of a change, thirty of slope 3/2 more than 190,000 times the change.

**The program** compares the class on a chain R² → R³ → R² → R with the slope worked out by hand and with small differences. On chains of straight-line steps it must equal the matrix product exactly, and the wrong order and the wrong point must fail.

## Story

[label: documented] The chain rule run backwards, from the output of a computation to its inputs, was found more than once: a survey says it was reinvented several times in machine learning before Rumelhart and co-authors made back-propagation famous. [src: src-autodiff-survey-2015]

## The code

```java
package atlas;

/** The Jacobian of a composition is the product of the steps' Jacobians. */
public class ChainRule {
    /** One step: its value at a point, and its Jacobian there. */
    public interface Step {
        double[] value(double[] x);

        /** Row i, column j: the slope of output i in input j. */
        double[][] jacobian(double[] x);
    }

    /** Walk forward; each Jacobian is taken where its step stands. */
    public static double[][] chainRule(Step[] steps, double[] x) {
        double[][] total = new double[x.length][x.length];
        for (int i = 0; i < x.length; i++) {
            total[i][i] = 1;                       // no step yet: identity
        }
        double[] at = x;
        for (Step step : steps) {
            total = times(step.jacobian(at), total); // the later, on the left
            at = step.value(at);
        }
        return total;
    }

    /** The matrix product: entry (i, j) is the sum over k of a_ik b_kj. */
    private static double[][] times(double[][] a, double[][] b) {
        double[][] c = new double[a.length][b[0].length];
        for (int i = 0; i < a.length; i++) {
            if (a[i].length != b.length) {
                throw new IllegalArgumentException("Jacobians do not fit");
            }
            for (int k = 0; k < b.length; k++) {
                for (int j = 0; j < b[0].length; j++) {
                    c[i][j] += a[i][k] * b[k][j];
                }
            }
        }
        return c;
    }
}
```

## Referee

`AxChainRule`: a mixed chain against the hand-worked slope and finite differences with derived tolerances; exact products for straight-line and power steps; the wrong order and point must fail; thirty-step chains.
