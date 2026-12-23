// V1 · 2026-12-23 15:36 CST
import atlas.GradientClipping;
import atlas.TrainingStep;
import java.util.Random;

// Model: the length built with hypot over several arrays laid end to end; a clip is one common factor.
// 1. Length at most c, direction kept, short arrows untouched.  2. Clipping each array turns the arrow.
// 3. Not finite is refused.  4. Plain descent step at most rate c; step() is clip then update.
// 5. Page: factor 1/13, a spike in v halves after about 692.8 steps.
public class BkGradientClipping {
    static int checks = 0;
    static final double EPS = Math.ulp(1.0);

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-gradient-clipping " + what);
            System.exit(1);
        }
        checks++;
    }

    static double length(double[] x) {
        double l = 0;
        for (double v : x) {
            l = Math.hypot(l, v);
        }
        return l;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        int turned = 0;
        for (int t = 0; t < 2000; t++) {
            int n = 2 + r.nextInt(20);
            double scale = Math.pow(10, r.nextInt(9) - 4), c = Math.pow(10, r.nextInt(5) - 2);
            double[] g = new double[n];
            for (int i = 0; i < n; i++) {
                g[i] = scale * r.nextGaussian();
            }
            double[] was = g.clone();
            double got = GradientClipping.gradientClipping(g, c), want = length(was), eps = 4 * (n + 8) * EPS;
            check(Math.abs(got - want) <= eps * want, "length before");
            for (int i = 0; i < n; i++) {
                if (want <= c * (1 - eps)) {
                    check(g[i] == was[i], "short is left alone");
                } else if (want >= c * (1 + eps)) {
                    check(Math.abs(g[i] - was[i] * c / want) <= eps * Math.abs(g[i]), "one common factor");
                }
            }
            check(length(g) <= c * (1 + eps), "at most c");
            check(want <= c || Math.abs(length(g) - c) <= eps * c, "a long one ends at c");
            double[] head = java.util.Arrays.copyOfRange(was, 0, n / 2), tail = java.util.Arrays.copyOfRange(was, n / 2, n);
            if (length(head) > c && Math.abs(length(head) - length(tail)) > 0.1 * length(head)) {
                GradientClipping.gradientClipping(head, c);
                GradientClipping.gradientClipping(tail, c);
                if (Math.abs(head[0] / was[0] - tail[0] / was[n / 2]) > 1e-6) {
                    turned++;
                }
            }
            double[] w = new double[n];
            double rate = 0.1, moved = 0;
            for (int i = 0; i < n; i++) {
                moved = Math.hypot(moved, rate * g[i]);
            }
            check(moved <= rate * c * (1 + eps), "plain step at most rate c");
            double[] a = was.clone(), b = was.clone(), clipped = was.clone();
            TrainingStep.State sa = new TrainingStep.State(n), sb = new TrainingStep.State(n);
            double[] source = was;
            TrainingStep.Objective objective = (x, out) -> {
                System.arraycopy(source, 0, out, 0, out.length);
                return 1;
            };
            GradientClipping.step(a, objective, sa, 0.01, 0.1, c);
            GradientClipping.gradientClipping(clipped, c);
            TrainingStep.update(b, clipped, sb, 0.01, 0.1);
            check(java.util.Arrays.equals(a, b) && java.util.Arrays.equals(sa.v, sb.v), "step is clip then update");
        }
        check(turned > 50, "arrays clipped apart turn the arrow");
        for (double bad : new double[] {Double.NaN, Double.POSITIVE_INFINITY}) {
            boolean refused = false;
            try {
                GradientClipping.gradientClipping(new double[] {1, bad}, 1);
            } catch (ArithmeticException e) {
                refused = true;
            }
            check(refused, "not finite");
        }
        double[] page = {3, 4, 12};
        check(GradientClipping.gradientClipping(page, 1) == 13, "length 13");
        check(Math.abs(page[0] / 3 - 0.076923) <= 5e-7 && Math.abs(length(page) - 1) <= 8 * EPS, "factor 1/13");
        TrainingStep.State state = new TrainingStep.State(1);
        double[] w = {0};
        TrainingStep.update(w, new double[] {100}, state, 0.001, 0);
        double spike = state.v[0];
        int steps = 0;
        while (state.v[0] > spike / 2) {
            TrainingStep.update(w, new double[] {0}, state, 0.001, 0);
            steps++;
        }
        check(steps == 693, "page: halves after about 692.8 steps");
        check(Math.abs(Math.log(0.5) / Math.log(0.999) - 692.8) <= 0.05, "692.8");
        System.out.println("OK B-gradient-clipping checks=" + checks);
    }
}
