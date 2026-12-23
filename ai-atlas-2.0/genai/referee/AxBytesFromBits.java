// V1 · 2026-12-23 14:37 CST
/* Model: a real byte array into which n numbers of b bits are packed bit by bit, then read back.
 * 1 the bytes touched equal the formula; 2 every number reads back; 3 halving an even width halves the
 * bytes, to within the one-byte round-up; 4 a broken variant (a whole number of bytes per number) is rejected;
 * 5 the worked numbers of the page. */
import atlas.BytesFromBits;
import java.util.Random;

public class AxBytesFromBits {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) { System.out.println("FAIL A-bytes-from-bits " + what); System.exit(1); }
        checks++;
    }

    public static void main(String[] args) {
        Random rnd = new Random(12345L);
        boolean brokenCaught = false;
        for (int b = 1; b <= 32; b++) {
            for (int n = 0; n <= 70; n++) {
                long[] v = new long[n];
                byte[] mem = new byte[n * 4 + 1];
                int top = 0;
                for (int i = 0; i < n; i++) {
                    v[i] = rnd.nextLong() & ((1L << b) - 1);
                    for (int k = 0; k < b; k++) {
                        int bit = i * b + k;
                        mem[bit / 8] |= (byte) (((v[i] >>> k) & 1) << (bit % 8));
                        top = Math.max(top, bit / 8 + 1);
                    }
                }
                check(BytesFromBits.bytesFromBits(n, b) == top, "size n=" + n + " b=" + b);
                for (int i = 0; i < n; i++) {
                    long got = 0;
                    for (int k = 0; k < b; k++) {
                        int bit = i * b + k;
                        got |= (long) ((mem[bit / 8] >> (bit % 8)) & 1) << k;
                    }
                    check(got == v[i], "read back n=" + n + " b=" + b);
                }
                if (b % 2 == 0) {
                    long full = BytesFromBits.bytesFromBits(n, b);
                    long half = BytesFromBits.bytesFromBits(n, b / 2);
                    check(2 * half - full == 0 || 2 * half - full == 1, "halving n=" + n + " b=" + b);
                    if (((long) n * b) % 16 == 0) check(2 * half == full, "exact halving n=" + n + " b=" + b);
                }
                long broken = (long) n * ((b + 7) / 8);
                if (broken != top) brokenCaught = true;
            }
        }
        check(brokenCaught, "the unpacked variant was not told apart");
        check(BytesFromBits.bytesFromBits(1000, 32) == 4000, "page 32");
        check(BytesFromBits.bytesFromBits(1000, 16) == 2000, "page 16");
        check(BytesFromBits.bytesFromBits(1000, 4) == 500, "page 4");
        check(BytesFromBits.bytesFromBits(3, 4) == 2, "page round-up");
        System.out.println("OK A-bytes-from-bits checks=" + checks);
    }
}
