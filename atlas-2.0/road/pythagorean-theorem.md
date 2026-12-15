---
stop: pythagorean-theorem
title: Pythagorean theorem
class: PythagoreanTheorem
builds_on:
ideas: I-W0019
borrows:
status: draft
date: 2026-12-15
---

## The scene

The café delivers by bike, and the town's streets run in a square grid. The club wants to add a drone, which flies straight over the roofs, and it has to know two things: how far a customer is in a straight line, and which street corners lie within the drone's range of 50 blocks. A customer 3 blocks east and 4 blocks north is the first test case. The answers matter for money too: the club will charge by distance, and it wants to promise drone delivery only to corners the drone can really reach on one battery.

## In hand

You can multiply and add whole numbers, and Java's `Math.sqrt` gives a square root as a decimal. A customer's place is two numbers, blocks east and blocks north of the café.

## First try

Use the distance the bike rides: blocks east plus blocks north. The customer at 3 east and 4 north is 7 blocks away, and a corner is in range if its east and north blocks add up to at most 50.

## The wall

The drone does not follow the streets, so 7 is too much: it cuts the corner. Counting corners within range by street gives 5,101 of them, a diamond shape on the map, while the drone really reaches a round patch. Adding the two gaps only works when you travel along them, and the straight line is the slanted third side of a triangle whose other two sides are the gaps.

## The turn

The east gap and the north gap meet at a right angle, so they and the straight line make a right triangle. In a right triangle, the long side squared equals the sum of the squares of the other two sides. So the straight line squared is 3 times 3 plus 4 times 4, which is 25, and the line is 5 blocks.

To test range you need no square root at all: a corner is within 50 blocks exactly when its east gap squared plus its north gap squared is at most 50 squared, which is 2,500. Comparing squares keeps everything in whole numbers, so nothing is lost to rounding. That way 7,845 corners are in range, 2,744 more than the street count said. The same comparison of squares finds the rectangle with the longest diagonal and the points at equal distance from a given point.

## The tool

```java
public class PythagoreanTheorem {

    // The first try: the distance a bike rides along a square grid of streets, east-west then north-south.
    public static long streetDistance(long x1, long y1, long x2, long y2) {
        return Math.abs(x1 - x2) + Math.abs(y1 - y2);
    }

    // The straight line squared: the two perpendicular gaps, each squared, added.
    public static long squaredDistance(long x1, long y1, long x2, long y2) {
        long dx = x1 - x2, dy = y1 - y2;
        return dx * dx + dy * dy;
    }

    public static double straightDistance(long x1, long y1, long x2, long y2) {
        return Math.sqrt(squaredDistance(x1, y1, x2, y2));
    }

    // Inside or on a circle, with no square root: compare the squares.
    public static boolean withinReach(long x, long y, long cx, long cy, long r) {
        return squaredDistance(x, y, cx, cy) <= r * r;
    }

    // Grid points inside at least one circle {x, y, r}: test each point of the box around them, stopping at the
    // first circle that holds it.
    public static int pointsInsideCircles(int[][] circles) {
        int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE, minY = Integer.MAX_VALUE, maxY = Integer.MIN_VALUE;
        for (int[] c : circles) {
            minX = Math.min(minX, c[0] - c[2]); maxX = Math.max(maxX, c[0] + c[2]);
            minY = Math.min(minY, c[1] - c[2]); maxY = Math.max(maxY, c[1] + c[2]);
        }
        int count = 0;
        for (int x = minX; x <= maxX; x++)
            for (int y = minY; y <= maxY; y++)
                for (int[] c : circles)
                    if (withinReach(x, y, c[0], c[1], c[2])) { count++; break; }
        return count;
    }

    // Of the rectangles {length, width}, the area of one with the longest diagonal (the largest area on a tie).
    // Diagonals are compared by their squares.
    public static int areaOfLongestDiagonal(int[][] rects) {
        long bestDiag = -1, bestArea = 0;
        for (int[] r : rects) {
            long diag = (long) r[0] * r[0] + (long) r[1] * r[1], area = (long) r[0] * r[1];
            if (diag > bestDiag || (diag == bestDiag && area > bestArea)) { bestDiag = diag; bestArea = area; }
        }
        return (int) bestArea;
    }

    // Sort a row of longs by shell sort: gaps that shrink, an insertion pass for each.
    public static void sortLongs(long[] a) {
        for (int gap = a.length / 2; gap > 0; gap /= 2)
            for (int i = gap; i < a.length; i++) {
                long v = a[i];
                int j = i;
                while (j >= gap && a[j - gap] > v) { a[j] = a[j - gap]; j -= gap; }
                a[j] = v;
            }
    }

    // Ordered triples (i, j, k) with j and k the same distance from i: for each i, sort the squared distances,
    // and a group of c equal ones gives c * (c - 1) ordered pairs.
    public static long boomerangs(int[][] points) {
        long total = 0;
        int n = points.length;
        for (int i = 0; i < n; i++) {
            long[] d = new long[n];
            for (int j = 0; j < n; j++) d[j] = squaredDistance(points[i][0], points[i][1], points[j][0], points[j][1]);
            sortLongs(d);
            int run = 1;
            for (int j = 1; j <= n; j++) {
                if (j < n && d[j] == d[j - 1]) { run++; continue; }
                total += (long) run * (run - 1);
                run = 1;
            }
        }
        return total;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert streetDistance(0, 0, 3, 4) == 7 && squaredDistance(0, 0, 3, 4) == 25 && straightDistance(0, 0, 3, 4) == 5.0;
        assert squaredDistance(1, 1, 6, 13) == 169;
        assert withinReach(3, 4, 0, 0, 5) && !withinReach(4, 4, 0, 0, 5);
        assert pointsInsideCircles(new int[][]{{2, 2, 1}}) == 5 && pointsInsideCircles(new int[][]{{2, 2, 2}, {3, 4, 1}}) == 16;
        assert areaOfLongestDiagonal(new int[][]{{9, 3}, {8, 6}}) == 48 && areaOfLongestDiagonal(new int[][]{{3, 4}, {4, 3}}) == 12;
        long[] s = {5, 1, 4, 1, 3};
        sortLongs(s);
        assert s[0] == 1 && s[1] == 1 && s[2] == 3 && s[4] == 5;
        assert boomerangs(new int[][]{{0, 0}, {1, 0}, {2, 0}}) == 2 && boomerangs(new int[][]{{1, 1}, {2, 2}, {3, 3}}) == 2;
        assert boomerangs(new int[][]{{1, 1}}) == 0;
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("3 east and 4 north: " + streetDistance(0, 0, 3, 4) + " blocks by street, " + straightDistance(0, 0, 3, 4) + " by air");
        int r = 50, byAir = 0, byStreet = 0;
        for (int x = -r; x <= r; x++)
            for (int y = -r; y <= r; y++) {
                if (withinReach(x, y, 0, 0, r)) byAir++;
                if (streetDistance(x, y, 0, 0) <= r) byStreet++;
            }
        System.out.println("street corners within 50 blocks: " + byAir + " by air, " + byStreet + " by street");
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: blocks along the streets | new | `PythagoreanTheorem.streetDistance` |
| The straight line squared | new | `PythagoreanTheorem.squaredDistance` |
| The straight line itself | new | `PythagoreanTheorem.straightDistance` |
| In range, comparing squares | new | `PythagoreanTheorem.withinReach` |
| Grid points inside some circle | new | `PythagoreanTheorem.pointsInsideCircles` |
| The rectangle with the longest diagonal | new | `PythagoreanTheorem.areaOfLongestDiagonal` |
| Sort longs by shrinking gaps | new | `PythagoreanTheorem.sortLongs` |
| Pairs at equal distance from a point | new | `PythagoreanTheorem.boomerangs` |

## What it costs

Two multiplications and an addition give the squared distance, and one more comparison answers "in range or not". A square root is needed only when the length itself must be shown. Testing every corner of a 101 by 101 square around the café is 10,201 tests.

## Where it came from

The theorem is named after Pythagoras of Samos, of the sixth century BC, though the relation was known far earlier: a Babylonian clay tablet, Plimpton 322, lists triples of numbers that fit it, and Euclid's Elements gives a proof [label: documented] [src: Wikipedia, Pythagorean theorem]. Comparing squared distances to avoid a square root is a common habit in graphics and games programming [label: folklore].

## Unlocked

- LC 2249 Count Lattice Points Inside a Circle · structure
- LC 3000 Maximum Area of Longest Diagonal Rectangle · anchor
- LC 447 Number of Boomerangs · combo

## The hook

Back at the till, the treasurer has the day's order amounts sorted from smallest to largest, and many amounts repeat: a flat white is ordered 40 times at the same price. The price board needs each amount once, in order, written back into the same list. The two fingers from earlier can squeeze items out in place. But in a sorted list, which earlier item should the fast finger compare with, to know that an amount is a repeat?
