---
stop: maximal-rectangle
title: Maximal rectangle
class: MaximalRectangle
builds_on: next-smaller-element
ideas: I-A0153
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

The fun run poster from the last stop has its border painted. Now the sponsor wants a logo on it, as large as possible, and the logo must sit on a rectangle made only of blank squares. Blocks of text and photos cover parts of the poster, and small decorations are scattered everywhere, one square each. The draft is 150 rows by 200 columns; the print file is 1,500 rows by 2,000 columns, three million squares. The designer wants the area of the largest blank rectangle, and where it is, before the printer's deadline.


## In hand

- **Next smaller element** (`NextSmallerElement`): for each bar of a bar chart, the nearest lower bar on each side, and from those the largest rectangle that fits under the chart, `largestRectangle(h)`, after a number of looks that grows only with the number of bars.


## First try

Pick a top row and a bottom row, and keep only the columns that are blank all the way between them. The widest run of such columns, times the band's height, is the best rectangle in that band. Do this for every top row and every bottom row, keeping each column's state as the bottom row moves down.


## The wall

There are 11,325 pairs of top and bottom rows in the draft, and each pair walks across all 200 columns: 2,265,000 looks to find a rectangle of 1,274 squares. On the print file there are over a million pairs of rows, each walking 2,000 columns, which comes to 2,251,500,000 looks. The work grows with the square of the height, and that is the wrong way to grow for a print file.


## The turn

Stand on one row and look straight up. In each column, count how many blank squares stand unbroken above it, this row included. Those counts are the bars of a bar chart whose floor is this row, and any blank rectangle whose bottom edge lies on this row fits under that chart. So the largest such rectangle is just the largest rectangle under the bar chart, which the last chapter's tool finds in one pass. Moving down a row changes each count in one look: one more if the square is blank, zero if not. Doing this for every row covers every rectangle, because each one has some bottom row.


## The tool

```java
public class MaximalRectangle {
    public static long steps;                            // squares looked at, outside the bar-chart work

    // The poster's background: true where a square is blank. Blocks of text and pictures are drawn on it,
    // and a scatter of small decorations.
    public static boolean[][] blanks(int rows, int cols, long seed) {
        boolean[][] free = new boolean[rows][cols];
        for (boolean[] r : free) java.util.Arrays.fill(r, true);
        long x = seed;
        for (int b = 0; b < 40; b++) {                   // blocks of text and pictures
            x = x * 6364136223846793005L + 1442695040888963407L;
            int r0 = (int) ((x >>> 33) % rows), c0 = (int) ((x >>> 13) % cols);
            x = x * 6364136223846793005L + 1442695040888963407L;
            int h = 5 + (int) ((x >>> 33) % 40), w = 10 + (int) ((x >>> 13) % 80);
            for (int r = r0; r < Math.min(rows, r0 + h); r++) for (int c = c0; c < Math.min(cols, c0 + w); c++) free[r][c] = false;
        }
        for (int d = 0; d < rows * cols / 400; d++) {    // decorations, one square each
            x = x * 6364136223846793005L + 1442695040888963407L;
            free[(int) ((x >>> 33) % rows)][(int) ((x >>> 13) % cols)] = false;
        }
        return free;
    }

    // The first try: for every top row and every bottom row, walk across the columns and find the widest run
    // of columns that are blank all the way from top to bottom. A column stays blank in the band while each
    // new bottom row is blank in it.
    public static long largestByBands(boolean[][] free) {
        int rows = free.length, cols = free[0].length;
        long best = 0;
        for (int top = 0; top < rows; top++) {
            boolean[] open = new boolean[cols];
            java.util.Arrays.fill(open, true);
            for (int bottom = top; bottom < rows; bottom++) {
                int run = 0;
                for (int c = 0; c < cols; c++) {
                    steps++;
                    open[c] = open[c] && free[bottom][c];
                    run = open[c] ? run + 1 : 0;
                    best = Math.max(best, (long) run * (bottom - top + 1));
                }
            }
        }
        return best;
    }

    // The turn: stand on each row in turn and look up. Each column's height is how many blank squares stand
    // unbroken above and on this row: one more than the row before if this square is blank, else 0. The row is
    // then the floor of a bar chart, and the largest rectangle on that floor is the bar chart's largest rectangle.
    public static long largest(boolean[][] free) {
        int cols = free[0].length;
        int[] height = new int[cols];
        long best = 0;
        for (boolean[] row : free) {
            for (int c = 0; c < cols; c++) { height[c] = row[c] ? height[c] + 1 : 0; steps++; }
            best = Math.max(best, NextSmallerElement.largestRectangle(height));
        }
        return best;
    }

    public static boolean[][] fromStrings(String[] rows) {
        boolean[][] g = new boolean[rows.length][];
        for (int r = 0; r < rows.length; r++) {
            g[r] = new boolean[rows[r].length()];
            for (int c = 0; c < rows[r].length(); c++) g[r][c] = rows[r].charAt(c) == '1';
        }
        return g;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert largest(fromStrings(new String[] {"10100", "10111", "11111", "10010"})) == 6;
        assert largest(fromStrings(new String[] {"0"})) == 0 && largest(fromStrings(new String[] {"1"})) == 1;
        assert largestByBands(fromStrings(new String[] {"10100", "10111", "11111", "10010"})) == 6;
        boolean[][] draft = blanks(150, 200, 85_2026L);
        steps = 0;
        long slow = largestByBands(draft);
        assert slow == 1_274 && steps == 2_265_000;
        steps = 0; NextGreaterElement.looks = 0;
        assert largest(draft) == slow && steps + NextGreaterElement.looks == 104_740;
        boolean[][] print = blanks(1_500, 2_000, 85_2027L);
        steps = 0; NextGreaterElement.looks = 0;
        assert largest(print) == 6_412 && steps + NextGreaterElement.looks == 14_851_123;
    }

    public static void main(String[] args) {
        boolean[][] draft = blanks(150, 200, 85_2026L);
        steps = 0; long a = largestByBands(draft);
        System.out.println("draft, every band of rows: " + a + " blank squares after " + steps + " looks");
        steps = 0; NextGreaterElement.looks = 0; long b = largest(draft);
        System.out.println("draft, row by row as bar charts: " + b + " after " + (steps + NextGreaterElement.looks) + " looks");
        boolean[][] print = blanks(1_500, 2_000, 85_2027L);
        steps = 0; NextGreaterElement.looks = 0; long c = largest(print);
        System.out.println("print file: " + c + " after " + (steps + NextGreaterElement.looks) + " looks; every band would take " + (1_500L * 1_501 / 2 * 2_000));
        selfCheck();
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The blank poster with its blocks and decorations | new | `MaximalRectangle.blanks` |
| Every band of rows, for comparison | new | `MaximalRectangle.largestByBands` |
| Column heights, row by row | new | `MaximalRectangle.largest` |
| The largest rectangle under each row's bar chart | next-smaller-element | `NextSmallerElement.largestRectangle` |
| A small grid written as text | new | `MaximalRectangle.fromStrings` |


## What it costs

Each row costs one look per column to update the heights and then one pass of the bar chart tool, so the whole poster costs a fixed number of looks per square. The draft took 104,740 looks instead of 2,265,000, and the print file took 14,851,123 looks to find a blank rectangle of 6,412 squares. The only extra memory is one row of heights.


## Where it came from

The largest empty rectangle among points in the plane was studied as a geometry problem by Naamad, Lee and Hsu, who gave algorithms whose time depends on the number of points. [label: documented] [src: A. Naamad, D. T. Lee, W.-L. Hsu, On the maximum empty rectangle problem, Discrete Applied Mathematics 8 (1984) 267-277]

Turning each row of a 0/1 grid into a bar chart of column heights and reusing the histogram rectangle is a standard programming exercise; I do not know who first wrote it down. [label: unknown]


## Unlocked

- LC 85 Maximal Rectangle · anchor


## The hook

Before the poster goes out, the race office wants to know how jumbled last year's finish list was. It holds each runner's predicted time, listed in the order they crossed the line, and the office counts every pair where the runner predicted to be slower crossed first. Checking every pair is far too slow. Can a merge sort count those pairs while it sorts, as each runner from the right half jumps the ones still waiting on the left?
