// V1 · 2026-12-23 15:36 CST
import atlas.TrainingStep;
import atlas.WarmupAndDecay;
import java.util.Random;

// Model: the climb in equal increments of peak / W, then floor + range cos^2(pi done / 2).
// 1. Every step of small schedules.  2. Shape: rises, falls, floor after T.  3. step() uses the count of
// the optimiser state, so a count reset to 0 warms up again.  4. Page numbers.  Left out: noise near a low point.
public class BkWarmupAndDecay {
    static int checks = 0;
    static final double EPS = Math.ulp(1.0);

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-warmup-and-decay " + what);
            System.exit(1);
        }
        checks++;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int k = 0; k < 500; k++) {
            int warm = 1 + r.nextInt(30), total = warm + 1 + r.nextInt(60);
            double peak = 0.001 + r.nextDouble(), floor = peak * r.nextDouble(), climb = 0, before = 0;
            for (int t = 0; t < total + 10; t++) {
                double want;
                if (t < warm) {
                    climb += peak / warm;
                    want = climb;
                } else if (t < total) {
                    double c = Math.cos(Math.PI * (t - warm) / (total - warm) / 2);
                    want = floor + (peak - floor) * c * c;
                } else {
                    want = floor;
                }
                double got = WarmupAndDecay.warmupAndDecay(t, peak, warm, total, floor);
                check(Math.abs(got - want) <= 100 * EPS * peak, "model");
                if (t > 0) {
                    check(t <= warm ? got >= before - 4 * EPS * peak : got <= before + 4 * EPS * peak, "shape");
                }
                before = got;
            }
        }
        TrainingStep.Objective slope = (w, g) -> { g[0] = 1; return 0; };
        TrainingStep.State state = new TrainingStep.State(1);
        double[] w = {0};
        for (int t = 0; t < 30; t++) {
            double was = w[0];
            WarmupAndDecay.step(w, slope, state, 0.1, 10, 25, 0.01, 0);
            // a constant gradient moves by rate / (1 + 1e-8)
            check(Math.abs((was - w[0]) - WarmupAndDecay.warmupAndDecay(t, 0.1, 10, 25, 0.01)) <= 1e-8, "rate of step t");
        }
        double was = w[0];
        WarmupAndDecay.step(w, slope, new TrainingStep.State(1), 0.1, 10, 25, 0.01, 0);
        check(Math.abs((was - w[0]) - 0.01) <= 1e-8, "a count reset to 0 warms up again");
        double peak = 0.0003, floor = 0.00003;
        check(Math.abs(WarmupAndDecay.warmupAndDecay(500, peak, 1000, 10000, floor) - 0.0001503) <= 1e-12, "page t=500");
        check(Math.abs(WarmupAndDecay.warmupAndDecay(999, peak, 1000, 10000, floor) - peak) <= 1e-18, "page peak");
        check(Math.abs(WarmupAndDecay.warmupAndDecay(5500, peak, 1000, 10000, floor) - 0.000165) <= 1e-12, "page midpoint");
        for (int t : new int[] {10000, 10001, 1000000}) {
            check(Math.abs(WarmupAndDecay.warmupAndDecay(t, peak, 1000, 10000, floor) - floor) <= 1e-18, "page floor");
        }
        boolean refused = false;
        try {
            WarmupAndDecay.warmupAndDecay(0, peak, 10, 10, floor);
        } catch (IllegalArgumentException e) {
            refused = true;
        }
        check(refused, "warmup < total");
        System.out.println("OK B-warmup-and-decay checks=" + checks);
    }
}
