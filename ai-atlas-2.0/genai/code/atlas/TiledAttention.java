// V1 · 2026-12-23 15:26 CST
package atlas;

/** Causal attention one tile of keys at a time, with a running softmax: no score matrix is stored. */
public class TiledAttention {
    public static double[][] tiledAttention(double[][] q, double[][] k, double[][] v, int tile) {
        int n = q.length;
        double[][] out = new double[n][v[0].length];
        double[] top = new double[n];
        double[] sum = new double[n];
        java.util.Arrays.fill(top, Double.NEGATIVE_INFINITY);
        for (int from = 0; from < n; from += tile) {
            for (int i = from; i < n; i++) {
                for (int j = from; j < Math.min(from + tile, i + 1); j++) {
                    double score = 0;
                    for (int c = 0; c < q[i].length; c++) {
                        score += q[i][c] * k[j][c];
                    }
                    score /= Math.sqrt(q[i].length);
                    if (score > top[i]) {
                        double shrink = Math.exp(top[i] - score);
                        sum[i] *= shrink;
                        for (int c = 0; c < out[i].length; c++) {
                            out[i][c] *= shrink;
                        }
                        top[i] = score;
                    }
                    double weight = Math.exp(score - top[i]);
                    sum[i] += weight;
                    for (int c = 0; c < out[i].length; c++) {
                        out[i][c] += weight * v[j][c];
                    }
                }
            }
        }
        for (int i = 0; i < n; i++) {
            for (int c = 0; c < out[i].length; c++) {
                out[i][c] /= sum[i];
            }
        }
        return out;
    }

    /** Model of slow-memory traffic when the n x n scores are written out and read back. */
    public static long storedBytes(long n, int d, int bytesEach) {
        return (4 * n * d + 2 * n * n) * bytesEach;
    }

    /** The same for tiles of r queries: keys and values are read once for every tile of queries. */
    public static long tiledBytes(long n, int d, int bytesEach, long r) {
        return (2 * n * d + (n + r - 1) / r * 2 * n * d) * bytesEach;
    }

    /** Least seconds: n^2/2 causal pairs, d multiply-adds each for score and average, 2 operations each. */
    public static double seconds(long n, int d, long bytesMoved, double rate, double bandwidth) {
        return TrafficFloor.trafficFloor(2.0 * n * n * d, bytesMoved, rate, bandwidth);
    }
}
