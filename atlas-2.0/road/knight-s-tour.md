---
stop: knight-s-tour
title: Knight's tour
class: KnightSTour
builds_on: backtracking index-arithmetic
ideas: I-A0585
borrows:
status: draft
date: 2026-12-16
---

## The scene

The night guard patrols a yard laid out as 8 rows of 8 parking lots and, to stay awake, moves only as a chess knight does: two lots one way and one lot across. The guard wants a route from the corner lot that visits every lot exactly once, written down so the next guard can follow it. The depot is also planning a long-term lot of 50 rows by 50, and the guard wonders whether a knight's route exists there and how to find it before dawn.


## In hand

From stop 67 (backtracking) placing one piece at a time, trying each choice in turn and stepping back from a dead end. From stop 16 (index arithmetic) a square of a grid written as one number, row times width plus column.


## First try

Backtrack with the eight knight moves always tried in the same fixed order: from the current lot take the first move that lands on an unvisited lot, go on from there, and step back to try the next move whenever no move is left before every lot is visited.


## The wall

The fixed order finds a route on 5 by 5 in 40 moves and on 6 by 6 in 5,421, but 7 by 7 takes 11,272,347 moves and 9 by 9 has no route after 50 million. The search keeps leaving a lot with few ways in behind, strands it, and only learns that many moves later.


## The turn

Count, for each lot the knight could jump to, how many unvisited lots can still be reached from there, its exits. Try the jump to the lot with the fewest exits first. Lots near the edges and corners have few ways in, and visiting them early, while their neighbours are still free, keeps them from being stranded. Keep the backtracking in case the rule ever leads to a dead end, but on these boards it almost never does: the 8 by 8 route takes 63 moves, one into each lot after the first, and the 50 by 50 lot takes 2,499.


## The tool

```java
public class KnightSTour {
    static final int[] DR = {-2, -1, 1, 2, 2, 1, -1, -2};
    static final int[] DC = {1, 2, 2, 1, -1, -2, -2, -1};
    static long tried;
    static long limit = Long.MAX_VALUE;

    // First try: backtracking, the moves always tried in the same fixed order.
    public static int[][] tourByTrying(int n, int r, int c) {
        int[][] step = new int[n][n];
        step[r][c] = 1;
        return extend(n, r, c, 1, step, false) ? step : null;
    }

    // The turn: try first the move into the square with the fewest onward exits,
    // still backtracking if that ever leads to a dead end.
    public static int[][] tour(int n, int r, int c) {
        int[][] step = new int[n][n];
        step[r][c] = 1;
        return extend(n, r, c, 1, step, true) ? step : null;
    }

    static boolean extend(int n, int r, int c, int k, int[][] step, boolean fewestFirst) {
        if (k == n * n) return true;
        if (tried >= limit) return false;
        int[] order = new int[8], key = new int[8];
        int count = 0;
        for (int m = 0; m < 8; m++) {
            int nr = r + DR[m], nc = c + DC[m];
            if (!free(n, nr, nc, step)) continue;
            order[count] = m;
            key[count] = fewestFirst ? exits(n, nr, nc, step) : 0;
            count++;
        }
        for (int i = 1; i < count; i++)
            for (int j = i; j > 0 && key[j] < key[j - 1]; j--) {
                int t = key[j]; key[j] = key[j - 1]; key[j - 1] = t;
                t = order[j]; order[j] = order[j - 1]; order[j - 1] = t;
            }
        for (int i = 0; i < count; i++) {
            int nr = r + DR[order[i]], nc = c + DC[order[i]];
            tried++;
            step[nr][nc] = k + 1;
            if (extend(n, nr, nc, k + 1, step, fewestFirst)) return true;
            step[nr][nc] = 0;
        }
        return false;
    }

    public static boolean free(int n, int r, int c, int[][] step) {
        return r >= 0 && c >= 0 && r < n && c < n && step[r][c] == 0;
    }

    public static int exits(int n, int r, int c, int[][] step) {
        int e = 0;
        for (int m = 0; m < 8; m++) if (free(n, r + DR[m], c + DC[m], step)) e++;
        return e;
    }

    // A tour as a row of squares numbered r * n + c, in the order they are visited.
    public static int[] route(int[][] step) {
        int n = step.length;
        int[] out = new int[n * n];
        for (int r = 0; r < n; r++) for (int c = 0; c < n; c++) out[step[r][c] - 1] = r * n + c;
        return out;
    }

    // ---- the checks (not part of the tool)
    static boolean valid(int[][] step) {
        int n = step.length;
        int[] at = route(step);
        for (int k = 1; k < n * n; k++) {
            int dr = Math.abs(at[k] / n - at[k - 1] / n), dc = Math.abs(at[k] % n - at[k - 1] % n);
            if (!((dr == 1 && dc == 2) || (dr == 2 && dc == 1))) return false;
        }
        return true;
    }

    public static void selfCheck() {
        limit = Long.MAX_VALUE;
        assert tourByTrying(3, 0, 0) == null && tourByTrying(4, 0, 0) == null;
        int[][] five = tourByTrying(5, 0, 0);
        assert five != null && valid(five);
        assert tourByTrying(1, 0, 0) != null;
        for (int n = 5; n <= 12; n++) {
            int[][] t = tour(n, 0, 0);
            assert t != null && valid(t);
        }
        int[][] mid = tour(8, 3, 4);
        assert mid != null && valid(mid);
    }

    public static void main(String[] args) {
        selfCheck();
        for (int n = 5; n <= 9; n++) {
            tried = 0;
            limit = 50_000_000;
            int[][] t = tourByTrying(n, 0, 0);
            System.out.printf("%d by %d, fixed order: %s after %,d moves%n", n, n, t != null ? "tour" : "no tour yet", tried);
        }
        limit = Long.MAX_VALUE;
        for (int n : new int[] {8, 50}) {
            tried = 0;
            int[][] t = tour(n, 0, 0);
            System.out.printf("%d by %d, fewest exits first: %s after %,d moves%n", n, n, t != null ? "tour" : "none", tried);
        }
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| First try: backtracking in a fixed order | new | `KnightSTour.tourByTrying` |
| Whether a lot is on the board and unvisited | new | `KnightSTour.free` |
| Counting a lot's exits | new | `KnightSTour.exits` |
| The tour: fewest exits first, with stepping back | new | `KnightSTour.tour` |
| The route as square numbers, row times width plus column | new | `KnightSTour.route` |


## What it costs

For each of the n squared lots, up to eight jumps each with an exit count of up to eight looks, so about 64 times n squared steps when no stepping back is needed.


## Where it came from

H. C. von Warnsdorff gave the rule of moving to the square with the fewest onward moves in 1823 [label: documented] [src: H. C. von Warnsdorf, Des Rosselsprunges einfachste und allgemeinste Losung, Schmalkalden, 1823].


## Unlocked

- LC 2664 The Knight’s Tour · anchor


## The hook

The canteen till holds a handful of coins, 1, 2, 5, 10, 20 and 50, a few of each, and the cook wants to be able to give any change from 1 up to 500 exactly. Some amounts cannot be made, and the bank will send any coins asked for. Trying every subset of coins to see which amounts appear grows quickly with the coins. In sorted order, the amounts made so far form a run from 0 up to some total. What does the next coin do to that run?
