// V2 · 2026-12-23 15:44 CST
import atlas.TrainingStep;
import atlas.TransformerBlock;
import java.util.List;
import java.util.Random;

// Model: Adam in closed form, m_t = 0.1 sum 0.9^(t-k) g_k and v_t = 0.001 sum 0.999^(t-k) g_k^2,
// with decoupled decay, against the class's recursion.
// 1. Updates over 40 steps.  2. First move near the step size for any gradient; page drill.
// 3. A not-finite entry stays.  4. Central differences on a quadratic; a toy decoder loss falls.
// 5. The page's seeded run: 2.07, and 0.94 as the loss seen by the 50th step.
// Left out: ai/B-backprop's cost.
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

    /** Normal entries with deviation s, drawn row by row. */
    static double[][] normal(Random r, int n, int m, double s) {
        double[][] a = new double[n][m];
        for (double[] row : a) {
            for (int i = 0; i < m; i++) {
                row[i] = r.nextGaussian() * s;
            }
        }
        return a;
    }

    /** Seed 1; blocks drawn first (wq, wk, wv per head, then wo, w1, w2), then the table. Gains 1, rest 0. */
    static void pageRun(boolean show) {
        Random r = new Random(1);
        int d = 8, heads = 2, dff = 16, vocabulary = 5;
        TransformerBlock.Weights[] blocks = new TransformerBlock.Weights[2];
        for (int l = 0; l < blocks.length; l++) {
            TransformerBlock.Weights w = new TransformerBlock.Weights();
            w.wq = new double[heads][][];
            w.wk = new double[heads][][];
            w.wv = new double[heads][][];
            for (int k = 0; k < heads; k++) {
                w.wq[k] = normal(r, d / heads, d, 0.3);
                w.wk[k] = normal(r, d / heads, d, 0.3);
                w.wv[k] = normal(r, d / heads, d, 0.3);
            }
            w.wo = normal(r, d, d, 0.3);
            w.w1 = normal(r, dff, d, 0.3);
            w.w2 = normal(r, d, dff, 0.3);
            w.g1 = ones(d);
            w.g2 = ones(d);
            w.s1 = new double[d];
            w.s2 = new double[d];
            w.b1 = new double[dff];
            w.b2 = new double[d];
            blocks[l] = w;
        }
        double[][] table = normal(r, vocabulary, d, 0.3);
        double[] w = new double[vocabulary * d];
        for (int t = 0; t < vocabulary; t++) {
            System.arraycopy(table[t], 0, w, t * d, d);
        }
        List<int[]> docs = List.of(new int[] {0, 1, 2, 3, 4}, new int[] {4, 3, 2, 1, 0, 1, 2, 3, 4}, new int[] {2});
        TrainingStep.Objective objective =
                TrainingStep.differences(TrainingStep.tableLoss(docs, d, blocks, ones(d), new double[d]), 1e-5);
        TrainingStep.State state = new TrainingStep.State(w.length);
        double first = 0, fiftieth = 0;
        for (int step = 1; step <= 50; step++) {
            fiftieth = TrainingStep.trainingStep(w, objective, state, 0.02, 0.01);
            if (step == 1) {
                first = fiftieth;
            }
        }
        double after = objective.lossAndGradient(w, new double[w.length]);
        check(Math.abs(first - 2.07) <= 0.005, "page 2.07");
        check(Math.abs(fiftieth - 0.94) <= 0.005, "page 0.94");
        check(after < fiftieth, "the 50th update lowers it further");
        if (show) {
            System.out.println("page run " + first + " -> " + fiftieth + " seen by step 50, " + after + " after it");
        }
    }

    static double[] ones(int n) {
        double[] x = new double[n];
        java.util.Arrays.fill(x, 1);
        return x;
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
        pageRun(args.length > 0);
        System.out.println("OK B-training-step checks=" + checks);
    }
}
