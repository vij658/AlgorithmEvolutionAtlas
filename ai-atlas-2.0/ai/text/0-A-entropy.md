<!-- V1 · 2026-12-23 14:19 CST -->
# A-entropy · Entropy is average surprise

Axiom · family chance · keep or derive: KEEP

## The statement

The surprise of an outcome x with chance p(x) is `log2(1/p(x))` bits: a fair coin's face is 1 bit, a one-in-eight outcome 3 bits, a certain one 0 bits. The entropy is the average surprise:

`H(p) = −Σ p(x)·log2 p(x)`, with 0·log 0 taken as 0.

Two facts of coding hang on it. No prefix code (a code where no codeword starts another, so a stream can be read back without separators) averages fewer than H bits per symbol. And some prefix code averages less than H + 1: Huffman's, or simply lengths `ceil(log2 1/p(x))`.

## Why it needs nothing earlier

H is an expectation of surprise under the chances of A-probability-rules. The coding facts use only the Kraft rule: whole-number lengths l(x) belong to some prefix code exactly when `Σ 2^(−l(x)) <= 1`, because each codeword of length l uses up a share 2^(−l) of the binary tree.

## The proof or the check

Lower bound: let Z = Σ 2^(−l(x)), at most 1 by Kraft, and q(x) = 2^(−l(x)) / Z, a distribution. Then `average − H = Σ p(x)·log2(p(x)/q(x)) + log2(1/Z)`, and both terms are at least zero (the first by A-gibbs-inequality, the second because Z <= 1). Upper bound: lengths `ceil(log2 1/p)` satisfy Kraft and are each less than one bit above the surprise.

The referee goes through every distribution whose chances are positive multiples of 1/12 or of 1/16, on two to five outcomes, 2,501 in all. For each it tries every length vector that obeys Kraft and finds the best average in whole numbers: never below H. The class's Huffman code matches that best average exactly every time and lands in [H, H + 1).

In numbers: for chances 6, 3, 2 and 1 twelfths, H = 1.7296 bits and Huffman gives lengths 1, 2, 3, 3 with an average of 1.75. For 1/2, 1/4, 1/8, 1/8 the two meet: H = 1.75 and the average is 1.75, because every chance is a power of a half.

## Story

[label: documented] Claude Shannon defined this measure of information in his 1948 paper on the mathematics of communication and showed that it is the limit for coding a source without loss. [src: src-shannon-1948]

## The code

```java
package atlas;

import java.util.PriorityQueue;

/** Entropy in bits, and a Huffman code whose average length sits between H and H + 1. */
public class Entropy {
    /** H(p) = −Σ p(x)·log2 p(x), with 0·log 0 taken as 0. */
    public static double entropy(double[] p) {
        double h = 0;
        for (double x : p) if (x > 0) h -= x * Math.log(x) / Math.log(2);
        return h;
    }

    /** Code lengths of a Huffman code: merge the two least likely groups until one is left. */
    public static int[] huffmanLengths(double[] p) {
        int m = p.length;
        int[] len = new int[m];
        if (m == 1) { len[0] = 1; return len; }
        PriorityQueue<double[]> q = new PriorityQueue<>((a, b) -> Double.compare(a[0], b[0]));
        int[] group = new int[m];
        for (int k = 0; k < m; k++) { group[k] = k; q.add(new double[] {p[k], k}); }
        int next = m;
        while (q.size() > 1) {
            double[] a = q.poll(), b = q.poll();
            for (int k = 0; k < m; k++)
                if (group[k] == (int) a[1] || group[k] == (int) b[1]) { len[k]++; group[k] = next; }
            q.add(new double[] {a[0] + b[0], next++});
        }
        return len;
    }

    /** The average length Σ p(x)·len(x) of a code, in bits per symbol. */
    public static double averageLength(double[] p, int[] len) {
        double s = 0;
        for (int k = 0; k < p.length; k++) s += p[k] * len[k];
        return s;
    }
}
```

## Referee

`AxEntropy`: 2,501 distributions on a grid of twelfths and sixteenths, every Kraft length vector by brute force (never below H), Huffman equal to the brute-force best and inside [H, H + 1), Shannon lengths below H + 1. Broken variant: lengths floor(log2 1/p) beat H only by breaking Kraft.
