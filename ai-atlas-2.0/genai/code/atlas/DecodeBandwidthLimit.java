// V1 · 2026-12-23 15:26 CST
package atlas;

/** One decoding step reads every weight once, however few sequences share the read. */
public class DecodeBandwidthLimit {
    /** Least seconds for one step that writes one token for each of batch sequences. */
    public static double stepSeconds(long batch, long parameters, int bytesPerWeight, double rate, double bandwidth) {
        return PrefillAndDecode.passFloor(batch, parameters, bytesPerWeight, rate, bandwidth);
    }

    /** Most tokens a second over the whole batch. */
    public static double decodeBandwidthLimit(long batch, long parameters, int bytesPerWeight, double rate,
            double bandwidth) {
        return batch / stepSeconds(batch, parameters, bytesPerWeight, rate, bandwidth);
    }

    /** "memory" below the balance batch, "arithmetic" above it. */
    public static String limit(long batch, long parameters, int bytesPerWeight, double rate, double bandwidth) {
        return TrafficFloor.limit(2.0 * parameters * batch, (double) parameters * bytesPerWeight, rate, bandwidth);
    }
}
