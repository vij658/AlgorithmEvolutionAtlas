<!-- V2 · 2026-12-23 14:21 CST -->
# A-float-precision · Floats are rounded

Axiom · family machine · keep or derive: KEEP

## The statement

A computer does not hold a real number. It holds the nearest point of a fixed grid of floating-point numbers, and after every operation it rounds the exact result back onto that grid. In Java a `double` keeps 53 bits of precision and rounds to the nearest grid point, a tie going to the point whose last bit is zero (F-A0-008, F-A0-009).

```
fl(x) = the grid point nearest to x        a ⊕ b = fl(a + b)        a ⊗ b = fl(a × b)
ulp(x) = the gap from x to the next grid point up
```

Three things follow. Addition is not associative: (a ⊕ b) ⊕ c need not equal a ⊕ (b ⊕ c), so a sum depends on its order. A number smaller than half the gap next to a big one simply vanishes when added to it. Past the largest double a result becomes infinity, with no exception (F-A0-010), and a result smaller than half the smallest positive double becomes zero.

## Why it needs nothing earlier

It is a property of the machine, not of any mathematics in this book: it is what the hardware and the Java specification promise about every arithmetic operation. Every later page that computes a loss or a gradient runs on top of it.

## The proof or the check

The referee builds a second model with exact arithmetic (Java's `BigDecimal` holds the stored value of a double exactly) and decides each claim without any tolerance. What it measured:

- ulp(1) is 2.220446049250313E-16, which is exactly 2^-52, and 2^53 + 1 is stored as 2^53.
- Near 1e16 the gap is 2.0, so 1e16 + 1 is stored as 1e16.
- 0.1 + 0.2 prints as 0.30000000000000004, because the stored 0.1 is really 0.1000000000000000055511151231257827021181583404541015625.
- (0.1 + 0.2) + 0.3 is 0.6000000000000001, while 0.1 + (0.2 + 0.3) is 0.6. Of 20000 seeded triples of numbers between 0 and 1, 3484 gave different answers in the two orders.
- Adding 1e16, ten ones and −1e16 from left to right gives 0.0; adding the smallest first gives 10.0, which is the exact sum. Each 1 vanished against 1e16.
- `Double.MAX_VALUE` times 2 is Infinity, and `Double.MIN_VALUE` divided by 2 is 0.0.

The check fails if Java ever stored a sum or product that is not the nearest grid point, if a model that rounds toward zero agreed with Java everywhere (it differed on 9913 of 20000 products), or if any listed value changed.

## Story

[label: documented] In 1991 David Goldberg published a long tutorial for programmers on what floating-point arithmetic really does: rounding error, the IEEE standard and the traps of reordering sums. It is still the usual first reading on the subject. [src: src-goldberg-1991]

## The code

```java
package atlas;

/** A-float-precision: a double is a rounded real number, so every operation rounds. */
public class FloatPrecision {

    /** The gap from x to the next larger double: how coarse the grid is at x. */
    public static double floatPrecision(double x) {
        return Math.ulp(x);
    }

    /** The same three numbers added in the two possible orders. */
    public static double[] bothOrders(double a, double b, double c) {
        return new double[] { (a + b) + c, a + (b + c) };
    }

    /** Add left to right, one rounding after each step. */
    public static double sumInOrder(double[] xs) {
        double s = 0.0;
        for (double x : xs) {
            s += x;
        }
        return s;
    }

    /** Add the smallest magnitudes first: a different order, often a different answer. */
    public static double sumSmallFirst(double[] xs) {
        double[] c = xs.clone();
        java.util.Arrays.sort(c);
        double[] byMagnitude = new double[c.length];
        int k = 0;
        // sorted: negatives on the left, so walk them leftward and the rest rightward, smaller first
        int split = 0;
        while (split < c.length && c[split] < 0) {
            split++;
        }
        int neg = split - 1, pos = split;
        while (neg >= 0 || pos < c.length) {
            if (pos >= c.length || (neg >= 0 && -c[neg] <= c[pos])) {
                byMagnitude[k++] = c[neg--];
            } else {
                byMagnitude[k++] = c[pos++];
            }
        }
        return sumInOrder(byMagnitude);
    }
}
```

## Referee

`AxFloatPrecision`: compares 20000 seeded sums and products with the exact nearest double (ties to even), shows that rounding toward zero would fail, and checks the grid gaps, the vanishing 1, the order of a sum, overflow to infinity and underflow to zero, all with exact comparisons.
