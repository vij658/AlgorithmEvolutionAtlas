<!-- V1 · 2026-12-23 14:39 CST -->
# A-prediction-is-compression · Good prediction is short code

Axiom · family language · keep or derive: KEEP

## The statement

A predictor gives each next symbol a probability; a text gets the product p. It can then be written in about −log2 p bits:

```
−log2 p ≤ length in bits < −log2 p + 2
```

Arithmetic coding does it. Reader and writer hold the same predictor and know how many symbols there are.

## Why it needs nothing earlier

It uses fractions, powers of two and multiplication.

## The proof or the check

Start with the interval from 0 to 1. For each symbol, cut the current interval into pieces as wide as the symbol probabilities and keep the piece of the symbol that occurred. The last interval has width p, and different texts of one length own intervals that do not overlap.

A code of L bits names a block of width 2^−L. It must lie inside the interval, so 2^−L ≤ p. An aligned block always fits once 2^−L ≤ p/2, so the shortest L is below −log2 p + 2. The reader takes the number the bits name and follows the pieces that hold it.

So a predictor that gives a text over 4 times the probability writes it in strictly fewer bits.

With three symbols and six zeros: a predictor giving each 1/3 has p = 1/729 and writes 10 bits. One giving zero 8/10 after a zero and at the start has p = 0.262144 and writes 2 bits. The same pair on the text 210210 gives 10 and 21 bits: confidence that is wrong costs.

No predictor shortens every text. It moves short codes to the texts it finds likely.

## Story

[label: unknown] Where this coding idea was first stated was not traced here. Remember the six zeros: ten bits for a reader who expects nothing, two for one who expects zeros.

## The code

```java
package atlas;

import java.math.BigInteger;

/** Arithmetic coding: a predictor's probability for a text becomes a bit string of about -log2 p bits. */
public class PredictionIsCompression {
    /** weight[prev][s] is the predictor's weight for s after prev; prev is 0 at the start, else symbol + 1. */
    public static String predictionIsCompression(long[][] weight, int[] text) {
        BigInteger[] span = span(weight, text);
        BigInteger low = span[0], width = span[1], den = span[2];
        for (int bits = 0; ; bits++) {
            BigInteger two = BigInteger.ONE.shiftLeft(bits);
            BigInteger m = low.multiply(two).add(den).subtract(BigInteger.ONE).divide(den);
            if (m.add(BigInteger.ONE).multiply(den).compareTo(low.add(width).multiply(two)) <= 0) {
                String code = m.toString(2);
                return bits == 0 ? "" : "0".repeat(bits - code.length()) + code;
            }
        }
    }

    /** {low, width, den}: the text owns [low/den, (low+width)/den), and width/den is its probability. */
    public static BigInteger[] span(long[][] weight, int[] text) {
        BigInteger low = BigInteger.ZERO, width = BigInteger.ONE, den = BigInteger.ONE;
        int row = 0;
        for (int s : text) {
            long below = 0, total = 0;
            for (int i = 0; i < weight[row].length; i++) {
                below += i < s ? weight[row][i] : 0;
                total += weight[row][i];
            }
            if (weight[row][s] == 0) {
                throw new IllegalArgumentException("probability 0 has no code");
            }
            low = low.multiply(BigInteger.valueOf(total)).add(width.multiply(BigInteger.valueOf(below)));
            width = width.multiply(BigInteger.valueOf(weight[row][s]));
            den = den.multiply(BigInteger.valueOf(total));
            row = s + 1;
        }
        return new BigInteger[] {low, width, den};
    }

    /** Reads length symbols back: at each step, the symbol whose interval holds the number in the code. */
    public static int[] decode(long[][] weight, String code, int length) {
        BigInteger value = code.isEmpty() ? BigInteger.ZERO : new BigInteger(code, 2);
        BigInteger two = BigInteger.ONE.shiftLeft(code.length());
        int[] text = new int[length];
        for (int i = 0; i < length; i++) {
            int[] head = java.util.Arrays.copyOf(text, i + 1);
            int row = i == 0 ? 0 : text[i - 1] + 1;
            for (int s = 0; s < weight[row].length; s++) {
                if (weight[row][s] == 0) {
                    continue;
                }
                head[i] = s;
                BigInteger[] span = span(weight, head);
                text[i] = s;
                if (value.multiply(span[2]).compareTo(span[0].add(span[1]).multiply(two)) < 0) {
                    break;
                }
            }
        }
        return text;
    }
}
```

## Referee

`AxPredictionIsCompression`: every text up to length 6 under eight predictors: the bound, decoding, no code beginning another. The broken variant cuts the last bit and decodes wrongly.
