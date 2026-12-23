// V1 · 2026-12-23 15:36 CST
import atlas.TrainingStep;
import atlas.TransformerBlock;
import java.util.List;
import java.util.Random;

// Model: Adam in closed form, m_t = 0.1 sum 0.9^(t-k) g_k and v_t = 0.001 sum 0.999^(t-k) g_k^2,
// with decoupled decay, against the class's recursion.
// 1. Updates over 40 steps.  2. First move near the step size for any gradient; page drill.
// 3. A not-finite entry stays.  4. Central differences on a quadratic; a toy decoder loss falls.
// Left out: the page's 2.07 to 0.94 (its run is not specified); ai/B-backprop's cost.
public class BkTrainingStep {
    static int checks = 0;
    static final double EPS = Math.ulp(1.0);

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-training-step " + what);
            System.exit(1);
        }
        checks++;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int t = 0; t < 300; t++) {
            double rate = 0.001 + 0.1 * r.nextDouble(), decay = t % 3 == 0 ? 0 : r.nextDouble();
            double scale = Math.pow(10, r.nextInt(7) - 3);
            double[] w = {4 * r.nextDouble() - 2}, model = w.clone();
            double[] g = new double[40];
            TrainingStep.State state = new TrainingStep.State(1);
            for (int k = 0; k < g.length; k++) {
                g[k] = scale * (2 * r.nextDouble() - 1);
                double[] one = {g[k]};
                TrainingStep.update(w, one, state, rate, decay);
                double m = 0, v = 0;
                for (int j = 0; j <= k; j++) {
                    m += 0.1 * Math.pow(0.9, k - j) * g[j];
                    v += 0.001 * Math.pow(0.999, k - j) * g[j] * g[j];
                }
                double move = m / (1 - Math.pow(0.9, k + 1)) / (Math.sqrt(v / (1 - Math.pow(0.999, k + 1))) + 1e-8);
                model[0] = model[0] * (1 - rate * decay) - rate * move;
                // each side is a sum of at most 40 terms of size at most 1/(1 - b): 1e-11 covers it
                check(Math.abs(w[0] - model[0]) <= 1e-11 * (1 + Math.abs(model[0])), "closed form");
            }
            check(state.steps == g.length, "step count");
        }
        for (double g : new double[] {0.002, -0.5, 7, 200}) {
            double[] w = {1};
            TrainingStep.update(w, new double[] {g}, new TrainingStep.State(1), 0.001, 0);
            double moved = (1 - w[0]) * Math.signum(g);
            check(Math.abs(moved - 0.001) <= 0.001 * 2e-8 / Math.abs(g) + 4 * EPS, "first move is almost the step size");
        }
        double[] small = {1}, large = {1};
        TrainingStep.update(small, new double[] {0.002}, new TrainingStep.State(1), 0.001, 0.1);
        TrainingStep.update(large, new double[] {200}, new TrainingStep.State(1), 0.001, 0.1);
        check(Math.abs(small[0] - 0.998900005) <= 5e-10, "page 0.998900005");
        check(Math.abs(small[0] - large[0]) <= 1e-8, "page: g = 200 ends almost there");
        TrainingStep.State bad = new TrainingStep.State(1);
        double[] w = {1};
        TrainingStep.update(w, new double[] {Double.NaN}, bad, 0.001, 0);
        TrainingStep.update(w, new double[] {1}, bad, 0.001, 0);
        check(Double.isNaN(bad.m[0]) && Double.isNaN(bad.v[0]), "not finite stays");
        // loss a (x - b)^2: central differences are exact up to rounding
        for (int t = 0; t < 100; t++) {
            double a = 2 * r.nextDouble(), b = 2 * r.nextDouble() - 1, x = 2 * r.nextDouble() - 1, h = 1e-4;
            double[] at = {x}, grad = new double[1], before = {x};
            double loss = TrainingStep.differences(q -> a * (q[0] - b) * (q[0] - b), h).lossAndGradient(at, grad);
            check(Math.abs(grad[0] - 2 * a * (x - b)) <= 64 * EPS / h && at[0] == x && loss == a * (x - b) * (x - b), "differences");
            double got = TrainingStep.trainingStep(at, TrainingStep.differences(q -> a * (q[0] - b) * (q[0] - b), h),
                    new TrainingStep.State(1), 0.01, 0);
            check(got == a * (before[0] - b) * (before[0] - b), "returns the loss before the change");
        }
        int v = 5, d = 4;
        double[] table = new double[v * d];
        for (int i = 0; i < table.length; i++) {
            table[i] = 2 * r.nextDouble() - 1;
        }
        double[] gain = {1, 1, 1, 1}, shift = new double[d];
        List<int[]> docs = List.of(new int[] {0, 1, 2, 3, 4, 0, 1, 2}, new int[] {2, 3, 4, 0});
        TrainingStep.Objective objective = TrainingStep.differences(
                TrainingStep.tableLoss(docs, d, new TransformerBlock.Weights[0], gain, shift), 1e-5);
        TrainingStep.State state = new TrainingStep.State(table.length);
        double first = TrainingStep.trainingStep(table, objective, state, 0.05, 0), last = first;
        for (int k = 0; k < 50; k++) {
            last = TrainingStep.trainingStep(table, objective, state, 0.05, 0);
        }
        check(last < 0.8 * first, "the toy loss falls");
        if (args.length > 0) {
            System.out.println("toy " + first + " -> " + last);
        }
        System.out.println("OK B-training-step checks=" + checks);
    }
}
