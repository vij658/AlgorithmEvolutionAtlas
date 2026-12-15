---
stop: range-by-two-prefixes
title: Range by two prefixes
class: RangeByTwoPrefixes
builds_on: accumulator
ideas: I-L0029
borrows:
status: draft
date: 2026-12-15
---

## The scene

The shop's till prints more than the final total. After every receipt it prints the running total on the roll, so by six o'clock the roll is a long column of three thousand growing numbers. The owner's accountant calls with a question: how much came in between receipt 1,000 and receipt 2,000? That was the lunchtime rush, and the accountant wants to know whether staying open through lunch pays.

The owner unrolls the paper. Next to receipt 999 the roll says 18,061.15. Next to receipt 2,000 it says 54,123.30. She stares at the two numbers for a moment, and then she sees it. Everything up to receipt 2,000 is the lunchtime money plus everything before it. Take away everything before it and only the lunchtime money is left: 36,062.15, read off the roll with one subtraction and no adding at all.

## In hand

You have The running total: one variable outside the loop, a start that changes nothing, and one update per round. From the same stop you have parity, `Accumulator.isEven`, which this chapter calls when it needs to know whether a number is even. You also have the plain subtraction you learned before any of this, and that turns out to be the other half of the idea.

## First try

Do what you did at closing time: set a total to zero, walk from receipt 1,000 to receipt 2,000, and add each amount. It is the running total from the last stop, started in the middle of the row instead of at the front. It gives the right answer, it is easy to trust, and for a single question it is perfectly fine.

## The wall

The trouble is that questions come in crowds. The accountant asks about lunch, then about the morning, then about every hour of the day, then about every hour of every day this month. A stretch of a thousand receipts costs a thousand additions, so three hundred such questions cost about 300,300 additions, and every one of them adds numbers that the roll had already added once.

Numbers make the wall steeper still. Count the odd numbers from 0 to 1,000,000,000 by walking and the loop runs 1,000,000,001 rounds to say 500,000,000. Or take a row and ask at which places you could cut it so that the left part's total is at least the right part's. Adding both sides again at every cut, a row of 2,000 items takes 3,998,000 rounds; a row of 100,000 items would take about ten billion. A last trap hides in the size of the totals. Thirty thousand items of 100,000 each add up to three billion, and an `int` stops at 2,147,483,647: the int total comes back as -1,294,967,296, with no warning.

## The turn

What the owner noticed is that a total up to a point already contains every shorter total that starts at the front. The money between receipt a and receipt b is the total up to b with the total up to just before a taken away. Two prefixes, one subtraction. The stretch was never something new to add up; it was the difference between two things the running total had already written down.

That is the whole idea, and it joins your two oldest tools. The accumulator gives you the total up to any point, and subtraction cuts away the part you do not want. Watch the edge: the second total is the one just before the stretch starts, not the one at its start, or you lose the first receipt.

The same trick works whenever "the total up to n" has a formula. The odd numbers among 1 to n come one in every pair, so there are (n + 1) / 2 of them; the odd numbers from 3 to 7 are the ones up to 7 minus the ones up to 2, which is 4 minus 1, three. And it works when you cut a row in two: keep a running total of the left part, and the right part is the whole total minus that, so each cut costs one subtraction instead of a walk. Keep the totals in a `long`, which holds numbers up to about nine billion billion, and three billion is no longer a problem.

## The tool

```java
public class RangeByTwoPrefixes {
    public static long rounds;                           // loop rounds, so we can count the work

    // The heart of the chapter: the stretch from a to b is the total up to b minus the total up to just before a.
    public static long between(long totalUpToEnd, long totalBeforeStart) {
        return totalUpToEnd - totalBeforeStart;
    }

    // How many odd numbers there are among 1, 2, ..., n (n >= -1). Every pair (1,2), (3,4), ... holds one.
    public static int oddsUpTo(int n) {
        return (n + 1) / 2;
    }

    // Count the odd numbers from low to high (0 <= low <= high): two totals, one subtraction, no loop.
    public static int countOdds(int low, int high) {
        return (int) between(oddsUpTo(high), oddsUpTo(low - 1));
    }

    // The first try: look at every number in the stretch.
    public static int countOddsByWalking(int low, int high) {
        int count = 0;
        for (int x = low; x <= high; x++) {
            rounds++;
            if (!Accumulator.isEven(x)) count++;
        }
        return count;
    }

    // The total of a row, kept in a long so it cannot wrap.
    public static long total(int[] nums) {
        long sum = 0;
        for (int x : nums) {
            rounds++;
            sum += x;
        }
        return sum;
    }

    // The same total in an int, to show the wrap: it is only right while the total stays under 2,147,483,647.
    public static int intTotal(int[] nums) {
        int sum = 0;
        for (int x : nums) sum += x;
        return sum;
    }

    // Count the places to cut the row (at least one item on each side) where the left part's total is at least the right part's.
    public static int waysToSplit(int[] nums) {
        long all = total(nums);
        long left = 0;                                    // the running total up to the cut
        int ways = 0;
        for (int i = 0; i < nums.length - 1; i++) {
            rounds++;
            left += nums[i];
            long right = between(all, left);              // everything minus the part up to the cut
            if (left >= right) ways++;
        }
        return ways;
    }

    // The first try for the same question: add up both sides again at every cut.
    public static int waysToSplitByAdding(int[] nums) {
        int ways = 0;
        for (int cut = 0; cut < nums.length - 1; cut++) {
            long left = 0, right = 0;
            for (int i = 0; i < nums.length; i++) {
                rounds++;
                if (i <= cut) left += nums[i]; else right += nums[i];
            }
            if (left >= right) ways++;
        }
        return ways;
    }

    // Count the cuts where the left total minus the right total is even.
    public static int evenDifferenceCuts(int[] nums) {
        long all = total(nums);
        long left = 0;
        int cuts = 0;
        for (int i = 0; i < nums.length - 1; i++) {
            rounds++;
            left += nums[i];
            long difference = left - between(all, left);
            if (Accumulator.isEven((int) (difference % 2))) cuts++;
        }
        return cuts;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert between(5_412_330, 1_806_115) == 3_606_215;                 // the till roll: receipts 1,000 to 2,000
        assert countOdds(3, 7) == 3 && countOdds(8, 10) == 1 && countOdds(0, 0) == 0;
        assert countOdds(4, 4) == 0 && countOdds(5, 5) == 1;
        rounds = 0;
        assert countOddsByWalking(3, 7) == 3 && rounds == 5;
        assert countOdds(0, 1_000_000_000) == 500_000_000;
        assert waysToSplit(new int[]{5, -2, 4, 1}) == 2;
        assert waysToSplitByAdding(new int[]{5, -2, 4, 1}) == 2;
        int[] big = new int[30_000];
        for (int i = 0; i < big.length; i++) big[i] = 100_000;
        assert intTotal(big) == -1_294_967_296;                            // three billion does not fit in an int
        assert total(big) == 3_000_000_000L;
        int[] row = new int[2_000];
        for (int i = 0; i < row.length; i++) row[i] = (i % 7) - 3;
        rounds = 0;
        int slow = waysToSplitByAdding(row);
        assert rounds == 3_998_000;
        rounds = 0;
        int fast = waysToSplit(row);
        assert rounds == 3_999 && fast == slow;
        assert evenDifferenceCuts(new int[]{3, 5, 2}) == 2;
        assert evenDifferenceCuts(new int[]{1, 2, 4}) == 0;
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("receipts 1,000 to 2,000: " + between(5_412_330, 1_806_115) + " cents");
        System.out.println("odd numbers from 3 to 7: " + countOdds(3, 7));
        rounds = 0;
        int walked = countOddsByWalking(0, 1_000_000_000);
        System.out.println("odd numbers from 0 to 1,000,000,000: " + countOdds(0, 1_000_000_000)
            + " (walking: " + walked + " after " + rounds + " rounds)");
        int[] big = new int[30_000];
        for (int i = 0; i < big.length; i++) big[i] = 100_000;
        System.out.println("30,000 items of 100,000: int total " + intTotal(big) + ", long total " + total(big));
        int[] row = new int[2_000];
        for (int i = 0; i < row.length; i++) row[i] = (i % 7) - 3;
        rounds = 0;
        int slow = waysToSplitByAdding(row);
        long slowRounds = rounds;
        rounds = 0;
        int fast = waysToSplit(row);
        System.out.println("2,000 items: " + slow + " good cuts by adding again (" + slowRounds + " rounds), "
            + fast + " with two totals (" + rounds + " rounds)");
        System.out.println("even-difference cuts: [3,5,2] " + evenDifferenceCuts(new int[]{3, 5, 2})
            + ", [1,2,4] " + evenDifferenceCuts(new int[]{1, 2, 4}));
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| A stretch is the total up to its end minus the total up to just before its start | new | `RangeByTwoPrefixes.between` |
| The total up to n given by a formula: one odd number in every pair | new | `RangeByTwoPrefixes.oddsUpTo` |
| Odd numbers in a stretch from two formula totals | new | `RangeByTwoPrefixes.countOdds` |
| The first try: walk the stretch and look at every number | new | `RangeByTwoPrefixes.countOddsByWalking` |
| Even or odd from the remainder after dividing by two | accumulator | `Accumulator.isEven` |
| The whole row's total, kept in a long so it cannot wrap | new | `RangeByTwoPrefixes.total` |
| The same total in an int, to show where it wraps | new | `RangeByTwoPrefixes.intTotal` |
| A running left total and the right part by subtraction, one pass | new | `RangeByTwoPrefixes.waysToSplit` |
| The first try at cutting: add both sides again at every cut | new | `RangeByTwoPrefixes.waysToSplitByAdding` |
| Is the difference between the two parts even? | new | `RangeByTwoPrefixes.evenDifferenceCuts` |

## What it costs

Counting odd numbers between two bounds is now two divisions and a subtraction, whatever the bounds: the walk took 1,000,000,001 rounds for the same answer. Cutting the row costs one pass for the whole total and one pass for the cuts. On the 2,000-item row in the run that is 3,999 rounds against 3,998,000 for adding again at every cut, and both find the same 285 good cuts. At 100,000 items it is about 200,000 rounds against about ten billion. The memory is two `long` variables and a counter, the same for any length.

## Where it came from

Reading the sum of a stretch as the difference of two running totals is as old as ledgers with a running balance: the money that came in during March is the balance at the end of March minus the balance at the end of February. Who first wrote it down as a method is not recorded [label: unknown].

The idea has a famous two-dimensional cousin. Franklin Crow stored, for every point of a picture, the total of everything above and to the left of it, so that the sum over any rectangle could be read with a few additions and subtractions; he used it to blur textures quickly in computer graphics [label: documented] [src: F. C. Crow, "Summed-area tables for texture mapping", SIGGRAPH 1984].

## Unlocked

- LC 1523 Count Odd Numbers in an Interval Range · anchor
- LC 2270 Number of Ways to Split Array · constraint
- LC 3432 Count Partitions with Even Sum Difference · constraint

## The hook

Look again at the last method. The left part minus the right part is twice the left part minus the whole, and twice anything is even, so whether a cut works depends only on whether the whole total is even. For [3, 5, 2] the total is 10, so both cuts work; for [1, 2, 4] it is 7, so none does. The answer needed only the remainder of the total after dividing by two, not the total itself. Totals keep growing past what a box can hold, and many questions only ask for a remainder at the end. Could you keep only the remainders all the way through, and still be sure the remainder at the end is right?
