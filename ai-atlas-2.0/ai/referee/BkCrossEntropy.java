// V1 · 2026-12-23 15:43 CST
import atlas.CrossEntropy;
import atlas.Softmax;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Random;

/**
 * Referee for B-cross-entropy. The second model is the same loss in 80-digit decimals: exp by a
 * Taylor series after halving ten times, ln by an atanh series after taking out powers of two, no
 * double arithmetic; the slope is also measured by nudging the scores.
 * Every bound was derived before the first run (u = 2^-53; Math.exp and Math.log within 1 ulp,
 * at most 2u of the value):
 *  1. the loss, k = 2 to 40 scores in [-300, 300]: within u (4k + 8 + 3 |LSE| + 2 |L|) of the
 *     model, the bound of the log-sum-exp referee plus the final subtraction;
 *  2. the slope q - onehot(y): each part within the softmax referee's bound of the model's chance
 *     (minus 1 at y), and the parts add to 0 within 2ku; against a central difference of the loss
 *     with h = 1e-4, within h^2 / 60 (the third derivative of the loss on one score is
 *     q (1 - q)(1 - 2q), at most 1 / (6 sqrt 3)) plus the loss's rounding over h and the step's;
 *  3. the loss as one subtraction stays finite where the two-step -ln(softmax) takes ln 0: scores
 *     0 and 800 with the true class at 0 give 800, not infinity;
 *  4. for a target spread over the classes, H(p, q) and H(p) + KL(p || q) both match the decimal
 *     -sum p ln q within 2u (k + 4)(2 + sum p |ln p| + sum p |ln(p/q)| + sum p |ln q|) (per term a
 *     log, a product and a division by ln 2, and k - 1 additions); H(p, q) is never below H(p);
 *     a q of 0 under a p above 0 gives infinity;
 *  5. squared error on the chance: its slope on the true score, measured by nudging, is
 *     -2 (1 - q) q (1 - q); at q = 0.01 it is -0.0196 against -0.99 for cross-entropy, about
 *     fifty times weaker;
 *  6. the worked numbers: 2.4076, 0.4076 and -0.9100 for the scores 2, 1, 0.
 */
public class BkCrossEntropy {
    static final double U = 0x1p-53, FLOOR = 0x1p-1000;
    static final MathContext MC = new MathContext(80, RoundingMode.HALF_EVEN);
    static final BigDecimal TINY = new BigDecimal("1e-90");
    static final BigDecimal TWO = BigDecimal.valueOf(2);
    static final BigDecimal LN2 = lnReduced(TWO);
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-cross-entropy " + why);
            System.exit(1);
        }
    }

    static BigDecimal expBig(BigDecimal x) {
        BigDecimal q = x.divide(BigDecimal.valueOf(1024), MC);
        BigDecimal term = BigDecimal.ONE, sum = BigDecimal.ONE;
        for (int n = 1; n < 120; n++) {
            term = term.multiply(q, MC).divide(BigDecimal.valueOf(n), MC);
            sum = sum.add(term, MC);
            if (term.abs().compareTo(TINY) < 0) break;
        }
        for (int i = 0; i < 10; i++) sum = sum.multiply(sum, MC);
        return sum;
    }

    static BigDecimal lnReduced(BigDecimal y) {
        BigDecimal z = y.subtract(BigDecimal.ONE).divide(y.add(BigDecimal.ONE), MC);
        BigDecimal z2 = z.multiply(z, MC), p = z, sum = BigDecimal.ZERO;
        for (int n = 0; n < 400; n++) {
            sum = sum.add(p.divide(BigDecimal.valueOf(2 * n + 1), MC), MC);
            p = p.multiply(z2, MC);
            if (p.abs().compareTo(TINY) < 0) break;
        }
        return sum.multiply(TWO, MC);
    }

    static BigDecimal ln(BigDecimal y) {
        if (y.compareTo(BigDecimal.ONE) < 0) return ln(BigDecimal.ONE.divide(y, MC)).negate();
        int twos = 0;
        while (y.compareTo(TWO) > 0) {
            y = y.divide(TWO, MC);
            twos++;
        }
        return LN2.multiply(BigDecimal.valueOf(twos), MC).add(lnReduced(y), MC);
    }

    /** {loss, LSE, q[0..k-1]} of the decimal model. */
    static double[] exact(double[] s, int y) {
        BigDecimal m = null;
        for (double v : s) {
            BigDecimal b = new BigDecimal(v);
            if (m == null || b.compareTo(m) > 0) m = b;
        }
        BigDecimal[] e = new BigDecimal[s.length];
        BigDecimal sum = BigDecimal.ZERO;
        for (int i = 0; i < s.length; i++) {
            e[i] = expBig(new BigDecimal(s[i]).subtract(m, MC));
            sum = sum.add(e[i], MC);
        }
        BigDecimal lse = m.add(ln(sum), MC);
        double[] out = new double[s.length + 2];
        out[0] = lse.subtract(new BigDecimal(s[y]), MC).doubleValue();
        out[1] = lse.doubleValue();
        for (int i = 0; i < s.length; i++) out[i + 2] = e[i].divide(sum, MC).doubleValue();
        return out;
    }

    static double softmaxBound(double ex, int k) {
        double x = ex > 0 ? -Math.log(ex) : 1500;
        return 2 * U * (x + 2 * k + 4) * ex + FLOOR;
    }

    static double[] randomDist(Random r, int k, boolean zeros) {
        double[] p = new double[k];
        double t = 0;
        for (int i = 0; i < k; i++) {
            p[i] = zeros && r.nextInt(4) == 0 ? 0 : Math.pow(r.nextDouble() + 1e-6, 3);
            t += p[i];
        }
        if (t == 0) p[0] = t = 1;
        for (int i = 0; i < k; i++) p[i] /= t;
        return p;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        double worst = 0;

        for (int trial = 0; trial < 1500; trial++) {
            int k = 2 + r.nextInt(39), y = r.nextInt(k);
            double spread = trial % 2 == 0 ? 300 : 10;
            double[] s = new double[k];
            for (int i = 0; i < k; i++) s[i] = (r.nextDouble() * 2 - 1) * spread;
            double[] ex = exact(s, y);
            // 1. the loss
            double loss = CrossEntropy.crossEntropy(s, y);
            double b = U * (4.0 * k + 8 + 3 * Math.abs(ex[1]) + 2 * Math.abs(ex[0]));
            need(Math.abs(loss - ex[0]) <= b, "the loss is off the model by " + Math.abs(loss - ex[0]));
            worst = Math.max(worst, Math.abs(loss - ex[0]) / b);
            need(loss >= 0, "the loss is negative");
            // 2. the slope against the model
            double[] g = CrossEntropy.gradient(s, y);
            double tot = 0;
            for (int i = 0; i < k; i++) {
                double want = ex[i + 2] - (i == y ? 1 : 0);
                need(Math.abs(g[i] - want) <= softmaxBound(ex[i + 2], k) + (i == y ? U : 0), "slope part " + i + " is not q - onehot");
                tot += g[i];
            }
            need(Math.abs(tot) <= 2 * k * U, "the slope parts do not add to 0");
        }

        // 2. the slope against nudging
        double h = 1e-4;
        for (int trial = 0; trial < 2000; trial++) {
            int k = 2 + r.nextInt(9), y = r.nextInt(k), i = r.nextInt(k);
            double[] s = new double[k];
            for (int j = 0; j < k; j++) s[j] = (r.nextDouble() * 2 - 1) * 10;
            double[] up = s.clone(), dn = s.clone();
            up[i] += h;
            dn[i] -= h;
            double step = up[i] - dn[i];
            double fd = (CrossEntropy.crossEntropy(up, y) - CrossEntropy.crossEntropy(dn, y)) / step;
            double eps = U * (4.0 * k + 8 + 3 * 13 + 2 * 25);
            double b = h * h / 60 + 2 * eps / step + 2 * U * (Math.abs(s[i]) + 1) / h;
            need(Math.abs(fd - CrossEntropy.gradient(s, y)[i]) <= b, "the slope does not match nudging: " + Math.abs(fd - CrossEntropy.gradient(s, y)[i]));
        }

        // 3. one subtraction against two steps
        double[] apart = {0, 800};
        need(CrossEntropy.crossEntropy(apart, 0) == 800, "scores 0 and 800 should give a loss of 800");
        need(Double.isInfinite(-Math.log(Softmax.softmax(apart)[0])), "the two-step form should take ln 0 here");

        // 4. a target spread over the classes
        for (int trial = 0; trial < 800; trial++) {
            int k = 2 + r.nextInt(29);
            double[] p = randomDist(r, k, trial % 2 == 0), q = randomDist(r, k, false);
            BigDecimal h1 = BigDecimal.ZERO;
            double sp = 0, skl = 0, sq = 0;
            for (int i = 0; i < k; i++) {
                if (p[i] == 0) continue;
                BigDecimal pi = new BigDecimal(p[i]), lq = ln(new BigDecimal(q[i]));
                h1 = h1.subtract(pi.multiply(lq, MC), MC);
                sp += p[i] * Math.abs(Math.log(p[i]));
                skl += p[i] * Math.abs(Math.log(p[i] / q[i]));
                sq += p[i] * Math.abs(Math.log(q[i]));
            }
            double want = h1.doubleValue(), b = 2 * U * (k + 4) * (2 + sp + skl + sq);
            need(Math.abs(CrossEntropy.between(p, q) - want) <= b, "H(p, q) is off the model");
            need(Math.abs(CrossEntropy.entropyPlusKl(p, q) - want) <= b, "H(p) + KL is off the model");
            need(CrossEntropy.between(p, q) >= CrossEntropy.between(p, p) - b, "H(p, q) is below H(p)");
        }
        need(CrossEntropy.between(new double[] {0.5, 0.5}, new double[] {1, 0}) == Double.POSITIVE_INFINITY,
                "a q of 0 under p > 0 should give infinity");

        // 5. squared error on the chance is weak when the model is wrong
        double z = Math.log(0.01 / 0.99), hz = 1e-5;
        double[] at = {z, 0};
        double q0 = Softmax.softmax(at)[0];
        need(Math.abs(q0 - 0.01) <= 8 * U, "the chosen scores should give a chance of 0.01");
        double sqUp = Math.pow(1 - Softmax.softmax(new double[] {z + hz, 0})[0], 2);
        double sqDn = Math.pow(1 - Softmax.softmax(new double[] {z - hz, 0})[0], 2);
        double fdSq = (sqUp - sqDn) / ((z + hz) - (z - hz));
        double formula = -2 * (1 - q0) * q0 * (1 - q0);
        // the third derivative of (1 - sigmoid)^2 on z is below 1 in size (about 0.2 at most); rounding of the squares is below 8u each
        need(Math.abs(fdSq - formula) <= hz * hz / 6 + 16 * U / hz, "squared error's slope is not -2 (1 - q) q (1 - q)");
        need(Math.round(formula * 1e4) == -196, "squared error's slope should be -0.0196");
        double ceSlope = CrossEntropy.gradient(at, 0)[0];
        need(Math.abs(ceSlope + 0.99) <= 8 * U, "cross-entropy's slope should be -0.99");
        need(Math.abs(ceSlope / formula - 50) < 1, "cross-entropy should be about fifty times stronger");

        // 6. the worked numbers
        double[] s210 = {2, 1, 0};
        need(Math.round(CrossEntropy.crossEntropy(s210, 2) * 1e4) == 24076, "the loss should be 2.4076");
        need(Math.round(CrossEntropy.crossEntropy(s210, 0) * 1e4) == 4076, "the loss should be 0.4076");
        need(Math.round(CrossEntropy.gradient(s210, 2)[2] * 1e4) == -9100, "the slope should be -0.9100");
        double[] e210 = exact(s210, 2);
        need(Math.abs(CrossEntropy.crossEntropy(s210, 2) - e210[0]) <= 64 * U, "2, 1, 0 against the model");

        System.out.println("OK B-cross-entropy checks=" + checks);
        if (args.length > 0) {
            System.out.println("worst loss error as a share of its bound: " + worst);
            System.out.println("q = 0.01: squared " + formula + " (nudged " + fdSq + "), cross-entropy " + ceSlope + ", ratio " + ceSlope / formula);
        }
    }
}
