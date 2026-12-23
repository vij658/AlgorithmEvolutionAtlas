// V1 · 2026-12-23 15:14 CST
import atlas.LinearModel;
import java.util.Random;

/**
 * Referee for B-linear-model. The second model is exact integer arithmetic in long: the same
 * weighted sum plus shift, with no rounding at all. Every bound was derived before the first run.
 *  1. whole-number w, b, x (|entries| <= 1000, n <= 8): the prediction equals the long sum exactly
 *     (every partial sum is below 2^53, so the doubles are exact too);
 *  2. linear in its knobs: raising w_j by a dyadic delta raises the prediction by delta x_j,
 *     exactly; raising b by delta raises it by delta;
 *  3. the shift: input 0 gives b, so with b = 0 the line passes through the origin;
 *  4. with one input it is the line w x + b; with two inputs the sum just gets longer;
 *  5. breaks when the data bend: for every triple of whole-number points with distinct x in
 *     [-4, 4]^2, the one line through the first two hits the third exactly when the three are
 *     collinear (cross product zero; a true miss is at least 1/8, rounding at most 2e-14), so a
 *     bent triple is missed by every setting of the knobs;
 *  6. the worked numbers: w = 1, b = 1 at x = 4 gives 5 against a target of 6; weights 2 and -1,
 *     shift 3, input (4, 5) give 6; wrong lengths are refused.
 * Left out: the count of multiply-adds, which cannot be seen from outside the class.
 */
public class BkLinearModel {
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-linear-model " + why);
            System.exit(1);
        }
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);

        // 1 and 2
        for (int trial = 0; trial < 20000; trial++) {
            int n = 1 + r.nextInt(8);
            double[] w = new double[n], x = new double[n];
            long exact = r.nextInt(2001) - 1000;
            double b = exact;
            for (int i = 0; i < n; i++) {
                long wi = r.nextInt(2001) - 1000, xi = r.nextInt(2001) - 1000;
                w[i] = wi;
                x[i] = xi;
                exact += wi * xi;
            }
            double y = LinearModel.linearModel(w, b, x);
            need(y == (double) exact, "the prediction is not w·x + b");
            int j = r.nextInt(n);
            double delta = (r.nextInt(17) - 8) / 4.0;
            double[] w2 = w.clone();
            w2[j] += delta;
            need(LinearModel.linearModel(w2, b, x) - y == delta * x[j], "a weight's nudge is not delta x_j");
            need(LinearModel.linearModel(w, b + delta, x) - y == delta, "the shift's nudge is not delta");
            need(LinearModel.linearModel(w, b, new double[n]) == b, "input 0 does not give b");
            need(LinearModel.linearModel(w, 0, new double[n]) == 0, "without a shift 0 does not give 0");
        }

        // 4. one input is the line, two inputs the longer sum
        for (int wi = -5; wi <= 5; wi++) {
            for (int bi = -5; bi <= 5; bi++) {
                for (int xi = -5; xi <= 5; xi++) {
                    need(LinearModel.linearModel(new double[] {wi}, bi, new double[] {xi}) == wi * xi + bi,
                            "one input is not the line w x + b");
                    need(LinearModel.linearModel(new double[] {wi, bi}, xi, new double[] {xi, wi})
                            == wi * xi + bi * wi + xi, "two inputs are not the longer sum");
                }
            }
        }

        // 5. a bent triple is missed by the one line through two of its points
        int bent = 0, straight = 0;
        for (int x1 = -4; x1 <= 4; x1++) {
            for (int x2 = x1 + 1; x2 <= 4; x2++) {
                for (int x3 = x2 + 1; x3 <= 4; x3++) {
                    for (int y1 = -4; y1 <= 4; y1++) {
                        for (int y2 = -4; y2 <= 4; y2++) {
                            for (int y3 = -4; y3 <= 4; y3++) {
                                // the line through the first two points, scaled by (x2 - x1) to stay whole
                                long span = x2 - x1, rise = y2 - y1;
                                double w = (double) rise / span, b = y1 - w * x1;
                                double at3 = LinearModel.linearModel(new double[] {w}, b, new double[] {x3});
                                long cross = rise * (x3 - x1) - (long) (y3 - y1) * span;
                                boolean hits = Math.abs(at3 - y3) <= 1e-12 * 16;
                                need(hits == (cross == 0), "the line through two points and collinearity disagree");
                                if (cross == 0) straight++; else bent++;
                            }
                        }
                    }
                }
            }
        }
        need(bent > 0 && straight > 0, "both kinds of triple were tried");

        // 6. the worked numbers and lengths
        need(LinearModel.linearModel(new double[] {1}, 1, new double[] {4}) == 5, "w = 1, b = 1 at x = 4 gives 5");
        need(6 - LinearModel.linearModel(new double[] {1}, 1, new double[] {4}) == 1, "it misses 6 by 1");
        need(LinearModel.linearModel(new double[] {2, -1}, 3, new double[] {4, 5}) == 6, "2·4 - 1·5 + 3 = 6");
        boolean refused = false;
        try {
            LinearModel.linearModel(new double[] {1, 2}, 0, new double[] {1});
        } catch (IllegalArgumentException e) {
            refused = true;
        }
        need(refused, "inputs of the wrong length were accepted");

        System.out.println("OK B-linear-model checks=" + checks);
        if (args.length > 0) System.out.println("bent triples " + bent + ", straight " + straight);
    }
}
