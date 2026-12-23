// V1 · 2026-12-23 15:48 CST
import atlas.L1Sparsity;
import java.util.Random;

/**
 * Referee for B-l1-sparsity. The second models: the one-weight problem (w - a)^2 / 2 + lambda |w|
 * minimised by direct search over many trial points, and its optimality conditions checked case by
 * case. Every bound was derived before the first run.
 *  1. soft(v, t) is sign(v) max(|v| - t, 0), exactly, for dyadic v and t;
 *  2. the Logic: soft(a, lambda) is no worse than 4000 trial points of the one-weight total (within
 *     4 u of its size), and meets the conditions exactly in dyadic numbers: when |a| > lambda the
 *     slope w - a + lambda sign(w) is 0; otherwise the answer is exactly 0;
 *  3. with lambda w^2 / 2 instead the answer a / (1 + lambda) beats the same trial points and is 0
 *     only when a is: the absolute penalty makes zeros, the squared one does not;
 *  4. the two-part walk: with eta = 1 one step from anywhere lands on soft(a, lambda) for every
 *     weight (within 1e-9, the error of the central difference with h = 1e-4 on a quadratic is
 *     rounding only); with eta = 0.5 the walk converges there (200 steps of a factor 0.5); weak
 *     pulls end exactly at 0;
 *  5. the Breaks-when: with two equal columns, (w1 + w2 - a)^2 / 2 + lambda (|w1| + |w2|) costs
 *     the same for (s, 0), (s / 2, s / 2) and (0, s), exactly in dyadic numbers; and a strong pull
 *     still loses lambda: the answer is a - lambda, not a;
 *  6. the numbers with lambda = 0.5: a = 0.3 gives 0 and 0.2; a = 2 gives 1.5 and 1.33.
 * Left out: the Fact that the lasso tends to make zeros on real data (F-A0-018), a claim about data.
 */
public class BkL1Sparsity {
    static final double U = 0x1p-53;
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-l1-sparsity " + why);
            System.exit(1);
        }
    }

    static double total(double w, double a, double lambda) {
        return (w - a) * (w - a) / 2 + lambda * Math.abs(w);
    }

    static double totalSq(double w, double a, double lambda) {
        return (w - a) * (w - a) / 2 + lambda * w * w / 2;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);

        // 1 and 2. soft, and the one-weight problem
        for (int trial = 0; trial < 3000; trial++) {
            double a = Math.scalb((double) (r.nextInt(257) - 128), -5), lambda = Math.scalb((double) r.nextInt(64), -5);
            double s = L1Sparsity.soft(a, lambda);
            double want = Math.signum(a) * Math.max(Math.abs(a) - lambda, 0);
            need(s == want, "soft is not sign(v) max(|v| - t, 0)");
            if (Math.abs(a) > lambda) need(s - a + lambda * Math.signum(s) == 0, "the slope is not 0 at the answer");
            else need(s == 0, "a weak pull does not give exactly 0");
            double best = total(s, a, lambda);
            for (int k = 0; k < 4000; k++) {
                double w = (r.nextDouble() * 2 - 1) * (Math.abs(a) + lambda + 1);
                need(best <= total(w, a, lambda) + 4 * U * (1 + best), "a trial point beats the soft answer");
            }
            double sq = a / (1 + lambda), bestSq = totalSq(sq, a, lambda);
            for (int k = 0; k < 400; k++) {
                double w = (r.nextDouble() * 2 - 1) * (Math.abs(a) + 1);
                need(bestSq <= totalSq(w, a, lambda) + 4 * U * (1 + bestSq), "a trial point beats a / (1 + lambda)");
            }
            need((sq == 0) == (a == 0), "the squared penalty made a zero from a nonzero pull");
        }

        // 4. the two-part walk
        for (int trial = 0; trial < 500; trial++) {
            int n = 1 + r.nextInt(6);
            double[] a = new double[n], w0 = new double[n];
            for (int j = 0; j < n; j++) {
                a[j] = 2 * r.nextGaussian();
                w0[j] = 2 * r.nextGaussian();
            }
            double lambda = 0.1 + r.nextDouble();
            java.util.function.ToDoubleFunction<double[]> loss = w -> {
                double s = 0;
                for (int j = 0; j < n; j++) s += (w[j] - a[j]) * (w[j] - a[j]) / 2;
                return s;
            };
            double[] one = L1Sparsity.l1Sparsity(loss, w0, 1, lambda, 1, 1e-4);
            double[] many = L1Sparsity.l1Sparsity(loss, w0, 0.5, lambda, 200, 1e-4);
            for (int j = 0; j < n; j++) {
                double target = L1Sparsity.soft(a[j], lambda);
                need(Math.abs(one[j] - target) <= 1e-9, "one step with eta = 1 does not land on the answer");
                need(Math.abs(many[j] - target) <= 1e-9, "the walk does not head for the answer");
                if (Math.abs(a[j]) < lambda - 1e-6) need(one[j] == 0 && many[j] == 0, "a weak pull does not end exactly at 0");
            }
        }

        // 5. the Breaks-when
        for (int trial = 0; trial < 2000; trial++) {
            double s = Math.scalb((double) (r.nextInt(65) - 32), -3), a = Math.scalb((double) (r.nextInt(65) - 32), -3);
            double lambda = Math.scalb((double) r.nextInt(16), -3);
            double c1 = (s + 0 - a) * (s + 0 - a) / 2 + lambda * (Math.abs(s) + 0);
            double c2 = (s / 2 + s / 2 - a) * (s / 2 + s / 2 - a) / 2 + lambda * (Math.abs(s / 2) + Math.abs(s / 2));
            double c3 = (0 + s - a) * (0 + s - a) / 2 + lambda * (0 + Math.abs(s));
            need(c1 == c2 && c2 == c3, "splits of one weight between equal columns do not cost the same");
        }
        need(L1Sparsity.soft(2, 0.5) == 2 - 0.5, "a strong pull does not lose lambda");

        // 6. the numbers
        need(L1Sparsity.soft(0.3, 0.5) == 0, "a = 0.3 does not give 0");
        need(Math.abs(0.3 / 1.5 - 0.2) <= 2 * U, "a = 0.3 does not give 0.2 under the squared penalty");
        need(L1Sparsity.soft(2, 0.5) == 1.5, "a = 2 does not give 1.5");
        need(Math.round(2 / 1.5 * 100) == 133, "a = 2 does not give 1.33 under the squared penalty");

        System.out.println("OK B-l1-sparsity checks=" + checks);
    }
}
