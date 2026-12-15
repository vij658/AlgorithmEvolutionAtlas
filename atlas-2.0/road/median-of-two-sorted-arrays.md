---
stop: median-of-two-sorted-arrays
title: Median of two sorted arrays
class: MedianOfTwoSortedArrays
builds_on: classic-binary-search monotone-predicate
ideas: I-A0074 I-A0073
borrows:
status: draft
date: 2026-12-15
---

## The scene

The year ends with two sorted lists of gifts, in whole pounds: the north's million, from £5 to £491, and the south's 600,000, from £5 to £519. The auditor wants the median gift of the whole charity, the middle of all 1,600,000 together, which with an even count is the average of the two middle gifts. Then the auditor wants the year's 365 daily totals sent to the bank as at most twelve statements, each a run of consecutive days, with the largest statement as small as the bank's limit allows.


## In hand

From Classic binary search we have halving a sorted row: one comparison at the middle drops half. From Monotone predicate we have halving any yes-or-no question whose answers switch once: `MonotonePredicate.lowerBound` finds the first place in a sorted row holding at least a value, and `MonotonePredicate.smallestCapacity` finds the smallest van that delivers every parcel within a number of days, testing each size with `daysAt`.


## First try

Merge the two lists from the front, as a merge sort does, taking the smaller entry each time, and stop at the middle. The 800,000th and 800,001st entries taken are the two middle gifts.


## The wall

It costs 800,001 steps, walking half of everything to read two numbers. Halving on the value does better: the number of gifts at most x only grows as x grows, so search x from £5 to £519, counting with `lowerBound` in each list. That takes 702 halvings inside the two lists. But each guess of x is checked against both lists from scratch, and the lists' own order is barely used.


## The turn

Think about a cut instead of a value. Cut the shorter list after i entries and the longer after 800,000 − i, so the two left parts hold exactly half of all the gifts. The cut is right when every gift on the left is at most every gift on the right, and since each list is sorted, that needs only two checks: the north's last left gift is at most the south's first right gift, and the other way round.

If the shorter list's last left gift is too big, its cut is too far right, and every cut further right is worse; if the other check fails, it is too far left. The answers switch once along i, so halve on i. Eleven steps find the cut, and the median is the average of the larger left end and the smaller right end: £260. On tiny lists, 1, 3 and 2 give a median of 2, and 1, 2 and 3, 4 give 2.5.

The statements are the van from Monotone predicate in a new coat. A largest statement of s pounds is enough if cutting the year greedily, starting a new statement whenever the next day would push past s, needs at most twelve. A bigger s never needs more statements, so halve on s. Twenty-one tests give £317,867 out of the year's £3,739,058: twelve statements at that limit, and thirteen if it were a pound less.


## The tool

```java
public class MedianOfTwoSortedArrays {

    public static long steps;                            // entries walked, or cuts tried

    // The first try: merge from the front until the middle is reached. Returns twice the median,
    // so an even count needs no fractions.
    public static long twiceMedianByMerging(int[] a, int[] b) {
        int total = a.length + b.length, i = 0, j = 0, prev = 0, cur = 0;
        for (int k = 0; k <= total / 2; k++) {
            steps++;
            prev = cur;
            if (j >= b.length || (i < a.length && a[i] <= b[j])) cur = a[i++];
            else cur = b[j++];
        }
        return total % 2 == 1 ? 2L * cur : (long) prev + cur;
    }

    // The k-th smallest (from 1) of the two rows together, by halving on the value: the count of
    // entries below x only grows as x grows, so the answer is where it first reaches k.
    public static int kthByValue(int[] a, int[] b, int k) {
        int lo = Math.min(a[0], b[0]), hi = Math.max(a[a.length - 1], b[b.length - 1]);
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            int atMost = MonotonePredicate.lowerBound(a, mid + 1L) + MonotonePredicate.lowerBound(b, mid + 1L);
            if (atMost >= k) hi = mid; else lo = mid + 1;
        }
        return lo;
    }

    public static long twiceMedianByValue(int[] a, int[] b) {
        int total = a.length + b.length;
        if (total % 2 == 1) return 2L * kthByValue(a, b, total / 2 + 1);
        return (long) kthByValue(a, b, total / 2) + kthByValue(a, b, total / 2 + 1);
    }

    // The turn: cut the shorter row at i and the longer at half - i, so the left parts hold half of
    // everything. The cut is right when each left part's last entry is at most the other right part's
    // first. Too far right in the shorter row means move left, and the other way round: halve on i.
    public static long twiceMedian(int[] a, int[] b) {
        if (a.length > b.length) return twiceMedian(b, a);
        int m = a.length, n = b.length, half = (m + n + 1) / 2;
        int lo = 0, hi = m;
        while (true) {
            steps++;
            int i = lo + (hi - lo) / 2, j = half - i;
            long aLeft = i == 0 ? Long.MIN_VALUE : a[i - 1], aRight = i == m ? Long.MAX_VALUE : a[i];
            long bLeft = j == 0 ? Long.MIN_VALUE : b[j - 1], bRight = j == n ? Long.MAX_VALUE : b[j];
            if (aLeft > bRight) hi = i - 1;
            else if (bLeft > aRight) lo = i + 1;
            else {
                long leftMax = Math.max(aLeft, bLeft);
                if ((m + n) % 2 == 1) return 2 * leftMax;
                return leftMax + Math.min(aRight, bRight);
            }
        }
    }

    // Split the year's days into at most k consecutive statements with the largest statement as
    // small as possible: the van from Monotone predicate, with statements for days.
    public static int smallestLargestStatement(int[] daily, int k) {
        return MonotonePredicate.smallestCapacity(daily, k);
    }

    // ---- the checks (not part of the tool)

    static long seed = 4_2026L;

    static int next(int bound) {
        seed = seed * 6364136223846793005L + 1442695040888963407L;
        return (int) ((seed >>> 33) % bound);
    }

    public static void selfCheck() {
        int[] north = new int[1_000_000], south = new int[600_000];
        int v = 5;
        for (int i = 0; i < north.length; i++) { if (next(10_000) < 5) v++; north[i] = v; }
        v = 5;
        for (int i = 0; i < south.length; i++) { if (next(10_000) < 9) v++; south[i] = v; }

        steps = 0;
        long merged = twiceMedianByMerging(north, south);
        long mergeSteps = steps;
        MonotonePredicate.tests = 0;
        long byValue = twiceMedianByValue(north, south);
        long valueTests = MonotonePredicate.tests;
        steps = 0;
        long cut = twiceMedian(north, south);
        long cutSteps = steps;

        long small = twiceMedian(new int[]{1, 3}, new int[]{2});
        long smallEven = twiceMedian(new int[]{1, 2}, new int[]{3, 4});

        int[] daily = new int[365];
        long year = 0;
        for (int d = 0; d < 365; d++) { daily[d] = 1_000 + next(19_001); year += daily[d]; }
        MonotonePredicate.tests = 0;
        int statement = smallestLargestStatement(daily, 12);
        long statementTests = MonotonePredicate.tests;
        int used = MonotonePredicate.daysAt(daily, statement);
        int oneLess = MonotonePredicate.daysAt(daily, statement - 1);

        assert north[north.length - 1] == 491 && south[south.length - 1] == 519;
        assert merged == 520 && byValue == 520 && cut == 520;                 // the median gift is £260
        assert mergeSteps == 800_001 && valueTests == 702 && cutSteps == 11;
        assert small == 4 && smallEven == 5;                                   // medians 2 and 2.5
        assert year == 3_739_058 && statement == 317_867 && statementTests == 21;
        assert used == 12 && oneLess == 13;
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
| The first try: merge to the middle | new | `MedianOfTwoSortedArrays.twiceMedianByMerging` |
| Count the gifts at most x in a sorted list | monotone-predicate | `MonotonePredicate.lowerBound` |
| Halve on the value | new | `MedianOfTwoSortedArrays.kthByValue` |
| The median by halving on the value | new | `MedianOfTwoSortedArrays.twiceMedianByValue` |
| Halve on the cut in the shorter list | new | `MedianOfTwoSortedArrays.twiceMedian` |
| The smallest largest statement | new | `MedianOfTwoSortedArrays.smallestLargestStatement` |
| Halve on the limit | monotone-predicate | `MonotonePredicate.smallestCapacity` |
| How many statements a limit needs | monotone-predicate | `MonotonePredicate.daysAt` |


## What it costs

The cut costs about log of the shorter list's length, with two comparisons per step: 11 steps for 600,000 entries. Halving on the value costs log of the value range times two lower bounds. Merging costs half of everything. The statements cost log of the year's total tests, each one pass over the 365 days.


## Where it came from

Finding the k-th smallest of two sorted arrays in logarithmic time is a classical exercise; a well-known treatment is Frederickson and Johnson's on selecting in sorted matrices and arrays. [label: documented] [src: G. N. Frederickson and D. B. Johnson, The complexity of selection and ranking in X+Y and matrices with sorted columns, Journal of Computer and System Sciences 24(2), 1982]

Minimizing the largest part of a linear partition by halving on the answer with a greedy check is standard folklore in programming contests. [label: folklore]


## Unlocked

- LC 4 Median of Two Sorted Arrays · anchor
- LC 410 Split Array Largest Sum · anchor


## The hook

The new year brings 5,000 requests to hire the charity's hall, each with a start, an end and a fee. Two hires cannot overlap, and the treasurer wants the set of hires that earns the most. Taking the highest fee first can block two smaller hires worth more together, and trying every set is out of the question. If the requests are sorted by when they end, what does each hire need to know about the ones before it?
