<!-- V1 · 2026-12-23 16:16 CST -->
# B-message-passing · Message passing on graphs

Layer 4 · level 5 · keep or derive: DERIVE

## The pressure

B-convolution needs a grid: every place has the same eight neighbours in the same order. A molecule, a road map or a list of who follows whom has nodes with any number of neighbours and no order among them, so there is no window to slide. B-mlp on a whole graph would need a fixed size and a fixed order of nodes.

## The block

**Picture.** Every node holds a short vector. In one round each node adds up the vectors of its neighbours, adds its own, and passes the total through one small shared network. After k rounds a node's vector carries news from every node at most k edges away.

**Rule.** `m_v = Σ_u a[v][u] · h_u` and `h_v' = F(h_v + m_v)`, where `a` is the (n × n) adjacency matrix (1 when u sends to v), `h` holds one d-vector per node (n × d) and F is one B-mlp shared by every node. For one feature f at a time, the messages are A-matrix-as-map: the column of feature f times the matrix `a`.

**Cost.** One round: `2·e·d` additions for the messages of e undirected edges, plus one pass of F per node. Knobs: those of F only, whatever the size of the graph.

**Breaks when.** Two nodes whose neighbourhoods look the same at every depth get the same vector, so no number of rounds can tell them apart; and news from a node k edges away needs k rounds, so a program can count the rounds until a mark reaches the far end of a chain.

**Unlocks.** none yet.

## Logic, Fact and Story

**Logic** Derive it from the needs. A sum does not change when its terms are put in another order, so `m_v` is the same however the neighbours are listed; renumbering the nodes only renumbers the outputs. Because F is shared, one set of knobs serves a node with two neighbours and a node with twenty. One round lets news cross one edge, so after k rounds `h_v` depends on exactly the nodes within k edges (`reach`), the graph version of a widening window.

**Fact** F-S1-048 (as of 2026-12-23): the 2017 paper below.

**Story** [label: documented] In April 2017 Gilmer, Schoenholz, Riley, Vinyals and Dahl showed that several neural models for molecules were one scheme, which they called message passing neural networks, and reported the best results on a benchmark of molecular properties (F-S1-048). Graph networks are older; this paper gave the family one name. [src: src-gilmer-2017]

## In numbers

On a chain of five nodes, a mark placed on the first node reaches the last after four rounds and not before. On a chain of 10 nodes the two ends need `10 − 1 = 9` rounds to see each other (DR-L4a-007). A graph of 10 edges with vectors of 16 numbers costs `2 · 10 · 16 = 320` additions per round to form the messages (DR-L4a-008).

## In code

`messagePassing` is one round; `rounds` repeats it; `reach` spreads a mark to show which nodes can matter; `messageAdds` is the count above.

Uses: `MatrixAsMap`, `Mlp`

```java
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
```

## On the shelf

No PyTorch module for it: `torch.sparse.mm` multiplies a sparse adjacency matrix by the (n × d) node matrix, which forms every message sum at once.

## Referee

none: cited
