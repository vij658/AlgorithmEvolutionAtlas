// V1 · 2026-12-23 15:46 CST
import atlas.ForwardNoising;
import java.util.Random;

// Model: the slow way. Run the small steps one after another with a fresh independent draw each time,
// and compare with the one jump of the Rule, both by an exact identity and by a seeded simulation.
// 1. keep[t] equals the product of (1 - beta) taken directly, and the naive 1 - sum(beta) is wrong for the page's betas.
// 2. Identity: two small steps with noises e1, e2 equal one jump with the single noise
//    (sqrt(1 - b2) sqrt(b1) e1 + sqrt(b2) e2) / sqrt(1 - keep2), whose coefficients square-sum to 1 (to 1e-12).
// 3. Simulation: t steps one by one on 200000 copies; mean and variance of x_t against sqrt(keep) x0 and 1 - keep,
//    within six standard deviations (mean: sd sqrt(1-keep)/sqrt(N); variance: sd (1-keep) sqrt(2/(N-1))).
// 4. A broken jump (clean part not shrunk) is caught by the same mean test.
// 5. A beta above 1 gives no value (NaN), as "Breaks when" says.
// 6. Page: keep_3 = 0.504, coefficients 0.7099 and 0.7043; 1000 steps from 0.0001 to 0.02 give keep 0.000040
//    and a clean multiplier 0.0064 (each to the page's last printed digit).
public class BkForwardNoising {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-forward-noising " + what);
            System.exit(1);
        }
        checks++;
    }

    static double[] linear(int steps, double lo, double hi) {
        double[] beta = new double[steps];
        for (int i = 0; i < steps; i++) {
            beta[i] = lo + (hi - lo) * i / (steps - 1);
        }
        return beta;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        // 1. the keep table
        for (int trial = 0; trial < 200; trial++) {
            double[] beta = new double[1 + r.nextInt(40)];
            for (int i = 0; i < beta.length; i++) {
                beta[i] = r.nextDouble() * 0.5;
            }
            double[] keep = ForwardNoising.keep(beta);
            check(keep.length == beta.length + 1 && keep[0] == 1, "table shape");
            for (int t = 1; t <= beta.length; t++) {
                double direct = 1;
                for (int i = 0; i < t; i++) {
                    direct *= 1 - beta[i];
                }
                check(Math.abs(keep[t] - direct) <= 1e-15, "keep is the product");
            }
        }
        double[] page = {0.1, 0.2, 0.3};
        double naive = 1 - (0.1 + 0.2 + 0.3);
        check(Math.abs(ForwardNoising.keep(page)[3] - naive) > 0.1, "naive 1 - sum(beta) differs");

        // 2. two steps are one jump
        for (int trial = 0; trial < 2000; trial++) {
            double b1 = r.nextDouble() * 0.9, b2 = r.nextDouble() * 0.9;
            int n = 1 + r.nextInt(8);
            double[] x0 = new double[n], e1 = new double[n], e2 = new double[n];
            for (int i = 0; i < n; i++) {
                x0[i] = r.nextGaussian();
                e1[i] = r.nextGaussian();
                e2[i] = r.nextGaussian();
            }
            double[] two = ForwardNoising.step(ForwardNoising.step(x0, b1, e1), b2, e2);
            double keep2 = ForwardNoising.keep(new double[] {b1, b2})[2];
            double a = Math.sqrt(1 - b2) * Math.sqrt(b1) / Math.sqrt(1 - keep2), c = Math.sqrt(b2) / Math.sqrt(1 - keep2);
            check(Math.abs(a * a + c * c - 1) <= 1e-12, "combined noise has variance 1");
            double[] one = ForwardNoising.forwardNoising(x0, keep2, ForwardNoising.mix(e1, a, e2, c));
            for (int i = 0; i < n; i++) {
                check(Math.abs(one[i] - two[i]) <= 1e-12, "two steps equal one jump");
            }
        }

        // 3 and 4. simulation
        int copies = 200000;
        double x0 = 1.5;
        double[][] schedules = {page, linear(50, 0.0001, 0.05)};
        double lastMean = 0, lastVar = 0;
        for (double[] beta : schedules) {
            double[] keep = ForwardNoising.keep(beta);
            int t = beta.length;
            double sum = 0, sq = 0, brokenSum = 0;
            for (int c = 0; c < copies; c++) {
                double[] x = {x0};
                for (int s = 0; s < t; s++) {
                    x = ForwardNoising.step(x, beta[s], new double[] {r.nextGaussian()});
                }
                sum += x[0];
                sq += x[0] * x[0];
                brokenSum += x0 + Math.sqrt(1 - keep[t]) * r.nextGaussian();
            }
            double mean = sum / copies, var = (sq - copies * mean * mean) / (copies - 1);
            double sdMean = Math.sqrt(1 - keep[t]) / Math.sqrt(copies);
            double sdVar = (1 - keep[t]) * Math.sqrt(2.0 / (copies - 1));
            check(Math.abs(mean - Math.sqrt(keep[t]) * x0) <= 6 * sdMean, "simulated mean");
            check(Math.abs(var - (1 - keep[t])) <= 6 * sdVar, "simulated variance");
            check(Math.abs(brokenSum / copies - Math.sqrt(keep[t]) * x0) > 6 * sdMean, "broken jump caught");
            lastMean = mean;
            lastVar = var;
        }

        // 5. beta above 1
        double[] badKeep = ForwardNoising.keep(new double[] {0.5, 1.2});
        check(Double.isNaN(ForwardNoising.forwardNoising(new double[] {1}, badKeep[2], new double[] {0.3})[0]), "beta above 1 has no value");

        // 6. page numbers
        double k3 = ForwardNoising.keep(page)[3];
        check(Math.abs(k3 - 0.504) <= 1e-12, "keep_3");
        check(Math.abs(Math.sqrt(k3) - 0.7099) < 0.00005, "clean coefficient 0.7099");
        check(Math.abs(Math.sqrt(1 - k3) - 0.7043) < 0.00005, "noise coefficient 0.7043");
        double k1000 = ForwardNoising.keep(linear(1000, 0.0001, 0.02))[1000];
        check(Math.abs(k1000 - 0.000040) < 0.0000005, "keep_1000");
        check(Math.abs(Math.sqrt(k1000) - 0.0064) < 0.00005, "clean multiplier after 1000 steps");
        System.out.println("OK B-forward-noising checks=" + checks);
        if (args.length > 0) {
            System.out.printf("keep_3 %.6f, coefficients %.6f and %.6f%n", k3, Math.sqrt(k3), Math.sqrt(1 - k3));
            System.out.printf("keep_1000 %.8f, clean multiplier %.6f%n", k1000, Math.sqrt(k1000));
            System.out.printf("50-step simulation: mean %.5f, variance %.5f%n", lastMean, lastVar);
        }
    }
}
