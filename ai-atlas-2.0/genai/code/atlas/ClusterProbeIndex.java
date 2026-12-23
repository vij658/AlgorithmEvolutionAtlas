// V1 · 2026-12-23 15:25 CST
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
