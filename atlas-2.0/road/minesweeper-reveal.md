---
stop: minesweeper-reveal
title: Minesweeper reveal
class: MinesweeperReveal
builds_on: stack grid-of-boxes
ideas: I-A0974
borrows:
status: draft
date: 2026-12-16
---

## The scene

The games club is building a minesweeper board of a thousand by a thousand squares, a million in all, with a mine on about one square in a hundred. When a player clicks a square with no mines touching it, the game must at once show the whole open field around it: every connected blank square, and the numbered squares at its edge. The club's first players arrive on Saturday, and the slow version froze the screen for most of a minute.


## In hand

From stop 14 (grid of boxes) the grid read by row and column, with the eight neighbours of a square found by stepping one row or column either way. From stop 41 (stack) the pile of things still to do, where the newest is taken off first.


## First try

Show the clicked square. Then sweep the whole board from the top, showing any hidden square next to a shown blank, and sweep again and again until a sweep shows nothing new.


## The wall

Each sweep reads the whole board to open only the squares at the edge of what is already open. This click takes hundreds of sweeps: 518,901,697 squares looked at in all, for a field of 989,179 shown squares, and a bigger board would take even more sweeps.


## The turn

Keep a stack of squares still to show, and mark each square as it goes on the stack so it never goes on twice. Take one off and count the mines around it. If it is blank, put its hidden neighbours on the stack. If it has a number, show the number and stop there. Every square is handled once: 7,901,697 looks, most of them counting mines.


## The tool

```java
public class MinesweeperReveal {
    public static long looks;                            // squares looked at, so we can count the work

    // A board of rows by cols squares, with mines dropped on about one square in a hundred. 'M' is a hidden
    // mine and 'E' a hidden empty square.
    public static char[][] board(int rows, int cols, long seed) {
        char[][] b = new char[rows][cols];
        long x = seed;
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++) {
                x = x * 6364136223846793005L + 1442695040888963407L;
                b[r][c] = (x >>> 33) % 100 == 0 ? 'M' : 'E';
            }
        return b;
    }

    // How many mines touch a square, among its eight neighbours.
    public static int minesAround(char[][] b, int r, int c) {
        int count = 0;
        for (int dr = -1; dr <= 1; dr++)
            for (int dc = -1; dc <= 1; dc++) {
                int rr = r + dr, cc = c + dc;
                if ((dr != 0 || dc != 0) && rr >= 0 && rr < b.length && cc >= 0 && cc < b[0].length) {
                    looks++;
                    if (b[rr][cc] == 'M' || b[rr][cc] == 'X') count++;
                }
            }
        return count;
    }

    private static boolean nextToBlank(char[][] b, int r, int c) {
        for (int dr = -1; dr <= 1; dr++)
            for (int dc = -1; dc <= 1; dc++) {
                int rr = r + dr, cc = c + dc;
                if (rr >= 0 && rr < b.length && cc >= 0 && cc < b[0].length && b[rr][cc] == 'B') return true;
            }
        return false;
    }

    private static void show(char[][] b, int r, int c) {
        int m = minesAround(b, r, c);
        b[r][c] = m == 0 ? 'B' : (char) ('0' + m);
    }

    // The first try: show the clicked square, then sweep the whole board again and again, showing any hidden
    // empty square that touches a shown blank, until a sweep shows nothing new.
    public static char[][] revealBySweeping(char[][] b, int r, int c) {
        if (b[r][c] == 'M') { b[r][c] = 'X'; return b; }
        show(b, r, c);
        boolean changed = b[r][c] == 'B';
        while (changed) {
            changed = false;
            for (int i = 0; i < b.length; i++)
                for (int j = 0; j < b[0].length; j++) {
                    looks++;
                    if (b[i][j] == 'E' && nextToBlank(b, i, j)) { show(b, i, j); changed = true; }
                }
        }
        return b;
    }

    // The turn: keep a stack of squares still to show. Show one; if it is blank, put its hidden neighbours on
    // the stack. Each square goes on the stack at most once, because it is marked when it goes on.
    public static char[][] reveal(char[][] b, int r, int c) {
        if (b[r][c] == 'M') { b[r][c] = 'X'; return b; }
        int cols = b[0].length;
        int[] todo = StopStack.newStack(b.length * cols);
        StopStack.push(todo, r * cols + c);
        b[r][c] = '?';
        while (!StopStack.isEmpty(todo)) {
            int at = StopStack.pop(todo), i = at / cols, j = at % cols;
            show(b, i, j);
            if (b[i][j] != 'B') continue;
            for (int dr = -1; dr <= 1; dr++)
                for (int dc = -1; dc <= 1; dc++) {
                    int rr = i + dr, cc = j + dc;
                    if (rr >= 0 && rr < b.length && cc >= 0 && cc < cols && b[rr][cc] == 'E') {
                        b[rr][cc] = '?';
                        StopStack.push(todo, rr * cols + cc);
                    }
                }
        }
        return b;
    }

    // ---- the checks (not part of the tool)
    private static String rows(char[][] b) {
        StringBuilder s = new StringBuilder();
        for (char[] row : b) s.append(new String(row)).append('/');
        return s.toString();
    }

    private static char[][] of(String... rows) {
        char[][] b = new char[rows.length][];
        for (int i = 0; i < rows.length; i++) b[i] = rows[i].toCharArray();
        return b;
    }

    public static void selfCheck() {
        // LC 529: clicking [3,0] on the first board, then [1,2] on the result.
        char[][] b = reveal(of("EEEEE", "EEMEE", "EEEEE", "EEEEE"), 3, 0);
        assert rows(b).equals("B1E1B/B1M1B/B111B/BBBBB/");
        assert rows(reveal(b, 1, 2)).equals("B1E1B/B1X1B/B111B/BBBBB/");
        for (long seed = 1; seed <= 30; seed++) {
            char[][] a = board(40, 50, seed), z = board(40, 50, seed);
            assert rows(reveal(a, 20, 25)).equals(rows(revealBySweeping(z, 20, 25)));
        }
        char[][] slow = board(1_000, 1_000, 2026L), fast = board(1_000, 1_000, 2026L);
        int r = 500, c = 500;
        while (slow[r][c] == 'M' || minesAround(slow, r, c) != 0) c++;
        looks = 0; revealBySweeping(slow, r, c); long swept = looks;
        looks = 0; reveal(fast, r, c); long stacked = looks;
        assert rows(slow).equals(rows(fast));
        int shown = 0;
        for (char[] row : fast) for (char ch : row) if (ch != 'E' && ch != 'M') shown++;
        assert c == 500 && swept == 518_901_697 && stacked == 7_901_697 && shown == 989_179;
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
| A stack of squares to show | stack | `StopStack.push` |
| Take the newest one | stack | `StopStack.pop` |
| The board | new | `MinesweeperReveal.board` |
| Mines touching a square | new | `MinesweeperReveal.minesAround` |
| First try: sweep until nothing changes | new | `MinesweeperReveal.revealBySweeping` |
| One stack, each square once | new | `MinesweeperReveal.reveal` |


## What it costs

A count of up to eight neighbours for each shown square, so time in step with the size of the open field, and a stack that can hold every square at worst.


## Where it came from

Opening blank regions in minesweeper is flood fill, described for raster images by Smith [label: documented] [src: Smith, Tint fill, SIGGRAPH 1979 proceedings].


## Unlocked

- LC 529 Minesweeper · anchor


## The hook

The tree surgeon's report must trace the outline of a tree: down the left edge from the top, along every leaf from left to right, then back up the right edge. A walk that visits everyone in the tree sees each of them, but in the wrong order for an outline. How can one walk of the tree draw its outline?
