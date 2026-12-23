<!-- V1 · 2026-12-23 14:38 CST -->
# A-sequence-factorisation · A sequence is a chain of next steps

Axiom · family language · keep or derive: KEEP

## The statement

For any distribution P over sequences of n items from a finite set:

```
P(x1 … xn) = P(x1) · P(x2 | x1) · P(x3 | x1 x2) · … · P(xn | x1 … x(n−1))
```

xi is the item at place i. P(xi | x1 … x(i−1)) is the chance of that item given all earlier ones. So a predictor of the next item scores a whole sequence by multiplying, and writes one by drawing item after item.

## Why it needs nothing earlier

It uses only counting and division. A conditional probability is the share of the weight on a shorter beginning that stays with the longer one.

## The proof or the check

Write P(first i) for the total probability of all sequences that start with x1 … xi. Each factor is P(first i) / P(first i−1), and P(first 0) = 1. In the product every middle term cancels, leaving P(first n). If some beginning has probability 0, so has every sequence that extends it, and the product is taken to be 0.

The condition is the whole past. Take three bits where x1 and x2 are fair coins and x3 copies x1. The sequence 010 has probability 1/4. A predictor that sees only the previous item gives 1/2 · 1/2 · 1/2 = 1/8.

The law says nothing about how good a predictor is. It says that exact next-item chances are enough, not that they are easy to learn.

## Story

[label: unknown] Who first wrote this product out was not traced here. Remember it by the copying bit: a predictor that forgets the first item can never learn that the third repeats it.

## The code

```java
package atlas;

import java.math.BigInteger;

/** The probability of a sequence as a product of next-item probabilities, in exact fractions. */
public class SequenceFactorisation {
    /** weight[s] is the weight of the sequence whose base-k digits (first item first) are s; x has n items. */
    public static BigInteger[] sequenceFactorisation(long[] weight, int k, int[] x) {
        BigInteger num = BigInteger.ONE, den = BigInteger.ONE;
        for (int i = 1; i <= x.length; i++) {
            long before = mass(weight, k, x, i - 1);
            if (before == 0) {
                return new BigInteger[] {BigInteger.ZERO, BigInteger.ONE};
            }
            num = num.multiply(BigInteger.valueOf(mass(weight, k, x, i)));
            den = den.multiply(BigInteger.valueOf(before));
        }
        BigInteger g = num.gcd(den);
        return new BigInteger[] {num.divide(g), den.divide(g)};
    }

    /** Total weight of the sequences that start with the first len items of x. */
    public static long mass(long[] weight, int k, int[] x, int len) {
        int block = weight.length;
        int from = 0;
        for (int i = 0; i < len; i++) {
            block /= k;
            from += x[i] * block;
        }
        long sum = 0;
        for (int s = from; s < from + block; s++) {
            sum += weight[s];
        }
        return sum;
    }
}
```

## Referee

`AxSequenceFactorisation`: every table size for 2 or 3 symbols and length 1 to 4, seeded weights with zeros, in exact fractions. The broken variant remembers one item and gets 1/8 for 1/4.
