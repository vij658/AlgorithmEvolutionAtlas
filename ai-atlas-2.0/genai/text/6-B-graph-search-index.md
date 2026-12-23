<!-- V2 · 2026-12-23 15:36 CST -->
# B-graph-search-index · Walking a graph of neighbours

Layer 6 · level 10 · keep or derive: DERIVE

## The pressure

Clusters have hard walls. A query near a wall has close vectors on the other side, and opening more lists to catch them brings back the cost that clusters saved.

## The block

**Picture.** Join each vector to its nearest neighbours. Start somewhere, look at the neighbours, move to the one closest to the query, and repeat until nothing in hand leads closer.

**Rule.** `keep the w best points seen; open the best one not yet opened and score its unseen neighbours; stop when all w are opened; return the best k` (w ≥ k).

**Cost.** about (points opened) × (links each) × d; the links take memory on top of the vectors. Building links by exact search, as here, costs N²·d.

**Breaks when.** no path of links leads from the entry to the answer, or the walk settles in a pocket whose neighbours are all worse than what it holds.

**Unlocks.** none yet.

## Logic, Fact and Story

**Logic** Exact search scores everything because it knows nothing about which vectors lie together. Links between near vectors (found once, by B-brute-force-search) record that, so a walk can skip the rest. With w = 1 it is a plain greedy climb that stops at the first point with no better neighbour; a wider w keeps other routes open. Only near links mean many short hops. Adding a few long links, or layers of sparser graphs, shortens the way; this class has neither.

**Fact** as of 2026-12-23, F-S2-004: HNSW stacks proximity graphs over nested subsets of the points and searches from the top layer down.

**Story** [label: documented] Malkov and Yashunin proposed the layered graph called HNSW and argued that its search grows with the logarithm of the number of points [src: src-malkov-2016].

## In numbers

1000 points evenly round a circle, each linked to two on each side, entry at 0°, query opposite: the climb moves two places at a time and needs 250 hops (drill DR-L6a-007). Two bunches of three points with no link between them: from the first bunch, a query at the second is answered from the first.

## In code

Uses: `BruteForceSearch`, `PassageEmbedding`

```java
package atlas;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

/** Link each vector to its nearest ones; a query walks the links, always from the best point not yet opened. */
public class GraphSearchIndex {
    /** Each vector is linked to its m nearest others, and every link runs both ways. */
    public static List<TreeSet<Integer>> links(double[][] v, int m) {
        List<TreeSet<Integer>> out = new ArrayList<>();
        for (int i = 0; i < v.length; i++) {
            out.add(new TreeSet<>());
        }
        for (int i = 0; i < v.length; i++) {
            int added = 0;
            for (int j : BruteForceSearch.bruteForceSearch(v, v[i], m + 1)) {
                if (j != i && added < m) {
                    out.get(i).add(j);
                    out.get(j).add(i);
                    added++;
                }
            }
        }
        return out;
    }

    /** Keeps the width best points seen; stops when all of them have been opened. */
    public static int[] graphSearchIndex(double[][] v, List<TreeSet<Integer>> links, double[] query, int k,
            int width, int entry) {
        List<Integer> best = new ArrayList<>(List.of(entry));
        boolean[] seen = new boolean[v.length];
        boolean[] opened = new boolean[v.length];
        seen[entry] = true;
        for (int at = entry; at >= 0;) {
            opened[at] = true;
            for (int j : links.get(at)) {
                if (!seen[j]) {
                    seen[j] = true;
                    best.add(j);
                }
            }
            best.sort((a, b) -> {
                int byScore = Double.compare(PassageEmbedding.dot(query, v[b]), PassageEmbedding.dot(query, v[a]));
                return byScore != 0 ? byScore : a - b;
            });
            while (best.size() > Math.max(width, k)) {
                best.remove(best.size() - 1);
            }
            at = -1;
            for (int j : best) {
                if (!opened[j]) {
                    at = j;
                    break;
                }
            }
        }
        int[] ids = new int[Math.min(k, best.size())];
        for (int r = 0; r < ids.length; r++) {
            ids[r] = best.get(r);
        }
        return ids;
    }
}
```

## On the shelf

No NumPy or PyTorch name.

## Referee

`referee/BkGraphSearchIndex.java` replays the walk with a second priority list on random graphs, checks greedy stopping at width 1, exact answers when every point of a connected graph is kept, 251 points opened on the ring (250 hops), and the unreachable bunch. Logarithmic growth of layered graphs is not decided.
