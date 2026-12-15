---
stop: 2d-binary-indexed-tree
title: 2D binary indexed tree
class: Stop2dBinaryIndexedTree
builds_on: fenwick-tree-prefix-sums 2d-prefix-sum
ideas: I-A0895
borrows:
status: draft
date: 2026-12-15
---

## The scene

The fair's ground is a grid of 1,000 by 1,000 plots, and every plot keeps a count of the tickets sold in it. Sales and refunds arrive all evening, one plot at a time, and in between them the organisers keep asking the same kind of question: how many tickets were sold inside this rectangle of the ground, from row 120 to row 610 and column 40 to column 875? A busy evening brings 200,000 such events, about half changes and half questions, and each question is asked by someone standing at the office window.


## In hand

- **Fenwick tree prefix sums** (`FenwickTreePrefixSums`): box i of one row holds the stretch ending at i, as long as i's lowest bit; `add` changes one place and `between` totals a stretch, each in about log n steps, and `lowestBit` gives the step.
- **2D prefix sum** (`Stop2dPrefixSum`): the corner table `corners` holds every rectangle from the top-left down to a corner, so `block` totals any rectangle from four corners.
- Through them, the **prefix sum array** (`PrefixSumArray`) and the **grid of boxes** (`GridOfBoxes`).


## First try

The corner table answers any rectangle in four reads, so use it. The trouble is a sale: one plot changes, and every corner below and to the right of it holds a wrong total. The plain fix is to build the table again after each change. On the first 1,000 events of the evening the answers came out right, 523,098,101 tickets asked about in all.


## The wall

Each rebuild touches all 1,000,000 plots, so those 1,000 events cost 501,002,000 boxes, and the whole evening's 100,000 changes would cost a hundred billion. Keeping a Fenwick tree for each row instead makes a change cheap, one row of about ten boxes, but then a question must ask every row inside the rectangle: 2,604,486 boxes for the same 1,000 events, still thousands for every question.


## The turn

Do to the rows what the Fenwick tree did to the plots of one row. Make a Fenwick tree over the rows whose boxes are not numbers but whole Fenwick trees over the columns. Box [i][j] holds the rectangle of rows ending at i, as many rows as i's lowest bit, and of columns ending at j, as many as j's lowest bit. A change climbs the row steps and, at each, the column steps; a total from the top-left drops lowest bits in both. A rectangle is then four such totals, exactly as in the corner table.


## The tool

```java
public class Stop2dBinaryIndexedTree {
    public static long steps;                          // boxes read or written in this stop's own code
    static long seed;

    static int next(int bound) {
        seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
        return (int) (seed % bound);
    }

    // The fair's ground: tickets sold so far in each plot.
    public static int[][] ground(int rows, int cols, long s) {
        seed = s;
        int[][] g = new int[rows][cols];
        for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++) g[r][c] = next(20);
        return g;
    }

    // An evening of events: {0, r, c, change} is a sale or a refund; {1, r1, c1, r2, c2} is a question.
    public static int[][] evening(int rows, int cols, int events, long s) {
        seed = s;
        int[][] e = new int[events][];
        for (int i = 0; i < events; i++) {
            if (i % 2 == 0) {
                e[i] = new int[] {0, next(rows), next(cols), 1 + next(9)};
            } else {
                int r1 = next(rows), r2 = next(rows), c1 = next(cols), c2 = next(cols);
                e[i] = new int[] {1, Math.min(r1, r2), Math.min(c1, c2), Math.max(r1, r2), Math.max(c1, c2)};
            }
        }
        return e;
    }

    // First try: the corner table, built again after every change.
    public static long byCorners(int[][] g, int[][] events) {
        long answers = 0;
        long[][] p = Stop2dPrefixSum.corners(g);
        steps += (long) g.length * g[0].length;
        for (int[] e : events) {
            if (e[0] == 0) {
                g[e[1]][e[2]] += e[3];
                p = Stop2dPrefixSum.corners(g);
                steps += (long) g.length * g[0].length;
            } else {
                answers += Stop2dPrefixSum.block(p, e[1], e[2], e[3], e[4]);
                steps += 4;
            }
        }
        return answers;
    }

    // Second try: one Fenwick tree per row. A change touches one row; a question asks every row in the block.
    public static long byRowTrees(int[][] g, int[][] events) {
        long[][] row = new long[g.length][];
        for (int r = 0; r < g.length; r++) {
            int[] f = new int[g[r].length + 1];
            for (int c = 0; c < g[r].length; c++) f[c + 1] = g[r][c];
            row[r] = FenwickTreePrefixSums.build(f);
        }
        long answers = 0;
        for (int[] e : events) {
            if (e[0] == 0) {
                FenwickTreePrefixSums.add(row[e[1]], e[2] + 1, e[3]);
            } else {
                for (int r = e[1]; r <= e[3]; r++) answers += FenwickTreePrefixSums.between(row[r], e[2] + 1, e[4] + 1);
            }
        }
        return answers;
    }

    // The turn: a Fenwick tree over the rows whose boxes are Fenwick trees over the columns.
    // Box [i][j] holds the rectangle of rows ending at i, as many as i's lowest bit, and columns likewise for j.
    public static long[][] build(int[][] g) {
        int rows = g.length, cols = g[0].length;
        long[][] t = new long[rows + 1][cols + 1];
        for (int i = 1; i <= rows; i++) {
            for (int j = 1; j <= cols; j++) {
                t[i][j] += g[i - 1][j - 1];
                int right = j + (int) FenwickTreePrefixSums.lowestBit(j);   // each row first, as in the one-row build
                if (right <= cols) t[i][right] += t[i][j];
                steps++;
            }
        }
        for (int i = 1; i <= rows; i++) {
            int down = i + (int) FenwickTreePrefixSums.lowestBit(i);       // then whole rows pass on down
            if (down > rows) continue;
            for (int j = 1; j <= cols; j++) { t[down][j] += t[i][j]; steps++; }
        }
        return t;
    }

    // Built one plot at a time instead, for the checks and to count the difference.
    public static long[][] buildByAdding(int[][] g) {
        long[][] t = new long[g.length + 1][g[0].length + 1];
        for (int r = 0; r < g.length; r++) for (int c = 0; c < g[0].length; c++) add(t, r, c, g[r][c]);
        return t;
    }

    public static void add(long[][] t, int r, int c, long delta) {
        for (int i = r + 1; i < t.length; i += (int) FenwickTreePrefixSums.lowestBit(i)) {
            for (int j = c + 1; j < t[i].length; j += (int) FenwickTreePrefixSums.lowestBit(j)) {
                t[i][j] += delta;
                steps++;
            }
        }
    }

    // Tickets in rows 0..r and columns 0..c: drop lowest bits in both directions.
    public static long upTo(long[][] t, int r, int c) {
        long sum = 0;
        for (int i = r + 1; i > 0; i -= (int) FenwickTreePrefixSums.lowestBit(i)) {
            for (int j = c + 1; j > 0; j -= (int) FenwickTreePrefixSums.lowestBit(j)) {
                sum += t[i][j];
                steps++;
            }
        }
        return sum;
    }

    // A rectangle is four corners, as in the corner table.
    public static long block(long[][] t, int r1, int c1, int r2, int c2) {
        return upTo(t, r2, c2) - upTo(t, r1 - 1, c2) - upTo(t, r2, c1 - 1) + upTo(t, r1 - 1, c1 - 1);
    }

    public static long byTwoLevelTree(int[][] g, int[][] events) {
        long[][] t = build(g);
        long answers = 0;
        for (int[] e : events) {
            if (e[0] == 0) add(t, e[1], e[2], e[3]);
            else answers += block(t, e[1], e[2], e[3], e[4]);
        }
        return answers;
    }

    // The ground can be set to a value rather than changed by one: add the difference.
    public static void set(long[][] t, int[][] g, int r, int c, int value) {
        add(t, r, c, value - g[r][c]);
        g[r][c] = value;
    }

    // ---- the checks (not part of the tool)
    static int[][] copy(int[][] g) {
        int[][] h = new int[g.length][];
        for (int r = 0; r < g.length; r++) h[r] = g[r].clone();
        return h;
    }

    public static void selfCheck() {
        int[][] g = {{3, 0, 1, 4, 2}, {5, 6, 3, 2, 1}, {1, 2, 0, 1, 5}, {4, 1, 0, 1, 7}, {1, 0, 3, 0, 5}};
        long[][] t = build(g);
        long[][] u = buildByAdding(g);
        for (int i = 0; i < t.length; i++) for (int j = 0; j < t[0].length; j++) assert t[i][j] == u[i][j];
        assert block(t, 2, 1, 4, 3) == 8;
        set(t, g, 3, 2, 2);
        assert block(t, 2, 1, 4, 3) == 10;
        assert block(t, 0, 0, 4, 4) == 60;
        for (long s = 1; s <= 25; s++) {
            int rows = 1 + (int) (s % 9), cols = 1 + (int) (s * 7 % 11);
            int[][] base = ground(rows, cols, s);
            int[][] ev = evening(rows, cols, 60, s + 100);
            long a = byCorners(copy(base), ev);
            assert byRowTrees(copy(base), ev) == a;
            assert byTwoLevelTree(copy(base), ev) == a;
            long[][] x = build(base), y = buildByAdding(base);
            for (int i = 0; i < x.length; i++) for (int j = 0; j < x[0].length; j++) assert x[i][j] == y[i][j];
        }
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("checks pass");
        int[][] g = ground(1000, 1000, 213);
        int[][] ev = evening(1000, 1000, 1000, 2131);
        steps = 0;
        long a = byCorners(copy(g), ev);
        System.out.println("1000 events, corner table rebuilt: " + a + " tickets asked about, " + steps + " boxes");
        steps = 0;
        FenwickTreePrefixSums.steps = 0;
        long b = byRowTrees(copy(g), ev);
        System.out.println("tree per row: " + b + ", " + (steps + FenwickTreePrefixSums.steps) + " boxes");
        steps = 0;
        buildByAdding(g);
        long byAdding = steps;
        steps = 0;
        long[][] t = build(g);
        long built = steps;
        long c = 0;
        for (int[] e : ev) {
            if (e[0] == 0) add(t, e[1], e[2], e[3]);
            else c += block(t, e[1], e[2], e[3], e[4]);
        }
        System.out.println("two-level tree: " + c + ", building " + built + " boxes (one plot at a time "
            + byAdding + "), then " + (steps - built) + " boxes");
        int[][] night = evening(1000, 1000, 200_000, 2132);
        steps = 0;
        t = build(g);
        built = steps;
        long time = System.nanoTime();
        for (int[] e : night) {
            if (e[0] == 0) add(t, e[1], e[2], e[3]);
            else block(t, e[1], e[2], e[3], e[4]);
        }
        System.out.println("200000 events, two-level tree: " + (steps - built) + " boxes, "
            + (System.nanoTime() - time) / 1_000_000 + " ms");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The lowest bit of a place | fenwick-tree-prefix-sums | `FenwickTreePrefixSums.lowestBit` |
| One row's tree, built | fenwick-tree-prefix-sums | `FenwickTreePrefixSums.build` |
| Change one place in a row | fenwick-tree-prefix-sums | `FenwickTreePrefixSums.add` |
| Total a stretch of a row | fenwick-tree-prefix-sums | `FenwickTreePrefixSums.between` |
| The corner table | 2d-prefix-sum | `Stop2dPrefixSum.corners` |
| A rectangle from four corners | 2d-prefix-sum | `Stop2dPrefixSum.block` |
| The ground | new | `Stop2dBinaryIndexedTree.ground` |
| An evening of sales and questions | new | `Stop2dBinaryIndexedTree.evening` |
| First try: rebuild the corner table | new | `Stop2dBinaryIndexedTree.byCorners` |
| Second try: a tree for each row | new | `Stop2dBinaryIndexedTree.byRowTrees` |
| Build the two-level tree | new | `Stop2dBinaryIndexedTree.build` |
| Build it one plot at a time | new | `Stop2dBinaryIndexedTree.buildByAdding` |
| Change one plot | new | `Stop2dBinaryIndexedTree.add` |
| Total from the top-left | new | `Stop2dBinaryIndexedTree.upTo` |
| A rectangle from four totals | new | `Stop2dBinaryIndexedTree.block` |
| The whole evening | new | `Stop2dBinaryIndexedTree.byTwoLevelTree` |
| Set a plot to a value | new | `Stop2dBinaryIndexedTree.set` |


## What it costs

A change or a total takes about log rows times log columns boxes, around 100 here, and a rectangle takes four totals. The same 1,000 events cost 59,641 boxes, against 501,002,000 for rebuilding. The whole evening of 200,000 events took 12,246,084 boxes and about 45 milliseconds. Building the tree row by row and then passing rows down took 1,994,000 boxes; adding the plots one at a time would take 25,603,600. The tree needs one box per plot, the same room as the ground itself.


## Where it came from

Peter Fenwick described the tree of stretches for one row of cumulative counts [label: documented] [src: P. M. Fenwick, A new data structure for cumulative frequency tables, Software: Practice and Experience 24(3), 1994].

Nesting it, a tree of trees for a grid, is how programmers have long carried it into two dimensions, with no single source recorded [label: folklore].


## Unlocked

- LC 308 Range Sum Query 2D - Mutable · anchor


## The hook

The trees of this stop were hidden in arrays, made of lowest bits. The fair also has a real tree: its stewards, each reporting to one boss, with the head steward at the top. For the closing party the organisers want to thank the most experienced stewards, but a steward and their own boss cannot both leave their posts. Trying every set of stewards, as with the generators, means 2^300 sets for 300 stewards. What can the tree's own shape do?
