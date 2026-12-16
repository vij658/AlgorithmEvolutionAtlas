---
stop: paint-house-k-colors
title: Paint house K colors
class: PaintHouseKColors
builds_on: paint-house running-max-min-arrays
ideas: I-A0507
borrows:
status: draft
date: 2026-12-16
---

## The scene

A town is repainting a street of 1,000 houses, and the paint shop stocks 50 colours. Each house has asked for quotes, so each house has its own price for each of the 50 colours, between 1 and 100. The town's rule is that no two neighbouring houses may share a colour, so the street does not look like one long wall. The council wants the cheapest way to paint the whole street under that rule, and it wants the answer worked out again each time a house sends in a new quote.


## In hand

From stop 237 (paint house) the row of cheapest totals, one for each colour the last house could end in, carried from house to house. From stop 62 (running max and min arrays) the running smallest value from one side of a row, filled in one pass.


## First try

Carry the row of totals as in stop 237. For each house and each colour, look at every other colour of the house before, keep the cheapest of their totals, and add this house's price for the colour.


## The wall

Each colour of each house looks at 49 others, so the street takes 2,447,550 looks to find the cheapest total of 2,455. A shop with twice the colours means four times the looks for every house on the street.


## The turn

The cheapest earlier total of another colour is the cheaper of the cheapest to the left of this colour and the cheapest to its right in the row of totals. Running minima from the right, as in stop 62, and one carried from the left give both in two passes. Each house costs about two passes over its colours: 99,900 looks and the same 2,455.


## The tool

```java
public class PaintHouseKColors {
    public static long work;                             // totals compared

    // The first try: for each house and each colour, look at every other colour of the house before and keep
    // the cheapest total. With k colours that is about k times k looks a house.
    public static int cheapestByComparing(int[][] price) {
        int k = price[0].length;
        int[] end = price[0].clone();
        for (int s = 1; s < price.length; s++) {
            int[] next = new int[k];
            for (int c = 0; c < k; c++) {
                int bestBefore = Integer.MAX_VALUE;
                for (int d = 0; d < k; d++) {
                    if (d == c) continue;
                    work++;
                    bestBefore = Math.min(bestBefore, end[d]);
                }
                next[c] = price[s][c] + bestBefore;
            }
            end = next;
        }
        int best = Integer.MAX_VALUE;
        for (int v : end) best = Math.min(best, v);
        return best;
    }

    // The turn: the cheapest earlier total of another colour is the cheapest of those to the left of c or to
    // the right of c in the row of totals. Running minima from each side, as in stop 62, give both in two
    // passes, so each house costs about three passes over its colours.
    public static int minCostII(int[][] costs) {
        int k = costs[0].length;
        if (k == 1) return costs.length == 1 ? costs[0][0] : -1;
        int[] end = costs[0].clone();
        for (int s = 1; s < costs.length; s++) {
            int[] right = RunningMaxMinArrays.smallestFromRight(end);
            work += k;
            int[] next = new int[k];
            int leftBest = Integer.MAX_VALUE;            // the smallest total strictly to the left of c
            for (int c = 0; c < k; c++) {
                work++;
                int other = Math.min(leftBest, c + 1 < k ? right[c + 1] : Integer.MAX_VALUE);
                next[c] = costs[s][c] + other;
                leftBest = Math.min(leftBest, end[c]);
            }
            end = next;
        }
        int best = Integer.MAX_VALUE;
        for (int v : end) best = Math.min(best, v);
        return best;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 265's shape: [[1, 5, 3], [2, 9, 4]] costs 5; one house, one colour costs its price.
        assert minCostII(new int[][]{{1, 5, 3}, {2, 9, 4}}) == 5 && minCostII(new int[][]{{1, 3}, {2, 4}}) == 5;
        assert minCostII(new int[][]{{8}}) == 8 && cheapestByComparing(new int[][]{{1, 5, 3}, {2, 9, 4}}) == 5;
        for (int t = 0; t < 200; t++) {
            int[][] p = PaintHouse.prices(1 + t % 9, 2 + t % 7, 31L * t + 1);
            int a = minCostII(p), b = cheapestByComparing(p), c = PaintHouse.bestManyColours(p);
            assert a == b && b == c;
        }
        // The scene: 1,000 houses and 50 colours.
        int[][] street = PaintHouse.prices(1000, 50, 1000);
        work = 0; int slow = cheapestByComparing(street); long slowWork = work;
        work = 0; int fast = minCostII(street); long fastWork = work;
        assert slow == 2_455 && fast == 2_455 && slowWork == 2_447_550 && fastWork == 99_900;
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
| Quotes for every house and colour | paint-house | `PaintHouse.prices` |
| First try: every other colour before | new | `PaintHouseKColors.cheapestByComparing` |
| Running smallest from the right | running-max-min-arrays | `RunningMaxMinArrays.smallestFromRight` |
| Cheapest of the others from both sides | new | `PaintHouseKColors.minCostII` |


## What it costs

Two passes over the colours for each house, so time in step with houses times colours, and two rows of totals in space. Keeping just the cheapest and second cheapest totals, as stop 237 did, gives the same bound.


## Where it came from

Splitting the best of the other choices into the best on each side, or the two best overall, is a standard way to drop a factor of k from this kind of table [label: folklore].


## Unlocked

- LC 265 Paint House II · anchor


## The hook

A word game keeps a list of 5,000 words and looks for every pair whose joining reads the same forwards and backwards, as top and pot make toppot. Trying every ordered pair means nearly 25 million joins, each read from both ends. Can each word find its partners by looking up reversed pieces of itself?
