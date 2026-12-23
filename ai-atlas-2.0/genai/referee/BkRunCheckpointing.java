// V1 · 2026-12-23 15:45 CST
import atlas.RunCheckpointing;
import atlas.TrainingStep;
import java.util.Random;

// Model: a run that never stops, against one saved, restored and stepped; each field left out in turn; every
// shortened file. For the interval: failures at exponential times, where the exact best time between saves
// solves (1 - x) e^(x + c/M) = 1, x = tau/M, by bisection.  Left out: schedules, loss scale, dropout state.
public class BkRunCheckpointing {
    static int checks = 0;
    static final double EPS = Math.ulp(1.0);

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-run-checkpointing " + what);
            System.exit(1);
        }
        checks++;
    }

    static TrainingStep.Objective batch(long seed, int epoch, int position) {
        Random r = new Random(seed * 1000003L + epoch * 1009L + position);
        return (w, g) -> {
            double loss = 0;
            for (int i = 0; i < w.length; i++) {
                double e = w[i] - (2 * r.nextDouble() - 1);
                g[i] = 2 * e;
                loss += e * e;
            }
            return loss;
        };
    }

    static void step(RunCheckpointing.Run run) {
        TrainingStep.trainingStep(run.weights, batch(run.seed, run.epoch, run.position), run.state, 0.01, 0.1);
        run.position++;
    }

    static double[] next(RunCheckpointing.Run run) {
        step(run);
        return run.weights;
    }

    static double exactInterval(double c, double m) {
        double lo = 0, hi = 1;
        for (int i = 0; i < 200; i++) {
            double x = (lo + hi) / 2;
            // c/M + x + ln(1 - x) falls from c/M to minus infinity
            if (c / m + x + Math.log1p(-x) > 0) {
                lo = x;
            } else {
                hi = x;
            }
        }
        return lo * m;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int t = 0; t < 200; t++) {
            int size = 1 + r.nextInt(8);
            RunCheckpointing.Run run = new RunCheckpointing.Run();
            run.weights = new double[size];
            for (int i = 0; i < size; i++) {
                run.weights[i] = 2 * r.nextDouble() - 1;
            }
            run.state = new TrainingStep.State(size);
            run.seed = r.nextLong() >>> 20;
            run.epoch = r.nextInt(5);
            int before = 1 + r.nextInt(20);
            for (int i = 0; i < before; i++) {
                step(run);
            }
            byte[] saved = RunCheckpointing.runCheckpointing(run);
            check(saved.length == 4 + 3 * size * 8 + 3 * 4 + 8, "3 P numbers and a few counters");
            RunCheckpointing.Run back = RunCheckpointing.restore(saved);
            check(back.epoch == run.epoch && back.position == run.position && back.seed == run.seed
                    && back.state.steps == run.state.steps, "counters");
            double[] want = next(run).clone();
            check(java.util.Arrays.equals(next(back), want), "the next step is the same");
            for (int lost = 0; lost < 5; lost++) {
                RunCheckpointing.Run bad = RunCheckpointing.restore(saved);
                if (lost == 0) {
                    java.util.Arrays.fill(bad.state.m, 0);
                } else if (lost == 1) {
                    java.util.Arrays.fill(bad.state.v, 0);
                } else if (lost == 2) {
                    bad.state.steps = 0;
                } else if (lost == 3) {
                    bad.position = 0;
                } else {
                    bad.seed++;
                }
                check(!java.util.Arrays.equals(next(bad), want), "a field left out changes the run " + lost);
            }
            for (int cut = 0; cut < saved.length; cut++) {
                boolean refused = false;
                try {
                    RunCheckpointing.restore(java.util.Arrays.copyOf(saved, cut));
                } catch (java.io.UncheckedIOException e) {
                    refused = true;
                }
                check(refused, "half a file");
            }
        }
        double c = 60, m = 86400, tau = RunCheckpointing.interval(c, m);
        check(Math.abs(tau - 3219.937887599697) <= 1e-9, "page 3219.937887599697");
        check(tau < 3600 && tau > 3000, "page: a little under an hour");
        double cost = c / tau + tau / (2 * m);
        for (double other : new double[] {tau * 0.99, tau * 1.01}) {
            check(c / other + other / (2 * m) > cost, "first-order cost is least at tau");
        }
        // series: x = sqrt(2y) - (2/3) y with y = c/M, so tau over exact is 1 + 0.471 sqrt(y)
        for (double y : new double[] {1e-6, 1e-5, 1e-4, 60.0 / 86400, 1e-3, 1e-2}) {
            double off = RunCheckpointing.interval(y, 1) / exactInterval(y, 1) - 1;
            check(off >= 0.4 * Math.sqrt(y) && off <= 0.55 * Math.sqrt(y), "close when c is small against M");
        }
        // x < 0.9 because 0.9 + ln 0.1 < -1, so the ratio passes sqrt(2) / 0.9 = 1.57
        check(RunCheckpointing.interval(1, 1) / exactInterval(1, 1) > 1.5, "poor when c is not small");
        if (args.length > 0) {
            System.out.println("tau " + tau + " exact " + exactInterval(c, m));
        }
        System.out.println("OK B-run-checkpointing checks=" + checks);
    }
}
