---
stop: minimum-arrows-to-burst-balloons
title: Minimum arrows to burst balloons
class: MinimumArrowsToBurstBalloons
builds_on: interval-scheduling-sorted-by-end
ideas: I-A0034
borrows: ArrayList Arrays List
status: draft
date: 2026-12-16
---

## The scene

The depot's 40 vans each stand in the yard for a stretch of the working day, from arrival to departure, counted in minutes from opening. The safety inspector must see every van while it is there, and one walk through the yard checks every van present at that minute, including one arriving or leaving right then. The inspector has other depots to cover and wants the fewest walks that still see all 40 vans, and the minutes at which to make them.


## In hand

From stop 292 (interval scheduling sorted by end) the crane's walk: sort the jobs by their end and keep each one that starts after the last kept end, which finds the most jobs with nothing in common.


## First try

Walk through the yard once for every van, at the minute it arrives. Every van is certainly seen, and each walk has a clear reason. Or, to find the true fewest, try every set of walk times.


## The wall

One walk per van means 40 walks, and most of them see vans that an earlier walk already saw. Trying sets is exact but slow: the first 16 vans alone take 36,857 sets to find that 8 walks do, and each extra van doubles the sets. The 40 vans are out of reach.


## The turn

Sort the vans by departure. The van that leaves first must be seen by some walk at or before it leaves, and the latest such minute, its departure, sees every other van present then. So walk at that minute, cross off every van it sees, and repeat with the first van not yet seen. Here that makes 11 walks. Nothing can do better: the walk also picks 11 vans with no minute in common, the crane's count from stop 292, and no single walk sees two of them.


## The tool

```java
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MinimumArrowsToBurstBalloons {

    // First try: one visit for each van, at its arrival.
    public static int oneVisitEach(int[][] stays) {
        return stays.length;
    }

    public static long sets = 0;

    // Exact but slow: try every set of visit times taken from the departures, smallest sets first.
    public static int fewestByTrying(int[][] stays) {
        int n = stays.length;
        sets = 0;
        for (int size = 0; size <= n; size++) {
            for (long pick = 0; pick < (1L << n); pick++) {
                if (Long.bitCount(pick) != size) continue;
                sets++;
                if (seesAll(stays, pick)) return size;
            }
        }
        return n;
    }

    private static boolean seesAll(int[][] stays, long pick) {
        for (int[] van : stays) {
            boolean seen = false;
            for (int k = 0; k < stays.length && !seen; k++) {
                if ((pick >> k & 1) == 1) {
                    long t = stays[k][1];
                    seen = van[0] <= t && t <= van[1];
                }
            }
            if (!seen) return false;
        }
        return true;
    }

    // The turn: by departure, visit when the first van not yet seen leaves.
    public static List<Long> visitTimes(int[][] stays) {
        int[][] s = stays.clone();
        Arrays.sort(s, (a, b) -> Integer.compare(a[1], b[1]));
        List<Long> times = new ArrayList<>();
        long last = Long.MIN_VALUE;
        for (int[] van : s) {
            if (times.isEmpty() || van[0] > last) {
                last = van[1];
                times.add(last);
            }
        }
        return times;
    }

    public static int findMinArrowShots(int[][] points) {
        return visitTimes(points).size();
    }

    // The same count from the other side: the most stays with no moment in common.
    public static int mostApart(int[][] stays) {
        return IntervalSchedulingSortedByEnd.findLongestChain(stays);
    }

    // ---- the checks (not part of the tool)

    private static long seed = 17;

    private static int roll(int k) {
        seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
        return (int) ((seed >>> 16) % k);
    }

    private static int[][] day(int n, int span, int longest) {
        int[][] d = new int[n][];
        for (int i = 0; i < n; i++) {
            int a = roll(span);
            d[i] = new int[] {a, a + roll(longest)};
        }
        return d;
    }

    public static void selfCheck() {
        assert findMinArrowShots(new int[][] {{10, 16}, {2, 8}, {1, 6}, {7, 12}}) == 2;
        assert findMinArrowShots(new int[][] {{1, 2}, {3, 4}, {5, 6}, {7, 8}}) == 4;
        assert findMinArrowShots(new int[][] {{1, 2}, {2, 3}, {3, 4}, {4, 5}}) == 2;
        assert findMinArrowShots(new int[][] {{-2147483648, 2147483647}}) == 1;
        assert findMinArrowShots(new int[][] {{-2147483646, -2147483645}, {2147483646, 2147483647}}) == 2;

        for (int round = 0; round < 150; round++) {
            int[][] d = day(1 + round % 10, 40, 12);
            int fast = findMinArrowShots(d);
            assert fast == fewestByTrying(d);
            assert fast == mostApart(d);
            List<Long> times = visitTimes(d);
            for (int[] van : d) {
                boolean seen = false;
                for (long t : times) seen |= van[0] <= t && t <= van[1];
                assert seen;
            }
        }
    }

    public static void main(String[] args) {
        selfCheck();
        seed = 40;
        int[][] yard = day(40, 600, 120);
        System.out.println("40 vans, one visit each: " + oneVisitEach(yard));
        List<Long> times = visitTimes(yard);
        System.out.println("40 vans, by departure: " + times.size() + " visits");
        System.out.println("most vans with no moment shared: " + mostApart(yard));
        int[][] first16 = Arrays.copyOf(yard, 16);
        int slow = fewestByTrying(first16);
        System.out.println("16 vans, every set: " + slow + " after " + String.format("%,d", sets) + " sets");
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Most stays with no minute shared | interval-scheduling-sorted-by-end | `IntervalSchedulingSortedByEnd.findLongestChain` |
| First try: one walk per van | new | `MinimumArrowsToBurstBalloons.oneVisitEach` |
| Exact but slow, every set of walks | new | `MinimumArrowsToBurstBalloons.fewestByTrying` |
| Walk when the first unseen van leaves | new | `MinimumArrowsToBurstBalloons.visitTimes` |
| Minimum Number of Arrows to Burst Balloons | new | `MinimumArrowsToBurstBalloons.findMinArrowShots` |
| The same count from the other side | new | `MinimumArrowsToBurstBalloons.mostApart` |


## What it costs

One sort of the n stays by departure, about n log n comparisons, then one pass, and a list holding one minute for each walk.


## Where it came from

Stabbing intervals with the fewest points by sorting on right ends, and its match with the most disjoint intervals, is a long-known greedy result on intervals, taught widely without one first source [label: folklore].


## Unlocked

- LC 452 Minimum Number of Arrows to Burst Balloons · anchor


## The hook

The depot is repainting its sign, and the owner wants the name to read the same from both ends. The painter may only add letters at the front, since the rest of the board is already bolted to the wall. Checking every possible front, one length at a time, means reading the name again and again. What is the fewest letters to add?
