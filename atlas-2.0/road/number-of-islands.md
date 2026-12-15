---
stop: number-of-islands
title: Number of islands
class: NumberOfIslands
builds_on: backtracking stack connected-components
ideas: I-A0273 I-A0267 I-A0265 I-A0270 I-A0275
borrows:
status: draft
date: 2026-12-15
---

## The scene

The booklet's cover is an aerial photo of the park, cut into 400 rows of 600 squares, each marked woodland or open ground. The rangers want to know how many separate woods there are, counting squares joined side to side as one wood, and which woods are closed off from the photo's edge, because those are the protected ones. On the same morning they bring their training plan: 2,000 ranger courses, each needing up to three others first. Before printing it, they want to know whether a trainee can finish everything, or whether some courses wait on each other in a loop. The state catalogue behind it has 100,000 courses.


## In hand

- **Connected components** (`ConnectedComponents`): walk each piece completely the first time you meet it, marking every square, so `pieces` counts the pieces and `label` names them.
- **Stack** (`StopStack`): a row of boxes touched at one end, holding the places still to visit.
- **Backtracking** (`Backtracking`): follow a path, and when it ends, step back to the last place with a choice left.


## First try

The woods are pieces of woodland, so the reader already counts them: 3,537. For the course plan, follow the arrows. For each course, search along its prerequisites, and their prerequisites, with seen marks, and see whether the search ever comes back to the course itself. If none does, the plan has no loop and can be finished.


## The wall

That is a fresh search from every course, and each one may cover most of the plan: 1,601,739 courses taken off the stack for a plan of 2,000. For the catalogue of 100,000 it would run to billions. And one search with plain seen marks cannot replace them all, because arrows have a direction: meeting a course already seen might mean a loop, or only a course finished on another branch that is perfectly safe. Seen or not seen is not enough to tell the two apart.


## The turn

Give each course one of three marks instead of two. Unmarked: not reached yet. On the path: being followed right now, its prerequisites not all checked. Finished: everything below it checked and safe. Walk once over the whole plan, backtracking as usual. Meeting a course on the path means the arrows have come round to it: a loop. Meeting a finished course is safe and costs nothing more. Each course is finished once. The woods need the same thought, starting where the answer is already known: search inward from every woodland square on the photo's edge, and whatever woodland is never reached is closed off.


## The tool

```java
public class NumberOfIslands {
    public static long looks;                            // squares or courses taken off a stack

    // The aerial photo: true for woodland. Random squares, then one pass that turns each square into what most of
    // its neighbourhood is, so the woodland forms clumps.
    public static boolean[][] photo(int h, int w, long seed) {
        boolean[][] raw = new boolean[h][w], wood = new boolean[h][w];
        long x = seed;
        for (int r = 0; r < h; r++) for (int c = 0; c < w; c++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            raw[r][c] = (x >>> 33) % 100 < 47;
        }
        for (int r = 0; r < h; r++) for (int c = 0; c < w; c++) {
            int n = 0;
            for (int dr = -1; dr <= 1; dr++) for (int dc = -1; dc <= 1; dc++) {
                int rr = r + dr, cc = c + dc;
                if (rr >= 0 && cc >= 0 && rr < h && cc < w && raw[rr][cc]) n++;
            }
            wood[r][c] = n >= 5;
        }
        return wood;
    }

    // Woods that do not touch the photo's edge: search inward from every woodland square on the edge, marking as
    // the search goes; woodland left unmarked is closed off. Returns the closed-off woodland itself.
    public static boolean[][] closedOff(boolean[][] wood) {
        int h = wood.length, w = wood[0].length;
        boolean[][] reach = new boolean[h][w], closed = new boolean[h][w];
        int[] s = StopStack.newStack(h * w);
        for (int r = 0; r < h; r++) for (int c = 0; c < w; c++)
            if ((r == 0 || c == 0 || r == h - 1 || c == w - 1) && wood[r][c]) { reach[r][c] = true; StopStack.push(s, r * w + c); }
        int[] dr = {-1, 1, 0, 0}, dc = {0, 0, -1, 1};
        while (!StopStack.isEmpty(s)) {
            int at = StopStack.pop(s);
            looks++;
            for (int d = 0; d < 4; d++) {
                int nr = at / w + dr[d], nc = at % w + dc[d];
                if (nr < 0 || nr >= h || nc < 0 || nc >= w || !wood[nr][nc] || reach[nr][nc]) continue;
                reach[nr][nc] = true;
                StopStack.push(s, nr * w + nc);
            }
        }
        for (int r = 0; r < h; r++) for (int c = 0; c < w; c++) closed[r][c] = wood[r][c] && !reach[r][c];
        return closed;
    }

    // The ranger course plan: course v needs every course in needs[v] first.
    public static int[][] coursePlan(int n, long seed) {
        int[][] needs = new int[n][];
        long x = seed;
        for (int v = 0; v < n; v++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            int k = v == 0 ? 0 : 1 + (int) ((x >>> 33) % 3);
            needs[v] = new int[k];
            for (int j = 0; j < k; j++) {
                x = x * 6364136223846793005L + 1442695040888963407L;
                needs[v][j] = Math.max(0, v - 1 - (int) ((x >>> 33) % 6));
            }
        }
        return needs;
    }

    // The first try: for each course, search along its prerequisites with seen marks and see whether the search
    // ever comes back to the course itself. A fresh search for every course.
    public static boolean finishableBySearching(int[][] needs) {
        int n = needs.length;
        int[] s = StopStack.newStack(n);
        for (int start = 0; start < n; start++) {
            boolean[] seen = new boolean[n];
            for (int p : needs[start]) if (!seen[p]) { seen[p] = true; StopStack.push(s, p); }
            while (!StopStack.isEmpty(s)) {
                int v = StopStack.pop(s);
                looks++;
                if (v == start) { while (!StopStack.isEmpty(s)) StopStack.pop(s); return false; }
                for (int p : needs[v]) if (!seen[p]) { seen[p] = true; StopStack.push(s, p); }
            }
        }
        return true;
    }

    // The turn: one search over everything, with three marks. 0, not reached yet; 1, on the path being followed
    // right now; 2, finished, with everything below it checked. Meeting a 1 means the path has come round to
    // itself: a cycle. Meeting a 2 is safe. The path is kept on a stack, with how far each course's list has got.
    public static boolean finishable(int[][] needs) {
        int n = needs.length;
        int[] mark = new int[n], next = new int[n];
        int[] path = StopStack.newStack(n);
        for (int start = 0; start < n; start++) {
            if (mark[start] != 0) continue;
            mark[start] = 1;
            StopStack.push(path, start);
            while (!StopStack.isEmpty(path)) {
                int v = StopStack.peek(path);
                if (next[v] == needs[v].length) { mark[v] = 2; StopStack.pop(path); looks++; continue; }
                int p = needs[v][next[v]++];
                if (mark[p] == 1) return false;
                if (mark[p] == 0) { mark[p] = 1; StopStack.push(path, p); }
            }
        }
        return true;
    }

    // Clone graph: copy a graph of nodes, keeping a table from each original's number to its copy, so each node is
    // copied once however many edges reach it.
    public static class Place {
        public int id;
        public Place[] links = new Place[0];
        public Place(int id) { this.id = id; }
    }

    public static Place copy(Place start, int count) {
        if (start == null) return null;
        Place[] made = new Place[count + 1];
        int[] s = StopStack.newStack(count);
        Place[] waiting = new Place[count + 1];
        made[start.id] = new Place(start.id);
        waiting[start.id] = start;
        StopStack.push(s, start.id);
        while (!StopStack.isEmpty(s)) {
            Place old = waiting[StopStack.pop(s)];
            Place fresh = made[old.id];
            fresh.links = new Place[old.links.length];
            for (int k = 0; k < old.links.length; k++) {
                Place o = old.links[k];
                if (made[o.id] == null) { made[o.id] = new Place(o.id); waiting[o.id] = o; StopStack.push(s, o.id); }
                fresh.links[k] = made[o.id];
            }
        }
        return made[start.id];
    }

    public static int count(boolean[][] g) { int n = 0; for (boolean[] row : g) for (boolean b : row) if (b) n++; return n; }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        boolean[][] one = grid("11110", "11010", "11000", "00000"), three = grid("11000", "11000", "00100", "00011");
        assert ConnectedComponents.pieces(one) == 1 && ConnectedComponents.pieces(three) == 3;
        // Surrounded regions: the O squares that stay are those joined to the edge.
        boolean[][] o = grid("0000", "0110", "0010", "0100");
        boolean[][] flip = closedOff(o);
        assert count(flip) == 3 && flip[1][1] && flip[1][2] && flip[2][2] && !flip[3][1];
        assert finishable(new int[][] {{}, {0}}) && !finishable(new int[][] {{1}, {0}});
        assert finishableBySearching(new int[][] {{}, {0}}) && !finishableBySearching(new int[][] {{1}, {0}});
        Place[] p = new Place[5];
        for (int i = 1; i <= 4; i++) p[i] = new Place(i);
        p[1].links = new Place[] {p[2], p[4]}; p[2].links = new Place[] {p[1], p[3]};
        p[3].links = new Place[] {p[2], p[4]}; p[4].links = new Place[] {p[1], p[3]};
        Place c = copy(p[1], 4);
        assert c != p[1] && c.id == 1 && c.links[0].id == 2 && c.links[1].id == 4 && c.links[0].links[0] == c;
        boolean[][] park = photo(400, 600, 2026L);
        boolean[][] closed = closedOff(park);
        assert count(park) == 101_557 && ConnectedComponents.pieces(park) == 3_537;
        assert ConnectedComponents.pieces(closed) == 3_461 && count(closed) == 93_779;
        int[][] plan = coursePlan(2_000, 2026L);
        looks = 0;
        assert finishableBySearching(plan) && looks == 1_601_739;
        looks = 0;
        assert finishable(plan) && looks == 2_000;
        int[][] catalogue = coursePlan(100_000, 2027L);
        assert finishable(catalogue);
        catalogue[40_000] = new int[] {60_000};
        looks = 0;
        assert !finishable(catalogue) && looks == 40_001;
    }

    public static boolean[][] grid(String... rows) {
        boolean[][] g = new boolean[rows.length][rows[0].length()];
        for (int r = 0; r < rows.length; r++) for (int c = 0; c < rows[0].length(); c++) g[r][c] = rows[r].charAt(c) == '1';
        return g;
    }

    public static void main(String[] args) {
        boolean[][] park = photo(400, 600, 2026L);
        boolean[][] closed = closedOff(park);
        System.out.println("photo: " + ConnectedComponents.pieces(park) + " woods, " + ConnectedComponents.pieces(closed) + " of them closed off from the edge");
        int[][] plan = coursePlan(2_000, 2026L);
        looks = 0; boolean a = finishableBySearching(plan);
        System.out.println("course plan, a fresh search from every course: finishable " + a + " after " + looks + " courses taken");
        looks = 0; boolean b = finishable(plan);
        System.out.println("course plan, one search with three marks: finishable " + b + " after " + looks);
        int[][] catalogue = coursePlan(100_000, 2027L);
        catalogue[40_000] = new int[] {60_000};
        looks = 0;
        System.out.println("catalogue with one loop slipped in: finishable " + finishable(catalogue) + ", found after " + looks + " courses finished");
        selfCheck();
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Counting the woods | connected-components | `ConnectedComponents.pieces` |
| Places still to visit, and the path | stack | `StopStack.newStack` |
| Adding a place | stack | `StopStack.push` |
| Taking the last place | stack | `StopStack.pop` |
| The course at the end of the path | stack | `StopStack.peek` |
| Whether anything is left | stack | `StopStack.isEmpty` |
| The aerial photo | new | `NumberOfIslands.photo` |
| Woodland closed off from the edge | new | `NumberOfIslands.closedOff` |
| The course plan | new | `NumberOfIslands.coursePlan` |
| A fresh search from every course, for comparison | new | `NumberOfIslands.finishableBySearching` |
| One search with three marks | new | `NumberOfIslands.finishable` |
| Copying a graph once per node | new | `NumberOfIslands.copy` |
| Woodland squares | new | `NumberOfIslands.count` |
| A small grid written as text | new | `NumberOfIslands.grid` |


## What it costs

Each course is put on the path once and finished once, and each prerequisite arrow is read once: 2,000 finishes for the plan instead of 1,601,739 searches' worth of work. With one loop slipped into the catalogue, the walk stops at it after 40,001 finishes. The marks cost one small number per course. The edge search for the woods reads each woodland square once; 3,461 of the 3,537 woods turn out closed off.


## Where it came from

Marking nodes white, grey and black during depth-first search, so that an edge to a grey node shows a cycle, is set out in Cormen, Leiserson, Rivest and Stein's textbook. [label: documented] [src: T. H. Cormen, C. E. Leiserson, R. L. Rivest, C. Stein, Introduction to Algorithms, 3rd ed., MIT Press 2009, section 22.3]

Starting the search from the border to find the regions that cannot reach it, and copying a graph with a table from originals to copies, are well-known programming exercises; I do not know who first published them. [label: unknown]


## Unlocked

- LC 130 Surrounded Regions · anchor
- LC 133 Clone Graph · anchor
- LC 200 Number of Islands · anchor
- LC 207 Course Schedule · anchor
- LC 1020 Number of Enclaves · structure
- LC 1992 Find All Groups of Farmland · structure
- LC 2658 Maximum Number of Fish in a Grid · structure
- LC 1490 Clone N-ary Tree · structure
- LC 1254 Number of Closed Islands · constraint
- LC 1905 Count Sub Islands · constraint
- LC 694 Number of Distinct Islands · constraint
- LC 827 Making A Large Island · combo


## The hook

The plan can be finished, so the rangers want it printed as one list: every course after all the courses it needs. The search with three marks finishes each course only after everything below it, which hints at an order, but the rangers would like a plainer rule they can follow by hand. Can they keep taking any course whose prerequisites are all done, crossing it off as they go?
