// V1 · 2026-12-23 15:36 CST
import atlas.GradientAccumulation;
import atlas.TrainingStep;
import java.util.Random;

// Model: least squares over N tokens with integer data, gradient and loss taken over all tokens at once.
// 1. Slicing gives the same loss, gradient and update; one update only.  2. Averaging slice means differs.
// 3. Updating once per slice differs.  4. Page numbers 3 and 4, and refusals.
public class BkGradientAccumulation {
    static int checks = 0;
    static final double EPS = Math.ulp(1.0);

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-gradient-accumulation " + what);
            System.exit(1);
        }
        checks++;
    }

    /** Mean of (w . x - y)^2 over rows from..to, and its gradient. */
    static TrainingStep.Objective slice(int[][] x, int[] y, int from, int to) {
        return (w, g) -> {
            double loss = 0;
            for (int i = from; i < to; i++) {
                double e = -y[i];
                for (int c = 0; c < w.length; c++) {
                    e += w[c] * x[i][c];
                }
                loss += e * e / (to - from);
                for (int c = 0; c < w.length; c++) {
                    g[c] += 2 * e * x[i][c] / (to - from);
                }
            }
            return loss;
        };
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        int apart = 0;
        for (int t = 0; t < 1000; t++) {
            int n = 2 + r.nextInt(30), d = 1 + r.nextInt(5);
            int[][] x = new int[n][d];
            int[] y = new int[n];
            for (int i = 0; i < n; i++) {
                y[i] = r.nextInt(11) - 5;
                for (int c = 0; c < d; c++) {
                    x[i][c] = r.nextInt(11) - 5;
                }
            }
            double[] w = new double[d];
            for (int c = 0; c < d; c++) {
                w[c] = r.nextInt(9) - 4;
            }
            int k = 1 + r.nextInt(Math.min(n, 5));
            TrainingStep.Objective[] slices = new TrainingStep.Objective[k];
            int[] tokens = new int[k];
            int from = 0;
            double[] plain = new double[d];
            for (int s = 0; s < k; s++) {
                int to = s == k - 1 ? n : from + 1 + r.nextInt(n - from - (k - 1 - s));
                slices[s] = slice(x, y, from, to);
                tokens[s] = to - from;
                double[] g = new double[d];
                slices[s].lossAndGradient(w, g);
                for (int c = 0; c < d; c++) {
                    plain[c] += g[c] / k;
                }
                from = to;
            }
            double[] whole = new double[d], total = new double[d];
            double loss = slice(x, y, 0, n).lossAndGradient(w, whole);
            double got = GradientAccumulation.accumulate(w, slices, tokens, total);
            // integers: errors are below n + 8 ulp of the largest partial sum, 2 * 105 * 5
            double bound = (n + 8) * EPS * 1050;
            check(Math.abs(got - loss) <= (n + 8) * EPS * 105 * 105, "loss");
            boolean differs = false;
            for (int c = 0; c < d; c++) {
                check(Math.abs(total[c] - whole[c]) <= bound, "gradient");
                differs |= Math.abs(plain[c] - whole[c]) > 1e-6;
            }
            apart += differs ? 1 : 0;
            double[] a = w.clone(), b = w.clone();
            TrainingStep.State sa = new TrainingStep.State(d), sb = new TrainingStep.State(d);
            GradientAccumulation.gradientAccumulation(a, slices, tokens, sa, 0.01, 0.1);
            double[] exact = whole.clone();
            TrainingStep.update(b, exact, sb, 0.01, 0.1);
            check(sa.steps == 1, "one update");
            for (int c = 0; c < d; c++) {
                if (Math.abs(whole[c]) > 1) {
                    check(Math.abs(a[c] - b[c]) <= 1e-12, "same update");
                }
            }
            double[] each = w.clone();
            TrainingStep.State se = new TrainingStep.State(d);
            for (TrainingStep.Objective s : slices) {
                TrainingStep.trainingStep(each, s, se, 0.01, 0.1);
            }
            check(se.steps == k && (k == 1 || sa.steps != se.steps), "a step per slice advances the count");
        }
        check(apart > 300, "a plain mean of slice means is another gradient");
        TrainingStep.Objective two = (w, g) -> { g[0] = 2; return 0; };
        TrainingStep.Objective six = (w, g) -> { g[0] = 6; return 0; };
        double[] total = new double[1];
        GradientAccumulation.accumulate(new double[1], new TrainingStep.Objective[] {two, six}, new int[] {3, 1}, total);
        check(total[0] == 3 && (2 + 6) / 2 == 4, "page 3, not 4");
        boolean refused = false;
        try {
            GradientAccumulation.accumulate(new double[1], new TrainingStep.Objective[] {two}, new int[] {0}, new double[1]);
        } catch (IllegalArgumentException e) {
            refused = true;
        }
        check(refused, "no tokens");
        System.out.println("OK B-gradient-accumulation checks=" + checks);
    }
}
