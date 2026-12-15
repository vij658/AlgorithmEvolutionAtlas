---
stop: longest-increasing-subsequence-o-n-2
title: Longest increasing subsequence O(n^2)
class: LongestIncreasingSubsequenceON2
builds_on: fibonacci-with-memo monotone-predicate
ideas: I-A0390 I-A0391
borrows:
status: draft
date: 2026-12-15
---

## The scene

The annual report needs a growth story. The charity has the number of new donors for each of its 240 months, twenty years of them, rising slowly with plenty of ups and downs. The editor wants the longest list of months, in order but not necessarily next to each other, in which every month beat the one before it on the list, and how many different lists of that length there are. The data team then wants the same for 20,000 days of daily sign-ups.


## In hand

From Fibonacci with memo we have choose or skip, and the habit of writing each answer in a box the first time it is found, so that a question asked twice is answered once. From Monotone predicate we have `MonotonePredicate.lowerBound`, which finds by halving the first place in a sorted row holding at least a value.


## First try

Go through the months in order and, at each one, either skip it or take it, which is allowed only if it beats the last month taken. Try both choices everywhere and keep the longest list.


## The wall

On the first two years alone, 24 months, it finds a list of 8 after 34,961 calls, and every extra month can double the work. Twenty years is out of reach. The memo doesn't rescue it as it stands: the question at each month carries the last month taken, and that can be any earlier month, so the boxes would be many and mostly empty.


## The turn

Ask a smaller question about each month: what is the longest rising list that ends exactly here? A list ending at month i is a list ending at some earlier month with a smaller count, plus month i. So the answer is one more than the best answer among earlier months with smaller counts, or just 1 if there are none. The earlier answers are already in their boxes, and the longest list overall is the largest box.

For the twenty years, 28,680 comparisons fill the boxes and the longest list has 36 months. A second number per box, how many lists reach that length there, shows there are 3,584 different lists of 36. On a small row, 10, 9, 2, 5, 3, 7, 101, 18, the longest is 4: 2, 3, 7, 18.

For the 20,000 days the boxes cost 199,990,000 comparisons. Keep a different row instead: for each length, the smallest last count any rising list of that length has had so far. That row only rises, so a new count finds its place with `lowerBound` and replaces what is there, or extends the row by one. Its length is the answer: 461 days, after 287,444 looks.


## The tool

```java
public class LongestIncreasingSubsequenceON2 {

    public static long steps;                            // comparisons or calls

    // The first try: choose or skip each month, keeping the last month taken, nothing remembered.
    public static int longestByTrying(int[] v, int i, int last) {
        steps++;
        if (i == v.length) return 0;
        int skip = longestByTrying(v, i + 1, last);
        if (v[i] <= last) return skip;
        return Math.max(skip, 1 + longestByTrying(v, i + 1, v[i]));
    }

    // The turn: ending[i] is the longest rising list that ends at month i. It is one more than the
    // best ending at any earlier month with a smaller count, or 1 if there is none.
    public static int[] endingAt(int[] v) {
        int[] ending = new int[v.length];
        for (int i = 0; i < v.length; i++) {
            ending[i] = 1;
            for (int j = 0; j < i; j++) {
                steps++;
                if (v[j] < v[i] && ending[j] + 1 > ending[i]) ending[i] = ending[j] + 1;
            }
        }
        return ending;
    }

    public static int longest(int[] v) {
        int best = 0;
        for (int e : endingAt(v)) best = Math.max(best, e);
        return best;
    }

    // How many different longest lists: count the ways to reach each ending length.
    public static long countLongest(int[] v) {
        int n = v.length;
        int[] len = new int[n];
        long[] ways = new long[n];
        int best = 0;
        for (int i = 0; i < n; i++) {
            len[i] = 1;
            ways[i] = 1;
            for (int j = 0; j < i; j++) {
                if (v[j] >= v[i]) continue;
                if (len[j] + 1 > len[i]) { len[i] = len[j] + 1; ways[i] = ways[j]; }
                else if (len[j] + 1 == len[i]) ways[i] += ways[j];
            }
            best = Math.max(best, len[i]);
        }
        long total = 0;
        for (int i = 0; i < n; i++) if (len[i] == best) total += ways[i];
        return total;
    }

    // Faster: tails[k] is the smallest last count of any rising list of length k + 1 so far.
    // Tails rise with k, so each new count finds its place by halving and replaces what is there.
    public static int longestByTails(int[] v) {
        int[] tails = new int[v.length];
        for (int k = 0; k < tails.length; k++) tails[k] = Integer.MAX_VALUE;
        int length = 0;
        for (int x : v) {
            int k = MonotonePredicate.lowerBound(tails, x);
            tails[k] = x;
            if (k == length) length++;
        }
        return length;
    }

    // ---- the checks (not part of the tool)

    static long seed = 300_2026L;

    static int next(int bound) {
        seed = seed * 6364136223846793005L + 1442695040888963407L;
        return (int) ((seed >>> 33) % bound);
    }

    public static void selfCheck() {
        int[] months = new int[240];
        for (int m = 0; m < 240; m++) months[m] = 200 + m + next(300);

        int[] firstTwoYears = new int[24];
        for (int m = 0; m < 24; m++) firstTwoYears[m] = months[m];
        steps = 0;
        int tried = longestByTrying(firstTwoYears, 0, Integer.MIN_VALUE);
        long trySteps = steps;
        steps = 0;
        int quick = longest(firstTwoYears);

        steps = 0;
        int all = longest(months);
        long tableSteps = steps;
        long ways = countLongest(months);
        MonotonePredicate.tests = 0;
        int byTails = longestByTails(months);
        long tailLooks = MonotonePredicate.tests;

        int[] days = new int[20_000];
        for (int d = 0; d < days.length; d++) days[d] = 10 + d / 20 + next(400);
        steps = 0;
        int daysTable = longest(days);
        long daysTableSteps = steps;
        MonotonePredicate.tests = 0;
        int daysTails = longestByTails(days);
        long daysTailLooks = MonotonePredicate.tests;

        assert tried == 8 && quick == 8 && trySteps == 34_961;
        assert all == 36 && tableSteps == 28_680 && ways == 3_584;
        assert byTails == 36 && tailLooks == 1_914;
        assert daysTable == 461 && daysTails == 461 && daysTableSteps == 199_990_000L && daysTailLooks == 287_444;
        assert longest(new int[]{10, 9, 2, 5, 3, 7, 101, 18}) == 4;           // 2, 3, 7, 18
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
| The first try: choose or skip every month | new | `LongestIncreasingSubsequenceON2.longestByTrying` |
| The longest list ending at each month | new | `LongestIncreasingSubsequenceON2.endingAt` |
| The largest box | new | `LongestIncreasingSubsequenceON2.longest` |
| How many longest lists | new | `LongestIncreasingSubsequenceON2.countLongest` |
| The smallest tail for each length | new | `LongestIncreasingSubsequenceON2.longestByTails` |
| Place a count among the tails | monotone-predicate | `MonotonePredicate.lowerBound` |


## What it costs

The boxes cost about n squared over two comparisons, one per earlier month for each month, and n boxes. The tails cost one lower bound per item, about n log n, and also n boxes. The tails give the length but not the count of lists; for that the n squared table is still the simple way.


## Where it came from

The quadratic dynamic program for the longest increasing subsequence is classical folklore. The n log n method with the smallest tail for each length is usually credited to Fredman, who analysed it, building on Schensted's work on the same lengths. [label: documented] [src: M. L. Fredman, On computing the length of longest increasing subsequences, Discrete Mathematics 11(1), 1975]


## Unlocked

- LC 300 Longest Increasing Subsequence · anchor
- LC 368 Largest Divisible Subset · structure
- LC 446 Arithmetic Slices II - Subsequence · structure
- LC 873 Length of Longest Fibonacci Subsequence · structure
- LC 1027 Longest Arithmetic Sequence · structure
- LC 1671 Minimum Number of Removals to Make Mountain Array · structure
- LC 1713 Minimum Operations to Make a Subsequence · structure
- LC 2770 Maximum Number of Jumps to Reach the Last Index · structure
- LC 2826 Sorting Three Groups · structure
- LC 3231 Minimum Number of Increasing Subsequence to Be Removed · structure
- LC 334 Increasing Triplet Subsequence · constraint
- LC 376 Wiggle Subsequence · constraint
- LC 673 Number of Longest Increasing Subsequence · constraint
- LC 960 Delete Columns to Make Sorted III · constraint
- LC 1218 Longest Arithmetic Subsequence of Given Difference · constraint
- LC 1964 Find the Longest Valid Obstacle Course at Each Position · constraint
- LC 2111 Minimum Operations to Make the Array K-Increasing · constraint
- LC 2370 Longest Ideal Subsequence · constraint
- LC 2901 Longest Unequal Adjacent Groups Subsequence II · constraint
- LC 3176 Find the Maximum Length of a Good Subsequence I · constraint
- LC 3825 Longest Strictly Increasing Subsequence With Non-Zero Bitwise AND · constraint
- LC 3409 Longest Subsequence With Decreasing Adjacent Difference · constraint
- LC 354 Russian Doll Envelopes · combo
- LC 1626 Best Team With No Conflicts · combo
- LC 1691 Maximum Height by Stacking Cuboids · combo


## The hook

The report also prints the charity's directory: head office, then each nation with everything under it, then the next nation, each office followed by the offices that report to it, indented. Reporting totals walked the tree children first; the directory needs the opposite. How do we walk a tree so that every office is written before anything below it?
