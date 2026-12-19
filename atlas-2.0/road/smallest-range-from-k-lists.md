---
stop: smallest-range-from-k-lists
title: Smallest range from K lists
class: SmallestRangeFromKLists
builds_on: priority-queue running-best
ideas: I-A0858
borrows: List, PriorityQueue
status: draft
date: 2026-12-16
---

## The scene

Fifty weather stations across a region each keep the times of their readings for one day, in seconds after midnight, as a sorted list of 200 times; the gaps between readings vary from a second to about a quarter of an hour. An engineer checking the clocks wants the shortest window of time that holds at least one reading from every one of the fifty stations, and if two windows are equally short, the earlier one. The answer here is a window from second 13,671 to second 14,166.


## In hand

From stop 124 (priority queue) the bag that always gives up its smallest item first, in a few steps. From stop 12 (running best) one value carried along and updated in a step, here the latest reading held.


## First try

Take each reading in turn as the window's start. For each station walk its list from the beginning to its first reading at or after that start; the window must stretch to the latest of those. Keep the narrowest window found.


## The wall

Ten thousand starts, each walking fifty lists from the beginning: the first try looks at 43,265,477 readings. Longer lists make every walk longer and add more starts, so the work grows with the square of the readings per station.


## The turn

Hold one reading from each station, starting with each first reading. The window from the smallest held to the largest held covers every station, and only moving the smallest forward can make it narrower. So keep the held readings in a bag that gives up its smallest first, swap that reading for the next from the same station, and carry the largest held. Stop when a station runs out: 9,007 readings taken.


## The tool

```java
import java.util.List;
import java.util.PriorityQueue;

public class SmallestRangeFromKLists {
    public static long work;                             // readings looked at, or taken from the bag

    // Is window [a, b] better than [c, d]: narrower, or as narrow and earlier?
    public static boolean better(long a, long b, long c, long d) {
        return b - a < d - c || (b - a == d - c && a < c);
    }

    // The first try: take each reading in turn as the window's start. For each station walk its list from
    // the beginning to its first reading at or after the start; the window must reach the latest of these.
    public static int[] rangeByWalking(int[][] lists) {
        long bestLo = 0, bestHi = Long.MAX_VALUE;
        for (int[] from : lists)
            for (int lo : from) {
                long hi = lo;
                boolean all = true;
                for (int[] list : lists) {
                    int i = 0;
                    while (i < list.length && list[i] < lo) { work++; i++; }
                    work++;
                    if (i == list.length) { all = false; break; }
                    hi = Math.max(hi, list[i]);
                }
                if (all && better(lo, hi, bestLo, bestHi)) { bestLo = lo; bestHi = hi; }
            }
        return new int[]{(int) bestLo, (int) bestHi};
    }

    // The turn: hold one reading from each station, starting with each one's first. The window from the
    // smallest held to the largest held covers every station. Only moving the smallest forward can make the
    // window narrower, so take it out of a bag that gives up its smallest first, put in that station's next
    // reading, and carry the largest held as a running best. Stop when a station runs out.
    public static int[] smallestRange(List<List<Integer>> nums) {
        PriorityQueue<int[]> bag = new PriorityQueue<>((x, y) -> Integer.compare(x[0], y[0]));
        int largest = Integer.MIN_VALUE;
        for (int s = 0; s < nums.size(); s++) {
            int v = nums.get(s).get(0);
            bag.add(new int[]{v, s, 0});
            largest = Math.max(largest, v);
        }
        long bestLo = 0, bestHi = Long.MAX_VALUE;
        while (true) {
            int[] low = bag.poll();
            work++;
            if (better(low[0], largest, bestLo, bestHi)) { bestLo = low[0]; bestHi = largest; }
            List<Integer> list = nums.get(low[1]);
            if (low[2] + 1 == list.size()) break;       // this station has nothing later: no window can start later
            int v = list.get(low[2] + 1);
            bag.add(new int[]{v, low[1], low[2] + 1});
            largest = Math.max(largest, v);
        }
        return new int[]{(int) bestLo, (int) bestHi};
    }

    // ---- the checks (not part of the tool)
    static List<List<Integer>> asLists(int[][] a) {
        List<List<Integer>> out = new java.util.ArrayList<>();
        for (int[] row : a) {
            List<Integer> l = new java.util.ArrayList<>();
            for (int v : row) l.add(v);
            out.add(l);
        }
        return out;
    }

    public static void selfCheck() {
        // LC 632: [20, 24]; and [1, 1] when every list holds 1, 2, 3.
        int[][] a = {{4, 10, 15, 24, 26}, {0, 9, 12, 20}, {5, 18, 22, 30}};
        assert java.util.Arrays.equals(smallestRange(asLists(a)), new int[]{20, 24});
        assert java.util.Arrays.equals(rangeByWalking(a), new int[]{20, 24});
        int[][] b = {{1, 2, 3}, {1, 2, 3}, {1, 2, 3}};
        assert java.util.Arrays.equals(smallestRange(asLists(b)), new int[]{1, 1});
        long seed = 9;
        for (int t = 0; t < 300; t++) {
            int k = 1 + t % 6;
            int[][] c = new int[k][];
            for (int s = 0; s < k; s++) {
                c[s] = new int[1 + (t + s) % 7];
                int v = 0;
                for (int i = 0; i < c[s].length; i++) {
                    seed = seed * 0x5851F42D4C957F2DL + 1442695040888963407L;
                    v += (int) ((seed >>> 33) % 9);
                    c[s][i] = v;
                }
            }
            assert java.util.Arrays.equals(smallestRange(asLists(c)), rangeByWalking(c));
        }
        // The scene: 50 stations, 200 readings each, times in seconds over a day.
        int[][] st = new int[50][200];
        seed = 632;
        for (int s = 0; s < 50; s++) {
            int v = 0;
            for (int i = 0; i < 200; i++) {
                seed = seed * 0x5851F42D4C957F2DL + 1442695040888963407L;
                v += 1 + (int) ((seed >>> 33) % 860);
                st[s][i] = v;
            }
        }
        work = 0; int[] slow = rangeByWalking(st); long slowWork = work;
        work = 0; int[] fast = smallestRange(asLists(st)); long fastWork = work;
        assert java.util.Arrays.equals(slow, fast);
        assert slow[0] == 13_671 && slow[1] == 14_166 && slowWork == 43_265_477 && fastWork == 9_007;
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
| Narrower, or as narrow and earlier | new | `SmallestRangeFromKLists.better` |
| First try: walk every list for every start | new | `SmallestRangeFromKLists.rangeByWalking` |
| A bag of held readings, smallest out first | new | `SmallestRangeFromKLists.smallestRange` |


## What it costs

Each reading enters and leaves the bag at most once, and each bag step takes a number of compares in step with the logarithm of the number of stations. Space is the bag, one reading per station.


## Where it came from

Moving the smallest of k heads forward with a heap is the same step as merging k sorted lists, a standard technique [label: folklore].


## Unlocked

- LC 632 Smallest Range · anchor


## The hook

A survey team has the heights of 5,000 hill tops and wants the millionth smallest difference among all pairs of heights. There are 12,497,500 pairs. Listing them all and sorting the list would take a long time and a great deal of memory. Can the answer be found by guessing a difference and counting the pairs within it?
