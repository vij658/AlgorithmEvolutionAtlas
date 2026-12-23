// V1 · 2026-12-23 14:59 CST
import atlas.TokenEmbedding;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

// Model: a one-hot matrix (n by V) times the table (V by d), over ids from a second encoder.
// The products are by 0 and 1 and the sums have one nonzero term, so equality of doubles is exact.
// 1. Seeded tables and texts: the same rows, shape n by d, and writing to the result leaves the table alone.
// 2. The page numbers: V = 261, 783 numbers, lower has ids [257, 101, 114] and gives 3 rows of 3.
// 3. A table without a row for an id is refused; a table for other merges gives other rows.
public class BkTokenEmbedding {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-token-embedding " + what);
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

    static double[][] oneHotTimes(List<Integer> ids, double[][] table, int d) {
        double[][] out = new double[ids.size()][d];
        for (int i = 0; i < ids.size(); i++) {
            for (int v = 0; v < table.length; v++) {
                double hot = ids.get(i) == v ? 1.0 : 0.0;
                for (int j = 0; j < d; j++) {
                    out[i][j] += hot * table[v][j];
                }
            }
        }
        return out;
    }

    static double[][] table(Random r, int v, int d) {
        double[][] t = new double[v][d];
        for (double[] row : t) {
            for (int j = 0; j < d; j++) {
                row[j] = r.nextDouble() - 0.5;
            }
        }
        return t;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int trial = 0; trial < 500; trial++) {
            List<int[]> merges = page().subList(0, r.nextInt(5));
            int d = 1 + r.nextInt(6);
            double[][] e = table(r, 256 + merges.size() + 1, d);
            String text = word(r, "low er\u00e9", 20);
            List<Integer> want = ids(encode(merges, text));
            double[][] got = TokenEmbedding.tokenEmbedding(e, merges, text);
            check(Arrays.deepEquals(got, oneHotTimes(want, e, d)), "rows of " + text);
            check(got.length == want.size(), "n rows");
            for (int i = 0; i < got.length; i++) {
                double before = e[want.get(i)][0];
                got[i][0] += 1.0;
                check(e[want.get(i)][0] == before, "the result is a copy");
            }
        }
        double[][] e = table(r, 261, 3);
        check(256 + 4 + 1 == e.length && e.length * e[0].length == 783, "261 by 3 is 783");
        check(ids(encode(page(), "lower")).equals(Arrays.asList(257, 101, 114)), "ids of lower");
        double[][] x = TokenEmbedding.tokenEmbedding(e, page(), "lower");
        check(x.length == 3 && x[0].length == 3, "3 by 3");
        check(!Arrays.deepEquals(x, TokenEmbedding.tokenEmbedding(e, page().subList(0, 0), "lower")), "other merges");
        boolean refused = false;
        try {
            TokenEmbedding.tokenEmbedding(table(r, 257, 3), page(), "low");
        } catch (ArrayIndexOutOfBoundsException no) {
            refused = true;
        }
        check(refused, "id 257 has no row in a table of 257 rows");
        System.out.println("OK B-token-embedding checks=" + checks);
        if (args.length > 0) {
            System.out.println("table numbers " + e.length * e[0].length + " rows of lower " + x.length);
        }
    }
}
