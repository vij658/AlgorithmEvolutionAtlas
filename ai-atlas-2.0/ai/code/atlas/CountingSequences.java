// V1 · 2026-12-23 14:18 CST
package atlas;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

/** A-counting-sequences: b choices at each of d steps make b^d sequences; n yes-or-no variables make 2^n settings. */
public class CountingSequences {

    /** b^d, exactly, however large. */
    public static BigInteger countingSequences(int b, int d) {
        return BigInteger.valueOf(b).pow(d);
    }

    /** Every sequence of d choices from 0..b-1, built one step at a time. */
    public static List<int[]> enumerate(int b, int d) {
        List<int[]> out = new ArrayList<>();
        extend(new int[d], 0, b, out);
        return out;
    }

    private static void extend(int[] seq, int step, int b, List<int[]> out) {
        if (step == seq.length) {
            out.add(seq.clone());
            return;
        }
        for (int c = 0; c < b; c++) {
            seq[step] = c;
            extend(seq, step + 1, b, out);
        }
    }

    /** Seconds to try every one of count cases at a given number of tries a second. */
    public static double secondsToTryAll(BigInteger count, double triesPerSecond) {
        return count.doubleValue() / triesPerSecond;
    }
}
