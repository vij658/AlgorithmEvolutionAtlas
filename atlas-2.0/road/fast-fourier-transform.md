---
stop: fast-fourier-transform
title: Fast Fourier transform
class: FastFourierTransform
builds_on: recursion modular-exponentiation
ideas: I-A0783 I-A0784
borrows:
status: draft
date: 2026-12-16
---

## The scene

Two shops each sell 100,000 kinds of item, with prices in whole cents from 1 to 100,000; some prices are shared by several kinds. A gift service wants, for every possible total, how many ways one item from each shop can add up to it, all 10 billion pairs counted, so it can show customers which budgets offer the most choice. The most common total turns out to be 99,562 cents, which 100,803 pairs reach, and exactly 1,000 dollars can be made in 99,759 ways.


## In hand

From stop 35 (recursion) a problem split into two halves of the same shape, each solved the same way. From stop 216 (modular exponentiation) powers and inverses taken modulo a prime in a few dozen steps.


## First try

Count how many kinds sell at each price, for each shop. Then multiply every count of the first shop by every count of the second and add each product into the box of the two prices' sum.


## The wall

For two shops of 10,000 kinds that is already 62,556,255 multiplications. At 100,000 kinds each it is about 6.3 billion, and every tenfold growth in prices multiplies the work by a hundred. Each total needs its own long sum over pairs.


## The turn

Treat each shop's counts as the coefficients of a polynomial; the counts of totals are the coefficients of their product. A polynomial can also be given by its values at enough points, and values multiply point by point. Choose the points to be the powers of a root of unity, here a number whose 262,144th power is 1 modulo a prime, so even and odd halves share their work. The scene takes 7,340,032 multiplications.


## The tool

```java
public class FastFourierTransform {
    public static long steps;                            // multiplications done
    public static final long P = 998_244_353L;           // a prime with 2^23 dividing P - 1
    public static final long G = 3;                      // a number whose powers reach every non-zero remainder

    // The first try: multiply every count of the first list by every count of the second, adding each product
    // into the box of their sum.
    public static long[] multiplyByPairs(long[] a, long[] b) {
        long[] out = new long[a.length + b.length - 1];
        for (int i = 0; i < a.length; i++) {
            if (a[i] == 0) continue;
            for (int j = 0; j < b.length; j++) { steps++; out[i + j] += a[i] * b[j]; }
        }
        return out;
    }

    // The values of the polynomial with these coefficients at the n powers of root, where root to the n is 1.
    // Split into the even and odd coefficients; each half needs only the n / 2 powers of root squared, and
    // value at w^k and at w^(k + n/2) share both halves' answers.
    public static long[] values(long[] coef, long root) {
        int n = coef.length;
        if (n == 1) return new long[] {coef[0] % P};
        long[] even = new long[n / 2], odd = new long[n / 2];
        for (int i = 0; i < n / 2; i++) { even[i] = coef[2 * i]; odd[i] = coef[2 * i + 1]; }
        long square = root * root % P;
        long[] e = values(even, square), o = values(odd, square), out = new long[n];
        long w = 1;
        for (int k = 0; k < n / 2; k++) {
            steps++;
            long t = w * o[k] % P;
            out[k] = (e[k] + t) % P;
            out[k + n / 2] = (e[k] - t + P) % P;
            w = w * root % P;
        }
        return out;
    }

    // The turn: turn both lists of coefficients into values at the same n points, multiply value by value,
    // and turn the products back into coefficients with the inverse root, dividing by n.
    public static long[] multiply(long[] a, long[] b) {
        int need = a.length + b.length - 1, n = 1;
        while (n < need) n <<= 1;
        long root = ModularExponentiation.pow(G, (P - 1) / n, P);
        long[] fa = new long[n], fb = new long[n];
        for (int i = 0; i < a.length; i++) fa[i] = a[i] % P;
        for (int i = 0; i < b.length; i++) fb[i] = b[i] % P;
        long[] va = values(fa, root), vb = values(fb, root), vc = new long[n];
        for (int i = 0; i < n; i++) { steps++; vc[i] = va[i] * vb[i] % P; }
        long[] c = values(vc, ModularExponentiation.inverse(root, P));
        long backN = ModularExponentiation.inverse(n, P);
        long[] out = new long[need];
        for (int i = 0; i < need; i++) out[i] = c[i] * backN % P;
        return out;
    }

    // ---- the checks (not part of the tool)
    static long seed;

    static int next(int bound) {
        seed = seed * 0x5851F42D4C957F2DL + 1442695040888963407L;
        return (int) ((seed >>> 33) % bound);
    }

    // How many kinds sell at each price from 0 to top.
    static long[] priceCounts(int kinds, int top) {
        long[] c = new long[top + 1];
        for (int i = 0; i < kinds; i++) c[1 + next(top)]++;
        return c;
    }

    public static void selfCheck() {
        // (1 + 2x + 3x^2)(4 + 5x) = 4 + 13x + 22x^2 + 15x^3.
        long[] small = multiply(new long[] {1, 2, 3}, new long[] {4, 5});
        assert java.util.Arrays.equals(small, new long[] {4, 13, 22, 15});
        seed = 3549;
        for (int t = 0; t < 50; t++) {
            long[] a = new long[1 + next(40)], b = new long[1 + next(40)];
            for (int i = 0; i < a.length; i++) a[i] = next(1000);
            for (int i = 0; i < b.length; i++) b[i] = next(1000);
            assert java.util.Arrays.equals(multiply(a, b), multiplyByPairs(a, b));
        }
        // A smaller pair of shops, 10,000 kinds each with prices up to 10,000: both ways agree.
        seed = 4028;
        long[] a = priceCounts(10_000, 10_000), b = priceCounts(10_000, 10_000);
        steps = 0;
        long[] slow = multiplyByPairs(a, b);
        long slowSteps = steps;
        steps = 0;
        long[] fast = multiply(a, b);
        long fastSteps = steps;
        assert java.util.Arrays.equals(slow, fast);
        // The scene: 100,000 kinds in each shop, prices up to 100,000 cents.
        seed = 3549;
        long[] s1 = priceCounts(100_000, 100_000), s2 = priceCounts(100_000, 100_000);
        steps = 0;
        long[] ways = multiply(s1, s2);
        long sceneSteps = steps;
        long total = 0, most = 0;
        int mostAt = 0;
        for (int i = 0; i < ways.length; i++) { total += ways[i]; if (ways[i] > most) { most = ways[i]; mostAt = i; } }
        assert slowSteps == 62556255 && fastSteps == 770048 && sceneSteps == 7340032;
        assert total == 10_000_000_000L && most == 100803 && mostAt == 99562 && ways[100000] == 99759;
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| First try: every count times every count | new | `FastFourierTransform.multiplyByPairs` |
| Values at the powers of a root, by halves | new | `FastFourierTransform.values` |
| A root of unity and the inverses, by fast powers | modular-exponentiation | `ModularExponentiation.pow` |
| Values multiplied point by point and turned back | new | `FastFourierTransform.multiply` |


## What it costs

Each transform of n points does n over 2 multiplications at each of log n levels, so three transforms and the pointwise products take about 1.5 times n log n steps, and n boxes of memory per list.


## Where it came from

James Cooley and John Tukey published the fast Fourier transform for computers in 1965; the same split over a finite field gives the number-theoretic transform used here [label: documented] [src: J. W. Cooley and J. W. Tukey, An algorithm for the machine calculation of complex Fourier series, Mathematics of Computation 19, 1965].


## Unlocked

- LC 3549 Multiply Two Polynomials · anchor
- LC 4028 Minimum Operations to Make a Rotated Palindrome II · structure


## The hook

A code system builds words from the letters a, b and c, but never allows a doubled a and never allows b right before c. How many allowed words are one quintillion letters long, counted modulo 1,000,000,007? Stepping the count forward one letter at a time would never finish.
