---
stop: subarrays-with-product-less-than-k
title: Subarrays with product less than K
class: SubarraysWithProductLessThanK
builds_on: variable-size-sliding-window
ideas: I-A0014
borrows:
status: draft
date: 2026-12-15
---

## The scene

The club's fundraising card game deals one long row of cards for the whole season, 300,000 of them, each showing a multiplier: a 1 six times in ten, otherwise a 2, 3, 4 or 5. A player may claim any run of cards in a row. A run wins a small prize when its cards multiply to less than a million, and the organisers need to know how many winning runs the season's row holds, so they can buy enough prizes. The rules sheet has two more lines: a run is safe when its total times its number of cards is under 10,000, and the jackpot goes to the shortest run whose cards add up to 60 or more.


## In hand

From Variable-size sliding window: two ends that only ever move forward. The right end grows the window one card at a time, and while the window breaks the rule the left end is pulled in. It found the shortest run that reached a target sum, with each card entering once and leaving once.


## First try

Try every start. From each card, multiply cards in one at a time and count runs until the product reaches a million. A product only grows as a run widens, so each start can stop there: on the season's row that counts 8,780,981 winning runs in 9,080,962 multiplications.


## The wall

The first try's cost is the length of the winning runs, and that is set by the prize line, not by the row. With so many 1s, runs stay under a million for about 29 cards on average. Raise the line to a million million and runs stay winning for about 58 cards: 17,764,221 multiplications for 17,464,268 runs. Every start redoes almost all the multiplying its neighbour just did.


## The turn

Keep one window. Grow its right end one card at a time, multiplying the card in. While the product is a million or more, divide the leftmost card out and pull the left end on; narrowing a run can only lower its product, so the left end never needs to go back. Once the product is under a million, every run that ends at the right end and starts anywhere from the left end onward wins, and there are right − left + 1 of them, so add that many at once. Each card is multiplied in once and divided out at most once. The safe rule works the same way: a run's total times its length rises as it widens and falls as it narrows, so the same window counts the safe runs.


## The tool

```java
public class SubarraysWithProductLessThanK {
    public static long steps;                            // cards multiplied in or divided out

    // The season's row of cards, each from 1 to 5; most are 1s.
    public static int[] cards(int n, long seed) {
        int[] c = new int[n];
        long x = seed;
        for (int i = 0; i < n; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            int r = (int) ((x >>> 33) % 10);
            c[i] = r < 6 ? 1 : r - 4;                    // 1 six times in ten, then 2, 3, 4, 5 once each
        }
        return c;
    }

    // The first try: from every start, multiply cards in until the product reaches k.
    // Products only grow as a run widens, so each start can stop there.
    public static long countByTryingEachStart(int[] c, long k) {
        long count = 0;
        for (int left = 0; left < c.length; left++) {
            long product = 1;
            for (int right = left; right < c.length; right++) {
                product *= c[right];
                steps++;
                if (product >= k) break;
                count++;
            }
        }
        return count;
    }

    // The turn: grow the right end one card at a time; while the product is k or more, divide the left card out
    // and move the left end on. Every run ending at the right end and starting at or after the left end is under k,
    // and there are right - left + 1 of them.
    public static long count(int[] c, long k) {
        if (k <= 1) return 0;                            // every product is at least 1
        long count = 0, product = 1;
        int left = 0;
        for (int right = 0; right < c.length; right++) {
            product *= c[right];
            steps++;
            while (product >= k) {
                product /= c[left++];
                steps++;
            }
            count += right - left + 1;
        }
        return count;
    }

    // The same window for the "score" rule: a run's total times its length must stay under k.
    // Widening raises both, narrowing lowers both, so the left end still only moves forward.
    public static long countScoreBelow(int[] c, long k) {
        long count = 0, total = 0;
        int left = 0;
        for (int right = 0; right < c.length; right++) {
            total += c[right];
            steps++;
            while (left <= right && total * (right - left + 1) >= k) {
                total -= c[left++];
                steps++;
            }
            count += right - left + 1;
        }
        return count;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] c = cards(300_000, 713_2026L);
        steps = 0; long tried = countByTryingEachStart(c, 1_000_000); long triedSteps = steps;
        steps = 0; long windowed = count(c, 1_000_000); long windowSteps = steps;
        steps = 0; long safe = countScoreBelow(c, 10_000); long safeSteps = steps;
        steps = 0; long triedBig = countByTryingEachStart(c, 1_000_000_000_000L); long triedBigSteps = steps;
        steps = 0; long windowedBig = count(c, 1_000_000_000_000L); long windowBigSteps = steps;
        int jackpot = VariableSizeSlidingWindow.shortestAtLeast(c, 60);
        assert tried == 8_780_981 && windowed == tried;
        assert triedSteps == 9_080_962 && windowSteps == 599_981;
        assert triedBig == 17_464_268 && windowedBig == triedBig;
        assert triedBigSteps == 17_764_221 && windowBigSteps == 599_953;
        assert safe == 21_100_240 && safeSteps == 599_931;
        assert jackpot == 17;
        assert count(new int[] {10, 5, 2, 6}, 100) == 8 && countByTryingEachStart(new int[] {10, 5, 2, 6}, 100) == 8;
        assert count(new int[] {1, 2, 3}, 0) == 0;
        assert countScoreBelow(new int[] {2, 1, 4, 3, 5}, 10) == 6;
        assert countScoreBelow(new int[] {1, 1, 1}, 5) == 5;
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
| The season's row of cards | new | `SubarraysWithProductLessThanK.cards` |
| The first try: multiply in from every start | new | `SubarraysWithProductLessThanK.countByTryingEachStart` |
| One window that grows and shrinks, counting the runs that end at its right | new | `SubarraysWithProductLessThanK.count` |
| The same window for total times length | new | `SubarraysWithProductLessThanK.countScoreBelow` |
| The jackpot: the shortest run that adds up to 60 | variable-size-sliding-window | `VariableSizeSlidingWindow.shortestAtLeast` |


## What it costs

The window takes about two steps per card whatever the prize line: 599,981 steps under a million and 599,953 under a million million, against 9,080,962 and 17,764,221 for the first try, with the same counts. The safe rule's 21,100,240 runs take 599,931 steps. The jackpot is a run of 17 cards. Space is a few numbers, and the product never grows past the line times the largest card.


## Where it came from

Counting the runs that end at each right end, and adding them all at once while two pointers slide forward, is a standard counting trick in programming contest training material and interview preparation; I do not know who first used it. [label: unknown]

Using a running product instead of a running sum works because every card is at least 1, so the product never falls when a card joins; with zeros or fractions it would, and the window would no longer be safe to slide. [label: folklore]


## Unlocked

- LC 713 Subarray Product Less Than K · anchor
- LC 2302 Count Subarrays With Score Less Than K · structure


## The hook

At the season's end the knockout bracket is pinned on the clubhouse wall as a tree, the final at the top and each match splitting into the two that fed it. A pillar stands to its left, so from the door you see only the rightmost name on each row. Which names are those? A walk of the whole tree that visits every node once is in hand. Can it pick out the last node of each level along the way?
