// V1 · 2026-12-23 16:22 CST
package atlas;

/** Q-learning with a network in place of the table: the
 *  net maps a state's features to one value per action. */
public class DeepQNetwork {
    /** Weights w[layer][out][in] and biases b[layer][out]. */
    public static class Net {
        public double[][][] w;
        public double[][] b;

        Net copy() {
            Net c = new Net();
            c.w = new double[w.length][][];
            c.b = new double[b.length][];
            for (int k = 0; k < w.length; k++) {
                c.w[k] = new double[w[k].length][];
                for (int i = 0; i < w[k].length; i++) {
                    c.w[k][i] = w[k][i].clone();
                }
                c.b[k] = b[k].clone();
            }
            return c;
        }
    }

    /** Small seeded weights for the given widths. */
    public static Net init(int[] widths, SeededRandomness r) {
        Net n = new Net();
        int L = widths.length - 1;
        n.w = new double[L][][];
        n.b = new double[L][];
        for (int k = 0; k < L; k++) {
            n.w[k] = new double[widths[k + 1]][widths[k]];
            n.b[k] = new double[widths[k + 1]];
            for (double[] row : n.w[k])
                for (int j = 0; j < row.length; j++)
                    row[j] = (r.nextDouble() - 0.5) / Math.sqrt(widths[k]);
        }
        return n;
    }

    public static double[] values(Net n, double[] x) {
        return Mlp.mlp("tanh", n.w, n.b, x);
    }

    /** Learn on the MDP p, r, with feats[s] the features of
     *  state s. Each step: act eps-greedily, keep (s, a, r,
     *  s2) in the replay memory, draw a batch from it, and
     *  move each Q(s, a) toward r + gamma · max Q_frozen(s2),
     *  where the frozen copy is refreshed every sync steps. */
    public static Net deepQNetwork(double[][][] p, double[][] r,
            double[][] feats, int hidden, double gamma,
            double eta, double eps, int steps, int batch,
            int sync, long seed) {
        SeededRandomness rng = new SeededRandomness(seed);
        int m = r[0].length;
        Net net = init(new int[] {feats[0].length, hidden, m}, rng);
        Net frozen = net.copy();
        int[][] mem = new int[steps][3];
        int s = 0;
        for (int t = 0; t < steps; t++) {
            int a = rng.nextDouble() < eps
                    ? (int) (rng.nextDouble() * m)
                    : QLearning.greedy(new double[][] {values(net, feats[s])})[0];
            int s2 = TemporalDifference.next(rng, p[s][a]);
            mem[t] = new int[] {s, a, s2};
            int[] rows = MinibatchSgd.draw(rng, t + 1, batch);
            Backprop.Slopes sum = null;
            for (int i : rows) {
                int[] e = mem[i];
                double[] f = values(frozen, feats[e[2]]);
                double y = r[e[0]][e[1]] + gamma * f[QLearning.greedy(new double[][] {f})[0]];
                double[] target = values(net, feats[e[0]]).clone();
                target[e[1]] = y;
                Backprop.Slopes g = Backprop.backprop(
                        "tanh", net.w, net.b, feats[e[0]], target);
                sum = add(sum, g);
            }
            for (int k = 0; k < net.w.length; k++) {
                for (int i = 0; i < net.w[k].length; i++) {
                    for (int j = 0; j < net.w[k][i].length; j++)
                        net.w[k][i][j] -= eta * sum.w[k][i][j] / batch;
                    net.b[k][i] -= eta * sum.b[k][i] / batch;
                }
            }
            if ((t + 1) % sync == 0) frozen = net.copy();
            s = s2;
        }
        return net;
    }

    static Backprop.Slopes add(Backprop.Slopes acc, Backprop.Slopes g) {
        if (acc == null) return g;
        for (int k = 0; k < g.w.length; k++) {
            for (int i = 0; i < g.w[k].length; i++) {
                for (int j = 0; j < g.w[k][i].length; j++)
                    acc.w[k][i][j] += g.w[k][i][j];
                acc.b[k][i] += g.b[k][i];
            }
        }
        return acc;
    }
}
