---
stop: andrew-monotone-chain
title: Andrew monotone chain
class: AndrewMonotoneChain
builds_on: sort-the-row stack
ideas: I-A0791
borrows:
status: draft
date: 2026-12-16
---

## The scene

A council is planting a new park on a field 30,000 metres on each side, and 100,000 old trees already stand on it, each at whole-metre coordinates. The council wants a fence around all of them that is as short as possible, so it will be stretched tight from tree to tree around the outside, like a rubber band let go around pegs. The fence builders need the list of trees that the fence will touch, including any tree standing exactly on a straight stretch between two corners.


## In hand

From stop 38 (sort the row) a row of numbers put in order. From stop 41 (stack) the pile where the last thing put on is the first taken off, with push, pop and a look at the top.


## First try

A pair of trees is a stretch of fence when every other tree lies on one side of the line through them, or on the line itself. Test every ordered pair of trees against the others, stopping at the first tree on the wrong side, and mark both trees of each pair that passes.


## The wall

On just the first 2,000 trees the first try makes 18,044,736 turn tests to find 21 fence trees. With all 100,000 trees there are nearly ten billion ordered pairs, and each needs at least one test.


## The turn

Sort the trees by x, then by y. Sweep left to right building the lower edge on a stack: before a tree goes on, pop every tree that would make the edge turn right. Sweep back from right to left for the upper edge. Trees in a straight line stay, since only right turns are popped. All 100,000 trees take 399,961 turn tests and give 32 fence trees.


## The tool

```java
public class AndrewMonotoneChain {
    public static long work;                             // turn tests made

    // Which way does the walk a -> b -> c turn? Positive is left, negative is right, zero is straight on.
    public static long cross(int[] a, int[] b, int[] c) {
        work++;
        return (long) (b[0] - a[0]) * (c[1] - a[1]) - (long) (b[1] - a[1]) * (c[0] - a[0]);
    }

    // The first try: a pair of trees is a stretch of fence when every other tree lies on the same side of the
    // line through them, or on it. Mark both trees of every such pair.
    public static boolean[] onFenceByPairs(int[][] t) {
        int n = t.length;
        boolean[] on = new boolean[n];
        if (n <= 3) { for (int i = 0; i < n; i++) on[i] = true; return on; }
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++) {
                if (i == j) continue;
                boolean allLeft = true;
                for (int k = 0; k < n && allLeft; k++)
                    if (k != i && k != j && cross(t[i], t[j], t[k]) < 0) allLeft = false;
                if (allLeft) { on[i] = true; on[j] = true; }
            }
        return on;
    }

    // The turn: sort the trees by x, then y. Sweep left to right building the lower edge on a stack: before
    // a tree goes on, pop every tree that would make the edge turn right. Sweep back right to left for the
    // upper edge. Trees in a straight line stay, since only right turns are popped.
    public static boolean[] onFence(int[][] t) {
        int n = t.length;
        boolean[] on = new boolean[n];
        if (n <= 3) { for (int i = 0; i < n; i++) on[i] = true; return on; }
        int[] codes = new int[n];                        // x and y in one number, so that sorting sorts both
        for (int i = 0; i < n; i++) codes[i] = t[i][0] * 32_768 + t[i][1];
        int[] order = SortTheRow.sorted(codes);
        int[][] p = new int[n][];
        for (int i = 0; i < n; i++) p[i] = new int[]{order[i] / 32_768, order[i] % 32_768};
        int[] lower = StopStack.newStack(n), upper = StopStack.newStack(n);
        for (int i = 0; i < n; i++) {
            while (StopStack.size(lower) >= 2 && cross(p[lower[StopStack.size(lower) - 1]], p[StopStack.peek(lower)], p[i]) < 0)
                StopStack.pop(lower);
            StopStack.push(lower, i);
        }
        for (int i = n - 1; i >= 0; i--) {
            while (StopStack.size(upper) >= 2 && cross(p[upper[StopStack.size(upper) - 1]], p[StopStack.peek(upper)], p[i]) < 0)
                StopStack.pop(upper);
            StopStack.push(upper, i);
        }
        boolean[] sortedOn = new boolean[n];
        for (int k = 1; k <= StopStack.size(lower); k++) sortedOn[lower[k]] = true;
        for (int k = 1; k <= StopStack.size(upper); k++) sortedOn[upper[k]] = true;
        // back from sorted places to the trees' own numbers: find each tree's code in the sorted row by halving
        for (int i = 0; i < n; i++) {
            int lo = 0, hi = n - 1;
            while (lo < hi) { int mid = (lo + hi) >>> 1; if (order[mid] < codes[i]) lo = mid + 1; else hi = mid; }
            on[i] = sortedOn[lo];
        }
        return on;
    }

    // Erect the Fence: the trees on the fence, as points.
    public static int[][] outerTrees(int[][] trees) {
        boolean[] on = onFence(trees);
        int count = 0;
        for (boolean b : on) if (b) count++;
        int[][] out = new int[count][];
        for (int i = 0, k = 0; i < trees.length; i++) if (on[i]) out[k++] = trees[i];
        return out;
    }

    // ---- the checks (not part of the tool)
    static int[][] trees(int n, int side, long seed) {
        int[][] t = new int[n][];
        java.util.HashSet<Long> used = new java.util.HashSet<>();
        for (int k = 0; k < n; ) {
            seed = seed * 0x5851F42D4C957F2DL + 1442695040888963407L;
            int x = (int) ((seed >>> 33) % side), y = (int) ((seed >>> 13) % side);
            if (!used.add((long) x * side + y)) continue;
            t[k++] = new int[]{x, y};
        }
        return t;
    }

    public static void selfCheck() {
        // LC 587: the six trees leave out (2, 2); three trees in a line are all on the fence.
        int[][] a = {{1, 1}, {2, 2}, {2, 0}, {2, 4}, {3, 3}, {4, 2}};
        boolean[] onA = onFence(a);
        assert onA[0] && !onA[1] && onA[2] && onA[3] && onA[4] && onA[5] && outerTrees(a).length == 5;
        assert outerTrees(new int[][]{{1, 2}, {2, 2}, {4, 2}}).length == 3;
        assert java.util.Arrays.equals(onFenceByPairs(a), onA);
        for (int s = 1; s <= 300; s++) {
            int[][] t = trees(4 + s % 30, 6 + s % 5, s);
            assert java.util.Arrays.equals(onFence(t), onFenceByPairs(t));
        }
        // The scene: 100,000 trees on a field 30,000 metres square, and the first try on its first 2,000.
        int[][] park = trees(100_000, 30_000, 2026);
        int[][] few = java.util.Arrays.copyOf(park, 2_000);
        work = 0; boolean[] slow = onFenceByPairs(few); long slowWork = work;
        work = 0; boolean[] fastFew = onFence(few); long fastFewWork = work;
        assert java.util.Arrays.equals(slow, fastFew);
        work = 0; boolean[] all = onFence(park); long allWork = work;
        int posts = 0;
        for (boolean b : all) if (b) posts++;
        int fewPosts = 0;
        for (boolean b : slow) if (b) fewPosts++;
        assert fewPosts == 21 && slowWork == 18_044_736 && fastFewWork == 7_972;
        assert posts == 32 && allWork == 399_961;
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
| Trees in order of x, then y | sort-the-row | `SortTheRow.sorted` |
| A stack for each edge | stack | `StopStack.newStack` |
| Putting a tree on the edge | stack | `StopStack.push` |
| Taking a wrong turn off | stack | `StopStack.pop` |
| The tree on top | stack | `StopStack.peek` |
| How many trees on the edge | stack | `StopStack.size` |
| Which way three trees turn | new | `AndrewMonotoneChain.cross` |
| First try: every pair against the rest | new | `AndrewMonotoneChain.onFenceByPairs` |
| Two sweeps with a stack | new | `AndrewMonotoneChain.onFence` |
| The fence trees as points | new | `AndrewMonotoneChain.outerTrees` |


## What it costs

The sort takes about n log n steps; each sweep pushes every tree once and pops it at most once, so the sweeps are in step with the trees. Space is the two stacks.


## Where it came from

Sorting the points and building the lower and upper hulls with a stack is Andrew's monotone chain [label: documented] [src: A. M. Andrew, Another efficient algorithm for convex hulls in two dimensions, Information Processing Letters 9(5), 1979].


## Unlocked

- LC 587 Erect the Fence · anchor


## The hook

Fifty weather stations each keep the times of their readings in a sorted list of 200 times. An engineer wants the shortest window of time that holds at least one reading from every station. Trying every pair of readings as the two ends of the window is slow. Can the window move forward by always advancing the station furthest behind?
