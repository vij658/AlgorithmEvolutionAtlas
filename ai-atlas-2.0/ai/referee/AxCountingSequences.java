// V1 · 2026-12-23 14:18 CST
import atlas.CountingSequences;

import java.math.BigInteger;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/*
 * Referee for A-counting-sequences (exhaustive). Two models: the formula b^d (BigInteger.pow) and an explicit
 * enumeration that builds every sequence. All counts are exact integers.
 * Checked:
 *  1. For b = 1..5 and d = 0..7: the enumeration has b^d sequences, all distinct, all of length d with
 *     entries in 0..b-1.
 *  2. For n = 0..16 yes-or-no variables: counting the bit masks 0..2^n - 1 and a separate recursion that sets
 *     one variable at a time both give 2^n.
 *  3. The step rule: count(b, d + 1) = b * count(b, d) for b = 1..9 and d = 0..30.
 *  4. Broken variant: the additive guess b * d differs from b^d (the check can fail).
 */
public class AxCountingSequences {
    static int checks = 0;

    static void ok(boolean cond, String what) {
        checks++;
        if (!cond) {
            System.out.println("FAIL A-counting-sequences " + what);
            System.exit(1);
        }
    }

    static long settings(int n) {
        return n == 0 ? 1 : settings(n - 1) + settings(n - 1);
    }

    public static void main(String[] args) {
        boolean show = args.length > 0 && args[0].equals("show");
        int wrongAdditive = 0;
        for (int b = 1; b <= 5; b++) {
            for (int d = 0; d <= 7; d++) {
                List<int[]> all = CountingSequences.enumerate(b, d);
                Set<String> seen = new HashSet<>();
                boolean shapeOk = true;
                for (int[] s : all) {
                    shapeOk &= s.length == d;
                    for (int x : s) shapeOk &= x >= 0 && x < b;
                    seen.add(java.util.Arrays.toString(s));
                }
                BigInteger f = CountingSequences.countingSequences(b, d);
                ok(BigInteger.valueOf(all.size()).equals(f), "b=" + b + " d=" + d + ": enumerated " + all.size() + ", formula " + f);
                ok(seen.size() == all.size(), "repeated sequences at b=" + b + " d=" + d);
                ok(shapeOk, "a malformed sequence at b=" + b + " d=" + d);
                if (!BigInteger.valueOf((long) b * d).equals(f)) wrongAdditive++;
            }
        }
        ok(wrongAdditive > 0, "b * d never differed from b^d, so the check could not fail");
        for (int n = 0; n <= 16; n++) {
            long masks = 0;
            for (long m = 0; m < (1L << n); m++) masks++;
            ok(masks == settings(n) && BigInteger.valueOf(masks).equals(CountingSequences.countingSequences(2, n)), "2^" + n);
        }
        for (int b = 1; b <= 9; b++) {
            for (int d = 0; d <= 30; d++) {
                ok(CountingSequences.countingSequences(b, d + 1).equals(CountingSequences.countingSequences(b, d).multiply(BigInteger.valueOf(b))), "step rule");
            }
        }
        System.out.println("OK A-counting-sequences checks=" + checks);
        if (show) {
            double perSec = 1e9, year = 365.25 * 24 * 3600;
            for (int[] bd : new int[][] { { 2, 20 }, { 2, 40 }, { 2, 64 }, { 10, 20 }, { 4, 30 } }) {
                BigInteger c = CountingSequences.countingSequences(bd[0], bd[1]);
                double s = CountingSequences.secondsToTryAll(c, perSec);
                System.out.println(bd[0] + "^" + bd[1] + " = " + c + "  seconds at 1e9 a second = " + s + "  years = " + s / year);
            }
            System.out.println("b*d differs from b^d in " + wrongAdditive + " of 40 cases");
        }
    }
}
