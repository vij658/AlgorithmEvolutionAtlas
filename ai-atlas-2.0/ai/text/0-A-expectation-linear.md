<!-- V1 · 2026-12-23 14:16 CST -->
# A-expectation-linear · Expectation is linear

Axiom · family chance · keep or derive: KEEP

## The statement

The expectation E[X] of a quantity X is its chance-weighted average: `E[X] = Σ p(k)·X(k)` over the outcomes k. For any two quantities X and Y on the same outcomes and any numbers a and b:

`E[aX + bY] = a·E[X] + b·E[Y]`

This holds even when X and Y depend on each other. The variance is `Var(X) = E[X²] − (E[X])²`. When X and Y are independent (their joint table is the product of the two margins), their variances add: `Var(X + Y) = Var(X) + Var(Y)`. Without independence they need not.

## Why it needs nothing earlier

An expectation is a weighted sum over the outcomes, with the weights of A-probability-rules, and a sum splits term by term. Nothing else is used.

## The proof or the check

`Σ p(k)·(a·X(k) + b·Y(k)) = a·Σ p(k)·X(k) + b·Σ p(k)·Y(k)`, one term at a time. No step asks how X and Y relate. For the variance, `Var(X + Y) = Var X + Var Y + 2·(E[XY] − E[X]·E[Y])`, and independence makes the last bracket zero, because then E[XY] factors as E[X]·E[Y].

A worked case from the referee: let X be a fair coin, 0 or 1, and let Y be the same coin. Then E[X + Y] = 1.0 and E[X] + E[Y] = 1.0, so the means still add. But Var(X + Y) = 1.0 while Var X + Var Y = 0.5. With two independent coins, Var(X + Y) is 0.5, as the rule says.

The referee keeps every expectation as an exact whole number over the total count and runs every two-by-two count table with entries 0 to 3, for four pairs of value sets and every a and b from −2 to 2. It also checks that the broken claims really are broken: some dependent table has variances that do not add, and some has E[XY] different from E[X]·E[Y].

## Story

[label: unknown] Who first wrote the rule down is not known to this book. It is old enough that every probability text uses it without a name.

## The code

```java
package atlas;

/** Expectation over a joint table: p[i][j] is the chance that X = x[i] and Y = y[j]. */
public class ExpectationLinear {
    /** E[f], where f[i][j] is the value of the quantity when X = x[i] and Y = y[j]. */
    public static double mean(double[][] p, double[][] f) {
        double s = 0;
        for (int i = 0; i < p.length; i++)
            for (int j = 0; j < p[i].length; j++) s += p[i][j] * f[i][j];
        return s;
    }

    /** The table of a·X + b·Y. */
    public static double[][] combine(double[] x, double[] y, double a, double b) {
        double[][] f = new double[x.length][y.length];
        for (int i = 0; i < x.length; i++)
            for (int j = 0; j < y.length; j++) f[i][j] = a * x[i] + b * y[j];
        return f;
    }

    /** E[X] and E[Y] read through the joint table (row i is X = x[i], column j is Y = y[j]). */
    public static double meanX(double[][] p, double[] x, double[] y) { return mean(p, combine(x, y, 1, 0)); }
    public static double meanY(double[][] p, double[] x, double[] y) { return mean(p, combine(x, y, 0, 1)); }

    /** Var(a·X + b·Y) = E[(aX + bY)^2] − (E[aX + bY])^2. */
    public static double variance(double[][] p, double[] x, double[] y, double a, double b) {
        double[][] f = combine(x, y, a, b), g = new double[x.length][y.length];
        for (int i = 0; i < x.length; i++)
            for (int j = 0; j < y.length; j++) g[i][j] = f[i][j] * f[i][j];
        double m = mean(p, f);
        return mean(p, g) - m * m;
    }

    /** Both sides of the law: { E[aX + bY] summed over the table, a·E[X] + b·E[Y] }. */
    public static double[] expectationLinear(double[][] p, double[] x, double[] y, double a, double b) {
        return new double[] {mean(p, combine(x, y, a, b)), a * meanX(p, x, y) + b * meanY(p, x, y)};
    }
}
```

## Referee

`AxExpectationLinear`: exact integer means and variances on 255 joint tables, the class within a derived rounding tolerance, variances adding on all 225 independent tables, and two broken claims (variances adding and E[XY] factoring on dependent tables) shown to fail.
