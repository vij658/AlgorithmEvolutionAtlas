// V1 · 2026-12-23 15:16 CST
package atlas;

/** A gate picks a few experts for each token; only those run, and their outputs are mixed. */
public class MixtureOfExperts {
    /** gate is (experts x d). Expert e is a feed-forward block with w1[e], b1[e], w2[e], b2[e]. */
    public static double[][] mixtureOfExperts(double[][] x, double[][] gate, int k,
            double[][][] w1, double[][] b1, double[][][] w2, double[][] b2) {
        if (k < 1 || k > gate.length) {
            throw new IllegalArgumentException("need 1 <= k <= number of experts");
        }
        double[][] score = QueryKeyValue.linear(x, gate);
        double[][] out = new double[x.length][x[0].length];
        for (int i = 0; i < x.length; i++) {
            int[] chosen = top(score[i], k);
            double[] share = shares(score[i], chosen);
            for (int a = 0; a < k; a++) {
                int e = chosen[a];
                double[] y = FeedForwardBlock.feedForwardBlock(new double[][] {x[i]}, w1[e], b1[e], w2[e], b2[e])[0];
                for (int c = 0; c < y.length; c++) {
                    out[i][c] += share[a] * y[c];
                }
            }
        }
        return out;
    }

    /** The indexes of the k highest scores, best first; ties go to the lower index. */
    public static int[] top(double[] score, int k) {
        int[] chosen = new int[k];
        boolean[] taken = new boolean[score.length];
        for (int a = 0; a < k; a++) {
            int best = -1;
            for (int e = 0; e < score.length; e++) {
                if (!taken[e] && (best < 0 || score[e] > score[best])) {
                    best = e;
                }
            }
            taken[best] = true;
            chosen[a] = best;
        }
        return chosen;
    }

    /** Softmax over the chosen scores only; chosen[0] must be the highest. */
    public static double[] shares(double[] score, int[] chosen) {
        double[] p = new double[chosen.length];
        double sum = 0;
        for (int a = 0; a < chosen.length; a++) {
            p[a] = Math.exp(score[chosen[a]] - score[chosen[0]]);
            sum += p[a];
        }
        for (int a = 0; a < chosen.length; a++) {
            p[a] /= sum;
        }
        return p;
    }
}
