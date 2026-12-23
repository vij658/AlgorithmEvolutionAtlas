// V1 · 2026-12-23 14:58 CST
import atlas.ByteTokens;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

// Model: UTF-8 written by hand with shifts and masks from each code point.
// 1. Every Unicode scalar value: the ids are the model bytes, 1 to 4 of them, and decoding gives it back.
// 2. All 256 ids occur or are invalid on their own; half a surrogate pair is lost; bad bytes are replaced.
// 3. The page numbers: hello with an accent gives six ids, a euro sign 3, an emoji 4.
public class BkByteTokens {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-byte-tokens " + what);
            System.exit(1);
        }
        checks++;
    }

    static int write(int c, List<Integer> out) {
        if (c < 0x80) {
            out.add(c);
            return 1;
        }
        int n = c < 0x800 ? 2 : c < 0x10000 ? 3 : 4;
        out.add(((0xF00 >> n) & 0xFF) | (c >> (6 * (n - 1))));
        for (int k = n - 2; k >= 0; k--) {
            out.add(0x80 | ((c >> (6 * k)) & 0x3F));
        }
        return n;
    }

    public static void main(String[] args) {
        StringBuilder text = new StringBuilder();
        List<Integer> want = new ArrayList<>();
        Set<Integer> used = new HashSet<>();
        int[] lengths = new int[5];
        for (int c = 0; c <= 0x10FFFF; c++) {
            if (c < 0xD800 || c > 0xDFFF) {
                text.appendCodePoint(c);
                lengths[write(c, want)]++;
            }
            if (want.size() >= 4000 || c == 0x10FFFF) {
                List<Integer> got = ByteTokens.byteTokens(text.toString());
                check(got.equals(want), "bytes near " + c);
                check(ByteTokens.decode(got).equals(text.toString()), "round trip near " + c);
                used.addAll(got);
                text.setLength(0);
                want.clear();
            }
        }
        check(lengths[1] == 128 && lengths[2] == 1920 && lengths[3] == 61440 && lengths[4] == 1048576, "lengths");
        for (int b = 0; b < 256; b++) {
            boolean never = b == 0xC0 || b == 0xC1 || b >= 0xF5;
            check(used.contains(b) != never, "byte " + b);
            String alone = ByteTokens.decode(Collections.singletonList(b));
            check(b < 128 ? alone.equals(String.valueOf((char) b)) : alone.equals("\uFFFD"), "lone byte " + b);
        }
        String half = "\uD83D";
        check(!ByteTokens.decode(ByteTokens.byteTokens(half)).equals(half), "half a pair is lost");
        check(ByteTokens.byteTokens("h\u00e9llo").equals(Arrays.asList(104, 195, 169, 108, 108, 111)), "accent");
        check(ByteTokens.byteTokens("\u20AC").size() == 3, "euro");
        check(ByteTokens.byteTokens("\uD83D\uDE00").size() == 4, "emoji");
        System.out.println("OK B-byte-tokens checks=" + checks);
        if (args.length > 0) {
            System.out.println("code points by length " + Arrays.toString(lengths) + " byte values " + used.size());
        }
    }
}
