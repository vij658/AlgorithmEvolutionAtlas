---
stop: running-best
title: Running best
class: RunningBest
builds_on: accumulator
ideas: I-L0042
borrows:
status: draft
date: 2026-12-15
---

## The scene

The keypad lock from the last chapter keeps a log, and at the end of the week the building manager has 12,000 typed codes in it, each now a proper number. She wants to know the largest code anyone typed, and the first time it was typed, because the largest valid code belongs to the server room and she suspects someone has been trying it. The lock also logs the corridor temperature every hour, and since the heating broke in January she wants the warmest reading of the month too. Every January reading is below zero.

Two questions of the same shape: walk through a long row and come out holding the best item in it.

## In hand

You have The running total: a value outside the loop, a start that changes nothing, an update per item and a stop. You have One pass over the row, where that value can be a count or a pair of flags, and Assemble from digits, which turned key presses into numbers. You compare numbers with `>` and `<`. This chapter calls `Accumulator.digitCount` from The running total once, to measure a code by its length.

## First try

The largest item is the one that nothing beats. So take the items one at a time and check: is any other item bigger than this one? If none is, you have found it. It is a direct translation of the definition, and it is certainly correct. On a short row you will not notice any delay.

## The wall

Count the comparisons. In the worst order, a row that rises steadily, each item is beaten only by the one just after it, so the check runs a little further each time, and the last item has to be compared with all of them. A row of 2,000 numbers costs 2,002,999 comparisons in the run below. The manager's 12,000 codes, in that order, would cost 72,017,999 comparisons to find one number.

The obvious repair runs into a second wall. Keep a variable `best`, start it at 0 like a total, and replace it whenever an item is bigger. That works on the codes. On the January temperatures, -7, -3, -12 and -5, it answers 0: a reading of zero degrees that nobody ever took, because the start value was already better than everything in the row.

## The turn

The repair was nearly right. The running total taught you to carry one value from item to item, and here the value is the best seen so far. The update is not "add the item" but "replace it, if the item beats it". That one change makes it a running best, and one pass with one comparison per item finds the largest.

The start is where the care goes. For a total, the do-nothing start was 0. For a best, there is no number that changes nothing, so do not invent one: let the first item be the best so far, and begin the loop at the second. If you must start before any item, use the smallest number the box can hold, `Integer.MIN_VALUE`, which every real item beats.

Two small choices make the answer exact. Keep where the best is, not only its value, and you know when it happened. Use a strict `>` and the first of two equal bests stays; use `>=` and the last one wins. And the running value can be more than one item. Carry the two largest and each new item either takes the lead, pushing the leader down to second, or only beats the second. Carry the smallest and the largest together and you have the spread of the row in the same pass.

The same idea reaches further than it looks. Say you can make every total from 1 up to some reach minus one out of the numbers you have. The best reach so far is a running best that only grows: a number no larger than the reach extends it, and if the next number is too big, adding the reach itself doubles it.

## The tool

```java
public class RunningBest {
    public static long rounds;                           // comparisons made, so we can count the work

    // The first try: an item is the largest if no other item beats it. Ask that of every item.
    public static int largestByChecking(int[] xs) {
        for (int i = 0; i < xs.length; i++) {
            boolean beaten = false;
            for (int j = 0; j < xs.length && !beaten; j++) {
                rounds++;
                if (xs[j] > xs[i]) beaten = true;
            }
            if (!beaten) return xs[i];
        }
        throw new IllegalArgumentException("an empty row has no largest item");
    }

    // The trap: a best that starts at 0 has already "seen" a 0 that is not in the row.
    public static int largestStartingAtZero(int[] xs) {
        int best = 0;
        for (int x : xs) if (x > best) best = x;
        return best;
    }

    // One pass: the first item is the best so far; every later item replaces it only if it beats it.
    public static int largest(int[] xs) {
        int best = xs[0];
        for (int i = 1; i < xs.length; i++) {
            rounds++;
            if (xs[i] > best) best = xs[i];
        }
        return best;
    }

    // Where the best is, too. A strict > keeps the first of equal bests.
    public static int placeOfLargest(int[] xs) {
        int at = 0;
        for (int i = 1; i < xs.length; i++) {
            rounds++;
            if (xs[i] > xs[at]) at = i;
        }
        return at;
    }

    // The best by another measure: the code with the most digits.
    public static int mostDigits(int[] codes) {
        int best = codes[0];
        for (int i = 1; i < codes.length; i++) {
            if (Accumulator.digitCount(codes[i]) > Accumulator.digitCount(best)) best = codes[i];
        }
        return best;
    }

    // Carry a total, a smallest and a largest together; average what is left without the two ends.
    public static double averageWithoutEnds(int[] xs) {
        long total = 0;
        int low = xs[0], high = xs[0];
        for (int x : xs) {
            total += x;
            if (x < low) low = x;
            if (x > high) high = x;
        }
        return (double) (total - low - high) / (xs.length - 2);
    }

    // Keep the two largest: a new item may push the leader down to second, or only beat the second.
    public static int productOfTwoLargestLessOne(int[] xs) {
        int first = Integer.MIN_VALUE, second = Integer.MIN_VALUE;
        for (int x : xs) {
            rounds++;
            if (x > first) { second = first; first = x; }
            else if (x > second) second = x;
        }
        return (first - 1) * (second - 1);
    }

    // The two smallest prices; buy both if the money covers them, and keep the change.
    public static int changeAfterTwoCheapest(int[] prices, int money) {
        int first = Integer.MAX_VALUE, second = Integer.MAX_VALUE;
        for (int p : prices) {
            if (p < first) { second = first; first = p; }
            else if (p < second) second = p;
        }
        return first + second <= money ? money - first - second : money;
    }

    // Everyone may move up or down by at most k: the gap between the largest and smallest shrinks by up to 2k.
    public static int smallestGap(int[] xs, int k) {
        int low = xs[0], high = xs[0];
        for (int x : xs) {
            if (x < low) low = x;
            if (x > high) high = x;
        }
        return Math.max(0, high - low - 2 * k);
    }

    // The best reach so far: with what we have we can make every sum up to reach - 1; how many numbers must we add?
    public static int patchesNeeded(int[] sortedNums, int n) {
        long reach = 1;                                   // the smallest sum we cannot make yet
        int i = 0, patches = 0;
        while (reach <= n) {
            rounds++;
            if (i < sortedNums.length && sortedNums[i] <= reach) {
                reach += sortedNums[i++];                 // the next number extends what we can make
            } else {
                reach += reach;                           // add reach itself: the reach doubles
                patches++;
            }
        }
        return patches;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] codes = {4417, 7896, 1203, 7896, 5550};
        assert largest(codes) == 7896 && placeOfLargest(codes) == 1;
        int[] january = {-7, -3, -12, -5};
        assert largest(january) == -3 && largestStartingAtZero(january) == 0;   // a zero nobody measured
        int[] rising = new int[2_000];
        for (int i = 0; i < rising.length; i++) rising[i] = i;
        rounds = 0;
        assert largestByChecking(rising) == 1_999 && rounds == 2_002_999;
        rounds = 0;
        assert largest(rising) == 1_999 && rounds == 1_999;
        assert mostDigits(new int[]{42, 7896, 12345, 99999}) == 12345;
        assert averageWithoutEnds(new int[]{4000, 3000, 1000, 2000}) == 2500.0;
        assert productOfTwoLargestLessOne(new int[]{3, 4, 5, 2}) == 12;
        assert changeAfterTwoCheapest(new int[]{3, 2, 3}, 3) == 3 && changeAfterTwoCheapest(new int[]{1, 2, 2}, 3) == 0;
        assert smallestGap(new int[]{1, 3, 6}, 3) == 0 && smallestGap(new int[]{0, 10}, 2) == 6;
        assert patchesNeeded(new int[]{1, 3}, 6) == 1 && patchesNeeded(new int[]{1, 5, 10}, 20) == 2;
        rounds = 0;
        assert patchesNeeded(new int[0], 1_000_000_000) == 30 && rounds == 30;
    }

    public static void main(String[] args) {
        selfCheck();
        int[] codes = {4417, 7896, 1203, 7896, 5550};
        System.out.println("largest code " + largest(codes) + ", first typed at entry " + placeOfLargest(codes));
        System.out.println("January: warmest " + largest(new int[]{-7, -3, -12, -5}) + ", but a best that starts at 0 says "
            + largestStartingAtZero(new int[]{-7, -3, -12, -5}));
        int[] rising = new int[2_000];
        for (int i = 0; i < rising.length; i++) rising[i] = i;
        rounds = 0;
        largestByChecking(rising);
        long slow = rounds;
        rounds = 0;
        largest(rising);
        System.out.println("2,000 items: " + slow + " comparisons by checking each, " + rounds + " in one pass");
        rounds = 0;
        System.out.println("patches to reach 1,000,000,000 from nothing: "
            + patchesNeeded(new int[0], 1_000_000_000) + " in " + rounds + " rounds");
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: check whether anything beats each item | new | `RunningBest.largestByChecking` |
| The trap of starting a best at zero | new | `RunningBest.largestStartingAtZero` |
| Start at the first item; replace only when beaten | new | `RunningBest.largest` |
| Keep the place of the best, first of equals | new | `RunningBest.placeOfLargest` |
| The best by another measure | new | `RunningBest.mostDigits` |
| How many digits a number has | accumulator | `Accumulator.digitCount` |
| A total, a smallest and a largest in one pass | new | `RunningBest.averageWithoutEnds` |
| The two largest, carried together | new | `RunningBest.productOfTwoLargestLessOne` |
| The two smallest, carried together | new | `RunningBest.changeAfterTwoCheapest` |
| The spread between the ends | new | `RunningBest.smallestGap` |
| The best reach so far, and when to double it | new | `RunningBest.patchesNeeded` |

## What it costs

A running best costs one comparison per item after the first and holds one value, or two or three when you carry several bests: 1,999 comparisons for the 2,000-item row, against 2,002,999 by checking every item, and 11,999 for the manager's 12,000 codes. The reach in `patchesNeeded` at least doubles with every number added, so with nothing to start from it reaches past a billion after 30 rounds.

## Where it came from

Keeping the largest value seen so far is as old as counting and has no inventor anyone can name [label: unknown].

The trick of tracking the smallest total you cannot yet make, and doubling it when nothing you have will extend it, is widely taught with puzzles about coins and weights; who first used it is not recorded [label: unknown].

## Unlocked

- LC 330 Patching Array · anchor
- LC 598 Range Addition II · anchor
- LC 747 Largest Number At Least Twice of Others · anchor
- LC 908 Smallest Range I · anchor
- LC 1431 Kids With the Greatest Number of Candies · anchor
- LC 1464 Maximum Product of Two Elements in an Array · anchor
- LC 1491 Average Salary Excluding the Minimum and Maximum Salary · anchor
- LC 1503 Last Moment Before All Ants Fall Out of a Plank · anchor
- LC 1535 Find the Winner of an Array Game · anchor
- LC 1629 Slowest Key · anchor
- LC 1725 Number Of Rectangles That Can Form The Largest Square · anchor
- LC 1913 Maximum Product Difference Between Two Pairs · anchor
- LC 1953 Maximum Number of Weeks for Which You Can Work · anchor
- LC 2078 Two Furthest Houses With Different Colors · anchor
- LC 2114 Maximum Number of Words Found in Sentences · anchor
- LC 1708 Largest Subarray Length K · anchor
- LC 3993 Maximum Value of an Alternating Sequence · anchor
- LC 4117 Minimum Range After Sum Operations · anchor
- LC 2202 Maximize the Topmost Element After K Moves · structure
- LC 2706 Buy Two Chocolates · structure
- LC 3207 Maximum Points After Enemy Battles · structure
- LC 3282 Reach End of Array With Max Score · structure
- LC 3523 Make Array Non-decreasing · structure
- LC 3633 Earliest Finish Time for Land and Water Rides I · structure
- LC 3635 Earliest Finish Time for Land and Water Rides II · structure

## The hook

The manager has a new question, and it is not about the largest code. Which code was typed most often this week? A running best needs each code's count before it can compare anything, and the counts are not in the log; you would have to count each code by walking the whole log again, 12,000 walks of 12,000 entries. But a lock code is a whole number from 0 to 9,999. What if every possible code had its own numbered box, and each entry in the log simply added one to the box with its number?
