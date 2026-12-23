// V1 · 2026-12-23 15:34 CST
import atlas.Chunking;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// Model: every start k (s - o) listed directly, stopping at the first piece that reaches the end.
// Exhaustive over n 0..60, 1 <= s <= 12, 0 <= o < s.
// 1. Same pieces. 2. For n > s: ceil((n - o)/(s - o)) pieces holding n + (pieces - 1) o tokens.
// 3. Every run of at most o + 1 tokens lies whole in a piece. 4. If n > s, some run of o + 2 lies in none.
// 5. Bad sizes refused. 6. Page: 7 pieces, starts 0 to 900, 1300 tokens.
public class BkChunking {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-chunking " + what);
            System.exit(1);
        }
        checks++;
    }

    static List<Integer> ids(int n) {
        List<Integer> out = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            out.add(i);
        }
        return out;
    }

    static boolean whole(List<List<Integer>> pieces, int p, int len) {
        for (List<Integer> piece : pieces) {
            if (piece.get(0) <= p && piece.get(piece.size() - 1) >= p + len - 1) {
                return true;
            }
        }
        return false;
    }

    public static void main(String[] args) {
        for (int n = 0; n <= 60; n++) {
            for (int s = 1; s <= 12; s++) {
                for (int o = 0; o < s; o++) {
                    List<List<Integer>> got = Chunking.cut(ids(n), s, o), want = new ArrayList<>();
                    boolean end = n == 0;
                    for (int k = 0; !end; k++) {
                        List<Integer> piece = new ArrayList<>();
                        for (int i = k * (s - o); i < k * (s - o) + s && i < n; i++) {
                            piece.add(i);
                        }
                        want.add(piece);
                        end = k * (s - o) + s >= n;
                    }
                    check(got.equals(want), "model n=" + n + " s=" + s + " o=" + o);
                    if (n > s) {
                        int count = (n - o + s - o - 1) / (s - o), held = 0;
                        for (List<Integer> piece : got) {
                            held += piece.size();
                        }
                        check(got.size() == count, "piece count");
                        check(held == n + (count - 1) * o, "tokens held");
                        boolean split = false;
                        for (int p = 0; p + o + 2 <= n; p++) {
                            split |= !whole(got, p, o + 2);
                        }
                        check(split, "a longer run is split in every piece");
                    }
                    for (int len = 1; len <= o + 1; len++) {
                        for (int p = 0; p + len <= n; p++) {
                            check(whole(got, p, len), "short run whole");
                        }
                    }
                }
            }
        }
        Random r = new Random(12345L);
        List<int[]> none = new ArrayList<>();
        for (int t = 0; t < 100; t++) {
            StringBuilder text = new StringBuilder();
            for (int i = r.nextInt(30); i > 0; i--) {
                text.append((char) ('a' + r.nextInt(26)));
            }
            List<Integer> bytes = new ArrayList<>();
            for (char c : text.toString().toCharArray()) {
                bytes.add((int) c);
            }
            check(Chunking.chunking(none, text.toString(), 5, 2, 8).equals(Chunking.cut(bytes, 5, 2)), "whole text");
        }
        int[][] bad = {{5, 5, 9}, {5, -1, 9}, {10, 0, 9}};
        for (int[] b : bad) {
            boolean refused = false;
            try {
                Chunking.chunking(none, "abc", b[0], b[1], b[2]);
            } catch (IllegalArgumentException no) {
                refused = true;
            }
            check(refused, "bad sizes");
        }
        List<List<Integer>> page = Chunking.cut(ids(1000), 200, 50);
        check(page.size() == 7, "page pieces");
        int held = 0;
        for (int k = 0; k < page.size(); k++) {
            check(page.get(k).get(0) == 150 * k, "page starts");
            held += page.get(k).size();
        }
        check(held == 1300, "page tokens");
        System.out.println("OK B-chunking checks=" + checks);
        if (args.length > 0) {
            System.out.println(page.size() + " pieces, " + held + " tokens");
        }
    }
}
