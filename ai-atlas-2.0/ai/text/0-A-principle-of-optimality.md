<!-- V1 · 2026-12-23 14:19 CST -->
# A-principle-of-optimality · Tails of best paths are best

Axiom · family machine · keep or derive: KEEP

## The statement

Take a cheapest path from A to D that passes through C. The part from C to D must itself be a cheapest path from C to D. If it were not, you could cut it out, splice in the cheaper one, and get a cheaper path from A, which is impossible. So the cheapest cost from a node is built from the cheapest costs of its neighbours:

```
cost(D) = 0
cost(u) = min over edges u → v of ( w(u, v) + cost(v) )
```

This is what lets a big problem be solved from solved smaller ones. It needs a cost that adds up along the path; for a cost that does not add up, it can fail.

## Why it needs nothing earlier

The proof is the splice argument above: it uses only that path costs are sums of edge costs and that a sum shrinks when one part shrinks. No idea of this book is needed.

## The proof or the check

The splice argument is the proof. The referee checks it by brute force on 2000 seeded graphs of 2 to 6 nodes with weights from 1 to 9, listing all 30599 simple paths:

- the costs built from neighbours equal the brute-force cheapest cost from every node;
- every tail of every cheapest path is a cheapest path from where it starts.

A small example: A → B costs 1, A → C costs 4, B → D costs 9, C → D costs 2. Solving from the end gives cost(D) = 0, cost(C) = 2, cost(B) = 9, cost(A) = min(1 + 9, 4 + 2) = 6, along A, C, D. Grabbing the cheapest first step, as a greedy walk does, goes to B and pays 1 + 9 = 10. Across the test graphs, greedy paid more than the cheapest from 2639 starting nodes.

The check can fail. With a cost that does not add up, the distance of a path's total from 12, there were 3258 best paths whose tail was not best from where it starts.

## Story

[label: folklore] Richard Bellman worked out this principle at the RAND Corporation in the 1950s. He later said he chose the name dynamic programming because it sounded impressive and hid that the work was mathematics.

## The code

```java
package atlas;

/**
 * A-principle-of-optimality: every tail of a cheapest path is a cheapest path, so the cheapest cost from each
 * node can be built from the cheapest costs of its neighbours. NONE marks a missing edge; weights are not negative.
 */
public class PrincipleOfOptimality {
    public static final long NONE = Long.MAX_VALUE / 4;

    /**
     * The cheapest cost from every node to target: start with 0 at the target, then let each node take the best
     * of (edge cost + its neighbour's cheapest cost); n - 1 rounds are enough for paths of up to n - 1 edges.
     */
    public static long[] principleOfOptimality(long[][] w, int target) {
        int n = w.length;
        long[] cost = new long[n];
        java.util.Arrays.fill(cost, NONE);
        cost[target] = 0;
        for (int round = 1; round < n; round++) {
            long[] next = cost.clone();
            for (int u = 0; u < n; u++) {
                for (int v = 0; v < n; v++) {
                    if (w[u][v] < NONE && cost[v] < NONE && w[u][v] + cost[v] < next[u]) {
                        next[u] = w[u][v] + cost[v];
                    }
                }
            }
            cost = next;
        }
        return cost;
    }

    /** Follow the cheapest choices from start to target: a cheapest path, read off the solved costs. */
    public static int[] cheapestPath(long[][] w, long[] cost, int start, int target) {
        int n = w.length;
        int[] path = new int[n];
        int len = 0, u = start;
        path[len++] = u;
        while (u != target && cost[u] < NONE) {
            for (int v = 0; v < n; v++) {
                if (v != u && w[u][v] < NONE && cost[v] < NONE && w[u][v] + cost[v] == cost[u]) {
                    u = v;
                    break;
                }
            }
            path[len++] = u;
        }
        return java.util.Arrays.copyOf(path, len);
    }
}
```

## Referee

`AxPrincipleOfOptimality`: lists every simple path of 2000 small seeded graphs. It checks the built costs against brute force, every tail of every cheapest path, the path read off the costs, that a non-additive cost breaks the tail property, and that greedy is beaten.
