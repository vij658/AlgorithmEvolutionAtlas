---
stop: quadtree
title: Quadtree
class: Quadtree
builds_on: recursion grid-of-boxes linked-node
ideas: I-A0260
borrows:
status: draft
date: 2026-12-15
---

## The scene

The newsletter carries the club badge, a black and white picture 1,024 squares a side: a dark disc with a light ring inside it, a light band across the middle, and a dark square in the top corner. Stored square by square it is 1,048,576 cells, of which 435,152 are dark. The printer wants a smaller file, and most of the badge is large plain patches. A second job waits behind it: the badge has to be printed inside a dark frame 16 squares wide, and the printer would rather lay the two pictures over each other in their small form than unpack them first.


## In hand

From Recursion: solve a problem by solving the same problem on its halves and joining the answers, stopping at pieces too small to split. From Grid of boxes: a picture held as a row of rows, so that any cell is reached by its two numbers at once. From Linked node: a value that carries references to other values, which is all a tree's node is.


## First try

Store the badge as a tree of squares. Look at the whole picture: if every cell has one colour, it is a single leaf. If not, split it into four quarters and treat each the same way, down to single cells if need be. To decide whether a square is plain, read all its cells.


## The wall

Every square reads all its cells, and a square that turns out mixed passes them all to its quarters to be read again. A cell is read once for every level of square it sits in before its square comes out plain. The badge costs 5,932,080 reads, almost six per cell, and a busy pattern of dots, where no square bigger than one cell is plain, costs 11,534,336: eleven reads per cell, one for each level from the whole picture down.


## The turn

Build from the bottom. A single cell is a leaf of its own colour. A bigger square first builds its four quarters, then looks only at what came back: if all four are leaves of the same colour, the square is one leaf of that colour; otherwise it is a node with the four quarters under it. The question a square asks is now four answers, not its cells, so every cell is read exactly once, at the bottom. Laying two pictures over each other works on the trees alone: where either tree has a dark leaf, the whole square is dark; where one has a light leaf, the other tree's square stands as it is; and two nodes are laid over quarter by quarter and joined the same way.


## The tool

```java
public class Quadtree {
    public static long looks;                            // cells read while building

    public static class Node {
        public boolean val, isLeaf;
        public Node topLeft, topRight, bottomLeft, bottomRight;
        public Node(boolean val) { this.val = val; this.isLeaf = true; }
        public Node(Node tl, Node tr, Node bl, Node br) {
            this.topLeft = tl; this.topRight = tr; this.bottomLeft = bl; this.bottomRight = br;
        }
    }

    // The club badge, n squares a side (n a power of two): a dark disc with a light ring inside it,
    // a dark band across the middle, and a dark square in the top corner.
    public static boolean[][] badge(int n) {
        boolean[][] g = new boolean[n][n];
        double c = (n - 1) / 2.0;
        for (int r = 0; r < n; r++)
            for (int k = 0; k < n; k++) {
                double d = Math.hypot(r - c, k - c) / n;
                boolean disc = d < 0.42, ring = d > 0.30 && d < 0.34;
                boolean band = Math.abs(r - c) < n / 16.0 && d < 0.30;
                boolean corner = r < n / 8 && k < n / 8;
                g[r][k] = (disc && !ring && !band) || corner;
            }
        return g;
    }

    // The first try: for every square, read all its cells to see whether they agree; if not, split and do it again.
    public static Node buildByScanning(boolean[][] g, int r, int c, int size) {
        boolean first = g[r][c], same = true;
        for (int i = r; i < r + size; i++)
            for (int k = c; k < c + size; k++) {
                looks++;
                if (g[i][k] != first) same = false;
            }
        if (same) return new Node(first);
        int h = size / 2;
        return new Node(buildByScanning(g, r, c, h), buildByScanning(g, r, c + h, h),
                        buildByScanning(g, r + h, c, h), buildByScanning(g, r + h, c + h, h));
    }

    // The turn: build the four quarters first, then join them. If all four came back as leaves of one colour,
    // the square is one leaf of that colour; otherwise it is a node over its quarters. Each cell is read once.
    public static Node build(boolean[][] g, int r, int c, int size) {
        if (size == 1) { looks++; return new Node(g[r][c]); }
        int h = size / 2;
        return joined(build(g, r, c, h), build(g, r, c + h, h), build(g, r + h, c, h), build(g, r + h, c + h, h));
    }

    public static Node joined(Node tl, Node tr, Node bl, Node br) {
        if (tl.isLeaf && tr.isLeaf && bl.isLeaf && br.isLeaf && tl.val == tr.val && tr.val == bl.val && bl.val == br.val)
            return new Node(tl.val);
        return new Node(tl, tr, bl, br);
    }

    public static int leaves(Node t) {
        if (t.isLeaf) return 1;
        return leaves(t.topLeft) + leaves(t.topRight) + leaves(t.bottomLeft) + leaves(t.bottomRight);
    }

    // Paint a tree back onto a grid, to check it stores the picture it was built from.
    public static void paint(Node t, boolean[][] g, int r, int c, int size) {
        if (t.isLeaf) {
            for (int i = r; i < r + size; i++) for (int k = c; k < c + size; k++) g[i][k] = t.val;
            return;
        }
        int h = size / 2;
        paint(t.topLeft, g, r, c, h); paint(t.topRight, g, r, c + h, h);
        paint(t.bottomLeft, g, r + h, c, h); paint(t.bottomRight, g, r + h, c + h, h);
    }

    // Two pictures laid over each other, dark wherever either is dark, worked on the trees alone:
    // a dark leaf wins its whole square, a light leaf leaves the other tree's square as it is.
    public static Node or(Node a, Node b) {
        if (a.isLeaf) return a.val ? a : b;
        if (b.isLeaf) return b.val ? b : a;
        return joined(or(a.topLeft, b.topLeft), or(a.topRight, b.topRight), or(a.bottomLeft, b.bottomLeft), or(a.bottomRight, b.bottomRight));
    }

    // A pattern of dots: dark only where both the row and the column are odd.
    public static boolean[][] dots(int n) {
        boolean[][] g = new boolean[n][n];
        for (int r = 1; r < n; r += 2) for (int k = 1; k < n; k += 2) g[r][k] = true;
        return g;
    }

    // A frame: dark along the four edges, w squares wide.
    public static boolean[][] frame(int n, int w) {
        boolean[][] g = new boolean[n][n];
        for (int r = 0; r < n; r++)
            for (int k = 0; k < n; k++) g[r][k] = r < w || k < w || r >= n - w || k >= n - w;
        return g;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int n = 1024;
        boolean[][] g = badge(n);
        long dark = 0; for (boolean[] row : g) for (boolean x : row) if (x) dark++;
        looks = 0; Node slow = buildByScanning(g, 0, 0, n); long slowLooks = looks;
        looks = 0; Node t = build(g, 0, 0, n); long fastLooks = looks;
        int leafCount = leaves(t);
        boolean[][] back = new boolean[n][n];
        paint(t, back, 0, 0, n);
        boolean same = leaves(slow) == leafCount;
        for (int r = 0; r < n && same; r++) same = java.util.Arrays.equals(g[r], back[r]);

        Node framed = or(t, build(frame(n, 16), 0, 0, n));
        boolean[][] both = new boolean[n][n], want = frame(n, 16);
        paint(framed, both, 0, 0, n);
        boolean orRight = true;
        for (int r = 0; r < n && orRight; r++) for (int k = 0; k < n; k++) if (both[r][k] != (g[r][k] || want[r][k])) { orRight = false; break; }

        Node tiny = build(new boolean[][] {{false, true}, {true, false}}, 0, 0, 2);
        boolean[][] d = dots(n);
        looks = 0; Node dSlow = buildByScanning(d, 0, 0, n); long dSlowLooks = looks;
        looks = 0; Node dFast = build(d, 0, 0, n); long dFastLooks = looks;

        assert dark == 435_152 && slowLooks == 5_932_080 && fastLooks == 1_048_576 && leafCount == 16_648 && same;
        assert leaves(framed) == 17_203 && orRight;
        assert !tiny.isLeaf && !tiny.topLeft.val && tiny.topRight.val && tiny.bottomLeft.val && !tiny.bottomRight.val;
        assert leaves(build(frame(8, 4), 0, 0, 8)) == 1;
        assert dSlowLooks == 11_534_336 && dFastLooks == 1_048_576 && leaves(dSlow) == 1_048_576 && leaves(dFast) == 1_048_576;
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
| The badge, the frame and a pattern of dots | new | `Quadtree.badge`, `Quadtree.frame`, `Quadtree.dots` |
| The first try: read every square's cells to see if they agree | new | `Quadtree.buildByScanning` |
| Build the quarters, then join them | new | `Quadtree.build` |
| Four plain quarters of one colour become one leaf | new | `Quadtree.joined` |
| Count the leaves | new | `Quadtree.leaves` |
| Paint a tree back onto the grid | new | `Quadtree.paint` |
| Lay two pictures over each other, dark where either is | new | `Quadtree.or` |


## What it costs

Building from the bottom reads each cell once: 1,048,576 reads, against 5,932,080 for the badge and 11,534,336 for the dots by scanning. The badge's tree has 16,648 leaves instead of a million cells; with the frame laid over it, 17,203. A tree is only small when the picture is: the dots give a leaf for every one of their 1,048,576 cells, plus the nodes above them, which is larger than the grid.


## Where it came from

The name quadtree comes from Raphael Finkel and Jon Bentley, who split the plane into four at every stored point to search records by two keys at once. [label: documented] [src: R. A. Finkel and J. L. Bentley, "Quad trees: a data structure for retrieval on composite keys", Acta Informatica 4, 1974]

Splitting a picture into quarters until every piece is plain, the region quadtree used here, goes back to Allen Klinger's work on picture processing in the early 1970s, as Hanan Samet's survey of the field records, and the survey also describes combining pictures by working on their trees alone. [label: documented] [src: H. Samet, "The quadtree and related hierarchical data structures", ACM Computing Surveys 16(2), 1984]

## Unlocked

- LC 427 Construct Quad Tree · anchor
- LC 558 Logical OR of Two Binary Grids Represented as Quad-Trees · combo


## The hook

The badge is done, and the annual report goes back to the charity's directory of offices from Preorder traversal, the head office at the top and every office under the one it reports to. This year each office has a fundraising total, and the chair wants to thank every office that raised at least as much as every office above it on its way up to the head office. Must each office look back up its whole path, or can the walk down carry what it needs?
