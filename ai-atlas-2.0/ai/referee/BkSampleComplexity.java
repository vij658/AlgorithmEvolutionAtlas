// V1 · 2026-12-23 16:06 CST
import atlas.SampleComplexity;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.util.Random;

/**
 * Referee for B-sample-complexity. The second model uses no logarithm: it finds the first n that
 * keeps a bound by trying it, with a high-precision exp (BigDecimal series), and it counts the
 * binomial tails in whole numbers. Every bound was derived before the first run.
 *  1. sampleComplexity is the first n with 2 M exp(-2 n eps^2) <= delta, consistentSamples the first
 *     with M exp(-n eps) <= delta; a case within 1e-9 of the edge is left out (the class rounds);
 *  2. closeness is the eps that makes the first of these equal to delta (relative 1e-10: eps is
 *     rounded and the exponent stays under 1500);
 *  3. the promise itself, exactly: with that n, M times the chance that one model's seen error is off
 *     by eps or more, for every true error 0, 0.01, ..., 1, is at most delta (any dependence between
 *     the models); the same for the spotless pick, M (1 - eps)^n;
 *  4. the union is needed: with the rows for one model, 100 independent guessers are fooled far more
 *     often than delta, so the check can fail;
 *  5. unionBound over every weighting 0..2 of four outcomes and every three events: P(any) is the
 *     whole-number value and never passes the sum, equal exactly when the events do not meet;
 *  6. fooledShare against 1 - (1 - P(Bin(n, 1/2) <= t))^M, within six standard errors;
 *  7. allRules against 2^(2^d), ln against k ln a (within 8 u (ln + 1));
 *  8. the page's numbers, and the 0.32 of the contest worked out from the binomial counts.
 */
public class BkSampleComplexity {
    static final double U = 0x1p-53;
    static final MathContext MC = new MathContext(50);
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-sample-complexity " + why);
            System.exit(1);
        }
    }

    /** e^x for x >= 0: halve until at most 1, sum the series, square back. */
    static BigDecimal exp(BigDecimal x) {
        int halved = 0;
        while (x.compareTo(BigDecimal.ONE) > 0) {
            x = x.divide(BigDecimal.valueOf(2), MC);
            halved++;
        }
        BigDecimal term = BigDecimal.ONE, sum = BigDecimal.ONE;
        for (int i = 1; i <= 45; i++) {
            term = term.multiply(x, MC).divide(BigDecimal.valueOf(i), MC);
            sum = sum.add(term, MC);
        }
        for (int i = 0; i < halved; i++) sum = sum.multiply(sum, MC);
        return sum;
    }

    /** delta e^(rate n) / (factor M): at least 1 means that n rows keep the bound. */
    static BigDecimal ratio(BigInteger m, int factor, BigDecimal rate, double delta, long n) {
        BigDecimal left = new BigDecimal(delta).multiply(exp(rate.multiply(BigDecimal.valueOf(n))), MC);
        return left.divide(new BigDecimal(m.multiply(BigInteger.valueOf(factor))), MC);
    }

    static boolean nearEdge(BigDecimal ratio) {
        return ratio.subtract(BigDecimal.ONE).abs().compareTo(new BigDecimal("1E-9")) < 0;
    }

    /** Rows enough for one claim, by search: the first n with ratio >= 1 (the ratio grows with n). */
    static long firstRows(BigInteger m, int factor, BigDecimal rate, double delta) {
        long hi = 1;
        while (ratio(m, factor, rate, delta, hi).compareTo(BigDecimal.ONE) < 0) hi *= 2;
        long lo = 0;                                   // n = 0 rows: ratio = delta / (factor M) < 1
        while (hi - lo > 1) {
            long mid = (lo + hi) / 2;
            if (ratio(m, factor, rate, delta, mid).compareTo(BigDecimal.ONE) >= 0) hi = mid;
            else lo = mid;
        }
        return hi;
    }

    static BigDecimal rateHoeffding(double eps) {
        return new BigDecimal(eps).pow(2).multiply(BigDecimal.valueOf(2));
    }

    /** C(n, k) a^k b^(n-k) summed over the k with |100 k - a n| >= e n (a + b = 100, eps = e / 100). */
    static BigInteger tail(int n, int a, int e) {
        BigInteger sum = BigInteger.ZERO;
        if (a == 0 || a == 100) return sum;            // the seen error is always the true one
        int b = 100 - a;
        BigInteger term = BigInteger.valueOf(b).pow(n);
        for (int k = 0; k <= n; k++) {
            if (Math.abs(100L * k - (long) a * n) >= (long) e * n) sum = sum.add(term);
            if (k < n) {
                term = term.multiply(BigInteger.valueOf((long) (n - k) * a))
                        .divide(BigInteger.valueOf((long) (k + 1) * b));
            }
        }
        return sum;
    }

    /** P(Bin(n, 1/2) <= t), as a whole number out of 2^n. */
    static BigInteger lower(int n, int t) {
        BigInteger c = BigInteger.ONE, sum = BigInteger.ZERO;
        for (int k = 0; k <= t; k++) {
            sum = sum.add(c);
            c = c.multiply(BigInteger.valueOf(n - k)).divide(BigInteger.valueOf(k + 1));
        }
        return sum;
    }

    static double fooledExact(int models, int n, int t) {
        BigDecimal one = new BigDecimal(lower(n, t)).divide(new BigDecimal(BigInteger.ONE.shiftLeft(n)), MC);
        return BigDecimal.ONE.subtract(BigDecimal.ONE.subtract(one).pow(models, MC)).doubleValue();
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);

        // 1 and 2. the first n that keeps the bound, and the promise turned round
        int tried = 0;
        for (int trial = 0; trial < 400; trial++) {
            BigInteger m = BigInteger.ONE.add(new BigInteger(r.nextInt(110), r));
            double eps = 0.02 + 0.48 * r.nextDouble();
            double delta = 0.5 * Math.pow(10, -6 * r.nextDouble());
            long n = SampleComplexity.sampleComplexity(m, eps, delta);
            BigDecimal rate = rateHoeffding(eps);
            if (!nearEdge(ratio(m, 2, rate, delta, n)) && !nearEdge(ratio(m, 2, rate, delta, n - 1))) {
                need(n == firstRows(m, 2, rate, delta), "sampleComplexity is not the first n that keeps 2 M exp(-2 n eps^2) <= delta");
                tried++;
            }
            long s = SampleComplexity.consistentSamples(m, eps, delta);
            BigDecimal rateOne = new BigDecimal(eps);
            if (!nearEdge(ratio(m, 1, rateOne, delta, s)) && !nearEdge(ratio(m, 1, rateOne, delta, s - 1))) {
                need(s == firstRows(m, 1, rateOne, delta), "consistentSamples is not the first n that keeps M exp(-n eps) <= delta");
                tried++;
            }
            double c = SampleComplexity.closeness(m, n, delta);
            double at = ratio(m, 2, rateHoeffding(c), delta, n).doubleValue();
            need(Math.abs(at - 1) <= 1e-10, "closeness does not make the bound equal to delta");
            need(c <= eps * (1 + 1e-12), "n rows do not promise the eps they were asked for");
            need(SampleComplexity.closeness(m, Math.max(1, n - 1), delta) >= eps * (1 - 1e-12) || n == 1,
                    "one row fewer already promises eps");
        }
        need(tried >= 700, "too few cases were away from the edge to mean anything");

        // 3. the promise, exactly, for every true error on a grid
        long[][] cases = {{1, 10, 20}, {2, 30, 10}, {10, 20, 20}, {100, 10, 20}, {1000000, 10, 20}};   // M, 100 eps, 1/delta
        double worstShare = 0;
        for (long[] cs : cases) {
            BigInteger m = BigInteger.valueOf(cs[0]);
            int e = (int) cs[1];
            long oneOverDelta = cs[2];
            int n = (int) SampleComplexity.sampleComplexity(m, e / 100.0, 1.0 / oneOverDelta);
            BigInteger limit = BigInteger.valueOf(100).pow(n);
            for (int a = 0; a <= 100; a++) {
                BigInteger off = tail(n, a, e).multiply(m).multiply(BigInteger.valueOf(oneOverDelta));
                need(off.compareTo(limit) <= 0, "M times the exact tail passes delta: M=" + m + " true error " + a + "/100");
                worstShare = Math.max(worstShare, off.multiply(BigInteger.valueOf(1000000)).divide(limit).intValue() / 1e6);
            }
            int s = (int) SampleComplexity.consistentSamples(m, e / 100.0, 1.0 / oneOverDelta);
            BigInteger kept = BigInteger.valueOf(100 - e).pow(s).multiply(m).multiply(BigInteger.valueOf(oneOverDelta));
            need(kept.compareTo(BigInteger.valueOf(100).pow(s)) <= 0, "a bad model is spotless more often than delta: M=" + m);
        }

        // 4. without the union the promise is broken
        int alone = (int) SampleComplexity.sampleComplexity(BigInteger.ONE, 0.1, 0.05);
        BigDecimal offOne = new BigDecimal(tail(alone, 50, 10)).divide(new BigDecimal(BigInteger.valueOf(100).pow(alone)), MC);
        double someOff = BigDecimal.ONE.subtract(BigDecimal.ONE.subtract(offOne).pow(100, MC)).doubleValue();
        need(someOff > 0.05 && offOne.doubleValue() <= 0.05,
                "with the rows for one model, a hundred guessers are still safe: the union check cannot fail");
        need(SampleComplexity.chanceSomeIsOff(1, alone, 0.1) <= 0.05 && SampleComplexity.chanceSomeIsOff(100, alone, 0.1) == 1,
                "chanceSomeIsOff does not say nothing for a hundred models on the rows for one");

        // chanceSomeIsOff against the high-precision exp
        for (int trial = 0; trial < 2000; trial++) {
            int models = 1 + r.nextInt(1000), n = 1 + r.nextInt(2000);
            double eps = 0.01 + 0.3 * r.nextDouble();
            double want = Math.min(1, 2.0 * models / exp(rateHoeffding(eps).multiply(BigDecimal.valueOf(n))).doubleValue());
            double got = SampleComplexity.chanceSomeIsOff(models, n, eps);
            need(Math.abs(got - want) <= 1e-10 * want, "chanceSomeIsOff is not min(1, M 2 exp(-2 n eps^2))");
        }

        // 5. the union bound on every small table
        int[] w = new int[4];
        for (int wc = 1; wc < 81; wc++) {
            int total = 0;
            for (int k = 0, c = wc; k < 4; k++, c /= 3) total += w[k] = c % 3;
            double[] p = new double[4];
            for (int k = 0; k < 4; k++) p[k] = (double) w[k] / total;
            for (int events = 0; events < 4096; events++) {
                boolean[][] bad = new boolean[3][4];
                int any = 0, sum = 0;
                boolean meet = false;
                for (int k = 0; k < 4; k++) {
                    int in = 0;
                    for (int ev = 0; ev < 3; ev++) {
                        if (bad[ev][k] = ((events >> (4 * ev + k)) & 1) == 1) in++;
                    }
                    if (in > 0) any += w[k];
                    sum += in * w[k];
                    meet |= in > 1 && w[k] > 0;
                }
                double[] got = SampleComplexity.unionBound(p, bad);
                need(Math.abs(got[0] - (double) any / total) <= 1e-12 && Math.abs(got[1] - (double) sum / total) <= 1e-12,
                        "unionBound does not give P(any) and the sum of the chances");
                need(any <= sum && (any == sum) != meet, "P(any) passes the sum, or equality does not mean that no two events meet");
            }
        }

        // 6. the coin contest replayed
        int[][] contest = {{100, 50, 17, 16}, {10, 25, 13, 9}};      // M, n, 100 eps, the largest count that fools
        double[] shares = new double[2], truth = new double[2];
        int trials = 3000;
        for (int i = 0; i < contest.length; i++) {
            int models = contest[i][0], n = contest[i][1], t = contest[i][3];
            double eps = contest[i][2] / 100.0;
            need(100 * t <= (50 - contest[i][2]) * n && 100 * (t + 1) > (50 - contest[i][2]) * n, "the referee's own threshold is wrong");
            truth[i] = fooledExact(models, n, t);
            shares[i] = SampleComplexity.fooledShare(models, n, eps, trials, 12345L + i);
            double se = Math.sqrt(truth[i] * (1 - truth[i]) / trials);
            need(Math.abs(shares[i] - truth[i]) <= 6 * se, "fooledShare " + shares[i] + " is not the exact " + truth[i]);
            need(truth[i] <= SampleComplexity.chanceSomeIsOff(models, n, eps), "the exact chance passes the bound");
        }

        // 7. counting and the logarithm
        for (int d = 0; d <= 12; d++) {
            need(SampleComplexity.allRules(d).equals(BigInteger.ONE.shiftLeft(1 << d)), "allRules is not 2^(2^d)");
        }
        for (int a : new int[] {2, 3, 5, 7, 10}) {
            for (int k = 1; k <= 1100; k += 7) {
                double want = k * Math.log(a);
                need(Math.abs(SampleComplexity.ln(BigInteger.valueOf(a).pow(k)) - want) <= 8 * U * (want + 1), "ln of a large count is off");
            }
        }

        // 8. the numbers on the page
        BigInteger hundred = BigInteger.valueOf(100), million = BigInteger.valueOf(1000000), ten = SampleComplexity.allRules(10);
        BigDecimal page = rateHoeffding(0.1);
        need(firstRows(BigInteger.ONE, 2, page, 0.05) == 185 && SampleComplexity.sampleComplexity(BigInteger.ONE, 0.1, 0.05) == 185, "not 185 rows for one model");
        need(firstRows(hundred, 2, page, 0.05) == 415 && SampleComplexity.sampleComplexity(hundred, 0.1, 0.05) == 415, "not 415 rows for 100 models");
        need(firstRows(million, 2, page, 0.05) == 876 && SampleComplexity.sampleComplexity(million, 0.1, 0.05) == 876, "not 876 rows for a million");
        need(876 < 5 * 185, "a million times the models cost five times the rows or more");
        need(firstRows(hundred, 1, new BigDecimal(0.1), 0.05) == 77 && SampleComplexity.consistentSamples(hundred, 0.1, 0.05) == 77, "not 77 rows for a spotless pick");
        need(firstRows(ten, 2, page, 0.05) == 35674 && SampleComplexity.sampleComplexity(ten, 0.1, 0.05) == 35674, "not 35674 rows for every rule on 10 inputs");
        need(ten.equals(BigInteger.ONE.shiftLeft(1024)) && (1 << 10) == 1024, "10 yes-or-no inputs do not make 1024 inputs and 2^1024 rules");
        double fifty = SampleComplexity.closeness(hundred, 50, 0.05);
        need(Math.round(fifty * 100) == 29, "50 rows do not promise 0.29");
        BigInteger total = BigInteger.ONE.shiftLeft(50), expectedMin = BigInteger.ZERO;
        for (int k = 0; k < 50; k++) expectedMin = expectedMin.add(total.subtract(lower(50, k)).pow(100));
        double winner = new BigDecimal(expectedMin).divide(new BigDecimal(total.pow(100)), MC).doubleValue() / 50;
        need(Math.round(winner * 100) == 32, "the winner of 100 guessers on 50 rows does not average 0.32");
        need(0.5 - winner <= fifty, "the winner's score does not fit inside the promise");

        System.out.println("OK B-sample-complexity checks=" + checks);
        if (args.length > 0) {
            System.out.println("worst M*tail/delta " + worstShare + "; a hundred guessers on " + alone + " rows: " + someOff);
            System.out.println("contest exact " + truth[0] + " seen " + shares[0] + ", " + truth[1] + " seen " + shares[1]);
            System.out.println("eps for 50 rows " + fifty + ", winner " + winner);
        }
    }
}
