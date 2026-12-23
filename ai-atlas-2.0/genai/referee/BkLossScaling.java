// V1 · 2026-12-23 15:46 CST
import atlas.LossScaling;
import atlas.MixedPrecision;
import atlas.TrainingStep;
import java.util.Random;

// Model: an 11-bit number is found by trying both neighbours on the grid of its binade, and S is followed by
// a second state machine. 1. Gradient held, divided back, or refused.  2. Skip, halve, double; weights
// untouched on a skip.  3. Page numbers.  4. Clipping before dividing is another gradient.
public class BkLossScaling {
    static int checks = 0;
    static final double EPS = Math.ulp(1.0);

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-loss-scaling " + what);
            System.exit(1);
        }
        checks++;
    }

    static final MixedPrecision.Format HALF = new MixedPrecision.Format(11, -14, 15);

    /** Nearest number with 11 significant bits, ties to even, infinite from 65520 up. */
    static double half(double x) {
        double a = Math.abs(x), spacing = Math.pow(2, -24);
        while (spacing * 2048 <= a) {
            spacing *= 2;
        }
        double low = Math.floor(a / spacing), rest = a / spacing - low;
        double pick = rest > 0.5 || rest == 0.5 && low % 2 == 1 ? low + 1 : low;
        double r = pick * spacing;
        return Math.copySign(r >= 65536 ? Double.POSITIVE_INFINITY : r, x);
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int t = 0; t < 20000; t++) {
            double[] g = new double[1 + r.nextInt(4)];
            double s = Math.pow(2, r.nextInt(16));
            boolean over = false;
            for (int i = 0; i < g.length; i++) {
                g[i] = (r.nextDouble() - 0.5) * Math.pow(10, r.nextInt(13) - 9);
                over |= Double.isInfinite(half(g[i] * s));
            }
            double[] back = LossScaling.lossScaling(g, s, HALF);
            check((back == null) == over, "refused exactly on overflow");
            for (int i = 0; !over && i < g.length; i++) {
                check(back[i] == half(g[i] * s) / s, "held, then divided in wide numbers");
            }
        }
        int skips = 0, doubles = 0;
        for (int run = 0; run < 100; run++) {
            LossScaling.Scale scale = new LossScaling.Scale(1024);
            double factor = 1024;
            int clean = 0, interval = 1 + r.nextInt(5);
            double[] master = {1};
            TrainingStep.State state = new TrainingStep.State(1);
            for (int k = 0; k < 40; k++) {
                double g = r.nextInt(8) == 0 ? 1000 : r.nextDouble();
                boolean over = Double.isInfinite(half(g * factor));
                double before = master[0];
                int steps = state.steps;
                boolean done = LossScaling.step(master, (w, out) -> {
                    out[0] = g;
                    return 0;
                }, state, 0.001, 0, HALF, scale, interval);
                if (over) {
                    factor /= 2;
                    clean = 0;
                    skips++;
                    check(!done && master[0] == before && state.steps == steps, "a skip changes nothing");
                } else {
                    if (++clean == interval) {
                        factor *= 2;
                        clean = 0;
                        doubles++;
                    }
                    check(done && state.steps == steps + 1, "a clean step updates");
                }
                check(scale.factor == factor && scale.clean == clean, "S");
            }
        }
        check(skips > 50 && doubles > 50, "both branches were taken");
        double tiny = Math.pow(2, -24);
        check(Math.abs(tiny - 0.0000000596) <= 5e-11 && half(tiny) == tiny && half(tiny / 2) == 0, "page 2^-24");
        check(MixedPrecision.round(1e-8, HALF) == 0, "page: 0.00000001 rounds to 0");
        double[] back = LossScaling.lossScaling(new double[] {1e-8}, 1024, HALF);
        check(back[0] == 172 * tiny / 1024 && Math.abs(back[0] - 0.000000010012) <= 5e-13, "page: comes back");
        // the page's 0.00001024 is the product; the number held is 172 steps of 2^-24
        check(1e-8 * 1024 == 0.00001024 && Math.abs(172 * tiny - 0.00001025) <= 5e-9, "what is held");
        check(LossScaling.lossScaling(new double[] {100}, 1024, HALF) == null, "page: 100 overflows");
        check(LossScaling.lossScaling(new double[] {1e-12}, 1024, HALF)[0] == 0, "still too small");
        // limit 1: divide then clip gives 1; clip the scaled gradient then divide gives 1/1024
        double g = 4, s = 1024, right = Math.min(g * s / s, 1), wrong = Math.min(g * s, 1) / s;
        check(LossScaling.lossScaling(new double[] {g}, s, HALF)[0] == g && right == 1 && wrong == 1 / s,
                "order of clipping");
        System.out.println("OK B-loss-scaling checks=" + checks);
    }
}
