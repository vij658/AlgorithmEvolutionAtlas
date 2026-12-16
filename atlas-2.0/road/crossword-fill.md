---
stop: crossword-fill
title: Crossword fill
class: CrosswordFill
builds_on: grid-of-boxes carry
ideas: I-A0595
borrows:
status: draft
date: 2026-12-16
---

## The scene

A puzzle maker is finishing a giant crossword for a newspaper's holiday issue: a board of 200 by 200 squares, about one square in sixteen a black wall, and a few already holding letters. The last word to go in is crossword puzzle, written as one word of 15 letters. It may run across or down, and it may read either way, but it has to fill a whole run of squares from wall to wall exactly, and every letter already on the board must match. Can it still go in anywhere at all?


## In hand

From stop 14 (grid of boxes) a board stored as rows of squares, read by row and column number. From stop 1 (carry the one) the habit of carrying one small number along a row as it is read, here the place where the current run began.


## First try

Start at every square of the board, and from each one try the word in all four directions: read its letters against the squares one by one, then check that the squares just before and just after are walls or the edge.


## The wall

On this board every run of 15 already holds a clashing letter, so the answer is no, and the first try reads 1,256,392 squares to find that out. Most starts fail only after several squares, and a longer word or fewer walls means more squares read from each start.


## The turn

A word that fills a run from wall to wall can only start at a run's first square or end at its last. So read each row and each column once, carrying the place where the current run began, and cut it at every wall. Only a run exactly as long as the word is tried, once forwards and once backwards. The same board takes 81,784 squares read.


## The tool

```java
public class CrosswordFill {
    public static long work;                             // squares read

    // Can the word go into the squares starting at (r, c) and stepping (dr, dc)? Every square must be open
    // or hold the same letter, and the squares just before and just after must be a wall or the edge.
    public static boolean fitsFrom(char[][] b, String w, int r, int c, int dr, int dc) {
        int h = b.length, wd = b[0].length, n = w.length();
        for (int i = 0; i < n; i++) {
            int y = r + dr * i, x = c + dc * i;
            if (y < 0 || y >= h || x < 0 || x >= wd) return false;
            work++;
            char s = b[y][x];
            if (s == '#' || (s != ' ' && s != w.charAt(i))) return false;
        }
        int by = r - dr, bx = c - dc, ay = r + dr * n, ax = c + dc * n;
        work += 2;
        boolean before = by < 0 || by >= h || bx < 0 || bx >= wd || b[by][bx] == '#';
        boolean after = ay < 0 || ay >= h || ax < 0 || ax >= wd || b[ay][ax] == '#';
        return before && after;
    }

    // The first try: start at every square, in each of the four directions, and test the word there.
    public static boolean placeByTryingAll(char[][] b, String w) {
        int[][] dirs = {{0, 1}, {0, -1}, {1, 0}, {-1, 0}};
        for (int r = 0; r < b.length; r++)
            for (int c = 0; c < b[0].length; c++)
                for (int[] d : dirs)
                    if (fitsFrom(b, w, r, c, d[0], d[1])) return true;
        return false;
    }

    // The turn: a word can only fill a whole run of open squares between walls. Read each row and each
    // column once, cutting it at the walls; only a run as long as the word is tried, forwards and backwards.
    public static boolean placeWordInCrossword(char[][] b, String w) {
        int h = b.length, wd = b[0].length, n = w.length();
        for (int r = 0; r < h; r++) {
            int start = 0;
            for (int c = 0; c <= wd; c++) {
                if (c < wd) work++;
                if (c == wd || b[r][c] == '#') {
                    if (c - start == n && (fitsFrom(b, w, r, start, 0, 1) || fitsFrom(b, w, r, c - 1, 0, -1)))
                        return true;
                    start = c + 1;
                }
            }
        }
        for (int c = 0; c < wd; c++) {
            int start = 0;
            for (int r = 0; r <= h; r++) {
                if (r < h) work++;
                if (r == h || b[r][c] == '#') {
                    if (r - start == n && (fitsFrom(b, w, start, c, 1, 0) || fitsFrom(b, w, r - 1, c, -1, 0)))
                        return true;
                    start = r + 1;
                }
            }
        }
        return false;
    }

    // ---- the checks (not part of the tool)
    static char[][] grid(String... rows) {
        char[][] g = new char[rows.length][];
        for (int i = 0; i < rows.length; i++) g[i] = rows[i].toCharArray();
        return g;
    }

    public static void selfCheck() {
        // LC 2018's three boards.
        assert placeWordInCrossword(grid("# #", "  #", "#c "), "abc");
        assert !placeWordInCrossword(grid(" #a", " #c", " #a"), "ac");
        assert placeWordInCrossword(grid("# #", "  #", "# c"), "ca");
        assert placeByTryingAll(grid("# #", "  #", "#c "), "abc") && !placeByTryingAll(grid(" #a", " #c", " #a"), "ac");
        // A run longer than the word is no fit; a one-letter word needs a run of one.
        assert !placeWordInCrossword(grid("    "), "abc") && placeWordInCrossword(grid("   #"), "abc");
        assert placeWordInCrossword(grid("#a#"), "a") && !placeWordInCrossword(grid("#b#"), "a");
        // The two ways agree on many small boards.
        long seed = 11;
        String chars = "# ab";
        for (int t = 0; t < 4000; t++) {
            int h = 1 + (int) ((seed = seed * 0x5851F42D4C957F2DL + 1442695040888963407L) >>> 61);
            int wd = 1 + (int) ((seed = seed * 0x5851F42D4C957F2DL + 1442695040888963407L) >>> 61);
            char[][] g = new char[h][wd];
            for (int r = 0; r < h; r++)
                for (int c = 0; c < wd; c++)
                    g[r][c] = chars.charAt((int) ((seed = seed * 0x5851F42D4C957F2DL + 1442695040888963407L) >>> 62));
            int n = 1 + (int) ((seed = seed * 0x5851F42D4C957F2DL + 1442695040888963407L) >>> 62);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < n; i++) sb.append((char) ('a' + ((seed = seed * 0x5851F42D4C957F2DL + 1) >>> 63)));
            String w = sb.toString();
            assert placeWordInCrossword(g, w) == placeByTryingAll(g, w);
        }
        // The scene: a board of 200 by 200, about one square in four a wall, some squares lettered.
        char[][] big = new char[200][200];
        seed = 2026;
        for (int r = 0; r < 200; r++)
            for (int c = 0; c < 200; c++) {
                seed = seed * 0x5851F42D4C957F2DL + 1442695040888963407L;
                int roll = (int) (seed >>> 54);              // 0 to 1023
                big[r][c] = roll < 64 ? '#' : roll < 108 ? (char) ('a' + roll % 26) : ' ';
            }
        String word = "crosswordpuzzle";
        for (int r = 0; r < 200; r++)                    // spoil every run of 15 with a q in its second square
            for (int c = 0, start = 0; c <= 200; c++)
                if (c == 200 || big[r][c] == '#') { if (c - start == 15) big[r][start + 1] = 'q'; start = c + 1; }
        for (int c = 0; c < 200; c++)
            for (int r = 0, start = 0; r <= 200; r++)
                if (r == 200 || big[r][c] == '#') { if (r - start == 15) big[start + 1][c] = 'q'; start = r + 1; }
        work = 0; boolean slow = placeByTryingAll(big, word); long slowWork = work;
        work = 0; boolean fast = placeWordInCrossword(big, word); long fastWork = work;
        assert !slow && !fast && slowWork == 1_256_392 && fastWork == 81_784;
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
| The word from one square in one direction | new | `CrosswordFill.fitsFrom` |
| First try: every square, every direction | new | `CrosswordFill.placeByTryingAll` |
| Runs between walls, tried both ways | new | `CrosswordFill.placeWordInCrossword` |


## What it costs

Every square is read twice, once in its row and once in its column, and each run as long as the word is checked twice more. So time in step with the size of the board, and no extra space.


## Where it came from

Splitting each row and column into runs between black squares is how crossword grids are numbered and filled by hand and by program [label: folklore].


## Unlocked

- LC 2018 Check if Word Can Be Placed In Crossword · anchor


## The hook

A social club has 400 members, and its records show which pairs of members are friends. It wants to find every group of three in which all three are friends with each other. Trying every possible group of three means 10,586,800 groups. Can each friendship lead straight to the groups it belongs to?
