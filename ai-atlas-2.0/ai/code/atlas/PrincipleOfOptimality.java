// V1 · 2026-12-23 14:19 CST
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
