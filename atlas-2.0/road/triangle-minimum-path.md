---
stop: triangle-minimum-path
title: Triangle minimum path
class: TriangleMinimumPath
builds_on: unique-paths
ideas: I-A0424
borrows:
status: draft
date: 2026-12-16
---

## The scene

The climbing club's scree slope has 24 rows of ledges, with one ledge at the top and one more ledge in each row going down, 300 ledges in all. Each ledge has a climbing time from 1 to 99 minutes, measured by the club last summer. From any ledge a climber steps down to one of the two ledges just below it. The club wants the quickest way from the top to the bottom row, to mark it with paint for the beginners' day on Saturday.


## In hand

From stop 87 (unique paths) the table filled one box at a time, each box built from boxes already filled, and the cheapest-route table where a box adds its own cost to the smaller of the two boxes it can be reached from.


## First try

From each ledge, try both ledges below it, and from each of those, both below again, all the way to the bottom row, then keep the quickest total found from the top.


## The wall

Every way down is tried in full, and the ledges in the middle of the slope are climbed again for each way that reaches them. With 24 rows that is 16,777,215 ledges visited, and each extra row doubles it.


## The turn

Work up from the bottom. A ledge on the bottom row takes its own time. Any other ledge's quickest way down is its own time plus the quicker of the two ledges below it, and those are known once the row below is done. One row of boxes is enough, reused for each row going up. The top box ends with the answer, 677 minutes, after 300 ledges filled.


## The tool

```java
public class TriangleMinimumPath {
    public static long steps;                            // cells added, so we can count the work

    // The scree slope: row r has r + 1 ledges, each with a climbing time from 1 to 99 minutes.
    public static int[][] slope(int rows, long seed) {
        int[][] t = new int[rows][];
        long x = seed;
        for (int r = 0; r < rows; r++) {
            t[r] = new int[r + 1];
            for (int c = 0; c <= r; c++) {
                x = x * 6364136223846793005L + 1442695040888963407L;
                t[r][c] = 1 + (int) ((x >>> 33) % 99);
            }
        }
        return t;
    }

    // The first try: from each ledge try both ledges below it, all the way down, and keep the quickest.
    public static long quickestByTrying(int[][] t, int r, int c) {
        steps++;
        if (r == t.length - 1) return t[r][c];
        return t[r][c] + Math.min(quickestByTrying(t, r + 1, c), quickestByTrying(t, r + 1, c + 1));
    }

    // The turn: work up from the base. A ledge's quickest way down is its own time plus the quicker of the two
    // ledges below it, and those are known once the row below is done. One row of boxes is enough.
    public static long quickest(int[][] t) {
        long[] below = new long[t.length + 1];
        for (int r = t.length - 1; r >= 0; r--)
            for (int c = 0; c <= r; c++) {
                steps++;
                below[c] = t[r][c] + Math.min(below[c], below[c + 1]);
            }
        return below[0];
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 120: 2 / 3 4 / 6 5 7 / 4 1 8 3 gives 2 + 3 + 5 + 1 = 11.
        int[][] t = {{2}, {3, 4}, {6, 5, 7}, {4, 1, 8, 3}};
        assert quickest(t) == 11 && quickestByTrying(t, 0, 0) == 11;
        assert quickest(new int[][] {{-10}}) == -10;
        for (long seed = 1; seed <= 20; seed++) {
            int[][] s = slope(12, seed);
            assert quickest(s) == quickestByTrying(s, 0, 0);
        }
        // The same table as the warehouse routes: quickest way down a square of shelves, worked out both ways.
        assert UniquePaths.leastWaiting(new int[][] {{1, 3, 1}, {1, 5, 1}, {4, 2, 1}}) == 7;
        int[][] s = slope(24, 2026L);
        steps = 0; long slow = quickestByTrying(s, 0, 0); long ss = steps;
        steps = 0; long fast = quickest(s); long fs = steps;
        assert slow == 677 && fast == 677 && ss == 16_777_215 && fs == 300;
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
| Least waiting through a grid | unique-paths | `UniquePaths.leastWaiting` |
| The scree slope | new | `TriangleMinimumPath.slope` |
| First try: every way down | new | `TriangleMinimumPath.quickestByTrying` |
| Up from the base in one row | new | `TriangleMinimumPath.quickest` |


## What it costs

One addition and one comparison per ledge, so time in step with the number of ledges, and one row of boxes as long as the bottom row.


## Where it came from

Working a number triangle from the base upward is a textbook example of dynamic programming, set as problem 18 of Project Euler [label: documented] [src: Project Euler, problem 18, Maximum path sum I, 2002].


## Unlocked

- LC 120 Triangle · anchor


## The hook

The library shelf was in order this morning, but 200 returned books went back a few places from where they belong. The shelver re-sorts by picking the smallest book left, again and again, which takes the same long time however tidy the shelf is. Is there a sort that notices when a shelf is nearly in order?
