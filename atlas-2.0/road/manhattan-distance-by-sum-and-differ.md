---
stop: manhattan-distance-by-sum-and-differ
title: Manhattan distance by sum and difference
class: ManhattanDistanceBySumAndDiffer
builds_on:
ideas: I-W0025
borrows:
status: draft
date: 2026-12-15
---

## The scene

The café now delivers cakes across town, and the town is a grid: streets run east to west and north to south, 10,000 blocks each way. A van cannot cut across a block, so three blocks east and four north is a drive of seven blocks, not the five a crow would fly. The manager has the street corners of 20,000 customers and wants the two that lie farthest apart by road, because that is the run the new van must manage in one go.

## In hand

From Every pair once you know how to visit every pair of a list exactly once, and that 20,000 items make 199,990,000 pairs. From Running best you know how to carry the largest and the smallest seen so far along a row in one pass. This chapter needs nothing from earlier code: only adding, subtracting and comparing, and one small observation about the grid.

## First try

Measure every pair. For each two corners add the gap east to west and the gap north to south, and keep the largest drive found, as Running best keeps a largest. It is plainly right, and for a few hundred customers it finishes before the kettle boils.

## The wall

For 20,000 customers it works out 199,990,000 distances, and the list will grow with the business: doubling the customers quadruples the pairs. A running best cannot help directly, because a distance belongs to a pair, not to one corner. You cannot keep the farthest corner from the start in one pass, since the two ends of the longest drive might both lie in the middle of the list.

## The turn

Turn the map by a quarter of a right angle. For each corner write down two new numbers: its sum, x plus y, and its difference, x minus y. Take two corners, 2 east and 9 north against 7 east and 1 north. The drive between them is 5 plus 8, 13 blocks. Their sums are 11 and 8, three apart; their differences are minus 7 and 6, thirteen apart. The drive is always the larger of those two gaps, because when the gaps east and north go the same way the sum adds them, and when they go opposite ways the difference does.

Now each new number belongs to one corner, and a running best works again. In one pass keep the largest and smallest sum and the largest and smallest difference. The farthest drive is the wider of the two spreads: 19,852 blocks among the 20,000 customers, found with four comparisons per corner instead of 199,990,000 distances. Only a corner at one of the four extremes can end the longest drive, which also tells you which single corner to drop if you want the longest drive as short as possible.

## The tool

```java
public class ManhattanDistanceBySumAndDiffer {
    public static long measured;                         // distances worked out

    public static int abs(int v) { return v < 0 ? -v : v; }

    // Blocks between two corners of the street grid: the gap east-west plus the gap north-south.
    public static int blocks(int[] a, int[] b) {
        measured++;
        return abs(a[0] - b[0]) + abs(a[1] - b[1]);
    }

    // The café's customers: n street corners on a grid 10,000 blocks wide, scattered by a fixed rule.
    public static int[][] addresses(int n) {
        int[][] p = new int[n][2];
        long r = 12_345;
        for (int i = 0; i < n; i++) {
            r = (r * 1_103_515_245L + 12_345) % 2_147_483_648L;
            p[i][0] = (int) (r % 10_000);
            r = (r * 1_103_515_245L + 12_345) % 2_147_483_648L;
            p[i][1] = (int) (r % 10_000);
        }
        return p;
    }

    // The first try: measure every pair and keep the largest.
    public static int farthestByEveryPair(int[][] p) {
        int best = 0;
        for (int i = 0; i < p.length; i++)
            for (int j = i + 1; j < p.length; j++) {
                int d = blocks(p[i], p[j]);
                if (d > best) best = d;
            }
        return best;
    }

    // |dx| + |dy| is the larger of |change in x + y| and |change in x - y|. So keep the largest and smallest
    // x + y and x - y in one pass; the farthest pair is the wider of the two spreads.
    public static int farthest(int[][] p) {
        int maxS = Integer.MIN_VALUE, minS = Integer.MAX_VALUE, maxD = Integer.MIN_VALUE, minD = Integer.MAX_VALUE;
        for (int[] q : p) {
            int s = q[0] + q[1], d = q[0] - q[1];
            if (s > maxS) maxS = s;
            if (s < minS) minS = s;
            if (d > maxD) maxD = d;
            if (d < minD) minD = d;
        }
        return Math.max(maxS - minS, maxD - minD);
    }

    // The same spread with one corner left out.
    public static int farthestWithout(int[][] p, int skip) {
        int maxS = Integer.MIN_VALUE, minS = Integer.MAX_VALUE, maxD = Integer.MIN_VALUE, minD = Integer.MAX_VALUE;
        for (int i = 0; i < p.length; i++) {
            if (i == skip) continue;
            int s = p[i][0] + p[i][1], d = p[i][0] - p[i][1];
            if (s > maxS) maxS = s;
            if (s < minS) minS = s;
            if (d > maxD) maxD = d;
            if (d < minD) minD = d;
        }
        return Math.max(maxS - minS, maxD - minD);
    }

    // Leave out one corner to make the farthest pair as close as possible. Only a corner at one of the four
    // extremes can change the answer, so try leaving out each of those four.
    public static int smallestFarthestAfterRemovingOne(int[][] p) {
        int[] extreme = new int[4];
        for (int i = 1; i < p.length; i++) {
            int s = p[i][0] + p[i][1], d = p[i][0] - p[i][1];
            if (s > p[extreme[0]][0] + p[extreme[0]][1]) extreme[0] = i;
            if (s < p[extreme[1]][0] + p[extreme[1]][1]) extreme[1] = i;
            if (d > p[extreme[2]][0] - p[extreme[2]][1]) extreme[2] = i;
            if (d < p[extreme[3]][0] - p[extreme[3]][1]) extreme[3] = i;
        }
        int best = Integer.MAX_VALUE;
        for (int e : extreme) best = Math.min(best, farthestWithout(p, e));
        return best;
    }

    // You run from the start to the target; ghosts run too, at the same speed. A ghost that is as close to the
    // target as you are can wait for you there, so you escape only if you are strictly closer than every ghost.
    public static boolean canEscape(int[][] ghosts, int[] target) {
        int mine = blocks(new int[]{0, 0}, target);
        for (int[] g : ghosts) if (blocks(g, target) <= mine) return false;
        return true;
    }

    // The nearest corner sharing a street with (x, y): same x or same y. Ties go to the earlier corner.
    public static int nearestOnSameStreet(int x, int y, int[][] p) {
        int best = -1, bestDist = Integer.MAX_VALUE;
        for (int i = 0; i < p.length; i++) {
            if (p[i][0] != x && p[i][1] != y) continue;
            int d = blocks(new int[]{x, y}, p[i]);
            if (d < bestDist) { bestDist = d; best = i; }
        }
        return best;
    }

    // Every cell of a grid, nearest to (r0, c0) first: drop each cell into the box for its distance,
    // then read the boxes in order. No distance is more than rows + cols.
    public static int[][] cellsByDistance(int rows, int cols, int r0, int c0) {
        int[] count = new int[rows + cols];
        for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++) count[abs(r - r0) + abs(c - c0)]++;
        int[] start = new int[rows + cols];
        for (int d = 1; d < start.length; d++) start[d] = start[d - 1] + count[d - 1];
        int[][] out = new int[rows * cols][];
        for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++) out[start[abs(r - r0) + abs(c - c0)]++] = new int[]{r, c};
        return out;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert blocks(new int[]{0, 0}, new int[]{3, 4}) == 7;
        int[] a = {2, 9}, b = {7, 1};
        int ds = (a[0] + a[1]) - (b[0] + b[1]), dd = (a[0] - a[1]) - (b[0] - b[1]);
        assert blocks(a, b) == 13 && Math.max(abs(ds), abs(dd)) == 13;
        int[][] few = addresses(300);
        assert farthestByEveryPair(few) == farthest(few);
        int[][] customers = addresses(20_000);
        measured = 0;
        int slow = farthestByEveryPair(customers);
        assert measured == 199_990_000L && slow == farthest(customers);
        int[][] pts = {{3, 10}, {5, 15}, {10, 2}, {4, 4}};
        assert smallestFarthestAfterRemovingOne(pts) == 12 && smallestFarthestAfterRemovingOne(new int[][]{{1, 1}, {1, 1}, {1, 1}}) == 0;
        assert canEscape(new int[][]{{1, 0}, {0, 3}}, new int[]{0, 1}) && !canEscape(new int[][]{{1, 0}}, new int[]{2, 0});
        assert !canEscape(new int[][]{{2, 0}}, new int[]{1, 0});
        assert nearestOnSameStreet(3, 4, new int[][]{{1, 2}, {3, 1}, {2, 4}, {2, 3}, {4, 4}}) == 2;
        assert nearestOnSameStreet(3, 4, new int[][]{{3, 4}}) == 0 && nearestOnSameStreet(3, 4, new int[][]{{2, 3}}) == -1;
        int[][] cells = cellsByDistance(2, 3, 1, 2);
        assert cells[0][0] == 1 && cells[0][1] == 2 && cells.length == 6;
        assert abs(cells[5][0] - 1) + abs(cells[5][1] - 2) == 3;
    }

    public static void main(String[] args) {
        selfCheck();
        int[][] customers = addresses(20_000);
        measured = 0;
        int slow = farthestByEveryPair(customers);
        System.out.println("every pair: " + measured + " distances, farthest " + slow + " blocks");
        System.out.println("sum and difference in one pass: farthest " + farthest(customers) + " blocks");
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| Size of a number | new | `ManhattanDistanceBySumAndDiffer.abs` |
| Blocks between two corners | new | `ManhattanDistanceBySumAndDiffer.blocks` |
| The customers' corners | new | `ManhattanDistanceBySumAndDiffer.addresses` |
| The first try: every pair | new | `ManhattanDistanceBySumAndDiffer.farthestByEveryPair` |
| Largest and smallest sum and difference in one pass | new | `ManhattanDistanceBySumAndDiffer.farthest` |
| The spreads with one corner left out | new | `ManhattanDistanceBySumAndDiffer.farthestWithout` |
| Drop one of the four extremes | new | `ManhattanDistanceBySumAndDiffer.smallestFarthestAfterRemovingOne` |
| Strictly closer than every ghost | new | `ManhattanDistanceBySumAndDiffer.canEscape` |
| Nearest corner on the same street | new | `ManhattanDistanceBySumAndDiffer.nearestOnSameStreet` |
| Cells in boxes by distance | new | `ManhattanDistanceBySumAndDiffer.cellsByDistance` |

## What it costs

One pass and four numbers: for the 20,000 customers, four comparisons per corner instead of 199,990,000 distances, and the same answer, 19,852 blocks. Dropping one corner to shorten the longest drive costs four more passes, one per extreme. The trick needs the grid: for straight-line distance the sum and difference do not work, and other ideas are needed.

## Where it came from

Distance measured along a grid is called taxicab or Manhattan distance, after the street plan of Manhattan, and its geometry is credited to Hermann Minkowski in the nineteenth century [label: documented] [src: Wikipedia, Taxicab geometry].

Rotating the grid with x plus y and x minus y so that the grid distance becomes the larger of two gaps is a well-known trick among programmers; no first author is known [label: folklore].

## Unlocked

- LC 789 Escape The Ghosts · anchor
- LC 1779 Find Nearest Point That Has the Same X or Y Coordinate · anchor
- LC 573 Squirrel Simulation · anchor
- LC 3102 Minimize Manhattan Distances · combo
- LC 1030 Matrix Cells in Distance Order · anchor
- LC 1956 Minimum Time For K Virus Variants to Spread · combo

## The hook

Orders for delivery now queue at the till: the first one in is the first out to the van. But the till's software only knows stacks, where the last one in comes out first. Two stacks can make a queue: pour one into the other and the order turns round. Pouring can move thousands of tickets at once, which sounds slow. If each ticket is poured only once, is the queue slow after all, or only now and then?
