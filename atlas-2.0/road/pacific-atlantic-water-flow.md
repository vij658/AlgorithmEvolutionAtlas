---
stop: pacific-atlantic-water-flow
title: Pacific Atlantic water flow
class: PacificAtlanticWaterFlow
builds_on: backtracking
ideas: I-A0274
borrows:
status: draft
date: 2026-12-15
---

## The scene

The drainage map is the last page of the rangers' booklet. The park's hillside is surveyed as a grid of 150 by 150 squares, each with a height, and a long ridge runs from the south-west corner to the north-east. Rain on a square runs to any neighbour that is no higher. The river runs along the north and west edges; the lake lies along the south and east. The planners want every square whose rain can reach both, because those are where a footbridge over a stream makes sense. The county survey behind it is 2,000 squares a side.


## In hand

- **Backtracking** (`Backtracking`): follow a path as far as it goes, then step back to the last place with another way to try.
- Through it, **stack** (`StopStack`): the places still to visit, kept at one end of a row, with seen marks so no square is visited twice in one search.
- From the woods on the aerial photo, the reader has already started a search at the edge to find what can reach it.


## First try

Follow the rain. From each square, search downhill to every neighbour no higher, with a stack and seen marks, and note whether the search touches the river's edges and the lake's. Stop a search as soon as it has touched both. Count the squares whose search did.


## The wall

A square high on the ridge sends its search over a large part of the hillside, and the square next to it searches almost the same ground again. The 150 by 150 hillside took 35,585,797 looks to find 232 squares. A 300 by 300 trial took 563,271,265, and the county survey is far beyond that. Every square repeats the searches of the squares below it.


## The turn

Turn the question round, as with the closed-off woods: ask which squares the river can be reached from, starting at the river. Put every square on the river's edges on a stack at once and search uphill, to any neighbour no lower. Every square reached can send its rain down the same path to the river. Do the same from the lake's edges. The squares both climbs reach are the answer. Each climb visits each square at most once, so the whole map costs two searches instead of one per square.


## The tool

```java
public class PacificAtlanticWaterFlow {
    public static long looks;                            // squares taken off a stack

    // The hillside: random heights from 0 to 999, smoothed by three passes that set each square to the average of
    // its 3 by 3 neighbourhood, so the ground rises and falls in bumps and hollows. Then a long ridge is added, highest
    // on the line from the south-west corner to the north-east corner, falling 40 per square toward each side.
    public static int[][] hillside(int h, int w, long seed) {
        int[][] g = new int[h][w];
        long x = seed;
        for (int r = 0; r < h; r++) for (int c = 0; c < w; c++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            g[r][c] = (int) ((x >>> 33) % 1000);
        }
        for (int pass = 0; pass < 3; pass++) {
            int[][] s = new int[h][w];
            for (int r = 0; r < h; r++) for (int c = 0; c < w; c++) {
                int sum = 0, n = 0;
                for (int dr = -1; dr <= 1; dr++) for (int dc = -1; dc <= 1; dc++) {
                    int rr = r + dr, cc = c + dc;
                    if (rr >= 0 && cc >= 0 && rr < h && cc < w) { sum += g[rr][cc]; n++; }
                }
                s[r][c] = sum / n;
            }
            g = s;
        }
        for (int r = 0; r < h; r++) for (int c = 0; c < w; c++) g[r][c] += 40 * ((h + w) / 2 - Math.abs(r + c - (h + w) / 2));
        return g;
    }

    // The first try: from each square, follow the rain downhill (to any neighbour no higher) with a stack and seen
    // marks, and note whether it reaches the river (north or west edge) and the lake (south or east edge).
    public static int bothByFollowing(int[][] g) {
        int h = g.length, w = g[0].length, both = 0;
        int[] s = StopStack.newStack(h * w);
        int[] seenAt = new int[h * w];
        int stamp = 0;
        for (int r0 = 0; r0 < h; r0++) for (int c0 = 0; c0 < w; c0++) {
            stamp++;
            boolean river = false, lake = false;
            seenAt[r0 * w + c0] = stamp;
            StopStack.push(s, r0 * w + c0);
            while (!StopStack.isEmpty(s) && !(river && lake)) {
                int at = StopStack.pop(s), r = at / w, c = at % w;
                looks++;
                if (r == 0 || c == 0) river = true;
                if (r == h - 1 || c == w - 1) lake = true;
                for (int d = 0; d < 4; d++) {
                    int nr = r + (d == 0 ? -1 : d == 1 ? 1 : 0), nc = c + (d == 2 ? -1 : d == 3 ? 1 : 0);
                    if (nr < 0 || nc < 0 || nr >= h || nc >= w || g[nr][nc] > g[r][c] || seenAt[nr * w + nc] == stamp) continue;
                    seenAt[nr * w + nc] = stamp;
                    StopStack.push(s, nr * w + nc);
                }
            }
            while (!StopStack.isEmpty(s)) StopStack.pop(s);
            if (river && lake) both++;
        }
        return both;
    }

    // The turn: climb instead of falling. Start at every square of one edge at once and search uphill, to any
    // neighbour no lower: every square reached drains to that edge. Do it from the river's edges and the lake's.
    public static boolean[][] drainsTo(int[][] g, boolean riverSide) {
        int h = g.length, w = g[0].length;
        boolean[][] reach = new boolean[h][w];
        int[] s = StopStack.newStack(h * w);
        for (int r = 0; r < h; r++) for (int c = 0; c < w; c++) {
            boolean edge = riverSide ? (r == 0 || c == 0) : (r == h - 1 || c == w - 1);
            if (edge) { reach[r][c] = true; StopStack.push(s, r * w + c); }
        }
        while (!StopStack.isEmpty(s)) {
            int at = StopStack.pop(s), r = at / w, c = at % w;
            looks++;
            for (int d = 0; d < 4; d++) {
                int nr = r + (d == 0 ? -1 : d == 1 ? 1 : 0), nc = c + (d == 2 ? -1 : d == 3 ? 1 : 0);
                if (nr < 0 || nc < 0 || nr >= h || nc >= w || reach[nr][nc] || g[nr][nc] < g[r][c]) continue;
                reach[nr][nc] = true;
                StopStack.push(s, nr * w + nc);
            }
        }
        return reach;
    }

    public static boolean[][] both(int[][] g) {
        boolean[][] river = drainsTo(g, true), lake = drainsTo(g, false), out = new boolean[g.length][g[0].length];
        for (int r = 0; r < g.length; r++) for (int c = 0; c < g[0].length; c++) out[r][c] = river[r][c] && lake[r][c];
        return out;
    }

    public static int count(boolean[][] b) { int n = 0; for (boolean[] row : b) for (boolean v : row) if (v) n++; return n; }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[][] ex = {{1, 2, 2, 3, 5}, {3, 2, 3, 4, 4}, {2, 4, 5, 3, 1}, {6, 7, 1, 4, 5}, {5, 1, 1, 2, 4}};
        boolean[][] b = both(ex);
        assert count(b) == 7 && b[0][4] && b[1][3] && b[1][4] && b[2][2] && b[3][0] && b[3][1] && b[4][0];
        assert bothByFollowing(ex) == 7;
        assert count(both(new int[][] {{1}})) == 1;
        int[][] hill = hillside(150, 150, 2026L);
        looks = 0;
        assert bothByFollowing(hill) == 232 && looks == 35_585_797;
        looks = 0;
        assert count(both(hill)) == 232 && looks == 22_347;
        int[][] county = hillside(2_000, 2_000, 2027L);
        looks = 0;
        assert count(both(county)) == 2_762 && looks == 3_922_204;
    }

    public static void main(String[] args) {
        int[][] hill = hillside(150, 150, 2026L);
        looks = 0; int a = bothByFollowing(hill);
        System.out.println("park hillside, following the rain down from every square: " + a + " squares reach both, after " + looks + " looks");
        looks = 0; int b = count(both(hill));
        System.out.println("park hillside, climbing up from each edge: " + b + " after " + looks + " looks");
        int[][] county = hillside(2_000, 2_000, 2027L);
        looks = 0; int c = count(both(county));
        System.out.println("county survey: " + c + " squares drain to both, after " + looks + " looks");
        selfCheck();
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Squares still to visit | stack | `StopStack.newStack` |
| Adding a square | stack | `StopStack.push` |
| Taking the last square | stack | `StopStack.pop` |
| Whether any square is left | stack | `StopStack.isEmpty` |
| The hillside with its ridge | new | `PacificAtlanticWaterFlow.hillside` |
| Following the rain from every square, for comparison | new | `PacificAtlanticWaterFlow.bothByFollowing` |
| Climbing from one side's edges | new | `PacificAtlanticWaterFlow.drainsTo` |
| Squares both climbs reach | new | `PacificAtlanticWaterFlow.both` |
| Squares marked true | new | `PacificAtlanticWaterFlow.count` |


## What it costs

Each climb takes each square off the stack at most once and looks at four neighbours, so the work grows with the area: 22,347 looks for the park's hillside instead of 35,585,797, and 3,922,204 for the county's four million squares, where 2,762 squares drain to both. The memory is two marks per square and one stack.


## Where it came from

Finding the cells that drain to both of two edges by searching uphill from each edge is a well-known programming exercise; I do not know who first published it. [label: unknown]

Reversing a reachability question, searching backward from the targets instead of forward from every start, is standard practice in graph searching, without a known first source. [label: folklore]


## Unlocked

- LC 417 Pacific Atlantic Water Flow · anchor


## The hook

Back at the photo-tour tree, the printer notices that some branches look exactly alike: the same shape, with the same scores in the same places, so one drawing could serve them all. Finding every repeated branch by comparing each pair of branches stop by stop is far too slow on the state's tree. Can each branch be turned into one number, built from its children's numbers from the bottom up, so equal branches get equal numbers?
