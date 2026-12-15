---
stop: slope-trick
title: Slope trick
class: SlopeTrick
builds_on: priority-queue tabulation
ideas: I-A0546
borrows: Arrays PriorityQueue
status: draft
date: 2026-12-15
---

## The scene

The fence along the main path has 100,000 posts, set in over many seasons, and their tops wander up and down. The surveyor's book records each height in its own fine units, as a whole number up to a billion. The steward wants the tops to never fall from the gate to the far end, so that the rail can be run along them. Raising or lowering a post costs a coin a unit. The steward wants the cheapest set of new heights, and, for comparison, the cost if the tops should instead never rise, or rise strictly at every post.


## In hand

- **Priority queue** (`StopPriorityQueue`): a bag that always hands out its largest item first, in about log n steps a time, without keeping the rest in order.
- **Tabulation**: one box per question, filled in an order where each needs only boxes already filled.
- **The running best**, through the stops before: walk a row keeping the least seen so far.


## First try

Fill a table over heights. For each post in turn keep one box for every height the post could end at: the least cost so far with this post at that height. A post at height v may follow any post at v or lower, so walk the heights from the bottom keeping the running least of the boxes of the post before, and add what moving this post to v costs. On 1,000 posts of up to 1,000 units it finds 250,037 coins after 1,000,000 boxes.


## The wall

The boxes are the posts times the heights, and the site book's heights run to a billion: 100,000 posts would fill 100,000,000,000,000 boxes. A post never needs to end at a height that no post already has, so the table can shrink to one box per given height. That brings 20,000 posts to 400,000,000 boxes in about two thirds of a second, but the whole fence still needs 10,000,000,000, and every box of every row is rewritten for every post.


## The turn

Look at a row of the table as a line drawn over the heights. Each post adds a V shape, the distance from its own height, and taking the running least from below flattens the line to the right of its lowest point. A line built from Vs and flattened stays a broken line that only bends upward, and its shape is fixed by where it bends. So do not keep the boxes; keep the bend heights, in a largest-first bag. A new post at height x adds a bend at x. If the tallest bend stands above x, the lowest point has to move: pay the difference, take the tallest bend out and put it back at x. Each post is a few steps in the bag.


## The tool

```java
import java.util.Arrays;
import java.util.PriorityQueue;

public class SlopeTrick {
    public static long work;                            // boxes filled or heap steps, to count the work

    // n post heights from 0 to top - 1 centimetres, from a seed.
    public static int[] posts(int n, int top, long seed) {
        int[] h = new int[n];
        for (int i = 0; i < n; i++) {
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            h[i] = (int) (seed % top);
        }
        return h;
    }

    // First try, a table over heights: least[v] is the least cost so far with the latest post at height v.
    // A post at v may follow any post at v or lower, so take the running least from the bottom up.
    public static long byHeights(int[] h, int top) {
        long[] least = new long[top];
        for (int x : h) {
            long best = Long.MAX_VALUE;
            for (int v = 0; v < top; v++) {
                work++;
                best = Math.min(best, least[v]);
                least[v] = best + Math.abs(x - v);
            }
        }
        return Arrays.stream(least).min().getAsLong();
    }

    // Second try: the posts only ever need to end at heights some post already has,
    // so the table needs one box per given height, not per centimetre.
    public static long byGivenHeights(int[] h) {
        int[] v = h.clone();
        Arrays.sort(v);
        long[] least = new long[v.length];
        for (int x : h) {
            long best = Long.MAX_VALUE;
            for (int k = 0; k < v.length; k++) {
                work++;
                best = Math.min(best, least[k]);
                least[k] = best + Math.abs(x - v[k]);
            }
        }
        return Arrays.stream(least).min().getAsLong();
    }

    // The turn: the row least[] is a broken line that only bends upward, and each bend is a height.
    // Keep the bends in a largest-first heap. A new post at x adds a bend at x; if the tallest bend
    // stands above x, the line's lowest point moves: pay the difference and move that bend down to x.
    public static long byBends(int[] h) {
        PriorityQueue<Integer> bends = StopPriorityQueue.largestFirst();
        long cost = 0;
        for (int x : h) {
            work++;
            bends.add(x);
            if (bends.peek() > x) {
                cost += bends.poll() - x;
                bends.add(x);
            }
        }
        return cost;
    }

    // The heights themselves: after each post the tallest bend is the best height for it so far;
    // walk back, never letting a post stand above the one after it.
    public static int[] heights(int[] h) {
        PriorityQueue<Integer> bends = StopPriorityQueue.largestFirst();
        int[] best = new int[h.length];
        for (int i = 0; i < h.length; i++) {
            bends.add(h[i]);
            if (bends.peek() > h[i]) { bends.poll(); bends.add(h[i]); }
            best[i] = bends.peek();
        }
        for (int i = h.length - 2; i >= 0; i--) best[i] = Math.min(best[i], best[i + 1]);
        return best;
    }

    // Never rising instead of never falling: the same bends, on the heights turned upside down.
    public static long neverRising(int[] h) {
        int[] flipped = new int[h.length];
        for (int i = 0; i < h.length; i++) flipped[i] = -h[i];
        return byBends(flipped);
    }

    // Strictly rising, by at least a centimetre a post: post i at height v is post i at v - i in a
    // never-falling row.
    public static long strictlyRising(int[] h) {
        int[] shifted = new int[h.length];
        for (int i = 0; i < h.length; i++) shifted[i] = h[i] - i;
        return byBends(shifted);
    }

    // Either way round, whichever is cheaper.
    public static long eitherWay(int[] h) {
        return Math.min(byBends(h), neverRising(h));
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert neverRising(new int[] {3, 2, 4, 5, 0}) == 4 && eitherWay(new int[] {3, 2, 4, 5, 0}) == 4 && byBends(new int[] {3, 2, 4, 5, 0}) == 6;
        assert byBends(new int[] {2, 2, 3, 4}) == 0 && byBends(new int[] {5, 1}) == 4;
        assert strictlyRising(new int[] {2, 2, 2}) == 2;
        for (long seed = 1; seed <= 8; seed++) {
            int[] h = posts(40, 50, seed);
            long a = byHeights(h, 50), b = byGivenHeights(h), c = byBends(h);
            assert a == b && b == c;
            int[] best = heights(h);
            long paid = 0;
            for (int i = 0; i < h.length; i++) {
                paid += Math.abs(h[i] - best[i]);
                if (i > 0) assert best[i - 1] <= best[i];
            }
            assert paid == c;
        }
    }

    public static void main(String[] args) {
        selfCheck();
        int[] small = posts(1000, 1000, 242);
        work = 0; long a = byHeights(small, 1000); long w1 = work;
        work = 0; long b = byGivenHeights(small); long w2 = work;
        work = 0; long c = byBends(small);
        System.out.println("1000 posts to 1000 cm: heights " + a + " after " + w1 + "; given heights " + b + " after " + w2 + "; bends " + c + " after " + work);
        int[] mid = posts(20000, 1_000_000_000, 2420);
        work = 0; long t0 = System.nanoTime(); long d = byGivenHeights(mid); long w3 = work, ms = (System.nanoTime() - t0) / 1_000_000;
        work = 0; t0 = System.nanoTime(); long e = byBends(mid); long ms2 = (System.nanoTime() - t0) / 1_000_000;
        System.out.println("20000 posts to a billion: given heights " + d + " after " + w3 + " boxes, " + ms + " ms; bends " + e + ", " + ms2 + " ms");
        int[] fence = posts(100000, 1_000_000_000, 2421);
        t0 = System.nanoTime();
        long f = byBends(fence);
        System.out.println("100000 posts: never falling " + f + " in " + (System.nanoTime() - t0) / 1_000_000 + " ms; never rising " + neverRising(fence)
                + "; strictly rising " + strictlyRising(fence));
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Post heights from a seed | new | `SlopeTrick.posts` |
| First try: one box per height | new | `SlopeTrick.byHeights` |
| One box per height some post has | new | `SlopeTrick.byGivenHeights` |
| A largest-first bag of bends | priority-queue | `StopPriorityQueue.largestFirst` |
| The bends, a post at a time | new | `SlopeTrick.byBends` |
| The new heights themselves | new | `SlopeTrick.heights` |
| Never rising | new | `SlopeTrick.neverRising` |
| Rising by at least one at every post | new | `SlopeTrick.strictlyRising` |
| Whichever way is cheaper | new | `SlopeTrick.eitherWay` |


## What it costs

Each post puts at most two bends into the bag and takes at most one out, so the fence costs about n times log n steps and room for n bends. The 1,000 posts take 1,000 rounds for the same 250,037 coins. The 20,000 posts with heights to a billion cost 5,186,763,754,467 coins either way, 9 milliseconds by bends against 629 by the table. The whole fence of 100,000 posts takes about 26 milliseconds: 26,071,998,864,343 coins never falling, 26,075,736,109,952 never rising, and 26,072,008,103,520 rising at every post.


## Where it came from

Fitting values that must stay in order as closely as possible to given ones is called isotonic regression, and it has long been studied in statistics [label: documented][src: Barlow, Bartholomew, Bremner and Brunk, Statistical Inference under Order Restrictions, Wiley, 1972]. Keeping only the bends of the cost line in heaps, known among competitive programmers as the slope trick, spread through contest editorials and blogs with no single author [label: folklore].


## Unlocked

- LC 2263 Make Array Non-decreasing or Non-increasing · structure
- LC 4124 Minimum Operations to Make Mountain Array II · constraint
- LC 4004 Minimum Moves to Balance Circular Array II · combo
- LC 4082 Minimum Operations to Stabilize a Binary Tree · combo
- LC 4118 Minimum Operations to Make Mountain Array I · anchor


## The hook

For the closing gala the prize envelopes of stop 76 come back, but this time they sit in a ring round the carousel, 30 of them, and the rule is the same: no two taken envelopes side by side. In a ring the first envelope and the last are neighbours too. The row's two-box walk has nowhere to start. How do you turn a ring back into a row?
