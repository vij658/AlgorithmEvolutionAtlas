// V1 · 2026-12-23 15:53 CST
import atlas.ResponseStreaming;
import atlas.TokenLatency;
import java.nio.charset.StandardCharsets;
import java.util.Random;

// Model: a text is built from characters of 1, 2, 3 and 4 UTF-8 bytes, so where each character ends is known
// before any byte is sent. Its bytes are cut into seeded tokens of 1 to 5 bytes. After each token the text that
// may be sent is the bytes up to the last character end so far; the model reads that from its own list of ends.
// 1. responseStreaming() sends exactly those bytes after every token, and the pieces join to the whole text.
// 2. wholeBytes() never holds back more than 3 bytes.
// 3. A broken variant that decodes each token alone shows a replacement mark on the page's split letter.
// 4. firstSight() equals the first wait streamed and TokenLatency.total() sent whole.
// 5. Page numbers: e-acute is C3 A9: nothing after C3, the letter after A9; 0.5 s against 10.5 s.
// Left out: the network; the "Breaks when" buffering on the way cannot be decided here.
public class BkResponseStreaming {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-response-streaming " + what);
            System.exit(1);
        }
        checks++;
    }

    static final int[] POINTS = {'a', 'Z', ' ', 0xe9, 0x3b1, 0x20ac, 0x4e2d, 0x1f600, 0x10348};

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int run = 0; run < 20000; run++) {
            StringBuilder text = new StringBuilder();
            int chars = 1 + r.nextInt(30);
            int[] ends = new int[chars];
            int at = 0;
            for (int i = 0; i < chars; i++) {
                int cp = POINTS[r.nextInt(POINTS.length)];
                text.appendCodePoint(cp);
                at += cp < 0x80 ? 1 : cp < 0x800 ? 2 : cp < 0x10000 ? 3 : 4;
                ends[i] = at;
            }
            byte[] bytes = text.toString().getBytes(StandardCharsets.UTF_8);
            check(bytes.length == at, "byte count");
            ResponseStreaming stream = new ResponseStreaming();
            StringBuilder seen = new StringBuilder();
            int fed = 0;
            while (fed < bytes.length) {
                int take = Math.min(bytes.length - fed, 1 + r.nextInt(5));
                byte[] token = java.util.Arrays.copyOfRange(bytes, fed, fed + take);
                fed += take;
                int whole = 0;
                for (int e : ends) {
                    if (e <= fed) {
                        whole = e;
                    }
                }
                seen.append(stream.responseStreaming(token));
                check(seen.toString().getBytes(StandardCharsets.UTF_8).length == whole, "sent up to the last end");
                check(fed - whole <= 3, "at most three held");
                check(ResponseStreaming.wholeBytes(java.util.Arrays.copyOf(bytes, fed)) == whole, "whole bytes");
            }
            check(seen.toString().equals(text.toString()), "pieces join");
        }
        ResponseStreaming page = new ResponseStreaming();
        String after1 = page.responseStreaming(new byte[] {(byte) 0xc3});
        String after2 = page.responseStreaming(new byte[] {(byte) 0xa9});
        check(after1.isEmpty() && after2.equals("\u00e9"), "page letter");
        String naive = new String(new byte[] {(byte) 0xc3}, StandardCharsets.UTF_8)
                + new String(new byte[] {(byte) 0xa9}, StandardCharsets.UTF_8);
        check(!naive.equals("\u00e9") && naive.indexOf('\ufffd') >= 0, "naive variant breaks the letter");
        for (int m = 1; m <= 600; m++) {
            double[] s = ResponseStreaming.firstSight(0.5, 0.02, m);
            check(s[0] == 0.5 && s[1] == TokenLatency.total(0.5, 0.02, m), "first sight");
        }
        double whole = ResponseStreaming.firstSight(0.5, 0.02, 501)[1];
        // 0.5 + 500 * 0.02: one product and one sum, each within half an ulp of 10.5; 4 ulp allowed.
        check(Math.abs(whole - 10.5) <= 4 * Math.ulp(10.5), "page 10.5");
        System.out.println("OK B-response-streaming checks=" + checks);
        if (args.length > 0) {
            System.out.println(whole + " [" + after1 + "] [" + after2 + "]");
        }
    }
}
