// V1 · 2026-12-23 14:39 CST
package atlas;

public class UnitCost {
    /** Cost of one unit: cost per second over units finished per second, idle time included. */
    public static double unitCost(double costPerSecond, double unitsPerSecond) {
        if (costPerSecond < 0 || !(unitsPerSecond > 0)) throw new IllegalArgumentException("need c >= 0 and r > 0");
        return costPerSecond / unitsPerSecond;
    }
}
