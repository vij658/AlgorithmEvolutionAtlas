<!-- V1 · 2026-12-23 14:39 CST -->
# A-temperature · Temperature sharpens or flattens choice

Axiom · family language · keep or derive: KEEP

## The statement

A choice has probabilities p1 … pn. At temperature T > 0:

```
qi = exp(ln pi / T) / Σj exp(ln pj / T)
```

qi is the new probability of item i. T = 1 changes nothing. The order of the items never changes. As T falls toward 0, the mass goes to the largest, shared equally if several tie. As T grows, q tends to uniform over the items with pi > 0.

## Why it needs nothing earlier

It uses the exponential, its inverse ln, division and a sum.

## The proof or the check

The sum is the same for every item, so

```
qi / qj = (pi / pj) ^ (1/T)
```

A positive power keeps a ratio above 1 above 1: order holds. If pj is smaller than the largest pi, the ratio qj/qi goes to 0 as T falls. As T grows, 1/T goes to 0 and every ratio goes to 1.

For probabilities 0.5, 0.3, 0.2 the program gives, rounded:

```
T = 0.1   0.994  0.006  0.000
T = 1     0.500  0.300  0.200
T = 10    0.349  0.332  0.319
```

Dividing the probabilities themselves by T, then renormalising, would cancel T and change nothing. It is the logs that must be divided. In floating point, very small values can round to the same 0; the order claim is then only "never reversed".

## Story

[label: documented] Holtzman and others reported that decoding for the most likely text, the cold end of this dial, gives bland and repetitive output [src: src-holtzman-2019].

## The code

```java
package atlas;

/** Softmax of log probabilities divided by a temperature. */
public class Temperature {
    /** t must be above 0. An item with log probability minus infinity keeps probability 0. */
    public static double[] temperature(double[] logp, double t) {
        if (!(t > 0)) {
            throw new IllegalArgumentException("temperature must be above 0");
        }
        double top = Double.NEGATIVE_INFINITY;
        for (double l : logp) {
            top = Math.max(top, l);
        }
        double[] q = new double[logp.length];
        double sum = 0;
        for (int i = 0; i < q.length; i++) {
            q[i] = Math.exp((logp[i] - top) / t);
            sum += q[i];
        }
        for (int i = 0; i < q.length; i++) {
            q[i] /= sum;
        }
        return q;
    }
}
```

## Referee

`AxTemperature`: 300 seeded distributions at seven temperatures: order, both limit bounds, and an exact-integer second model for T = 1, 1/2, 1/3. The broken variant divides probabilities and never moves.
