// V1 · 2026-12-23 16:15 CST
package atlas;

/** Give every id its own learned row of a table. */
public class EmbeddingLookup {
    /** Row `id` of the table E: (V × d), copied out. */
    public static double[] embeddingLookup(double[][] e, int id) {
        if (id < 0 || id >= e.length) {
            throw new IllegalArgumentException("no such id");
        }
        return e[id].clone();
    }

    /** The same row another way: a linear layer with no shift
     *  whose weight is Eᵀ (d × V), fed the one-hot vector of id. */
    public static double[] byOneHot(double[][] e, int id) {
        int v = e.length, d = e[0].length;
        double[][] et = new double[d][v];
        for (int i = 0; i < v; i++) {
            for (int j = 0; j < d; j++) {
                et[j][i] = e[i][j];
            }
        }
        double[] oneHot = new double[v];
        oneHot[id] = 1;
        return LinearLayer.linearLayer(et, new double[d], oneHot);
    }

    /** Multiply-adds of the one-hot route: Eᵀ times one vector. */
    public static long oneHotWork(long v, long d) {
        return LinearLayer.multiplyAdds(d, v);
    }

    /** Numbers stored in the table: one row of d per id. */
    public static long parameters(long v, long d) {
        return Math.multiplyExact(v, d);
    }

    /** true when the lookup, which moves the row's bytes and
     *  does no arithmetic, waits on memory rather than on sums. */
    public static boolean memoryBound(long d, long bytesPerNumber,
            long rate, long bandwidth) {
        return DataMovement.memoryBound(0, d * bytesPerNumber, rate, bandwidth);
    }
}
