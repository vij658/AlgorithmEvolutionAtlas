// V1 · 2026-12-23 15:44 CST
import atlas.DecisionThreshold;
import atlas.ExpectationLinear;
import java.util.Random;

/**
 * Referee for B-decision-threshold. Second models: the choice made by comparing the two expected
 * costs in whole numbers (p = a / b, whole costs), with no threshold at all; the expected costs as
 * a mean over a table of outcomes (A-expectation-linear); and a search over every possible cut.
 * Every bound was derived before the first run (u = 2^-53):
 *  1. exhaustive: costs 1 to 20 each and p = a / b for every b up to 40: the class says yes
 *     (p >= t) exactly when yes costs no more, (b - a) cFp <= a cFn; two different fractions here
 *     differ by at least 1 / 1600, far more than a rounding, so the comparison is exact; a cut of
 *     cFn / (cFp + cFn) fails this;
 *  2. the expected costs are the table means p * 0 + (1 - p) cFp and p cFn + (1 - p) * 0, within
 *     4u of them;
 *  3. the cut is the cheapest: over seeded sets of cases with chances a / 40, the expected total
 *     cost at t (in whole units of 1/40) is no higher than at any other cut, tried at every chance
 *     in the set and past both ends;
 *  4. the total cost on held-out data is FP cFp + FN cFn, counted here case by case, exactly; over
 *     4000 seeded draws with honest chances its mean is within 6 standard errors of the expected
 *     total (the variance of each case's cost is derived from its two outcomes);
 *  5. only the ratio of the costs counts (whole multiples give the same cut, exactly); equal costs
 *     give 0.5;
 *  6. a dishonest chance misleads: told 0.9 when the truth is 0.5, with a false alarm costing 9
 *     and a miss 1, the rule says yes and pays 4.5 on average where no would pay 0.5;
 *  7. the worked numbers: a miss costing 9 and a false alarm 1 give the cut 0.1; at p = 0.2 no costs
 *     1.8 and yes 0.8, though no is four times as likely.
 */
public class BkDecisionThreshold {
    static final double U = 0x1p-53;
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-decision-threshold " + why);
            System.exit(1);
        }
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        int broken = 0, cases = 0;

        // 1. exhaustive against the whole-number comparison of costs
        for (int cfp = 1; cfp <= 20; cfp++)
            for (int cfn = 1; cfn <= 20; cfn++) {
                double t = DecisionThreshold.decisionThreshold(cfp, cfn);
                double wrong = (double) cfn / (cfp + cfn);
                for (int b = 1; b <= 40; b++)
                    for (int a = 0; a <= b; a++) {
                        double p = (double) a / b;
                        boolean yesCheaper = (long) (b - a) * cfp <= (long) a * cfn;
                        need((p >= t) == yesCheaper, "cut " + t + " gives the wrong answer at p = " + a + "/" + b);
                        cases++;
                        if ((p >= wrong) != yesCheaper) broken++;
                    }
            }
        need(broken > cases / 10, "check 1 cannot catch the cut cFn / (cFp + cFn)");

        // 2. expected costs as means over the outcomes
        for (int i = 0; i < 20000; i++) {
            double p = r.nextDouble(), cfp = 1 + r.nextInt(50), cfn = 1 + r.nextInt(50);
            double[] e = DecisionThreshold.expectedCosts(p, cfp, cfn);
            double[][] chance = {{p, 1 - p}};
            double yes = ExpectationLinear.mean(chance, new double[][] {{0, cfp}});
            double no = ExpectationLinear.mean(chance, new double[][] {{cfn, 0}});
            need(Math.abs(e[0] - yes) <= 4 * U * Math.max(yes, 1), "the cost of yes is not its mean");
            need(Math.abs(e[1] - no) <= 4 * U * Math.max(no, 1), "the cost of no is not its mean");
        }

        // 3. the cut is the cheapest of all cuts, and 4. the total cost
        double worstZ = 0;
        for (int set = 0; set < 300; set++) {
            int n = 5 + r.nextInt(60), cfp = 1 + r.nextInt(20), cfn = 1 + r.nextInt(20);
            int[] a = new int[n];
            double[] p = new double[n];
            for (int i = 0; i < n; i++) p[i] = (a[i] = r.nextInt(41)) / 40.0;
            double t = DecisionThreshold.decisionThreshold(cfp, cfn);
            long best = Long.MAX_VALUE, atT = 0;
            double[] cuts = new double[n + 3];
            for (int i = 0; i < n; i++) cuts[i] = p[i];
            cuts[n] = -1;
            cuts[n + 1] = 2;
            cuts[n + 2] = t;
            for (double cut : cuts) {
                long cost40 = 0;                    // expected total cost in units of 1/40
                for (int i = 0; i < n; i++) cost40 += p[i] >= cut ? (long) (40 - a[i]) * cfp : (long) a[i] * cfn;
                best = Math.min(best, cost40);
                if (cut == t) atT = cost40;
            }
            need(atT == best, "another cut is cheaper than t");

            // 4. on held-out draws
            double expected = 0, var = 0, sum = 0;
            for (int i = 0; i < n; i++) {
                boolean yes = p[i] >= t;
                double bad = yes ? cfp : cfn, chanceBad = yes ? 1 - p[i] : p[i];
                expected += chanceBad * bad;
                var += chanceBad * (1 - chanceBad) * bad * bad;
            }
            int draws = 4000;
            for (int d = 0; d < draws; d++) {
                boolean[] truth = new boolean[n];
                long fp = 0, fn = 0;
                for (int i = 0; i < n; i++) {
                    truth[i] = r.nextInt(40) < a[i];
                    boolean yes = p[i] >= t;
                    if (yes && !truth[i]) fp++;
                    if (!yes && truth[i]) fn++;
                }
                double total = DecisionThreshold.totalCost(truth, p, t, cfp, cfn);
                need(total == fp * cfp + fn * cfn, "the total cost is not FP cFp + FN cFn");
                sum += total;
            }
            double z = var == 0 ? 0 : Math.abs(sum / draws - expected) / Math.sqrt(var / draws);
            if (var == 0) need(sum / draws == expected, "a sure total cost should not vary");
            worstZ = Math.max(worstZ, z);
            need(z <= 6, "the mean held-out cost is " + z + " standard errors from the expected total");
        }

        // 5. only the ratio counts
        for (int cfp = 1; cfp <= 20; cfp++)
            for (int cfn = 1; cfn <= 20; cfn++)
                for (int c = 2; c <= 50; c++)
                    need(DecisionThreshold.decisionThreshold(c * cfp, c * cfn) == DecisionThreshold.decisionThreshold(cfp, cfn),
                            "scaling both costs moves the cut");
        need(DecisionThreshold.decisionThreshold(3, 3) == 0.5, "equal costs should give 0.5");

        // 6. a dishonest chance
        double told = 0.9, truth = 0.5;
        need(told >= DecisionThreshold.decisionThreshold(9, 1), "told 0.9, the rule should say yes");
        double[] real = DecisionThreshold.expectedCosts(truth, 9, 1);
        need(real[0] == 4.5 && real[1] == 0.5, "with the true 0.5, yes should cost 4.5 and no 0.5");

        // 7. the worked numbers
        need(DecisionThreshold.decisionThreshold(1, 9) == 0.1, "the cut should be 0.1");
        double[] e = DecisionThreshold.expectedCosts(0.2, 1, 9);
        need(Math.abs(e[1] - 1.8) <= 4 * U && Math.abs(e[0] - 0.8) <= 4 * U, "at 0.2: no 1.8, yes 0.8");
        need(e[0] < e[1] && 0.2 >= 0.1, "at 0.2 the rule should say yes");
        need(Math.abs((1 - 0.2) / 0.2 - 4) <= 4 * U, "no should be four times as likely");

        System.out.println("OK B-decision-threshold checks=" + checks);
        if (args.length > 0) System.out.println("broken cut caught in " + broken + " of " + cases + "; worst z " + worstZ);
    }
}
