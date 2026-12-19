---
stop: skyline-sweep-line
title: Skyline sweep line
class: SkylineSweepLine
builds_on: meeting-rooms-sweep-line lazy-deletion-heap
ideas: I-A0036
borrows: ArrayList Arrays List PriorityQueue
status: draft
date: 2026-12-16
---

## The scene

The yard has joined an industrial estate ten kilometres long, and the estate wants a painted outline of all its sheds against the sky for the brochure. There are 20,000 sheds, each a rectangle seen from the road: a left edge, a right edge and a height, measured in centimetres along the estate. They overlap heavily, a tall warehouse hiding parts of a dozen low sheds, a low shed poking out beside a tall one. The painter needs only the points where the outline changes height, left to right, and nothing about the sheds behind. The estate office has the list of sheds and an evening.


## In hand

From stop 140 (meeting rooms sweep line) sorting the start and end points of intervals and sweeping them left to right, changing a count at each one. From stop 134 (lazy deletion heap) a max-heap whose finished items are not dug out at once but thrown away only when they reach the top.


## First try

Do it the painter's way. For every centimetre of the estate, find the tallest shed standing over it, then walk along and write down each place where that height changes.


## The wall

The sheds are up to 200 metres wide, so the columns take 199,274,528 steps, and the answer is only 40 outline points. Sweeping the 40,000 edges instead is the right idea, but at each edge the tallest standing shed is needed. Keeping the standing sheds in a plain list and reading it all at every edge costs 7,842,649 steps, because hundreds of sheds stand at once along the busy stretches.


## The turn

Sweep the edges in order with the standing sheds in a max-heap by height. At an edge, push every shed that starts there. Sheds that have ended are not dug out of the heap; only when one reaches the top, the one place where it matters, is it thrown away, and the next is checked. The top of the heap is then the outline's height just right of the edge, and a point is written when it differs from the last one. Each shed is pushed once and thrown away once, 40,000 heap entries for the whole estate, and each costs a step of the heap's height. The same 40 points come out.


## The tool

```java
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.PriorityQueue;

public class SkylineSweepLine {
    public static long steps;                            // columns, sheds or heap entries looked at
    static final long MUL = 0x5851F42D4C957F2DL;

    // The yard's sheds: left edge, right edge, height, along a frontage, none wider than widest.
    public static int[][] sheds(int n, int frontage, int widest, long seed) {
        int[][] s = new int[n][];
        long x = seed;
        for (int i = 0; i < n; i++) {
            x = x * MUL + 1442695040888963407L;
            int left = (int) ((x >>> 33) % (frontage - 1));
            x = x * MUL + 1442695040888963407L;
            int width = 1 + (int) ((x >>> 33) % Math.max(1, Math.min(frontage - left - 1, widest)));
            x = x * MUL + 1442695040888963407L;
            s[i] = new int[] {left, left + width, 1 + (int) ((x >>> 33) % 60)};
        }
        Arrays.sort(s, (p, q) -> Integer.compare(p[0], q[0]));
        return s;
    }

    // Where the height of a list of column heights changes, as outline points.
    static List<List<Integer>> changes(int[] height) {
        List<List<Integer>> out = new ArrayList<>();
        int last = 0;
        for (int x = 0; x < height.length; x++)
            if (height[x] != last) { out.add(List.of(x, height[x])); last = height[x]; }
        return out;
    }

    // First try: the painter's way. For every metre of frontage, the tallest shed over it.
    public static List<List<Integer>> byColumns(int[][] s, int frontage) {
        int[] height = new int[frontage + 1];
        for (int[] b : s)
            for (int x = b[0]; x < b[1]; x++) { steps++; height[x] = Math.max(height[x], b[2]); }
        return changes(height);
    }

    // Second try: sweep the edges, but keep the standing sheds in a plain list and read it all at every edge.
    public static List<List<Integer>> byReadingAll(int[][] s) {
        int[] xs = edges(s);
        List<int[]> standing = new ArrayList<>();
        List<List<Integer>> out = new ArrayList<>();
        int i = 0, last = 0;
        for (int x : xs) {
            while (i < s.length && s[i][0] == x) standing.add(s[i++]);
            int h = 0;
            for (int k = standing.size() - 1; k >= 0; k--) {
                steps++;
                int[] b = standing.get(k);
                if (b[1] <= x) { standing.set(k, standing.get(standing.size() - 1)); standing.remove(standing.size() - 1); }
                else h = Math.max(h, b[2]);
            }
            if (h != last) { out.add(List.of(x, h)); last = h; }
        }
        return out;
    }

    static int[] edges(int[][] s) {
        int[] xs = new int[2 * s.length];
        for (int i = 0; i < s.length; i++) { xs[2 * i] = s[i][0]; xs[2 * i + 1] = s[i][1]; }
        Arrays.sort(xs);
        int k = 0;
        for (int i = 0; i < xs.length; i++) if (i == 0 || xs[i] != xs[i - 1]) xs[k++] = xs[i];
        return Arrays.copyOf(xs, k);
    }

    // The turn: sweep the edges in order with the standing sheds in a max-heap by height. A shed that has
    // ended is not dug out; it is thrown away only when it reaches the top. The top is the outline's height.
    public static List<List<Integer>> getSkyline(int[][] buildings) {
        int[][] s = buildings.clone();
        Arrays.sort(s, (p, q) -> Integer.compare(p[0], q[0]));
        PriorityQueue<int[]> heap = new PriorityQueue<>((p, q) -> Integer.compare(q[2], p[2]));
        List<List<Integer>> out = new ArrayList<>();
        int i = 0, last = 0;
        for (int x : edges(s)) {
            while (i < s.length && s[i][0] == x) { steps++; heap.add(s[i++]); }
            while (!heap.isEmpty() && heap.peek()[1] <= x) { steps++; heap.poll(); }
            int h = heap.isEmpty() ? 0 : heap.peek()[2];
            if (h != last) { out.add(List.of(x, h)); last = h; }
        }
        return out;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert getSkyline(new int[][] {{2, 9, 10}, {3, 7, 15}, {5, 12, 12}, {15, 20, 10}, {19, 24, 8}}).toString()
            .equals("[[2, 10], [3, 15], [7, 12], [12, 0], [15, 10], [20, 8], [24, 0]]");
        assert getSkyline(new int[][] {{0, 2, 3}, {2, 5, 3}}).toString().equals("[[0, 3], [5, 0]]");
        for (long seed = 1; seed <= 40; seed++) {
            int f = 30 + (int) (seed * 11 % 200);
            int[][] s = sheds(1 + (int) (seed % 25), f, f / 5, seed);
            List<List<Integer>> a = byColumns(s, f);
            assert getSkyline(s).equals(a) && byReadingAll(s).equals(a);
        }
    }

    public static void main(String[] args) {
        selfCheck();
        int frontage = 1_000_000;
        int[][] s = sheds(20_000, frontage, 20_000, 272);
        steps = 0; List<List<Integer>> a = byColumns(s, frontage); long sa = steps;
        steps = 0; List<List<Integer>> b = byReadingAll(s); long sb = steps;
        steps = 0; List<List<Integer>> c = getSkyline(s);
        System.out.println("20000 sheds on 1000000 cm: columns " + sa + " steps, reading all " + sb + ", heap " + steps + "; " + c.size() + " outline points, same " + (a.equals(c) && b.equals(c)));
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Seeded sheds along the estate | new | `SkylineSweepLine.sheds` |
| First try: the tallest shed over every centimetre | new | `SkylineSweepLine.byColumns` |
| Second try: sweep, reading every standing shed | new | `SkylineSweepLine.byReadingAll` |
| The sweep with a heap that drops ended sheds late | new | `SkylineSweepLine.getSkyline` |


## What it costs

Sorting the 2n edges and the sheds, then one push and at most one pop per shed, each costing the logarithm of the heap size: about n log n in all, and the heap holds at most the sheds standing at once plus those not yet thrown away.


## Where it came from

Sweeping a line across a figure and keeping the active pieces in a sorted structure is the sweep-line method of computational geometry [label: documented] [src: M. I. Shamos and D. Hoey, Geometric intersection problems, 17th IEEE Symposium on Foundations of Computer Science, 1976]. The skyline as a teaching problem was set out by Manber [label: documented] [src: U. Manber, Introduction to Algorithms: A Creative Approach, Addison-Wesley, 1989].


## Unlocked

- LC 218 The Skyline Problem · anchor


## The hook

The brochure goes to print, and a delivery truck must cross the estate to a depot 1,000 kilometres away. It starts with a part tank, and fuel stations stand along the road, each with a known amount of fuel to give. Every stop costs half an hour, so the driver wants the fewest stops that still reach the depot. Stopping at every station is wasteful, and stopping only when the tank is low may mean the best station was passed long ago. What if the driver could decide later which of the passed stations to have stopped at, always taking the biggest one first?
