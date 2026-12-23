// V1 · 2026-12-23 15:34 CST
package atlas;

/** A step costs f seconds once and c seconds for each request in the batch. */
public class ThroughputLatency {
    /** Returns {tokens a second, seconds between one request's tokens} at batch size b. */
    public static double[] throughputLatency(int b, double f, double c) {
        double step = f + c * b;
        return new double[] {b / step, step};
    }

    /** Batch that carries rate requests a second of m tokens each; infinite when none can. */
    public static double batchFor(double rate, int m, double f, double c) {
        double demand = rate * m;
        return demand * c < 1 ? demand * f / (1 - demand * c) : Double.POSITIVE_INFINITY;
    }

    /** Requests in flight at batch b if each request stays for m steps. */
    public static double inFlight(double rate, int m, double b, double f, double c) {
        double stay = TokenLatency.total(f + c * b, f + c * b, m);
        return LittlesLaw.littlesLaw(rate, stay);
    }

    /** Largest batch whose time per token stays within limit, or 0 if even one request misses it. */
    public static int largestBatch(double limit, double f, double c) {
        int b = 0;
        while (b < 1_000_000 && f + c * (b + 1) <= limit) {
            b++;
        }
        return b;
    }
}
