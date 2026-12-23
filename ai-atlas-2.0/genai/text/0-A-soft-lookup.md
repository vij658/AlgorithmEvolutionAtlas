<!-- V1 · 2026-12-23 14:39 CST -->
# A-soft-lookup · A weighted look-up averages its values

Axiom · family language · keep or derive: KEEP

## The statement

Each key i has a weight wi and a value vi. If every wi ≥ 0 and Σ wi = 1, the look-up returns

```
r = w1·v1 + w2·v2 + … + wn·vn       min vi ≤ r ≤ max vi
```

All weight on one key returns its value exactly. Equal weights 1/n return the mean. For vectors the range claim holds in each coordinate.

## Why it needs nothing earlier

It uses multiplication, addition and order. Where the weights come from is a later question.

## The proof or the check

Each vi is at least the smallest value m, so wi·vi ≥ wi·m because wi is not negative. Adding these, r ≥ m·Σ wi = m. The same with the largest value gives r ≤ max. With one weight equal to 1 every other term is 0. With wi = 1/n the sum is (Σ vi)/n.

Weights 0.25, 0.25, 0.5 on values 4, 8, 2 give 1 + 2 + 1 = 4.

Break either condition and the range is lost. Weights 1 and 1 on values 10 and 10 give 20. Weights −0.5 and 1.5 on values 10 and 20 give 25.

In floating point the weights may add to one only nearly, so the class allows a gap of 10^−9, and a result can pass the range by a rounding.

## Story

[label: documented] The 2017 transformer paper built a network for sequences on attention alone, with no recurrence and no convolution [src: src-vaswani-2017]. Later pages build attention from this look-up.

## The code

```java
package atlas;

/** An average of values under weights that are never negative and add to one. */
public class SoftLookup {
    public static double softLookup(double[] weight, double[] value) {
        if (weight.length != value.length) {
            throw new IllegalArgumentException("one weight for each value");
        }
        double sum = 0, out = 0;
        for (int i = 0; i < weight.length; i++) {
            if (!(weight[i] >= 0)) {
                throw new IllegalArgumentException("a weight is negative");
            }
            sum += weight[i];
            out += weight[i] * value[i];
        }
        if (!(Math.abs(sum - 1) <= 1e-9)) {
            throw new IllegalArgumentException("weights must add to one");
        }
        return out;
    }
}
```

## Referee

`AxSoftLookup`: 3000 seeded look-ups with weights in 64ths, so doubles are exact, against whole-number sums. Unguarded weights adding to 2, or with a negative one, leave the range.
