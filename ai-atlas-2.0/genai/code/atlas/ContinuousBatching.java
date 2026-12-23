// V1 · 2026-12-23 15:34 CST
package atlas;

import java.util.Arrays;

/** After every model step, finished requests leave and waiting ones take their slots. */
public class ContinuousBatching {
    /** Step at which each request writes its last token; b slots, first come first served. */
    public static long[] continuousBatching(int[] lengths, int b) {
        long[] finish = new long[lengths.length];
        long[] slotFree = new long[b];
        for (int i = 0; i < lengths.length; i++) {
            int first = 0;
            for (int s = 1; s < b; s++) {
                if (slotFree[s] < slotFree[first]) {
                    first = s;
                }
            }
            slotFree[first] += lengths[i];
            finish[i] = slotFree[first];
        }
        return finish;
    }

    /** Steps until the last request is done. */
    public static long steps(int[] lengths, int b) {
        return Arrays.stream(continuousBatching(lengths, b)).max().orElse(0);
    }

    /** Share of slot-steps that wrote a wanted token. */
    public static double usefulShare(int[] lengths, int b) {
        return (double) Arrays.stream(lengths).asLongStream().sum() / (steps(lengths, b) * b);
    }
}
