// V1 · 2026-12-23 14:37 CST
package atlas;

public class TrafficFloor {
    /** Least seconds for a step of w operations that must read q bytes. */
    public static double trafficFloor(double w, double q, double arithmeticRate, double bandwidth) {
        if (w < 0 || q < 0 || arithmeticRate <= 0 || bandwidth <= 0) throw new IllegalArgumentException("bad input");
        return Math.max(w / arithmeticRate, q / bandwidth);
    }

    /** Which floor is higher: "memory", "arithmetic" or "both". */
    public static String limit(double w, double q, double arithmeticRate, double bandwidth) {
        int c = Double.compare(q / bandwidth, w / arithmeticRate);
        return c > 0 ? "memory" : c < 0 ? "arithmetic" : "both";
    }
}
