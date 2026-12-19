---
stop: bucket-sort
title: Bucket sort
class: BucketSort
builds_on: direct-address-table
ideas: I-A0092
borrows: Arrays HashMap Map
status: draft
date: 2026-12-16
---

## The scene

The dispatcher wants one more figure for the year: the longest quiet spell, the largest gap between two deliveries that came one after the other, once the delivery times are put in order. There are a million times, in seconds from the start of the year, given in the order the drivers filed them, which is no order at all. The figure will decide when the depot can close for maintenance next year. The dispatcher is in a hurry and suspects that sorting a million numbers is more work than one gap deserves, since everything about the order except one gap is thrown away.


## In hand

From stop 13 (direct-address table) a box for every possible value, so a value finds its box by itself with no search. From the sorting stops, sorting and then reading neighbours, at a cost of about n log n.


## First try

Give every second of the year its own box. Tick the box of each delivery time, then walk the boxes in order and measure the widest run between two ticked boxes.


## The wall

A year has 31,536,000 seconds, so the walk takes 32,536,000 steps and 31 million boxes of room for a million times; the answer is 476 seconds. If the times were kept to the millisecond, or ran over more than a year, the boxes would not fit at all. The boxes are almost all empty, and only the space between filled boxes matters.


## The turn

Make the boxes wider: buckets. Between the earliest and the latest time, cut n minus 1 buckets of equal width. The n minus 2 times strictly between the two ends cannot fill all n minus 1 buckets, so at least one bucket is empty, and the largest gap is at least one bucket wide. So the largest gap never lies inside a bucket: it runs from the largest time of one filled bucket to the smallest time of the next filled bucket. Keep only each bucket's smallest and largest time, and read the gaps between neighbouring buckets. The year takes 2,017,290 steps and gives the same 476, and times spread over two billion seconds take about the same, with no room problem. Buckets also answer whether two values within a few places of each other differ by at most d: with buckets of width d plus 1, a close pair falls in the same bucket or in neighbouring ones.


## The tool

```java
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class BucketSort {
    public static long steps;                            // boxes or buckets touched
    static final long MUL = 0x5851F42D4C957F2DL;

    // The year's delivery times in seconds, in no order.
    public static int[] times(int n, int span, long seed) {
        int[] t = new int[n];
        long x = seed;
        for (int i = 0; i < n; i++) { x = x * MUL + 1442695040888963407L; t[i] = (int) ((x >>> 33) % span); }
        return t;
    }

    // First try: a box for every second of the year, ticked; then walk the boxes for the widest run of empties.
    public static int gapByBoxes(int[] t, int span) {
        boolean[] box = new boolean[span];
        for (int v : t) { steps++; box[v] = true; }
        int best = 0, last = -1;
        for (int s = 0; s < span; s++) { steps++; if (box[s]) { if (last >= 0) best = Math.max(best, s - last); last = s; } }
        return best;
    }

    // The sorted way, for comparison: sort and read neighbours.
    public static int gapBySorting(int[] t) {
        int[] a = t.clone();
        Arrays.sort(a);
        int best = 0;
        for (int i = 1; i < a.length; i++) best = Math.max(best, a[i] - a[i - 1]);
        return best;
    }

    // The turn: n - 1 buckets of equal width between the smallest and the largest time. The n - 2 times in
    // between leave at least one bucket empty, so the largest gap is at least one width and never lies inside a
    // bucket: only each bucket's smallest and largest matter, and the gap is read between neighbouring buckets.
    public static int maximumGap(int[] nums) {
        int n = nums.length;
        if (n < 2) return 0;
        int lo = Integer.MAX_VALUE, hi = Integer.MIN_VALUE;
        for (int v : nums) { lo = Math.min(lo, v); hi = Math.max(hi, v); }
        if (lo == hi) return 0;
        long width = Math.max(1, ((long) hi - lo) / (n - 1));
        int buckets = (int) (((long) hi - lo) / width) + 1;
        int[] min = new int[buckets], max = new int[buckets];
        Arrays.fill(min, Integer.MAX_VALUE);
        Arrays.fill(max, Integer.MIN_VALUE);
        for (int v : nums) {
            steps++;
            int b = (int) (((long) v - lo) / width);
            min[b] = Math.min(min[b], v);
            max[b] = Math.max(max[b], v);
        }
        int best = 0, prev = lo;
        for (int b = 0; b < buckets; b++) {
            steps++;
            if (min[b] == Integer.MAX_VALUE) continue;
            best = Math.max(best, min[b] - prev);
            prev = max[b];
        }
        return best;
    }

    // Contains Duplicate III: buckets of width valueDiff + 1, keyed by bucket number, keeping only the last
    // indexDiff values; a close value is in the same bucket or a neighbouring one.
    public static boolean containsNearbyAlmostDuplicate(int[] nums, int indexDiff, int valueDiff) {
        long w = (long) valueDiff + 1;
        Map<Long, Long> bucket = new HashMap<>();
        for (int i = 0; i < nums.length; i++) {
            long v = nums[i], b = Math.floorDiv(v, w);
            if (bucket.containsKey(b)) return true;
            Long left = bucket.get(b - 1), right = bucket.get(b + 1);
            if (left != null && v - left <= valueDiff) return true;
            if (right != null && right - v <= valueDiff) return true;
            bucket.put(b, v);
            if (i >= indexDiff) bucket.remove(Math.floorDiv((long) nums[i - indexDiff], w));
        }
        return false;
    }

    // ---- the checks (not part of the tool)
    static boolean nearbyByPairs(int[] a, int k, int d) {
        for (int i = 0; i < a.length; i++)
            for (int j = i + 1; j < a.length && j - i <= k; j++) if (Math.abs((long) a[i] - a[j]) <= d) return true;
        return false;
    }

    public static void selfCheck() {
        assert maximumGap(new int[] {3, 6, 9, 1}) == 3;
        assert maximumGap(new int[] {10}) == 0;
        assert containsNearbyAlmostDuplicate(new int[] {1, 2, 3, 1}, 3, 0);
        assert !containsNearbyAlmostDuplicate(new int[] {1, 5, 9, 1, 5, 9}, 2, 3);
        assert !containsNearbyAlmostDuplicate(new int[] {-2147483648, 2147483647}, 1, 1);
        for (long seed = 1; seed <= 60; seed++) {
            int n = 1 + (int) (seed % 40), span = 1 + (int) (seed * 37 % 500);
            int[] t = times(n, span, seed);
            assert maximumGap(t) == gapBySorting(t) && gapByBoxes(t, span) == gapBySorting(t);
            int[] u = times(n, 2 * span, seed + 1);
            for (int i = 0; i < n; i++) u[i] -= span;
            int k = 1 + (int) (seed % 5), d = (int) (seed % 7);
            assert containsNearbyAlmostDuplicate(u, k, d) == nearbyByPairs(u, k, d);
        }
    }

    public static void main(String[] args) {
        selfCheck();
        int n = 1_000_000, span = 31_536_000;
        int[] t = times(n, span, 275);
        steps = 0; int a = gapByBoxes(t, span); long sa = steps;
        steps = 0; int b = maximumGap(t);
        System.out.println(n + " times in a year: a box per second " + a + " after " + sa + " steps, buckets " + b + " after " + steps + ", sorting " + gapBySorting(t));
        int[] wide = times(n, Integer.MAX_VALUE, 276);
        steps = 0;
        System.out.println("times up to 2147483646: buckets give " + maximumGap(wide) + " after " + steps + " steps, sorting " + gapBySorting(wide));
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Seeded delivery times | new | `BucketSort.times` |
| First try: a box for every second | new | `BucketSort.gapByBoxes` |
| Sorting and reading neighbours | new | `BucketSort.gapBySorting` |
| Maximum Gap by buckets | new | `BucketSort.maximumGap` |
| Contains Duplicate III, buckets by value in a sliding window | new | `BucketSort.containsNearbyAlmostDuplicate` |


## What it costs

One pass to find the ends, one to drop each time in its bucket, and one over the n minus 1 buckets: linear time, and two numbers of room per bucket.


## Where it came from

Bucket sort, spreading values into equal-width buckets by their size, goes back to the early days of computer sorting [label: documented] [src: E. J. Isaac and R. C. Singleton, Sorting by address calculation, Journal of the ACM 3, 1956]. The pigeonhole argument for the maximum gap is a well-known exercise [label: folklore].


## Unlocked

- LC 164 Maximum Gap · anchor
- LC 220 Contains Duplicate III · combo


## The hook

The depot's security cameras store their pictures as square grids of numbers, and the new monitors are mounted on their sides. Every picture must be turned a quarter turn clockwise before it is shown, and the camera's memory has room for one picture only, so the turn must happen in place. Copying each number to its new place overwrites a number not yet moved. Stop 17 swapped two boxes with a spare hand and reversed a row in place. Could a quarter turn be made from swaps and reversals alone?
