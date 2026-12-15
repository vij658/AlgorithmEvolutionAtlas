---
stop: weighted-union-find
title: Weighted union-find
class: WeightedUnionFind
builds_on: union-find-with-path-compression
ideas: I-A0333
borrows: ArrayList, Arrays
status: draft
date: 2026-12-15
---

## The scene

The fair's prize stall runs on trade. Over the season it has collected rate notes of the form *one gold token is worth 3 silver*, for 2,000 kinds of token, ribbon and badge, in no particular order. Visitors ask what one thing is worth in another, and the answer may need a chain of notes: a ribbon in copper goes ribbon to gold to silver to copper. Some things cannot be traded at all, because no chain of notes joins them. The stall expects 2,000 questions today, and the county show has 20,000 things.


## In hand

- **Union-find with path compression** (`UnionFindWithPathCompression`): each member points at a parent, the root names the group, and a find that walks to the root points everyone on the way straight at it. `newParents` starts everyone alone, and `circles` counts the groups.
- From the loop search and the tug of war, the queue walk that spreads out from one place along links.
- Numbers with fractions, so a rate can be multiplied along a chain.


## First try

Keep the notes as links, each with its rate in both directions. For a question about a in b, walk out from a with the queue, working out each thing's worth in units of a by multiplying the rates along the way, until b turns up. If the walk ends without b, there is no chain, and the answer is that the two cannot be traded.


## The wall

The 2,000 questions took 2,500,069 steps along notes, and 1,166 of them had no chain, so each of those walked its whole group before it could say so. On the county show's 20,000 things it took 220,228,887 steps. Every question walks again over notes the questions before it already walked, because a walk keeps nothing. Union-find would say at once whether two things are in one group, but it keeps only who the root is, not what anyone is worth.


## The turn

Let each thing keep one more number beside its parent: its worth in units of that parent. Multiplying these numbers up the parents gives a thing's worth in units of its group's root. A find does that, and path compression stores the product, so the next find is one step. A note that one a is worth r of b joins the two roots, giving a's root the worth that makes the note true. A question about a in b is then two finds: if the roots differ there is no chain, otherwise it is a's worth over b's worth. A note that disagrees with its group gives itself away the same way.


## The tool

```java
public class WeightedUnionFind {
    public static long rounds;                           // steps along rates or parents
    static long seed;

    static int next(int bound) {
        seed = seed * 6364136223846793005L + 1442695040888963407L;
        return (int) ((seed >>> 33) % bound);
    }

    // The prize stall's rate notes: things 0 to n - 1 with a hidden worth. Each new thing is usually rated
    // against one seen before, as {a, b, rate} meaning one a is worth rate b; now and then a thing starts
    // a new group of its own. The rates are true to the hidden worths.
    public static double[] worths;

    public static double[][] rateNotes(int n, long start) {
        seed = start;
        worths = new double[n];
        for (int i = 0; i < n; i++) worths[i] = 1 + next(1000);
        java.util.ArrayList<double[]> notes = new java.util.ArrayList<>();
        for (int i = 1; i < n; i++) {
            if (next(20) == 0) continue;
            int j = next(i);
            notes.add(new double[] {i, j, worths[i] / worths[j]});
        }
        for (int k = notes.size() - 1; k > 0; k--) {        // the notes arrive in no particular order
            int r = next(k + 1);
            double[] keep = notes.get(k); notes.set(k, notes.get(r)); notes.set(r, keep);
        }
        return notes.toArray(new double[0][]);
    }

    // The first try: for each question, search along the rate notes from a, multiplying rates, until b is reached.
    public static double rateBySearching(int[][] adj, double[][] rateTo, int a, int b) {
        int n = adj.length;
        double[] worthInA = new double[n];
        java.util.Arrays.fill(worthInA, -1);
        int[] queue = new int[n];
        int back = 0;
        worthInA[a] = 1;
        queue[back++] = a;
        for (int front = 0; front < back; front++) {
            int v = queue[front];
            if (v == b) return 1 / worthInA[b];
            for (int k = 0; k < adj[v].length; k++) {
                rounds++;
                int w = adj[v][k];
                if (worthInA[w] < 0) { worthInA[w] = worthInA[v] / rateTo[v][k]; queue[back++] = w; }
            }
        }
        return -1;
    }

    // Each thing's neighbours along the notes, with the rate of one v in w.
    public static Object[] rateLists(int n, double[][] notes) {
        int[] degree = new int[n];
        for (double[] e : notes) { degree[(int) e[0]]++; degree[(int) e[1]]++; }
        int[][] adj = new int[n][];
        for (int v = 0; v < n; v++) adj[v] = new int[degree[v]];
        double[][] rateTo = new double[n][];
        int[] filled = new int[n];
        for (int v = 0; v < n; v++) rateTo[v] = new double[adj[v].length];
        for (double[] e : notes) {
            int a = (int) e[0], b = (int) e[1];
            adj[a][filled[a]] = b;
            rateTo[a][filled[a]++] = e[2];
            adj[b][filled[b]] = a;
            rateTo[b][filled[b]++] = 1 / e[2];
        }
        return new Object[] {adj, rateTo};
    }

    // The tool: union-find where each thing also keeps its worth in units of its parent. Following parents
    // to the root multiplies these, giving the thing's worth in units of the root; path compression keeps
    // the product so the next find is one step.
    public static int[] parent;
    public static double[] inParent;

    public static void start(int n) {
        parent = UnionFindWithPathCompression.newParents(n);
        inParent = new double[n];
        java.util.Arrays.fill(inParent, 1.0);
    }

    public static int find(int x) {
        int root = x, len = 0;
        while (parent[root] != root) { rounds++; root = parent[root]; len++; }
        int[] path = new int[len];
        for (int v = x, k = 0; v != root; v = parent[v]) path[k++] = v;
        for (int k = len - 1; k >= 0; k--) {               // nearest the root first
            int v = path[k], p = parent[v];
            if (p != root) inParent[v] *= inParent[p];
            parent[v] = root;
        }
        return root;
    }

    // Note that one a is worth rate b. Returns false if a and b were already in one group with a different rate.
    public static boolean note(int a, int b, double rate) {
        int ra = find(a), rb = find(b);
        if (ra == rb) return Math.abs(inParent[a] / inParent[b] - rate) <= 1e-9 * rate;
        parent[ra] = rb;
        inParent[ra] = rate * inParent[b] / inParent[a];
        return true;
    }

    // What one a is worth in b, or -1 when no chain of rates joins them.
    public static double rate(int a, int b) {
        if (find(a) != find(b)) return -1;
        return inParent[a] / inParent[b];
    }

    // ---- the checks (not part of the tool)
    static boolean close(double x, double y) { return Math.abs(x - y) <= 1e-9 * Math.max(1, Math.abs(y)); }

    public static void selfCheck() {
        start(4);                                          // 0 gold, 1 silver, 2 copper, 3 ribbon
        assert note(0, 1, 3) && note(1, 2, 4) && note(3, 0, 2);
        assert close(rate(3, 2), 24) && close(rate(2, 0), 1.0 / 12) && rate(0, 0) == 1;
        assert !note(0, 2, 13) && note(0, 2, 12);
        start(3);
        assert rate(0, 1) == -1;
        double[][] notes = rateNotes(500, 3);
        start(500);
        for (double[] e : notes) assert note((int) e[0], (int) e[1], e[2]);
        Object[] lists = rateLists(500, notes);
        for (int a = 0; a < 500; a += 7)
            for (int b = 0; b < 500; b += 11) {
                double x = rate(a, b), y = rateBySearching((int[][]) lists[0], (double[][]) lists[1], a, b);
                assert (x < 0 && y < 0) || close(x, y);
                if (x > 0) assert close(x, worths[a] / worths[b]);
            }
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("checks pass");
        for (int n : new int[] {2000, 20000}) {
            double[][] notes = rateNotes(n, 2045);
            seed = 2046;
            int[][] qs = new int[n][];
            for (int i = 0; i < n; i++) qs[i] = new int[] {next(n), next(n)};
            Object[] lists = rateLists(n, notes);
            rounds = 0;
            int none = 0;
            for (int[] q : qs) if (rateBySearching((int[][]) lists[0], (double[][]) lists[1], q[0], q[1]) < 0) none++;
            long slow = rounds;
            rounds = 0;
            start(n);
            for (double[] e : notes) note((int) e[0], (int) e[1], e[2]);
            double worst = 0;
            for (int[] q : qs) {
                double r = rate(q[0], q[1]);
                if (r > 0) worst = Math.max(worst, Math.abs(r / (worths[q[0]] / worths[q[1]]) - 1));
            }
            System.out.println(n + " things, " + notes.length + " notes, " + n + " questions (" + none + " with no chain): searching "
                + slow + " steps; weighted union-find " + rounds + " steps, groups " + UnionFindWithPathCompression.circles(parent)
                + ", largest error " + (worst < 1e-12 ? "under one part in a million million" : String.valueOf(worst)));
        }
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Everyone in a group alone to start | union-find-with-path-compression | `UnionFindWithPathCompression.newParents` |
| Count the groups | union-find-with-path-compression | `UnionFindWithPathCompression.circles` |
| The stall's rate notes | new | `WeightedUnionFind.rateNotes` |
| Each thing's neighbours with their rates | new | `WeightedUnionFind.rateLists` |
| First try: search along the notes per question | new | `WeightedUnionFind.rateBySearching` |
| Parents and worths, all alone | new | `WeightedUnionFind.start` |
| Find the root, multiplying worths and compressing | new | `WeightedUnionFind.find` |
| Add a note, or catch one that disagrees | new | `WeightedUnionFind.note` |
| Read off any rate | new | `WeightedUnionFind.rate` |


## What it costs

Each note and each question is a pair of finds, nearly one step each once paths are compressed. Loading the 1,893 notes and answering 2,000 questions took 6,074 steps, against 2,500,069. On the county show, 19,013 notes and 20,000 questions took 62,217 steps, against 220,228,887, and showed 987 separate groups. Every rate read off agreed with the true one to better than one part in a million million, the small cost of multiplying fractions along chains.


## Where it came from

Keeping a value relative to the parent in a disjoint-set forest, and updating it during path compression, is a standard extension used in contests and textbooks for parity, difference and ratio constraints, with no recorded first author [label: folklore]. The forest it extends is the equivalence algorithm of Bernard Galler and Michael Fischer [label: documented] [src: Bernard Galler and Michael Fischer, An improved equivalence algorithm, Communications of the ACM, 1964].


## Unlocked

- LC 399 Evaluate Division · anchor
- LC 2307 Check for Contradictions in Equations · anchor
- LC 3887 Incremental Even-Weighted Cycle Queries · constraint


## The hook

The fair packs up, and the rangers are back at their map of the park: a grid of squares, each with a time to cross it, scrub slow and trail fast. A ranger at the gate wants the quickest way to the far corner. The grid is a graph whose links come from the squares themselves, and Dijkstra's heap settles places in order of time. Does it work square by square, and what changes when the cost lives in the squares?
