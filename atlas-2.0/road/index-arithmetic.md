---
stop: index-arithmetic
title: Index arithmetic
class: IndexArithmetic
builds_on:
ideas: I-L0045
borrows:
status: draft
date: 2026-12-15
---

## The scene

Above the entrance of a train station hangs a sign of 50 rows by 50 columns of lights, 2,500 in all, that scrolls a message: every tick, every light takes the value of the light before it in reading order, left to right and top to bottom, and the last light wraps round to the first. The station's computer was switched off for a moment, and when it comes back it has missed 100 ticks. To stay in step with the clock it must show the sign as it would be 100 places on, and it must do it before the next tick.

The program has the sign as a grid of boxes, from the last chapter, and it already knows how to do one tick.

## In hand

You have the numbered box, and from Grid of boxes the grid: `g[r][c]`, row r and column c, with a row of rows behind it. From Modular arithmetic you know that `% total` wraps a position past the end round to zero, and that `/` drops the fraction. From Prefix sum array you saw box numbers like `p[to + 1]` worked out rather than written down. This chapter calls no code from earlier stops.

## First try

Do what the sign does: one tick, a hundred times. A tick walks the grid in reading order with a spare variable, puts the carried light in each box and picks up the one that was there, like the carry in Carry the one passed along a row. A hundred calls and the sign is where it should be. Each tick is simple and plainly correct.

## The wall

A tick touches all 2,500 lights, so a hundred ticks move lights 250,000 times, and every light is moved a hundred times on its way to a place you could have named at the start. The run below counts exactly that. If the outage were a minute of ticks at sixty a second, 3,600 ticks, it would be nine million moves to catch up, and the next tick would come long before the work was done.

## The turn

A box number is an ordinary number, and you can do arithmetic with it. Number the lights 0 to 2,499 in reading order. Light number i lives in row i / 50 and column i % 50, because each row holds 50. After k ticks it has moved k places, to number i + k, and the ones that run past 2,499 wrap round: (i + k) % 2,500. So each light can go straight to where it ends up, in one move. That is index arithmetic: work out where to read and where to write instead of walking there.

The few shapes of this arithmetic cover a surprising amount. Reading a row backwards is n - 1 - i. Writing a row twice is i and i + n. Dealing two halves like cards puts the first half at 2i and the second at 2i + 1. Pouring a grid into a new shape keeps the reading-order number i and divides it by the new width. A zigzag over a few rows repeats every 2(rows - 1) letters, so each row's letters sit at fixed distances inside each swing.

The care is all at the edges. Check the arithmetic on the first box, the last box and the one where a row turns into the next: light 49 is row 0, column 49, and light 50 is row 1, column 0. When the row is changed in place, work out first how far each item travels, and fill from the end so you never write over something you still have to read.

## The tool

```java
public class IndexArithmetic {
    public static long rounds;                           // boxes moved, so we can count the work

    // The first try: move the whole panel along by one place, carrying the last light into the first box.
    public static void shiftOneStep(int[][] g) {
        int carried = g[g.length - 1][g[0].length - 1];
        for (int r = 0; r < g.length; r++)
            for (int c = 0; c < g[r].length; c++) {
                rounds++;
                int here = g[r][c];
                g[r][c] = carried;
                carried = here;
            }
    }

    public static void shiftByStepping(int[][] g, int k) {
        for (int step = 0; step < k; step++) shiftOneStep(g);
    }

    // Number the boxes 0, 1, 2, ... in reading order: box i is row i / w, column i % w. Moving k places is i + k,
    // wrapping past the end with % total. Each light is moved once, straight to where it ends up.
    public static int[][] shift(int[][] g, int k) {
        int h = g.length, w = g[0].length, total = h * w;
        int[][] out = new int[h][w];
        for (int i = 0; i < total; i++) {
            rounds++;
            int j = (i + k) % total;
            out[j / w][j % w] = g[i / w][i % w];
        }
        return out;
    }

    // Read a row back to front: the item at i goes to n - 1 - i.
    public static int[] reversed(int[] xs) {
        int n = xs.length;
        int[] out = new int[n];
        for (int i = 0; i < n; i++) out[n - 1 - i] = xs[i];
        return out;
    }

    // The row twice over: item i lands at i and at i + n.
    public static int[] twice(int[] xs) {
        int n = xs.length;
        int[] out = new int[2 * n];
        for (int i = 0; i < n; i++) { out[i] = xs[i]; out[i + n] = xs[i]; }
        return out;
    }

    // Deal the two halves in turn: x1 y1 x2 y2 ... The first half goes to 2i, the second to 2i + 1.
    public static int[] interleaveHalves(int[] xs) {
        int n = xs.length / 2;
        int[] out = new int[2 * n];
        for (int i = 0; i < n; i++) { out[2 * i] = xs[i]; out[2 * i + 1] = xs[n + i]; }
        return out;
    }

    // Pour a grid into a new shape with the same number of boxes, keeping reading order.
    public static int[][] reshape(int[][] g, int rows, int cols) {
        int w = g[0].length, total = g.length * w;
        if (rows * cols != total) return g;
        int[][] out = new int[rows][cols];
        for (int i = 0; i < total; i++) out[i / cols][i % cols] = g[i / w][i % w];
        return out;
    }

    // Write text down and up a zigzag over some rows, then read it row by row. One full swing is 2(rows - 1) letters;
    // in each swing, row r gets the letter at r and, for the middle rows, the one at swing - r.
    public static String zigzag(String s, int rows) {
        if (rows == 1) return s;
        int swing = 2 * (rows - 1);
        StringBuilder out = new StringBuilder();
        for (int r = 0; r < rows; r++)
            for (int start = 0; start + r < s.length(); start += swing) {
                out.append(s.charAt(start + r));
                int back = start + swing - r;
                if (r != 0 && r != rows - 1 && back < s.length()) out.append(s.charAt(back));
            }
        return out.toString();
    }

    // Each zero is written twice and the row keeps its length. Count how far each item is pushed, then fill from the back.
    public static void doubleZeros(int[] a) {
        int n = a.length, zeros = 0;
        for (int x : a) if (x == 0) zeros++;
        for (int i = n - 1; i >= 0; i--) {
            if (a[i] == 0) zeros--;
            int to = i + zeros;                          // every zero before i pushes it one further
            if (a[i] == 0 && to + 1 < n) a[to + 1] = 0;
            if (to < n) a[to] = a[i];
        }
    }

    // Box numbers stored in boxes: out[i] = xs[xs[i]].
    public static int[] followOnce(int[] xs) {
        int[] out = new int[xs.length];
        for (int i = 0; i < xs.length; i++) out[i] = xs[xs[i]];
        return out;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[][] panel = new int[50][50];
        for (int r = 0; r < 50; r++) for (int c = 0; c < 50; c++) panel[r][c] = r * 50 + c;
        rounds = 0;
        int[][] jumped = shift(panel, 100);
        assert rounds == 2_500;
        rounds = 0;
        shiftByStepping(panel, 100);
        assert rounds == 250_000;
        for (int r = 0; r < 50; r++) for (int c = 0; c < 50; c++) assert jumped[r][c] == panel[r][c];
        assert jumped[2][0] == 0 && jumped[0][0] == 2_400;   // light 0 moved two rows down; light 2,400 wrapped to the front
        int[][] small = shift(new int[][]{{1, 2, 3}, {4, 5, 6}}, 2);
        assert small[0][0] == 5 && small[0][2] == 1 && small[1][2] == 4;
        assert java.util.Arrays.equals(reversed(new int[]{1, 2, 3}), new int[]{3, 2, 1});
        assert java.util.Arrays.equals(twice(new int[]{7, 8}), new int[]{7, 8, 7, 8});
        assert java.util.Arrays.equals(interleaveHalves(new int[]{1, 2, 3, 10, 20, 30}), new int[]{1, 10, 2, 20, 3, 30});
        assert reshape(new int[][]{{1, 2}, {3, 4}}, 1, 4)[0][3] == 4 && reshape(new int[][]{{1, 2, 3, 4}}, 2, 2)[1][0] == 3;
        assert zigzag("ABCDEFGHIJ", 3).equals("AEIBDFHJCG") && zigzag("ABCD", 1).equals("ABCD");
        int[] z = {1, 0, 2, 3, 0, 4, 5};
        doubleZeros(z);
        assert java.util.Arrays.equals(z, new int[]{1, 0, 0, 2, 3, 0, 0});
        assert java.util.Arrays.equals(followOnce(new int[]{2, 0, 1}), new int[]{1, 2, 0});
    }

    public static void main(String[] args) {
        selfCheck();
        int[][] panel = new int[50][50];
        for (int r = 0; r < 50; r++) for (int c = 0; c < 50; c++) panel[r][c] = r * 50 + c;
        rounds = 0;
        shift(panel, 100);
        long jump = rounds;
        rounds = 0;
        shiftByStepping(panel, 100);
        System.out.println("50 by 50 panel, 100 places on: " + rounds + " moves by stepping, " + jump + " by arithmetic");
        System.out.println("ABCDEFGHIJ in a 3-row zigzag: " + zigzag("ABCDEFGHIJ", 3));
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: one tick, every light passed along | new | `IndexArithmetic.shiftOneStep` |
| A hundred ticks one after another | new | `IndexArithmetic.shiftByStepping` |
| Number the boxes; row i / w, column i % w; move to (i + k) % total | new | `IndexArithmetic.shift` |
| n - 1 - i | new | `IndexArithmetic.reversed` |
| i and i + n | new | `IndexArithmetic.twice` |
| 2i and 2i + 1 | new | `IndexArithmetic.interleaveHalves` |
| Keep the reading-order number, change the width | new | `IndexArithmetic.reshape` |
| Positions inside a repeating swing | new | `IndexArithmetic.zigzag` |
| Work out each item's travel, then fill from the back | new | `IndexArithmetic.doubleZeros` |
| A box number read from a box | new | `IndexArithmetic.followOnce` |

## What it costs

Jumping ahead by arithmetic moves each light once: 2,500 moves for the station sign whatever the number of missed ticks, against 250,000 for a hundred ticks one by one, and the work no longer depends on k at all. Each move costs a division and a remainder. The memory is a second grid of the same size; the first try needed only one spare variable, which is the price of moving every light straight to its place.

## Where it came from

Laying a grid out as one long row in reading order, row after row, is called row-major order; FORTRAN chose the other way, column after column, and the two conventions live on side by side in today's languages and libraries [label: documented] [src: Wikipedia, Row- and column-major order].

The habit of computing an address from a row and a column is as old as stored-program machines, and nobody is credited with it [label: unknown].

## Unlocked

- LC 6 ZigZag Conversion · anchor
- LC 482 License Key Formatting · anchor
- LC 566 Reshape the Matrix · anchor
- LC 1138 Alphabet Board Path · anchor
- LC 1260 Shift 2D Grid · anchor
- LC 1389 Create Target Array in the Given Order · anchor
- LC 1528 Shuffle String · anchor
- LC 1844 Replace All Digits with Characters · anchor
- LC 1929 Concatenation of Array · anchor
- LC 1980 Find Unique Binary String · anchor
- LC 2022 Convert 1D Array Into 2D Array · anchor
- LC 2075 Decode the Slanted Ciphertext · anchor
- LC 251 Flatten 2D Vector · anchor
- LC 3925 Concatenate Array With Reverse · anchor
- LC 2647 Color the Triangle Red · anchor
- LC 1089 Duplicate Zeros · constraint
- LC 1920 Build Array from Permutation · constraint
- LC 2717 Semi-Ordered Permutation · constraint
- LC 3210 Find the Encrypted String · constraint
- LC 3400 Maximum Number of Matching Indices After Right Shifts · constraint
- LC 3744 Find Kth Character in Expanded String · constraint
- LC 1470 Shuffle the Array · combo
- LC 2946 Matrix Similarity After Cyclic Shifts · combo
- LC 3379 Transformed Array · combo
- LC 4043 Count Rotations With Exactly K Equal Adjacent Pairs · combo

## The hook

Almost every method here built a second row or a second grid to write into, because writing into the same boxes you are reading from can destroy a value before you have read it. Sometimes there is no room for a second row, and the job is as small as it gets: two boxes have to trade their contents. Copy the first into the second and the second's value is gone. How do you exchange the contents of two boxes without losing either?
