// V1 · 2026-12-23 15:40 CST
import atlas.BiasVariance;
import java.util.Random;

/**
 * Referee for B-bias-variance. The second model is the whole joint space written out: k equally
 * likely training sets, each with its guess, times a two-point noise e = +s or -s (mean 0,
 * variance s^2), independent of the set. Expected squared error is the plain average of
 * (f + e - guess)^2 over all 2k cells. Every bound was derived before the first run.
 *  1. whole-number guesses, truth and s, k a power of two: the 2k-cell average equals
 *     bias^2 + variance + s^2 exactly, and the class's four numbers equal the exact rationals
 *     (bias^2 = (sum g - k f)^2 / k^2, variance = (k sum g^2 - (sum g)^2) / k^2);
 *  2. random real guesses: the class's expected error equals the sum of its three parts within
 *     16 (k + 2) u times the error (each part is a sum of k positive terms over k);
 *  3. the cross terms really vanish only because the noise is independent: let the noise follow
 *     the guess (e = +s when the guess is above its mean) and the 2k-cell average differs from
 *     the three parts, so the check can fail;
 *  4. the Breaks-when: a model that memorises its own target (guess = f + e) scores exactly 0 on
 *     that row, while the three parts for a fresh target add to 2 s^2;
 *  5. the loss must be squared: for the absolute miss the same split does not add up;
 *  6. the worked numbers: rigid 4, 0.125, 5.125; flexible 0, 2.5, 3.5.
 */
public class BkBiasVariance {
    static final double U = 0x1p-53;
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-bias-variance " + why);
            System.exit(1);
        }
    }

    /** The average of (f + e - g)^2 over k sets and two noise signs; noise[i][0..1] per set. */
    static double joint(double[] g, double f, double[][] noise) {
        double s = 0;
        for (int i = 0; i < g.length; i++) {
            for (double e : noise[i]) {
                double miss = f + e - g[i];
                s += miss * miss;
            }
        }
        return s / (2 * g.length);
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);

        // 1. exact whole-number cases
        for (int trial = 0; trial < 20000; trial++) {
            int k = 1 << r.nextInt(5);
            long f = r.nextInt(41) - 20, s = r.nextInt(6);
            double[] g = new double[k];
            long sg = 0, sg2 = 0;
            double[][] noise = new double[k][];
            for (int i = 0; i < k; i++) {
                long gi = r.nextInt(41) - 20;
                g[i] = gi;
                sg += gi;
                sg2 += gi * gi;
                noise[i] = new double[] {s, -s};
            }
            double[] p = BiasVariance.biasVariance(g, f, s * s);
            double bias2 = (double) ((sg - k * f) * (sg - k * f)) / ((long) k * k);
            double var = (double) (k * sg2 - sg * sg) / ((long) k * k);
            need(p[0] == bias2, "bias squared is not the exact value");
            need(p[1] == var, "the variance is not the exact value");
            need(p[2] == s * s, "the noise is not passed through");
            need(p[3] == bias2 + var + s * s, "the expected error is not the sum of the parts");
            need(joint(g, f, noise) == p[3], "the parts do not add to the expected error over the joint space");
        }

        // 2. random reals
        for (int trial = 0; trial < 20000; trial++) {
            int k = 2 + r.nextInt(30);
            double[] g = new double[k];
            for (int i = 0; i < k; i++) g[i] = 3 * r.nextGaussian();
            double f = r.nextGaussian(), noise = r.nextDouble();
            double[] p = BiasVariance.biasVariance(g, f, noise);
            need(Math.abs(p[3] - (p[0] + p[1] + p[2])) <= 16 * (k + 2) * U * p[3], "the parts do not add up");
        }

        // 3. noise that follows the guess breaks the split
        double[] g = {1, 3, 1, 3};
        double s = 1, f = 2;
        double[][] follow = new double[4][];
        for (int i = 0; i < 4; i++) follow[i] = g[i] > 2 ? new double[] {s, s} : new double[] {-s, -s};
        double[] p = BiasVariance.biasVariance(g, f, s * s);
        need(joint(g, f, follow) != p[0] + p[1] + p[2], "the split holds even without independence: the check cannot fail");

        // 4. a memorised target
        double[] memo = {f + s, f - s};
        double[][] own = {{s, s}, {-s, -s}};
        double memoLoss = joint(memo, f, own);
        double[] pm = BiasVariance.biasVariance(memo, f, s * s);
        need(memoLoss == 0, "the memorised row does not score 0");
        need(pm[0] + pm[1] + pm[2] == 2 * s * s, "the fresh-target parts do not add to 2 s^2");

        // 5. the absolute loss does not split this way
        double[] ga = {0, 4};
        double absJoint = 0;
        for (double gi : ga) for (double e : new double[] {1, -1}) absJoint += Math.abs(2 + e - gi);
        absJoint /= 4;
        double absBias = Math.abs((ga[0] + ga[1]) / 2 - 2), absSpread = (Math.abs(ga[0] - 2) + Math.abs(ga[1] - 2)) / 2;
        need(absJoint != absBias + absSpread + 1, "the absolute loss splits the same way: the check cannot fail");

        // 6. the worked numbers
        double[] rigid = BiasVariance.biasVariance(new double[] {3, 3.5, 2.5, 3}, 5, 1);
        double[] flex = BiasVariance.biasVariance(new double[] {4, 7, 3, 6}, 5, 1);
        need(rigid[0] == 4 && rigid[1] == 0.125 && rigid[3] == 5.125, "the rigid model is not 4, 0.125, 5.125");
        need(flex[0] == 0 && flex[1] == 2.5 && flex[3] == 3.5, "the flexible model is not 0, 2.5, 3.5");
        double[][] two = new double[4][];
        for (int i = 0; i < 4; i++) two[i] = new double[] {1, -1};
        need(joint(new double[] {3, 3.5, 2.5, 3}, 5, two) == 5.125 && joint(new double[] {4, 7, 3, 6}, 5, two) == 3.5,
                "the worked totals do not come out of the joint space");

        System.out.println("OK B-bias-variance checks=" + checks);
        if (args.length > 0) {
            System.out.println("rigid " + rigid[0] + " " + rigid[1] + " " + rigid[3] + "; flexible " + flex[0] + " " + flex[1] + " " + flex[3]);
            System.out.println("abs joint " + absJoint + " vs split " + (absBias + absSpread + 1));
        }
    }
}
