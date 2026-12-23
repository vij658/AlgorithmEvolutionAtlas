// V1 · 2026-12-23 14:59 CST
import atlas.BytePairMerges;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

// Model: ids as chars; every neighbouring pair is counted by rescanning the row; replacement by String.replace.
// 1. Every string up to length 8 over {a, b, c}, and seeded longer ones: the same merges as the model.
// 2. Each merge shortens the row by the places replaced, at least one; at the stop no pair occurs twice.
// 3. The page numbers: 24 bytes, the four merges, places 5, 5, 4, 2, 8 ids left.
// 4. A rule that breaks ties to the largest pair gives other merges.
public class BkBytePairMerges {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-byte-pair-merges " + what);
            System.exit(1);
        }
        checks++;
    }

    static int count(String row, int a, int b) {
        int n = 0;
        for (int i = 0; i + 1 < row.length(); i++) {
            if (row.charAt(i) == a && row.charAt(i + 1) == b) {
                n++;
            }
        }
        return n;
    }

    /** The model learner; places receives the number of places each merge replaced. */
    static List<int[]> learn(String text, int most, boolean largestTie, List<Integer> places) {
        String row = text;
        List<int[]> merges = new ArrayList<>();
        while (merges.size() < most) {
            int[] best = null;
            int times = 1;
            for (int i = 0; i + 1 < row.length(); i++) {
                int a = row.charAt(i);
                int b = row.charAt(i + 1);
                int n = count(row, a, b);
                boolean smaller = best != null && (a < best[0] || a == best[0] && b < best[1]);
                boolean larger = best != null && (a > best[0] || a == best[0] && b > best[1]);
                if (n > times || best != null && n == times && (largestTie ? larger : smaller)) {
                    best = new int[] {a, b};
                    times = n;
                }
            }
            if (best == null) {
                break;
            }
            String next = row.replace("" + (char) best[0] + (char) best[1], String.valueOf((char) (256 + merges.size())));
            places.add(row.length() - next.length());
            merges.add(best);
            row = next;
        }
        places.add(row.length());
        return merges;
    }

    static boolean same(List<int[]> x, List<int[]> y) {
        if (x.size() != y.size()) {
            return false;
        }
        for (int i = 0; i < x.size(); i++) {
            if (!Arrays.equals(x.get(i), y.get(i))) {
                return false;
            }
        }
        return true;
    }

    static void judge(String text, int most) {
        List<Integer> places = new ArrayList<>();
        List<int[]> want = learn(text, most, false, places);
        check(same(BytePairMerges.bytePairMerges(text, most), want), "merges of " + text + " at most " + most);
        List<Integer> row = new ArrayList<>();
        for (char c : text.toCharArray()) {
            row.add((int) c);
        }
        for (int k = 0; k < want.size(); k++) {
            int before = row.size();
            row = BytePairMerges.merge(row, want.get(k)[0], want.get(k)[1], 256 + k);
            check(before - row.size() == places.get(k) && places.get(k) >= 1, "places of merge " + k + " in " + text);
        }
        if (want.size() < most) {
            for (int i = 0; i + 1 < row.size(); i++) {
                for (int j = i + 1; j + 1 < row.size(); j++) {
                    check(!row.get(i).equals(row.get(j)) || !row.get(i + 1).equals(row.get(j + 1)), "stopped early " + text);
                }
            }
        }
    }

    public static void main(String[] args) {
        List<String> texts = new ArrayList<>();
        texts.add("");
        for (int i = 0; i < texts.size(); i++) {
            if (texts.get(i).length() < 8) {
                for (char c : "abc".toCharArray()) {
                    texts.add(texts.get(i) + c);
                }
            }
        }
        for (String t : texts) {
            judge(t, 10);
            judge(t, 1);
        }
        Random r = new Random(12345L);
        for (int trial = 0; trial < 1000; trial++) {
            StringBuilder t = new StringBuilder();
            for (int i = r.nextInt(80); i > 0; i--) {
                t.append("low er".charAt(r.nextInt(6)));
            }
            judge(t.toString(), 30);
        }
        String line = "low low low lower lowest";
        List<Integer> places = new ArrayList<>();
        List<int[]> got = BytePairMerges.bytePairMerges(line, 4);
        check(line.length() == 24, "24 bytes");
        check(same(got, Arrays.asList(new int[] {108, 111}, new int[] {256, 119}, new int[] {32, 257},
                new int[] {258, 101})), "page merges");
        learn(line, 4, false, places);
        check(places.equals(Arrays.asList(5, 5, 4, 2, 8)), "page places and length " + places);
        check(!same(learn(line, 4, true, new ArrayList<>()), got), "the largest-pair tie rule should differ");
        System.out.println("OK B-byte-pair-merges checks=" + checks);
        if (args.length > 0) {
            System.out.println("places then length " + places);
        }
    }
}
