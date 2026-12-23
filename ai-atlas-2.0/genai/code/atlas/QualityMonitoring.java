// V1 · 2026-12-23 16:05 CST
package atlas;

/** Score a fixed sample of live requests and raise an alarm when the window is clearly too low. */
public class QualityMonitoring {
    /** The same id is always in or always out, about one in oneIn. */
    public static boolean sampled(String id, int oneIn) {
        return Math.floorMod(id.hashCode(), oneIn) == 0;
    }

    /** Alarm when even the high end of the interval is below the floor. */
    public static boolean qualityMonitoring(boolean[] window, double floor, double z) {
        return ScoreUncertainty.scoreUncertainty(window, z)[1] < floor;
    }

    /** Exact chance that a window of n alarms when each case passes with chance p, 0 < p < 1. */
    public static double alarmChance(int n, double p, double floor, double z) {
        double chance = Math.pow(1 - p, n);
        double sum = 0;
        boolean[] window = new boolean[n];
        for (int k = 0; k <= n; k++) {
            if (qualityMonitoring(window, floor, z)) {
                sum += chance;
            }
            if (k < n) {
                window[k] = true;
                chance *= (double) (n - k) / (k + 1) * p / (1 - p);
            }
        }
        return sum;
    }
}
