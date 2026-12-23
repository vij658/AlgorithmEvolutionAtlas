// V1 · 2026-12-23 14:37 CST
package atlas;

public class BytesFromBits {
    /** Whole bytes taken by n numbers packed at b bits each: n*b/8, rounded up. */
    public static long bytesFromBits(long n, int b) {
        if (n < 0 || b <= 0) throw new IllegalArgumentException("need n >= 0 and b > 0");
        return Math.addExact(Math.multiplyExact(n, (long) b), 7) / 8;
    }
}
