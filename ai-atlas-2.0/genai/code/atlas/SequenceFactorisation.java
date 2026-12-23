// V1 · 2026-12-23 14:38 CST
package atlas;

import java.math.BigInteger;

/** The probability of a sequence as a product of next-item probabilities, in exact fractions. */
public class SequenceFactorisation {
    /** weight[s] is the weight of the sequence whose base-k digits (first item first) are s; x has n items. */
    public static BigInteger[] sequenceFactorisation(long[] weight, int k, int[] x) {
        BigInteger num = BigInteger.ONE, den = BigInteger.ONE;
        for (int i = 1; i <= x.length; i++) {
            long before = mass(weight, k, x, i - 1);
            if (before == 0) {
                return new BigInteger[] {BigInteger.ZERO, BigInteger.ONE};
            }
            num = num.multiply(BigInteger.valueOf(mass(weight, k, x, i)));
            den = den.multiply(BigInteger.valueOf(before));
        }
        BigInteger g = num.gcd(den);
        return new BigInteger[] {num.divide(g), den.divide(g)};
    }

    /** Total weight of the sequences that start with the first len items of x. */
    public static long mass(long[] weight, int k, int[] x, int len) {
        int block = weight.length;
        int from = 0;
        for (int i = 0; i < len; i++) {
            block /= k;
            from += x[i] * block;
        }
        long sum = 0;
        for (int s = from; s < from + block; s++) {
            sum += weight[s];
        }
        return sum;
    }
}
