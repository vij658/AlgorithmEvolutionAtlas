// V1 · 2026-12-23 15:47 CST
import atlas.DenoisingObjective;
import java.util.Random;

// Model: seeded simulation of clean numbers drawn normal (mean 0, spread s), noised by hand in this file,
// against the closed forms. The expected loss of a guess a * x_t is 1 - 2 a sqrt(1-k) + a^2 (k s^2 + 1 - k).
// 1. squaredError is the mean of squared differences; one example's loss equals the loss rebuilt by hand (to 1e-12).
// 2. The best weight equals the sample regression slope of eps on x_t, within six standard errors
//    (se = sqrt(residual variance / (N var(x_t)))), for several s and k.
// 3. Simulated average loss of the best guess and of the all-zero guess, against the formula, within six standard
//    deviations; the per-example loss of a residual with variance v has variance 2 v^2 (n = 1).
// 4. The best weight beats the same weight scaled by 0.9 and by 1.1 in expected loss, and a model that is not told t
//    (one weight shared by all steps) loses more than the per-step best ("Breaks when").
// 5. Page: weight 0.2804 and loss 0.8025 (s = 2, keep 0.504); 400000 examples average near 0.8025, and the
//    page's printed 0.8029 lies within six standard deviations of it.
public class BkDenoisingObjective {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-denoising-objective " + what);
            System.exit(1);
        }
        checks++;
    }

    static double expected(double a, double s, double k) {
        return 1 - 2 * a * Math.sqrt(1 - k) + a * a * (k * s * s + 1 - k);
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        // 1
        for (int trial = 0; trial < 500; trial++) {
            int n = 1 + r.nextInt(10);
            double[] a = new double[n], b = new double[n];
            double sum = 0;
            for (int i = 0; i < n; i++) {
                a[i] = r.nextGaussian();
                b[i] = r.nextGaussian();
                sum += (a[i] - b[i]) * (a[i] - b[i]);
            }
            check(Math.abs(DenoisingObjective.squaredError(a, b) - sum / n) <= 1e-12, "mean squared difference");
            double[] keep = {1, 0.9, 0.5, 0.1};
            int t = 1 + r.nextInt(3);
            DenoisingObjective.Model model = (x, step) -> {
                double[] out = new double[x.length];
                for (int i = 0; i < x.length; i++) {
                    out[i] = 0.3 * x[i] - 0.1 * step;
                }
                return out;
            };
            double[] noisy = new double[n], guess;
            for (int i = 0; i < n; i++) {
                noisy[i] = Math.sqrt(keep[t]) * a[i] + Math.sqrt(1 - keep[t]) * b[i];
            }
            guess = model.guess(noisy, t);
            double want = 0;
            for (int i = 0; i < n; i++) {
                want += (guess[i] - b[i]) * (guess[i] - b[i]);
            }
            check(Math.abs(DenoisingObjective.denoisingObjective(a, t, keep, b, model) - want / n) <= 1e-12, "one example's loss");
        }
        // 2 and 3
        double[][] cases = {{2, 0.504}, {1, 0.9}, {0.5, 0.2}, {3, 0.05}};
        int copies = 200000;
        for (double[] cs : cases) {
            double s = cs[0], k = cs[1];
            double[] keep = {1, k};
            DenoisingObjective.Model best = DenoisingObjective.bestForNormalData(s, keep);
            double weight = best.guess(new double[] {1}, 1)[0];
            double sxy = 0, sxx = 0, bestLoss = 0, zeroLoss = 0;
            for (int c = 0; c < copies; c++) {
                double x0 = s * r.nextGaussian(), eps = r.nextGaussian();
                double xt = Math.sqrt(k) * x0 + Math.sqrt(1 - k) * eps;
                sxy += eps * xt;
                sxx += xt * xt;
                bestLoss += DenoisingObjective.denoisingObjective(new double[] {x0}, 1, keep, new double[] {eps}, best);
                zeroLoss += eps * eps;
            }
            double resid = expected(weight, s, k), varX = k * s * s + 1 - k;
            check(Math.abs(sxy / sxx - weight) <= 6 * Math.sqrt(resid / (copies * varX)), "best weight is the regression slope");
            check(Math.abs(bestLoss / copies - resid) <= 6 * Math.sqrt(2 * resid * resid / copies), "best loss simulated");
            check(Math.abs(zeroLoss / copies - 1) <= 6 * Math.sqrt(2.0 / copies), "zero guess scores 1");
            check(expected(weight * 0.9, s, k) > resid && expected(weight * 1.1, s, k) > resid, "best beats scaled weights");
        }
        // 4. not told t: one weight for steps with keep 0.9 and 0.1 (s = 1)
        double[] ks = {0.9, 0.1};
        double num = 0, den = 0, perStep = 0;
        for (double k : ks) {
            num += Math.sqrt(1 - k);
            den += k + 1 - k;
            perStep += expected(Math.sqrt(1 - k) / (k + 1 - k), 1, k);
        }
        double shared = 0;
        for (double k : ks) {
            shared += expected(num / den, 1, k);
        }
        check(shared > perStep + 0.01, "a model not told t loses more");
        // 5. page
        double[] keep = {1, 0.504};
        double w = DenoisingObjective.bestForNormalData(2, keep).guess(new double[] {1}, 1)[0];
        double v = expected(w, 2, 0.504);
        check(Math.abs(w - 0.2804) < 0.00005, "page weight 0.2804");
        check(Math.abs(v - 0.802547770700637) <= 1e-12, "page loss 0.8025");
        DenoisingObjective.Model best = DenoisingObjective.bestForNormalData(2, keep);
        double run = 0;
        int examples = 400000;
        for (int c = 0; c < examples; c++) {
            run += DenoisingObjective.denoisingObjective(new double[] {2 * r.nextGaussian()}, 1, keep,
                    new double[] {r.nextGaussian()}, best);
        }
        double sd = Math.sqrt(2 * v * v / examples);
        check(Math.abs(run / examples - v) <= 6 * sd, "400000 examples average the loss");
        check(Math.abs(0.8029 - v) <= 6 * sd, "the page's 0.8029 is a plausible run");
        System.out.println("OK B-denoising-objective checks=" + checks);
        if (args.length > 0) {
            System.out.printf("weight %.6f, loss %.6f, 400000-example run %.6f (six sd %.4f)%n", w, v, run / examples, 6 * sd);
            System.out.printf("not told t: shared %.4f against per step %.4f%n", shared, perStep);
        }
    }
}
