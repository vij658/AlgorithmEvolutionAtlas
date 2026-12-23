// V1 · 2026-12-23 15:13 CST
package atlas;

/** Count the two kinds of error apart, then read the rates. */
public class EvaluationMetrics {
    /** {TP, FP, FN, TN}: truth[i] is the real answer,
     *  said[i] the model's yes or no. */
    public static int[] evaluationMetrics(
            boolean[] truth, boolean[] said) {
        int[] c = new int[4];
        for (int i = 0; i < truth.length; i++) {
            if (said[i]) c[truth[i] ? 0 : 1]++;
            else c[truth[i] ? 2 : 3]++;
        }
        return c;
    }

    /** (TP + TN) / n: the share of answers that were right. */
    public static double accuracy(int[] c) {
        return (double) (c[0] + c[3])
            / (c[0] + c[1] + c[2] + c[3]);
    }

    /** TP / (TP + FP): of the yeses, how many were right.
     *  NaN when the model never says yes. */
    public static double precision(int[] c) {
        return (double) c[0] / (c[0] + c[1]);
    }

    /** TP / (TP + FN): of the real yeses, how many were found. */
    public static double recall(int[] c) {
        return (double) c[0] / (c[0] + c[2]);
    }

    /** FP / (FP + TN): of the real noes, how many were
     *  called yes by mistake. */
    public static double falsePositiveRate(int[] c) {
        return (double) c[1] / (c[1] + c[3]);
    }

    /** Area under the ROC curve: the chance that a random real
     *  yes scores above a random real no (a tie counts half). */
    public static double rocArea(
            boolean[] truth, double[] score) {
        double wins = 0;
        long pairs = 0;
        for (int i = 0; i < truth.length; i++) {
            if (!truth[i]) continue;
            for (int j = 0; j < truth.length; j++) {
                if (truth[j]) continue;
                pairs++;
                if (score[i] > score[j]) wins += 1;
                else if (score[i] == score[j]) wins += 0.5;
            }
        }
        return wins / pairs;
    }

    /** The error bar on accuracy measured on n held-out
     *  examples (A-generalisation-gap). */
    public static double accuracyError(int[] c) {
        int n = c[0] + c[1] + c[2] + c[3];
        return GeneralisationGap.standardError(accuracy(c), n);
    }
}
