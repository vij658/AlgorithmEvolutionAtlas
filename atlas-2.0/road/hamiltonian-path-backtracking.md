---
stop: hamiltonian-path-backtracking
title: Hamiltonian path backtracking
class: HamiltonianPathBacktracking
builds_on: backtracking linked-node
ideas: I-A0587
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

The prize van reaches the last fair, where the children's corner has a hedge maze of 6 by 7 squares. Two squares in the middle are hedges, so 40 squares are open. A child enters at the top-left square and leaves at the bottom-right one, stepping only to a square beside the current one, up, down, left or right. A prize goes to any child who steps on every open square exactly once. The keeper wants to print on the prize card how many such walks there are, wants one walk to check winners against, and has a plan for next year: an open maze of 6 by 6 with no hedges at all.


## In hand

- **Backtracking** (`Backtracking`): test as you go, and when a choice cannot work, take it back and try the next one, instead of starting over. The guards were placed row by row that way.
- **Linked node** (`LinkedNode`): a graph as a row of rows, built from its links by `LinkedNode.joined`; this chapter turns the maze into one.
- **The grid of boxes** and **index arithmetic**, through the stops before, for numbering the squares.
- From the prize van, the table over sets of places seen and the place where you stand.


## First try

The van's driver has just used the right kind of table: ways[set][here], the number of walks from the entry that have covered exactly the squares in set and stand at here. Each box is filled from the boxes for a set one square smaller. On a small maze of 4 by 5 squares it works at once: 20 walks, after 10,862 steps. It counts every walk without listing any of them.


## The wall

The table has a box for every set of squares, and the number of sets doubles with each square. The 4 by 5 maze, with 20 squares, needs up to 2^20 times 20, which is 20,971,520 boxes. The maze at the fair has 40 open squares, so its table would need 2^40 times 40, which is 43,980,465,111,040 boxes, far more than any computer holds. Yet almost all of those sets can never happen: a walk covers squares that hang together, one beside the next, and in a maze most squares have only two or three neighbours.


## The turn

So drop the table and walk, as the guards were placed. Stand on the entry and mark it walked. Step to a neighbour that is not yet walked, mark it, and go on from there. When no unwalked neighbour is left, step back: unmark the square, so it is free for the next try, and try the next neighbour of the square before. A walk counts when it reaches the exit with no square left over. The work now grows with the walks that can really be started, which the hedges and the edges cut down hard, and it keeps nothing but one mark per square and the walk so far. One more thing is worth noticing first: a walk steps from a light square to a dark one and back, like a chessboard, so counting the two colours can rule out every walk before the search begins.


## The tool

```java
import java.util.Arrays;

public class HamiltonianPathBacktracking {
    public static long steps;                           // boxes filled or steps tried, to count the work

    // A hedge maze in the style of the puzzle: 1 is the entry, 2 the exit, -1 a hedge, 0 an open square.
    public static int[][] maze(int rows, int cols, int[][] hedges) {
        int[][] g = new int[rows][cols];
        for (int[] h : hedges) g[h[0]][h[1]] = -1;
        g[0][0] = 1;
        g[rows - 1][cols - 1] = 2;
        return g;
    }

    // Number the squares a walker may stand on: id[r][c], or -1 for a hedge.
    public static int[][] numbered(int[][] g) {
        int[][] id = new int[g.length][g[0].length];
        int n = 0;
        for (int r = 0; r < g.length; r++)
            for (int c = 0; c < g[0].length; c++)
                id[r][c] = g[r][c] == -1 ? -1 : n++;
        return id;
    }

    // The maze as a graph: one node per open square, one link per pair of side-by-side open squares.
    public static int[][] graphOf(int[][] g) {
        int[][] id = numbered(g);
        int rows = g.length, cols = g[0].length, n = 0, m = 0;
        int[][] links = new int[2 * rows * cols][];
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++) {
                if (id[r][c] < 0) continue;
                n++;
                if (c + 1 < cols && id[r][c + 1] >= 0) links[m++] = new int[] {id[r][c], id[r][c + 1]};
                if (r + 1 < rows && id[r + 1][c] >= 0) links[m++] = new int[] {id[r][c], id[r + 1][c]};
            }
        return LinkedNode.joined(n, Arrays.copyOf(links, m));
    }

    static int find(int[][] g, int[][] id, int what) {
        for (int r = 0; r < g.length; r++)
            for (int c = 0; c < g[0].length; c++)
                if (g[r][c] == what) return id[r][c];
        return -1;
    }

    // First try: the last stop's table. ways[set][here] counts walks from the entry that cover set and stand at here.
    // It needs 2^n times n boxes, so it refuses past 22 squares.
    public static long walksByTable(int[][] g) {
        int[][] id = numbered(g), adj = graphOf(g);
        int n = adj.length, from = find(g, id, 1), to = find(g, id, 2);
        if (n > 22) return -1;
        long[][] ways = new long[1 << n][];
        ways[1 << from] = new long[n];
        ways[1 << from][from] = 1;
        for (int set = 1; set < (1 << n); set++) {
            if (ways[set] == null) continue;
            for (int here = 0; here < n; here++) {
                if (ways[set][here] == 0) continue;
                for (int v : adj[here])
                    if ((set & (1 << v)) == 0) {
                        int next = set | (1 << v);
                        if (ways[next] == null) ways[next] = new long[n];
                        ways[next][v] += ways[set][here];
                        steps++;
                    }
            }
        }
        long[] full = ways[(1 << n) - 1];
        return full == null ? 0 : full[to];
    }

    // The turn: walk on to a square not yet walked, mark it, go on, and unmark it on the way back.
    public static long walks(int[][] g) {
        int[][] id = numbered(g), adj = graphOf(g);
        int from = find(g, id, 1), to = find(g, id, 2);
        boolean[] walked = new boolean[adj.length];
        walked[from] = true;
        return walkOn(adj, from, to, walked, adj.length - 1);
    }

    static long walkOn(int[][] adj, int here, int to, boolean[] walked, int left) {
        steps++;
        if (here == to) return left == 0 ? 1 : 0;       // the exit ends a walk, so it counts only if nothing is left
        long found = 0;
        for (int v : adj[here])
            if (!walked[v]) {
                walked[v] = true;
                found += walkOn(adj, v, to, walked, left - 1);
                walked[v] = false;                        // undo the step: the square is free for the next try
            }
        return found;
    }

    // One walk, as the squares in order, or null when there is none: stop at the first success.
    public static int[] firstWalk(int[][] g) {
        int[][] id = numbered(g), adj = graphOf(g);
        int from = find(g, id, 1), to = find(g, id, 2);
        int[] path = new int[adj.length];
        boolean[] walked = new boolean[adj.length];
        path[0] = from; walked[from] = true;
        return extend(adj, path, 1, to, walked) ? path : null;
    }

    static boolean extend(int[][] adj, int[] path, int len, int to, boolean[] walked) {
        steps++;
        int here = path[len - 1];
        if (len == adj.length) return to < 0 || here == to;    // an end of -1 means any end will do
        if (here == to) return false;
        for (int v : adj[here])
            if (!walked[v]) {
                walked[v] = true; path[len] = v;
                if (extend(adj, path, len + 1, to, walked)) return true;
                walked[v] = false;
            }
        return false;
    }

    // Any graph: a path through every node once, from any start to any end, or null.
    public static int[] pathThroughAll(int n, int[][] links) {
        int[][] adj = LinkedNode.joined(n, links);
        for (int start = 0; start < n; start++) {
            int[] path = new int[n];
            boolean[] walked = new boolean[n];
            path[0] = start; walked[start] = true;
            if (extend(adj, path, 1, -1, walked)) return path;
        }
        return null;
    }

    // A walk steps from a light square to a dark one and back, like a chessboard. So before any search:
    // with an even number of squares the ends differ in colour and the colours are equal in number;
    // with an odd number both ends have the colour that has one square more.
    public static boolean colourAllows(int[][] g) {
        int light = 0, dark = 0, fromColour = 0, toColour = 0;
        for (int r = 0; r < g.length; r++)
            for (int c = 0; c < g[0].length; c++) {
                if (g[r][c] == -1) continue;
                int colour = (r + c) % 2;
                if (colour == 0) light++; else dark++;
                if (g[r][c] == 1) fromColour = colour;
                if (g[r][c] == 2) toColour = colour;
            }
        if (light == dark) return fromColour != toColour;
        if (light == dark + 1) return fromColour == 0 && toColour == 0;
        if (dark == light + 1) return fromColour == 1 && toColour == 1;
        return false;
    }

    // Unique Paths III: the puzzle itself.
    public static int uniquePathsIII(int[][] grid) {
        return (int) walks(grid);
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert uniquePathsIII(new int[][] {{1, 0, 0, 0}, {0, 0, 0, 0}, {0, 0, 2, -1}}) == 2;
        assert uniquePathsIII(new int[][] {{1, 0, 0, 0}, {0, 0, 0, 0}, {0, 0, 0, 2}}) == 4;
        assert uniquePathsIII(new int[][] {{0, 1}, {2, 0}}) == 0;
        assert !colourAllows(maze(6, 6, new int[0][])) && colourAllows(maze(7, 7, new int[0][]));
        assert colourAllows(maze(6, 7, new int[][] {{2, 3}, {3, 3}}));
        assert !colourAllows(maze(4, 4, new int[][] {{0, 2}})) && walks(maze(4, 4, new int[][] {{0, 2}})) == 0;
        assert walksByTable(new int[][] {{1, 0, 0, 0}, {0, 0, 0, 0}, {0, 0, 0, 2}}) == 4;
        for (int k = 0; k < 4; k++) {
            int[][] g = maze(4, 4, new int[][] {{k, (k + 1) % 4}});
            if (g[k][(k + 1) % 4] != -1) continue;
            assert walks(g) == walksByTable(g);
        }
        int[][] g = maze(3, 4, new int[0][]);
        int[] w = firstWalk(g);
        assert w != null && w[0] == 0 && w[11] == 11;
        int[][] adj = graphOf(g);
        for (int k = 1; k < 12; k++) {
            boolean side = false;
            for (int v : adj[w[k - 1]]) side |= v == w[k];
            assert side;
        }
        assert pathThroughAll(4, new int[][] {{0, 1}, {0, 2}, {0, 3}}) == null;      // a star has no such path
        int[] p = pathThroughAll(4, new int[][] {{0, 2}, {2, 1}, {1, 3}});
        assert p != null && p.length == 4;
    }

    public static void main(String[] args) {
        selfCheck();
        int[][] small = maze(4, 5, new int[0][]);
        steps = 0; long a = walksByTable(small); long s1 = steps;
        steps = 0; long b = walks(small);
        System.out.println("4 by 5: table " + a + " walks after " + s1 + " steps; backtracking " + b + " after " + steps);
        int[][] park = maze(6, 7, new int[][] {{2, 3}, {3, 3}});
        steps = 0; long t0 = System.nanoTime(); long c = walks(park);
        System.out.println("6 by 7, 40 squares: " + c + " walks after " + steps + " steps, " + (System.nanoTime() - t0) / 1_000_000 + " ms");
        steps = 0; int[] w = firstWalk(park);
        System.out.println("first walk after " + steps + " steps: " + Arrays.toString(w));
        System.out.println("6 by 6 open, colours allow a walk: " + colourAllows(maze(6, 6, new int[0][])));
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The maze's squares and links as a row of rows | linked-node | `LinkedNode.joined` |
| A maze with its hedges, entry and exit | new | `HamiltonianPathBacktracking.maze` |
| Number the open squares | new | `HamiltonianPathBacktracking.numbered` |
| The maze as a graph | new | `HamiltonianPathBacktracking.graphOf` |
| First try: the table of sets and squares | new | `HamiltonianPathBacktracking.walksByTable` |
| Count every walk, marking and unmarking | new | `HamiltonianPathBacktracking.walks` |
| One walk, stopping at the first success | new | `HamiltonianPathBacktracking.firstWalk` |
| A path through every node of any graph | new | `HamiltonianPathBacktracking.pathThroughAll` |
| Rule a maze out by its two colours | new | `HamiltonianPathBacktracking.colourAllows` |
| Unique Paths III | new | `HamiltonianPathBacktracking.uniquePathsIII` |


## What it costs

On the 4 by 5 maze the walk took 8,076 steps against the table's 10,862, and it needs only one mark per square. On the fair's maze it found all 368 walks after 25,479,636 steps, about a quarter of a second, and the first walk alone after 2,004 steps. There is no promise behind this: the steps are the walks that get started, and that number can explode. On next year's open 6 by 6 maze the plain search ran for more than 100 seconds without finishing, but the colour count settles it at once. The maze has 18 light and 18 dark squares, so a walk must end on the other colour from where it starts, and both corners are light: there is no walk at all.


## Where it came from

A path or round trip through every corner of a graph is named after William Rowan Hamilton, whose icosian game of 1857 asked for a round trip along the edges of a dodecahedron through all 20 corners [label: documented][src: Biggs, Lloyd and Wilson, "Graph Theory 1736-1936", Oxford University Press, 1976].

Searching by extending a partial answer and undoing the last choice when it fails was described in general by Solomon Golomb and Leonard Baumert [label: documented][src: Golomb and Baumert, "Backtrack programming", Journal of the ACM 12(4), 1965]. Colouring a grid like a chessboard to rule out a walk is an old puzzle trick with no known first author [label: folklore].


## Unlocked

- LC 980 Unique Paths III · anchor
- LC 3565 Sequential Grid Path Cover · constraint


## The hook

The first walk the search found snakes: along the top row, back along the second, and on down the maze. At the prize-giving the announcer wants to call the stewards the same way. The stewards stand in their tree, the head steward alone on the first row, then each level of bosses on the next. The announcer reads the first row left to right, the second right to left, and so on, turning at each end. The right side view already read a tree level by level, but always from the left. How do you read it level by level and turn at the end of every level?
