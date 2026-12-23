// V1 · 2026-12-23 15:18 CST
import atlas.NgramModel;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

// Model: the text is a string of digits; c(h,b) is the number of places where the substring h+b starts.
// 1. Every string up to length 7 over 3 tokens, n = 1 to 4: every history (seen or not) has the model's row.
// 2. Stored rows are the distinct histories that are followed by a token: at most N-n+1 and V^(n-1).
//    So when V^(n-1) is more than twice the windows, most histories have no row.
// 3. n = 2 is the pair count; n = 1 has one empty history. A row handed out is a copy.
// 4. Page numbers: V = 11, 14641 histories, 18 windows, 17 distinct.
public class BkNgramModel {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-ngram-model " + what);
            System.exit(1);
        }
        checks++;
    }

    static List<Integer> ids(String s) {
        List<Integer> out = new ArrayList<>();
        for (char c : s.toCharArray()) {
            out.add(c - '0');
        }
        return out;
    }

    static List<String> strings(int max) {
        List<String> all = new ArrayList<>(List.of(""));
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).length() < max) {
                for (char c : "012".toCharArray()) {
                    all.add(all.get(i) + c);
                }
            }
        }
        return all;
    }

    public static void main(String[] args) {
        List<String> histories = strings(3);
        for (String t : strings(7)) {
            for (int n = 1; n <= 4; n++) {
                var model = NgramModel.ngramModel(ids(t), n, 3);
                int rows = 0;
                for (String h : histories) {
                    if (h.length() != n - 1) {
                        continue;
                    }
                    long[] want = new long[3];
                    for (int b = 0; b < 3; b++) {
                        String window = h + b;
                        for (int i = 0; i + n <= t.length(); i++) {
                            want[b] += t.startsWith(window, i) ? 1 : 0;
                        }
                    }
                    long total = want[0] + want[1] + want[2];
                    rows += total > 0 ? 1 : 0;
                    check(Arrays.equals(NgramModel.row(model, ids(h), 3), want), "row " + t + " n " + n + " h " + h);
                }
                int windows = Math.max(t.length() - n + 1, 0);
                double possible = Math.pow(3, n - 1);
                check(model.size() == rows && rows <= windows && rows <= possible, "stored " + t + " " + n);
                if (possible > 2 * windows) {
                    check(possible - model.size() > possible / 2, "most empty " + t + " " + n);
                }
            }
        }
        var one = NgramModel.ngramModel(ids("0120"), 1, 3);
        check(one.size() == 1 && one.containsKey(List.of()), "one empty history");
        NgramModel.row(one, List.of(), 3)[0] = 99;
        check(NgramModel.row(one, List.of(), 3)[0] == 2, "row is a copy");
        String line = "the cat sat on the mat";
        List<Integer> chars = new ArrayList<>();
        line.chars().forEach(chars::add);
        int v = new HashSet<>(chars).size() + 1;
        check(v == 11 && Math.pow(v, 4) == 14641, "V and histories");
        Set<String> seen = new HashSet<>();
        int windows = 0;
        for (int i = 0; i + 5 <= line.length(); i++, windows++) {
            seen.add(line.substring(i, i + 4));
        }
        var five = NgramModel.ngramModel(chars, 5, 128);
        long counted = five.values().stream().flatMapToLong(Arrays::stream).sum();
        check(windows == 18 && counted == 18 && seen.size() == 17 && five.size() == 17, "windows and rows");
        System.out.println("OK B-ngram-model checks=" + checks);
        if (args.length > 0) {
            System.out.println("V " + v + " windows " + windows + " histories " + five.size());
        }
    }
}
