// V1 · 2026-12-23 15:44 CST
import atlas.MixedPrecision;
import atlas.TrainingStep;
import java.util.Random;

// Model: Java's float cast (24 bits, ties to even) and, for 11 bits, a search through every number of the
// format. 1. Rounding against both.  2. One step: rounded weights go in, the rounded gradient moves the wide
// weights (first Adam step in closed form).  3. Updates lost in the short format; overflow, underflow.
// Left out: rounding inside each matrix product.
public class BkMixedPrecision {
    static int checks = 0;
    static final double EPS = Math.ulp(1.0);

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-mixed-precision " + what);
            System.exit(1);
        }
        checks++;
    }

    static final MixedPrecision.Format SINGLE = new MixedPrecision.Format(24, -126, 127);
    static final MixedPrecision.Format HALF = new MixedPrecision.Format(11, -14, 15);

    static double nearest(double[] all, double x) {
        double a = Math.abs(x);
        // one step past the largest number stands for infinity
        if (a >= (all[all.length - 2] + all[all.length - 1]) / 2) {
            return Math.copySign(Double.POSITIVE_INFINITY, x);
        }
        int lo = 0, hi = all.length - 1;
        while (hi - lo > 1) {
            int mid = (lo + hi) / 2;
            if (all[mid] <= a) {
                lo = mid;
            } else {
                hi = mid;
            }
        }
        double below = a - all[lo], above = all[hi] - a;
        int pick = below < above ? lo : above < below ? hi : lo % 2 == 0 ? lo : hi;
        return Math.copySign(all[pick], x);
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int t = 0; t < 100000; t++) {
            double x = (r.nextDouble() - 0.5) * Math.scalb(1.0, r.nextInt(300) - 160);
            if (t % 2 == 1) {
                // exactly half way between two floats
                float f = (float) x;
                x = ((double) f + (double) Math.nextUp(f)) / 2;
            }
            check(MixedPrecision.round(x, SINGLE) == (double) (float) x, "24 bits against float");
        }
        // 31 binades of 1024 numbers, one of them the subnormals, then 65536 for the step past the end
        double[] all = new double[31 * 1024 + 1];
        for (int i = 0; i < 31 * 1024; i++) {
            int e = i / 1024, m = i % 1024;
            all[i] = e == 0 ? m * Math.pow(2, -24) : (1024 + m) * Math.pow(2, e - 25);
        }
        all[31 * 1024] = 65536;
        for (int i = 0; i + 1 < all.length; i++) {
            double mid = (all[i] + all[i + 1]) / 2;
            for (double x : new double[] {all[i], mid, Math.nextUp(mid), Math.nextDown(mid), -mid}) {
                check(MixedPrecision.round(x, HALF) == nearest(all, x), "11 bits against the search");
            }
        }
        for (int t = 0; t < 500; t++) {
            double w0 = 4 * r.nextDouble() - 2, g0 = 4 * r.nextDouble() - 2, rate = 0.001, decay = r.nextDouble();
            double[] master = {w0}, seen = new double[1];
            TrainingStep.Objective objective = (w, g) -> {
                seen[0] = w[0];
                g[0] = g0;
                return 7;
            };
            double loss = MixedPrecision.mixedPrecision(master, objective, new TrainingStep.State(1), rate, decay, HALF);
            double g = nearest(all, g0);
            check(loss == 7 && seen[0] == nearest(all, w0), "the short weights go in");
            check(Math.abs(master[0] - (w0 - rate * decay * w0 - rate * g / (Math.abs(g) + 1e-8))) <= 1e-12,
                    "the wide weights move");
        }
        double spacing = Math.pow(2, -10);
        check(spacing == 0.0009765625 && MixedPrecision.round(1 + spacing, HALF) == 1 + spacing, "page spacing");
        double kept = 1, stored = 1;
        for (int i = 0; i < 100; i++) {
            kept += 0.0001;
            stored = MixedPrecision.round(stored + 0.0001, HALF);
        }
        check(stored == 1, "page: stored short it stays 1.0");
        check(Math.abs(kept - 1.01) <= 100 * 2 * EPS, "page: the wide copy reaches 1.01");
        double[] master = {1};
        TrainingStep.State state = new TrainingStep.State(1);
        for (int i = 0; i < 100; i++) {
            MixedPrecision.mixedPrecision(master, (w, g) -> {
                g[0] = -1;
                return 0;
            }, state, 0.0001, 0, HALF);
        }
        check(Math.abs(master[0] - 1.01) <= 1e-8, "the class adds the small steps up");
        check(Double.isInfinite(MixedPrecision.round(65520, HALF)) && MixedPrecision.round(65519, HALF) == 65504,
                "overflow");
        check(MixedPrecision.round(1e-8, HALF) == 0, "underflow");
        if (args.length > 0) {
            System.out.println("stored " + stored + " kept " + kept + " class " + master[0]);
        }
        System.out.println("OK B-mixed-precision checks=" + checks);
    }
}
