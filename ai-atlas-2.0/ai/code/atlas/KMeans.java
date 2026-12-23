// V1 · 2026-12-23 16:17 CST
package atlas;

/** Find k groups without labels: assign, move, repeat. */
public class KMeans {
    /** The k centres after `rounds` rounds, started from k
     *  distinct points picked by the seed. Each round puts every
     *  point with its closest centre, then moves each centre to
     *  the mean of its points. cost[r] is the total squared
     *  distance after round r (pass an array of `rounds`). */
    public static double[][] kMeans(double[][] x, int k, int rounds,
            long seed, double[] cost) {
        int n = x.length, d = x[0].length;
        if (k < 1 || k > n) {
            throw new IllegalArgumentException("need 1 <= k <= n");
        }
        SeededRandomness r = new SeededRandomness(seed);
        double[][] c = new double[k][];
        boolean[] used = new boolean[n];
        for (int j = 0; j < k; j++) {
            int i;
            do {
                i = (int) (r.nextDouble() * n);
            } while (used[i]);
            used[i] = true;
            c[j] = x[i].clone();
        }
        int[] group = new int[n];
        for (int round = 0; round < rounds; round++) {
            for (int i = 0; i < n; i++) {
                group[i] = NearestNeighbour.nearestByDistance(c, x[i]);
            }
            for (int j = 0; j < k; j++) {
                int count = 0;
                for (int i = 0; i < n; i++) {
                    count += group[i] == j ? 1 : 0;
                }
                if (count == 0) {
                    continue;                // an empty group keeps its centre
                }
                double[][] chance = new double[1][n];
                for (int i = 0; i < n; i++) {
                    chance[0][i] = group[i] == j ? 1.0 / count : 0;
                }
                for (int a = 0; a < d; a++) {
                    double[][] value = new double[1][n];
                    for (int i = 0; i < n; i++) {
                        value[0][i] = x[i][a];
                    }
                    c[j][a] = ExpectationLinear.mean(chance, value);
                }
            }
            if (cost != null) {
                cost[round] = totalCost(x, c);
            }
        }
        return c;
    }

    /** Σ over points of the squared distance to the closest centre. */
    public static double totalCost(double[][] x, double[][] c) {
        double sum = 0;
        for (double[] p : x) {
            sum += NearestNeighbour.squaredDistance(p, c[NearestNeighbour.nearestByDistance(c, p)]);
        }
        return sum;
    }
}
