---
stop: count-square-submatrices
title: Count square submatrices
class: CountSquareSubmatrices
builds_on: maximal-square
ideas: I-A0436
borrows:
status: draft
date: 2026-12-16
---

## The scene

An orchard plan is a grid of 200 by 200 plots, and about one plot in every 60 has lost its tree to the winter storms. The planner is choosing the size of the blocks to lease out, and wants, for every size, the number of square blocks of that size where every tree still stands: how many blocks of 5 by 5, how many of 10 by 10, and so on up to the largest block that fits anywhere in the whole orchard.


## In hand

From stop 240 (maximal square) the side table: each plot holds the side of the biggest full square whose bottom-right corner is that plot, one more than the smallest of the three neighbours above, to the left and above-left, and the count of all full squares as the total of the table.


## First try

For each size from 1 up, slide a square of that size over the orchard, look at every plot inside it, and stop at the first missing tree. Count the squares where none is missing.


## The wall

Every square of every size is looked at plot by plot, so the counts cost 155,467,899 looks for an orchard of 40,000 plots. The big sizes are almost all missing a tree, yet each still has its many plots read until the gap.


## The turn

A plot whose side in the table is t is the bottom-right corner of exactly one full square of each side from 1 to t. So the full squares of side s are the corners whose side is at least s. Count the corners by side, then add up from the largest side down. The table and the count fill 80,000 boxes and give the same answers: 243,284 squares in all, 25,087 of side 5, 6,721 of side 10, and none bigger than 27.


## The tool

```java
public class CountSquareSubmatrices {
    public static long work;                             // plots looked at or boxes filled

    // The first try: for each size, slide a square of that size over the field and look at every plot
    // inside it, stopping at the first taken one. count[s] is the number of free squares of side s.
    public static long[] bySizeBySliding(boolean[][] free) {
        int n = free.length, m = free[0].length;
        long[] count = new long[Math.min(n, m) + 1];
        for (int s = 1; s <= Math.min(n, m); s++)
            for (int r = 0; r + s <= n; r++)
                for (int c = 0; c + s <= m; c++) {
                    boolean ok = true;
                    for (int i = 0; i < s && ok; i++)
                        for (int j = 0; j < s && ok; j++) { work++; ok = free[r + i][c + j]; }
                    if (ok) count[s]++;
                }
        return count;
    }

    // The turn: the side table of stop 240 says, for each corner, the biggest free square ending there.
    // A corner with side t ends exactly one free square of each side 1 to t. So the squares of side s are
    // the corners with side at least s: count the corners by side, then add up from the largest side down.
    public static long[] bySize(boolean[][] free) {
        int n = free.length, m = free[0].length;
        MaximalSquare.work = 0;
        int[][] side = MaximalSquare.sides(free);
        long[] count = new long[Math.min(n, m) + 2];
        for (int[] row : side) for (int t : row) { work++; count[t]++; }
        for (int s = Math.min(n, m); s >= 1; s--) count[s] += count[s + 1];
        work += MaximalSquare.work;
        long[] out = new long[Math.min(n, m) + 1];
        for (int s = 1; s <= Math.min(n, m); s++) out[s] = count[s];
        return out;
    }

    // Count Square Submatrices with All Ones: every free square of every size.
    public static int countSquares(int[][] matrix) {
        boolean[][] free = new boolean[matrix.length][matrix[0].length];
        for (int r = 0; r < matrix.length; r++)
            for (int c = 0; c < matrix[0].length; c++) free[r][c] = matrix[r][c] == 1;
        return (int) MaximalSquare.freeSquares(free);
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 1277: [[0,1,1,1],[1,1,1,1],[0,1,1,1]] gives 15, [[1,0,1],[1,1,0],[1,1,0]] gives 7.
        assert countSquares(new int[][] {{0, 1, 1, 1}, {1, 1, 1, 1}, {0, 1, 1, 1}}) == 15;
        assert countSquares(new int[][] {{1, 0, 1}, {1, 1, 0}, {1, 1, 0}}) == 7;
        boolean[][] small = {{false, true, true, true}, {true, true, true, true}, {false, true, true, true}};
        long[] k = bySize(small);
        assert k[1] == 10 && k[2] == 4 && k[3] == 1;
        for (long seed = 1; seed <= 20; seed++) {
            boolean[][] f = MaximalSquare.field(3 + (int) (seed % 9), 2 + (int) (seed % 4), seed);
            long[] a = bySize(f), b = bySizeBySliding(f);
            for (int s = 1; s < a.length; s++) assert a[s] == b[s];
        }
        boolean[][] orchard = MaximalSquare.field(200, 60, 2026L);
        work = 0; long[] slow = bySizeBySliding(orchard); long looked = work;
        work = 0; long[] fast = bySize(orchard); long filled = work;
        long all = 0;
        int largest = 0;
        for (int s = 1; s < fast.length; s++) { all += fast[s]; if (fast[s] > 0) largest = s; assert slow[s] == fast[s]; }
        assert all == 243_284 && largest == 27 && fast[5] == 25_087 && fast[10] == 6_721;
        assert looked == 155_467_899 && filled == 80_000;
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
| The orchard plan | maximal-square | `MaximalSquare.field` |
| The side table | maximal-square | `MaximalSquare.sides` |
| All full squares, the total of the table | maximal-square | `MaximalSquare.freeSquares` |
| First try: slide every size, look at every plot | new | `CountSquareSubmatrices.bySizeBySliding` |
| Corners by side, added from the top down | new | `CountSquareSubmatrices.bySize` |
| Every full square in a grid of ones | new | `CountSquareSubmatrices.countSquares` |


## What it costs

One box of the side table for each plot and one count for each side, so time and room in step with the number of plots, with a short extra row for the sizes.


## Where it came from

Counting all-ones squares by summing the side table of the maximal square is a common grid exercise with no single first source [label: folklore].


## Unlocked

- LC 1277 Count Square Submatrices with All Ones · anchor


## The hook

A cashier pays change by always taking the largest coin that still fits. With ordinary coins that gives the fewest coins, but with coins of 1, 3 and 4 it pays 6 as three coins instead of two. When can the cashier trust the habit, and how fast is it?
