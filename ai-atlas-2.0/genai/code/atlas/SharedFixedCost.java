// V1 · 2026-12-23 14:38 CST
package atlas;

public class SharedFixedCost {
    /** What each of b requests pays when one pass costs f once plus c per request. */
    public static double sharedFixedCost(double f, double c, long b) {
        if (f < 0 || c < 0 || b < 1) throw new IllegalArgumentException("need f, c >= 0 and b >= 1");
        return f / b + c;
    }
}
