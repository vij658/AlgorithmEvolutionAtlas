// V1 · 2026-12-23 15:50 CST
import atlas.FlowMatching;
import java.util.Random;

// Model: the straight line written by hand; the best velocity rebuilt with plain normal densities (no shift by the
// largest score) as E[data | x] moved to the time left; and a seeded simulation of training pairs.
// 1. The loss of one pair equals the line and its slope written out (to 1e-12).
// 2. bestForPoints equals (E[data | x_t = x] - x) / (1 - t) with weights exp(-|x - t d|^2 / (2 (1 - t)^2)), in one
//    and two dimensions, for times below 0.6 so that no density underflows (to 1e-9 relative).
// 3. On 200000 seeded pairs the best velocity scores below the same velocity shifted by 0.3: the expected gap is
//    0.09 per number, and the cross term has standard deviation below 0.6 sqrt(var/N) < 0.01, so the gap is positive.
// 4. With one data point, Euler steps land on it for every step count 1 to 50 (to 1e-9).
// 5. At time 1 the velocity has no finite value ("Breaks when").
// 6. Page: data -2 and +2, start 0.5: velocity -0.5 at time 0, 0 after one step, 1.5232 after two, 2 after 4, 10, 100.
public class BkFlowMatching {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-flow-matching " + what);
            System.exit(1);
        }
        checks++;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        // 1
        for (int trial = 0; trial < 500; trial++) {
            int n = 1 + r.nextInt(5);
            double time = r.nextDouble();
            double[] data = new double[n], noise = new double[n];
            for (int i = 0; i < n; i++) {
                data[i] = r.nextGaussian() * 2;
                noise[i] = r.nextGaussian();
            }
            double[] bias = {r.nextGaussian()};
            FlowMatching.Velocity guess = (x, t) -> {
                double[] out = new double[x.length];
                for (int i = 0; i < x.length; i++) {
                    out[i] = -x[i] + t + bias[0];
                }
                return out;
            };
            double want = 0;
            for (int i = 0; i < n; i++) {
                double point = (1 - time) * noise[i] + time * data[i];
                double target = data[i] - noise[i];
                double v = -point + time + bias[0];
                want += (v - target) * (v - target);
            }
            check(Math.abs(FlowMatching.flowMatching(data, noise, time, guess) - want / n) <= 1e-12, "loss of one pair");
        }
        // 2
        for (int trial = 0; trial < 300; trial++) {
            int dim = 1 + r.nextInt(2), count = 1 + r.nextInt(4);
            double[][] pts = new double[count][dim];
            for (double[] p : pts) {
                for (int i = 0; i < dim; i++) {
                    p[i] = r.nextGaussian() * 2;
                }
            }
            double time = 0.6 * r.nextDouble();
            double[] x = new double[dim];
            for (int i = 0; i < dim; i++) {
                x[i] = r.nextGaussian();
            }
            double[] mean = new double[dim];
            double total = 0;
            for (double[] p : pts) {
                double sq = 0;
                for (int i = 0; i < dim; i++) {
                    sq += (x[i] - time * p[i]) * (x[i] - time * p[i]);
                }
                double w = Math.exp(-sq / (2 * (1 - time) * (1 - time)));
                total += w;
                for (int i = 0; i < dim; i++) {
                    mean[i] += w * p[i];
                }
            }
            double[] v = FlowMatching.bestForPoints(pts).at(x, time);
            for (int i = 0; i < dim; i++) {
                double want = (mean[i] / total - x[i]) / (1 - time);
                check(Math.abs(v[i] - want) <= 1e-9 * (1 + Math.abs(want)), "best velocity from densities");
            }
        }
        // 3
        double[][] two = {{-2}, {2}};
        FlowMatching.Velocity best = FlowMatching.bestForPoints(two);
        FlowMatching.Velocity shifted = (x, t) -> new double[] {best.at(x, t)[0] + 0.3};
        double bestLoss = 0, shiftLoss = 0;
        int pairs = 200000;
        for (int c = 0; c < pairs; c++) {
            double[] data = two[r.nextInt(2)], noise = {r.nextGaussian()};
            double time = 0.95 * r.nextDouble();
            bestLoss += FlowMatching.flowMatching(data, noise, time, best);
            shiftLoss += FlowMatching.flowMatching(data, noise, time, shifted);
        }
        check(shiftLoss > bestLoss, "the best velocity scores lowest");
        // 4
        for (int steps = 1; steps <= 50; steps++) {
            double[] d = {r.nextGaussian() * 3, r.nextGaussian()};
            double[] start = {r.nextGaussian(), r.nextGaussian()};
            double[] end = FlowMatching.sample(start, steps, FlowMatching.bestForPoints(new double[][] {d}));
            check(Math.abs(end[0] - d[0]) <= 1e-9 && Math.abs(end[1] - d[1]) <= 1e-9, "one point is reached in any step count");
        }
        // 5
        check(!Double.isFinite(FlowMatching.bestForPoints(two).at(new double[] {0.5}, 1)[0]), "time 1 has no finite velocity");
        // 6
        double v0 = best.at(new double[] {0.5}, 0)[0];
        check(Math.abs(v0 + 0.5) <= 1e-12, "starting velocity -0.5");
        double[] ends = new double[5];
        int[] counts = {1, 2, 4, 10, 100};
        for (int i = 0; i < 5; i++) {
            ends[i] = FlowMatching.sample(new double[] {0.5}, counts[i], best)[0];
        }
        check(Math.abs(ends[0]) <= 1e-12, "one step lands on the mean 0");
        check(Math.abs(ends[1] - 1.5232) < 0.00005, "two steps 1.5232");
        for (int i = 2; i < 5; i++) {
            check(Math.abs(ends[i] - 2) <= 1e-9, counts[i] + " steps reach 2");
        }
        System.out.println("OK B-flow-matching checks=" + checks);
        if (args.length > 0) {
            System.out.printf("velocity at 0: %.6f; ends %s %s %s %s %s%n", v0, ends[0], ends[1], ends[2], ends[3], ends[4]);
            System.out.printf("average loss: best %.5f, shifted by 0.3 %.5f%n", bestLoss / pairs, shiftLoss / pairs);
        }
    }
}
