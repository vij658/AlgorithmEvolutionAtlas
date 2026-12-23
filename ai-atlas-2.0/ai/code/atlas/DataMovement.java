// V1 · 2026-12-23 14:14 CST
package atlas;

/** A-data-movement: time is at least the work over the arithmetic rate and at least the bytes over the bandwidth. */
public class DataMovement {

    /** The floor in ticks: work W at F operations a tick, Q bytes at B bytes a tick. */
    public static long dataMovement(long work, long bytes, long rate, long bandwidth) {
        return Math.max(ceilDiv(work, rate), ceilDiv(bytes, bandwidth));
    }

    /** Operations per byte moved: the arithmetic intensity of a computation. */
    public static double intensity(long work, long bytes) {
        return (double) work / bytes;
    }

    /** The intensity at which a machine stops waiting for memory: rate over bandwidth. */
    public static double ridge(long rate, long bandwidth) {
        return (double) rate / bandwidth;
    }

    /** true when memory, not arithmetic, sets the floor. */
    public static boolean memoryBound(long work, long bytes, long rate, long bandwidth) {
        return ceilDiv(bytes, bandwidth) > ceilDiv(work, rate);
    }

    static long ceilDiv(long a, long b) {
        return (a + b - 1) / b;
    }
}
