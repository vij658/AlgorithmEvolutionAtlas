---
stop: kth-smallest-pair-distance
title: Kth smallest pair distance
class: KthSmallestPairDistance
builds_on: monotone-predicate variable-size-sliding-window
ideas: I-A0105
borrows: Arrays
status: draft
date: 2026-12-16
---

## The scene

A survey team has measured 5,000 hill tops in a mountain range, each height a whole number of metres between 200 and 4,000. For a study of how alike nearby peaks are, the team wants the millionth smallest difference in height among all pairs of hill tops, counting every pair once. With 5,000 hills there are 12,497,500 pairs. The team's laptop is old and slow, and the next survey will cover a range with many more hills, so whatever method works now has to keep working then.


## In hand

From stop 49 (monotone predicate) the halving search for the first yes of a question that is no up to some point and yes from then on. From stop 58 (variable-size sliding window) the window whose two ends only ever move forward.


## First try

Go through every pair of hill tops and write down the difference of their heights. Sort the whole list of differences from smallest to largest, then read off the millionth one.


## The wall

The list holds 12,497,500 differences, and all of them must be written and then sorted to read one number, 155 metres. For a range of 20,000 hills the list would hold nearly 200 million differences, more than the old laptop's memory can take.


## The turn

Ask a different question: do at least a million pairs differ by at most d metres? It is no for small d and yes from some d on, so halve the range of d as in stop 49. To answer it, sort the heights once and slide a window along them as in stop 58: its right end walks the row, its left end moves right while the gap is too big, and every height inside pairs with the right end. The halving takes 113,878 window moves in all.


## The tool

```java
import java.util.Arrays;

public class KthSmallestPairDistance {
    public static long work;                             // differences written, or window moves made

    // The first try: write down the difference of every pair, sort the list, and read the k-th.
    public static int distanceByListing(int[] nums, int k) {
        int n = nums.length;
        int[] diffs = new int[n * (n - 1) / 2];
        int m = 0;
        for (int i = 0; i < n; i++)
            for (int j = i + 1; j < n; j++) { work++; diffs[m++] = Math.abs(nums[i] - nums[j]); }
        Arrays.sort(diffs);
        return diffs[k - 1];
    }

    // How many pairs of the sorted row differ by at most d? A window whose right end walks the row and whose
    // left end only moves right: every number inside the window is within d of the right end.
    public static long pairsWithin(int[] sorted, int d) {
        long count = 0;
        int left = 0;
        for (int right = 0; right < sorted.length; right++) {
            while (sorted[right] - sorted[left] > d) { work++; left++; }
            work++;
            count += right - left;
        }
        return count;
    }

    // The turn: "at least k pairs differ by at most d" is no for small d and yes from some d on, a monotone
    // question. So halve the range of d, asking it with the window each time; the first yes is the answer.
    public static int smallestDistancePair(int[] nums, int k) {
        int[] s = nums.clone();
        Arrays.sort(s);
        int lo = 0, hi = s[s.length - 1] - s[0];
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (pairsWithin(s, mid) >= k) hi = mid; else lo = mid + 1;
        }
        return lo;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 719: [1, 3, 1] with k 1 gives 0; [1, 1, 1] with k 2 gives 0; [1, 6, 1] with k 3 gives 5.
        assert smallestDistancePair(new int[]{1, 3, 1}, 1) == 0 && smallestDistancePair(new int[]{1, 1, 1}, 2) == 0;
        assert smallestDistancePair(new int[]{1, 6, 1}, 3) == 5;
        long seed = 4;
        for (int t = 0; t < 200; t++) {
            int n = 2 + t % 25;
            int[] a = new int[n];
            for (int i = 0; i < n; i++) {
                seed = seed * 0x5851F42D4C957F2DL + 1442695040888963407L;
                a[i] = (int) ((seed >>> 33) % 50);
            }
            int k = 1 + t % (n * (n - 1) / 2);
            assert smallestDistancePair(a, k) == distanceByListing(a, k);
        }
        // The scene: 5,000 hill tops between 200 and 4,000 metres, and the millionth smallest difference.
        int[] hills = new int[5_000];
        seed = 719;
        for (int i = 0; i < hills.length; i++) {
            seed = seed * 0x5851F42D4C957F2DL + 1442695040888963407L;
            hills[i] = 200 + (int) ((seed >>> 33) % 3_801);
        }
        work = 0; int slow = distanceByListing(hills, 1_000_000); long slowWork = work;
        work = 0; int fast = smallestDistancePair(hills, 1_000_000); long fastWork = work;
        assert slow == 155 && fast == 155 && slowWork == 12_497_500 && fastWork == 113_878;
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
| First try: every difference listed and sorted | new | `KthSmallestPairDistance.distanceByListing` |
| Pairs within d, by a sliding window | new | `KthSmallestPairDistance.pairsWithin` |
| Halving on d for the first yes | new | `KthSmallestPairDistance.smallestDistancePair` |


## What it costs

One sort of the heights, then one pass of the window for each halving step, so about n log n plus n times the logarithm of the height range. No list of pairs is ever kept.


## Where it came from

Searching on the answer and counting pairs within a distance by two pointers is a standard technique for selecting the k-th pair distance [label: folklore].


## Unlocked

- LC 719 Find K-th Smallest Pair Distance · anchor


## The hook

A puzzle book prints a line of 1,000 letters, each a, b, c or d, and asks how many different palindromes can be picked out of it, letters taken in order with gaps allowed, each palindrome counted once however many ways it can be picked. Listing them is hopeless. Can a table over stretches of the line count them without counting any twice?
