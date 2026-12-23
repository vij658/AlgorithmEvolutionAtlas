// V1 · 2026-12-23 15:25 CST
package atlas;

/** Row i of the queries belongs with row i of the passages; every other passage in the batch is wrong. */
public class ContrastiveTraining {
    /** Mean over queries of minus the log of the share the matching passage gets. */
    public static double contrastiveTraining(double[][] q, double[][] p, double temperature) {
        double[][] share = shares(q, p, temperature);
        double loss = 0;
        for (int i = 0; i < q.length; i++) {
            loss -= Math.log(share[i][i]) / q.length;
        }
        return loss;
    }

    /** share[i][j] is the softmax over j of dot(q[i], p[j]) / temperature. */
    public static double[][] shares(double[][] q, double[][] p, double temperature) {
        if (q.length != p.length || temperature <= 0) {
            throw new IllegalArgumentException("need one passage per query and a positive temperature");
        }
        double[][] out = new double[q.length][p.length];
        for (int i = 0; i < q.length; i++) {
            double top = Double.NEGATIVE_INFINITY;
            for (int j = 0; j < p.length; j++) {
                out[i][j] = PassageEmbedding.dot(q[i], p[j]) / temperature;
                top = Math.max(top, out[i][j]);
            }
            double sum = 0;
            for (int j = 0; j < p.length; j++) {
                out[i][j] = Math.exp(out[i][j] - top);
                sum += out[i][j];
            }
            for (int j = 0; j < p.length; j++) {
                out[i][j] /= sum;
            }
        }
        return out;
    }

    /** The gradient of the loss with respect to the query vectors. */
    public static double[][] queryGradient(double[][] q, double[][] p, double temperature) {
        double[][] share = shares(q, p, temperature);
        double[][] g = new double[q.length][q[0].length];
        for (int i = 0; i < q.length; i++) {
            for (int j = 0; j < p.length; j++) {
                double pull = share[i][j] - (i == j ? 1 : 0);
                for (int c = 0; c < g[i].length; c++) {
                    g[i][c] += pull * p[j][c] / (temperature * q.length);
                }
            }
        }
        return g;
    }
}
