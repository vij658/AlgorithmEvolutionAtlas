// V1 · 2026-12-23 14:39 CST
package atlas;

import java.math.BigInteger;

/** Arithmetic coding: a predictor's probability for a text becomes a bit string of about -log2 p bits. */
public class PredictionIsCompression {
    /** weight[prev][s] is the predictor's weight for s after prev; prev is 0 at the start, else symbol + 1. */
    public static String predictionIsCompression(long[][] weight, int[] text) {
        BigInteger[] span = span(weight, text);
        BigInteger low = span[0], width = span[1], den = span[2];
        for (int bits = 0; ; bits++) {
            BigInteger two = BigInteger.ONE.shiftLeft(bits);
            BigInteger m = low.multiply(two).add(den).subtract(BigInteger.ONE).divide(den);
            if (m.add(BigInteger.ONE).multiply(den).compareTo(low.add(width).multiply(two)) <= 0) {
                String code = m.toString(2);
                return bits == 0 ? "" : "0".repeat(bits - code.length()) + code;
            }
        }
    }

    /** {low, width, den}: the text owns [low/den, (low+width)/den), and width/den is its probability. */
    public static BigInteger[] span(long[][] weight, int[] text) {
        BigInteger low = BigInteger.ZERO, width = BigInteger.ONE, den = BigInteger.ONE;
        int row = 0;
        for (int s : text) {
            long below = 0, total = 0;
            for (int i = 0; i < weight[row].length; i++) {
                below += i < s ? weight[row][i] : 0;
                total += weight[row][i];
            }
            if (weight[row][s] == 0) {
                throw new IllegalArgumentException("probability 0 has no code");
            }
            low = low.multiply(BigInteger.valueOf(total)).add(width.multiply(BigInteger.valueOf(below)));
            width = width.multiply(BigInteger.valueOf(weight[row][s]));
            den = den.multiply(BigInteger.valueOf(total));
            row = s + 1;
        }
        return new BigInteger[] {low, width, den};
    }

    /** Reads length symbols back: at each step, the symbol whose interval holds the number in the code. */
    public static int[] decode(long[][] weight, String code, int length) {
        BigInteger value = code.isEmpty() ? BigInteger.ZERO : new BigInteger(code, 2);
        BigInteger two = BigInteger.ONE.shiftLeft(code.length());
        int[] text = new int[length];
        for (int i = 0; i < length; i++) {
            int[] head = java.util.Arrays.copyOf(text, i + 1);
            int row = i == 0 ? 0 : text[i - 1] + 1;
            for (int s = 0; s < weight[row].length; s++) {
                if (weight[row][s] == 0) {
                    continue;
                }
                head[i] = s;
                BigInteger[] span = span(weight, head);
                text[i] = s;
                if (value.multiply(span[2]).compareTo(span[0].add(span[1]).multiply(two)) < 0) {
                    break;
                }
            }
        }
        return text;
    }
}
