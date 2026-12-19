---
stop: rotate-image-in-place
title: Rotate image in place
class: RotateImageInPlace
builds_on: swap-two-boxes grid-of-boxes
ideas: I-A0048
borrows:
status: draft
date: 2026-12-16
---

## The scene

The depot's security cameras store each picture as a square grid of numbers, 2,000 by 2,000, and the new monitors have been mounted on their sides. Every picture must be turned a quarter turn clockwise before it is shown. The camera's little computer has room for one picture and a few spare numbers, no more, so the turn has to happen inside the picture itself. The installer has a formula from the manual: the number at row r and column c belongs at row c and column n minus 1 minus r. The formula is right. The trouble is where to put things while they move.


## In hand

From stop 14 (grid of boxes) a picture as rows of boxes, reached by row and column. From stop 17 (swap two boxes) the swap through a spare hand, and reversing a row in place by swapping its ends inward.


## First try

Use a second picture. Walk the old picture row by row and write each number at row c, column n minus 1 minus r of the new one, then show the new picture.


## The wall

The copy is right, 4,000,000 writes, but it needs 4,000,000 numbers of spare room, a whole second picture, which the camera does not have. Writing each number straight to its new place in the same picture destroys the number that stood there before it has moved: 1,991,954 numbers come out wrong.


## The turn

Build the quarter turn from two mirrors, each made of swaps. First mirror the picture across its main diagonal, swapping the number at row r, column c with the one at row c, column r; that turns rows into columns. Then reverse each row, swapping its ends inward. A number at row r, column c goes to row c, column r, and then to row c, column n minus 1 minus r, the manual's place. Every move is a swap, so one spare number is enough, and the 2,000 by 2,000 picture takes 7,998,000 writes. Turning the other way mirrors the other diagonal, or reverses the rows first.


## The tool

```java
public class RotateImageInPlace {
    public static long writes;                           // numbers written into the picture
    public static long spare;                            // extra numbers of room used

    // A seeded square picture of n by n numbers.
    public static int[][] picture(int n, long seed) {
        int[][] g = new int[n][n];
        long x = seed;
        for (int r = 0; r < n; r++)
            for (int c = 0; c < n; c++) { x = (x * 1103515245L + 12345L) & 0x7fffffffL; g[r][c] = (int) ((x >>> 16) % 256); }
        return g;
    }

    // First try: a second picture. The number at row r, column c goes to row c, column n - 1 - r.
    public static int[][] byCopy(int[][] g) {
        int n = g.length;
        int[][] out = new int[n][n];
        spare += (long) n * n;
        for (int r = 0; r < n; r++)
            for (int c = 0; c < n; c++) { writes++; out[c][n - 1 - r] = g[r][c]; }
        return out;
    }

    // Second try: in place, writing each number straight to its new place. The number already there is lost.
    public static void byOverwriting(int[][] g) {
        int n = g.length;
        for (int r = 0; r < n; r++)
            for (int c = 0; c < n; c++) { writes++; g[c][n - 1 - r] = g[r][c]; }
    }

    // The turn: a quarter turn is a mirror across the main diagonal followed by a mirror of each row. Both are
    // swaps, so each takes one spare hand.
    public static void rotate(int[][] g) {
        int n = g.length;
        for (int r = 0; r < n; r++)
            for (int c = r + 1; c < n; c++) { int s = g[r][c]; g[r][c] = g[c][r]; g[c][r] = s; writes += 2; }
        for (int[] row : g) { SwapTwoBoxes.reverse(row, 0, n - 1); writes += n - n % 2; }
        spare = 1;
    }

    static boolean same(int[][] a, int[][] b) {
        for (int r = 0; r < a.length; r++) for (int c = 0; c < a.length; c++) if (a[r][c] != b[r][c]) return false;
        return true;
    }

    static int[][] copyOf(int[][] g) {
        int[][] h = new int[g.length][];
        for (int r = 0; r < g.length; r++) h[r] = g[r].clone();
        return h;
    }

    // Determine Whether Matrix Can Be Obtained By Rotation: try the four quarter turns of a copy.
    public static boolean findRotation(int[][] mat, int[][] target) {
        int[][] g = copyOf(mat);
        for (int k = 0; k < 4; k++) {
            if (same(g, target)) return true;
            rotate(g);
        }
        return false;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[][] m = {{1, 2, 3}, {4, 5, 6}, {7, 8, 9}};
        rotate(m);
        assert same(m, new int[][] {{7, 4, 1}, {8, 5, 2}, {9, 6, 3}});
        int[][] m2 = {{5, 1, 9, 11}, {2, 4, 8, 10}, {13, 3, 6, 7}, {15, 14, 12, 16}};
        rotate(m2);
        assert same(m2, new int[][] {{15, 13, 2, 5}, {14, 3, 4, 1}, {12, 6, 8, 9}, {16, 7, 10, 11}});
        assert findRotation(new int[][] {{0, 1}, {1, 0}}, new int[][] {{1, 0}, {0, 1}});
        assert !findRotation(new int[][] {{0, 1}, {1, 1}}, new int[][] {{1, 0}, {0, 1}});
        assert findRotation(new int[][] {{0, 0, 0}, {0, 1, 0}, {1, 1, 1}}, new int[][] {{1, 1, 1}, {0, 1, 0}, {0, 0, 0}});
        for (long seed = 1; seed <= 20; seed++) {
            int[][] g = picture(1 + (int) (seed % 9), seed), h = copyOf(g);
            rotate(h);
            assert same(h, byCopy(g));
        }
    }

    public static void main(String[] args) {
        selfCheck();
        int n = 2000;
        int[][] g = picture(n, 276), want;
        writes = 0; spare = 0; want = byCopy(g);
        System.out.println("2000 by 2000: a second picture writes " + writes + " numbers with " + spare + " numbers of spare room");
        int[][] bad = copyOf(g);
        byOverwriting(bad);
        int wrong = 0;
        for (int r = 0; r < n; r++) for (int c = 0; c < n; c++) if (bad[r][c] != want[r][c]) wrong++;
        System.out.println("writing in place without swaps leaves " + wrong + " numbers wrong");
        writes = 0;
        rotate(g);
        System.out.println("mirror and reverse: " + writes + " writes, " + spare + " spare number, correct " + same(g, want));
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Seeded square picture | new | `RotateImageInPlace.picture` |
| First try: a second picture | new | `RotateImageInPlace.byCopy` |
| Second try: writing in place without swaps | new | `RotateImageInPlace.byOverwriting` |
| Reversing each row | swap-two-boxes | `SwapTwoBoxes.reverse` |
| Rotate Image: mirror across the diagonal, then reverse the rows | new | `RotateImageInPlace.rotate` |
| Determine Whether Matrix Can Be Obtained By Rotation | new | `RotateImageInPlace.findRotation` |


## What it costs

About n squared over 2 swaps for the mirror and n squared over 2 for the reversals, n squared swaps in all, and one spare number of room.


## Where it came from

Writing a rotation as two reflections is old geometry, and the in-place quarter turn of a matrix by transpose and reverse is common programming lore with no single source [label: folklore].


## Unlocked

- LC 48 Rotate Image · anchor
- LC 1886 Determine Whether Matrix Can Be Obtained By Rotation · constraint


## The hook

The depot is handing out 20 identical bonus vouchers among its 5 crews, and any crew may get none. The union asks how many different ways there are to share them, to be sure the draw is fair. Listing the shares one by one takes a while even for these numbers, and the yard has larger bonuses in mind. Stop 215 built Pascal's triangle to count choices. If the 20 vouchers are laid out in a row with 4 dividers among them, what exactly is being chosen?
