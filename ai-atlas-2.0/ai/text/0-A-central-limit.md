<!-- V1 · 2026-12-23 14:22 CST -->
# A-central-limit · Central limit

Axiom · family chance · keep or derive: KEEP

## The statement

Take n independent draws from one distribution with mean μ, variance σ² > 0 and a finite third moment ρ = E|X − μ|³. Standardise their sum: `Z = (X1 + ... + Xn − n·μ) / (σ·√n)`. Let `D_n` be the largest gap, over all x, between P(Z <= x) and Φ(x), the cumulative chance of the standard bell curve. The Berry-Esseen bound says:

`D_n <= C·ρ / (σ³·√n)`

for one constant C that works for every such distribution. So the sum's shape approaches the bell curve whatever the shape of one draw, and the gap shrinks like 1/√n. The value of C is a dated Fact from the literature, not Logic; this page leaves it to the Fact row that seat S1 records.

## Why it needs nothing earlier

It speaks only of independent draws, their moments and the chance of an event, as in A-probability-rules and A-expectation-linear. The bell curve itself is a fixed function, `φ(t) = exp(−t²/2) / √(2π)` and Φ its running area.

## The proof or the check

The proof compares characteristic functions and is too long for this page. The referee checks the statement instead. For a fair die (up to 150 draws), a coin with chance 1/4 and a fair coin (up to 300 each), and three values 0, 1, 5 with weights 2, 1, 1 (up to 100), it builds the exact distribution of the sum in whole-number counts and measures D_n at every jump of the step function. Its own bell curve is a series with no cancellation, itself checked against Simpson's rule.

In numbers, for the die: D_1 = 0.143, D_10 = 0.0371, D_100 = 0.0117. From 10 to 100 draws the gap falls by a factor of 3.18, close to √10 = 3.16. The scaled gap √n·D_n·σ³/ρ stays between 0.091 and 0.112 for the die and never passes 0.399 for any of the four, below the published constant. A wrong standardisation, dividing by σ·n^0.4, breaks the bound.

## Story

[label: folklore] The usual telling starts with de Moivre, who saw the bell curve emerge from counts of coin tosses. The rate at which the gap closes was found later by Berry and by Esseen, each on their own.

## The code

```java
package atlas;

/** How far the standardised sum of n independent draws is from the bell curve (whole-number values only). */
public class CentralLimit {
    /** Φ(x), the bell curve's cumulative chance: 0.5·erfc(−x/√2). */
    public static double normalCdf(double x) {
        double z = -x / Math.sqrt(2);
        return 0.5 * (z >= 0 ? erfc(z) : 2 - erfc(-z));
    }

    /** erfc(z) for z >= 0: the series of erf below 2.5, a continued fraction above. */
    static double erfc(double z) {
        if (z < 2.5) {
            double term = z, sum = z;
            for (int k = 1; k < 200 && Math.abs(term) > 1e-17 * Math.abs(sum); k++) {
                term *= -z * z / k;
                sum += term / (2 * k + 1);
            }
            return 1 - 2 / Math.sqrt(Math.PI) * sum;
        }
        double t = z;
        for (int k = 200; k >= 1; k--) t = z + (k / 2.0) / t;
        return Math.exp(-z * z) / (Math.sqrt(Math.PI) * t);
    }

    /** The chances of the sum of n draws: entry s is P(sum = s). values must be whole numbers 0 or more. */
    public static double[] sumDistribution(int[] values, double[] probs, int n) {
        int top = 0;
        for (int v : values) top = Math.max(top, v);
        double[] d = {1};
        for (int i = 0; i < n; i++) {
            double[] next = new double[d.length + top];
            for (int s = 0; s < d.length; s++)
                if (d[s] != 0) for (int k = 0; k < values.length; k++) next[s + values[k]] += d[s] * probs[k];
            d = next;
        }
        return d;
    }

    /** sup over x of |P(standardised sum <= x) − Φ(x)|, read at every jump of the step function. */
    public static double centralLimit(int[] values, double[] probs, int n) {
        double mu = 0, var = 0;
        for (int k = 0; k < values.length; k++) mu += probs[k] * values[k];
        for (int k = 0; k < values.length; k++) var += probs[k] * (values[k] - mu) * (values[k] - mu);
        double[] d = sumDistribution(values, probs, n);
        double cum = 0, worst = 0, scale = Math.sqrt(var * n);
        for (int s = 0; s < d.length; s++) {
            if (d[s] == 0) continue;
            double phi = normalCdf((s - n * mu) / scale);
            worst = Math.max(worst, Math.abs(cum - phi));
            cum += d[s];
            worst = Math.max(worst, Math.abs(cum - phi));
        }
        return worst;
    }
}
```

## Referee

`AxCentralLimit`: exact sums of a die, two coins and a three-valued draw; the class's bell curve, sum table and gap D_n against the referee's own; √n·D_n·σ³/ρ under the published constant at every n tested. Broken variant: scaling by n^0.4 breaks the bound.
