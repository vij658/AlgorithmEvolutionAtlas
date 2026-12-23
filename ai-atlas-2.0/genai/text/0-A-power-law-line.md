<!-- V1 · 2026-12-23 14:37 CST -->
# A-power-law-line · A power law is a line in logs

Axiom · family scale · keep or derive: KEEP

## The statement

If one quantity is a constant times a power of another, then on logarithm axes it is a straight line.

```
y = a · x^k            a > 0, x > 0
ln y = ln a + k · ln x
k = (ln y2 − ln y1) / (ln x2 − ln x1)       x1 ≠ x2
ln a = ln y1 − k · ln x1
```

a is the value at x = 1, k is the exponent (the slope of the line), and (x1, y1), (x2, y2) are two exact points.

## Why it needs nothing earlier

It uses only two school rules of logarithms: the log of a product is a sum, and the log of a power is the exponent times a log. No model or data is assumed.

## The proof or the check

Take ln of both sides of y = a·x^k and apply the two rules. For two points, subtract the two lines: ln a cancels and leaves k. Put k back to get ln a. Points at the same x give no slope, so they must differ.

Worked: (2, 12) and (8, 192) give k = ln 16 / ln 4 = 2, then a = 12 / 2² = 3.

The converse of "it fits two points" is false. The curve y = x + 1 passes through (1, 2) and (2, 3). The power law through those points says 4.5 at x = 4; the truth is 5. A straight stretch in logs does not promise that the line goes on.

## Story

[label: documented] As of 2026-12-23: Kaplan and others reported that language model loss falls as a power law in model size, data and training compute, over wide ranges (F-A0-004). Picture it as a ruler laid on a log-log plot: it says where the points were, not where they must go. [src: src-kaplan-2020]

## The code

```java
package atlas;

public class PowerLawLine {
    /** Returns {a, k} of y = a*x^k through two points with positive coordinates and different x. */
    public static double[] powerLawLine(double x1, double y1, double x2, double y2) {
        if (!(x1 > 0 && y1 > 0 && x2 > 0 && y2 > 0) || x1 == x2) {
            throw new IllegalArgumentException("need positive points at different x");
        }
        double k = (Math.log(y2) - Math.log(y1)) / (Math.log(x2) - Math.log(x1));
        double a = Math.exp(Math.log(y1) - k * Math.log(x1));
        return new double[] {a, k};
    }
}
```

## Referee

`AxPowerLawLine`: recovers a and k from random power laws within a derived rounding bound; a shifted curve y = a·x^k + c, the broken variant, must be under-predicted.
