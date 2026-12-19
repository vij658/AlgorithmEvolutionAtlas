---
stop: smallest-enclosing-circle
title: Smallest enclosing circle
class: SmallestEnclosingCircle
builds_on: accumulator
ideas: I-W0041
borrows:
status: draft
date: 2026-12-16
---

## The scene

A town of 3,000 houses wants one radio mast that reaches every home. The houses stand at whole-metre points on a map 10 kilometres on each side, and the mast's signal covers a circle around it whose size depends on how much power it uses. The engineers want the smallest circle that covers every house, and the spot where the mast should stand. Here the answer is a circle of radius 6,959.4 metres around the point 5,060 metres east and 4,975 north.


## In hand

From stop 7 (accumulator) a running answer kept while the items go by, changed only when a new item does not fit it.


## First try

The smallest circle always passes through two houses at opposite ends of a diameter, or through three houses. So try every pair and every triple, and keep the smallest of their circles that covers every house.


## The wall

For 60 houses that is 1,770 pairs and 34,220 triples, and it finds the right circle after 73,261 tests of a house inside a circle. The triples grow as the cube of the houses: 3,000 houses have about 4.5 billion of them.


## The turn

Shuffle the houses and add them one at a time, keeping the smallest circle that covers those added so far. When a new house falls outside, it must lie on the new circle's edge: rebuild with that house fixed, going back over the earlier ones, and fix a second house if one of those falls outside. In random order the rebuilds are rare, and the town needs 13,663 tests.


## The tool

```java
public class SmallestEnclosingCircle {
    public static long looks;                            // house-in-circle tests made

    // A circle as {x, y, r}.
    public static double[] throughTwo(double[] a, double[] b) {
        double x = (a[0] + b[0]) / 2, y = (a[1] + b[1]) / 2;
        return new double[] {x, y, Math.hypot(a[0] - x, a[1] - y)};
    }

    // The circle through three points (their circumcircle); null when they lie on one line.
    public static double[] throughThree(double[] a, double[] b, double[] c) {
        double bx = b[0] - a[0], by = b[1] - a[1], cx = c[0] - a[0], cy = c[1] - a[1];
        double d = 2 * (bx * cy - by * cx);
        if (Math.abs(d) < 1e-12) return null;
        double ux = (cy * (bx * bx + by * by) - by * (cx * cx + cy * cy)) / d;
        double uy = (bx * (cx * cx + cy * cy) - cx * (bx * bx + by * by)) / d;
        return new double[] {a[0] + ux, a[1] + uy, Math.hypot(ux, uy)};
    }

    public static boolean covers(double[] circle, double[] p) {
        looks++;
        return Math.hypot(p[0] - circle[0], p[1] - circle[1]) <= circle[2] * (1 + 1e-12) + 1e-9;
    }

    static boolean coversAll(double[] circle, double[][] pts) {
        for (double[] p : pts) if (!covers(circle, p)) return false;
        return true;
    }

    // The first try: the best circle passes through two or three of the houses, so try every pair and every
    // triple, and keep the smallest circle that covers every house.
    public static double[] byTryingAll(double[][] pts) {
        int n = pts.length;
        double[] best = null;
        for (int i = 0; i < n; i++)
            for (int j = i + 1; j < n; j++) {
                double[] c = throughTwo(pts[i], pts[j]);
                if ((best == null || c[2] < best[2]) && coversAll(c, pts)) best = c;
                for (int k = j + 1; k < n; k++) {
                    double[] t = throughThree(pts[i], pts[j], pts[k]);
                    if (t != null && (best == null || t[2] < best[2]) && coversAll(t, pts)) best = t;
                }
            }
        return best;
    }

    // The turn: shuffle the houses and add them one at a time, keeping the smallest circle so far. Only when a
    // new house falls outside does the circle change, and then that house must be on the new edge: rebuild with
    // it fixed, going back over the earlier houses, and with a second fixed house when one of those falls outside.
    public static double[] smallestCircle(double[][] given, long seed) {
        int n = given.length;
        double[][] pts = given.clone();
        for (int i = n - 1; i > 0; i--) {
            seed = seed * 0x5851F42D4C957F2DL + 1442695040888963407L;
            int j = (int) ((seed >>> 33) % (i + 1));
            double[] t = pts[i]; pts[i] = pts[j]; pts[j] = t;
        }
        double[] c = {pts[0][0], pts[0][1], 0};
        for (int i = 1; i < n; i++) {
            if (covers(c, pts[i])) continue;
            c = new double[] {pts[i][0], pts[i][1], 0};
            for (int j = 0; j < i; j++) {
                if (covers(c, pts[j])) continue;
                c = throughTwo(pts[i], pts[j]);
                for (int k = 0; k < j; k++) {
                    if (covers(c, pts[k])) continue;
                    double[] t = throughThree(pts[i], pts[j], pts[k]);
                    if (t != null) c = t;
                }
            }
        }
        return c;
    }

    public static double[] smallestCircle(int[][] spots) {
        double[][] pts = new double[spots.length][];
        for (int i = 0; i < spots.length; i++) pts[i] = new double[] {spots[i][0], spots[i][1]};
        return smallestCircle(pts, 1924);
    }

    // ---- the checks (not part of the tool)
    static double[][] houses(int n, long seed) {
        double[][] pts = new double[n][];
        for (int i = 0; i < n; i++) {
            seed = seed * 0x5851F42D4C957F2DL + 1442695040888963407L;
            int x = (int) ((seed >>> 33) % 10001);
            seed = seed * 0x5851F42D4C957F2DL + 1442695040888963407L;
            int y = (int) ((seed >>> 33) % 10001);
            pts[i] = new double[] {x, y};
        }
        return pts;
    }

    public static void selfCheck() {
        // A square of side 2: the circle has its centre in the middle and radius the half diagonal.
        double[] sq = smallestCircle(new int[][] {{0, 0}, {2, 0}, {2, 2}, {0, 2}, {1, 1}});
        assert Math.abs(sq[0] - 1) < 1e-9 && Math.abs(sq[1] - 1) < 1e-9 && Math.abs(sq[2] - Math.sqrt(2)) < 1e-9;
        // One house: a circle of radius 0 on it.
        assert smallestCircle(new int[][] {{5, 7}})[2] == 0;
        for (int t = 0; t < 200; t++) {
            double[][] pts = houses(1 + t % 12, 1924 + t);
            double[] slow = byTryingAll(pts.length > 1 ? pts : new double[][] {pts[0], pts[0]});
            double[] fast = smallestCircle(pts, t);
            assert Math.abs(slow[2] - fast[2]) < 1e-6 && coversAll(fast, pts);
        }
        double[][] few = houses(60, 1924);
        looks = 0;
        double[] slow = byTryingAll(few);
        long slowLooks = looks;
        assert Math.abs(slow[2] - smallestCircle(few, 1924)[2]) < 1e-6 && slowLooks == 73261;
        // The scene: 3,000 houses on a 10 by 10 km map, at whole metres.
        double[][] town = houses(3000, 1924);
        looks = 0;
        double[] mast = smallestCircle(town, 1924);
        long mastLooks = looks;
        assert mast[0] == 5060 && mast[1] == 4975 && Math.abs(mast[2] - 6959.4024) < 1e-4 && mastLooks == 13663;
        assert coversAll(mast, town);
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
| Circle with two houses at the ends of a diameter | new | `SmallestEnclosingCircle.throughTwo` |
| Circle through three houses | new | `SmallestEnclosingCircle.throughThree` |
| First try: every pair and triple | new | `SmallestEnclosingCircle.byTryingAll` |
| Houses added in random order, rebuilding when one falls outside | new | `SmallestEnclosingCircle.smallestCircle` |


## What it costs

In random order the i-th house falls outside with chance at most 3 in i, so the rebuilds add up to about a few times n tests on average for n houses, and n places of memory.


## Where it came from

Emo Welzl gave the randomized method of adding points and rebuilding with points fixed on the edge [label: documented] [src: E. Welzl, Smallest enclosing disks (balls and ellipsoids), New Results and New Trends in Computer Science, LNCS 555, 1991].


## Unlocked

- LC 1924 Erect the Fence II · anchor


## The hook

A ticket office records 200,000 booking numbers as they come in, mostly in rising order, and at any moment must say how many bookings fall below a given number. A plain search tree fed rising numbers grows into one long line. Can a coin toss for each booking keep the tree bushy?
