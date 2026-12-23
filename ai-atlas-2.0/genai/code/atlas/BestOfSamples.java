// V1 · 2026-12-23 15:26 CST
package atlas;

/** Draw several answers, keep the one a checker scores highest. */
public class BestOfSamples {
    /** p is a distribution over whole answers, score[a] the checker's score of answer a, one u per sample. */
    public static int bestOfSamples(double[] p, double[] score, double temperature, double[] u) {
        int best = -1;
        for (double one : u) {
            int a = TemperatureSampling.temperatureSampling(p, temperature, one);
            if (best < 0 || score[a] > score[best]) {
                best = a;
            }
        }
        return best;
    }

    /** Chance that at least one of k independent samples is right, when each is with chance p. */
    public static double anyRight(double p, int k) {
        return 1 - Math.pow(1 - p, k);
    }

    /**
     * Chance of a right answer when the checker passes a right one with chance a and a wrong one with chance b,
     * and one passed sample is taken at random (any sample if none passed). Summed over every count.
     */
    public static double chosenRight(double p, int k, double a, double b) {
        double total = 0;
        for (int right = 0; right <= k; right++) {
            for (int x = 0; x <= right; x++) {
                for (int y = 0; y <= k - right; y++) {
                    double chance = binomial(k, right, p) * binomial(right, x, a) * binomial(k - right, y, b);
                    total += chance * (x + y > 0 ? (double) x / (x + y) : (double) right / k);
                }
            }
        }
        return total;
    }

    public static double binomial(int n, int k, double p) {
        double c = 1;
        for (int i = 1; i <= k; i++) {
            c = c * (n - k + i) / i;
        }
        return c * Math.pow(p, k) * Math.pow(1 - p, n - k);
    }

    /** Token positions computed: the shared prompt once, then every sample's own tokens. */
    public static long positions(long promptTokens, long answerTokens, int k) {
        return promptTokens + k * KvCache.positionsWith(0, answerTokens);
    }
}
