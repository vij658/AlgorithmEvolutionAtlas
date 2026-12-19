---
stop: euler-tour-flattening
title: Euler tour flattening
class: EulerTourFlattening
builds_on: preorder-traversal
ideas: I-A0237
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

The regional chart has 100,000 stewards. Steward 0 is the head, and every other steward reports to one boss with a smaller number. All season, tokens are handed out by stewards a few at a time, and between hand-outs someone asks how many tokens a whole branch has handed out: a boss and everyone below them, at every depth. Over the season there are 20,000 such events, and the questions are mostly about the ten most senior bosses, whose branches are large.


## In hand

- **Preorder traversal** (`PreorderTraversal`): `PreorderTraversal.childrenOf` turns a column of bosses into each boss's list of stewards, and `PreorderTraversal.directory` writes every boss before anything below them.
- **The Fenwick tree**, from the race office's board: a row whose running totals stay right while single boxes change, each change and each total costing about the number of bits in the row's length. It is written again here in a few lines, as `add` and `upTo`.
- **The direct-address table** and **index arithmetic**, through the stops before.


## First try

To total a branch, walk it: start at the boss, add their tokens, and walk each of their stewards the same way. Hand-outs just add to one steward's box. For questions about ordinary stewards this is cheap, because most branches are small: with questions spread over the first 1,000 stewards, 100,000 events took 978,640 steps.


## The wall

A question about a senior boss walks a large part of the chart. The head's branch is all 100,000 stewards. With the questions about the ten most senior bosses, 20,000 events took 334,437,809 steps and about seven seconds, and a season of a million events would come to about 16,700,000,000 steps. The Fenwick tree would answer each total quickly, but only over a stretch of a row, and a branch of a tree, as far as anyone has seen, is not a stretch of a row.


## The turn

Make it one. Write the chart down in preorder, the order a walk first reaches each steward: a boss, then all of the first steward's branch, then all of the second's, and so on. Nothing from outside a branch can come between its first and last entries, because the walk does not leave the branch until it has finished it. So every branch is one unbroken stretch of the row, starting at its boss's place and as long as the branch. Note each steward's place and each branch's length once, from one walk. A hand-out adds to one box of a Fenwick tree over the row, a branch total is the total of its stretch, and whether v is below u is whether v's place falls inside u's stretch. The same row answers the opposite question too: tokens handed to x count for everyone below x when added to x's whole stretch.


## The tool

```java
public class EulerTourFlattening {
    public static long steps;                           // stewards walked or boxes touched, to count the work

    // The stewards' chart: steward 0 is the head; steward i reports to a random earlier steward.
    public static int[] chart(int n, long seed) {
        int[] up = new int[n];
        up[0] = -1;
        for (int i = 1; i < n; i++) {
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            up[i] = (int) (seed % i);
        }
        return up;
    }

    // First try: to total a branch, walk it, everyone below the boss.
    public static long branchByWalking(int[][] kids, long[] tokens, int boss) {
        steps++;
        long total = tokens[boss];
        for (int k : kids[boss]) total += branchByWalking(kids, tokens, k);
        return total;
    }

    // The turn: write the chart in the order a walk first reaches each steward, which is preorder.
    // Every branch is then one unbroken stretch of the row: it starts where its boss stands (in[v])
    // and is as long as the branch (size[v]). Returns {order, in, size}.
    public static int[][] flatten(int[][] kids) {
        int n = kids.length;
        int[] order = new int[n], done = new int[1];
        PreorderTraversal.directory(kids, 0, order, done);
        int[] in = new int[n], size = new int[n];
        for (int i = 0; i < n; i++) in[order[i]] = i;
        for (int i = n - 1; i >= 0; i--) {             // a steward comes after their boss, so sizes add up backwards
            int v = order[i];
            size[v] += 1;
            for (int k : kids[v]) size[v] += size[k];
        }
        return new int[][] {order, in, size};
    }

    // Is v in the branch under boss u? Only if v's place falls inside u's stretch.
    public static boolean isBelow(int[] in, int[] size, int u, int v) {
        return in[u] <= in[v] && in[v] < in[u] + size[u];
    }

    // A Fenwick tree over the row, as on the race office's board: box i holds the stretch ending at i
    // whose length is i's lowest bit.
    public static void add(long[] tree, int at, long amount) {
        for (int i = at + 1; i < tree.length; i += i & -i) { tree[i] += amount; steps++; }
    }

    public static long upTo(long[] tree, int at) {
        long s = 0;
        for (int i = at + 1; i > 0; i -= i & -i) { s += tree[i]; steps++; }
        return s;
    }

    // A branch's total is the total of its stretch of the row.
    public static long branchTotal(long[] tree, int[] in, int[] size, int boss) {
        return upTo(tree, in[boss] + size[boss] - 1) - upTo(tree, in[boss] - 1);
    }

    // The other way round: tokens handed to steward x count for everyone below x, so add them to x's
    // whole stretch, as a rise at its start and a fall after its end. Then the tokens from the head
    // down to v are the running total up to v's place.
    public static void addToBranch(long[] tree, int[] in, int[] size, int x, long amount) {
        add(tree, in[x], amount);
        if (in[x] + size[x] < tree.length - 1) add(tree, in[x] + size[x], -amount);
    }

    public static long fromHead(long[] tree, int[] in, int v) {
        return upTo(tree, in[v]);
    }

    // A season of events: hand t tokens to a steward, or ask for the total of a boss's branch.
    // Questions name one of the top bosses, whose branches are large. Returns the sum of all answers.
    public static long seasonByWalking(int[] up, int events, int bosses, long seed) {
        int[][] kids = PreorderTraversal.childrenOf(up);
        long[] tokens = new long[up.length];
        long answers = 0;
        for (int e = 0; e < events; e++) {
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            int who = (int) (seed % up.length);
            if (e % 2 == 0) tokens[who] += 1 + who % 5;
            else answers += branchByWalking(kids, tokens, who % bosses);
        }
        return answers;
    }

    public static long seasonByStretches(int[] up, int events, int bosses, long seed) {
        int[][] kids = PreorderTraversal.childrenOf(up);
        int[][] f = flatten(kids);
        int[] in = f[1], size = f[2];
        long[] tree = new long[up.length + 1];
        long answers = 0;
        for (int e = 0; e < events; e++) {
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            int who = (int) (seed % up.length);
            if (e % 2 == 0) add(tree, in[who], 1 + who % 5);
            else answers += branchTotal(tree, in, size, who % bosses);
        }
        return answers;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] up = {-1, 0, 0, 1, 1, 2, 4};
        int[][] kids = PreorderTraversal.childrenOf(up);
        int[][] f = flatten(kids);
        assert java.util.Arrays.equals(f[0], new int[] {0, 1, 3, 4, 6, 2, 5});
        assert f[2][0] == 7 && f[2][1] == 4 && f[2][2] == 2 && f[2][6] == 1;
        assert isBelow(f[1], f[2], 1, 6) && !isBelow(f[1], f[2], 2, 6) && isBelow(f[1], f[2], 0, 5);
        long[] tree = new long[8];
        long[] tokens = new long[7];
        for (int v = 0; v < 7; v++) { tokens[v] = 10 * v + 1; add(tree, f[1][v], tokens[v]); }
        for (int v = 0; v < 7; v++) assert branchTotal(tree, f[1], f[2], v) == branchByWalking(kids, tokens, v);
        long[] path = new long[8];
        addToBranch(path, f[1], f[2], 1, 5);
        addToBranch(path, f[1], f[2], 4, 7);
        assert fromHead(path, f[1], 6) == 12 && fromHead(path, f[1], 3) == 5 && fromHead(path, f[1], 5) == 0;
        int[] c = chart(2_000, 9);
        assert seasonByWalking(c, 4_000, 50, 3) == seasonByStretches(c, 4_000, 50, 3);
    }

    public static void main(String[] args) {
        selfCheck();
        int[] up = chart(100_000, 228);
        int[][] f = flatten(PreorderTraversal.childrenOf(up));
        System.out.println("head's branch " + f[2][0] + ", steward 1's " + f[2][1] + ", steward 50's " + f[2][50]);
        steps = 0; long a = seasonByWalking(up, 100_000, 1_000, 5); long s1 = steps;
        steps = 0; long b = seasonByStretches(up, 100_000, 1_000, 5);
        System.out.println("100,000 events: walking " + s1 + " steps, stretches " + steps + ", same " + (a == b));
        steps = 0; a = seasonByWalking(up, 20_000, 10, 6); s1 = steps;
        steps = 0; b = seasonByStretches(up, 20_000, 10, 6);
        System.out.println("20,000 events about the top 10: walking " + s1 + " steps, stretches " + steps + ", same " + (a == b));
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Each boss's list of stewards | preorder-traversal | `PreorderTraversal.childrenOf` |
| Write every boss before their branch | preorder-traversal | `PreorderTraversal.directory` |
| The stewards' chart | new | `EulerTourFlattening.chart` |
| First try: walk the branch | new | `EulerTourFlattening.branchByWalking` |
| Places and branch lengths from one walk | new | `EulerTourFlattening.flatten` |
| Is v below u | new | `EulerTourFlattening.isBelow` |
| Add to one box of the Fenwick tree | new | `EulerTourFlattening.add` |
| Running total up to a place | new | `EulerTourFlattening.upTo` |
| A branch's total as a stretch's total | new | `EulerTourFlattening.branchTotal` |
| Add to everyone below a steward | new | `EulerTourFlattening.addToBranch` |
| Tokens from the head down to a steward | new | `EulerTourFlattening.fromHead` |
| A season by walking branches | new | `EulerTourFlattening.seasonByWalking` |
| A season by stretches of the row | new | `EulerTourFlattening.seasonByStretches` |


## What it costs

Laying the chart out is one walk of 100,000 steps. After that, each hand-out and each branch total costs about 17 boxes, the bits in 100,000, whatever the size of the branch. The season about the ten senior bosses took 192,038 steps against 334,437,809 by walking, with the same answers. For small branches the walk was already cheap, and there the row took 1,174,992 steps against 978,640, a little more, since a Fenwick total costs the same for a branch of one as for a branch of a hundred thousand. The room is three rows of 100,000 numbers and the Fenwick tree.


## Where it came from

Walking a tree so that each edge is crossed down and up once, and treating that walk as a row, was made a general technique by Robert Tarjan and Uzi Vishkin for parallel graph algorithms [label: documented][src: Tarjan and Vishkin, An efficient parallel biconnectivity algorithm, SIAM Journal on Computing 14(4), 1985].

Keeping each node's entry place and branch length, so that a branch is a stretch and the ancestor test is two comparisons, is standard practice in competitive programming with no single author [label: folklore].


## Unlocked

- LC 3841 Palindromic Path Queries in a Tree · anchor


## The hook

When the season ends, two of the stewards' children sit down at the games table with a row of 20 plus signs. They take turns turning two plus signs that stand side by side into minus signs, and whoever cannot move loses. The older one asks whether the first player can always win from that row. Playing out every game means following every flip and every answer, and the same rows turn up again and again in different games. Is a row a win or a loss once and for all, so that it can be written down and remembered?
