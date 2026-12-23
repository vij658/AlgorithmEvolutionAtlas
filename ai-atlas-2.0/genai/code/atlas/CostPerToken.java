// V1 · 2026-12-23 15:34 CST
package atlas;

/** The price of a second of machine divided by the tokens it really serves in that second. */
public class CostPerToken {
    /** busy is the share of time with a full batch of b; the rest is paid for and serves nothing. */
    public static double costPerToken(double pricePerSecond, int b, double f, double c, double busy) {
        double peak = ThroughputLatency.throughputLatency(b, f, c)[0];
        return UnitCost.unitCost(pricePerSecond, peak * busy);
    }
}
