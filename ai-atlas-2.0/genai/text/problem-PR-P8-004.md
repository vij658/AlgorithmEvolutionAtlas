<!-- V1 · 2026-12-23 16:30 CST -->
# PR-P8-004 · Swap the order and see who wins

## The ask

A judge is shown two answers and says whether the first one is better. This judge, made up for the exercise, prefers an answer that gives a reason with the word because, and on a tie it keeps the one shown first. Ask it about four pairs in both orders, measure how much the first place wins beyond one half, and see what a judge that likes length does with answers people rated equal. What does asking both ways cost for 300 pairs, and what does choosing the best of four prompts by such a judge gain from noise alone?

## The walk

B-judge-bias asks each pair twice with the order swapped. A verdict counts only when the same answer wins both times; when the order decides, there is no verdict. The share of wins for the first place, minus one half, measures position bias. On pairs that people rated equal, the share of order-free wins that go to the longer answer measures length bias.

## The answer

```java
import atlas.*;
import java.util.function.BiPredicate;

public class OrderFlip {
    public static void main(String[] args) {
        // A made-up judge: it counts the word "because", and on a tie it picks the answer shown first.
        BiPredicate<String, String> firstWins = (a, b) -> count(a) >= count(b);
        String[][] pairs = {
            {"Use a set because lookups are constant time.", "Use a list."},
            {"Sort first.", "Sort first because it groups equal keys."},
            {"Cache it.", "Store it."},
            {"Retry twice.", "Back off and retry."}};
        for (String[] p : pairs) {
            System.out.println(JudgeBias.judgeBias(firstWins, p[0], p[1]));
        }
        System.out.println("position bias " + JudgeBias.positionBias(firstWins, pairs));
        BiPredicate<String, String> longer = (a, b) -> a.length() >= b.length();
        String[][] equal = {{"Yes.", "Yes, that works."}, {"It fails on an empty list.", "Empty input fails."}};
        System.out.println("longer wins " + JudgeBias.longerWins(longer, equal));
        System.out.println("noise gain from best of 4 prompts " + JudgeBias.optimism(4));
    }

    static int count(String s) {
        return s.split("because", -1).length - 1;
    }
}
```

The program prints 1, −1, 0 and 0. In the first two pairs the answer with a reason wins in both orders, so those verdicts are real. In the last two neither answer has the word, so the judge keeps whatever came first and the swap exposes it: no verdict. Asked one way only, those two would have counted as wins.

Over the eight asks the first place wins 6, so the position bias is 6 / 8 − 0.5 = 0.25 (drill DR-P8-011), and the program prints 0.25. The judge that likes length gives the longer answer every order-free win on pairs people rated equal, and the program prints 1.0 for it.

Asking both ways doubles the cost: 600 judge calls for 300 pairs (drill DR-P8-012). It is worth it, because it turns a hidden bias into visible ties.

Finally, if four prompts are equally good and each score is off by plus or minus one point, picking the highest gains 0.875 points that are pure noise (drill DR-L8a-012). Score the winner again on fresh cases before believing its lead.
