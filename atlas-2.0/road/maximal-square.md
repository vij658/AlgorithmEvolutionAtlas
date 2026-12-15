---
stop: maximal-square
title: Maximal square
class: MaximalSquare
builds_on: unique-paths
ideas: I-A0427
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

The town hall has been re-tiled: a floor of 1,000 rows by 1,000 columns, a million tiles, and in the first month 83,705 of them cracked and were taken out. The caretaker has one good rug, a perfect square, and wants to lay it where it covers sound tiles only, as large as the floor allows. The clerk has the floor plan as a grid of ones for sound tiles and zeros for the gaps, and the choir is already waiting to know how wide the rug may be.

Meanwhile the cleaning robot that will roll over the same floor, only ever right or down, asks a different question about the same grid, and the clerk is happy to answer both from one plan.

## In hand

From Unique paths you have a grid told as a table of boxes, one box per crossing, filled row by row, left to right, so that everything a box needs is already filled when you reach it. You have the cheapest-route rule from the same chapter, where each box was its own cost plus the smaller of two earlier boxes. This chapter calls `UniquePaths.routes` once, for the robot, to show the same table order serves both questions.

## First try

Say it the plain way. Take every tile as the top-left corner of a rug and try rugs of side 1, 2, 3 and on, each one a little bigger than the last. A bigger rug needs only its new bottom row and new right column checked, since the rest was already sound for the smaller rug. The first crack, or the edge of the hall, ends the corner, and the biggest side seen anywhere is the answer. On the real floor it works: the biggest rug is 11 tiles wide, and it takes 11,864,344 looks at tiles, because cracks end most corners within a few steps.

## The wall

The cracks are what make it cheap, and a floor can be without them. A corner whose biggest rug is m tiles wide costs m times m looks, since the rug of side s adds 2s minus 1 new tiles to check, and the odd numbers 1, 3, 5 and on up to 2m minus 1 add up to m squared. On a perfect hall of 1,000 by 1,000 the top-left corner alone costs 1,000,000 looks, the corner in the middle 250,000, and the whole floor needs 167,000,333,500. A perfect hall of 100 by 100 needs 17,003,350 and one of 10 by 10 needs 2,035, so every tenfold in width costs roughly ten thousand times the looks. The first try forgets what it learned: the corner next door re-checks almost the same tiles again, because a rug that starts one tile to the right shares nearly all its tiles with this one.

## The turn

Turn the question round. Do not ask, for each top-left corner, how big a rug can start there. Ask, for each tile, how big a rug can end there, with this tile as its bottom-right corner. Call that number the box of the tile. A cracked tile has box 0. A sound tile has box at least 1, and the question is how much more: a rug of side s ending here is made of this tile together with three rugs of side s minus 1, ending at the tile above, the tile to the left and the tile diagonally above and to the left. So the box can be no bigger than one more than the smallest of those three boxes, and it really is that big, because if all three boxes reach s minus 1, those three rugs together with this tile cover the whole rug of side s. One more than the smallest of the three: that is the rule.

It is the Unique paths table with a new rule. The boxes are filled row by row, left to right, so the three sources are always done before the box that needs them: the one above is in the row before, the one on the left was filled a moment ago, and the diagonal one is in the row before as well. The smaller-of-choices from the cheapest route is here the smallest of three, and the answer is the biggest box anywhere. The whole floor is one box per tile, a million boxes, and the biggest is 11 again.

## The tool

```java
public class MaximalSquare {
    public static long checks;                          // tiles looked at, or boxes filled

    // The hall: h rows by w columns of tiles, 1 = sound, 0 = cracked, from a fixed rule (about one in twelve cracked).
    public static int[][] hall(int h, int w) {
        int[][] t = new int[h][w];
        long x = 7;
        for (int r = 0; r < h; r++) {
            for (int c = 0; c < w; c++) { x = (x * 48_271) % 2_147_483_647; t[r][c] = x % 12 == 0 ? 0 : 1; }
        }
        return t;
    }

    // A hall with no cracks at all.
    public static int[][] freshHall(int n) {
        int[][] t = new int[n][n];
        for (int[] row : t) java.util.Arrays.fill(row, 1);
        return t;
    }

    // The new bottom row and new right column of the square of side s whose top-left corner is (r, c).
    public static boolean newEdgeSound(int[][] t, int r, int c, int s) {
        for (int j = 0; j < s; j++) { checks++; if (t[r + s - 1][c + j] == 0) return false; }
        for (int i = 0; i < s - 1; i++) { checks++; if (t[r + i][c + s - 1] == 0) return false; }
        return true;
    }

    // The first try: from every tile as a top-left corner, grow the rug one size at a time.
    public static int sideByGrowing(int[][] t) {
        int h = t.length, w = t[0].length, best = 0;
        for (int r = 0; r < h; r++) {
            for (int c = 0; c < w; c++) {
                int s = 1;
                while (r + s <= h && c + s <= w && newEdgeSound(t, r, c, s)) s++;
                best = Math.max(best, s - 1);
            }
        }
        return best;
    }

    // What the first try costs on a hall with no cracks: a corner whose biggest rug has side k costs k * k looks,
    // and 2 * (n - k) + 1 corners have exactly that biggest side.
    public static long looksOnFreshHall(int n) {
        long total = 0;
        for (long k = 1; k <= n; k++) total += (2 * (n - k) + 1) * k * k;
        return total;
    }

    // The turn: a box holds the side of the biggest sound rug that ends at this tile as its bottom-right corner.
    // A cracked tile holds 0; a sound one holds one more than the smallest of the boxes above, to the left and
    // diagonally above. Row 0 and column 0 of the table are the hall's edge: all zeros.
    public static int side(int[][] t) {
        int h = t.length, w = t[0].length, best = 0;
        int[][] box = new int[h + 1][w + 1];
        for (int r = 1; r <= h; r++) {
            for (int c = 1; c <= w; c++) {
                checks++;
                if (t[r - 1][c - 1] == 1) {
                    box[r][c] = 1 + Math.min(box[r - 1][c], Math.min(box[r][c - 1], box[r - 1][c - 1]));
                    best = Math.max(best, box[r][c]);
                }
            }
        }
        return best;
    }

    // The rug's area, which is what the caretaker asks for.
    public static int area(int[][] t) {
        int s = side(t);
        return s * s;
    }

    // The cleaning robot crosses the hall corner to corner, only right or down. The table that counts its routes
    // is filled in the same order as ours: row by row, left to right.
    public static long robotRoutes(int h, int w) {
        return UniquePaths.routes(h, w);
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        checks = 0;
        assert sideByGrowing(freshHall(10)) == 10 && checks == 2_035;
        assert looksOnFreshHall(10) == 2_035 && looksOnFreshHall(100) == 17_003_350L;
        assert looksOnFreshHall(1000) == 167_000_333_500L;
        checks = 0;
        assert sideByGrowing(hall(40, 60)) == 7 && checks == 23_464;
        checks = 0;
        assert side(hall(40, 60)) == 7 && checks == 2_400;
        checks = 0;
        assert side(hall(1000, 1000)) == 11 && checks == 1_000_000;
        checks = 0;
        assert sideByGrowing(hall(1000, 1000)) == 11 && checks == 11_864_344L;
        assert area(new int[][]{{1, 0, 1, 0, 0}, {1, 0, 1, 1, 1}, {1, 1, 1, 1, 1}, {1, 0, 0, 1, 0}}) == 4;
        assert area(new int[][]{{0, 1}, {1, 0}}) == 1 && area(new int[][]{{0}}) == 0;
        assert robotRoutes(3, 7) == 28;
    }

    public static void main(String[] args) {
        int[][] floor = hall(1000, 1000);
        checks = 0;
        int a = sideByGrowing(floor);
        System.out.println("by growing rugs: side " + a + ", " + checks + " looks");
        checks = 0;
        int b = side(floor);
        System.out.println("by filling boxes: side " + b + ", " + checks + " boxes");
        System.out.println("a perfect 1,000 by 1,000 hall would cost the first try " + looksOnFreshHall(1000) + " looks");
        selfCheck();
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The floor plan, cracked and perfect | new | `MaximalSquare.hall` |
| Grow a rug from a corner, checking only the new edge | new | `MaximalSquare.sideByGrowing` |
| One more than the smallest of above, left and diagonal | new | `MaximalSquare.side` |
| The rug's area | new | `MaximalSquare.area` |
| Fill the table row by row, left to right | unique-paths | `UniquePaths.routes` |

## What it costs

One box per tile, each filled with one comparison of three numbers: 1,000,000 boxes for the town hall, against 11,864,344 looks for the first try, and 167,000,333,500 looks on a hall with no cracks while the table is still a million boxes. Memory is one table with an extra row and column for the edge, about a million numbers, and since a box needs only the row above and the box on its left, two rows of the table would be enough.

## Where it came from

The rule of one more than the smallest of the three neighbours is the stage-by-stage filling of a table of best answers that Bellman called dynamic programming [label: documented] [src: R. Bellman, Dynamic Programming, Princeton University Press, 1957].

Who first used it for the largest square of ones in a grid is not recorded here, so this stop does not guess a name or a year [label: unknown].

## Unlocked

- LC 221 Maximal Square · anchor
- LC 2088 Count Fertile Pyramids in a Land · structure
- LC 4016 Maximum Area of Two Non-Overlapping Square Submatrices · combo

## The hook

The floor boxes asked one question of every tile, and each box leaned on the ones before it. A trader has a different row of numbers, the price of one share on each day, and one rule changed: she may buy and sell as often as she likes, though she holds at most one share at a time. She could look for the best day to buy and the best day to sell, then do it again, and try every way to split the year. Or is there a way to read the row where each small rise simply counts, and the best profit is just what the rises add up to?
