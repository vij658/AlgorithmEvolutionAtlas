---
stop: cycle-detection-undirected
title: Cycle detection (undirected)
class: CycleDetectionUndirected
builds_on: linked-node stack
ideas: I-A0279 I-A0269
borrows: Arrays, HashSet
status: draft
date: 2026-12-15
---

## The scene

The council has redrawn the fair's footpaths for next season: 2,000 stalls, and 2,000 paths, laid outward from the gate one at a time. The two-walk trick for the fun run only works if the paths have no loops, and a map with as many paths as stalls must have at least one. The organisers want to know which path closes a loop, and which stalls lie on it, so that one path can be left as grass. The county show has 20,000 stalls and the same question.


## In hand

- **Linked node** (`LinkedNode`): stalls and paths as a row of rows (`LinkedNode.joined`), and the walk that marks every stall it reaches.
- **Stack** (`StopStack`): a row touched at one end, with `push`, `pop` and `isEmpty`, so a search can always go on from the stall it reached last.
- From the tree diameter stop, the fact that a loop-free map of n stalls has exactly n minus 1 paths.


## First try

Lay the paths in the council's order. Before laying each one, walk from one of its ends along the paths already laid. If the walk reaches the other end, the two ends are already joined, so the new path closes a loop: that is the path to leave out. If not, lay it and go on to the next.


## The wall

It finds the right path, number 1,999 on the 2,000-stall map, but every walk retraces the whole map laid so far, because the paths grow outward from the gate and each walk starts from a stall already on it. That took 3,998,000 looks. On the county show's 20,000 stalls it took 399,980,000: ten times the stalls, a hundred times the work. Nearly every walk ends with no loop found, and all of it is done again for the next path.


## The turn

Search the finished map once instead. Keep a stack of stalls to go on from, and give each stall, when first reached, a mark naming the stall it was reached from. Taking a stall off the stack, look along each of its paths. The path back to where it came from is not news, so skip it. Any other path to a stall already marked means that stall can be reached two different ways: the map has a loop. Walk back from both ends of that path along the marks until the two trails meet, and the trails plus the path are the loop.


## The tool

```java
public class CycleDetectionUndirected {
    public static long rounds;                           // links looked at
    static long seed;

    static int next(int bound) {
        seed = seed * 6364136223846793005L + 1442695040888963407L;
        return (int) ((seed >>> 33) % bound);
    }

    // The council's map: a loop-free set of paths over all stalls, laid outward from the gate at stall 0,
    // then extra new paths between two stalls not already joined directly. Each extra path closes a loop.
    public static int[][] councilMap(int stalls, int extra, long start) {
        seed = start;
        int[][] links = new int[stalls - 1 + extra][];
        java.util.HashSet<Long> laid = new java.util.HashSet<>();
        for (int i = 1; i < stalls; i++) {
            int j = i - 1 - next(Math.min(i, 8));
            links[i - 1] = new int[] {j, i};               // laid outward from the gate: j is already on the map
            laid.add((long) Math.min(i, j) * stalls + Math.max(i, j));
        }
        int made = stalls - 1;
        while (made < links.length) {
            int a = next(stalls), b = next(stalls);
            if (a == b || !laid.add((long) Math.min(a, b) * stalls + Math.max(a, b))) continue;
            links[made++] = new int[] {a, b};
        }
        return links;
    }

    // The first try: lay the paths one at a time, and before each one, walk from one end along the paths
    // already laid to see if the other end is reached. If it is, this path closes a loop.
    public static int firstLoopPathByWalking(int n, int[][] links) {
        int[][] laid = new int[n][4];
        int[] count = new int[n], seen = new int[n], queue = new int[n];
        java.util.Arrays.fill(seen, -1);
        for (int k = 0; k < links.length; k++) {
            int a = links[k][0], b = links[k][1];
            int back = 0;                                // seen[x] == k marks x as reached in this walk
            queue[back++] = a;
            seen[a] = k;
            for (int front = 0; front < back; front++) {
                int v = queue[front];
                for (int i = 0; i < count[v]; i++) {
                    rounds++;
                    int w = laid[v][i];
                    if (seen[w] != k) { seen[w] = k; queue[back++] = w; }
                }
            }
            if (seen[b] == k) return k;
            if (count[a] == laid[a].length) laid[a] = java.util.Arrays.copyOf(laid[a], count[a] * 2);
            if (count[b] == laid[b].length) laid[b] = java.util.Arrays.copyOf(laid[b], count[b] * 2);
            laid[a][count[a]++] = b;
            laid[b][count[b]++] = a;
        }
        return -1;
    }

    // The tool: one search with a stack. Each stall is marked when first reached and remembers the stall it
    // was reached from. A link to a marked stall other than that one closes a loop. Returns the stalls of the
    // first loop found, in order around it, or null when there is none.
    public static int[] findLoop(int[][] adj) {
        int n = adj.length;
        int[] from = new int[n];
        java.util.Arrays.fill(from, -2);
        int[] stack = StopStack.newStack(n);
        for (int s = 0; s < n; s++) {
            if (from[s] != -2) continue;
            from[s] = -1;
            StopStack.push(stack, s);
            while (!StopStack.isEmpty(stack)) {
                int v = StopStack.pop(stack);
                for (int w : adj[v]) {
                    rounds++;
                    if (w == from[v]) continue;
                    if (from[w] != -2) return loopThrough(from, v, w);
                    from[w] = v;
                    StopStack.push(stack, w);
                }
            }
        }
        return null;
    }

    // Walk back from both ends of the closing link until the two trails meet; the two trails and the link form the loop.
    static int[] loopThrough(int[] from, int v, int w) {
        java.util.HashSet<Integer> upFromV = new java.util.HashSet<>();
        for (int x = v; x != -1; x = from[x]) upFromV.add(x);
        int meet = w;
        while (!upFromV.contains(meet)) meet = from[meet];
        int lenV = 0, lenW = 0;
        for (int x = v; x != meet; x = from[x]) lenV++;
        for (int x = w; x != meet; x = from[x]) lenW++;
        int[] loop = new int[lenV + lenW + 1];
        int k = 0;
        for (int x = v; x != meet; x = from[x]) loop[k++] = x;
        loop[k++] = meet;
        int at = loop.length - 1;
        for (int x = w; x != meet; x = from[x]) loop[at--] = x;
        return loop;
    }

    // A map is one tree exactly when it has one path fewer than stalls, no loop, and reaches every stall.
    public static boolean isOneTree(int n, int[][] links) {
        if (links.length != n - 1) return false;
        int[][] adj = LinkedNode.joined(n, links);
        if (findLoop(adj) != null) return false;
        int[] seen = new int[n], stack = StopStack.newStack(n);
        seen[0] = 1;
        StopStack.push(stack, 0);
        int reached = 1;
        while (!StopStack.isEmpty(stack)) for (int w : adj[StopStack.pop(stack)]) if (seen[w] == 0) { seen[w] = 1; reached++; StopStack.push(stack, w); }
        return reached == n;
    }

    // ---- the checks (not part of the tool)
    static boolean isLoop(int[][] adj, int[] loop) {
        if (loop.length < 3) return false;
        for (int i = 0; i < loop.length; i++) {
            int a = loop[i], b = loop[(i + 1) % loop.length];
            boolean joinedAB = false;
            for (int w : adj[a]) if (w == b) joinedAB = true;
            if (!joinedAB) return false;
        }
        java.util.HashSet<Integer> once = new java.util.HashSet<>();
        for (int x : loop) once.add(x);
        return once.size() == loop.length;
    }

    public static void selfCheck() {
        int[][] square = LinkedNode.joined(5, new int[][] {{0, 1}, {1, 2}, {2, 3}, {3, 0}, {3, 4}});
        int[] loop = findLoop(square);
        assert loop != null && loop.length == 4 && isLoop(square, loop);
        assert findLoop(LinkedNode.joined(4, new int[][] {{0, 1}, {1, 2}, {1, 3}})) == null;
        assert isOneTree(4, new int[][] {{0, 1}, {1, 2}, {1, 3}});
        assert !isOneTree(4, new int[][] {{0, 1}, {1, 2}, {2, 0}});
        assert !isOneTree(5, new int[][] {{0, 1}, {1, 2}, {2, 0}, {3, 4}});
        int[][] links = councilMap(500, 1, 11);
        int k = firstLoopPathByWalking(500, links);
        assert k >= 0 && findLoop(LinkedNode.joined(500, java.util.Arrays.copyOf(links, k))) == null;
        assert findLoop(LinkedNode.joined(500, java.util.Arrays.copyOf(links, k + 1))) != null;
        int[][] adj = LinkedNode.joined(500, links);
        assert isLoop(adj, findLoop(adj));
        assert findLoop(LinkedNode.joined(500, councilMap(500, 0, 11))) == null;
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("checks pass");
        for (int n : new int[] {2000, 20000}) {
            int[][] links = councilMap(n, 1, 2035);
            rounds = 0;
            int k = firstLoopPathByWalking(n, links);
            long walkLooks = rounds;
            rounds = 0;
            int[] loop = findLoop(LinkedNode.joined(n, links));
            System.out.println(n + " stalls, " + links.length + " paths: walking finds path " + k + " (" + walkLooks
                + " looks), one search finds a loop of " + loop.length + " stalls (" + rounds + " looks)");
        }
        int n = 1_000_000;
        int[][] tree = councilMap(n, 0, 2036);
        rounds = 0;
        int[] none = findLoop(LinkedNode.joined(n, tree));
        System.out.println(n + " stalls, no extra path: " + (none == null ? "no loop" : "loop") + " (" + rounds + " looks), one tree " + isOneTree(n, tree));
        int[][] more = councilMap(n, 3, 2036);
        rounds = 0;
        int[] loop = findLoop(LinkedNode.joined(n, more));
        System.out.println(n + " stalls, 3 extra paths: loop of " + loop.length + " stalls (" + rounds + " looks)");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Stalls and paths as a row of rows | linked-node | `LinkedNode.joined` |
| A row to go on from, touched at one end | stack | `StopStack.newStack` |
| Put a stall on the stack | stack | `StopStack.push` |
| Take the last stall off | stack | `StopStack.pop` |
| Is anything left to search | stack | `StopStack.isEmpty` |
| The council's map | new | `CycleDetectionUndirected.councilMap` |
| First try: walk before laying each path | new | `CycleDetectionUndirected.firstLoopPathByWalking` |
| One search that stops at the first loop | new | `CycleDetectionUndirected.findLoop` |
| Is the map exactly one tree | new | `CycleDetectionUndirected.isOneTree` |


## What it costs

One search looks at each path at most twice, so the work is about the stalls plus twice the paths, and it often stops early. The 2,000-stall map took 3,470 looks and found a loop of 14 stalls. The county map took 13,060 looks for a loop of 564 stalls, against 399,980,000 by walking. A state map of a million stalls with no extra path took 1,999,998 looks to confirm there is no loop, and with three extra paths 1,442,058 looks to find a loop of 59,887 stalls. When paths arrive one at a time and each must be judged as it comes, a different tool, groups of stalls that merge as paths join them, answers each path almost at once.


## Where it came from

Searching a graph and noting an edge that leads back to a stall already reached is part of depth-first search as Robert Tarjan set it out for graph problems in 1972 [label: documented] [src: Robert Tarjan, Depth-first search and linear graph algorithms, SIAM Journal on Computing, 1972]. The rule that a path joining two stalls already in one group closes a loop is the use of the disjoint-set forest of Bernard Galler and Michael Fischer [label: documented] [src: Bernard Galler and Michael Fischer, An improved equivalence algorithm, Communications of the ACM, 1964].


## Unlocked

- LC 1559 Detect Cycles in 2D Grid · anchor
- LC 3991 Sort Array Using Prefix Reversals · structure
- LC 4047 Minimum Operations to Make XOR of All Elements Zero · structure
- LC 261 Graph Valid Tree · constraint
- LC 1579 Remove Max Number of Edges to Keep Graph Fully Traversable · constraint
- LC 2204 Distance to a Cycle in Undirected Graph · combo


## The hook

The fair's volunteers signed up online, and many signed up more than once, under different email addresses. Any two sign-ups that share an address are the same person. The volunteer list has 30,000 sign-ups, and the organisers want one entry per person with all of that person's addresses. Groups that merge whenever two sign-ups share an address sound like the right tool. How do you keep them?
