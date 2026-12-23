// V1 · 2026-12-23 15:54 CST
package atlas;

/** Two systems on the same cases: only the cases that changed tell them apart. */
public class PairedComparisonEval {
    /** {gained, lost}: cases that only the new system passes, and only the old one. */
    public static int[] flips(boolean[] old, boolean[] fresh) {
        if (old.length != fresh.length) {
            throw new IllegalArgumentException("not the same cases");
        }
        int[] f = new int[2];
        for (int i = 0; i < old.length; i++) {
            if (old[i] != fresh[i]) {
                f[fresh[i] ? 0 : 1]++;
            }
        }
        return f;
    }

    /** New score minus old score. */
    public static double pairedComparisonEval(boolean[] old, boolean[] fresh) {
        int[] f = flips(old, fresh);
        return (double) (f[0] - f[1]) / old.length;
    }

    /** Standard error of that difference, from the per-case values -1, 0 and 1. */
    public static double error(boolean[] old, boolean[] fresh) {
        double[] d = new double[old.length];
        for (int i = 0; i < d.length; i++) {
            d[i] = (fresh[i] ? 1 : 0) - (old[i] ? 1 : 0);
        }
        return ScoreUncertainty.meanError(d);
    }

    /** Exact two-sided sign test: the chance of a split this uneven if each flip were a fair coin. */
    public static double signTest(int gained, int lost) {
        int m = gained + lost;
        double logTerm = -m * Math.log(2);
        double tail = 0;
        for (int i = 0; i <= Math.min(gained, lost); i++) {
            tail += Math.exp(logTerm);
            logTerm += Math.log((double) (m - i) / (i + 1));
        }
        return Math.min(1, 2 * tail);
    }
}
