// V1 · 2026-12-23 14:59 CST
import atlas.SpecialTokens;
import atlas.SubwordEncoding;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

// Model: a second encoder (lowest-numbered merge present) and splitting a row at the end id.
// 1. Seeded documents, many holding the typed text <end>: row = encode(doc), end, ...; end = 256 + K.
// 2. No text id reaches the end id; splitting at it and decoding gives back exactly the documents.
// 3. The page numbers: end 260, [257, 260, 257, 101, 114, 260], typed <end> stays five byte ids.
// 4. An encoder that reads the typed name as the mark finds a false boundary.
public class BkSpecialTokens {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-special-tokens " + what);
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

    static List<String> split(List<int[]> merges, List<Integer> row, int end) {
        List<String> docs = new ArrayList<>();
        List<Integer> part = new ArrayList<>();
        for (int id : row) {
            if (id == end) {
                docs.add(SubwordEncoding.decode(merges, part));
                part.clear();
            } else {
                part.add(id);
            }
        }
        check(part.isEmpty(), "the row ends with a mark");
        return docs;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        String[] bits = {"a", "low", " ", "<", "end", ">", "<end>", "\u00e9"};
        for (int trial = 0; trial < 4000; trial++) {
            List<int[]> merges = new ArrayList<>(page().subList(0, r.nextInt(5)));
            List<String> docs = new ArrayList<>();
            for (int d = r.nextInt(5); d > 0; d--) {
                StringBuilder s = new StringBuilder();
                for (int i = r.nextInt(8); i > 0; i--) {
                    s.append(bits[r.nextInt(bits.length)]);
                }
                docs.add(s.toString());
            }
            int end = 256 + merges.size();
            check(SpecialTokens.end(merges) == end, "end id");
            List<Integer> want = new ArrayList<>();
            for (String doc : docs) {
                List<Integer> text = ids(encode(merges, doc));
                for (int id : text) {
                    check(id < end, "text id reaches the mark in " + doc);
                }
                want.addAll(text);
                want.add(end);
            }
            List<Integer> got = SpecialTokens.specialTokens(merges, docs);
            check(got.equals(want), "row of " + docs);
            check(split(merges, got, end).equals(docs), "documents of " + docs);
        }
        List<int[]> m = page();
        check(SpecialTokens.end(m) == 260, "260");
        check(SpecialTokens.specialTokens(m, Arrays.asList("low", "lower"))
                .equals(Arrays.asList(257, 260, 257, 101, 114, 260)), "page row");
        check(SubwordEncoding.subwordEncoding(m, "<end>").equals(Arrays.asList(60, 101, 110, 100, 62)), "typed mark");
        String typed = "a<end>b";
        List<Integer> broken = new ArrayList<>();
        for (String part : typed.split("<end>", -1)) {
            broken.addAll(SubwordEncoding.subwordEncoding(m, part));
            broken.add(260);
        }
        check(split(m, broken, 260).size() == 2, "the name-matching encoder should fake a boundary");
        check(split(m, SpecialTokens.specialTokens(m, Arrays.asList(typed)), 260).size() == 1, "one document");
        System.out.println("OK B-special-tokens checks=" + checks);
        if (args.length > 0) {
            System.out.println("broken row " + broken + " typedMarkFails(empty) " + SpecialTokens.typedMarkFails(""));
        }
    }
}
