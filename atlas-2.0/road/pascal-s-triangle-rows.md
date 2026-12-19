---
stop: pascal-s-triangle-rows
title: Pascal's triangle rows
class: PascalSTriangleRows
builds_on: carry
ideas: I-A0053
borrows: ArrayList List
status: draft
date: 2026-12-16
---

## The scene

The yard's new sand hopper pours into a pyramid of buckets, one on top, two under it, three under those, twenty rows in all. The planners first want a drawing: for each bucket, how many different paths a single grain could take to reach it, each step dropping to the bucket below on the left or below on the right. The middle bucket of the bottom row should be the busiest and the corners the quietest, but by how much? Then the real question: once a bucket is full, what pours in after that runs over its edges, half to each bucket below. After a thousand loads, which buckets of the bottom row hold sand?


## In hand

From stop 1 (carry) adding numbers place by place, and the habit of building each new column from what the last one left. From the scanning stops, walking along a row once and doing one small thing at each box.


## First try

Ask by recursion. A grain reaches bucket c of row r only from bucket c minus 1 or bucket c of the row above, so the paths to it are the paths to those two added. A bucket at either end of its row has one path.


## The wall

The middle bucket of row 20 has 184,756 paths, and the recursion asks 369,511 questions to find them; row 30's middle has 155,117,520 paths after 310,235,039 questions, because every path is counted one by one. The school formula, r factorial over c factorial times r minus c factorial, is no rescue: 30 factorial overflows a long, and the formula answers 9.


## The turn

Build each row from the one above. The ends are 1, and every inner entry is the sum of the two entries above it, one addition each. The rows up to row 30 take 435 additions in all, and its middle is 155,117,520, as the recursion said. To keep only one row, update it in place from the right: each entry adds the entry to its left, which still holds the old row's value because the walk has not reached it yet. The sand follows the same triangle with one change: a bucket keeps up to one load and passes half of the rest to each bucket below. So the triangle of paths tells where sand would go, but the fill decides how much arrives. After 1,000 loads, bucket 7 of row 20 is full, while the first bucket of that row is still dry, since its one path has to pass every corner bucket above it.


## The tool

```java
import java.util.ArrayList;
import java.util.List;

public class PascalSTriangleRows {
    public static long calls;                            // questions asked by the first try

    // First try: the paths to bucket c of row r come from the two buckets above it, asked by recursion.
    public static long pathsByAsking(int r, int c) {
        calls++;
        if (c == 0 || c == r) return 1;
        return pathsByAsking(r - 1, c - 1) + pathsByAsking(r - 1, c);
    }

    // Second try: the school formula r! / (c! (r - c)!), with factorials in a long.
    public static long pathsByFactorials(int r, int c) {
        long f = 1, g = 1, h = 1;
        for (int i = 2; i <= r; i++) f *= i;
        for (int i = 2; i <= c; i++) g *= i;
        for (int i = 2; i <= r - c; i++) h *= i;
        return f / (g * h);
    }

    // The turn: build each row from the one above. The ends are 1; each inner entry is the sum of the two above.
    public static List<List<Integer>> generate(int numRows) {
        List<List<Integer>> rows = new ArrayList<>();
        for (int r = 0; r < numRows; r++) {
            List<Integer> row = new ArrayList<>();
            for (int c = 0; c <= r; c++)
                row.add(c == 0 || c == r ? 1 : rows.get(r - 1).get(c - 1) + rows.get(r - 1).get(c));
            rows.add(row);
        }
        return rows;
    }

    // One row in one array: update from the right, so each entry still reads the old value to its left.
    public static long[] row(int r) {
        long[] a = new long[r + 1];
        a[0] = 1;
        for (int k = 1; k <= r; k++)
            for (int c = k; c >= 1; c--) a[c] = a[c] + a[c - 1];
        return a;
    }

    public static List<Integer> getRow(int rowIndex) {
        List<Integer> out = new ArrayList<>();
        for (long x : row(rowIndex)) out.add((int) x);
        return out;
    }

    // The hopper: the same triangle, but a bucket keeps up to one load and sends half of the rest to each
    // bucket below.
    public static double champagneTower(int poured, int queryRow, int queryGlass) {
        double[] cur = {poured};
        for (int r = 0; r < queryRow; r++) {
            double[] next = new double[r + 2];
            for (int c = 0; c <= r; c++) {
                double extra = (cur[c] - 1) / 2;
                if (extra > 0) { next[c] += extra; next[c + 1] += extra; }
            }
            cur = next;
        }
        return Math.min(1, cur[queryGlass]);
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert generate(5).toString().equals("[[1], [1, 1], [1, 2, 1], [1, 3, 3, 1], [1, 4, 6, 4, 1]]");
        assert generate(1).toString().equals("[[1]]");
        assert getRow(3).toString().equals("[1, 3, 3, 1]");
        assert getRow(0).toString().equals("[1]") && getRow(1).toString().equals("[1, 1]");
        assert champagneTower(1, 1, 1) == 0.0;
        assert champagneTower(2, 1, 1) == 0.5;
        assert champagneTower(100000009, 33, 17) == 1.0;
        for (int r = 0; r <= 20; r++) {
            long[] a = row(r);
            for (int c = 0; c <= r; c++) assert a[c] == pathsByAsking(r, c) && a[c] == pathsByFactorials(r, c);
        }
    }

    public static void main(String[] args) {
        selfCheck();
        for (int r : new int[] {20, 26, 30}) {
            calls = 0;
            long a = pathsByAsking(r, r / 2);
            System.out.println("row " + r + ", middle bucket: " + a + " paths after " + calls + " questions; the row gives " + row(r)[r / 2]);
        }
        System.out.println("row 30, middle by factorials: " + pathsByFactorials(30, 15) + ", the row: " + row(30)[15]);
        System.out.println("hopper, 1000 loads: bucket 7 of row 20 holds " + champagneTower(1000, 19, 6) + ", bucket 1 holds " + champagneTower(1000, 19, 0));
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| First try: paths by recursion | new | `PascalSTriangleRows.pathsByAsking` |
| Second try: the factorial formula in a long | new | `PascalSTriangleRows.pathsByFactorials` |
| Every row from the one above | new | `PascalSTriangleRows.generate` |
| One row kept in one array, updated from the right | new | `PascalSTriangleRows.row` |
| Pascal's Triangle II | new | `PascalSTriangleRows.getRow` |
| Champagne Tower, the hopper with overflow | new | `PascalSTriangleRows.champagneTower` |


## What it costs

Row r costs r additions, so the whole triangle to row r costs about r squared over 2 additions, and one row in place keeps r plus 1 numbers. The entries grow fast: a long holds every row up to row 66.


## Where it came from

The triangle is named after Pascal, who wrote a treatise on it [label: documented] [src: B. Pascal, Traité du triangle arithmétique, 1665]. It was known centuries before, to Jia Xian and Yang Hui in China and to al-Karaji and Omar Khayyam in Persia [label: documented] [src: Yang Hui, Xiangjie jiuzhang suanfa, 1261].


## Unlocked

- LC 118 Pascal's Triangle · anchor
- LC 119 Pascal's Triangle II · constraint
- LC 799 Champagne Tower · constraint


## The hook

The hopper is fed by a supplier with an odd rule: each day's delivery is the sum of the three deliveries before it, starting from 0, 1 and 1 sack. The yard wants to know how many sacks arrive on day 37, to book the trucks. Stop 76 kept the Fibonacci numbers in boxes, each the sum of the two before. Does this rule need a whole row of boxes, or can three numbers be rolled forward?
