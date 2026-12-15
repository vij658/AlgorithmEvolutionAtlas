---
stop: connected-components
title: Connected components
class: ConnectedComponents
builds_on: stack
ideas: I-A0264
borrows:
status: draft
date: 2026-12-15
---

## The scene

The repair blocks are marked closed on the yard map: 200 rows by 300 bays, with the closed bays scattered across it in odd shapes, some long and thin, some in clumps. Lorries drive only between open bays that touch, side to side or front to back, never on the diagonal. The manager wants to know how many separate pieces of open yard the closures leave, because each piece needs its own way in from the road and its own attendant on repair days. She also wants each bay labelled with its piece, so the attendants know where their patch ends.

## In hand

From Stack you have a row of boxes with a counter, `StopStack.newStack`, `push`, `pop` and `isEmpty`, which keeps the work that still waits and always hands back the latest. From Grid of boxes you read a bay's neighbours by row and column. From Recursion you know a job that calls itself on smaller pieces of the same job.

## First try

Walk the map row by row, left to right. An open bay with no open bay above it and none to its left must be where a new piece begins, the top-left corner of something. Count those corners. It takes one pass and no memory beyond the map itself, and on a map of plain rectangles it gives exactly the right answer.

## The wall

Pieces are not rectangles. A piece shaped like a U has two top corners, one on each arm, and the corner rule counts it twice; a staircase that steps down and to the left starts a new "corner" at every step. On the yard map the corner rule counts 6,034 pieces, while there are really 2,485. No rule that looks only at a bay and its near neighbours can tell whether two arms meet further down: that needs the whole piece walked.

## The turn

Walk each piece completely, the first time you meet it, and mark every bay of it as you go. Then a bay that is already marked can never start a piece again, however many corners its piece has.

The walk is a flood. Start at an unmarked open bay, mark it with a new piece number, and push it onto a stack. While the stack is not empty, pop a bay and look at its four neighbours; each open neighbour not yet marked gets the same piece number and is pushed. When the stack runs dry, every bay you can drive to from the start is marked, and nothing else is. Go on along the map: the next unmarked open bay starts piece two, and so on. The number of floods you had to start is the number of pieces.

The stack does what a job calling itself would do, keeping the bays still to look at, but in boxes you own. A long, thin piece snaking across 30,100 bays would make a calling-itself flood go up to 30,100 calls deep, more than Java allows by default; the stack just grows a row of boxes.

The same flood works on any network of things joined in pairs, cities joined by roads or computers joined by cables: keep for each node the list of its neighbours, and flood from every unmarked node.

## The tool

```java
public class ConnectedComponents {
    public static long looks;                           // bays or nodes taken off the stack

    // The first try: count open bays with no open bay above and none to the left.
    public static int piecesByCorners(boolean[][] open) {
        int found = 0;
        for (int r = 0; r < open.length; r++) {
            for (int c = 0; c < open[0].length; c++) {
                if (!open[r][c]) continue;
                boolean up = r > 0 && open[r - 1][c], left = c > 0 && open[r][c - 1];
                if (!up && !left) found++;
            }
        }
        return found;
    }

    // The turn: flood from every unmarked open bay with a stack; piece numbers start at 1, 0 means closed.
    public static int[][] label(boolean[][] open) {
        int h = open.length, w = open[0].length;
        int[][] piece = new int[h][w];
        int[] s = StopStack.newStack(h * w);
        int next = 0;
        int[] dr = {-1, 1, 0, 0}, dc = {0, 0, -1, 1};
        for (int r = 0; r < h; r++) {
            for (int c = 0; c < w; c++) {
                if (!open[r][c] || piece[r][c] != 0) continue;
                next++;
                piece[r][c] = next;
                StopStack.push(s, r * w + c);
                while (!StopStack.isEmpty(s)) {
                    int at = StopStack.pop(s);
                    looks++;
                    for (int d = 0; d < 4; d++) {
                        int nr = at / w + dr[d], nc = at % w + dc[d];
                        if (nr < 0 || nr >= h || nc < 0 || nc >= w || !open[nr][nc] || piece[nr][nc] != 0) continue;
                        piece[nr][nc] = next;
                        StopStack.push(s, nr * w + nc);
                    }
                }
            }
        }
        return piece;
    }

    public static int pieces(boolean[][] open) {
        int most = 0;
        for (int[] row : label(open)) for (int p : row) most = Math.max(most, p);
        return most;
    }

    // A network of n nodes joined in pairs: each node's neighbours, kept as a head and a chain through the edges.
    public static int[][] neighbours(int n, int[][] edges) {
        int[] count = new int[n];
        for (int[] e : edges) { count[e[0]]++; count[e[1]]++; }
        int[][] nb = new int[n][];
        for (int v = 0; v < n; v++) nb[v] = new int[count[v]];
        int[] fill = new int[n];
        for (int[] e : edges) { nb[e[0]][fill[e[0]]++] = e[1]; nb[e[1]][fill[e[1]]++] = e[0]; }
        return nb;
    }

    // The same flood on a network: comp[v] is v's piece, numbered from 0.
    public static int[] components(int n, int[][] edges) {
        int[][] nb = neighbours(n, edges);
        int[] comp = new int[n];
        for (int v = 0; v < n; v++) comp[v] = -1;
        int[] s = StopStack.newStack(n);
        int next = 0;
        for (int start = 0; start < n; start++) {
            if (comp[start] >= 0) continue;
            comp[start] = next;
            StopStack.push(s, start);
            while (!StopStack.isEmpty(s)) {
                int v = StopStack.pop(s);
                looks++;
                for (int u : nb[v]) if (comp[u] < 0) { comp[u] = next; StopStack.push(s, u); }
            }
            next++;
        }
        return comp;
    }

    // Count the Number of Complete Components: a piece of k nodes is complete when it has k(k-1)/2 edges.
    public static int completePieces(int n, int[][] edges) {
        int[] comp = components(n, edges);
        long[] nodes = new long[n], links = new long[n];
        for (int v = 0; v < n; v++) nodes[comp[v]]++;
        for (int[] e : edges) links[comp[e[0]]]++;
        int found = 0;
        for (int p = 0; p < n; p++) if (nodes[p] > 0 && links[p] == nodes[p] * (nodes[p] - 1) / 2) found++;
        return found;
    }

    // Count Unreachable Pairs of Nodes: each node pairs with every node outside its piece; count each pair once.
    public static long unreachablePairs(int n, int[][] edges) {
        int[] comp = components(n, edges);
        long[] size = new long[n];
        for (int v = 0; v < n; v++) size[comp[v]]++;
        long pairs = 0, seen = 0;
        for (long k : size) { pairs += k * seen; seen += k; }
        return pairs;
    }

    // Minimum Score of a Path Between Two Cities: any road in city 1's piece can be on the way, so take the cheapest.
    public static int minimumScore(int n, int[][] roads) {
        int[][] pairs = new int[roads.length][];
        for (int i = 0; i < roads.length; i++) pairs[i] = new int[]{roads[i][0] - 1, roads[i][1] - 1};
        int[] comp = components(n, pairs);
        int best = Integer.MAX_VALUE;
        for (int[] r : roads) if (comp[r[0] - 1] == comp[0]) best = Math.min(best, r[2]);
        return best;
    }

    // Path Existence Queries I: sorted numbers are joined when neighbours differ by at most maxDiff; a gap starts a new piece.
    public static boolean[] pathQueries(int[] sorted, int maxDiff, int[][] queries) {
        int[] piece = new int[sorted.length];
        for (int i = 1; i < sorted.length; i++) piece[i] = piece[i - 1] + (sorted[i] - sorted[i - 1] > maxDiff ? 1 : 0);
        boolean[] out = new boolean[queries.length];
        for (int q = 0; q < queries.length; q++) out[q] = piece[queries[q][0]] == piece[queries[q][1]];
        return out;
    }

    // The yard: 200 rows by 300 bays, some closed for repairs, made up.
    public static boolean[][] yard() {
        boolean[][] open = new boolean[200][300];
        for (int r = 0; r < 200; r++) for (int c = 0; c < 300; c++) open[r][c] = (r * 7 + c * 13 + r * c) % 13 >= 5;
        return open;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        boolean[][] y = yard();
        assert piecesByCorners(y) == CORNERS && pieces(y) == PIECES;
        boolean[][] u = {{true, false, true}, {true, false, true}, {true, true, true}};
        assert piecesByCorners(u) == 2 && pieces(u) == 1;
        boolean[][] snake = new boolean[200][300];
        for (int r = 0; r < 200; r++) for (int c = 0; c < 300; c++) snake[r][c] = r % 2 == 0 || (r % 4 == 1 ? c == 299 : c == 0);
        assert pieces(snake) == 1;
        assert completePieces(6, new int[][]{{0, 1}, {0, 2}, {1, 2}, {3, 4}}) == 3;
        assert completePieces(6, new int[][]{{0, 1}, {0, 2}, {1, 2}, {3, 4}, {3, 5}}) == 1;
        assert unreachablePairs(3, new int[][]{{0, 1}, {0, 2}, {1, 2}}) == 0;
        assert unreachablePairs(7, new int[][]{{0, 2}, {0, 5}, {2, 4}, {1, 6}, {5, 4}}) == 14;
        assert minimumScore(4, new int[][]{{1, 2, 9}, {2, 3, 6}, {2, 4, 5}, {1, 4, 7}}) == 5;
        assert minimumScore(4, new int[][]{{1, 2, 2}, {1, 3, 4}, {3, 4, 7}}) == 2;
        boolean[] a = pathQueries(new int[]{1, 3}, 1, new int[][]{{0, 0}, {0, 1}});
        assert a[0] && !a[1];
        boolean[] b = pathQueries(new int[]{2, 5, 6, 8}, 2, new int[][]{{0, 1}, {0, 2}, {1, 3}, {2, 3}});
        assert !b[0] && !b[1] && b[2] && b[3];
    }
    static final int CORNERS = 6_034, PIECES = 2_485;

    public static void main(String[] args) {
        boolean[][] y = yard();
        int open = 0;
        for (boolean[] row : y) for (boolean o : row) if (o) open++;
        System.out.println("open bays " + open + ", corner rule " + piecesByCorners(y) + ", pieces " + pieces(y));
        selfCheck();
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| A stack of bays still to look at | stack | `StopStack.newStack` |
| Put a bay on top | stack | `StopStack.push` |
| Take the latest bay back | stack | `StopStack.pop` |
| Is anything left to look at? | stack | `StopStack.isEmpty` |
| The first try: count top-left corners | new | `ConnectedComponents.piecesByCorners` |
| Flood from every unmarked bay | new | `ConnectedComponents.label` |
| How many floods it took | new | `ConnectedComponents.pieces` |
| Each node's neighbours | new | `ConnectedComponents.neighbours` |
| The flood on a network | new | `ConnectedComponents.components` |
| Pieces with every pair joined | new | `ConnectedComponents.completePieces` |
| Pairs in different pieces | new | `ConnectedComponents.unreachablePairs` |
| The cheapest road in city 1's piece | new | `ConnectedComponents.minimumScore` |
| Pieces along a sorted row | new | `ConnectedComponents.pathQueries` |

## What it costs

Every open bay is pushed once and popped once, and each pop looks at four neighbours, so labelling the yard costs a few looks per bay, whatever the shapes. The piece numbers take one box per bay, and the stack can hold at most every bay at once. On a network of n nodes and m pairs, each node is popped once and each pair is looked at from both ends, so the work is n plus twice m.

## Where it came from

Finding the connected pieces of a graph by searching from each unvisited node is described with depth-first search in Hopcroft and Tarjan's work on graph algorithms [label: documented] [src: J. Hopcroft and R. Tarjan, Algorithm 447: efficient algorithms for graph manipulation, Communications of the ACM, 1973].

Labelling the connected regions of a picture, pixel by pixel, was worked out in early image processing [label: documented] [src: A. Rosenfeld and J. Pfaltz, Sequential operations in digital picture processing, Journal of the ACM, 1966].

Flood fill, as the paint-bucket tool of drawing programs, came from computer graphics practice; its first programmer is not recorded [label: unknown].

## Unlocked

- LC 2685 Count the Number of Complete Components · anchor
- LC 3532 Path Existence Queries in a Graph I · structure
- LC 1361 Validate Binary Tree Nodes · constraint
- LC 2492 Minimum Score of a Path Between Two Cities · constraint
- LC 2316 Count Unreachable Pairs of Nodes in an Undirected Graph · combo
- LC 3493 Properties Graph · combo
- LC 928 Minimize Malware Spread II · combo
- LC 2852 Sum of Remoteness of All Cells · combo

## The hook

Now each piece has its attendant, and the manager has one more errand before repair day. The gate's new floodlight can light only the 20 open bays nearest to it, measured in a straight line across the yard, and she wants to know which 20. Sorting all 33,978 open bays by distance to pick out 20 feels like far too much work for so few. Is there a way to walk the bays once and keep only the best 20 seen so far, throwing out the worst of them whenever a closer bay turns up?
