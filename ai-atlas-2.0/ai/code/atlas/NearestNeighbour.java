// V1 · 2026-12-23 16:15 CST
package atlas;

/** Find the stored vectors most like a query by trying them all. */
public class NearestNeighbour {
    /** The row of `stored` with the largest cosine to q. Every
     *  one of the n rows is compared, so nothing can be missed. */
    public static int nearestNeighbour(double[][] stored, double[] q) {
        int best = -1;
        double bestScore = Double.NEGATIVE_INFINITY;
        for (int i = 0; i < stored.length; i++) {
            double s = CosineSimilarity.cosineSimilarity(stored[i], q);
            if (s > bestScore) {
                best = i;
                bestScore = s;
            }
        }
        return best;
    }

    /** The k rows with the largest cosine to q, best first
     *  (ties go to the lower row number). */
    public static int[] topK(double[][] stored, double[] q, int k) {
        k = Math.min(k, stored.length);
        double[] score = new double[stored.length];
        for (int i = 0; i < stored.length; i++) {
            score[i] = CosineSimilarity.cosineSimilarity(stored[i], q);
        }
        int[] out = new int[k];
        boolean[] taken = new boolean[stored.length];
        for (int r = 0; r < k; r++) {
            int best = -1;
            for (int i = 0; i < stored.length; i++) {
                if (!taken[i] && (best < 0 || score[i] > score[best])) {
                    best = i;
                }
            }
            taken[best] = true;
            out[r] = best;
        }
        return out;
    }

    /** ‖x − y‖², the squared straight-line distance. */
    public static double squaredDistance(double[] x, double[] y) {
        if (x.length != y.length) {
            throw new IllegalArgumentException("lengths differ");
        }
        double sum = 0;
        for (int i = 0; i < x.length; i++) {
            double g = x[i] - y[i];
            sum += g * g;
        }
        return sum;
    }

    /** The row closest to q by straight-line distance. */
    public static int nearestByDistance(double[][] stored, double[] q) {
        int best = -1;
        double bestGap = Double.POSITIVE_INFINITY;
        for (int i = 0; i < stored.length; i++) {
            double g = squaredDistance(stored[i], q);
            if (g < bestGap) {
                best = i;
                bestGap = g;
            }
        }
        return best;
    }

    /** Multiply-adds to compare b queries with n stored vectors
     *  of d numbers: the matrix product (b × d) times (d × n). */
    public static long work(long b, long d, long n) {
        return MatmulCost.matmulCost(b, d, n);
    }
}
