// V1 · 2026-12-23 15:49 CST
import atlas.DenoisingObjective;
import atlas.ReverseSampling;
import java.util.Random;

// Model: (a) a noisy vector built by hand from a known clean vector and a known noise, so that a model which
// returns the true noise must lead back exactly; (b) for normal data of spread s, the exact deterministic path,
// on which x_t / sqrt(keep_t s^2 + 1 - keep_t) stays constant, so the ideal answer from start x at the last step
// is x s / sqrt(keep_T s^2 + 1 - keep_T).
// 1. step equals the Rule written out by hand (to 1e-12).
// 2. Told the true noise, one step from t to s lands on sqrt(keep_s) x0 + sqrt(1 - keep_s) eps, and step to 0 gives x0.
// 3. spaced: count + 1 entries from last to 0, never rising.
// 4. The sampler is deterministic, and keep_t = 0 gives no finite answer ("Breaks when").
// 5. Normal data, spread 2, best model, 1000 steps rising evenly from 0.0001 to 0.02, start 1: the results for
//    1, 5, 20, 100 and 1000 jumps print as on the page (to 4 places) and move closer to the ideal each time.
// 6. Page drill: from keep 0.504 to 0.72 with x = 1, e = 0.5 gives 1.0389203157935318.
public class BkReverseSampling {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-reverse-sampling " + what);
            System.exit(1);
        }
        checks++;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int trial = 0; trial < 1000; trial++) {
            int n = 1 + r.nextInt(6);
            double kt = 0.01 + 0.98 * r.nextDouble(), ks = kt + (1 - kt) * r.nextDouble();
            double[] keep = {1, ks, kt};
            double[] x0 = new double[n], eps = new double[n], xt = new double[n], e = new double[n];
            for (int i = 0; i < n; i++) {
                x0[i] = r.nextGaussian();
                eps[i] = r.nextGaussian();
                e[i] = r.nextGaussian();
                xt[i] = Math.sqrt(kt) * x0[i] + Math.sqrt(1 - kt) * eps[i];
            }
            double[] got = ReverseSampling.step(xt, 2, 1, keep, e);
            double[] toS = ReverseSampling.step(xt, 2, 1, keep, eps), toZero = ReverseSampling.step(xt, 2, 0, keep, eps);
            for (int i = 0; i < n; i++) {
                double clean = (xt[i] - Math.sqrt(1 - kt) * e[i]) / Math.sqrt(kt);
                check(Math.abs(got[i] - (Math.sqrt(ks) * clean + Math.sqrt(1 - ks) * e[i])) <= 1e-9 * (1 + Math.abs(clean)), "step is the Rule");
                check(Math.abs(toS[i] - (Math.sqrt(ks) * x0[i] + Math.sqrt(1 - ks) * eps[i])) <= 1e-9, "true noise lands on step s");
                check(Math.abs(toZero[i] - x0[i]) <= 1e-9, "true noise lands on the clean vector");
            }
        }
        for (int last = 1; last <= 60; last++) {
            for (int count = 1; count <= 60; count++) {
                int[] st = ReverseSampling.spaced(last, count);
                check(st.length == count + 1 && st[0] == last && st[count] == 0, "spaced ends");
                for (int i = 0; i < count; i++) {
                    check(st[i + 1] <= st[i], "spaced never rises");
                }
            }
        }
        double[] beta = new double[1000];
        for (int i = 0; i < 1000; i++) {
            beta[i] = 0.0001 + (0.02 - 0.0001) * i / 999;
        }
        double[] keep = new double[1001];
        keep[0] = 1;
        for (int t = 1; t <= 1000; t++) {
            keep[t] = keep[t - 1] * (1 - beta[t - 1]);
        }
        double s = 2;
        DenoisingObjective.Model best = DenoisingObjective.bestForNormalData(s, keep);
        double[] once = ReverseSampling.reverseSampling(new double[] {1}, ReverseSampling.spaced(1000, 7), keep, best);
        double[] again = ReverseSampling.reverseSampling(new double[] {1}, ReverseSampling.spaced(1000, 7), keep, best);
        check(once[0] == again[0], "deterministic");
        check(!Double.isFinite(ReverseSampling.step(new double[] {1}, 1, 0, new double[] {1, 0}, new double[] {0.5})[0]), "keep 0 has no finite answer");
        double ideal = s / Math.sqrt(keep[1000] * s * s + 1 - keep[1000]);
        int[] jumps = {1, 5, 20, 100, 1000};
        double[] page = {0.0254, 1.4724, 1.8545, 1.9699, 1.9969};
        double[] got = new double[jumps.length];
        double gap = Double.POSITIVE_INFINITY;
        for (int i = 0; i < jumps.length; i++) {
            got[i] = ReverseSampling.reverseSampling(new double[] {1}, ReverseSampling.spaced(1000, jumps[i]), keep, best)[0];
            check(Math.abs(got[i] - page[i]) < 0.00005, "page result for " + jumps[i] + " jumps");
            check(Math.abs(got[i] - ideal) < gap, "closer to the ideal with more jumps");
            gap = Math.abs(got[i] - ideal);
        }
        check(Math.abs(ideal - 2) < 0.001, "ideal about 2");
        double d = ReverseSampling.step(new double[] {1}, 2, 1, new double[] {1, 0.72, 0.504}, new double[] {0.5})[0];
        check(Math.abs(d - 1.0389203157935318) <= 1e-12, "page drill 1.0389");
        System.out.println("OK B-reverse-sampling checks=" + checks);
        if (args.length > 0) {
            System.out.printf("ideal %.6f; jumps 1, 5, 20, 100, 1000: %.6f %.6f %.6f %.6f %.6f; drill %.10f%n",
                    ideal, got[0], got[1], got[2], got[3], got[4], d);
        }
    }
}
