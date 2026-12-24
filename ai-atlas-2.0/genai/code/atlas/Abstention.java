// V1 · 2026-12-23 16:05 CST
package atlas;

import java.util.function.BiPredicate;

/** Answer only when the claims check out and the chance of being right pays for the risk. */
public class Abstention {
    public static final String DECLINE = "I do not know";

    /** A right answer gains 1, a wrong one costs w, declining gives 0. */
    public static double threshold(double w) {
        return w / (1 + w);
    }

    /** p is a calibrated chance that the whole answer is right. */
    public static String abstention(String answer, String[] shown, double least,
            BiPredicate<String, String> entails, double p, double w) {
        for (boolean ok : ClaimChecking.claimChecking(answer, shown, least, entails)) {
            if (!ok) {
                return DECLINE;
            }
        }
        return p > threshold(w) ? answer : DECLINE;
    }

    /** {share answered, expected gain per question} when p is calibrated and t is the bar. */
    public static double[] trade(double[] p, double t, double w) {
        double answered = 0;
        double gain = 0;
        for (double x : p) {
            if (x > t) {
                answered++;
                gain += x - w * (1 - x);
            }
        }
        return new double[] {answered / p.length, gain / p.length};
    }
}
