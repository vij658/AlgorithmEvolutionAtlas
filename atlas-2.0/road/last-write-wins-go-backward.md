---
stop: last-write-wins-go-backward
title: Last write wins, go backward
class: LastWriteWinsGoBackward
builds_on: carry direct-address-table
ideas: I-W0038
borrows:
status: draft
date: 2026-12-15
---

## The scene

The volunteers' rota for next year is a grid of 1,000 volunteers by 365 days, each box holding the hours that volunteer works that day, all zero to begin with. The office's system logged a million changes in the order they were made. Each change sets a whole volunteer's row, or a whole day's column, to a number of hours from 0 to 12, and a later change overwrites an earlier one where they cross. The office wants the total hours on the final rota, to budget lunches. Separately, 20,000 volunteers sent in 300,000 forms naming their preferred day, and only each volunteer's latest form counts.


## In hand

From Direct-address table we have a row of boxes indexed by the thing itself: box r for row r, box c for column c, box v for volunteer v, so marking or checking one costs a single step. A walk over a row of entries can go in either direction, and the log is just such a row.


## First try

Replay the log. Make the grid, and for each change in order, write its value into every box of its row or column. When the log is done, add up the grid.


## The wall

It gives 2,177,654 hours, but a row change writes 365 boxes and a column change 1,000, so the million changes write 682,745,745 boxes. Almost all of those writes are overwritten later. The first try spends its time on values that do not survive, and the log is long precisely because people kept changing their minds.


## The turn

Read the log from the last change to the first. The last change to touch a row is final for that row, except where a later column change crossed it. Reading backwards, the first change we meet for each row or column is its final one, and the later changes have already been met.

So keep a claimed mark for each row and each column. A change to a row already claimed is ignored: a later change replaced it. A change to an unclaimed row claims it and fills only the boxes whose columns are still unclaimed, so it adds its hours times the number of unclaimed columns. Columns work the same way with rows. Once every row and every column is claimed, nothing earlier in the log can matter, so stop.

The total is the same 2,177,654 hours, after reading only the last 13,644 changes. On a two-by-two grid with the changes *row 0 to 4*, *column 1 to 2*, *row 1 to 3*, *row 0 to 1*, reading back gives row 0 at 1 and row 1 at 3 for both boxes, 8 hours, and the earlier changes are covered.

The preferred days work the same way, one box at a time. Walk the 300,000 forms from the end with a claimed mark per volunteer; the first form met for each volunteer is their latest. All 20,000 are claimed after reading 201,206 forms from the end, and 2,865 volunteers end up preferring Tuesday.


## The tool

```java
public class LastWriteWinsGoBackward {

    public static long steps;                            // boxes written, or changes read

    // A change sets a whole row (kind 0) or a whole column (kind 1) to a value.
    // The first try: replay every change in order on the grid itself.
    public static long totalByReplaying(int rows, int cols, int[][] changes) {
        int[][] grid = new int[rows][cols];
        for (int[] c : changes) {
            if (c[0] == 0) {
                for (int j = 0; j < cols; j++) { grid[c[1]][j] = c[2]; steps++; }
            } else {
                for (int i = 0; i < rows; i++) { grid[i][c[1]] = c[2]; steps++; }
            }
        }
        long total = 0;
        for (int[] row : grid) for (int v : row) total += v;
        return total;
    }

    // The turn: read the log from the last change to the first. A row already set by a later
    // change is claimed and the earlier change is ignored; otherwise the change fills only the
    // boxes no later column change has claimed. Stop once every row and column is claimed.
    public static long totalBackward(int rows, int cols, int[][] changes) {
        boolean[] rowTaken = new boolean[rows], colTaken = new boolean[cols];
        int rowsTaken = 0, colsTaken = 0;
        long total = 0;
        for (int k = changes.length - 1; k >= 0 && (rowsTaken < rows || colsTaken < cols); k--) {
            steps++;
            int[] c = changes[k];
            if (c[0] == 0) {
                if (rowTaken[c[1]]) continue;
                rowTaken[c[1]] = true;
                rowsTaken++;
                total += (long) c[2] * (cols - colsTaken);
            } else {
                if (colTaken[c[1]]) continue;
                colTaken[c[1]] = true;
                colsTaken++;
                total += (long) c[2] * (rows - rowsTaken);
            }
        }
        return total;
    }

    // One box at a time: the last value written to each box, read from the end,
    // with a claimed mark per box and an early stop once every box is claimed.
    public static int[] lastValues(int boxes, int[][] writes, int[] readCount) {
        int[] value = new int[boxes];
        boolean[] claimed = new boolean[boxes];
        int left = boxes;
        for (int k = writes.length - 1; k >= 0 && left > 0; k--) {
            readCount[0]++;
            if (claimed[writes[k][0]]) continue;
            claimed[writes[k][0]] = true;
            value[writes[k][0]] = writes[k][1];
            left--;
        }
        return value;
    }

    // ---- the checks (not part of the tool)

    static long seed = 2718_2026L;

    static int next(int bound) {
        seed = seed * 6364136223846793005L + 1442695040888963407L;
        return (int) ((seed >>> 33) % bound);
    }

    public static void selfCheck() {
        int rows = 1_000, cols = 365, n = 1_000_000;
        int[][] log = new int[n][];
        for (int k = 0; k < n; k++) {
            int kind = next(2);
            log[k] = new int[]{kind, next(kind == 0 ? rows : cols), next(13)};
        }
        steps = 0;
        long replay = totalByReplaying(rows, cols, log);
        long replaySteps = steps;
        steps = 0;
        long back = totalBackward(rows, cols, log);
        long backSteps = steps;

        int[][] small = {{0, 0, 4}, {1, 1, 2}, {0, 1, 3}, {0, 0, 1}};          // a 2 by 2 grid
        long tiny = totalBackward(2, 2, small);

        int[][] writes = new int[300_000][];
        for (int k = 0; k < writes.length; k++) writes[k] = new int[]{next(20_000), next(7)};
        int[] reads = {0};
        int[] last = lastValues(20_000, writes, reads);
        int tuesdays = 0;
        for (int v : last) if (v == 1) tuesdays++;

        assert replay == 2_177_654 && back == replay;
        assert replaySteps == 682_745_745L && backSteps == 13_644;
        assert tiny == 8;                                            // rows 1, 1 and 3, 3
        assert reads[0] == 201_206 && tuesdays == 2_865;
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
| The first try: replay every change | new | `LastWriteWinsGoBackward.totalByReplaying` |
| Backwards, claimed rows and columns, early stop | new | `LastWriteWinsGoBackward.totalBackward` |
| Backwards, one box at a time | new | `LastWriteWinsGoBackward.lastValues` |


## What it costs

Reading backwards costs one step per change read, and the walk may stop early once everything is claimed; the claimed marks cost one box per row, column or item. Replaying costs the size of each change, every time, whether it survives or not.


## Where it came from

Processing overwrites in reverse so that the latest write wins and older ones are skipped is a common technique in programming contests and in log-structured storage, where the newest record for a key is the one that counts. It has no known first author. [label: folklore]


## Unlocked

- LC 2718 Sum of Matrix After Queries · anchor
- LC 3237 Alt and Tab Simulation · structure


## The hook

The year ends with two sorted lists of gifts, one from the north with a million entries and one from the south with 600,000, each from smallest to largest. The auditor wants the median gift of the whole charity. Merging the two lists would mean walking 800,000 entries to reach the middle. The lists are already sorted: can halving find the middle of the two together without merging them?
