// V1 · 2026-12-23 14:59 CST
import atlas.BytePairMerges;
import atlas.SubwordEncoding;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

// Model: a second encoder that merges the lowest-numbered merge present, on a String of ids;
// decoding through a table of byte strings built from the first merge upwards.
// 1. Seeded merge lists and texts: the same ids; the table and the class decode them to the text.
// 2. The page numbers: 10 bytes, five ids, 8 ids when the merges are replayed backwards.
// 3. True behaviour noted: merges of two plain bytes still join in the reversed order.
public class BkSubwordEncoding {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-subword-encoding " + what);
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
        for (int trial = 0; trial < 5000; trial++) {
            List<int[]> merges = new ArrayList<>();
            List<byte[]> table = new ArrayList<>();
            for (int b = 0; b < 256; b++) {
                table.add(new byte[] {(byte) b});
            }
            for (int k = r.nextInt(12); k > 0; k--) {
                String t = encode(merges, word(r, "low e\u00e9", 20));
                if (t.length() < 2) {
                    continue;
                }
                int at = r.nextInt(t.length() - 1);
                int[] m = {t.charAt(at), t.charAt(at + 1)};
                byte[] a = table.get(m[0]);
                byte[] b = table.get(m[1]);
                byte[] joined = Arrays.copyOf(a, a.length + b.length);
                System.arraycopy(b, 0, joined, a.length, b.length);
                merges.add(m);
                table.add(joined);
            }
            String text = word(r, "low e\u00e9\u20ac", 40);
            List<Integer> got = SubwordEncoding.subwordEncoding(merges, text);
            check(got.equals(ids(encode(merges, text))), "ids of " + text);
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            for (int id : got) {
                bytes.write(table.get(id), 0, table.get(id).length);
            }
            check(new String(bytes.toByteArray(), StandardCharsets.UTF_8).equals(text), "table decode of " + text);
            check(SubwordEncoding.decode(merges, got).equals(text), "class decode of " + text);
        }
        String line = "slow lowly";
        List<Integer> got = SubwordEncoding.subwordEncoding(page(), line);
        check(line.length() == 10 && got.equals(Arrays.asList(115, 257, 258, 108, 121)), "page ids " + got);
        List<Integer> row = ids(line);
        for (int k = 3; k >= 0; k--) {
            row = BytePairMerges.merge(row, page().get(k)[0], page().get(k)[1], 256 + k);
        }
        check(row.size() == 8, "reversed replay gives " + row.size());
        List<int[]> plain = Arrays.asList(new int[] {97, 98}, new int[] {99, 100});
        List<Integer> back = BytePairMerges.merge(ids("cdab"), 99, 100, 257);
        back = BytePairMerges.merge(back, 97, 98, 256);
        check(back.equals(SubwordEncoding.subwordEncoding(plain, "cdab")), "plain byte merges join in either order");
        System.out.println("OK B-subword-encoding checks=" + checks);
        if (args.length > 0) {
            System.out.println("page " + got + " reversed " + row);
        }
    }
}
