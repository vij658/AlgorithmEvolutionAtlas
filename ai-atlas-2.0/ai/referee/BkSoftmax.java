// V1 · 2026-12-23 15:41 CST
import atlas.Softmax;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Random;

/**
 * Referee for B-softmax. The second model is the same chances in 80-digit decimals:
 * e^(s - m) by a Taylor series after halving ten times, divided by their exact sum, with no
 * double arithmetic. Every bound was derived before the first run (u = 2^-53; Math.exp within
 * 1 ulp, at most 2u):
 *  1. against the decimal model, k = 1 to 40 scores in [-600, 600]: each chance within
 *     2u (|x| + 2k + 4) of itself, x = s - LSE, plus 2^-1000 for chances that round below the
 *     normal range. Derivation: the rounding of LSE multiplies every exp and the total alike, so
 *     the division takes it out; each exp carries 2u plus u|x| from the subtraction; the total of
 *     k terms adds (k - 1)u plus at most k u / e from the terms' own errors (e^x |x| <= 1/e);
 *     the division adds u; then doubled for second-order terms;
 *  2. every chance is at least 0 and they add to 1 within 2ku; the class never refuses;
 *  3. adding the same number to every score leaves the chances where the model puts them (the
 *     model of s + c is exactly the model of s for whole c): 102, 101, 100 give the chances of 2, 1, 0;
 *  4. two classes (z, 0) give the sigmoid 1 / (1 + e^-z) within the bound of 1;
 *  5. the slope of a chance on its own score is q (1 - q): against a central difference with step
 *     h = 1e-4, within h^2 / 48 (the third derivative of a sigmoid is at most 1/8) plus the
 *     rounding of the two chances over 2h and of the step itself; a slope of q alone fails
 *     every time q^2 is more than twice that bound;
 *     scores 40 apart leave the leader a slope below e^-39;
 *  6. no overflow: 1000 and 999 give the sigmoid of 1, where the plain exp / sum gives NaN;
 *  7. the worked numbers: 2, 1, 0 give 0.6652 and 0.0900.
 */
public class BkSoftmax {
    static final double U = 0x1p-53, FLOOR = 0x1p-1000;
    static final MathContext MC = new MathContext(80, RoundingMode.HALF_EVEN);
    static final BigDecimal TINY = new BigDecimal("1e-90");
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-softmax " + why);
            System.exit(1);
        }
    }

    /** e^x for x <= 0, |x| <= 2100: halve ten times, Taylor series, square ten times. */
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

    /** The decimal model: e^(s - m) over the sum, for each score. */
    static double[] exact(double[] s) {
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
        double[] q = new double[s.length];
        for (int i = 0; i < s.length; i++) q[i] = e[i].divide(sum, MC).doubleValue();
        return q;
    }

    /** The bound of check 1 for chance i; |x| = |ln q| from the model. */
    static double bound(double ex, int k) {
        double x = ex > 0 ? -Math.log(ex) : 1500;
        return 2 * U * (x + 2 * k + 4) * ex + FLOOR;
    }

    static void againstModel(double[] got, double[] ex, String what) {
        for (int i = 0; i < got.length; i++)
            need(Math.abs(got[i] - ex[i]) <= bound(ex[i], got.length), what + ": chance " + i + " off by " + Math.abs(got[i] - ex[i]));
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        double worst = 0;

        for (int trial = 0; trial < 1500; trial++) {
            int k = 1 + r.nextInt(40);
            double[] s = new double[k];
            double spread = trial % 3 == 0 ? 600 : trial % 3 == 1 ? 20 : 2;
            for (int i = 0; i < k; i++) s[i] = (r.nextDouble() * 2 - 1) * spread;
            if (trial % 5 == 0) for (int i = 0; i < k; i++) s[i] = Math.rint(s[i]);
            double[] q = Softmax.softmax(s), ex = exact(s);
            // 1. against the decimal model
            againstModel(q, ex, "trial " + trial);
            for (int i = 0; i < k; i++) worst = Math.max(worst, Math.abs(q[i] - ex[i]) / bound(ex[i], k));
            // 2. a distribution
            double tot = 0;
            for (double v : q) {
                need(v >= 0, "a chance is negative");
                tot += v;
            }
            need(Math.abs(tot - 1) <= 2 * k * U, "the chances do not add to 1");
            // 3. only the gaps count
            if (trial % 5 == 0 && spread < 600) {
                double c = r.nextInt(2001) - 1000;
                double[] t = new double[k];
                for (int i = 0; i < k; i++) t[i] = s[i] + c;
                double[] et = exact(t);
                for (int i = 0; i < k; i++) need(et[i] == ex[i], "the model itself is not shift-free");
                againstModel(Softmax.softmax(t), ex, "shifted by " + c);
            }
        }

        // 3 and 7. the worked numbers
        double[] q = Softmax.softmax(new double[] {2, 1, 0}), ex = exact(new double[] {2, 1, 0});
        againstModel(q, ex, "2, 1, 0");
        need(Math.round(q[0] * 1e4) == 6652 && Math.round(q[2] * 1e4) == 900, "2, 1, 0 should give 0.6652 and 0.0900");
        againstModel(Softmax.softmax(new double[] {102, 101, 100}), ex, "102, 101, 100");

        // 4. the sigmoid
        for (int i = 0; i < 2000; i++) {
            double z = (r.nextDouble() * 2 - 1) * 40;
            double[] e = exact(new double[] {z, 0});
            need(Math.abs(Softmax.sigmoid(z) - e[0]) <= bound(e[0], 2), "sigmoid of " + z + " is not 1 / (1 + e^-z)");
        }

        // 5. the slope q (1 - q)
        double h = 1e-4;
        int caught = 0, eligible = 0, tries = 2000;
        for (int trial = 0; trial < tries; trial++) {
            int k = 2 + r.nextInt(9);
            double[] s = new double[k];
            for (int i = 0; i < k; i++) s[i] = (r.nextDouble() * 2 - 1) * 10;
            int i = r.nextInt(k);
            double[] up = s.clone(), dn = s.clone();
            up[i] += h;
            dn[i] -= h;
            double step = up[i] - dn[i];
            double qi = Softmax.softmax(s)[i];
            double fd = (Softmax.softmax(up)[i] - Softmax.softmax(dn)[i]) / step;
            double epsq = 2 * U * (40 + 2 * k + 4);
            double b = h * h / 48 + 2 * epsq / step + 0.25 * 2 * U * (Math.abs(s[i]) + 1) / h;
            need(Math.abs(fd - qi * (1 - qi)) <= b, "the slope is not q (1 - q): " + Math.abs(fd - qi * (1 - qi)) + " > " + b);
            if (qi * qi > 2 * b) {          // q alone is off by q^2: big enough to see
                eligible++;
                if (Math.abs(fd - qi) > b) caught++;
            }
        }
        need(eligible >= tries / 2 && caught == eligible, "check 5 cannot catch a slope of q alone");
        double[] far = Softmax.softmax(new double[] {40, 0});
        need(far[0] * (1 - far[0]) < Math.exp(-39), "40 apart, the leader's slope should vanish");

        // 6. no overflow
        double[] big = {1000, 999};
        double[] qb = Softmax.softmax(big), eb = exact(big);
        againstModel(qb, eb, "1000, 999");
        double[] es = exact(new double[] {1, 0});
        need(Math.abs(qb[0] - es[0]) <= bound(es[0], 2), "1000, 999 should give the sigmoid of 1");
        double plain = Math.exp(1000) / (Math.exp(1000) + Math.exp(999));
        need(Double.isNaN(plain), "the plain form should give NaN here");

        System.out.println("OK B-softmax checks=" + checks);
        if (args.length > 0) {
            System.out.println("worst error as a share of its bound: " + worst);
            System.out.println("2, 1, 0 -> " + q[0] + " " + q[1] + " " + q[2] + "; slope caught " + caught + " of " + eligible);
        }
    }
}
