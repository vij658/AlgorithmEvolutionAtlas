<!-- V1 · 2026-12-23 15:45 CST -->
# B-index-freshness · Keeping the index current

Layer 6 · level 11 · keep or derive: DERIVE

## The pressure

A document is corrected on Monday and the index still holds Friday's passages. The search finds them, the answer quotes them, and nothing raises an error.

## The block

**Picture.** Every stored vector wears the name of the document it came from. When the document changes, pull out everything with that name, then file the new pieces. A deleted document leaves only a note of its last version.

**Rule.** `apply(source, v) only if v > held(source)`: remove all vectors of source from every list, then add each new chunk to the list of its nearest centre. A delete removes and keeps v. S tokens cut with size z and overlap o give `ceil((S − o) / (z − o))` chunks when S > o.

**Cost.** per change: the chunks of one document times the number of centres, plus the removal; the rest of the index is untouched.

**Breaks when.** the data drifts so that the fixed centres no longer divide it: the largest list holds a share near 1, and each probe scans almost everything. Then train again.

**Unlocks.** none.

## Logic, Fact and Story

**Logic** One edit can move every later chunk boundary (B-chunking), so old chunk k and new chunk k need not hold the same text. Replacing by chunk number can therefore leave stale pieces; replacing by source cannot. Messages can arrive twice or out of order. Keeping the highest version applied, also after a delete, makes a repeat or an old message do nothing. The centres of B-cluster-probe-index stay fixed, so inserts are cheap and the fit slowly worsens. This class keeps removed vectors in memory until it is rebuilt.

**Fact** F-S2-009, as of 2026-12-23: the FreshDiskANN authors noted that graph indexes were static and rebuilt periodically at high cost, and built one that takes inserts and deletes while serving.

**Story** [label: documented] In 2021 Singh and others set out to stop rebuilding a huge search index from scratch each time its contents changed [src: src-singh-2021].

## In numbers

A manual of 1,000 tokens, size 400, overlap 50, gives ceil(950 / 350) = 3 chunks (drill DR-L6b-007). Version 2 has 600 tokens: the 3 old vectors leave the lists and 2 enter. A late copy of version 1 is ignored.

## In code

Uses: `ClusterProbeIndex`, `Chunking`

```java
package atlas;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/** Every vector is filed under its source document; a change removes all of that source, then adds the new. */
public class IndexFreshness {
    private final double[][] centres;
    private final List<double[]> slots = new ArrayList<>();
    private final List<List<Integer>> lists = new ArrayList<>();
    private final Map<String, List<Integer>> bySource = new HashMap<>();
    private final Map<String, Integer> version = new HashMap<>();

    public IndexFreshness(double[][] centres) {
        this.centres = centres;
        for (int j = 0; j < centres.length; j++) {
            lists.add(new ArrayList<>());
        }
    }

    /** Applies a change only if it is newer than what is held, so a late or repeated message does nothing. */
    public boolean indexFreshness(String source, int v, List<Integer> ids, int size, int overlap,
            Function<List<Integer>, double[]> embed) {
        if (!delete(source, v)) {
            return false;
        }
        for (List<Integer> piece : Chunking.cut(ids, size, overlap)) {
            double[] x = embed.apply(piece);
            lists.get(ClusterProbeIndex.nearest(centres, x)).add(slots.size());
            bySource.computeIfAbsent(source, s -> new ArrayList<>()).add(slots.size());
            slots.add(x);
        }
        return true;
    }

    /** Removes the source's vectors from every list. The version stays behind as a tombstone. */
    public boolean delete(String source, int v) {
        if (v <= version.getOrDefault(source, Integer.MIN_VALUE)) {
            return false;
        }
        version.put(source, v);
        List<Integer> old = bySource.remove(source);
        if (old != null) {
            for (List<Integer> list : lists) {
                list.removeAll(old);
            }
        }
        return true;
    }

    /** Slot numbers of the k best live vectors in the probed lists. */
    public int[] search(double[] query, int k, int probes) {
        return ClusterProbeIndex.clusterProbeIndex(slots.toArray(new double[0][]), centres, lists, query, k, probes);
    }

    public List<Integer> slotsOf(String source) {
        return bySource.getOrDefault(source, List.of());
    }

    /** The share of live vectors in the fullest list: near 1 the centres no longer divide the data. */
    public double largestShare() {
        int all = 0;
        int most = 0;
        for (List<Integer> list : lists) {
            all += list.size();
            most = Math.max(most, list.size());
        }
        return all == 0 ? 0 : (double) most / all;
    }
}
```

## On the shelf

No NumPy or PyTorch name. On AWS: Amazon Bedrock Knowledge Bases; see also aws/B-change-stream.

## Referee

none: cited
