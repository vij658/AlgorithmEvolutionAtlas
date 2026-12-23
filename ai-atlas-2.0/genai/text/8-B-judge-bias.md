<!-- V1 · 2026-12-23 15:56 CST -->
# B-judge-bias · The errors of a model judge

Layer 8 · level 17 · keep or derive: DERIVE

## The pressure

Swap the two answers shown to a judge and the winner can change. A prompt tuned to please that judge then gains points that no reader would give.

## The block

**Picture.** A taster who favours whichever cup comes first. Serve every pair in both orders, and count a win only if it follows the cup.

**Rule.** `verdict(a,b) = a if a wins as (a,b) and as (b,a); b likewise; else none`. `position bias = share of first-place wins over both orders − 1/2`. Among equal-quality pairs, the share won by the longer answer should be near 1/2.

**Cost.** two judge calls per pair.

**Breaks when.** the bias does not depend on order, such as a taste for length or for the judge model's own style: swapping leaves it in place, so measure it on pairs people rated.

**Unlocks.** none yet.

## Logic, Fact and Story

**Logic** A judge that only follows position picks the first answer both ways, so the two verdicts disagree and are dropped. A judge that follows the answer picks the same one both ways and survives. From B-model-judge the judge is a noisy score, and A-proxy-overstates says the winner of a noisy score is flattered: the more prompts you try against it, the larger the gap between its score and the truth. So confirm the chosen prompt on human labels it was not chosen with.

**Fact** F-S2-078: Zheng and others examined position, verbosity and self-enhancement bias in model judges, as of 2026-12-23.

**Story** [label: documented] The 2023 paper that proposed such judges also studied these faults and offered fixes for some of them [src: src-zheng-2023].

## In numbers

Take equally good prompts whose measured score is off by +1 or −1 with equal chance. One prompt gains nothing on average; the best of two gains 0.5; the best of four gains 0.875, all of it noise (drill DR-L8a-012).

## In code

Uses: `ProxyOverstates`

```java
package atlas;

import java.util.function.BiPredicate;

/** Tests and repairs for a judge that compares two answers. */
public class JudgeBias {
    /** Asks in both orders: 1 if a wins both, -1 if b wins both, 0 (no verdict) if the order decided. */
    public static int judgeBias(BiPredicate<String, String> firstWins, String a, String b) {
        boolean forward = firstWins.test(a, b);
        boolean backward = firstWins.test(b, a);
        if (forward == backward) {
            return 0;
        }
        return forward ? 1 : -1;
    }

    /** Share of verdicts for the first place, both orders of every pair, minus one half. */
    public static double positionBias(BiPredicate<String, String> firstWins, String[][] pairs) {
        int first = 0;
        for (String[] p : pairs) {
            first += firstWins.test(p[0], p[1]) ? 1 : 0;
            first += firstWins.test(p[1], p[0]) ? 1 : 0;
        }
        return (double) first / (2 * pairs.length) - 0.5;
    }

    /** On pairs that people rate equal and that differ in length: share of order-free wins of the longer. */
    public static double longerWins(BiPredicate<String, String> firstWins, String[][] equalPairs) {
        int longer = 0;
        int decided = 0;
        for (String[] p : equalPairs) {
            int verdict = judgeBias(firstWins, p[0], p[1]);
            if (verdict != 0 && p[0].length() != p[1].length()) {
                decided++;
                longer += (verdict > 0) == (p[0].length() > p[1].length()) ? 1 : 0;
            }
        }
        return (double) longer / decided;
    }

    /** Expected gain that is pure noise when the best of k equally good prompts is picked by score. */
    public static double optimism(int k) {
        int[][] noise = new int[k][];
        java.util.Arrays.fill(noise, new int[] {-1, 1});
        return ProxyOverstates.proxyOverstates(new int[k], noise);
    }
}
```

## On the shelf

No NumPy or PyTorch name. On AWS: a judge in Amazon Bedrock evaluations needs the same swap and length tests.

## Referee

none: cited
