---
stop: polygon-triangulation
title: Polygon triangulation
class: PolygonTriangulation
builds_on: matrix-chain-multiplication
ideas: I-A0478 I-A0471
borrows:
status: draft
date: 2026-12-16
---

## The scene

A glazier cuts convex glass panes into triangles with straight cuts from corner to corner, so that no two cuts cross. Each corner of a pane has a number from 1 to 100 stamped on it, and the cutting machine charges each triangle the product of its three corner numbers. The workshop's program must find the cheapest way to cut a pane of 18 corners today, and the owner says it will soon be asked about large panes of up to 300 corners.


## In hand

From stop 265 (matrix chain multiplication) the table over stretches, filled short stretches first, where each stretch tries every split and adds the two sides' boxes to the cost of joining them, and the cheapest order for a chain of grids.


## First try

The side from the first corner to the last belongs to exactly one triangle, whose third corner lies between them. Try every third corner, then ask the same question of the two smaller panes it leaves on either side.


## The wall

Each question asks two more, over and over, so the 18-corner pane asks 43,046,721 questions before it settles on 994,561. Each extra corner multiplies the questions by about three, so a pane of 300 corners is far out of reach.


## The turn

Every question is about a stretch of corners from i to j, and there are only n times n of them. Give each stretch a box and fill the boxes short stretches first, so both pieces of every split are ready. The 18 corners take 816 splits for the same 994,561, and 300 corners take 4,455,100. The rule is the chain of grids again: corner i and corner i plus one are the rows and columns of grid i.


## The tool

```java
public class PolygonTriangulation {
    public static long calls;                            // questions asked by the first try
    public static long work;                             // splits tried by the table

    // The window: n corners in order round a convex pane, each with a number from 1 to 100 stamped on it.
    public static int[] corners(int n, long seed) {
        int[] v = new int[n];
        long x = seed;
        for (int i = 0; i < n; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            v[i] = 1 + (int) ((x >>> 33) % 100);
        }
        return v;
    }

    // The first try: the side from corner i to corner j belongs to exactly one triangle, whose third corner
    // k lies between them. Try every k, and ask the same question of the two pieces it leaves.
    public static long scoreByTrying(int[] v, int i, int j) {
        calls++;
        if (j - i < 2) return 0;
        long best = Long.MAX_VALUE;
        for (int k = i + 1; k < j; k++)
            best = Math.min(best, scoreByTrying(v, i, k) + scoreByTrying(v, k, j) + (long) v[i] * v[k] * v[j]);
        return best;
    }

    // The turn: a question is a stretch of corners from i to j, and there are only n times n of them.
    // Fill a table over stretches, short ones first, as for the chain of grids.
    public static long score(int[] v) {
        int n = v.length;
        long[][] box = new long[n][n];
        for (int len = 3; len <= n; len++)
            for (int i = 0; i + len - 1 < n; i++) {
                int j = i + len - 1;
                box[i][j] = Long.MAX_VALUE;
                for (int k = i + 1; k < j; k++) {
                    work++;
                    box[i][j] = Math.min(box[i][j], box[i][k] + box[k][j] + (long) v[i] * v[k] * v[j]);
                }
            }
        return box[0][n - 1];
    }

    // The same answer from the chain of grids: corners i and i + 1 are the rows and columns of grid i.
    public static long scoreAsChain(int[] v) {
        return MatrixChainMultiplication.cheapest(v);
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 1039: [1,2,3] gives 6, [3,7,4,5] gives 144, [1,3,1,4,1,5] gives 13.
        assert score(new int[] {1, 2, 3}) == 6;
        assert score(new int[] {3, 7, 4, 5}) == 144 && scoreAsChain(new int[] {3, 7, 4, 5}) == 144;
        assert score(new int[] {1, 3, 1, 4, 1, 5}) == 13;
        for (long seed = 1; seed <= 20; seed++) {
            int[] v = corners(3 + (int) (seed % 9), seed);
            assert score(v) == scoreByTrying(v, 0, v.length - 1) && score(v) == scoreAsChain(v);
        }
        int[] pane = corners(18, 2026L);
        calls = 0; long slow = scoreByTrying(pane, 0, 17); long asked = calls;
        work = 0; long fast = score(pane); long tried = work;
        int[] big = corners(300, 7L);
        work = 0; long large = score(big); long bigTried = work;
        assert slow == fast && fast == 994_561 && asked == 43_046_721 && tried == 816;
        assert large == 777_850 && bigTried == 4_455_100 && scoreAsChain(big) == large;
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
| The cheapest order for a chain of grids | matrix-chain-multiplication | `MatrixChainMultiplication.cheapest` |
| The stamped corners | new | `PolygonTriangulation.corners` |
| First try: every third corner, asked again | new | `PolygonTriangulation.scoreByTrying` |
| A table over stretches of corners | new | `PolygonTriangulation.score` |
| The same answer as a chain of grids | new | `PolygonTriangulation.scoreAsChain` |


## What it costs

A box for every pair of corners and every corner between them tried once, so time grows with the cube of the number of corners and room with its square.


## Where it came from

Cutting a convex polygon into triangles of least total weight by a table over stretches of corners, and its match with the order of a chain of grids, is a standard textbook exercise [label: folklore].


## Unlocked

- LC 1039 Minimum Score Triangulation of Polygon · anchor


## The hook

A quarry worker has 24 stones and smashes two at a time: equal stones both break, and otherwise the heavier one is left lighter by the weight of the other. After all the smashing at most one stone is left. What is the lightest that last stone can be?
