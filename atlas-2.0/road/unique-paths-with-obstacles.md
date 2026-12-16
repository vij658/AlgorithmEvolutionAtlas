---
stop: unique-paths-with-obstacles
title: Unique paths with obstacles
class: UniquePathsWithObstacles
builds_on: unique-paths
ideas: I-A0422
borrows:
status: draft
date: 2026-12-16
---

## The scene

The warehouse floor is a grid of 30 by 30 crossings, and the forklift drives from the north-west corner to the south-east corner, always moving east or south along the aisles. Pallets now block 105 of the 900 crossings, and a forklift cannot pass a blocked crossing. The planner wants the number of routes that avoid every pallet, because the safety rule says the busiest route must not carry more than a set share of the traffic, and the share depends on how many routes there are.


## In hand

From stop 87 (unique paths) the table of routes filled row by row, where the routes to a crossing are the routes to the crossing above plus the routes to the crossing on the left.


## First try

Count all routes as if the floor were clear, then, for each pallet, take away the routes that pass through it: the routes from the start to the pallet times the routes from the pallet to the goal.


## The wall

A route that passes two pallets is taken away twice, and one through three pallets three times. With 105 pallets the first try ends at minus 186,207,958,096,716,195 routes, which cannot be right. Fixing the double counting means adding back pairs, taking away triples, and so on, far too many sums to finish.


## The turn

Never count a route through a pallet in the first place. Fill the same table, row by row, but a blocked crossing holds 0. A crossing next to a pallet then receives nothing from that side, so every number in the table counts only routes that avoid pallets so far. The corner holds the answer, 2,090,802,391,714 routes, after 900 boxes filled.


## The tool

```java
public class UniquePathsWithObstacles {
    public static long calls;                            // boxes filled, so we can count the work

    // The warehouse floor: rows by cols crossings, about one in eight blocked by a pallet; the start and the
    // goal are always open.
    public static boolean[][] floor(int rows, int cols, long seed) {
        boolean[][] blocked = new boolean[rows][cols];
        long x = seed;
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++) {
                x = x * 6364136223846793005L + 1442695040888963407L;
                blocked[r][c] = (x >>> 33) % 8 == 0;
            }
        blocked[0][0] = false;
        blocked[rows - 1][cols - 1] = false;
        return blocked;
    }

    // The first try: count all routes as if the floor were clear, then take away, for each pallet, the routes
    // that pass through it: routes to the pallet times routes from it to the goal.
    public static long routesBySubtracting(boolean[][] blocked) {
        int rows = blocked.length, cols = blocked[0].length;
        long all = UniquePaths.routes(rows, cols);
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++)
                if (blocked[r][c]) all -= UniquePaths.routes(r + 1, c + 1) * UniquePaths.routes(rows - r, cols - c);
        return all;
    }

    // The turn: the same table, filled row by row, but a blocked crossing holds 0. Routes through a pallet
    // are never counted, so nothing needs taking away.
    public static long routes(boolean[][] blocked) {
        int rows = blocked.length, cols = blocked[0].length;
        long[][] box = new long[rows][cols];
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++) {
                calls++;
                if (blocked[r][c]) box[r][c] = 0;
                else if (r == 0 && c == 0) box[r][c] = 1;
                else box[r][c] = (r > 0 ? box[r - 1][c] : 0) + (c > 0 ? box[r][c - 1] : 0);
            }
        return box[rows - 1][cols - 1];
    }

    // The grid as LC gives it: 1 for a blocked cell.
    public static long routes(int[][] grid) {
        boolean[][] b = new boolean[grid.length][grid[0].length];
        for (int r = 0; r < grid.length; r++) for (int c = 0; c < grid[0].length; c++) b[r][c] = grid[r][c] == 1;
        return routes(b);
    }

    // ---- the checks (not part of the tool)
    private static long byWalking(boolean[][] b, int r, int c) {
        if (r >= b.length || c >= b[0].length || b[r][c]) return 0;
        if (r == b.length - 1 && c == b[0].length - 1) return 1;
        return byWalking(b, r + 1, c) + byWalking(b, r, c + 1);
    }

    public static void selfCheck() {
        // LC 63.
        assert routes(new int[][] {{0, 0, 0}, {0, 1, 0}, {0, 0, 0}}) == 2;
        assert routes(new int[][] {{0, 1}, {0, 0}}) == 1;
        assert routes(new int[][] {{1, 0}}) == 0 && routes(new int[][] {{0}}) == 1;
        assert routesBySubtracting(new boolean[][] {{false, false, false}, {false, true, false}, {false, false, false}}) == 2;
        for (long seed = 1; seed <= 30; seed++) {
            boolean[][] f = floor(9, 10, seed);
            assert routes(f) == byWalking(f, 0, 0);
        }
        boolean[][] hall = floor(30, 30, 2026L);
        int pallets = 0;
        for (boolean[] row : hall) for (boolean p : row) if (p) pallets++;
        long wrong = routesBySubtracting(hall);
        calls = 0; long right = routes(hall); long filled = calls;
        assert pallets == 105 && UniquePaths.routes(30, 30) == 30_067_266_499_541_040L;
        assert wrong == -186_207_958_096_716_195L && right == 2_090_802_391_714L && filled == 900;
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
| Routes on a clear floor | unique-paths | `UniquePaths.routes` |
| The warehouse floor | new | `UniquePathsWithObstacles.floor` |
| First try: take away routes through pallets | new | `UniquePathsWithObstacles.routesBySubtracting` |
| The table with blocked crossings at 0 | new | `UniquePathsWithObstacles.routes` |


## What it costs

One box per crossing, each filled with one addition, so time in step with the size of the floor, and one row of boxes is enough if only the corner is wanted.


## Where it came from

Filling a grid table with zero at blocked cells is the standard dynamic programming count of lattice paths with obstacles [label: folklore].


## Unlocked

- LC 63 Unique Paths II · anchor


## The hook

The archive shelf holds a million boxes, sorted by date, but the shelf was rebuilt starting from the middle, so it rises, drops once, and rises again. Many boxes share a date. The clerk's halving search from the last ring of donors asks whether a box is at most the last one. With equal dates on both sides of the drop, can that question still be trusted?
