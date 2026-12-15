---
stop: bridges-in-graph
title: Bridges in graph
class: BridgesInGraph
builds_on: stack
ideas: I-A0335 I-A0342
borrows: Arrays, ArrayList, List
status: draft
date: 2026-12-15
---

## The scene

The fair's power cables join 2,000 stalls in a web of 2,999 cables. The electrician worries about single points of failure: a cable is critical if cutting it leaves some stalls without power, because no other path joins the two sides. The city market has 200,000 stalls and almost 300,000 cables. The same electrician also maps one-way paths between 100,000 stalls of the night market, where the question is which stalls can all reach each other and get back again.


## In hand

- **Stack** (`StopStack`): a row of boxes touched at one end only; `newStack`, `push`, `pop`, `peek` and `isEmpty` let a walk in depth keep its own trail instead of calling itself.
- Through it, the **linked node** (`LinkedNode`), **recursion** (`Recursion`) and the **direct address table** (`DirectAddressTable`).


## First try

Cut each cable in turn. Start at one of its ends and walk the web without that cable, marking every stall reached. If the other end is never reached, the cable was critical. Over the 2,999 cables of the fair this finds 409 critical cables, and it cannot be wrong, because it tries the very thing the electrician fears.


## The wall

Every cut walks the whole web again: 17,987,491 looks for the fair's cables. The work is the number of cables times the size of the web, so the city's 300,000 cables would need tens of billions of looks. Nearly every walk retraces the same stalls, and the walks learn nothing from each other about which parts of the web are tied together by loops.


## The turn

Walk the web once, in depth, numbering stalls in the order the walk reaches them. For each stall v keep low[v]: the smallest number that v's part of the walk can reach by one cable leading back up. When v is finished, pass its low up to its parent. The cable from the parent is critical exactly when low[v] is larger than the parent's number, because nothing below v climbs back above it. For one-way paths, keep a second stack of stalls whose group is still open; a stall whose low equals its own number closes a group.


## The tool

```java
public class BridgesInGraph {
    public static long steps;                            // cables or stalls looked at
    static long seed;

    static int next(int bound) {
        seed = seed * 6364136223846793005L + 1442695040888963407L;
        return (int) ((seed >>> 33) % bound);
    }

    // The power web: each new stall is cabled to an earlier one, then extra cables join random pairs.
    public static int[][] web(int stalls, int extra, long start) {
        seed = start;
        int[][] c = new int[stalls - 1 + extra][];
        for (int i = 1; i < stalls; i++) c[i - 1] = new int[] {next(i), i};
        for (int k = 0; k < extra; k++) c[stalls - 1 + k] = new int[] {next(stalls), next(stalls)};
        return c;
    }

    // For each stall, the cables at it: ends[first[v] .. first[v + 1]) as cable numbers.
    public static int[] firstAt(int n, int[][] cables, boolean bothWays) {
        int[] first = new int[n + 1];
        for (int[] c : cables) { first[c[0] + 1]++; if (bothWays) first[c[1] + 1]++; }
        for (int v = 0; v < n; v++) first[v + 1] += first[v];
        return first;
    }

    public static int[] cablesAt(int n, int[][] cables, int[] first, boolean bothWays) {
        int[] fill = first.clone(), at = new int[first[n]];
        for (int i = 0; i < cables.length; i++) {
            at[fill[cables[i][0]]++] = i;
            if (bothWays) at[fill[cables[i][1]]++] = i;
        }
        return at;
    }

    static int other(int[] cable, int v) { return cable[0] == v ? cable[1] : cable[0]; }

    // The first try: cut each cable in turn and walk from one end, without it, to see if the other end
    // still has power.
    public static int byCutting(int n, int[][] cables) {
        int[] first = firstAt(n, cables, true), at = cablesAt(n, cables, first, true);
        int critical = 0;
        boolean[] seen = new boolean[n];
        int[] todo = StopStack.newStack(n);
        for (int cut = 0; cut < cables.length; cut++) {
            java.util.Arrays.fill(seen, false);
            StopStack.push(todo, cables[cut][0]);
            seen[cables[cut][0]] = true;
            while (!StopStack.isEmpty(todo)) {
                int v = StopStack.pop(todo);
                for (int k = first[v]; k < first[v + 1]; k++) {
                    steps++;
                    int e = at[k], w = other(cables[e], v);
                    if (e != cut && !seen[w]) { seen[w] = true; StopStack.push(todo, w); }
                }
            }
            if (!seen[cables[cut][1]]) critical++;
        }
        return critical;
    }

    // The turn: one walk in depth. Number the stalls in the order the walk reaches them, and let low[v]
    // be the smallest number reachable from v's part of the walk using one cable that leads back up. When
    // v is finished, the cable from its parent is critical exactly when low[v] is larger than the
    // parent's number: nothing below v climbs back above it. A stack replaces the calls.
    public static boolean[] critical(int n, int[][] cables) {
        int[] first = firstAt(n, cables, true), at = cablesAt(n, cables, first, true);
        int[] order = new int[n], low = new int[n], next = first.clone(), via = new int[n];
        java.util.Arrays.fill(order, -1);
        boolean[] bridge = new boolean[cables.length];
        int counter = 0;
        int[] walk = StopStack.newStack(n);
        for (int root = 0; root < n; root++) {
            if (order[root] >= 0) continue;
            order[root] = low[root] = counter++;
            via[root] = -1;
            StopStack.push(walk, root);
            while (!StopStack.isEmpty(walk)) {
                int v = StopStack.peek(walk);
                if (next[v] < first[v + 1]) {
                    int e = at[next[v]++];
                    steps++;
                    if (e == via[v]) continue;
                    int w = other(cables[e], v);
                    if (order[w] < 0) { order[w] = low[w] = counter++; via[w] = e; StopStack.push(walk, w); }
                    else low[v] = Math.min(low[v], order[w]);
                } else {
                    StopStack.pop(walk);
                    if (via[v] >= 0) {
                        int p = other(cables[via[v]], v);
                        low[p] = Math.min(low[p], low[v]);
                        if (low[v] > order[p]) bridge[via[v]] = true;
                    }
                }
            }
        }
        return bridge;
    }

    // Critical Connections in a Network.
    public static java.util.List<int[]> criticalConnections(int n, int[][] connections) {
        boolean[] b = critical(n, connections);
        java.util.List<int[]> out = new java.util.ArrayList<>();
        for (int i = 0; i < b.length; i++) if (b[i]) out.add(connections[i]);
        return out;
    }

    // Tarjan's groups for one-way paths: the same walk on arrows, with a second stack of stalls whose group
    // is still open. A stall whose low equals its own number closes a group: pop down to it.
    public static int[] groups(int n, int[][] arrows) {
        int[] first = firstAt(n, arrows, false), at = cablesAt(n, arrows, first, false);
        int[] order = new int[n], low = new int[n], next = first.clone(), group = new int[n];
        java.util.Arrays.fill(order, -1);
        boolean[] open = new boolean[n];
        int counter = 0, count = 0;
        int[] walk = StopStack.newStack(n), waiting = StopStack.newStack(n);
        for (int root = 0; root < n; root++) {
            if (order[root] >= 0) continue;
            order[root] = low[root] = counter++;
            StopStack.push(walk, root);
            StopStack.push(waiting, root);
            open[root] = true;
            while (!StopStack.isEmpty(walk)) {
                int v = StopStack.peek(walk);
                if (next[v] < first[v + 1]) {
                    int w = arrows[at[next[v]++]][1];
                    steps++;
                    if (order[w] < 0) {
                        order[w] = low[w] = counter++;
                        StopStack.push(walk, w);
                        StopStack.push(waiting, w);
                        open[w] = true;
                    } else if (open[w]) low[v] = Math.min(low[v], order[w]);
                } else {
                    StopStack.pop(walk);
                    if (!StopStack.isEmpty(walk)) { int p = StopStack.peek(walk); low[p] = Math.min(low[p], low[v]); }
                    if (low[v] == order[v]) {
                        int w;
                        do { w = StopStack.pop(waiting); open[w] = false; group[w] = count; } while (w != v);
                        count++;
                    }
                }
            }
        }
        return group;
    }

    public static int groupCount(int[] group) {
        int most = -1;
        for (int g : group) most = Math.max(most, g);
        return most + 1;
    }

    // ---- the checks (not part of the tool)
    static boolean[][] reach(int n, int[][] arrows) {
        boolean[][] r = new boolean[n][n];
        for (int i = 0; i < n; i++) r[i][i] = true;
        for (int[] a : arrows) r[a[0]][a[1]] = true;
        for (int k = 0; k < n; k++) for (int i = 0; i < n; i++) if (r[i][k]) for (int j = 0; j < n; j++) if (r[k][j]) r[i][j] = true;
        return r;
    }

    public static void selfCheck() {
        java.util.List<int[]> c = criticalConnections(4, new int[][] {{0, 1}, {1, 2}, {2, 0}, {1, 3}});
        assert c.size() == 1 && c.get(0)[0] == 1 && c.get(0)[1] == 3;
        assert criticalConnections(2, new int[][] {{0, 1}}).size() == 1;
        assert criticalConnections(2, new int[][] {{0, 1}, {0, 1}}).size() == 0;
        for (long s = 1; s <= 40; s++) {
            int n = 3 + (int) (s % 25);
            int[][] w = web(n, (int) (s % 9), s);
            int count = 0;
            for (boolean b : critical(n, w)) if (b) count++;
            assert count == byCutting(n, w);
            int[][] arrows = new int[2 * n][];
            for (int i = 0; i < arrows.length; i++) arrows[i] = new int[] {next(n), next(n)};
            int[] g = groups(n, arrows);
            boolean[][] r = reach(n, arrows);
            for (int a = 0; a < n; a++) for (int b = 0; b < n; b++) assert (g[a] == g[b]) == (r[a][b] && r[b][a]);
        }
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("checks pass");
        int[][] fair = web(2000, 1000, 2111);
        steps = 0;
        int cut = byCutting(2000, fair);
        long cutSteps = steps;
        steps = 0;
        int found = 0;
        for (boolean b : critical(2000, fair)) if (b) found++;
        System.out.println("2000 stalls, " + fair.length + " cables: cutting each " + cut + " critical after " + cutSteps
            + " looks; one walk " + found + " after " + steps + " looks");
        int[][] city = web(200_000, 100_000, 2112);
        steps = 0;
        found = 0;
        for (boolean b : critical(200_000, city)) if (b) found++;
        System.out.println("200000 stalls, " + city.length + " cables: " + found + " critical after " + steps + " looks");
        int[][] paths = new int[300_000][];
        for (int i = 0; i < paths.length; i++) paths[i] = new int[] {next(100_000), next(100_000)};
        steps = 0;
        int[] g = groups(100_000, paths);
        int[] size = new int[groupCount(g)];
        for (int x : g) size[x]++;
        int largest = 0;
        for (int x : size) largest = Math.max(largest, x);
        System.out.println("100000 stalls, 300000 one-way paths: " + size.length + " groups, the largest " + largest
            + " stalls, after " + steps + " looks");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| A new stack | stack | `StopStack.newStack` |
| Push a stall | stack | `StopStack.push` |
| Pop a stall | stack | `StopStack.pop` |
| The stall on top | stack | `StopStack.peek` |
| Is the stack empty | stack | `StopStack.isEmpty` |
| The power web | new | `BridgesInGraph.web` |
| Where each stall's cables begin | new | `BridgesInGraph.firstAt` |
| The cables at each stall | new | `BridgesInGraph.cablesAt` |
| First try: cut each cable and walk | new | `BridgesInGraph.byCutting` |
| One walk with low numbers | new | `BridgesInGraph.critical` |
| Critical Connections in a Network | new | `BridgesInGraph.criticalConnections` |
| Groups that reach each other, one way | new | `BridgesInGraph.groups` |
| How many groups | new | `BridgesInGraph.groupCount` |


## What it costs

One walk found the same 409 critical cables in 5,998 looks, against 17,987,491 for cutting each in turn: each cable is looked at once from each end. The city's 299,999 cables took 599,998 looks and 42,023 are critical. The night market's 300,000 one-way paths took 300,000 looks and gave 11,542 groups, the largest with 88,459 stalls. The stacks replace calls, so a web as deep as the city's runs without running out of stack.


## Where it came from

Robert Tarjan set out the walk in depth with low numbers for finding connected parts of graphs, including the strongly connected groups of a directed graph [label: documented] [src: R. E. Tarjan, Depth-first search and linear graph algorithms, SIAM Journal on Computing 1(2), 1972].

He also gave a short method for the bridges themselves [label: documented] [src: R. E. Tarjan, A note on finding the bridges of a graph, Information Processing Letters 2(6), 1974].


## Unlocked

- LC 1192 Critical Connections in a Network · anchor
- LC 3383 Minimum Runes to Add to Cast Spell · constraint


## The hook

For the closing night the electrician has 20 generators and can switch on any set of them. Each set gives a different power and a different noise, and the fair wants the quietest set that gives enough power. A set is a yes or no for each generator, so there are 1,048,576 sets. How can every set be listed, one after another, without missing any or writing nested loops twenty deep?
