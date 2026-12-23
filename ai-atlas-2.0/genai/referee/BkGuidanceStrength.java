// V1 · 2026-12-23 15:51 CST
import atlas.DenoisingObjective;
import atlas.GuidanceStrength;
import atlas.ReverseSampling;
import java.util.Random;

// Model: the other way of writing the line, (1 + w) e_with - w e_without with w = g - 1, a sampler loop written in
// this file, and models that count their calls. Left out: the trade of variety for fit, which depends on a trained
// model and real data; only the arithmetic and the cost are decided here.
// 1. g = 0 returns the guess without the request exactly and g = 1 the guess with it (two roundings, so within
//    2 eps (|u| + |c|)); the combination equals the
//    (1 + w) form (to 1e-12); for g above 1 and two different guesses it lies outside the interval between them.
// 2. Each call of the combined model runs each model once, so S sampling steps cost 2 S passes.
// 3. sample equals a loop written here: guess both, combine, estimate the clean vector, re-noise (to 1e-9).
// 4. Page: 0.2, 0.5 and g = 3 give 1.1, outside 0.2 to 0.5.
public class BkGuidanceStrength {
    static int checks = 0;
    static int calls = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-guidance-strength " + what);
            System.exit(1);
        }
        checks++;
    }

    static DenoisingObjective.Model linear(double a, double b) {
        return (x, t) -> {
            calls++;
            double[] out = new double[x.length];
            for (int i = 0; i < x.length; i++) {
                out[i] = a * x[i] + b * Math.sin(t + i);
            }
            return out;
        };
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int trial = 0; trial < 2000; trial++) {
            int n = 1 + r.nextInt(6);
            double[] u = new double[n], c = new double[n];
            for (int i = 0; i < n; i++) {
                u[i] = r.nextGaussian();
                c[i] = r.nextGaussian();
            }
            double g = r.nextDouble() * 8;
            double[] zero = GuidanceStrength.combine(u, c, 0), one = GuidanceStrength.combine(u, c, 1), got = GuidanceStrength.combine(u, c, g);
            for (int i = 0; i < n; i++) {
                check(zero[i] == u[i], "g = 0 ignores the request");
                check(Math.abs(one[i] - c[i]) <= 4.5e-16 * (Math.abs(u[i]) + Math.abs(c[i])) * 2, "g = 1 is the model as trained");
                double w = g - 1, other = (1 + w) * c[i] - w * u[i];
                check(Math.abs(got[i] - other) <= 1e-12 * (1 + Math.abs(other)), "the (1 + w) form");
                if (g > 1 && Math.abs(c[i] - u[i]) > 1e-6) {
                    check(got[i] > Math.max(u[i], c[i]) || got[i] < Math.min(u[i], c[i]), "beyond the interval when g > 1");
                }
            }
        }
        double[] keep = {1, 0.95, 0.8, 0.6, 0.35, 0.15, 0.04};
        for (int trial = 0; trial < 200; trial++) {
            double a = r.nextGaussian() * 0.3, b = r.nextGaussian() * 0.3, g = r.nextDouble() * 5;
            DenoisingObjective.Model without = linear(a, 0.1), with = linear(b, -0.2);
            int[] steps = {6, 5, 4, 3, 2, 1, 0};
            double[] start = {r.nextGaussian(), r.nextGaussian()};
            calls = 0;
            double[] got = GuidanceStrength.sample(start, steps, keep, without, with, g);
            check(calls == 2 * (steps.length - 1), "two passes per step");
            calls = 0;
            double[] x = start.clone();
            for (int i = 0; i + 1 < steps.length; i++) {
                int t = steps[i], s = steps[i + 1];
                double[] eu = without.guess(x, t), ec = with.guess(x, t), next = new double[x.length];
                for (int j = 0; j < x.length; j++) {
                    double e = (1 + (g - 1)) * ec[j] - (g - 1) * eu[j];
                    double clean = (x[j] - Math.sqrt(1 - keep[t]) * e) / Math.sqrt(keep[t]);
                    next[j] = Math.sqrt(keep[s]) * clean + Math.sqrt(1 - keep[s]) * e;
                }
                x = next;
            }
            for (int j = 0; j < x.length; j++) {
                check(Math.abs(got[j] - x[j]) <= 1e-9 * (1 + Math.abs(x[j])), "sample is the loop with the combined guess");
            }
        }
        double page = GuidanceStrength.combine(new double[] {0.2}, new double[] {0.5}, 3)[0];
        check(Math.abs(page - 1.1) <= 1e-12, "page 1.1");
        check(page > 0.5, "page result outside the interval");
        System.out.println("OK B-guidance-strength checks=" + checks);
        if (args.length > 0) {
            System.out.println("page combined guess " + page);
        }
    }
}
