// V1 · 2026-12-23 15:44 CST
import atlas.ScalingLawFit;
import java.util.Random;

// Model: the slope as a sum over all pairs of points, sum dx dy / sum dx^2, and least squares tested by moving
// the answer. 1. a and k against both, on noisy data and on two points.  2. Exact power-law data returns.
// 3. A wrong floor misses a held-out size; page numbers.  4. Refusals.
// Left out: that real losses follow a power law (cited).
public class BkScalingLawFit {
    static int checks = 0;
    static final double EPS = Math.ulp(1.0);

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-scaling-law-fit " + what);
            System.exit(1);
        }
        checks++;
    }

    static double squares(double[] size, double[] loss, double floor, double a, double k) {
        double sum = 0;
        for (int i = 0; i < size.length; i++) {
            double e = Math.log(loss[i] - floor) - Math.log(a) - k * Math.log(size[i]);
            sum += e * e;
        }
        return sum;
    }

    static boolean refused(double[] size, double[] loss, double floor) {
        try {
            ScalingLawFit.scalingLawFit(size, loss, floor);
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int t = 0; t < 2000; t++) {
            int n = 2 + r.nextInt(8);
            double floor = 2 * r.nextDouble();
            double[] size = new double[n], loss = new double[n];
            for (int i = 0; i < n; i++) {
                size[i] = Math.pow(4, i) * (1000 + r.nextInt(1000));
                loss[i] = floor + 50 * Math.pow(size[i], -0.3) * Math.exp(0.2 * r.nextDouble() - 0.1);
            }
            double[] fit = ScalingLawFit.scalingLawFit(size, loss, floor);
            double top = 0, bottom = 0, level = 0;
            for (int i = 0; i < n; i++) {
                for (int j = i + 1; j < n; j++) {
                    double dx = Math.log(size[j] / size[i]);
                    top += dx * Math.log((loss[j] - floor) / (loss[i] - floor));
                    bottom += dx * dx;
                }
            }
            double k = top / bottom;
            for (int i = 0; i < n; i++) {
                level += (Math.log(loss[i] - floor) - k * Math.log(size[i])) / n;
            }
            // logs are below 40 and dx at least log 2: rounding stays far under 1e-9
            check(Math.abs(fit[1] - k) <= 1e-9, "slope");
            check(Math.abs(Math.log(fit[0]) - level) <= 1e-8, "intercept");
            double best = squares(size, loss, floor, fit[0], fit[1]);
            for (int s = -1; s <= 1; s += 2) {
                check(squares(size, loss, floor, fit[0] * (1 + 0.01 * s), fit[1]) > best, "a is least");
                check(squares(size, loss, floor, fit[0], fit[1] + 0.01 * s) > best, "k is least");
            }
        }
        double[] size = {1e6, 4e6, 16e6, 64e6}, loss = new double[4];
        for (int i = 0; i < 4; i++) {
            loss[i] = 1.5 + 200 * Math.pow(size[i], -0.4);
        }
        double[] right = ScalingLawFit.scalingLawFit(size, loss, 1.5), wrong = ScalingLawFit.scalingLawFit(size, loss, 0);
        double truth = 1.5 + 200 * Math.pow(10, -3.6);
        check(Math.abs(right[1] + 0.4) <= 1e-12 && Math.abs(right[0] - 200) <= 1e-9, "exact data");
        check(Math.abs(ScalingLawFit.predict(right, 1.5, 1e9) - truth) <= 1e-12, "held out");
        check(Math.abs(truth - 1.5502377286301916) <= 1e-12, "page 1.5502377286301916");
        check(Math.abs(wrong[1] + 0.079) <= 5e-4, "page -0.079");
        double low = ScalingLawFit.predict(wrong, 0, 1e9);
        check(Math.abs(low - 1.299) <= 5e-4 && low < 1.5, "page 1.299, below the floor");
        check(refused(new double[] {1}, new double[] {2}, 0), "one point");
        check(refused(new double[] {1, 2, 3}, new double[] {2, 1, 2}, 1), "loss at the floor");
        if (args.length > 0) {
            System.out.println("right " + right[0] + " " + right[1] + " wrong " + wrong[1] + " " + low);
        }
        System.out.println("OK B-scaling-law-fit checks=" + checks);
    }
}
