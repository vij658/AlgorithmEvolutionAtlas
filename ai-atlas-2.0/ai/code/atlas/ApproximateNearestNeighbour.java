// V1 · 2026-12-23 16:16 CST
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
