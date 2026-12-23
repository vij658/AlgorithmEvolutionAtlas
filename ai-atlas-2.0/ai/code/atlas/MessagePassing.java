// V1 · 2026-12-23 16:15 CST
package atlas;

/** Each node of a graph updates from the sum of its neighbours. */
public class MessagePassing {
    /** One round. a is the (n × n) adjacency matrix (a[v][u] = 1
     *  when u sends to v), h holds one d-vector per node (n × d).
     *  Node v gets m_v = Σ_u a[v][u] · h_u, then its new vector
     *  is the B-mlp F(h_v + m_v); F is shared by every node. */
    public static double[][] messagePassing(double[][] a,
            double[][] h, String kind, double[][][] w, double[][] b) {
        int n = h.length, dim = h[0].length;
        double[][] sum = new double[n][dim];
        for (int f = 0; f < dim; f++) {
            double[] column = new double[n];
            for (int v = 0; v < n; v++) {
                column[v] = h[v][f];
            }
            // feature f of every message at once: A times column f
            double[] m = MatrixAsMap.matrixAsMap(a, column);
            for (int v = 0; v < n; v++) {
                sum[v][f] = h[v][f] + m[v];
            }
        }
        double[][] out = new double[n][];
        for (int v = 0; v < n; v++) {
            out[v] = Mlp.mlp(kind, w, b, sum[v]);
        }
        return out;
    }

    /** Rounds in turn, with the same F each round. */
    public static double[][] rounds(double[][] a, double[][] h,
            String kind, double[][][] w, double[][] b, int k) {
        for (int r = 0; r < k; r++) {
            h = messagePassing(a, h, kind, w, b);
        }
        return h;
    }

    /** The nodes whose start vector can reach v in k rounds:
     *  those at most k edges away, found by spreading a mark. */
    public static boolean[] reach(double[][] a, int v, int k) {
        boolean[] seen = new boolean[a.length];
        seen[v] = true;
        for (int r = 0; r < k; r++) {
            boolean[] next = seen.clone();
            for (int x = 0; x < a.length; x++) {
                for (int u = 0; u < a.length; u++) {
                    if (seen[x] && a[x][u] != 0) {
                        next[u] = true;
                    }
                }
            }
            seen = next;
        }
        return seen;
    }

    /** Additions to form every message sum of one round: each of
     *  the e undirected edges carries d numbers both ways. */
    public static long messageAdds(long edges, long d) {
        return 2 * edges * d;
    }
}
