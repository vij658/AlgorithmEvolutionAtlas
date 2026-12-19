---
stop: furthest-building-reachable
title: Furthest building reachable
class: FurthestBuildingReachable
builds_on: priority-queue one-pass-over-the-row
ideas: I-A0859
borrows: PriorityQueue
status: draft
date: 2026-12-16
---

## The scene

A roof runner sets out along a street of 3,000 buildings, from 1 to 100 floors high, carrying 30,000 bricks and 20 ladders. Stepping down to a lower roof is free. A climb to a higher roof needs either one ladder or as many bricks as floors climbed, and neither can be used twice. The runner wants to know the furthest building that can be reached, and the race marshals want to check that claim before the start of the race.


## In hand

From stop 124 (priority queue) a bag that always gives up its smallest item first, and the first try of looking through a whole row for its largest. From stop 10 (one pass over the row) the habit of reading a row once from left to right.


## First try

At each building, list every climb so far, let the 20 ladders take the 20 largest climbs, found by scanning the list, and check whether the bricks cover all the rest.


## The wall

Every building lists and scans all the climbs before it again, so reaching building 1,896 costs 18,655,317 climbs looked at. Each new building redoes the same choice of ladders from nothing, though only one climb has been added.


## The turn

Walk once. Put every climb on a ladder for now, into a bag that gives up its smallest climb first. When the bag holds more climbs than there are ladders, take the smallest climb off its ladder and pay for it in bricks. The ladders always hold the largest climbs so far, and the run ends when the bricks go below zero. The same building 1,896 costs 9,721 comparisons.


## The tool

```java
import java.util.PriorityQueue;

public class FurthestBuildingReachable {
    public static long work;                             // climbs looked at or compared

    // The rooftops: n buildings from 1 to 100 floors high.
    public static int[] heights(int n, long seed) {
        int[] h = new int[n];
        long x = seed;
        for (int i = 0; i < n; i++) {
            x = x * 0x5851F42D4C957F2DL + 1442695040888963407L;
            h[i] = 1 + (int) ((x >>> 33) % 100);
        }
        return h;
    }

    // The first try: for each building in turn, list every climb up to it, let the ladders take the largest
    // climbs, found by scanning the list, and see whether the bricks cover the rest.
    public static int furthestByRechecking(int[] h, int bricks, int ladders) {
        int[] climbs = new int[h.length];
        int count = 0;
        for (int i = 1; i < h.length; i++) {
            if (h[i] > h[i - 1]) climbs[count++] = h[i] - h[i - 1];
            int[] row = new int[count];
            for (int k = 0; k < count; k++) row[k] = climbs[k];
            int size = count;
            for (int l = 0; l < ladders && size > 0; l++) {
                StopPriorityQueue.compares = 0;
                StopPriorityQueue.takeLargestByScanning(row, size);
                work += StopPriorityQueue.compares;
                size--;
            }
            long paid = 0;
            for (int k = 0; k < size; k++) { work++; paid += row[k]; }
            if (paid > bricks) return i - 1;
        }
        return h.length - 1;
    }

    // The turn: walk once. Every climb goes up a ladder for now, into a heap that gives up its smallest
    // first. When there are more climbs than ladders, take the smallest climb off its ladder and pay for it
    // in bricks. The ladders always hold the largest climbs so far.
    public static int furthest(int[] h, int bricks, int ladders) {
        PriorityQueue<Integer> onLadders = StopPriorityQueue.smallestFirst();
        StopPriorityQueue.compares = 0;
        for (int i = 1; i < h.length; i++) {
            int climb = h[i] - h[i - 1];
            if (climb <= 0) continue;
            onLadders.add(climb);
            if (onLadders.size() > ladders) bricks -= onLadders.poll();
            if (bricks < 0) { work += StopPriorityQueue.compares; return i - 1; }
        }
        work += StopPriorityQueue.compares;
        return h.length - 1;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 1642: [4,2,7,6,9,14,12] with 5 bricks, 1 ladder gives 4; [4,12,2,7,3,18,20,3,19] with 10, 2
        // gives 7; [14,3,19,3] with 17, 0 gives 3.
        assert furthest(new int[] {4, 2, 7, 6, 9, 14, 12}, 5, 1) == 4;
        assert furthest(new int[] {4, 12, 2, 7, 3, 18, 20, 3, 19}, 10, 2) == 7;
        assert furthest(new int[] {14, 3, 19, 3}, 17, 0) == 3;
        for (long seed = 1; seed <= 30; seed++) {
            int[] h = heights(20 + (int) seed * 3, seed);
            for (int ladders = 0; ladders <= 4; ladders++)
                assert furthest(h, 300, ladders) == furthestByRechecking(h, 300, ladders);
        }
        int[] city = heights(3_000, 2026L);
        work = 0; int slow = furthestByRechecking(city, 30_000, 20); long rechecked = work;
        work = 0; int fast = furthest(city, 30_000, 20); long compared = work;
        assert slow == fast && fast == 1_896 && rechecked == 18_655_317 && compared == 9_721;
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
| Find the largest by scanning | priority-queue | `StopPriorityQueue.takeLargestByScanning` |
| A bag that gives up its smallest first | priority-queue | `StopPriorityQueue.smallestFirst` |
| The street of buildings | new | `FurthestBuildingReachable.heights` |
| First try: choose the ladders again at every building | new | `FurthestBuildingReachable.furthestByRechecking` |
| Ladders for the largest climbs, in a heap | new | `FurthestBuildingReachable.furthest` |


## What it costs

Each climb goes into the bag once and may come out once, so time in step with the buildings times the logarithm of the ladders, and room for one climb per ladder.


## Where it came from

Keeping the largest choices so far in a heap and paying for the rest from a budget is a standard greedy pattern with no single first source [label: folklore].


## Unlocked

- LC 1642 Furthest Building You Can Reach · anchor


## The hook

A ribbon 2,000 centimetres long is to be cut into whole-centimetre pieces so that the product of their lengths is as large as possible. Trying every way to cut it is out of the question. Which cut is best, and does the answer follow a simple pattern?
