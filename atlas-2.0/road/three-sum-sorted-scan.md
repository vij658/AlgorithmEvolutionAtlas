---
stop: three-sum-sorted-scan
title: Three-sum sorted scan
class: ThreeSumSortedScan
builds_on: swap-two-boxes recursion carry
ideas: I-A0005 I-A0006 I-A0007 I-A0020
borrows:
status: draft
date: 2026-12-15
---

## The scene

The night's last job is the prize budget. The treasurer's sheet lists 3,000 prizes donated for next year, worth anything from £5 to £3,000 in steps of £5, many of them the same value. The fund has £1,000 left for a top table of three, and the treasurer wants every set of three different prize values that adds up to exactly £1,000, each set listed once, so the committee can choose. While she waits, the stewards have two smaller puzzles: the widest banner they can hang along the fun-run fence, and 30,000 prize envelopes to put in gold, silver and bronze order.


## In hand

From Recursion we have `Recursion.mergeSort`, which sorts a row by sorting its halves and merging them. From Swap two boxes we have `SwapTwoBoxes.swap`, and the two fingers of `pairWithSum`: on a sorted row, a left finger and a right finger find a pair with a given sum, because a sum too small can only be helped by moving the left finger right, and a sum too big only by moving the right finger left.


## First try

Sort the sheet, then try every three: the first prize, a second after it, a third after that. Skip a prize whose value is the same as the one just tried in that place, so each set of values is counted once, and keep every set whose sum is £1,000.


## The wall

On a sheet of 300 prizes this finds 401 sets after 4,323,228 sums. The real sheet has 3,000 prizes, and 3,000 choose 3 is 4,495,501,000 ways to pick three. Skipping repeats saves some of that, but the method still looks at every possible third prize for every pair, almost all of them nowhere near the right total.


## The turn

Fix the first prize, then the other two must add up to £1,000 minus it, and they lie in the sorted row after it. That is the two-finger search we already have, with one change: instead of stopping at the first pair, record it, move both fingers past every prize of the same values, and carry on until they meet. Do the same for each different first value. On the 300-prize sheet the same 401 sets now take 43,911 finger steps. On the full sheet of 3,000 prizes, from £5 to £3,000, the treasurer gets all 3,261 sets in 876,940 steps.

The same idea goes one level deeper. For a hamper of four prizes worth exactly £2,000, picked from 500 prizes, fix the first two values and let the fingers find the last two: 131,042 sets in 16,744,158 steps.

The banner uses the fingers without the fixing. The fence has 2,000 posts a metre apart, between 1.50 m and 3.99 m tall, and a banner between two posts is as high as the shorter one. Start with the two end posts, the widest pair, and always move the shorter post inward: the taller one cannot do better with any nearer partner, since the banner would be narrower and no higher. The best banner, 7,726.16 square metres, appears after 1,999 steps instead of 1,999,000 pairs.

The envelopes need three fingers. One marks the end of the gold, one the start of the bronze at the back, and one reads the unread envelopes between. A gold one is swapped to the front, a bronze one to the back, a silver one is left where it is. One pass over the 30,000 envelopes (3,020 gold, 8,989 silver, 17,991 bronze) puts them in order with 21,011 swaps.


## The tool

```java
public class ThreeSumSortedScan {

    public static long steps;                            // sums or finger moves, so we can count the work

    // The first try: every three in turn. Counts different sets of values.
    public static int countByTryingAll(int[] sorted, int target) {
        int n = sorted.length;
        int found = 0;
        for (int i = 0; i < n; i++) {
            if (i > 0 && sorted[i] == sorted[i - 1]) continue;
            for (int j = i + 1; j < n; j++) {
                if (j > i + 1 && sorted[j] == sorted[j - 1]) continue;
                for (int k = j + 1; k < n; k++) {
                    if (k > j + 1 && sorted[k] == sorted[k - 1]) continue;
                    steps++;
                    if (sorted[i] + sorted[j] + sorted[k] == target) found++;
                }
            }
        }
        return found;
    }

    // Every different pair of values in sorted[from..] with the given sum:
    // two fingers move inward, and each skips past repeats of what it just used.
    public static int pairsWithSum(int[] sorted, int from, long target) {
        int lo = from, hi = sorted.length - 1, found = 0;
        while (lo < hi) {
            steps++;
            long sum = (long) sorted[lo] + sorted[hi];
            if (sum < target) {
                lo++;
            } else if (sum > target) {
                hi--;
            } else {
                found++;
                int left = sorted[lo], right = sorted[hi];
                while (lo < hi && sorted[lo] == left) lo++;
                while (lo < hi && sorted[hi] == right) hi--;
            }
        }
        return found;
    }

    // The turn: sort, fix each different first value, look for the other two after it.
    public static int threeSum(int[] sorted, long target) {
        int found = 0;
        for (int i = 0; i + 2 < sorted.length; i++) {
            if (i > 0 && sorted[i] == sorted[i - 1]) continue;
            found += pairsWithSum(sorted, i + 1, target - sorted[i]);
        }
        return found;
    }

    // Four values: fix the first, then three-sum on the rest, skipping repeats at every level.
    public static int fourSum(int[] sorted, long target) {
        int found = 0;
        for (int i = 0; i + 3 < sorted.length; i++) {
            if (i > 0 && sorted[i] == sorted[i - 1]) continue;
            for (int j = i + 1; j + 2 < sorted.length; j++) {
                if (j > i + 1 && sorted[j] == sorted[j - 1]) continue;
                found += pairsWithSum(sorted, j + 1, target - sorted[i] - sorted[j]);
            }
        }
        return found;
    }

    // The widest banner between two posts: as high as the shorter post, as wide as the gap.
    // Start with the widest pair and always move the shorter post inward.
    public static long widestBanner(int[] heights) {
        int lo = 0, hi = heights.length - 1;
        long best = 0;
        while (lo < hi) {
            steps++;
            long area = (long) Math.min(heights[lo], heights[hi]) * (hi - lo);
            if (area > best) best = area;
            if (heights[lo] < heights[hi]) lo++;
            else hi--;
        }
        return best;
    }

    public static long widestBannerByTryingAll(int[] heights) {
        long best = 0;
        for (int i = 0; i < heights.length; i++)
            for (int j = i + 1; j < heights.length; j++) {
                steps++;
                long area = (long) Math.min(heights[i], heights[j]) * (j - i);
                if (area > best) best = area;
            }
        return best;
    }

    // Three kinds (0, 1, 2) in one pass: 0s swapped to the front, 2s to the back,
    // while a middle finger reads the unread zone between them.
    public static int sortThreeKinds(int[] a) {
        int low = 0, mid = 0, high = a.length - 1, swaps = 0;
        while (mid <= high) {
            steps++;
            if (a[mid] == 0) {
                SwapTwoBoxes.swap(a, low++, mid++);
                swaps++;
            } else if (a[mid] == 2) {
                SwapTwoBoxes.swap(a, mid, high--);
                swaps++;
            } else {
                mid++;
            }
        }
        return swaps;
    }

    // ---- the checks (not part of the tool)

    static long seed = 3_000_2026L;

    static int next(int bound) {
        seed = seed * 6364136223846793005L + 1442695040888963407L;
        return (int) ((seed >>> 33) % bound);
    }

    public static void selfCheck() {
        int[] sheet = new int[3_000];
        for (int i = 0; i < sheet.length; i++) sheet[i] = 5 * (1 + next(600));
        int[] prizes = Recursion.mergeSort(sheet);
        steps = 0;
        int triples = threeSum(prizes, 1_000);
        long scanSteps = steps;
        long allThree = (long) prizes.length * (prizes.length - 1) * (prizes.length - 2) / 6;

        int[] small = new int[300];
        for (int i = 0; i < small.length; i++) small[i] = prizes[i * 10];
        steps = 0;
        int slowSmall = countByTryingAll(small, 1_000);
        long slowSteps = steps;
        steps = 0;
        int fastSmall = threeSum(small, 1_000);
        long fastSteps = steps;

        int[] hampers = new int[500];
        for (int i = 0; i < hampers.length; i++) hampers[i] = prizes[i * 6];
        steps = 0;
        int quads = fourSum(hampers, 2_000);
        long quadSteps = steps;

        int[] posts = new int[2_000];
        for (int i = 0; i < posts.length; i++) posts[i] = 150 + next(250);
        steps = 0;
        long banner = widestBanner(posts);
        long bannerSteps = steps;
        steps = 0;
        long bannerSlow = widestBannerByTryingAll(posts);
        long bannerSlowSteps = steps;

        int[] envelopes = new int[30_000];
        int[] kinds = new int[3];
        for (int i = 0; i < envelopes.length; i++) {
            int r = next(10);
            envelopes[i] = r == 0 ? 0 : r < 4 ? 1 : 2;
            kinds[envelopes[i]]++;
        }
        steps = 0;
        int swaps = sortThreeKinds(envelopes);
        long flagSteps = steps;
        boolean inOrder = true;
        for (int i = 1; i < envelopes.length; i++) inOrder &= envelopes[i - 1] <= envelopes[i];

        assert prizes[0] == 5 && prizes[prizes.length - 1] == 3_000;
        assert triples == 3_261 && scanSteps == 876_940 && allThree == 4_495_501_000L;
        assert slowSmall == 401 && fastSmall == 401 && slowSteps == 4_323_228 && fastSteps == 43_911;
        assert quads == 131_042 && quadSteps == 16_744_158;
        assert banner == 772_616 && bannerSlow == banner && bannerSteps == 1_999 && bannerSlowSteps == 1_999_000;
        assert kinds[0] == 3_020 && kinds[1] == 8_989 && kinds[2] == 17_991;
        assert swaps == 21_011 && flagSteps == 30_000 && inOrder;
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
| Sort the prize sheet | recursion | `Recursion.mergeSort` |
| The first try: every three | new | `ThreeSumSortedScan.countByTryingAll` |
| Every different pair with a sum, fingers inward | new | `ThreeSumSortedScan.pairsWithSum` |
| Fix the first value, find the other two | new | `ThreeSumSortedScan.threeSum` |
| Fix two values, find the other two | new | `ThreeSumSortedScan.fourSum` |
| The widest banner, shorter post moves | new | `ThreeSumSortedScan.widestBanner` |
| The banner by trying every pair | new | `ThreeSumSortedScan.widestBannerByTryingAll` |
| Three kinds in one pass | new | `ThreeSumSortedScan.sortThreeKinds` |
| Swap an envelope into its zone | swap-two-boxes | `SwapTwoBoxes.swap` |


## What it costs

Sorting costs about n log n. After that each fixed first value costs one walk of the fingers, at most n steps, so three values cost about n squared over two, and four values cost about n cubed over six. Each extra value fixed adds one factor of n, which is still one factor fewer than trying everything. The banner and the envelopes take a single pass.


## Where it came from

Sorting and then sweeping two fingers inward for three values with a given sum is the standard quadratic method for the 3SUM problem, long known as programming folklore before anyone wrote it down. [label: folklore]

Whether 3SUM can be solved much faster than quadratic time became a central question when Gajentaan and Overmars showed that many geometry problems are at least as hard. [label: documented] [src: A. Gajentaan and M. H. Overmars, On a class of O(n^2) problems in computational geometry, Computational Geometry 5(3), 1995]

The three-finger pass for three kinds of values is Dijkstra's Dutch national flag problem. [label: documented] [src: E. W. Dijkstra, A Discipline of Programming, Prentice-Hall, 1976, chapter 14]


## Unlocked

- LC 11 Container With Most Water · anchor
- LC 15 3Sum · anchor
- LC 18 4Sum · anchor
- LC 75 Sort Colors · anchor
- LC 16 3 Sum Closest · constraint
- LC 259 3Sum Smaller · constraint
- LC 611 Valid Triangle Number · constraint
- LC 905 Sort Array By Parity · constraint
- LC 922 Sort Array By Parity II · constraint


## The hook

Next morning two volunteers compare rotas. Each has a sorted list of the hours they were on duty, written as stretches like 9 to 11 and 14 to 17, and the office wants every stretch when both were on duty together. Their lists are sorted. Can two fingers, one in each list, find the shared stretches in one walk?
