// V1 · 2026-12-23 16:05 CST
import atlas.GradientDescent;
import atlas.LearningRateSchedule;
import atlas.MinibatchSgd;
import atlas.SeededRandomness;
import java.util.Random;

/**
 * Referee for B-learning-rate-schedule. The second models: the decay written as
 * floor + (peak - floor) cos^2(pi x / 2), the same curve by the half-angle identity; a hand replay
 * of the scheduled walk; the settled jitter found by iterating the variance recursion and by a
 * seeded AR(1) run; noiseless walks on a parabola replayed step by step. Every bound was
 * derived before the first run.
 *  1. the numbers: step 49 of a 100-step ramp to 0.1 is 0.05 (within 4 u); the settled spreads for
 *     curvature 2, noise 4 and steps 0.1 and 0.05 are 0.1111... and 0.05263... (within 1e-12);
 *  2. the ramp: eta_t = peak (t + 1) / W within 2 u relative, rising every step;
 *  3. the decay: equal to the half-angle model within 8 u of the peak; peak at t = W and the
 *     midpoint (peak + floor) / 2 within 4 u of the peak; never rising by more than 8 u of the peak;
 *     floor <= eta_t <= peak within those bounds; exactly the floor from t = T on;
 *  4. train() equals a hand replay of the same seeded draws, with step t taken at the step size the
 *     schedule gives for t (judged in 2 and 3), exactly;
 *  5. the Logic: iterating V' = (1 - eta c)^2 V + eta^2 s2 from 0 settles on noiseFloor within
 *     1e-12 relative; a seeded run of w' = (1 - eta c) w - eta xi for 10^6 steps has that variance
 *     within 6 sd of the AR(1) sample variance (sd = V sqrt(2 (1 + r^2) / (N (1 - r^2)))); the
 *     spread over eta tends to s2 / (2 c) as eta goes to 0 (within 2 eta c relative);
 *  6. the Breaks-when: a noiseless walk on c w^2 / 2 under the schedule is replayed exactly; when
 *     peak c < 2 the knob shrinks over the run, when peak c > 2 the step at the peak makes it grow.
 */
public class BkLearningRateSchedule {
    static final double U = 0x1p-53;
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-learning-rate-schedule " + why);
            System.exit(1);
        }
    }

    /** The decay by the half-angle identity. */
    static double model(int t, int w, int total, double peak, double floor) {
        if (t < w) return peak * (t + 1) / w;
        if (t >= total) return floor;
        double c = Math.cos(Math.PI * (t - w) / (total - w) / 2);
        return floor + (peak - floor) * c * c;
    }

    public static void main(String[] args) {
        boolean show = args.length > 0;
        Random r = new Random(12345L);

        // 1. the numbers
        double s49 = LearningRateSchedule.learningRateSchedule(49, 100, 1000, 0.1, 0);
        need(Math.abs(s49 - 0.05) <= 4 * U * 0.05, "step 50 of the ramp is not 0.05");
        double nf1 = LearningRateSchedule.noiseFloor(2, 4, 0.1), nf2 = LearningRateSchedule.noiseFloor(2, 4, 0.05);
        need(Math.abs(nf1 - 0.11111111111111112) <= 1e-12, "the spread at step 0.1 is not 0.111");
        need(Math.abs(nf2 - 0.052631578947368425) <= 1e-12, "the spread at step 0.05 is not 0.0526");

        // 2 and 3. the curve
        for (int trial = 0; trial < 3000; trial++) {
            int w = 1 + r.nextInt(200), total = w + 1 + r.nextInt(2000);
            double peak = Math.pow(10, -4 + 4 * r.nextDouble());
            double floor = trial % 3 == 0 ? 0 : peak * r.nextDouble() * 0.5;
            double prev = 0;
            for (int t = 0; t < total + 50; t++) {
                double e = LearningRateSchedule.learningRateSchedule(t, w, total, peak, floor);
                if (t < w) {
                    need(Math.abs(e - peak * (t + 1) / w) <= 2 * U * e, "the ramp is not peak (t + 1) / W");
                    need(e > prev, "the ramp does not rise");
                } else if (t < total) {
                    need(Math.abs(e - model(t, w, total, peak, floor)) <= 8 * U * peak, "the decay is not half a cosine");
                    need(e <= prev + 8 * U * peak, "the decay rises");
                    need(e >= floor - 8 * U * peak && e <= peak * (1 + 8 * U), "the step leaves [floor, peak]");
                    if (t == w) need(Math.abs(e - peak) <= 4 * U * peak, "the decay does not start at the peak");
                    if ((total - w) % 2 == 0 && t - w == (total - w) / 2) {
                        need(Math.abs(e - (peak + floor) / 2) <= 4 * U * peak, "the midpoint is not halfway");
                    }
                } else {
                    need(e == floor, "after the run the step is not the floor");
                }
                prev = e;
            }
        }

        // 4. train() replayed by hand
        double[][] x = {{1}, {2}, {3}, {4}, {5}};
        double[] y = {2.2, 2.9, 4.1, 5.2, 5.8};
        MinibatchSgd.BatchGradient slope = (k, xs, ys) -> {
            double gw = 0, gb = 0;
            for (int i = 0; i < ys.length; i++) {
                double miss = k[0] * xs[i][0] + k[1] - ys[i];
                gw += 2 * miss * xs[i][0];
                gb += 2 * miss;
            }
            return new double[] {gw / ys.length, gb / ys.length};
        };
        for (int trial = 0; trial < 1000; trial++) {
            int w = 1 + r.nextInt(20), total = w + r.nextInt(60);
            double peak = 0.001 + 0.03 * r.nextDouble(), floor = peak * 0.1 * r.nextDouble();
            int batch = 1 + r.nextInt(3);
            long seed = r.nextLong();
            double[] got = LearningRateSchedule.train(slope, x, y, new double[] {0, 0}, w, total, peak, floor, batch, seed);
            SeededRandomness hr = new SeededRandomness(seed);
            double[] k = {0, 0};
            for (int t = 0; t < total; t++) {
                int[] rows = MinibatchSgd.draw(hr, y.length, batch);
                double[][] xs = new double[batch][];
                double[] ys = new double[batch];
                for (int i = 0; i < batch; i++) {
                    xs[i] = x[rows[i]];
                    ys[i] = y[rows[i]];
                }
                double eta = LearningRateSchedule.learningRateSchedule(t, w, total, peak, floor);
                double[] g = slope.at(k, xs, ys);
                k = new double[] {k[0] - eta * g[0], k[1] - eta * g[1]};
            }
            need(got[0] == k[0] && got[1] == k[1], "train is not the scheduled walk");
        }

        // 5. the Logic: the settled jitter
        double[][] cases = {{2, 4, 0.1}, {2, 4, 0.05}, {0.5, 1, 0.3}, {10, 2, 0.15}};
        for (double[] cs : cases) {
            double c = cs[0], s2 = cs[1], eta = cs[2];
            double v = 0;
            for (int t = 0; t < 100000; t++) v = (1 - eta * c) * (1 - eta * c) * v + eta * eta * s2;
            double nf = LearningRateSchedule.noiseFloor(c, s2, eta);
            need(Math.abs(v - nf) <= 1e-12 * nf, "the variance recursion does not settle on noiseFloor");
        }
        double c5 = 2, s25 = 4, eta5 = 0.1, rho = 1 - eta5 * c5;
        Random g = new Random(777L);
        double wv = 0, sum = 0, sq = 0;
        int burn = 1000, steps = 1000000;
        for (int t = 0; t < burn + steps; t++) {
            wv = rho * wv - eta5 * Math.sqrt(s25) * g.nextGaussian();
            if (t >= burn) {
                sum += wv;
                sq += wv * wv;
            }
        }
        double sampleVar = sq / steps - (sum / steps) * (sum / steps);
        double vTrue = LearningRateSchedule.noiseFloor(c5, s25, eta5);
        double sdVar = vTrue * Math.sqrt(2 * (1 + rho * rho) / (steps * (1 - rho * rho)));
        need(Math.abs(sampleVar - vTrue) <= 6 * sdVar, "a simulated walk does not jitter with noiseFloor's variance");
        for (double eta : new double[] {1e-3, 1e-4, 1e-6}) {
            double ratio = LearningRateSchedule.noiseFloor(2, 4, eta) / eta;
            need(Math.abs(ratio - 1.0) <= 2 * eta * 2, "the spread is not proportional to the step for small steps");
        }

        // 6. the Breaks-when
        int grew = 0, shrank = 0;
        for (int trial = 0; trial < 4000; trial++) {
            int w = 1 + r.nextInt(30), total = w + 1 + r.nextInt(200);
            double c = 0.5 + 20 * r.nextDouble();
            double peakC = trial % 2 == 0 ? 0.2 + 1.7 * r.nextDouble() : 2.1 + 1.5 * r.nextDouble();
            double peak = peakC / c, floor = peak * 0.05 * r.nextDouble();
            MinibatchSgd.BatchGradient para = (k, xs, ys) -> new double[] {c * k[0]};
            double[] end = LearningRateSchedule.train(para, x, y, new double[] {1}, w, total, peak, floor, 1, 9L);
            double kk = 1;
            for (int t = 0; t < total; t++) kk -= LearningRateSchedule.learningRateSchedule(t, w, total, peak, floor) * (c * kk);
            need(end[0] == kk, "the noiseless walk does not take step eta_t at step t");
            if (peakC < 2) {
                need(Math.abs(end[0]) < 1, "with peak c below 2 the knob did not shrink");
                shrank++;
            } else {
                double[] atPeak = LearningRateSchedule.train(para, x, y, new double[] {1}, w, w + 1, peak, floor, 1, 9L);
                double[] before = LearningRateSchedule.train(para, x, y, new double[] {1}, w, w, peak, floor, 1, 9L);
                need(Math.abs(atPeak[0]) > Math.abs(before[0]), "with peak c above 2 the peak step did not grow the knob");
                grew++;
            }
        }

        System.out.println("OK B-learning-rate-schedule checks=" + checks);
        if (show) {
            System.out.println("step 49 of the ramp: " + s49 + "; spreads " + nf1 + ", " + nf2);
            System.out.println("simulated jitter variance " + sampleVar + " against " + vTrue + " (sd " + sdVar + ")");
            System.out.println("runs: shrank " + shrank + ", grew at the peak " + grew);
        }
    }
}
