<!-- V2 · 2026-12-23 15:35 CST -->
# B-cluster-probe-index · Search only nearby clusters

Layer 6 · level 10 · keep or derive: KEEP

## The pressure

Exact search touches every vector for every query. With a million passages that is a million scores to find a handful, and the count grows with the library.

## The block

**Picture.** Sort the vectors into groups around centres, like books into rooms. A query first looks at the room signs, enters only the closest few rooms, and searches inside them.

**Rule.** `build: centres = k-means(x); list(j) = ids whose nearest centre is j. search: take the `probes` centres nearest q, then score only the ids in their lists.`

**Cost.** c·d for the centres plus about probes·(N/c)·d inside the lists, when the lists are even; building costs rounds·N·c·d.

**Breaks when.** the true nearest vector lies in a cluster that was not probed: it cannot be returned.

**Unlocks.** B-product-quantisation, B-index-freshness.

## Logic, Fact and Story

**Logic** The work is about c + probes·N/c scores. Making c larger shrinks the lists and grows the sign board; the sum is smallest near c = √(probes·N). More probes raise recall and cost, and probing all c lists is exact search again (B-brute-force-search). k-means moves each centre to the mean of its members; it gives uneven lists when the data is uneven, and the cost estimate then fails.

**Fact** as of 2026-12-23, F-S2-059: in the Faiss library a search visits only the clusters nearest the query, a number set by the nprobe parameter.

**Story** [label: documented] The Faiss paper describes this inverted-file layout among the index types of the library [src: src-douze-2024].

## In numbers

N = 1,000,000, c = 1000, 10 probes: 1000 + 10·1000 = 11,000 scores in place of a million (drill DR-L6a-006). A miss: with centres at 10° and 70° on a circle and vectors at 0°, 38°, 44° and 90°, a query at 40.5° is nearest the 38° vector, but one probe opens only the second list and returns the one at 44°. Two probes find it.

## In code

Uses: `BruteForceSearch`

```java
package atlas;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Group the vectors around centres; a query searches only the groups of its closest centres. */
public class ClusterProbeIndex {
    /** k-means: start from evenly spaced vectors, then move each centre to the mean of its members. */
    public static double[][] train(double[][] v, int centres, int rounds) {
        if (centres < 1 || centres > v.length) {
            throw new IllegalArgumentException("need 1 <= centres <= vectors");
        }
        double[][] c = new double[centres][];
        for (int j = 0; j < centres; j++) {
            c[j] = v[(int) ((long) j * v.length / centres)].clone();
        }
        for (int r = 0; r < rounds; r++) {
            double[][] sum = new double[centres][v[0].length];
            int[] count = new int[centres];
            for (double[] x : v) {
                int j = nearest(c, x);
                count[j]++;
                for (int d = 0; d < x.length; d++) {
                    sum[j][d] += x[d];
                }
            }
            for (int j = 0; j < centres; j++) {
                for (int d = 0; count[j] > 0 && d < c[j].length; d++) {
                    c[j][d] = sum[j][d] / count[j];
                }
            }
        }
        return c;
    }

    public static int nearest(double[][] c, double[] x) {
        int best = 0;
        for (int j = 1; j < c.length; j++) {
            if (distance(x, c[j]) < distance(x, c[best])) {
                best = j;
            }
        }
        return best;
    }

    /** Squared straight-line distance. */
    public static double distance(double[] a, double[] b) {
        double sum = 0;
        for (int d = 0; d < a.length; d++) {
            sum += (a[d] - b[d]) * (a[d] - b[d]);
        }
        return sum;
    }

    /** lists.get(j) holds the ids of the vectors whose nearest centre is j. */
    public static List<List<Integer>> lists(double[][] v, double[][] c) {
        List<List<Integer>> out = new ArrayList<>();
        for (int j = 0; j < c.length; j++) {
            out.add(new ArrayList<>());
        }
        for (int i = 0; i < v.length; i++) {
            out.get(nearest(c, v[i])).add(i);
        }
        return out;
    }

    public static int[] clusterProbeIndex(double[][] v, double[][] c, List<List<Integer>> lists, double[] query,
            int k, int probes) {
        Integer[] order = new Integer[c.length];
        for (int j = 0; j < c.length; j++) {
            order[j] = j;
        }
        Arrays.sort(order, (a, b) -> Double.compare(distance(query, c[a]), distance(query, c[b])));
        List<Integer> ids = new ArrayList<>();
        for (int p = 0; p < Math.min(probes, c.length); p++) {
            ids.addAll(lists.get(order[p]));
        }
        ids.sort(null);
        double[][] some = new double[ids.size()][];
        for (int i = 0; i < some.length; i++) {
            some[i] = v[ids.get(i)];
        }
        int[] best = BruteForceSearch.bruteForceSearch(some, query, k);
        for (int r = 0; r < best.length; r++) {
            best[r] = ids.get(best[r]);
        }
        return best;
    }
}
```

## On the shelf

No NumPy or PyTorch name.

## Referee

`referee/BkClusterProbeIndex.java` rebuilds the k-means steps, lists and probed search on random vectors, checks that probing every list equals exact search, the integer minimum of c + probes·N/c, 11,000 scores, and the miss at 40.5° with one probe. How even real lists are is not decided.
