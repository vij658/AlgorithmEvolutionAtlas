// V1 · 2026-12-23 16:03 CST
import atlas.DotProduct;
import atlas.GradientClipping;
import atlas.MinibatchSgd;
import java.math.BigDecimal;
import java.math.MathContext;
import java.util.Random;

/**
 * Referee for B-gradient-clipping. The second models: the length and the scale computed in
 * 34-digit decimals (BigDecimal sqrt); integer slopes with whole lengths; a per-entry cap written
 * here for the comparison of the Logic; Rayleigh lengths for the share clipped. Every bound was
 * derived before the first run.
 *  1. the numbers: (30, 40) has length 50 exactly; clipped to 5 it is (3, 4) within 4 u of each;
 *  2. a slope no longer than the cap comes back unchanged, bit for bit, also at length = cap;
 *  3. a longer one comes back as k g with k = cap / length: each entry within (n + 6) u of the
 *     decimal model, the length within (n + 6) u of the cap, every sign kept;
 *  4. the clipped slope still goes downhill: its dot product with g is positive and equals
 *     cap times the length within (2n + 8) u relative;
 *  5. a per-entry cap turns the direction ((30, 4) becomes (5, 4), cosine below 0.99), the
 *     length cap does not (cosine 1 within 8 u);
 *  6. bias: clipping slopes of 1 and 9 at 2 averages 1.5, not 5;
 *  7. clipped() is the batch slope clipped, and inside minibatch SGD no step is longer than
 *     eta times the cap, within 8 u of it plus 4 u of the knobs' sizes (the step is measured as a
 *     difference of knobs, whose rounding the first draft of this bound left out);
 *  8. the Breaks-when: for Gaussian slopes in two dimensions with a cap of 0.5 the share clipped is
 *     exp(-1/8) = 0.8825 (100000 draws, 6 sd), and every clipped one has the same length; a slope
 *     holding an infinity or a NaN does not come back finite.
 */
public class BkGradientClipping {
    static final double U = 0x1p-53;
    static final MathContext MC = MathContext.DECIMAL128;
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-gradient-clipping " + why);
            System.exit(1);
        }
    }

    static boolean close(double got, double want, double rel) {
        return Math.abs(got - want) <= rel * Math.abs(want);
    }

    public static void main(String[] args) {
        boolean show = args.length > 0;
        Random r = new Random(12345L);

        // 1. the numbers
        double[] g0 = {30, 40};
        need(DotProduct.norm(g0) == 50, "the length of (30, 40) is not 50");
        double[] c0 = GradientClipping.gradientClipping(g0, 5);
        need(close(c0[0], 3, 4 * U) && close(c0[1], 4, 4 * U), "(30, 40) clipped to 5 is not (3, 4)");

        // 2 and 3 and 4. random slopes against the decimal model
        for (int trial = 0; trial < 50000; trial++) {
            int n = 1 + r.nextInt(20);
            double[] g = new double[n];
            double scale = Math.pow(10, r.nextInt(9) - 4);
            for (int i = 0; i < n; i++) g[i] = scale * r.nextGaussian();
            BigDecimal sq = BigDecimal.ZERO;
            for (double v : g) sq = sq.add(new BigDecimal(v).multiply(new BigDecimal(v)), MC);
            BigDecimal len = sq.sqrt(MC);
            double lenD = len.doubleValue();
            double cap = trial % 7 == 0 ? lenD * (1 + 16 * U) : lenD * (0.01 + 1.98 * r.nextDouble());
            double[] out = GradientClipping.gradientClipping(g, cap);
            if (DotProduct.norm(g) <= cap) {
                for (int i = 0; i < n; i++) need(out[i] == g[i], "a short slope was changed");
                continue;
            }
            BigDecimal k = new BigDecimal(cap).divide(len, MC);
            double dot = 0;
            for (int i = 0; i < n; i++) {
                double want = new BigDecimal(g[i]).multiply(k, MC).doubleValue();
                need(close(out[i], want, (n + 6) * U), "an entry is not g times cap / length");
                need(Math.signum(out[i]) == Math.signum(g[i]), "a sign was turned");
                dot += out[i] * g[i];
            }
            need(close(DotProduct.norm(out), cap, (n + 6) * U), "the clipped length is not the cap");
            need(dot > 0 && close(dot, cap * lenD, (2 * n + 8) * U), "the clipped slope does not go downhill");
        }
        double[] at = {3, 4};
        double[] same = GradientClipping.gradientClipping(at, 5);
        need(same[0] == 3 && same[1] == 4, "a slope of length exactly the cap was changed");

        // 5. per-entry cap versus length cap
        double[] g5 = {30, 4};
        double[] perEntry = {Math.min(5, g5[0]), Math.min(5, g5[1])};
        double[] byLength = GradientClipping.gradientClipping(g5, 5);
        double cosEntry = DotProduct.cosine(perEntry, g5), cosLength = DotProduct.cosine(byLength, g5);
        need(cosEntry < 0.99, "a per-entry cap kept the direction");
        need(Math.abs(cosLength - 1) <= 8 * U, "the length cap turned the direction");

        // 6. bias
        double m = (GradientClipping.gradientClipping(new double[] {1}, 2)[0]
                + GradientClipping.gradientClipping(new double[] {9}, 2)[0]) / 2;
        need(m == 1.5, "the clipped mean of 1 and 9 is not 1.5");
        need(m != 5, "clipping left the mean slope unbiased");

        // 7. clipped() and the step length inside minibatch SGD
        double[][] x = {{1}, {2}, {3}, {50}};
        double[] y = {1, 2, 3, -400};
        MinibatchSgd.BatchGradient slope = (kn, xs, ys) -> {
            double gw = 0, gb = 0;
            for (int i = 0; i < ys.length; i++) {
                double miss = kn[0] * xs[i][0] + kn[1] - ys[i];
                gw += 2 * miss * xs[i][0];
                gb += 2 * miss;
            }
            return new double[] {gw / ys.length, gb / ys.length};
        };
        double cap = 3, eta = 0.01;
        MinibatchSgd.BatchGradient cl = GradientClipping.clipped(slope, cap);
        double[] kn = {0, 0};
        int clippedSteps = 0;
        for (int t = 0; t < 5000; t++) {
            double[] raw = slope.at(kn, x, y);
            double[] want = GradientClipping.gradientClipping(raw, cap);
            double[] via = cl.at(kn, x, y);
            need(via[0] == want[0] && via[1] == want[1], "clipped() is not the slope clipped");
            double[] next = MinibatchSgd.minibatchSgd(cl, x, y, kn, eta, 1, 1, 300L + t);
            double step = Math.hypot(next[0] - kn[0], next[1] - kn[1]);
            double slack = 8 * U * eta * cap + 4 * U * (Math.hypot(kn[0], kn[1]) + Math.hypot(next[0], next[1]));
            need(step <= eta * cap + slack, "a step was longer than eta times the cap");
            if (step > eta * cap * 0.999) clippedSteps++;
            kn = next;
        }
        need(clippedSteps > 0, "no step was clipped, so the cap was never tried");

        // 8. the Breaks-when
        int draws = 100000, clippedCount = 0;
        double share = Math.exp(-0.125);
        for (int i = 0; i < draws; i++) {
            double[] g = {r.nextGaussian(), r.nextGaussian()};
            double[] out = GradientClipping.gradientClipping(g, 0.5);
            if (DotProduct.norm(g) > 0.5) {
                clippedCount++;
                need(close(DotProduct.norm(out), 0.5, 8 * U), "a clipped step does not have the fixed length");
            }
        }
        need(Math.abs(clippedCount - draws * share) <= 6 * Math.sqrt(draws * share * (1 - share)),
                "the share clipped is not exp(-cap^2 / 2)");
        double[] inf = GradientClipping.gradientClipping(new double[] {Double.POSITIVE_INFINITY, 1}, 5);
        double[] nan = GradientClipping.gradientClipping(new double[] {Double.NaN, 1}, 5);
        need(!(Double.isFinite(inf[0]) && Double.isFinite(inf[1])), "an infinite slope came back finite");
        need(!(Double.isFinite(nan[0]) && Double.isFinite(nan[1])), "a NaN slope came back finite");

        System.out.println("OK B-gradient-clipping checks=" + checks);
        if (show) {
            System.out.println("(30, 40) clipped to 5: (" + c0[0] + ", " + c0[1] + ")");
            System.out.println("cosine per-entry " + cosEntry + ", by length " + cosLength);
            System.out.println("clipped steps in the SGD run: " + clippedSteps + " of 5000");
            System.out.println("share clipped at 0.5: " + clippedCount + " of " + draws + " (expected " + draws * share + ")");
            System.out.println("infinite slope gives (" + inf[0] + ", " + inf[1] + "); NaN gives (" + nan[0] + ", " + nan[1] + ")");
        }
    }
}
