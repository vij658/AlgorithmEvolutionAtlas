<!-- V2 · 2026-12-23 16:06 CST -->
# B-preference-pairs · Choosing between two answers

Layer 4 · level 13 · keep or derive: KEEP

## The pressure

Tuning on good answers needs someone to write them. For a summary or an explanation that is slow, and the writers differ. A person can still say which of two drafts is better.

## The block

**Picture.** A taste test. Nobody is asked to score a cup out of a hundred; they are asked which of two cups they would drink. Many such choices reveal an order.

**Rule.** `pair = (prompt x, chosen y_c, rejected y_r)`, and the model of a rater is `P(a preferred to b) = sigmoid(s_a − s_b)`, with s_a a hidden score of answer a to the same prompt and `sigmoid(d) = 1 / (1 + e^−d)`.

**Cost.** Two answers to write and one human judgement per pair; storage of three texts.

**Breaks when.** preferences go in a circle (a over b, b over c, c over a), which no set of scores can give; or raters disagree for reasons the pair does not show.

**Unlocks.** B-reward-model, B-direct-preference-loss, B-feedback-learning.

## Logic, Fact and Story

**Logic** Only score differences enter the chance (A-order-only), so adding the same number to every score changes nothing: the scores have no zero point. The logistic curve is a modelling choice, the Bradley-Terry form, not a law about people. One pair says little; the order comes from many.

**Fact** F-S1-037: Christiano and others had people compare two short clips and learned a reward from the answers, as of 2026-12-23.

**Story** [label: documented] Christiano and others used such comparisons to train agents on tasks whose goal was hard to write down [src: src-christiano-2017].

## In numbers

Hidden scores 2 and 0 give the better answer a chance of about 0.881 of being chosen, so about one rater in eight picks the other one (drill DR-L4b-001). Scores 7 and 5 give the same 0.881.

## In code

Uses: `OrderOnly`

```java
package atlas;

import java.util.ArrayList;
import java.util.List;

/** Judgements between two answers, recorded as {chosen, rejected}. */
public class PreferencePairs {
    /** The chance that a rater prefers answer i to answer j, from hidden scores (logistic in the gap). */
    public static double[][] chances(double[] hidden) {
        return OrderOnly.orderOnly(hidden, d -> 1 / (1 + Math.exp(-d)));
    }

    /** shown[n] = the two answers a rater saw; u[n] is a uniform number in [0, 1) that the caller draws. */
    public static List<int[]> preferencePairs(int[][] shown, double[] hidden, double[] u) {
        double[][] p = chances(hidden);
        List<int[]> pairs = new ArrayList<>();
        for (int n = 0; n < shown.length; n++) {
            int a = shown[n][0];
            int b = shown[n][1];
            pairs.add(u[n] < p[a][b] ? new int[] {a, b} : new int[] {b, a});
        }
        return pairs;
    }

    /** wins[i][j] counts the pairs in which i was chosen over j. */
    public static int[][] wins(List<int[]> pairs, int answers) {
        int[][] wins = new int[answers][answers];
        for (int[] pair : pairs) {
            wins[pair[0]][pair[1]]++;
        }
        return wins;
    }
}
```

## On the shelf

No NumPy or PyTorch name. AWS pointer: the human review and evaluation features of Amazon SageMaker and Amazon Bedrock.

## Referee

`referee/BkPreferencePairs.java`: the chances against the exponential form; a shift of every score changes none; no set of scores makes a circle, while a hand table does; seeded draws within six standard deviations of the chance; wins counted once; 0.881 for both gaps and about one in eight.
