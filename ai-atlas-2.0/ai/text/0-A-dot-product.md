<!-- V3 · 2026-12-23 14:29 CST -->
# A-dot-product · Dot product

Axiom · family vectors · keep or derive: KEEP

## The statement

Take two lists of n numbers, x and y. Multiply the entries that share a place and add up the products: that one number is the dot product. It also gives the length of a vector and the angle between two.

```
x·y    = x1 y1 + x2 y2 + ... + xn yn
‖x‖    = √(x·x)            the length
x·y    = ‖x‖ ‖y‖ cos θ     θ: the angle
|x·y| ≤  ‖x‖ ‖y‖
```

The last line is an equality only when one vector is a multiple of the other. Indices run from 1 here and from 0 in the code.

## Why it needs nothing earlier

It uses adding, multiplying, square roots and one rule of school geometry, the law of cosines.

## The proof or the check

**The bound.** If y is all zeros, both sides are 0. Otherwise a squared length is never negative, whatever the number t:

```
0 ≤ ‖x − t y‖² = x·x − 2t (x·y) + t² (y·y)
```

Put t = x·y / y·y and what is left says (x·y)² ≤ (x·x)(y·y). Equality needs x = t y.

**The angle.** x, y and x − y are the sides of a triangle, so the law of cosines gives ‖x − y‖² = ‖x‖² + ‖y‖² − 2 ‖x‖ ‖y‖ cos θ. Multiplying out (x − y)·(x − y) gives ‖x‖² + ‖y‖² − 2 x·y. Set the two equal. With more than three numbers this formula is how θ is defined, and the bound keeps cos θ between −1 and 1.

Worked: x = (3, 4) and y = (4, 3) give x·y = 24 and both lengths 5, so cos θ = 0.96.

**The program** tests the bound in exact whole numbers on every pair of 3-vectors with entries from −3 to 3, through the gap (x·x)(y·y) − (x·y)², which equals a sum of squares. It also rotates and stretches x with right triangles such as 3-4-5, so that the true cosine is a known fraction. A sum that drops its last term and a "length" that adds absolute values must both fail.

Floats need one guard. At x = (1, 1, 1) the ratio x·x / (‖x‖ ‖x‖) comes out as 1.0000000000000002, and no angle has such a cosine, so the code clips it to the range from −1 to 1.

## Story

[label: documented] A paper on word vectors reports that vector("King") − vector("Man") + vector("Woman") lands closest to the vector of the word "Queen". Closeness was the cosine of the angle between two vectors, with the words of the question left out of the search. So dot products answered a question about meaning. [src: src-word2vec-2013]

## The code

```java
package atlas;

/** The dot product of two vectors, and the length and angle. */
public class DotProduct {
    /** x·y: multiply the entries that share a place, add up. */
    public static double dotProduct(double[] x, double[] y) {
        if (x.length != y.length) {
            throw new IllegalArgumentException("lengths differ");
        }
        double sum = 0;
        for (int i = 0; i < x.length; i++) {
            sum += x[i] * y[i];
        }
        return sum;
    }

    /** The length of x: the square root of x·x. */
    public static double norm(double[] x) {
        return Math.sqrt(dotProduct(x, x));
    }

    /** cos θ = x·y / (‖x‖ ‖y‖). Clipped: rounding can pass 1. */
    public static double cosine(double[] x, double[] y) {
        double lengths = norm(x) * norm(y);
        if (lengths == 0) {
            throw new IllegalArgumentException("zero: no angle");
        }
        double c = dotProduct(x, y) / lengths;
        return Math.max(-1, Math.min(1, c));
    }
}
```

## Referee

`AxDotProduct`: exact checks of the bound, its gap and its equality case; exact cosines from right triangles; angles measured again with atan2; two broken versions that must fail.
