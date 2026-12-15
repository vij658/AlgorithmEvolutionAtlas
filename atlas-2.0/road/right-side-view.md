---
stop: right-side-view
title: Right side view
class: RightSideView
builds_on: preorder-traversal
ideas: I-A0190
borrows:
status: draft
date: 2026-12-15
---

## The scene

At the season's end the chart of every match is pinned on the clubhouse wall as a tree: the final at the top, and under each match the matches that fed it, left and right. Byes leave gaps, so the chart is ragged: 30,000 match cards on 48 rows, the widest row holding 5,527 cards. A pillar stands to the chart's left, so from the door you see only the rightmost card on each row. The secretary wants a list of those 48 cards for the newsletter, and the challenge ladder, where each match is fed by just one earlier one, needs the same list for its 3,000 rows.


## In hand

From Preorder traversal: a walk that visits a card and then everything under it, left side first, and the depth of a tree. Its last tool also counted the cards on every row by taking the tree a row at a time from a queue: the whole of one row is in the queue before any card of the next row joins it.


## First try

Take the rows one at a time. For each row, walk the chart from the top, left side first, going no deeper than that row, and keep the last card met on it. A left-first walk meets a row's cards from left to right, so the last one is the one the door sees.


## The wall

Every row's walk starts again from the final and passes all the rows above it. On the season's chart that is 177,417 card visits for 30,000 cards. On the ladder, a tree that is one long path, it is ruinous: row r costs r + 1 visits, so 3,000 rows cost 4,501,500 visits for 3,000 cards. The deeper the chart, the more the first try repeats itself.


## The turn

Take the chart a row at a time from a queue, as Preorder traversal did to count the rows. When a row begins, all its cards are in the queue in left-to-right order, so the last of them is the card the door sees: note it, then move the whole row through, putting each card's feeders on the back. Every card enters and leaves the queue once. A walk can do it too, if it goes right side first and carries its depth: the first card it meets on each new row is the rightmost, because nothing to its right is left unvisited on that row.


## The tool

```java
public class RightSideView {
    public static long steps;                            // match cards looked at

    // The season's chart: match 0 is the final, and each match may have a feeder match on its left and on its right
    // (a missing feeder means that side came straight in with a bye). Built row by row from a seed.
    public static SameTree.Node chart(int matches, long seed) {
        SameTree.Node[] made = new SameTree.Node[matches];
        made[0] = new SameTree.Node(0);
        int count = 1, next = 0;
        long x = seed;
        while (count < matches) {
            SameTree.Node at = made[next];
            next = next + 1 < count ? next + 1 : 0;      // go round again if every match so far is a dead end
            for (int side = 0; side < 2 && count < matches; side++) {
                x = x * 6364136223846793005L + 1442695040888963407L;
                boolean feeder = (x >>> 33) % 100 < 62;
                if (!feeder || (side == 0 ? at.left : at.right) != null) continue;
                SameTree.Node m = new SameTree.Node(count);
                made[count++] = m;
                if (side == 0) at.left = m; else at.right = m;
            }
        }
        return made[0];
    }

    // A challenge ladder: every match is fed by just one earlier match, on alternate sides.
    public static SameTree.Node ladder(int matches) {
        SameTree.Node top = new SameTree.Node(0), at = top;
        for (int i = 1; i < matches; i++) {
            SameTree.Node m = new SameTree.Node(i);
            if (i % 2 == 1) at.left = m; else at.right = m;
            at = m;
        }
        return top;
    }

    // The first try: for each row, walk the whole chart left to right and keep the last match met on that row.
    public static int[] viewRowByRow(SameTree.Node root) {
        int rows = PreorderTraversal.depth(root);
        int[] view = new int[rows];
        for (int row = 0; row < rows; row++) {
            int[] last = {-1};
            lastOnRow(root, 0, row, last);
            view[row] = last[0];
        }
        return view;
    }

    public static void lastOnRow(SameTree.Node m, int at, int row, int[] last) {
        if (m == null) return;
        steps++;
        if (at == row) { last[0] = m.key; return; }
        lastOnRow(m.left, at + 1, row, last);
        lastOnRow(m.right, at + 1, row, last);
    }

    // The turn, by rows: one level-order pass, a row at a time, keeping the last match of every row.
    public static int[] view(SameTree.Node root, int matches) {
        if (root == null) return new int[0];
        SameTree.Node[] queue = new SameTree.Node[matches];
        int[] seen = new int[matches];
        int head = 0, tail = 0, rows = 0;
        queue[tail++] = root;
        while (head < tail) {
            int end = tail;
            seen[rows++] = queue[end - 1].key;           // the row's last match is the one the door can see
            while (head < end) {
                SameTree.Node m = queue[head++];
                steps++;
                if (m.left != null) queue[tail++] = m.left;
                if (m.right != null) queue[tail++] = m.right;
            }
        }
        int[] out = new int[rows];
        for (int r = 0; r < rows; r++) out[r] = seen[r];
        return out;
    }

    // The same answer from one walk, right side first: the first match met on each new row is the one seen.
    public static void viewByWalking(SameTree.Node m, int row, int[] seen, int[] rows) {
        if (m == null) return;
        steps++;
        if (row == rows[0]) seen[rows[0]++] = m.key;
        viewByWalking(m.right, row + 1, seen, rows);
        viewByWalking(m.left, row + 1, seen, rows);
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int n = 30_000;
        SameTree.Node season = chart(n, 199_2026L);
        int[] sizes = PreorderTraversal.levelSizes(season, n);
        steps = 0; int[] slow = viewRowByRow(season); long slowSteps = steps;
        steps = 0; int[] fast = view(season, n); long fastSteps = steps;
        int[] seen = new int[n]; int[] rows = {0};
        steps = 0; viewByWalking(season, 0, seen, rows); long walkSteps = steps;
        boolean agree = slow.length == fast.length && rows[0] == fast.length && sizes.length == fast.length;
        for (int r = 0; r < fast.length && agree; r++) agree = slow[r] == fast[r] && seen[r] == fast[r];
        int widest = 0; for (int s : sizes) widest = Math.max(widest, s);

        SameTree.Node lad = ladder(3_000);
        steps = 0; int[] ladSlow = viewRowByRow(lad); long ladSlowSteps = steps;
        steps = 0; int[] ladFast = view(lad, 3_000); long ladFastSteps = steps;
        assert ladSlowSteps == 4_501_500 && ladFastSteps == 3_000;
        assert ladSlow.length == 3_000 && ladFast[2999] == 2999 && ladSlow[1234] == 1234;

        SameTree.Node a = new SameTree.Node(1, new SameTree.Node(2, null, new SameTree.Node(5)), new SameTree.Node(3, null, new SameTree.Node(4)));
        SameTree.Node b = new SameTree.Node(1, null, new SameTree.Node(3));
        SameTree.Node c = new SameTree.Node(1, new SameTree.Node(2, new SameTree.Node(4), null), new SameTree.Node(3));
        assert fast.length == 48 && widest == 5_527 && agree;
        assert slowSteps == 177_417 && fastSteps == 30_000 && walkSteps == 30_000;
        assert fast[fast.length - 1] == 29_999 && fast[5] == 15;
        int[] va = view(a, 5), vb = view(b, 2), vc = view(c, 4);
        assert va.length == 3 && va[0] == 1 && va[1] == 3 && va[2] == 4;
        assert vb.length == 2 && vb[0] == 1 && vb[1] == 3;
        assert vc.length == 3 && vc[0] == 1 && vc[1] == 3 && vc[2] == 4;
        assert view(null, 0).length == 0;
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
| The season's ragged chart | new | `RightSideView.chart` |
| The ladder, one long path | new | `RightSideView.ladder` |
| How many rows the chart has | preorder-traversal | `PreorderTraversal.depth` |
| How many cards are on every row | preorder-traversal | `PreorderTraversal.levelSizes` |
| The first try: walk again for every row | new | `RightSideView.viewRowByRow`, `RightSideView.lastOnRow` |
| A row at a time from a queue, keeping each row's last card | new | `RightSideView.view` |
| One walk, right side first, keeping each row's first card | new | `RightSideView.viewByWalking` |


## What it costs

Both the queue and the right-first walk look at each card once: 30,000 visits for the season's chart and 3,000 for the ladder, against 177,417 and 4,501,500 for the first try, with the same 48 and 3,000 names. The queue holds at most a row and a half, here a few thousand cards; the walk holds one call per row it is down.


## Where it came from

Reading a tree a row at a time from a queue is breadth-first search, described for searching mazes by Edward F. Moore in 1959. [label: documented] [src: E. F. Moore, "The shortest path through a maze", Proceedings of the International Symposium on the Theory of Switching, Harvard University Press, 1959]

Keeping only the last node of each row, to list what a viewer on one side would see, is a common interview exercise built on top of it; I do not know who first set it. [label: unknown]


## Unlocked

- LC 199 Binary Tree Right Side View · anchor


## The hook

The newsletter also carries the club badge, a black and white picture 1,024 squares a side, and the printer wants it as small a file as possible. Most of the badge is large plain patches of one colour. A tree could store it: a square that is all one colour is a single leaf, and any other square splits into four quarters stored the same way. How small does the badge get, and how do you build that tree from the grid?
