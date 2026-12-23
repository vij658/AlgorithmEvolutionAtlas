<!-- V1 · 2026-12-23 16:23 CST -->
# B-deep-q-network · Deep Q-networks

Layer 6 · level 6 · keep or derive: DERIVE

## The pressure

B-q-learning keeps one number per state and action. A game screen of grey pixels has more possible states than any table can hold, and two screens that differ by one pixel would be learned from scratch. Fitting a network instead is unstable: its targets move with every step, and consecutive steps are nearly the same example.

## The block

**Picture.** Swap the score card of B-q-learning for a network that reads the screen and prints one score per action. Keep a diary of past moves and learn from random pages of it, and grade against a frozen copy of yesterday's network.

**Rule.** `Q(x) = network(x)`, one output per action. Each step: store (s, a, r, s2) in the replay memory; draw a batch from it; for each, `y = r + γ · max_b Q_frozen(x(s2))[b]`, and take a step of B-minibatch-sgd on `(Q(x(s))[a] − y)²` with the slopes of B-backprop. Every sync steps, copy the network into the frozen one.

**Cost.** Per step: batch forward and backward passes, each a small multiple of the network's multiply-adds; memory for the replay steps and two copies of the weights.

**Breaks when.** The frozen copy is refreshed too often (targets chase themselves), the memory is too small (batches are correlated), or the max over noisy outputs keeps overestimating values.

**Unlocks.** none in this lane.

DERIVE: the target of B-q-learning, fitted by B-minibatch-sgd, slopes by B-backprop.

## Logic, Fact and Story

**Logic** Derivation. The Q-learning step moves q[s][a] toward `r + γ · max_b q[s2][b]`. Read that as regression: the input is the state, the label is the target, and the loss is the squared gap, so B-minibatch-sgd and B-backprop apply. Two facts of B-minibatch-sgd are broken by raw experience: examples must be drawn at random and the labels must hold still. Drawing from a replay memory restores the first; computing labels with a frozen copy restores the second for sync steps at a time.

**Fact** none.

**Story** [label: documented] In December 2013 Mnih and colleagues posted a convolutional network trained by a Q-learning variant straight from Atari screen pixels; it beat earlier methods on six of seven games and a human expert on three (F-S2-014). [src: src-dqn-2013]

## In numbers

With 50000 updates of 32 draws from a memory of 10000 steps, each stored step is reused 160 times on average (DR-L6b-013). On the machine of B-markov-decision-process, a net of 8 hidden units after 20000 steps gives the class's values 15.12 and 13.69 in the ok state and 11.42 and 12.71 in the broken one, against the exact 15.42, 13.88, 11.59 and 12.88: the same choices as the table.

## In code

Uses: `Mlp`, `Backprop`, `MinibatchSgd`, `QLearning`, `TemporalDifference`, `SeededRandomness`

```java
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
```

## On the shelf

A `torch.nn.Module` for the network, with `load_state_dict` to copy its weights into the frozen one.

## Referee

none: cited
