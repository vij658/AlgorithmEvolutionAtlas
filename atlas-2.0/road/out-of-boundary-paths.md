---
stop: out-of-boundary-paths
title: Out of boundary paths
class: OutOfBoundaryPaths
builds_on: unique-paths
ideas: I-A0431 I-A0432
borrows:
status: draft
date: 2026-12-16
---

## The scene

The science museum's new exhibit is a toy robot on a table painted as a chessboard, eight squares by eight. The robot hops like a chess knight, choosing each of its eight possible hops at random, and a hop off the edge drops it into a soft net. The museum wants to print on the sign the chance that the robot, starting from a middle square, is still on the table after nine hops. The sign maker needs the figure by Friday.


## In hand

From stop 87 (unique paths) the grid filled one box at a time, where each box is built from boxes already filled, and only the box's place matters, not the route that reached it.


## First try

Follow every run of hops. From the starting square, try each of the eight hops with chance one in eight, and from each landing square each of the eight again, adding up the chance of every run that never leaves the table.


## The wall

Nine hops make up to eight to the ninth runs; with the runs that fall off cut short, 24,483,401 hops are followed. Every extra hop multiplies the work by up to eight, though there are only 64 squares to stand on.


## The turn

After some hops, all that matters for the future is where the robot stands, not how it got there. Keep a grid of chances, one per square. For each hop, pass every square's chance, an eighth at a time, to the squares one hop away; whatever falls off the edge is lost. Nine rounds over 64 squares take 1,824 passes, and the chance the robot is still on the table is about 11 in 100.


## The tool

```java
public class OutOfBoundaryPaths {
    public static long work;                             // hops followed or boxes filled
    static final int[] DR = {1, 2, 2, 1, -1, -2, -2, -1}, DC = {2, 1, -1, -2, -2, -1, 1, 2};

    // The first try: follow every run of hops, each of the eight hops chosen with chance one in eight,
    // and add up the chance of every run that never leaves the table.
    public static double stayByFollowing(int n, int hops, int r, int c) {
        work++;
        if (r < 0 || r >= n || c < 0 || c >= n) return 0;
        if (hops == 0) return 1;
        double total = 0;
        for (int m = 0; m < 8; m++) total += stayByFollowing(n, hops - 1, r + DR[m], c + DC[m]) / 8;
        return total;
    }

    // The turn: what matters after some hops is only where the robot stands, not how it got there. Keep a
    // grid of chances, one square each, and pass every square's chance an eighth at a time to the squares one
    // hop away, once per hop. Whatever falls off the edge is lost.
    public static double stay(int n, int hops, int r, int c) {
        double[][] chance = new double[n][n];
        chance[r][c] = 1;
        for (int h = 0; h < hops; h++) {
            double[][] next = new double[n][n];
            for (int i = 0; i < n; i++)
                for (int j = 0; j < n; j++) {
                    if (chance[i][j] == 0) continue;
                    for (int m = 0; m < 8; m++) {
                        work++;
                        int a = i + DR[m], b = j + DC[m];
                        if (a >= 0 && a < n && b >= 0 && b < n) next[a][b] += chance[i][j] / 8;
                    }
                }
            chance = next;
        }
        double total = 0;
        for (double[] row : chance) for (double p : row) total += p;
        return total;
    }

    // The same table, counting instead of weighing: the number of ways a ball that rolls one square up, down,
    // left or right per move leaves an m by n grid within the moves allowed, modulo 1,000,000,007.
    public static int waysOut(int m, int n, int moves, int r, int c) {
        final int mod = 1_000_000_007;
        long[][] ways = new long[m][n];
        ways[r][c] = 1;
        long out = 0;
        int[] dr = {1, -1, 0, 0}, dc = {0, 0, 1, -1};
        for (int k = 0; k < moves; k++) {
            long[][] next = new long[m][n];
            for (int i = 0; i < m; i++)
                for (int j = 0; j < n; j++) {
                    if (ways[i][j] == 0) continue;
                    for (int d = 0; d < 4; d++) {
                        int a = i + dr[d], b = j + dc[d];
                        if (a < 0 || a >= m || b < 0 || b >= n) out = (out + ways[i][j]) % mod;
                        else next[a][b] = (next[a][b] + ways[i][j]) % mod;
                    }
                }
            ways = next;
        }
        return (int) out;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 688: n = 3, 2 hops from (0,0) gives 0.0625; n = 1, no hops gives 1.
        assert Math.abs(stay(3, 2, 0, 0) - 0.0625) < 1e-12 && stay(1, 0, 0, 0) == 1;
        // LC 576: a 2 by 2 grid, 2 moves, from (0,0) gives 6; a 1 by 3 grid, 3 moves, from (0,1) gives 12.
        assert waysOut(2, 2, 2, 0, 0) == 6 && waysOut(1, 3, 3, 0, 1) == 12;
        for (int n = 1; n <= 6; n++)
            for (int h = 0; h <= 4; h++) assert Math.abs(stay(n, h, 0, n / 2) - stayByFollowing(n, h, 0, n / 2)) < 1e-12;
        work = 0; double slow = stayByFollowing(8, 9, 3, 3); long followed = work;
        work = 0; double fast = stay(8, 9, 3, 3); long passed = work;
        assert Math.abs(slow - fast) < 1e-12;
        assert Math.abs(fast - 0.11404798924922943) < 1e-12 && followed == 24_483_401 && passed == 1_824;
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
| First try: follow every run | new | `OutOfBoundaryPaths.stayByFollowing` |
| Pass the chances one hop at a time | new | `OutOfBoundaryPaths.stay` |
| Count the ways a ball rolls off a grid | new | `OutOfBoundaryPaths.waysOut` |


## What it costs

Eight passes per square per hop, so time in step with the hops times the squares, and two grids of chances, the one now and the one after the next hop.


## Where it came from

Carrying a probability distribution forward one step at a time over a finite set of states is the method of Markov chains [label: documented] [src: Markov, Extension of the law of large numbers to dependent quantities, 1906].


## Unlocked

- LC 688 Knight Probability in Chessboard · anchor


## The hook

A trader may buy and sell one share as often as they like over 20,000 days, holding at most one at a time, but the broker charges a fee of 15 on every sale. Taking every small rise no longer pays. The long table that counts trades would fill 200 million boxes. Do the trades need counting at all?
