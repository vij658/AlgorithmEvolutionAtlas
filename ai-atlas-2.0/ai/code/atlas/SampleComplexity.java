// V1 · 2026-12-23 15:40 CST
package atlas;

import java.math.BigInteger;
import java.util.Random;

/** How many examples are enough for a finite set of models. */
public class SampleComplexity {

    /** Rows enough for every one of the models to have its
     *  seen error within eps of its true error, except with
     *  chance delta: ceil(ln(2·models/delta) / (2·eps²)). */
    public static long sampleComplexity(
            BigInteger models, double eps, double delta) {
        double need = ln(models) + Math.log(2 / delta);
        return (long) Math.ceil(need / (2 * eps * eps));
    }

    /** The same promise turned round: how close n rows hold
     *  all the models at once. */
    public static double closeness(
            BigInteger models, long n, double delta) {
        double need = ln(models) + Math.log(2 / delta);
        return Math.sqrt(need / (2.0 * n));
    }

    /** A limit on the chance that SOME model is off by eps or
     *  more: the number of models times Hoeffding. */
    public static double chanceSomeIsOff(
            double models, int n, double eps) {
        double one = HoeffdingBound.hoeffdingBound(n, eps);
        return Math.min(1, models * one);
    }

    /** Rows enough when the model you keep makes no mistake
     *  on them: ceil((ln models + ln(1/delta)) / eps). */
    public static long consistentSamples(
            BigInteger models, double eps, double delta) {
        double need = ln(models) + Math.log(1 / delta);
        return (long) Math.ceil(need / eps);
    }

    /** {P(some bad event), the sum of their chances}: the
     *  first never passes the second. */
    public static double[] unionBound(
            double[] p, boolean[][] bad) {
        boolean[] any = new boolean[p.length];
        double sum = 0;
        for (boolean[] event : bad) {
            sum += ProbabilityRules.prob(p, event);
            for (int k = 0; k < p.length; k++) {
                any[k] |= event[k];
            }
        }
        return new double[] {
            ProbabilityRules.prob(p, any), sum};
    }

    /** Replays the coin-flip contest of A-generalisation-gap
     *  (every true error is 1/2): the share of trials where
     *  the best model looks better than that by eps. */
    public static double fooledShare(int models, int n,
            double eps, int trials, long seed) {
        Random r = new Random(seed);
        int fooled = 0;
        for (int t = 0; t < trials; t++) {
            double seen = GeneralisationGap
                    .generalisationGap(models, n, 1, r)[0];
            if (seen <= 0.5 - eps) {
                fooled++;
            }
        }
        return (double) fooled / trials;
    }

    /** Every yes-or-no rule on d yes-or-no inputs: 2^(2^d). */
    public static BigInteger allRules(int d) {
        return CountingSequences.countingSequences(2, 1 << d);
    }

    /** The natural logarithm of a count of any size. */
    public static double ln(BigInteger count) {
        int drop = Math.max(0, count.bitLength() - 60);
        double head = count.shiftRight(drop).doubleValue();
        return Math.log(head) + drop * Math.log(2);
    }
}
