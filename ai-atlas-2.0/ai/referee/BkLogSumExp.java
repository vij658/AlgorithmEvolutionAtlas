// V1 · 2026-12-23 15:38 CST
import atlas.LogSumExp;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Random;

/**
 * Referee for B-log-sum-exp. The second model is the same quantity in 80-digit decimals: every
 * score is turned into an exact BigDecimal, exp is a Taylor series after halving the argument ten
 * times, ln is an atanh series after taking out powers of two. No double arithmetic is in it.
 * Every bound was derived before the first run (u = 2^-53; Math.exp and Math.log are within
 * 1 ulp, and 1 ulp is at most 2u of the value):
 *  1. against the decimal model, k = 1 to 50 scores, whole and real, in [-1100, 1100]:
 *     |class - exact| <= u (4k + 8 + 3 |exact|). Derivation: each of the k terms carries 2u from
 *     exp plus u|x| from the subtraction x = s - m, and t |x| u <= u / e since t = e^x; the sum
 *     of k terms in (0, 1] adds (k - 1) u of a sum that is at least 1; ln adds 1 ulp, at most
 *     2u ln 50 < 8u; the final m + ln S and the rounding of the exact value to a double add
 *     u |exact| each; doubled to cover second-order terms;
 *  2. a single score v gives back v exactly: the largest term is exactly 1 and ln 1 = 0;
 *  3. the answer is never below the largest score, and never above it plus ln k (plus the bound);
 *  4. no overflow: scores of 1000, 710 and 1e308 give finite answers where the plain form gives
 *     infinity; the plain form fails check 1 on a large score, so check 1 can fail;
 *  5. every score minus infinity, and no scores at all, give minus infinity; a score of minus
 *     infinity next to others adds nothing;
 *  6. the worked number: two scores of 1000 give 1000.6931 to four places (DR-L2b-006).
 */
public class BkLogSumExp {
    static final double U = 0x1p-53;
    static final MathContext MC = new MathContext(80, RoundingMode.HALF_EVEN);
    static final BigDecimal TINY = new BigDecimal("1e-90");
    static final BigDecimal LN2 = lnReduced(BigDecimal.valueOf(2));
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-log-sum-exp " + why);
            System.exit(1);
        }
    }

    /** e^x for x <= 0 and |x| <= 2100: halve ten times, Taylor series, square ten times. */
    static BigDecimal expBig(BigDecimal x) {
        BigDecimal q = x.divide(BigDecimal.valueOf(1024), MC);
        BigDecimal term = BigDecimal.ONE, sum = BigDecimal.ONE;
        for (int n = 1; n < 80; n++) {
            term = term.multiply(q, MC).divide(BigDecimal.valueOf(n), MC);
            sum = sum.add(term, MC);
            if (term.abs().compareTo(TINY) < 0) break;
        }
        for (int i = 0; i < 10; i++) sum = sum.multiply(sum, MC);
        return sum;
    }

    /** ln y for y in [1, 2]: 2 atanh((y - 1) / (y + 1)), where the ratio is at most 1/3. */
    static BigDecimal lnReduced(BigDecimal y) {
        BigDecimal z = y.subtract(BigDecimal.ONE).divide(y.add(BigDecimal.ONE), MC);
        BigDecimal z2 = z.multiply(z, MC), p = z, sum = BigDecimal.ZERO;
        for (int n = 0; n < 200; n++) {
            sum = sum.add(p.divide(BigDecimal.valueOf(2 * n + 1), MC), MC);
            p = p.multiply(z2, MC);
            if (p.abs().compareTo(TINY) < 0) break;
        }
        return sum.multiply(BigDecimal.valueOf(2), MC);
    }

    /** ln y for y >= 1: take out powers of two first. */
    static BigDecimal lnBig(BigDecimal y) {
        int twos = 0;
        BigDecimal two = BigDecimal.valueOf(2);
        while (y.compareTo(two) > 0) {
            y = y.divide(two, MC);
            twos++;
        }
        return LN2.multiply(BigDecimal.valueOf(twos), MC).add(lnReduced(y), MC);
    }

    /** The decimal model: m + ln sum e^(s - m), every step in 80 digits. */
    static BigDecimal exact(double[] s) {
        BigDecimal m = null;
        for (double v : s) {
            BigDecimal b = new BigDecimal(v);
            if (m == null || b.compareTo(m) > 0) m = b;
        }
        BigDecimal sum = BigDecimal.ZERO;
        for (double v : s) sum = sum.add(expBig(new BigDecimal(v).subtract(m, MC)), MC);
        return m.add(lnBig(sum), MC);
    }

    static double bound(int k, double exact) {
        return U * (4.0 * k + 8 + 3 * Math.abs(exact));
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        double worst = 0;

        // 1 and 3. against the decimal model, with the range check
        for (int trial = 0; trial < 3000; trial++) {
            int k = 1 + r.nextInt(50);
            double[] s = new double[k];
            for (int i = 0; i < k; i++) {
                s[i] = trial % 2 == 0 ? r.nextInt(2201) - 1100 : (r.nextDouble() * 2 - 1) * 1100;
            }
            if (trial % 7 == 0) for (int i = 0; i < k; i++) s[i] = s[i] / 1100 * 3;   // close scores
            double got = LogSumExp.logSumExp(s), ex = exact(s).doubleValue();
            double err = Math.abs(got - ex), b = bound(k, ex);
            worst = Math.max(worst, err / b);
            need(err <= b, "off the decimal model by " + err + " with k = " + k);
            double m = Double.NEGATIVE_INFINITY;
            for (double v : s) m = Math.max(m, v);
            need(got >= m, "below the largest score");
            need(got <= m + Math.log(k) + b, "above the largest score plus ln k");
        }

        // 2. one score comes back exactly
        for (int i = 0; i < 2000; i++) {
            double v = (r.nextDouble() * 2 - 1) * Math.pow(10, r.nextInt(300));
            need(LogSumExp.logSumExp(new double[] {v}) == v, "one score " + v + " does not come back");
        }

        // 4. no overflow, and the plain form shows why
        need(Double.isInfinite(LogSumExp.naive(new double[] {710})), "the plain form should overflow at 710");
        need(LogSumExp.logSumExp(new double[] {710}) == 710, "710 alone should give 710");
        double huge = LogSumExp.logSumExp(new double[] {1e308, 1e308});
        need(!Double.isInfinite(huge) && huge == 1e308, "1e308 twice should give 1e308 (ln 2 rounds away)");
        double[] big = {1000, 999, 3};
        double ex = exact(big).doubleValue();
        need(Math.abs(LogSumExp.logSumExp(big) - ex) <= bound(3, ex), "1000, 999, 3 against the model");
        need(!(Math.abs(LogSumExp.naive(big) - ex) <= bound(3, ex)), "check 1 cannot catch the plain form");
        double[] small = {2, 1, 0};
        ex = exact(small).doubleValue();
        need(Math.abs(LogSumExp.naive(small) - ex) <= bound(3, ex), "the plain form is fine for small scores");

        // 5. minus infinity and no scores
        double ninf = Double.NEGATIVE_INFINITY;
        need(LogSumExp.logSumExp(new double[] {ninf, ninf, ninf}) == ninf, "all minus infinity");
        need(LogSumExp.logSumExp(new double[0]) == ninf, "no scores");
        need(LogSumExp.logSumExp(new double[] {ninf, 0}) == 0, "minus infinity next to 0 adds nothing");
        need(LogSumExp.logSumExp(new double[] {ninf, 5, ninf}) == 5, "minus infinity next to 5 adds nothing");

        // 6. the worked number
        double two = LogSumExp.logSumExp(new double[] {1000, 1000});
        ex = exact(new double[] {1000, 1000}).doubleValue();
        need(Math.abs(two - ex) <= bound(2, ex), "1000, 1000 against the model");
        need(Math.round(two * 1e4) == 10006931L, "1000, 1000 should be 1000.6931");
        need(Double.isInfinite(LogSumExp.naive(new double[] {1000, 1000})), "the plain form should overflow");

        System.out.println("OK B-log-sum-exp checks=" + checks);
        if (args.length > 0) {
            System.out.println("worst error as a share of its bound: " + worst);
            System.out.println("1000, 1000 -> " + two + "; model " + ex);
        }
    }
}
