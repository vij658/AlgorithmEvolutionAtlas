// V1 · 2026-12-23 14:48 CST
package atlas;

import java.nio.charset.StandardCharsets;
import java.util.List;

/** One id per byte of the UTF-8 form of the text: 256 ids cover every string of whole characters. */
public class ByteTokens {
    /** Entry b is the one-char string with value b, so that a byte is a token of the code. */
    private static final String[] BYTES = new String[256];

    static {
        for (int b = 0; b < 256; b++) {
            BYTES[b] = String.valueOf((char) b);
        }
    }

    public static List<Integer> byteTokens(String text) {
        byte[] raw = text.getBytes(StandardCharsets.UTF_8);
        return TokensAreACode.encode(BYTES, new String(raw, StandardCharsets.ISO_8859_1));
    }

    public static String decode(List<Integer> ids) {
        byte[] raw = TokensAreACode.decode(BYTES, ids).getBytes(StandardCharsets.ISO_8859_1);
        return new String(raw, StandardCharsets.UTF_8);
    }
}
