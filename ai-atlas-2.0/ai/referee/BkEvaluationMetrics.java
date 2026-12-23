// V1 · 2026-12-23 15:38 CST
import atlas.EvaluationMetrics;
import atlas.GeneralisationGap;
import atlas.ProbabilityRules;
import java.util.Arrays;
import java.util.Random;

/**
 * Referee for B-evaluation-metrics. Second models: the four boxes counted as events on the
 * examples, each weighing 1/n, through A-probability-rules; the ROC area as the trapezoid area
 * under the curve swept by moving the cut, in whole numbers of 1/(2PN); and a seeded simulation
 * of many held-out sets for the error bar. Every bound was derived before the first run (u = 2^-53):
 *  1. the boxes add up to n, TP + FN is the count of real yeses, TP + FP the count of yeses said;
 *  2. precision is P(really yes | said yes), recall P(said yes | really yes), the false positive
 *     rate P(said yes | really no), accuracy P(right): within (2n + 2) u of the value (each sum of
 *     at most n weights 1/n carries n u, the division one more);
 *  3. accuracy = pi recall + (1 - pi)(1 - FPR), with pi the share of real yeses, within 8u: a rare
 *     class barely moves accuracy; a version that swaps FP and FN fails this;
 *  4. the ROC area equals the trapezoid area exactly (both are the same rational, rounded once);
 *     a version that counts a tie as a loss fails on tied scores; perfect order gives 1, reversed
 *     order 0, all scores tied 1/2;
 *  5. the error bar sqrt(p(1 - p) / n): over 20000 seeded held-out sets of 400 with a true
 *     accuracy of 0.9, the mean of the measured accuracies is within 6 standard errors of 0.9 and
 *     their variance within 6 of its own standard errors of p(1 - p) / n (the fourth moment of a
 *     mean of Bernoulli draws gives Var(s^2) = sigma^4 (2 R / (R - 1) + kappa) / R, with
 *     kappa = (1 - 6pq) / (npq));
 *  6. a model that never says yes has precision 0 / 0, NaN;
 *  7. the worked numbers: always no on 10 yeses in 1000 gives accuracy 0.99 and recall 0; 8 right
 *     yeses, 40 false alarms and 2 misses give precision 1/6 and recall 0.8, with accuracy 0.958,
 *     below the do-nothing model's 0.99.
 */
public class BkEvaluationMetrics {
    static final double U = 0x1p-53;
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-evaluation-metrics " + why);
            System.exit(1);
        }
    }

    static boolean[] not(boolean[] a) {
        boolean[] b = new boolean[a.length];
        for (int i = 0; i < a.length; i++) b[i] = !a[i];
        return b;
    }

    /** Twice the trapezoid area under the ROC curve, in units of 1 / (P N): sweep the cut from the
     *  top score down, one distinct score at a time; each step moves right by the noes it passes
     *  and up by the yeses, and the strip under it is (old tp + new tp) / 2 high. */
    static long twiceTrapezoid(boolean[] truth, double[] score) {
        Integer[] idx = new Integer[truth.length];
        for (int i = 0; i < idx.length; i++) idx[i] = i;
        Arrays.sort(idx, (a, b) -> Double.compare(score[b], score[a]));
        long tp = 0, area2 = 0;
        int i = 0;
        while (i < idx.length) {
            int j = i;
            long dy = 0, dx = 0;
            while (j < idx.length && score[idx[j]] == score[idx[i]]) {
                if (truth[idx[j]]) dy++;
                else dx++;
                j++;
            }
            area2 += dx * (2 * tp + dy);
            tp += dy;
            i = j;
        }
        return area2;
    }

    /** A broken area: a tie counts as a loss. */
    static double tieIsLoss(boolean[] truth, double[] score) {
        double wins = 0;
        long pairs = 0;
        for (int i = 0; i < truth.length; i++)
            for (int j = 0; j < truth.length; j++)
                if (truth[i] && !truth[j]) {
                    pairs++;
                    if (score[i] > score[j]) wins++;
                }
        return wins / pairs;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        int caughtSwap = 0, caughtTie = 0, tiedCases = 0;

        for (int trial = 0; trial < 4000; trial++) {
            int n = 2 + r.nextInt(300);
            double rare = trial % 3 == 0 ? 0.05 : 0.5;
            boolean[] truth = new boolean[n], said = new boolean[n];
            double[] score = new double[n];
            int levels = trial % 2 == 0 ? 5 : 1000000;
            for (int i = 0; i < n; i++) {
                truth[i] = r.nextDouble() < rare;
                score[i] = r.nextInt(levels) + (truth[i] ? r.nextInt(3) : 0);
                said[i] = r.nextDouble() < 0.5;
            }
            int[] c = EvaluationMetrics.evaluationMetrics(truth, said);
            int yes = 0, saidYes = 0;
            for (int i = 0; i < n; i++) {
                if (truth[i]) yes++;
                if (said[i]) saidYes++;
            }
            // 1. the boxes
            need(c[0] + c[1] + c[2] + c[3] == n, "the boxes do not add up to n");
            need(c[0] + c[2] == yes, "TP + FN is not the count of real yeses");
            need(c[0] + c[1] == saidYes, "TP + FP is not the count of yeses said");

            // 2. rates as conditional chances
            double[] p = new double[n];
            Arrays.fill(p, 1.0 / n);
            double tol = (2.0 * n + 2) * U;
            boolean[] right = new boolean[n];
            for (int i = 0; i < n; i++) right[i] = truth[i] == said[i];
            double acc = EvaluationMetrics.accuracy(c);
            need(Math.abs(acc - ProbabilityRules.prob(p, right)) <= tol * Math.max(acc, U), "accuracy is not P(right)");
            if (saidYes > 0) {
                double v = EvaluationMetrics.precision(c), w = ProbabilityRules.given(p, truth, said);
                need(Math.abs(v - w) <= tol * v + U, "precision is not P(really yes | said yes)");
            } else {
                need(Double.isNaN(EvaluationMetrics.precision(c)), "precision with no yes said is not NaN");
            }
            if (yes > 0 && yes < n) {
                double rec = EvaluationMetrics.recall(c), fpr = EvaluationMetrics.falsePositiveRate(c);
                need(Math.abs(rec - ProbabilityRules.given(p, said, truth)) <= tol * rec + U, "recall is not P(said yes | really yes)");
                need(Math.abs(fpr - ProbabilityRules.given(p, said, not(truth))) <= tol * fpr + U, "FPR is not P(said yes | really no)");

                // 3. accuracy mixes recall and specificity by the share of each class
                double pi = (double) yes / n;
                need(Math.abs(acc - (pi * rec + (1 - pi) * (1 - fpr))) <= 8 * U, "accuracy is not pi recall + (1 - pi)(1 - FPR)");
                int[] swapped = {c[0], c[2], c[1], c[3]};
                double rs = EvaluationMetrics.recall(swapped), fs = EvaluationMetrics.falsePositiveRate(swapped);
                if (c[1] != c[2] && Math.abs(EvaluationMetrics.accuracy(swapped) - (pi * rs + (1 - pi) * (1 - fs))) > 8 * U) caughtSwap++;

                // 4. ROC area against the trapezoid
                long p2n = 2L * yes * (n - yes);
                double area = EvaluationMetrics.rocArea(truth, score);
                long t2 = twiceTrapezoid(truth, score);
                need(area == (double) t2 / p2n, "ROC area is not the trapezoid area under the curve");
                double broken = tieIsLoss(truth, score);
                boolean ties = false;
                for (int i = 0; i < n && !ties; i++)
                    for (int j = 0; j < n; j++)
                        if (truth[i] && !truth[j] && score[i] == score[j]) { ties = true; break; }
                if (ties) {
                    tiedCases++;
                    if (broken != (double) t2 / p2n) caughtTie++;
                }
            }
        }
        need(caughtSwap > 1000, "check 3 cannot catch FP and FN swapped (" + caughtSwap + ")");
        need(tiedCases > 1000 && caughtTie == tiedCases, "check 4 cannot catch a tie counted as a loss");

        // 4. ends of the ROC area
        boolean[] t = {true, true, true, false, false};
        need(EvaluationMetrics.rocArea(t, new double[] {5, 4, 3, 2, 1}) == 1, "perfect order should give 1");
        need(EvaluationMetrics.rocArea(t, new double[] {1, 2, 3, 4, 5}) == 0, "reversed order should give 0");
        need(EvaluationMetrics.rocArea(t, new double[] {7, 7, 7, 7, 7}) == 0.5, "all ties should give 1/2");

        // 5. the error bar, by simulation
        int n = 400, runs = 20000;
        double pTrue = 0.9, q = 1 - pTrue, sum = 0, sum2 = 0;
        for (int k = 0; k < runs; k++) {
            boolean[] truth = new boolean[n], said = new boolean[n];
            for (int i = 0; i < n; i++) {
                truth[i] = r.nextBoolean();
                said[i] = r.nextDouble() < pTrue ? truth[i] : !truth[i];
            }
            double a = EvaluationMetrics.accuracy(EvaluationMetrics.evaluationMetrics(truth, said));
            sum += a;
            sum2 += a * a;
        }
        double mean = sum / runs, var = (sum2 - runs * mean * mean) / (runs - 1);
        double sigma2 = pTrue * q / n, kappa = (1 - 6 * pTrue * q) / (n * pTrue * q);
        double sdVar = sigma2 * Math.sqrt((2.0 * runs / (runs - 1) + kappa) / runs);
        need(Math.abs(mean - pTrue) <= 6 * Math.sqrt(sigma2 / runs), "the mean accuracy is not the true accuracy");
        need(Math.abs(var - sigma2) <= 6 * sdVar, "the spread of accuracy is not p(1 - p) / n");
        need(Math.abs(EvaluationMetrics.accuracyError(new int[] {180, 20, 20, 180}) - Math.sqrt(sigma2)) <= 4 * U,
                "the error bar is not sqrt(p(1 - p) / n)");

        // 6 and 7. the worked numbers
        int[] never = {0, 0, 10, 990};
        need(EvaluationMetrics.accuracy(never) == 0.99, "always no should score 0.99");
        need(EvaluationMetrics.recall(never) == 0, "always no should find none");
        need(Double.isNaN(EvaluationMetrics.precision(never)), "always no has no precision");
        int[] model = {8, 40, 2, 950};
        need(Math.abs(EvaluationMetrics.precision(model) - 1.0 / 6) <= U, "precision should be 1/6");
        need(Math.round(EvaluationMetrics.precision(model) * 1000) == 167, "precision should be about 0.167");
        need(EvaluationMetrics.recall(model) == 0.8, "recall should be 0.8");
        need(EvaluationMetrics.accuracy(model) == 0.958, "accuracy should be 0.958");
        need(EvaluationMetrics.accuracy(model) < EvaluationMetrics.accuracy(never), "the useful model should score lower");

        System.out.println("OK B-evaluation-metrics checks=" + checks);
        if (args.length > 0) {
            System.out.println("swaps caught " + caughtSwap + ", tied cases " + tiedCases + " all caught " + (caughtTie == tiedCases));
            System.out.println("simulated mean " + mean + " variance " + var + " formula " + sigma2);
        }
    }
}
