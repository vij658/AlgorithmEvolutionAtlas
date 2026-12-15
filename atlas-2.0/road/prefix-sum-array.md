---
stop: prefix-sum-array
title: Prefix sum array
class: PrefixSumArray
builds_on: one-pass-over-the-row range-by-two-prefixes
ideas: I-A0021
borrows:
status: draft
date: 2026-12-15
---

## The scene

The accountant from Range by two prefixes is back, and this time with a list. She wants the takings for every stretch of 1,001 receipts starting at receipt 1, then at receipt 2, then at receipt 3, three hundred stretches in all, to find the best hour-long window of the day. The till printed a running total after every receipt, and with a pencil the owner could answer each question with one subtraction. But the questions now go to the shop's program, and the program never kept the roll: it carried one total through the day and threw the rest away.

The 3,000 receipts are still there, amounts in cents, in the order they were rung up.

## In hand

You have Range by two prefixes, whose `RangeByTwoPrefixes.between` turns two totals into the sum of the stretch between them; this chapter calls it in almost every method. You have One pass over the row, carrying a value through a row, and rows of boxes to keep things in, from Grid of boxes and Direct-address table. Through those stops you also have The running total's `Accumulator.isEven`, which this chapter calls too.

## First try

Answer each question as it comes: walk from the first receipt of the stretch to the last and add. It is the running total, started where the stretch starts, and it gives exactly the right number every time. For the owner's single lunchtime question it was the natural thing to do.

## The wall

Three hundred stretches of 1,001 receipts each cost 300,300 additions, and almost all of them are additions the program has already made: the stretch starting at receipt 2 shares 1,000 of its 1,001 receipts with the one starting at receipt 1. Ask about every start in a day of 100,000 card payments and it is ten billion additions. And the owner's trick does not help the program, because the trick needs the totals on the roll, and the program kept only the last one.

## The turn

Keep the roll. Walk the receipts once and write the running total after every receipt into a row of its own: box i holds the sum of the first i receipts, and box 0 holds 0, the total of nothing. That one extra box at the front means every stretch, including one that starts at the first receipt, is box after its end minus box at its start: the sum of receipts from..to is p[to + 1] minus p[from], which is `RangeByTwoPrefixes.between` on two boxes.

That is a prefix sum array. It joins One pass over the row, which builds it, to Range by two prefixes, which reads it, and the price is one more row of boxes. You pay one pass once; every question after that costs one subtraction.

The row does not have to hold a sum of the items themselves. It can count the hours with no customer so far and the hours with one, so that the penalty for closing at any hour is two reads. It can add up only the even places and, in a second row, only the odd ones, so that removing an item and shifting everything after it is still two reads per side. It can count places where a rule breaks, so that a stretch is clean exactly when the count does not change across it. In a sorted row, an item's distance to everything before it is the item times how many came before, minus their prefix total.

## The tool

```java
public class PrefixSumArray {
    public static long rounds;                           // additions and lookups, so we can count the work

    // Keep the running total at every position: p[i] is the sum of the first i items, so p[0] is 0.
    public static long[] prefixes(int[] xs) {
        long[] p = new long[xs.length + 1];
        for (int i = 0; i < xs.length; i++) {
            rounds++;
            p[i + 1] = p[i] + xs[i];
        }
        return p;
    }

    // The same totals in the row's own length: out[i] is the sum of items 0..i.
    public static int[] runningSum(int[] xs) {
        int[] out = new int[xs.length];
        int total = 0;
        for (int i = 0; i < xs.length; i++) {
            total += xs[i];
            out[i] = total;
        }
        return out;
    }

    // The sum of items from..to, both included: the total up to to, minus the total before from.
    public static long rangeSum(long[] p, int from, int to) {
        rounds++;
        return RangeByTwoPrefixes.between(p[to + 1], p[from]);
    }

    // The first try: add the stretch up again for every question.
    public static long rangeSumByWalking(int[] xs, int from, int to) {
        long sum = 0;
        for (int i = from; i <= to; i++) {
            rounds++;
            sum += xs[i];
        }
        return sum;
    }

    // A shop's hours: 'Y' a customer came, 'N' nobody did. Close at hour j: pay 1 for every open hour with nobody
    // and 1 for every closed hour someone came. Prefix counts give every j at once; return the earliest best.
    public static int bestClosingHour(String hours) {
        int n = hours.length();
        int[] emptyBefore = new int[n + 1], busyBefore = new int[n + 1];
        for (int i = 0; i < n; i++) {
            emptyBefore[i + 1] = emptyBefore[i] + (hours.charAt(i) == 'N' ? 1 : 0);
            busyBefore[i + 1] = busyBefore[i] + (hours.charAt(i) == 'Y' ? 1 : 0);
        }
        int best = 0;
        long bestPenalty = Long.MAX_VALUE;
        for (int j = 0; j <= n; j++) {
            long penalty = emptyBefore[j] + RangeByTwoPrefixes.between(busyBefore[n], busyBefore[j]);
            if (penalty < bestPenalty) { bestPenalty = penalty; best = j; }
        }
        return best;
    }

    // For each item of a sorted row: the sum of its distances to every other item, from two prefix totals.
    public static long[] distanceSums(int[] sorted) {
        int n = sorted.length;
        long[] p = prefixes(sorted), out = new long[n];
        for (int i = 0; i < n; i++) {
            long x = sorted[i];
            long left = x * i - p[i];                                           // the i items before are all <= x
            long right = RangeByTwoPrefixes.between(p[n], p[i + 1]) - x * (n - 1 - i);   // the rest are all >= x
            out[i] = left + right;
        }
        return out;
    }

    // Removing item i shifts everything after it by one, so even places after i become odd ones.
    // Keep two prefix rows, one over even places and one over odd ones, and count the fair removals.
    public static int fairRemovals(int[] xs) {
        int n = xs.length;
        long[] even = new long[n + 1], odd = new long[n + 1];
        for (int i = 0; i < n; i++) {
            even[i + 1] = even[i] + (Accumulator.isEven(i) ? xs[i] : 0);
            odd[i + 1] = odd[i] + (Accumulator.isEven(i) ? 0 : xs[i]);
        }
        int fair = 0;
        for (int i = 0; i < n; i++) {
            long evenAfter = even[i] + RangeByTwoPrefixes.between(odd[n], odd[i + 1]);
            long oddAfter = odd[i] + RangeByTwoPrefixes.between(even[n], even[i + 1]);
            if (evenAfter == oddAfter) fair++;
        }
        return fair;
    }

    // A stretch is "special" if every neighbouring pair in it has one even and one odd number.
    // Mark the places where a pair breaks the rule; a stretch is special if it holds no mark.
    public static boolean[] specialStretches(int[] xs, int[][] queries) {
        int n = xs.length;
        int[] breaks = new int[n];                       // breaks[i]: marks among pairs ending at 1..i
        for (int i = 1; i < n; i++) {
            boolean same = Accumulator.isEven(xs[i]) == Accumulator.isEven(xs[i - 1]);
            breaks[i] = breaks[i - 1] + (same ? 1 : 0);
        }
        boolean[] out = new boolean[queries.length];
        for (int q = 0; q < queries.length; q++) out[q] = breaks[queries[q][1]] - breaks[queries[q][0]] == 0;
        return out;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] receipts = new int[3_000];
        for (int i = 0; i < receipts.length; i++) receipts[i] = 500 + (i * 911) % 4_000;   // amounts in cents
        rounds = 0;
        long walked = 0;
        for (int q = 0; q < 300; q++) walked += rangeSumByWalking(receipts, q, q + 1_000);
        assert rounds == 300_300;
        rounds = 0;
        long[] p = prefixes(receipts);
        long fromTable = 0;
        for (int q = 0; q < 300; q++) fromTable += rangeSum(p, q, q + 1_000);
        assert rounds == 3_300 && fromTable == walked;
        assert java.util.Arrays.equals(runningSum(new int[]{3, 1, 4, 1, 5}), new int[]{3, 4, 8, 9, 14});
        long[] q = prefixes(new int[]{3, 1, 4, 1, 5});
        assert rangeSum(q, 1, 3) == 6 && rangeSum(q, 0, 4) == 14 && rangeSum(q, 2, 2) == 4;
        assert bestClosingHour("YYNY") == 2 && bestClosingHour("NNNN") == 0 && bestClosingHour("YYYY") == 4;
        assert java.util.Arrays.equals(distanceSums(new int[]{1, 4, 6, 8}), new long[]{15, 9, 9, 13});
        assert fairRemovals(new int[]{2, 1, 6, 4}) == 1 && fairRemovals(new int[]{1, 1, 1}) == 3;
        boolean[] s = specialStretches(new int[]{4, 3, 1, 6}, new int[][]{{0, 1}, {0, 2}, {2, 3}});
        assert s[0] && !s[1] && s[2];
    }

    public static void main(String[] args) {
        selfCheck();
        int[] receipts = new int[3_000];
        for (int i = 0; i < receipts.length; i++) receipts[i] = 500 + (i * 911) % 4_000;
        rounds = 0;
        for (int q = 0; q < 300; q++) rangeSumByWalking(receipts, q, q + 1_000);
        long slow = rounds;
        rounds = 0;
        long[] p = prefixes(receipts);
        for (int q = 0; q < 300; q++) rangeSum(p, q, q + 1_000);
        System.out.println("300 questions of 1,001 receipts: " + slow + " additions by walking, " + rounds + " with a prefix row");
        System.out.println("receipts 1,000 to 2,000: " + rangeSum(p, 999, 1_999) + " cents");
        System.out.println("close the YYNY shop after hour " + bestClosingHour("YYNY"));
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| Keep the running total at every position, with a 0 in front | new | `PrefixSumArray.prefixes` |
| Running totals in the row's own length | new | `PrefixSumArray.runningSum` |
| Any stretch from two boxes | new | `PrefixSumArray.rangeSum` |
| Two totals, one subtraction | range-by-two-prefixes | `RangeByTwoPrefixes.between` |
| The first try: add the stretch again for every question | new | `PrefixSumArray.rangeSumByWalking` |
| Two counting rows, every closing hour priced at once | new | `PrefixSumArray.bestClosingHour` |
| Distances to all others in a sorted row | new | `PrefixSumArray.distanceSums` |
| Separate prefix rows for even and odd places | new | `PrefixSumArray.fairRemovals` |
| Even or odd from the remainder after dividing by two | accumulator | `Accumulator.isEven` |
| Prefix counts of broken pairs | new | `PrefixSumArray.specialStretches` |

## What it costs

Building the prefix row costs one addition per item and one box per item plus one. After that, any stretch is one subtraction. In the run, the 300 questions cost 3,300 steps in all, 3,000 to build the row and 300 to answer, against 300,300 additions by walking each stretch. A day of 100,000 payments with a question for every start would cost about 200,000 steps instead of ten billion. The row of totals is kept in `long`, since the takings of a busy day pass what an `int` holds.

## Where it came from

Running totals written beside each entry are the running balance of bookkeeping, far older than computers, and nobody is credited with the idea of keeping all of them to answer questions about stretches [label: unknown].

In computing, the operation that turns a row into its running totals is called a prefix sum or scan. Guy Blelloch studied it as a basic building block for parallel machines, showing how to compute it with many processors at once [label: documented] [src: G. E. Blelloch, "Prefix Sums and Their Applications", Carnegie Mellon technical report, 1990].

## Unlocked

- LC 303 Range Sum Query - Immutable · anchor
- LC 1480 Running Sum of 1d Array · anchor
- LC 1352 Product of the Last K Numbers · structure
- LC 1906 Minimum Absolute Difference Queries · structure
- LC 2438 Range Product Queries of Powers · structure
- LC 2439 Minimize Maximum of Array · structure
- LC 2483 Minimum Penalty for a Shop · structure
- LC 3179 Find the N-th Value After K Seconds · structure
- LC 3361 Shift Distance Between Two Strings · structure
- LC 3494 Find the Minimum Amount of Time to Brew Potions · structure
- LC 3546 Equal Sum Grid Partition I · structure
- LC 3756 Concatenate Non-Zero Digits and Multiply by Sum II · structure
- LC 3919 Minimum Cost to Move Between Indices · structure
- LC 3969 Valid Subarrays With Matching Sum Digits I · structure
- LC 3998 Transform Binary String Using Subsequence Sort · structure
- LC 4026 Maximum Gap Between Stations · structure
- LC 1013 Partition Array Into Three Parts With Equal Sum · constraint
- LC 1664 Ways to Make a Fair Array · constraint
- LC 1685 Sum of Absolute Differences in a Sorted Array · constraint
- LC 2256 Minimum Average Difference · constraint
- LC 2391 Minimum Amount of Time to Collect Garbage · constraint
- LC 2559 Count Vowel Strings in Ranges · constraint
- LC 3152 Special Array II · constraint
- LC 3427 Sum of Variable Length Subarrays · constraint
- LC 3540 Minimum Time to Visit All Houses · constraint

## The hook

Look at the box numbers in this chapter: p[to + 1], p[from], even places and odd places, the place after i. None of them was a fixed number; each was worked out by arithmetic from another box number, and getting that arithmetic one off would have quietly lost a receipt. Box numbers are numbers, and plenty of jobs are mostly this arithmetic: reading a row backwards, laying a grid out as one long row, shuffling the first half of a row in between the second. How do you work out where to read and where to write, and trust it at the edges?
