---
stop: combination-sum-iv
title: Combination sum IV
class: CombinationSumIv
builds_on: coin-change-ways 0-1-knapsack
ideas: I-A0413 I-A0405
borrows:
status: draft
date: 2026-12-15
---

## The scene

The registrar's weekly plan has a rule of its own. Each apprentice's week holds exactly 12 hours of practice, built from sessions of 1, 2, 3 or 4 hours one after another, and the order matters: a 1-hour warm-up and then a 3-hour field day is a different week from the field day first. The registrar wants to know how many different weeks there are, to see whether every apprentice in the school can have a week of their own. Then the questions grow. A fortnight of 24 hours, a month of 36. At the end of term comes a second puzzle: 40 sessions, each marked a plus for time in the field or a minus for time in the classroom, and the balance must come out at exactly 20 hours.


## In hand

From stop 236 (coin change, ways) the count of handfuls with order ignored, found by putting the coin loop outside the amount loop, and the first try of that stop, which counted every order and was thrown away. From stop 230 (0/1 knapsack) the downward loop over totals that uses each item at most once, and the check of whether a total can be reached at all.


## First try

Write the weeks out. The first session is any length that fits, and the rest of the week is the same question for the hours that are left. Count one week each time the hours run out exactly.


## The wall

For 12 hours the listing finds 1,490 weeks after 3,096 calls, and that is fine. For 24 hours it finds 3,919,944 weeks after 8,146,016 calls, and for 30 hours 201,061,985 weeks after 417,825,921 calls. Every week is reached by its own path of calls, so the work grows with the answer itself, nearly doubling with every hour added. A month of 36 hours has more than ten billion weeks, and listing them is out of reach.


## The turn

Ask about the last session instead of the first. It is 1, 2, 3 or 4 hours long, and what comes before it is any week of the hours that are left, in any order. So give each total of hours a box: the ways for a total are the sum of the boxes for the total less each length. Fill the boxes upwards with the totals in the outer loop and the lengths inside, and every order is counted, because every length is tried at every point. This is the very loop that stop 236 rejected for handfuls: the order of the two loops decides whether order counts. With the lengths outside, 12 hours gives 34 handfuls; with the totals outside, 1,490 weeks. For the plus and minus sessions, the pluses must sum to half of the total plus 20, so count the sets with that sum, each session used once, with the downward loop.


## The tool

```java
public class CombinationSumIv {
    public static long calls;                            // calls made, to count the work

    // First try: write out every week, session by session. The first session is any length that fits,
    // and the rest of the week is the same question for the hours left.
    public static long weeksByListing(int[] lengths, int hours) {
        calls++;
        if (hours == 0) return 1;
        long ways = 0;
        for (int c : lengths) if (c <= hours) ways += weeksByListing(lengths, hours - c);
        return ways;
    }

    // The turn: the last session is any length c, and what comes before it is a week of hours - c in any
    // order. So with the hours in the outer loop and the lengths inside, every order is counted.
    public static long weeks(int[] lengths, int hours) {
        return CoinChangeWays.orders(lengths, hours);
    }

    // Combination Sum IV: ordered ways to make target from nums, each used any number of times.
    public static int combinationSum4(int[] nums, int target) {
        long[] ways = new long[target + 1];
        ways[0] = 1;
        for (int a = 1; a <= target; a++)
            for (int x : nums)
                if (x <= a) ways[a] = (ways[a] + ways[a - x]) & 0xffffffffL;   // only the final count must fit
        return (int) ways[target];
    }

    // Target Sum: a plus or a minus on each number. The numbers with a plus sum to (total + target) / 2,
    // so count the sets of numbers with that sum, each number used at most once: the 0/1 loop, downwards.
    public static int findTargetSumWays(int[] nums, int target) {
        int total = 0;
        for (int x : nums) total += x;
        if (Math.abs(target) > total || (total + target) % 2 != 0) return 0;
        int half = (total + target) / 2;
        if (!Stop01Knapsack.subsetSum(nums, half)) return 0;
        int[] ways = new int[half + 1];
        ways[0] = 1;
        for (int x : nums)
            for (int s = half; s >= x; s--) ways[s] += ways[s - x];
        return ways[half];
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert combinationSum4(new int[] {1, 2, 3}, 4) == 7;
        assert combinationSum4(new int[] {9}, 3) == 0;
        assert findTargetSumWays(new int[] {1, 1, 1, 1, 1}, 3) == 5;
        assert findTargetSumWays(new int[] {1}, 1) == 1;
        assert findTargetSumWays(new int[] {1, 0}, 1) == 2;
        int[] four = {1, 2, 3, 4};
        for (int h = 0; h <= 20; h++) assert weeks(four, h) == weeksByListing(four, h);
        assert weeks(four, 12) == 1490;
    }

    public static void main(String[] args) {
        selfCheck();
        int[] four = {1, 2, 3, 4};
        for (int h : new int[] {12, 24, 30}) {
            calls = 0; long w = weeksByListing(four, h);
            System.out.println(h + " hours: " + w + " weeks by listing after " + calls + " calls");
        }
        CoinChangeWays.work = 0;
        System.out.println("36 hours by boxes: " + weeks(four, 36) + " after " + CoinChangeWays.work + " sums");
        System.out.println("12 hours, handfuls with order ignored: " + CoinChangeWays.handfuls(four, 12));
        int[] term = new int[40];
        for (int i = 0; i < 40; i++) term[i] = 1 + i % 4;
        System.out.println("signs on 40 sessions to make 20: " + findTargetSumWays(term, 20));
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| First try: every week written out | new | `CombinationSumIv.weeksByListing` |
| Ordered ways, totals outside and lengths inside | coin-change-ways | `CoinChangeWays.orders` |
| Handfuls, with order ignored, for comparison | coin-change-ways | `CoinChangeWays.handfuls` |
| The weeks for a number of hours | new | `CombinationSumIv.weeks` |
| Combination Sum IV | new | `CombinationSumIv.combinationSum4` |
| Whether the half can be reached at all | 0-1-knapsack | `Stop01Knapsack.subsetSum` |
| Target Sum, counting with the downward loop | new | `CombinationSumIv.findTargetSumWays` |


## What it costs

The boxes take the hours times the lengths: 36 hours with four lengths is 144 sums, against more than ten billion weeks to list. The space is one box per hour. Target Sum takes the sessions times half the total, and 40 sessions give 510,633,046 ways to balance at 20.


## Where it came from

Counting the ordered ways to write a number as a sum of parts is counting compositions, and with parts 1 and 2 it gives the Fibonacci numbers, a rule known to Indian prosodists counting long and short syllables centuries before Fibonacci [label: documented] [src: P. Singh, The so-called Fibonacci numbers in ancient and medieval India, Historia Mathematica 12(3), 1985]. The swap of the two loops is a teaching point with no single author [label: folklore].


## Unlocked

- LC 377 Combination Sum IV · anchor
- LC 494 Target Sum · anchor


## The hook

The term ends with rain. The practice field is a grid of 50 by 50 plots, each with its own height, and the water rises one centimetre an hour. An apprentice can wade from a plot to its neighbour only when both are under water. From the top-left corner to the bottom-right, what is the first hour at which the crossing can be made? Trying each hour in turn and searching the whole field again repeats almost everything. Can the plots be joined into groups as the water reaches them, one at a time?
