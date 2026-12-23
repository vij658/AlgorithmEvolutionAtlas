// V1 · 2026-12-23 15:46 CST
import atlas.ShardedOptimiserState;
import atlas.TrainingStep;
import java.util.Random;

// Model: one Adam over the whole vector, written here, on the summed gradient.
// 1. Any number of workers gives the same weights as one, bit for bit, and as the model.  2. The slices
// cover the vector and the largest is ceil(P/p); bytes.  3. A clip by each slice's own length differs.
public class BkShardedOptimiserState {
    static int checks = 0;
    static final double EPS = Math.ulp(1.0);

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-sharded-optimiser-state " + what);
            System.exit(1);
        }
        checks++;
    }

    static TrainingStep.Objective toward(double[] target) {
        return (w, g) -> {
            double loss = 0;
            for (int i = 0; i < w.length; i++) {
                g[i] = 2 * (w[i] - target[i]);
                loss += (w[i] - target[i]) * (w[i] - target[i]);
            }
            return loss;
        };
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int t = 0; t < 300; t++) {
            int size = 1 + r.nextInt(20), p = 1 + r.nextInt(8), shares = 1 + r.nextInt(4);
            TrainingStep.Objective[] parts = new TrainingStep.Objective[shares];
            double[][] targets = new double[shares][size];
            int[] tokens = new int[shares];
            int all = 0;
            for (int s = 0; s < shares; s++) {
                for (int i = 0; i < size; i++) {
                    targets[s][i] = r.nextDouble();
                }
                parts[s] = toward(targets[s]);
                tokens[s] = 1 + r.nextInt(5);
                all += tokens[s];
            }
            double[] split = new double[size], one = new double[size], model = new double[size];
            double[] m = new double[size], v = new double[size];
            TrainingStep.State[] many = ShardedOptimiserState.states(size, p);
            TrainingStep.State[] single = ShardedOptimiserState.states(size, 1);
            for (int step = 1; step <= 10; step++) {
                ShardedOptimiserState.shardedOptimiserState(split, parts, tokens, many, 0.05, 0.1);
                ShardedOptimiserState.shardedOptimiserState(one, parts, tokens, single, 0.05, 0.1);
                for (int i = 0; i < size; i++) {
                    double g = 0;
                    for (int s = 0; s < shares; s++) {
                        g += 2 * (model[i] - targets[s][i]) * tokens[s] / all;
                    }
                    m[i] = 0.9 * m[i] + 0.1 * g;
                    v[i] = 0.999 * v[i] + 0.001 * g * g;
                    model[i] -= 0.05 * 0.1 * model[i] + 0.05 * (m[i] / (1 - Math.pow(0.9, step)))
                            / (Math.sqrt(v[i] / (1 - Math.pow(0.999, step))) + 1e-8);
                }
                check(java.util.Arrays.equals(split, one), "workers against one");
                for (int i = 0; i < size; i++) {
                    check(Math.abs(split[i] - model[i]) <= 1e-9, "against the model");
                }
            }
            int held = 0;
            for (TrainingStep.State s : many) {
                held += s.m.length;
            }
            check(held == size, "each entry has one owner");
        }
        for (int size = 0; size <= 200; size++) {
            for (int p = 1; p <= 12; p++) {
                int largest = 0;
                for (int w = 0; w < p; w++) {
                    largest = Math.max(largest,
                            ShardedOptimiserState.start(size, p, w + 1) - ShardedOptimiserState.start(size, p, w));
                }
                check(largest == (size + p - 1) / p, "largest slice");
                check(ShardedOptimiserState.bytesPerWorker(size, p, 32) == 16L * largest, "bytes");
            }
        }
        check(ShardedOptimiserState.bytesPerWorker(41587712L, 1, 32) == 665403392L, "page one copy");
        check(ShardedOptimiserState.bytesPerWorker(41587712L, 8, 32) == 83175424L, "page over 8");
        // gradient (3, 4), limit 1: one length of 5 for both, or each slice its own
        double together = 3 / Math.max(1, Math.hypot(3, 4)), alone = 3 / Math.max(1, 3.0);
        check(Math.abs(together - alone) > 0.3, "a clip needs the whole length");
        System.out.println("OK B-sharded-optimiser-state checks=" + checks);
    }
}
