---
stop: paint-house
title: Paint house
class: PaintHouse
builds_on: fibonacci-with-memo
ideas: I-A0435
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

Before the booth is packed away, the 30 stalls along the main path are to be repainted for next season, each in red, green or blue. No two stalls side by side may share a colour, so a visitor can tell where one stall ends and the next begins. Each stall has its own painter, and each painter quotes a different price for each colour, from 1 to 100 tokens. The steward wants the cheapest row that keeps the rule. The paint shop also sells 50 colours, and the big market down the road has 100,000 stalls.


## In hand

- **Fibonacci with memo** (`FibonacciWithMemo`): ask each question once, write its answer in a box, and read the box the next time.
- **State**: only what is left, and what the next choice depends on, decides what can still happen.
- **The running best**: walk a row once, keeping the best so far.


## First try

Choose a colour for the first stall, then for the second any colour other than the first's, and so on, keeping the cheapest finished row. It never builds a row that breaks the rule, so it tries 3 times 2 to the power of 29 rows rather than every colouring. On 16 stalls it finds 514 tokens after 196,606 calls.


## The wall

Each stall doubles the calls: 20 stalls took 3,145,726 calls, and the main path's 30 stalls would take 3,221,225,470. Yet the question at each step is small. Painting stalls 12 to 30 cheaply depends on nothing about stalls 1 to 10, only on the colour of stall 11. There are only 30 stalls times 3 colours of such questions, and the first try asks most of them hundreds of millions of times.


## The turn

Notice what the stall being painted needs from the stalls already done: only the colour of the one beside it. So walk the row once, and for each colour keep one number, the cheapest way to paint the stalls so far with the last one in that colour. The next stall in red costs its red price plus the cheaper of the green and blue numbers, and the same for the other two colours. Three numbers carry the whole past. With many colours there is one more saving: the cheapest other colour is always either the cheapest of all or, when that is the same colour, the second cheapest, so two numbers serve every colour.


## The tool

```java
import java.util.Arrays;

public class PaintHouse {
    public static long work;                            // calls made or boxes filled, to count the work
    static final int MOD = 1_000_000_007;

    // price[s][c]: the painter's price for stall s in colour c, from 1 to 100.
    public static int[][] prices(int n, int colours, long seed) {
        int[][] p = new int[n][colours];
        for (int s = 0; s < n; s++)
            for (int c = 0; c < colours; c++) {
                seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
                p[s][c] = 1 + (int) (seed % 100);
            }
        return p;
    }

    // First try: paint stall s in every colour that differs from the stall before, and go on.
    public static int byTryingAll(int[][] price, int s, int before) {
        work++;
        if (s == price.length) return 0;
        int best = Integer.MAX_VALUE;
        for (int c = 0; c < price[s].length; c++)
            if (c != before) best = Math.min(best, price[s][c] + byTryingAll(price, s + 1, c));
        return best;
    }

    // The same questions with a box each: the cheapest way to paint stalls s onward when stall s - 1 has colour `before`.
    public static int bestMemo(int[][] price, int s, int before, int[][] box) {
        work++;
        if (s == price.length) return 0;
        if (box[s][before + 1] >= 0) return box[s][before + 1];
        int best = Integer.MAX_VALUE;
        for (int c = 0; c < price[s].length; c++)
            if (c != before) best = Math.min(best, price[s][c] + bestMemo(price, s + 1, c, box));
        return box[s][before + 1] = best;
    }

    // The turn: walk the row once. For each colour keep the cheapest row so far that ends in it;
    // the next stall in colour c costs its price plus the cheapest of the other colours.
    public static int best(int[][] price) {
        int k = price[0].length;
        int[] end = price[0].clone();
        for (int s = 1; s < price.length; s++) {
            int[] next = new int[k];
            for (int c = 0; c < k; c++) {
                int cheapest = Integer.MAX_VALUE;
                for (int d = 0; d < k; d++) {
                    work++;
                    if (d != c) cheapest = Math.min(cheapest, end[d]);
                }
                next[c] = price[s][c] + cheapest;
            }
            end = next;
        }
        return Arrays.stream(end).min().getAsInt();
    }

    // With many colours: only the cheapest and second cheapest ends matter, so each stall costs k steps, not k times k.
    public static int bestManyColours(int[][] price) {
        int k = price[0].length;
        int[] end = price[0].clone();
        for (int s = 1; s < price.length; s++) {
            int first = -1, second = -1;
            for (int c = 0; c < k; c++) {
                work++;
                if (first < 0 || end[c] < end[first]) { second = first; first = c; }
                else if (second < 0 || end[c] < end[second]) second = c;
            }
            int[] next = new int[k];
            for (int c = 0; c < k; c++) next[c] = price[s][c] + (c == first ? end[second] : end[first]);
            end = next;
        }
        return Arrays.stream(end).min().getAsInt();
    }

    // Number of Ways to Paint N x 3 Grid: a row is either two colours (like red-green-red, 6 of them)
    // or three (like red-green-blue, 6 of them); each kind of row allows a fixed number of each kind below it.
    public static int numOfWays(int n) {
        long two = 6, three = 6;
        for (int r = 1; r < n; r++) {
            long t = (3 * two + 2 * three) % MOD, h = (2 * two + 2 * three) % MOD;
            two = t; three = h;
        }
        return (int) ((two + three) % MOD);
    }

    // Paint House III: some houses already painted (colour 1 to n, 0 for unpainted); exactly `target`
    // runs of one colour. The state is the house, its colour and the runs so far.
    public static int minCostTarget(int[] houses, int[][] cost, int m, int n, int target) {
        int far = Integer.MAX_VALUE / 2;
        int[][] end = new int[n + 1][target + 1];
        for (int[] row : end) Arrays.fill(row, far);
        for (int c = 1; c <= n; c++)
            if (houses[0] == 0 || houses[0] == c) end[c][1] = houses[0] == c ? 0 : cost[0][c - 1];
        for (int i = 1; i < m; i++) {
            int[][] next = new int[n + 1][target + 1];
            for (int[] row : next) Arrays.fill(row, far);
            for (int c = 1; c <= n; c++) {
                if (houses[i] != 0 && houses[i] != c) continue;
                int paint = houses[i] == c ? 0 : cost[i][c - 1];
                for (int t = 1; t <= target; t++) {
                    int best = end[c][t];
                    for (int d = 1; d <= n; d++) if (d != c) best = Math.min(best, end[d][t - 1]);
                    if (best < far) next[c][t] = best + paint;
                }
            }
            end = next;
        }
        int answer = far;
        for (int c = 1; c <= n; c++) answer = Math.min(answer, end[c][target]);
        return answer >= far ? -1 : answer;
    }

    // Paint House IV: n is even, neighbours differ, and so do the two houses at the same distance from
    // either end. Paint from the outside in, a pair at a time: the state is the colours of the last pair.
    public static long minCostMirrored(int n, int[][] cost) {
        long far = Long.MAX_VALUE / 4;
        long[][] end = new long[3][3];
        for (int a = 0; a < 3; a++)
            for (int b = 0; b < 3; b++) end[a][b] = a == b ? far : cost[0][a] + cost[n - 1][b];
        for (int i = 1; i < n / 2; i++) {
            long[][] next = new long[3][3];
            for (int a = 0; a < 3; a++)
                for (int b = 0; b < 3; b++) {
                    next[a][b] = far;
                    if (a == b) continue;
                    for (int pa = 0; pa < 3; pa++)
                        for (int pb = 0; pb < 3; pb++)
                            if (pa != a && pb != b) next[a][b] = Math.min(next[a][b], end[pa][pb] + cost[i][a] + cost[n - 1 - i][b]);
                }
            end = next;
        }
        long answer = far;
        for (long[] row : end) for (long x : row) answer = Math.min(answer, x);
        return answer;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert best(new int[][] {{17, 2, 17}, {16, 16, 5}, {14, 3, 19}}) == 10;
        assert best(new int[][] {{7, 6, 2}}) == 2;
        for (long seed = 1; seed <= 5; seed++) {
            int[][] p = prices(10, 3, seed);
            int[][] box = new int[10][4];
            for (int[] row : box) Arrays.fill(row, -1);
            int a = byTryingAll(p, 0, -1), b = bestMemo(p, 0, -1, box), c = best(p), d = bestManyColours(p);
            assert a == b && b == c && c == d;
            int[][] q = prices(12, 7, seed + 50);
            assert best(q) == bestManyColours(q);
        }
        assert numOfWays(1) == 12 && numOfWays(2) == 54 && numOfWays(3) == 246 && numOfWays(5000) == 30228214;
        assert minCostTarget(new int[] {0, 0, 0, 0, 0}, new int[][] {{1, 10}, {10, 1}, {10, 1}, {1, 10}, {5, 1}}, 5, 2, 3) == 9;
        assert minCostTarget(new int[] {0, 2, 1, 2, 0}, new int[][] {{1, 10}, {10, 1}, {10, 1}, {1, 10}, {5, 1}}, 5, 2, 3) == 11;
        assert minCostTarget(new int[] {3, 1, 2, 3}, new int[][] {{1, 1, 1}, {1, 1, 1}, {1, 1, 1}, {1, 1, 1}}, 4, 3, 3) == -1;
        assert minCostMirrored(4, new int[][] {{3, 5, 7}, {6, 2, 9}, {4, 8, 1}, {7, 3, 5}}) == 9;
        assert minCostMirrored(6, new int[][] {{2, 4, 6}, {5, 3, 8}, {7, 1, 9}, {4, 6, 2}, {3, 5, 7}, {8, 2, 4}}) == 18;
    }

    public static void main(String[] args) {
        selfCheck();
        for (int n : new int[] {16, 20}) {
            int[][] p = prices(n, 3, 237);
            work = 0; int a = byTryingAll(p, 0, -1); long w1 = work;
            work = 0; int b = best(p);
            System.out.println(n + " stalls: " + a + " tokens; trying " + w1 + " calls; one walk " + b + " after " + work + " steps");
        }
        int[][] row = prices(30, 3, 2370);
        int[][] box = new int[30][4];
        for (int[] r : box) Arrays.fill(r, -1);
        work = 0; int m = bestMemo(row, 0, -1, box); long w2 = work;
        work = 0; int b = best(row);
        System.out.println("30 stalls: memo " + m + " after " + w2 + " calls; one walk " + b + " after " + work + " steps");
        int[][] many = prices(100000, 50, 2371);
        work = 0; int x = best(many); long w3 = work;
        work = 0; int y = bestManyColours(many);
        System.out.println("100000 stalls, 50 colours: " + x + " after " + w3 + " steps; two cheapest " + y + " after " + work);
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Painters' prices from a seed | new | `PaintHouse.prices` |
| First try: every colour that differs from the stall before | new | `PaintHouse.byTryingAll` |
| A box per stall and colour before | new | `PaintHouse.bestMemo` |
| One walk, one number per colour | new | `PaintHouse.best` |
| Many colours: the two cheapest ends | new | `PaintHouse.bestManyColours` |
| Number of Ways to Paint N × 3 Grid | new | `PaintHouse.numOfWays` |
| Paint House III | new | `PaintHouse.minCostTarget` |
| Paint House IV | new | `PaintHouse.minCostMirrored` |


## What it costs

The walk takes the stalls times the colours times the colours, and three numbers of room. The main path's 30 stalls cost 1,055 tokens, found in 261 steps, or 178 calls with boxes, against 3,221,225,470 calls by trying. The market's 100,000 stalls in 50 colours take 249,997,500 steps, and 4,999,950 steps when only the two cheapest ends are kept; both give 249,713 tokens.


## Where it came from

The row of houses painted at least cost with no two neighbours alike is a teaching problem from programming interviews and contest practice, and where it first appeared is not clear [label: unknown]. Keeping only the cheapest and second cheapest end, so that many colours cost no more than a few, is a common trick with no single author [label: folklore].


## Unlocked

- LC 1411 Number of Ways to Paint N × 3 Grid · constraint
- LC 1473 Paint House III · constraint
- LC 3429 Paint House IV · anchor


## The hook

The sign painter has one more job: the long welcome banner, 2,000 letters of the fair's motto painted end to end. For the closing poster the painter may cover letters but never move them, and wants the longest run of what is left to read the same from either end. The forklifts' grid of stop 231 compared two lists. How can it answer a question about one?
