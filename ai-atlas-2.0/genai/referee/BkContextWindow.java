// V1 · 2026-12-23 14:59 CST
import atlas.ContextWindow;
import java.util.Collections;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

// Model: reverse the row from a second encoder, keep the first W, reverse again.
// 1. Seeded texts and every width from 0 past the length: the same window, min(n, W) ids; a negative width is refused.
// 2. The page numbers: 8 ids, W = 4 gives [114, 259, 115, 116], 4 ids dropped.
// 3. A window that keeps the oldest ids differs.
public class BkContextWindow {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-context-window " + what);
            System.exit(1);
        }
        checks++;
    }

    /** Second encoder: ids as chars; always merge the lowest-numbered merge present. */
    static String encode(List<int[]> merges, String text) {
        StringBuilder row = new StringBuilder();
        for (byte b : text.getBytes(StandardCharsets.UTF_8)) {
            row.append((char) (b & 255));
        }
        String s = row.toString();
        while (true) {
            int k = 0;
            while (k < merges.size() && s.indexOf(pair(merges.get(k))) < 0) {
                k++;
            }
            if (k == merges.size()) {
                return s;
            }
            s = s.replace(pair(merges.get(k)), String.valueOf((char) (256 + k)));
        }
    }

    static String pair(int[] p) {
        return "" + (char) p[0] + (char) p[1];
    }

    static List<Integer> ids(String s) {
        List<Integer> out = new ArrayList<>();
        for (int i = 0; i < s.length(); i++) {
            out.add((int) s.charAt(i));
        }
        return out;
    }

    static List<int[]> page() {
        return Arrays.asList(new int[] {108, 111}, new int[] {256, 119}, new int[] {32, 257}, new int[] {258, 101});
    }

    static String word(Random r, String alphabet, int max) {
        StringBuilder s = new StringBuilder();
        for (int i = r.nextInt(max + 1); i > 0; i--) {
            s.append(alphabet.charAt(r.nextInt(alphabet.length())));
        }
        return s.toString();
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int trial = 0; trial < 1000; trial++) {
            List<int[]> merges = page().subList(0, r.nextInt(5));
            String text = word(r, "low er\u00e9", 30);
            List<Integer> all = ids(encode(merges, text));
            for (int w = 0; w <= all.size() + 2; w++) {
                List<Integer> back = new ArrayList<>(all);
                Collections.reverse(back);
                List<Integer> want = new ArrayList<>(back.subList(0, Math.min(w, back.size())));
                Collections.reverse(want);
                List<Integer> got = ContextWindow.contextWindow(merges, text, w);
                check(got.equals(want), "window " + w + " of " + text);
                check(got.size() == Math.min(all.size(), w), "length " + w + " of " + text);
            }
        }
        String line = "low low low lower lowest";
        List<Integer> all = ids(encode(page(), line));
        List<Integer> got = ContextWindow.contextWindow(page(), line, 4);
        check(all.size() == 8, "8 ids");
        check(got.equals(Arrays.asList(114, 259, 115, 116)), "page window " + got);
        check(all.size() - got.size() == 4, "4 dropped");
        check(!got.equals(all.subList(0, 4)), "keeping the oldest should differ");
        boolean refused = false;
        try {
            ContextWindow.contextWindow(page(), line, -1);
        } catch (IllegalArgumentException no) {
            refused = true;
        }
        check(refused, "negative width");
        System.out.println("OK B-context-window checks=" + checks);
        if (args.length > 0) {
            System.out.println("row " + all + " window " + got);
        }
    }
}
