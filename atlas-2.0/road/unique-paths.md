---
stop: unique-paths
title: Unique paths
class: UniquePaths
builds_on: fibonacci-with-memo grid-of-boxes tabulation
ideas: I-A0421 I-A0423 I-A0429
borrows:
status: draft
date: 2026-12-15
---

## The scene

The warehouse floor is a grid of aisles, ten crossings by ten. The loading dock is at the top-left crossing and the dispatch bay at the bottom-right, and the forklift rules are strict: a forklift carrying a load may only drive forward along an aisle or turn right into a cross aisle, so every trip from the dock to dispatch moves down or right, never back. The safety officer wants to put a camera on every distinct route, or at least know how many there are before she orders cameras. Then the drivers want something more useful: each crossing has an average wait in seconds, from the traffic there, and they want the route with the least waiting.

Down the far wall, the pickers have the same question standing up. The rack is a grid of bays, shelf above shelf, and a picker working down from the top shelf to the bottom one moves down a shelf each time, into the bay below or one bay to either side. Each bay has a time to pick. Which way down is quickest?

## In hand

From Fibonacci with memo you have the climbing rule, the ways to reach step n are the ways to reach step n − 1 plus the ways to reach step n − 2, and the cure for asking it by plain recursion: remember each answer in a box the first time. From Tabulation you have the same cure turned round: fill the boxes from the smallest question upward, so every answer you need is already there when you need it. From Grid of boxes you have a grid as rows of boxes, crossing (r, c) found by two numbers. From Running best you have the smaller-of-two choice. This chapter calls `FibonacciWithMemo.ways` once, to show the stairs are the same question on a narrower floor.

## First try

Ask it the way you would say it. A route to crossing (r, c) arrives either from the crossing above or from the crossing to the left, the last move being down or right. So the routes to (r, c) are the routes to (r − 1, c) plus the routes to (r, c − 1), and a crossing on the top row or the left edge has exactly one route, straight along the edge. Write that as a recursive method. It answers the ten-by-ten floor correctly: 48,620 routes.

## The wall

It answers it slowly, for the reason Fibonacci with memo already showed you: the same small questions are asked again and again. The ten-by-ten floor takes 97,239 calls, because every route ends up being counted one call at a time, and twice as many calls as routes are made. A floor sixteen by sixteen has 155,117,520 routes and would take 310,235,039 calls; twenty by twenty has 35,345,263,800 routes, and the calls would run for hours.

The cheapest route is worse. Recursion that tries every route and keeps the best has to try all 48,620 routes on the small floor, each eighteen moves long.

## The turn

Notice that the rule is the stair rule, laid on a grid. On the stairs, step n was reached from the step one below or the step two below. Here, crossing (r, c) is reached from the crossing above or the one to the left. And the cure is the same: fill a table of answers in an order where both of a crossing's sources are always filled first. Row by row, left to right, does exactly that, because the crossing above is in the row already done and the crossing to the left was filled one moment ago. Every box is one addition, and the whole ten-by-ten floor is 100 boxes.

The cheapest route needs only one change. Each crossing's box now holds the least waiting on any route to it: its own wait plus the smaller of the box above and the box to the left. That is the running best's smaller-of-two, applied at every box. The rack is the same again, read downwards: each bay's box is its own picking time plus the smallest of the up to three boxes above it it could have come from, and the answer is the smallest box in the bottom row.

What is new is only where the boxes are and which earlier boxes feed each one. Tabulation already told you to fill from small to large; the grid tells you that "small" means "above and to the left".

## The tool

```java
public class UniquePaths {
    public static long calls;                          // recursive calls or boxes filled, so we can count the work

    // The first try: routes to (r, c) = routes to the crossing above + routes to the crossing on the left.
    public static long routesByAsking(int r, int c) {
        calls++;
        if (r == 0 || c == 0) return 1;                // along the top row or the left edge there is only one route
        return routesByAsking(r - 1, c) + routesByAsking(r, c - 1);
    }

    // The turn: fill the table row by row, left to right; both sources of a box are always ready.
    public static long routes(int rows, int cols) {
        long[][] box = new long[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                calls++;
                box[r][c] = (r == 0 || c == 0) ? 1 : box[r - 1][c] + box[r][c - 1];
            }
        }
        return box[rows - 1][cols - 1];
    }

    // One aisle on its own, where a forklift may move one or two crossings ahead, is the stair problem:
    // the n-th crossing is reached from one behind or from two behind.
    public static long stairsAlongOneAisle(int n) {
        return FibonacciWithMemo.ways(n);
    }

    // Minimum Path Sum: each box holds its own wait plus the cheaper of the box above and the box to the left.
    public static int leastWaiting(int[][] wait) {
        int h = wait.length, w = wait[0].length;
        int[][] box = new int[h][w];
        for (int r = 0; r < h; r++) {
            for (int c = 0; c < w; c++) {
                calls++;
                if (r == 0 && c == 0) box[r][c] = wait[0][0];
                else if (r == 0) box[r][c] = wait[r][c] + box[r][c - 1];
                else if (c == 0) box[r][c] = wait[r][c] + box[r - 1][c];
                else box[r][c] = wait[r][c] + Math.min(box[r - 1][c], box[r][c - 1]);
            }
        }
        return box[h - 1][w - 1];
    }

    // Falling path: from the top shelf to the bottom, each step down to the same bay or a neighbouring one.
    public static int quickestWayDown(int[][] pick) {
        int h = pick.length, w = pick[0].length;
        int[] above = pick[0].clone();
        for (int r = 1; r < h; r++) {
            int[] here = new int[w];
            for (int c = 0; c < w; c++) {
                calls++;
                int best = above[c];
                if (c > 0) best = Math.min(best, above[c - 1]);
                if (c + 1 < w) best = Math.min(best, above[c + 1]);
                here[c] = pick[r][c] + best;
            }
            above = here;
        }
        int least = above[0];
        for (int v : above) least = Math.min(least, v);
        return least;
    }

    // Maximum Number of Moves in a Grid: start in any box of the first column, move right to the box ahead
    // or diagonally ahead, only onto a bigger value. Column by column, mark which boxes can be reached.
    public static int mostMoves(int[][] g) {
        int h = g.length, w = g[0].length;
        boolean[] reach = new boolean[h];
        for (int r = 0; r < h; r++) reach[r] = true;
        for (int c = 1; c < w; c++) {
            boolean[] next = new boolean[h];
            boolean any = false;
            for (int r = 0; r < h; r++) {
                for (int dr = -1; dr <= 1; dr++) {
                    int from = r + dr;
                    if (from >= 0 && from < h && reach[from] && g[from][c - 1] < g[r][c]) next[r] = true;
                }
                any |= next[r];
            }
            if (!any) return c - 1;
            reach = next;
        }
        return w - 1;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        calls = 0;
        assert routesByAsking(9, 9) == 48_620 && calls == 97_239;
        calls = 0;
        assert routes(10, 10) == 48_620 && calls == 100;
        assert routes(16, 16) == 155_117_520L && 2 * 155_117_520L - 1 == 310_235_039L;
        assert routes(20, 20) == 35_345_263_800L;
        assert routes(3, 7) == 28 && routes(3, 2) == 3 && routes(1, 1) == 1;
        assert stairsAlongOneAisle(5) == 8;
        assert leastWaiting(new int[][]{{1, 3, 1}, {1, 5, 1}, {4, 2, 1}}) == 7;
        assert leastWaiting(new int[][]{{1, 2, 3}, {4, 5, 6}}) == 12;
        assert quickestWayDown(new int[][]{{2, 1, 3}, {6, 5, 4}, {7, 8, 9}}) == 13;
        assert quickestWayDown(new int[][]{{-19, 57}, {-40, -5}}) == -59;
        assert mostMoves(new int[][]{{2, 4, 3, 5}, {5, 4, 9, 3}, {3, 4, 2, 11}, {10, 9, 13, 15}}) == 3;
        assert mostMoves(new int[][]{{3, 2, 4}, {2, 1, 9}, {1, 1, 7}}) == 0;
    }

    public static void main(String[] args) {
        calls = 0;
        long a = routesByAsking(9, 9);
        System.out.println("ten by ten by asking: " + a + " routes, " + calls + " calls");
        calls = 0;
        long b = routes(10, 10);
        System.out.println("ten by ten by filling: " + b + " routes, " + calls + " boxes");
        System.out.println("sixteen by sixteen: " + routes(16, 16) + "; twenty by twenty: " + routes(20, 20));
        System.out.println("least waiting on the small floor: " + leastWaiting(new int[][]{{1, 3, 1}, {1, 5, 1}, {4, 2, 1}}));
        selfCheck();
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: above plus left, by recursion | new | `UniquePaths.routesByAsking` |
| Fill the boxes row by row, left to right | new | `UniquePaths.routes` |
| The stair rule, one aisle wide | fibonacci-with-memo | `FibonacciWithMemo.ways` |
| Own wait plus the cheaper of above and left | new | `UniquePaths.leastWaiting` |
| Own time plus the cheapest of the three bays above | new | `UniquePaths.quickestWayDown` |
| Which boxes of each column can be reached, column by column | new | `UniquePaths.mostMoves` |

## What it costs

One box per crossing, each filled with one addition or one comparison: 100 boxes for the ten-by-ten floor against 97,239 calls by asking, and 400 boxes for twenty by twenty, where asking would make over seventy billion calls. Memory is the table, one box per crossing; the rack only ever needs the row above, so it keeps two rows. The counts grow fast, 35,345,263,800 on the twenty-by-twenty floor, which is why the table holds `long`s.

## Where it came from

The number of right-and-down routes across a grid is a binomial coefficient, the number of ways to choose which of the moves go down, and the additive rule that fills the table is the rule of Pascal's triangle [label: documented] [src: B. Pascal, Traité du triangle arithmétique, 1665].

Filling a table of best costs stage by stage is dynamic programming as Bellman described it [label: documented] [src: R. Bellman, Dynamic Programming, Princeton University Press, 1957]. Who first applied it to cheapest paths on a grid is not recorded [label: unknown].

## Unlocked

- LC 62 Unique Paths · anchor
- LC 64 Minimum Path Sum · anchor
- LC 2684 Maximum Number of Moves in a Grid · structure
- LC 3363 Find the Maximum Number of Fruits Collected · structure
- LC 2510 Check if There is a Path With Equal Number of 0's And 1's · structure
- LC 3988 Create Grid With Exactly K Paths I · structure
- LC 2304 Minimum Path Cost in a Grid · constraint
- LC 2435 Paths in Matrix Whose Sum Is Divisible by K · constraint
- LC 3418 Maximum Amount of Money Robot Can Earn · constraint
- LC 3603 Minimum Cost Path with Alternating Directions II · constraint
- LC 3665 Twisted Mirror Path Count · constraint
- LC 3742 Maximum Path Score in a Grid · constraint
- LC 3882 Minimum XOR Path in a Grid · constraint
- LC 3990 Create Grid With Exactly K Paths II · constraint
- LC 1594 Maximum Non Negative Product in a Matrix · combo
- LC 1937 Maximum Number of Points with Cost · combo
- LC 3393 Count Paths With the Given XOR Value · combo
- LC 3651 Minimum Cost Path with Teleportations · combo
- LC 1301 Number of Paths with Max Score · combo

## The hook

The route counts grew so fast they needed long numbers, and they are built from multiplications in disguise. The accountant has a smaller question about a big product. Head office multiplies the order sizes of a whole year together for a statistic nobody understands, and asks only how many zeros the answer ends in. The product itself has thousands of digits. Do you need it to count its trailing zeros, or is everything decided by the 2s and 5s hiding inside the factors?
