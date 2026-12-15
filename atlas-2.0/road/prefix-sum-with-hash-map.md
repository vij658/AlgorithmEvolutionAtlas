---
stop: prefix-sum-with-hash-map
title: Prefix sum with hash map
class: PrefixSumWithHashMap
builds_on: prefix-sum-array linked-list
ideas: I-A0022 I-A0023
borrows:
status: draft
date: 2026-12-15
---

## The scene

The accountant downstairs keeps the warehouse's takings as a row of figures, one per delivery, in the order the lorries came through the gate. Most are positive, the fee for unloading. Some are negative: a damaged pallet refunded, a late lorry's fee waived. This week's row has 5,000 figures.

The owner has been told by the bank that any run of deliveries, back to back, whose fees add up to exactly $1,000 earns a small rebate, once per run. So the question is not one sum but a count: how many stretches of the row, starting anywhere and ending anywhere after, add up to exactly 1,000? Next week's row will be longer, and the week after that longer still.

## In hand

From Prefix sum array you have the running total at every place: box i holds the sum of the first i figures, box 0 holds 0, and `PrefixSumArray.rangeSum` turns two boxes into the sum of the stretch between them with one subtraction. From Linked list you have the table with a short list in every box, which stores a number against a key and finds it again in about one look, and from the same stop you have its first use, the two-sum trick: walk the row once and, at each number, ask the table whether its partner has already gone by. This chapter calls `PrefixSumArray.prefixes` and `rangeSum`, and `StopLinkedList.newTable`, `get` and `put`.

## First try

The running totals make every stretch cheap. Build them once, then try every start and every end after it, take one subtraction for each pair, and count the pairs whose stretch comes to exactly 1,000. No stretch is added up figure by figure; each costs one look into the totals. For a few hundred deliveries it is instant.

## The wall

Each pair is cheap, but there are a lot of pairs. A row of 5,000 figures has 5,000 × 5,001 ÷ 2 = 12,502,500 stretches, so this week's count costs twelve and a half million subtractions to find 113 of them. A row of 100,000 figures has 5,000,050,000 stretches. The running totals took the work inside each stretch away, but the number of stretches grows with the square of the row.

The negative figures shut the obvious shortcut too. If every fee were positive, a stretch that had already passed 1,000 could only grow by going further, so you could stop. With refunds in the row, a stretch at 1,200 may come back down to 1,000 three deliveries later.

## The turn

Look at one place in the row, with running total S. A stretch that ends here adds up to 1,000 exactly when the running total just before it started was S minus 1,000. So the question "how many stretches ending here add up to 1,000?" is really "how many earlier places had a running total of exactly S minus 1,000?"

That is the two-sum question again, one level up. In two-sum you walked the row and asked the table whether the partner of this number had gone by. Here you walk the row of running totals and ask the table how many times the partner total, S minus 1,000, has gone by. So the table holds a count for each running total seen so far. At each place, look up S minus 1,000 and add its count to the answer, then add one to the count of S. Start the table with the total 0 seen once, the running total of nothing, so that stretches starting at the very first delivery are counted too.

One pass, one lookup and one update per delivery, and the negative figures do not matter at all: the method never asks whether a stretch is growing, only whether its two ends differ by 1,000. The same table answers relatives of the question. Store the first place each total appeared, not how many times, and you get the longest stretch with a given sum. Turn every figure into 1 or -1 and look for a sum of 0, and you get the longest stretch with as many of one kind as the other.

## The tool

```java
public class PrefixSumWithHashMap {
    public static long looks;                          // stretches tried or table lookups, so we can count the work

    // The first try: every start and every end, one subtraction each from the running totals.
    public static int countByPairs(int[] xs, long k) {
        long[] p = PrefixSumArray.prefixes(xs);
        int found = 0;
        for (int from = 0; from < xs.length; from++) {
            for (int to = from; to < xs.length; to++) {
                looks++;
                if (PrefixSumArray.rangeSum(p, from, to) == k) found++;
            }
        }
        return found;
    }

    // The turn: walk once, keeping a table of how often each running total has appeared.
    // Stretches ending here with sum k = earlier running totals equal to (total here - k).
    public static int count(int[] xs, long k) {
        StopLinkedList.Entry[] seen = StopLinkedList.newTable(2 * xs.length + 1);
        StopLinkedList.put(seen, 0, 1);                // the total of nothing, seen once before the row starts
        long total = 0;
        int found = 0;
        for (int x : xs) {
            looks++;
            total += x;
            found += StopLinkedList.get(seen, total - k, 0);
            StopLinkedList.put(seen, total, StopLinkedList.get(seen, total, 0) + 1);
        }
        return found;
    }

    // The longest stretch adding up to k: keep the first place each running total appeared, not a count.
    public static int longest(int[] xs, long k) {
        StopLinkedList.Entry[] first = StopLinkedList.newTable(2 * xs.length + 1);
        StopLinkedList.put(first, 0, 0);               // total 0 before the first item, at place 0
        long total = 0;
        int best = 0;
        for (int i = 0; i < xs.length; i++) {
            looks++;
            total += xs[i];
            int start = StopLinkedList.get(first, total - k, -1);
            if (start >= 0 && i + 1 - start > best) best = i + 1 - start;
            if (StopLinkedList.get(first, total, -1) < 0) StopLinkedList.put(first, total, i + 1);
        }
        return best;
    }

    // Contiguous Array: the longest stretch with as many 0s as 1s. Count a 1 as +1 and a 0 as -1; look for sum 0.
    public static int longestBalanced(int[] bits) {
        int[] signed = new int[bits.length];
        for (int i = 0; i < bits.length; i++) signed[i] = bits[i] == 1 ? 1 : -1;
        return longest(signed, 0);
    }

    // Count Number of Nice Subarrays: stretches with exactly k odd numbers. Odd counts 1, even counts 0.
    public static int stretchesWithOdd(int[] nums, int k) {
        int[] odd = new int[nums.length];
        for (int i = 0; i < nums.length; i++) odd[i] = nums[i] & 1;
        return count(odd, k);
    }

    // A week of takings that repeats nothing: fees from -150 to 250 dollars.
    public static int[] week(int n) {
        int[] xs = new int[n];
        for (int i = 0; i < n; i++) xs[i] = (int) ((i * 7_919L) % 401) - 150;
        return xs;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] w = week(5_000);
        looks = 0;
        int slow = countByPairs(w, 1_000);
        assert looks == 12_502_500L;
        looks = 0;
        int fast = count(w, 1_000);
        assert fast == slow && looks == 5_000;
        assert slow == FOUND;
        assert 100_000L * 100_001L / 2 == 5_000_050_000L;
        assert count(new int[]{1, 1, 1}, 2) == 2 && count(new int[]{1, 2, 3}, 3) == 2;
        assert count(new int[]{3, 4, 7, -2, 2, 1, 4, 2}, 7) == 6;     // negative fees change nothing
        assert longest(new int[]{1, -1, 5, -2, 3}, 3) == 4;
        assert longestBalanced(new int[]{0, 1}) == 2 && longestBalanced(new int[]{0, 1, 1, 1, 1, 1, 0, 0, 0}) == 6;
        assert stretchesWithOdd(new int[]{1, 1, 2, 1, 1}, 3) == 2 && stretchesWithOdd(new int[]{2, 2, 2, 1, 2, 2, 1, 2, 2, 2}, 2) == 16;
        assert count(new int[]{1, 0, 1, 0, 1}, 2) == 4;                // Binary Subarrays With Sum
    }
    static final int FOUND = 113;

    public static void main(String[] args) {
        int[] w = week(5_000);
        looks = 0;
        int slow = countByPairs(w, 1_000);
        System.out.println("every pair: " + slow + " stretches of $1,000, " + looks + " stretches tried");
        long pairs = looks;
        looks = 0;
        int fast = count(w, 1_000);
        System.out.println("one pass with a table: " + fast + " stretches, " + looks + " places visited (pairs were " + pairs + ")");
        System.out.println("longest balanced stretch of 0 1 1 1 1 1 0 0 0: " + longestBalanced(new int[]{0, 1, 1, 1, 1, 1, 0, 0, 0}));
        selfCheck();
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The running total at every place | prefix-sum-array | `PrefixSumArray.prefixes` |
| One stretch's sum from two running totals | prefix-sum-array | `PrefixSumArray.rangeSum` |
| The first try: try every pair | new | `PrefixSumWithHashMap.countByPairs` |
| A table keyed by running total | linked-list | `StopLinkedList.newTable` |
| How often has this total gone by? | linked-list | `StopLinkedList.get` |
| Count this total once more | linked-list | `StopLinkedList.put` |
| One pass: look up total minus k, then record total | new | `PrefixSumWithHashMap.count` |
| The first place each total appeared, for the longest stretch | new | `PrefixSumWithHashMap.longest` |
| 1 counts +1, 0 counts -1, look for sum 0 | new | `PrefixSumWithHashMap.longestBalanced` |
| Odd counts 1, even counts 0, look for sum k | new | `PrefixSumWithHashMap.stretchesWithOdd` |

## What it costs

One visit per delivery, each with two lookups and one update in the table: 5,000 visits for this week's row against 12,502,500 stretches tried, and the same 113 stretches of $1,000 found by both. For 100,000 deliveries that is 100,000 visits against more than five billion pairs. The price is memory: the table can hold one entry for every distinct running total, at most one per delivery, where the first try needed only the row of totals.

## Where it came from

Counting stretches with a given sum by remembering earlier running totals is a standard programming technique, combining running totals with a hash table; no first publication is known [label: folklore].

## Unlocked

- LC 560 Subarray Sum Equals K · anchor
- LC 525 Contiguous Array · structure
- LC 1171 Remove Zero Sum Consecutive Nodes from Linked List · structure
- LC 1248 Count Number of Nice Subarrays · structure
- LC 2488 Count Subarrays With Median K · structure
- LC 3728 Stable Subarrays With Equal Boundary and Interior Sum · structure
- LC 3739 Count Subarrays With Majority Element II · structure
- LC 930 Binary Subarrays With Sum · constraint
- LC 1124 Longest Well-Performing Interval · constraint
- LC 2025 Maximum Number of Ways to Partition an Array · constraint
- LC 325 Maximum Size Subarray Sum Equals k · constraint
- LC 1983 Widest Pair of Indices With Equal Range Sum · constraint
- LC 2489 Number of Substrings With Fixed Ratio · constraint
- LC 2950 Number of Divisible Substrings · constraint
- LC 2949 Count Beautiful Substrings II · combo
- LC 3654 Minimum Sum After Divisible Sum Deletions · combo
- LC 3714 Longest Balanced Substring II · combo
- LC 3755 Find Maximum Balanced XOR Subarray Length · combo
- LC 3811 Number of Alternating XOR Partitions · combo
- LC 3900 Longest Balanced Substring After One Swap · combo
- LC 3972 Valid Subarrays With Matching Sum Digits II · combo
- LC 4091 Count Magical Substring Pairs II · combo

## The hook

The table remembered every running total behind you. Sometimes you only need to remember one thing: the best figure seen so far. A trader looking at a week of prices wants to know the biggest profit from buying on one day and selling on a later one. Every later day pairs with the best earlier day, and there is no need to keep the rest. Which earlier partner is the best one, and how do you carry it along?
