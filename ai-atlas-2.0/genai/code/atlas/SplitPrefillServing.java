// V1 · 2026-12-23 15:34 CST
package atlas;

/** Read prompts on one set of machines, write answers on another, and ship the cache between. */
public class SplitPrefillServing {
    /** Gap seen by a request mid-answer when a prompt of n tokens is read in front of its step. */
    public static double sharedGap(double step, long n, long parameters, int bytesPerWeight,
            double rate, double bandwidth) {
        return step + PrefillAndDecode.passFloor(n, parameters, bytesPerWeight, rate, bandwidth);
    }

    /** Seconds to move the keys and values of n tokens over the link. */
    public static double transfer(long n, long bytesPerToken, double linkBytesPerSecond) {
        return n * bytesPerToken / linkBytesPerSecond;
    }

    /** First-token wait of a new request when split, with no queue: read the prompt, then ship it. */
    public static double splitPrefillServing(long n, long parameters, int bytesPerWeight, double rate,
            double bandwidth, long bytesPerToken, double link) {
        return PrefillAndDecode.passFloor(n, parameters, bytesPerWeight, rate, bandwidth)
                + transfer(n, bytesPerToken, link);
    }
}
