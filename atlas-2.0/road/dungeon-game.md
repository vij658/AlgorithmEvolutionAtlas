---
stop: dungeon-game
title: Dungeon game
class: DungeonGame
builds_on: unique-paths
ideas: I-A0425
borrows:
status: draft
date: 2026-12-16
---

## The scene

A board game has a dungeon of 200 by 200 rooms. A knight enters at the top left room and must reach the princess in the bottom right room, moving only right or down. Each room changes the knight's health by a number between minus 31 and plus 29: traps take health and potions give it back. If health ever falls to zero or below, the game is lost. The game's designer wants to print, for each new dungeon, the least starting health that still gets the knight through.


## In hand

From stop 87 (unique paths) the table over a grid where each crossing is reached only from the one above or the one to the left, filled one box at a time from boxes already done.


## First try

Plan forward, as in stop 87: fill a table of the largest total change of health on any route to each room, follow the route with the largest total at the exit, and start with just enough health to survive that route's lowest point.


## The wall

On this dungeon the forward plan says 41, but a knight starting with 1 already gets through. The route with the best total dips deep early and recovers late, while another route never dips at all. On small dungeons the forward plan is wrong 46 times in 2,000.


## The turn

What a room needs depends on the rooms after it, not before. So fill the table backwards from the princess. On entering a room the knight needs the smaller of the needs of the two rooms it can go to next, less what this room gives, and never less than 1. The top left box is the answer, here 1, after 40,000 boxes.


## The tool

```java
public class DungeonGame {
    public static long work;                             // boxes filled

    // The first try: plan forward. Fill a table of the largest total health change on any route to each room,
    // follow the route with the largest total at the exit, and start with just enough health for its worst dip.
    public static int needAlongBestTotal(int[][] g) {
        int h = g.length, w = g[0].length;
        long[][] best = new long[h][w];
        for (int r = 0; r < h; r++)
            for (int c = 0; c < w; c++) {
                work++;
                long from = r == 0 && c == 0 ? 0
                        : r == 0 ? best[r][c - 1]
                        : c == 0 ? best[r - 1][c]
                        : Math.max(best[r - 1][c], best[r][c - 1]);
                best[r][c] = from + g[r][c];
            }
        // walk the chosen route back from the exit, then read it forward for its lowest point
        int[] rs = new int[h + w - 1], cs = new int[h + w - 1];
        int r = h - 1, c = w - 1;
        for (int k = h + w - 2; k >= 0; k--) {
            rs[k] = r; cs[k] = c;
            if (r == 0) c--;
            else if (c == 0) r--;
            else if (best[r - 1][c] >= best[r][c - 1]) r--;
            else c--;
        }
        long sum = 0, low = 0;
        for (int k = 0; k < h + w - 1; k++) { sum += g[rs[k]][cs[k]]; low = Math.min(low, sum); }
        return (int) (1 - low);
    }

    // The turn: what a room needs depends on what comes after it, not before. So fill the table from the
    // exit backwards: the health needed on entering a room is the smaller need of the two rooms it can go
    // to, less what this room gives, and never below 1.
    public static int calculateMinimumHP(int[][] g) {
        int h = g.length, w = g[0].length;
        long[][] need = new long[h][w];
        for (int r = h - 1; r >= 0; r--)
            for (int c = w - 1; c >= 0; c--) {
                work++;
                long after = r == h - 1 && c == w - 1 ? 1
                        : r == h - 1 ? need[r][c + 1]
                        : c == w - 1 ? need[r + 1][c]
                        : Math.min(need[r + 1][c], need[r][c + 1]);
                need[r][c] = Math.max(1, after - g[r][c]);
            }
        return (int) need[0][0];
    }

    // ---- the checks (not part of the tool)
    // Can a knight starting with health s get through? The most health left on entering each room, forward.
    static boolean survives(int[][] g, long s) {
        int h = g.length, w = g[0].length;
        long[][] left = new long[h][w];
        for (int r = 0; r < h; r++)
            for (int c = 0; c < w; c++) {
                long in = r == 0 && c == 0 ? s
                        : Math.max(r > 0 ? left[r - 1][c] : 0, c > 0 ? left[r][c - 1] : 0);
                left[r][c] = in <= 0 ? 0 : in + g[r][c];
            }
        return left[h - 1][w - 1] > 0;
    }

    static int needByTryingRoutes(int[][] g, int r, int c, long sum, long low) {
        sum += g[r][c]; low = Math.min(low, sum);
        if (r == g.length - 1 && c == g[0].length - 1) return (int) (1 - low);
        int best = Integer.MAX_VALUE;
        if (r + 1 < g.length) best = Math.min(best, needByTryingRoutes(g, r + 1, c, sum, low));
        if (c + 1 < g[0].length) best = Math.min(best, needByTryingRoutes(g, r, c + 1, sum, low));
        return best;
    }

    public static void selfCheck() {
        // LC 174: the knight needs 7; a single room of 0 needs 1.
        int[][] a = {{-2, -3, 3}, {-5, -10, 1}, {10, 30, -5}};
        assert calculateMinimumHP(a) == 7 && calculateMinimumHP(new int[][]{{0}}) == 1;
        assert calculateMinimumHP(new int[][]{{100}}) == 1 && calculateMinimumHP(new int[][]{{-5}}) == 6;
        // Small dungeons: the backward table against every route, and the forward plan sometimes wrong.
        long seed = 3;
        int wrong = 0;
        for (int t = 0; t < 2000; t++) {
            int h = 1 + t % 5, w = 1 + (t / 5) % 5;
            int[][] g = new int[h][w];
            for (int r = 0; r < h; r++)
                for (int c = 0; c < w; c++) {
                    seed = seed * 0x5851F42D4C957F2DL + 1442695040888963407L;
                    g[r][c] = (int) ((seed >>> 33) % 41) - 25;
                }
            int truth = needByTryingRoutes(g, 0, 0, 0, 0);
            assert calculateMinimumHP(g) == truth && needAlongBestTotal(g) >= truth;
            if (needAlongBestTotal(g) != truth) wrong++;
        }
        // The scene: 200 by 200 rooms.
        int n = 200;
        int[][] big = new int[n][n];
        seed = 208;
        for (int r = 0; r < n; r++)
            for (int c = 0; c < n; c++) {
                seed = seed * 0x5851F42D4C957F2DL + 1442695040888963407L;
                big[r][c] = (int) ((seed >>> 33) % 61) - 31;
            }
        work = 0; int plan = needAlongBestTotal(big); long planWork = work;
        work = 0; int need = calculateMinimumHP(big); long needWork = work;
        assert survives(big, need) && !survives(big, need - 1) && survives(big, plan);
        assert wrong == 46 && plan == 41 && need == 1 && planWork == 40_000 && needWork == 40_000;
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
| First try: the route with the best total | new | `DungeonGame.needAlongBestTotal` |
| Need filled backwards from the exit | new | `DungeonGame.calculateMinimumHP` |


## What it costs

One box per room, each from at most two others, so time in step with the number of rooms; the table could be cut to one row.


## Where it came from

Filling the table backwards from the goal, because each room's need depends only on what follows, is a standard dynamic programming move for this puzzle [label: folklore].


## Unlocked

- LC 174 Dungeon Game · anchor


## The hook

A street of 1,000 houses is to be painted, each with one of 50 colours, and no two neighbouring houses may share a colour. Each house quotes its own price for each colour. Checking every colour of a house against every colour of the house before is 2,500 checks a house. Is there a shorter way to find the best earlier colour?
