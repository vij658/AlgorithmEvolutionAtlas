<!-- V1 · 2026-12-23 14:38 CST -->
# A-order-only · A preference fixes differences, not levels

Axiom · family scale · keep or derive: KEEP

## The statement

If the chance that one answer beats another depends only on the gap between their scores, comparisons can never say where zero is.

```
P(a beats b) = f(s(a) − s(b))
(s(a) + c) − (s(b) + c) = s(a) − s(b)      for every constant c
```

s(x) is the score of answer x, f turns a gap into a chance between 0 and 1, and c is any number added to all scores.

## Why it needs nothing earlier

It is one line of subtraction. It assumes only the shape of the chance stated above; no model, training method or data.

## The proof or the check

Adding c to every score leaves every gap unchanged, so f gets the same input and returns the same chance. The chance of any record of wins and losses is built from those chances, so the record is equally likely under s and under s + c. No amount of such data can prefer one.

Worked, with f(d) = 1 / (1 + e^(−d)): scores 2, 1, 0 give 0.731 for a lead of one point and 0.881 for a lead of two. Scores 102, 101, 100 give exactly the same.

A rule that reads raw levels behaves differently. Take P = s(a) / (s(a) + s(b)) with positive scores: 3 against 1 gives 3/4, but after adding 10 to both, 13 against 11 gives 13/24.

What is fixed: if f is strictly increasing and the chance is known, the gap is known. If f is flat somewhere, even the gap may be hidden there.

## Story

[label: unknown] The origin was not traced for this page. A made-up picture to keep: two climbers know who stands higher and by how much, but neither can tell how far the sea is below.

## The code

```java
package atlas;

import java.util.function.DoubleUnaryOperator;

public class OrderOnly {
    /** p[i][j] = chance that answer i beats answer j, when it depends only on score[i] - score[j]. */
    public static double[][] orderOnly(double[] score, DoubleUnaryOperator link) {
        double[][] p = new double[score.length][score.length];
        for (int i = 0; i < score.length; i++) {
            for (int j = 0; j < score.length; j++) {
                p[i][j] = link.applyAsDouble(score[i] - score[j]);
            }
        }
        return p;
    }
}
```

## Referee

`AxOrderOnly`: shifts every small set of scores and compares all win chances exactly; a rule using raw levels, the broken variant, must change.
