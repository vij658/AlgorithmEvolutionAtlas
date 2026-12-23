// V1 · 2026-12-23 14:39 CST
package atlas;

public class SlowestPart {
    /** Best speed-up with p workers when a fraction s must run while the others wait. */
    public static double slowestPart(double s, long p) {
        if (!(s >= 0 && s <= 1) || p < 1) throw new IllegalArgumentException("need 0 <= s <= 1 and p >= 1");
        return 1 / (s + (1 - s) / p);
    }
}
