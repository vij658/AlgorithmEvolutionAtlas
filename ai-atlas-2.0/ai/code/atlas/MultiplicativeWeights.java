// V1 · 2026-12-23 16:21 CST
package atlas;

/** Weigh every expert; shrink each weight by its loss. */
public class MultiplicativeWeights {
    /** The weights after the losses so far: proportional to
     *  exp(-eta·total loss), which is the softmax of the
     *  scores -eta·total. */
    public static double[] weights(double[] totals, double eta) {
        double[] s = new double[totals.length];
        for (int i = 0; i < s.length; i++) {
            s[i] = -eta * totals[i];
        }
        return Softmax.softmax(s);
    }

    /** loss[t][i] in [0, 1] is expert i's loss in round t.
     *  Returns {the learner's expected total loss, the best
     *  expert's total, the regret}. */
    public static double[] multiplicativeWeights(
            double[][] loss, double eta) {
        int n = loss[0].length;
        double[] totals = new double[n];
        double learner = 0;
        for (double[] round : loss) {
            double[] p = weights(totals, eta);
            for (int i = 0; i < n; i++) {
                learner += p[i] * round[i];
                totals[i] += round[i];
            }
        }
        double best = Double.POSITIVE_INFINITY;
        for (double v : totals) {
            best = Math.min(best, v);
        }
        return new double[] {learner, best, learner - best};
    }

    /** Follow the leader: all weight on the expert with the
     *  least loss so far (the first one on a tie). The same
     *  output shape. */
    public static double[] followTheLeader(double[][] loss) {
        int n = loss[0].length;
        double[] totals = new double[n];
        double learner = 0;
        for (double[] round : loss) {
            int lead = 0;
            for (int i = 1; i < n; i++) {
                if (totals[i] < totals[lead]) {
                    lead = i;
                }
            }
            learner += round[lead];
            for (int i = 0; i < n; i++) {
                totals[i] += round[i];
            }
        }
        double best = Double.POSITIVE_INFINITY;
        for (double v : totals) {
            best = Math.min(best, v);
        }
        return new double[] {learner, best, learner - best};
    }

    /** Losses that fool the leader with two experts: a half
     *  loss to expert 1 first, then losses that always hit the
     *  current leader. */
    public static double[][] foolTheLeader(int rounds) {
        double[][] loss = new double[rounds][];
        loss[0] = new double[] {0, 0.5};
        for (int t = 1; t < rounds; t++) {
            loss[t] = t % 2 == 1
                    ? new double[] {1, 0} : new double[] {0, 1};
        }
        return loss;
    }

    /** The best fixed eta for T rounds and n experts,
     *  sqrt(8·ln n / T), and its guarantee sqrt(T·ln n / 2). */
    public static double[] tuned(int n, int rounds) {
        double ln = Math.log(n);
        return new double[] {
            Math.sqrt(8 * ln / rounds), Math.sqrt(rounds * ln / 2)};
    }
}
