<!-- V1 · 2026-12-23 16:18 CST -->
# B-approximate-nearest-neighbour · Approximate nearest neighbour search

Layer 4 · level 3 · keep or derive: DERIVE

## The pressure

B-nearest-neighbour reads every stored vector for every query: a million vectors of 256 numbers is 256 million multiply-adds per question. A search box that must answer thousands of questions a second cannot afford that, and the exact answer is often no better for the user than one of the top few.

## The block

**Picture.** Slice space with k random flat cuts. Each vector gets a k-bit address: which side of each cut it lies on. Vectors at a small angle usually land on the same side of every cut, so they share an address. Build L such slicings and search only the vectors that share an address with the query in at least one.

**Rule.** For a row at angle θ from the query, one cut separates them with chance θ/π, so `P(same bucket in one table) = (1 − θ/π)^k` and `P(found) = 1 − (1 − (1 − θ/π)^k)^L`. The best of the candidates is then found by exact search over them alone.

**Cost.** Building: L·k·d multiply-adds per stored vector. A query: L·k·d to make its keys, plus d per candidate. Memory: n row numbers in each of L tables, and L·k·d numbers of cuts.

**Breaks when.** The true nearest row is not near at all: at θ = 90° the chance of finding it is under 4 percent with k = 8 and L = 10. A program can draw random data, where every row is far, and count misses against exact search.

**Unlocks.** Nothing in this track yet.

## Logic, Fact and Story

**Logic** Look only at the plane that holds x and q. A cut through the origin with a random direction (every direction equally likely, which is why the class draws normal numbers) crosses that plane in a random line, and it separates x from q exactly when the line falls inside the angle θ between them: chance 2θ out of 2π, that is θ/π. The k cuts of one table are drawn independently, so all k agree with chance `(1 − θ/π)^k`; the L tables are independent too, so all miss with chance `(1 − p)^L`. There are 2^k addresses per table by A-counting-sequences. Raising k makes buckets smaller and faster but misses more; raising L wins back the misses at the price of more tables.

**Fact** none.

**Story** [label: documented] Indyk and Motwani proposed locality-sensitive hashing, hash functions under which close points collide far more often than distant ones, and showed it answers approximate nearest neighbour queries with a sublinear number of hash evaluations (F-S1-101). A 2012 journal version dates that work to STOC 1998 (F-S1-102). The random-cut family on this page is one member of that idea; who first used it is not checked here. [src: src-indyk-motwani-1998, src-har-peled-2012]

## In numbers

At θ = 30° with k = 8 cuts, one table keeps the pair together with chance `(5/6)⁸ = 0.2326` (DR-L4b-005); with L = 10 tables the chance of finding it is `0.9291` (DR-L4b-006). At 60° it falls to `0.3283` (DR-L4b-007). A run with 20,000 random vectors of 32 numbers and one planted row at 30° from each of 200 queries found the planted row 189 times, while each query scored about 1,050 candidates instead of 20,001: about one twentieth of the work. On the random rows alone, where the nearest is far, the approximate answer equalled the exact one for 107 of 200 queries.

## In code

Uses: `NearestNeighbour`, `SeededRandomness`, `CountingSequences`

```java
package atlas;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Hash similar vectors into the same bucket, then search
 *  only the bucket. A miss is possible; its chance is known. */
public class ApproximateNearestNeighbour {
    final double[][] stored;
    final double[][][] planes;          // [table][bit][d]
    final List<Map<Integer, List<Integer>>> buckets = new ArrayList<>();

    /** L tables of k random hyperplanes each, from one seed. */
    public ApproximateNearestNeighbour(double[][] stored, int k,
            int tables, long seed) {
        if (k > 30) {
            throw new IllegalArgumentException("at most 30 bits a key");
        }
        this.stored = stored;
        int d = stored[0].length;
        SeededRandomness r = new SeededRandomness(seed);
        planes = new double[tables][k][d];
        for (int t = 0; t < tables; t++) {
            for (int b = 0; b < k; b++) {
                for (int j = 0; j < d; j++) {
                    planes[t][b][j] = normal(r);
                }
            }
            Map<Integer, List<Integer>> m = new HashMap<>();
            for (int i = 0; i < stored.length; i++) {
                m.computeIfAbsent(key(t, stored[i]), z -> new ArrayList<>()).add(i);
            }
            buckets.add(m);
        }
    }

    /** A standard normal number from two uniform ones
     *  (Box and Muller), so every direction is equally likely. */
    static double normal(SeededRandomness r) {
        double u = 1 - r.nextDouble();      // in (0, 1]
        double v = r.nextDouble();
        return Math.sqrt(-2 * Math.log(u)) * Math.cos(2 * Math.PI * v);
    }

    /** One bit per plane: which side of it x lies on. */
    int key(int t, double[] x) {
        int key = 0;
        for (double[] p : planes[t]) {
            double side = 0;
            for (int j = 0; j < x.length; j++) {
                side += p[j] * x[j];
            }
            key = 2 * key + (side >= 0 ? 1 : 0);
        }
        return key;
    }

    /** Rows sharing a bucket with q in any table, without repeats. */
    public List<Integer> candidates(double[] q) {
        List<Integer> out = new ArrayList<>();
        boolean[] seen = new boolean[stored.length];
        for (int t = 0; t < planes.length; t++) {
            for (int i : buckets.get(t).getOrDefault(key(t, q), List.of())) {
                if (!seen[i]) {
                    seen[i] = true;
                    out.add(i);
                }
            }
        }
        return out;
    }

    /** The best row among the candidates, by exact search over
     *  them alone; −1 when no bucket held anything. */
    public int approximateNearestNeighbour(double[] q) {
        List<Integer> c = candidates(q);
        if (c.isEmpty()) {
            return -1;
        }
        double[][] few = new double[c.size()][];
        for (int i = 0; i < few.length; i++) {
            few[i] = stored[c.get(i)];
        }
        return c.get(NearestNeighbour.nearestNeighbour(few, q));
    }

    /** Chance that a row at angle θ (radians) from q shares at
     *  least one bucket: 1 − (1 − (1 − θ/π)^k)^L. */
    public static double chanceFound(double theta, int k, int tables) {
        double oneTable = Math.pow(1 - theta / Math.PI, k);
        return 1 - Math.pow(1 - oneTable, tables);
    }

    /** Buckets per table: 2 choices at each of k bits. */
    public static BigInteger bucketsPerTable(int k) {
        return CountingSequences.countingSequences(2, k);
    }
}
```

## On the shelf

Neither NumPy nor PyTorch has an index of this kind; it lives in separate libraries for vector search.

## Referee

none: cited
