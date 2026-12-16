---
stop: first-and-last-position
title: First and last position
class: FirstAndLastPosition
builds_on: monotone-predicate upper-bound
ideas: I-A0064 I-A0069
borrows: Arrays
status: draft
date: 2026-12-16
---

## The scene

The year's delivery log holds a million records sorted by day, from day 1 to day 365, and the days grow busier toward December. The auditor wants the first and the last record of day 350, to print exactly that stretch of the log for a dispute about a missing parcel. If day 350 is not in the log at all, the auditor wants to know where it would have gone. The hearing is tomorrow morning, and other days will be asked for during the hearing.


## In hand

From stop 49 (monotone predicate) the lower bound, the first record at least the target, found by halving. From stop 103 (upper bound) the first record greater than the target, found the same way.


## First try

Halve the log until some record of day 350 turns up, then walk out from it, one record at a time to the left and to the right, until the day changes at both ends.


## The wall

The halving takes a handful of looks, but day 350 has 5,327 records, and the walk out reads every one of them: 5,333 looks in all. On the busiest days of a bigger log the walk is most of the work, and it grows with the day's size.


## The turn

Never walk. The first record of the day is the lower bound: the first record at least day 350. The last record is just before the upper bound: the first record later than day 350. Two halvings of about twenty looks each find both ends, 40 looks whatever the size of the day. If the lower bound does not hold day 350, the day is missing, and the lower bound is where it would go.


## The tool

```java
import java.util.Arrays;

public class FirstAndLastPosition {
    public static long looks;                            // records read, so we can count the work

    // The year's delivery log: n records sorted by day, from day 1 to day 365, busier toward December.
    public static int[] log(int n, long seed) {
        int[] count = new int[366];
        long x = seed;
        for (int i = 0; i < n; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            int a = 1 + (int) ((x >>> 33) % 365), b = 1 + (int) ((x >>> 13) % 365);
            count[Math.max(a, b)]++;
        }
        int[] g = new int[n];
        int w = 0;
        for (int d = 1; d <= 365; d++) for (int c = 0; c < count[d]; c++) g[w++] = d;
        return g;
    }

    // The first try: halve until some record of the day turns up, then walk out from it both ways to the
    // ends of the run.
    public static int[] rangeByWalking(int[] sorted, int day) {
        int lo = 0, hi = sorted.length - 1, at = -1;
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;
            looks++;
            if (sorted[mid] == day) { at = mid; break; }
            if (sorted[mid] < day) lo = mid + 1; else hi = mid - 1;
        }
        if (at < 0) return new int[] {-1, -1};
        int first = at, last = at;
        while (first > 0 && sorted[first - 1] == day) { looks++; first--; }
        while (last + 1 < sorted.length && sorted[last + 1] == day) { looks++; last++; }
        return new int[] {first, last};
    }

    // The turn: two halvings, never a walk. The first record of the day is the lower bound; the last is just
    // before the upper bound, the first record of a later day.
    public static int[] range(int[] sorted, int day) {
        long before = MonotonePredicate.tests + UpperBound.looks;
        int first = MonotonePredicate.lowerBound(sorted, day);
        int[] r = first == sorted.length || sorted[first] != day ? new int[] {-1, -1}
                                                                 : new int[] {first, UpperBound.upperBound(sorted, day) - 1};
        looks += MonotonePredicate.tests + UpperBound.looks - before;
        return r;
    }

    // Where a day would go if it is not in the log: the lower bound alone.
    public static int insertAt(int[] sorted, int day) { return MonotonePredicate.lowerBound(sorted, day); }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 34 and LC 35.
        assert Arrays.equals(range(new int[] {5, 7, 7, 8, 8, 10}, 8), new int[] {3, 4});
        assert Arrays.equals(range(new int[] {5, 7, 7, 8, 8, 10}, 6), new int[] {-1, -1});
        assert Arrays.equals(range(new int[0], 0), new int[] {-1, -1});
        assert insertAt(new int[] {1, 3, 5, 6}, 5) == 2 && insertAt(new int[] {1, 3, 5, 6}, 2) == 1 && insertAt(new int[] {1, 3, 5, 6}, 7) == 4;
        int[] small = log(3_000, 7L);
        for (int d = 0; d <= 366; d++) assert Arrays.equals(range(small, d), rangeByWalking(small, d));
        int[] year = log(1_000_000, 2026L);
        looks = 0; int[] a = rangeByWalking(year, 350); long slow = looks;
        looks = 0; int[] b = range(year, 350); long fast = looks;
        assert Arrays.equals(a, b);
        assert a[0] == 913_842 && a[1] == 919_168 && slow == 5_333 && fast == 40;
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
| First record at least the day | monotone-predicate | `MonotonePredicate.lowerBound` |
| First record after the day | upper-bound | `UpperBound.upperBound` |
| The year's log | new | `FirstAndLastPosition.log` |
| First try: find one, walk out | new | `FirstAndLastPosition.rangeByWalking` |
| Both ends by two halvings | new | `FirstAndLastPosition.range` |
| Where a missing day would go | new | `FirstAndLastPosition.insertAt` |


## What it costs

Two halvings, each about the logarithm of the log's length in looks, so 40 looks for a million records, however many records the day holds.


## Where it came from

Finding a range in a sorted row with the lower and upper bounds is how the C++ standard library defines equal_range [label: documented] [src: ISO/IEC 14882, the C++ standard, equal_range in the algorithms library].


## Unlocked

- LC 34 Find First and Last Position of Element in Sorted Array · anchor
- LC 35 Search Insert Position · anchor


## The hook

The florist lays out the letters of a shop sign, and some letters repeat: two Ls, two Os. The owner wants to see every different order of the letters, to pick the best-looking. Listing every order of the tiles gives the same word many times, once for each way of swapping two equal letters. How can each different order appear once?
