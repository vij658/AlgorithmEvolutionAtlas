// V1 · 2026-12-23 15:34 CST
package atlas;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/** Send each piece of text as soon as it is whole: a token may end in the middle of a character. */
public class ResponseStreaming {
    private final ByteArrayOutputStream held = new ByteArrayOutputStream();

    /** Bytes of one new token in; the text that can be sent now out, possibly empty. */
    public String responseStreaming(byte[] token) {
        held.write(token, 0, token.length);
        byte[] all = held.toByteArray();
        int whole = wholeBytes(all);
        held.reset();
        held.write(all, whole, all.length - whole);
        return new String(all, 0, whole, StandardCharsets.UTF_8);
    }

    /** Length of the leading part of valid UTF-8 that ends on a character boundary. */
    public static int wholeBytes(byte[] b) {
        for (int i = b.length - 1; i >= 0 && i >= b.length - 4; i--) {
            int x = b[i] & 0xff;
            if (x < 0x80) {
                return b.length;
            }
            if (x >= 0xc0) {
                int need = x >= 0xf0 ? 4 : x >= 0xe0 ? 3 : 2;
                return b.length - i >= need ? b.length : i;
            }
        }
        return b.length;
    }

    /** Seconds until the user first sees something: {streamed, sent whole}. */
    public static double[] firstSight(double firstWait, double perToken, int m) {
        return new double[] {firstWait, TokenLatency.total(firstWait, perToken, m)};
    }
}
