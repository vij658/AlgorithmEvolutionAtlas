// V1 · 2026-12-23 15:43 CST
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
