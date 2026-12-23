// V1 · 2026-12-23 15:33 CST
import atlas.KeywordScoring;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;

// Model: an inverted map from word to the set of passage numbers; a score walks the query's lists.
// 1. Scores agree on 500 random small libraries; each sum has at most 6 terms, tolerance 64 eps (1 + score).
// 2. Repeating a query word changes nothing; a word in every passage adds 0; no shared word scores 0.
// 3. Independent words: all 8 presence patterns, the surprise of holding several is the sum (exact product).
// 4. A variant that counts repeats differs. 5. Page: 1.504, 0.405, 0.
public class BkKeywordScoring {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-keyword-scoring " + what);
            System.exit(1);
        }
        checks++;
    }

    static double[] model(String[] p, String q, boolean repeats) {
        Map<String, HashSet<Integer>> index = new HashMap<>();
        for (int i = 0; i < p.length; i++) {
            for (String w : p[i].split(" ")) {
                if (!w.isEmpty()) {
                    index.computeIfAbsent(w, k -> new HashSet<>()).add(i);
                }
            }
        }
        double[] out = new double[p.length];
        HashSet<String> done = new HashSet<>();
        for (String w : q.split(" ")) {
            if (index.containsKey(w) && (done.add(w) || repeats)) {
                for (int i : index.get(w)) {
                    out[i] += Math.log(p.length) - Math.log(index.get(w).size());
                }
            }
        }
        return out;
    }

    static String text(Random r, int len) {
        StringBuilder s = new StringBuilder();
        for (int i = 0; i < len; i++) {
            s.append((char) ('a' + r.nextInt(6))).append(' ');
        }
        return s.toString();
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        int differs = 0;
        for (int t = 0; t < 500; t++) {
            String[] p = new String[1 + r.nextInt(6)];
            for (int i = 0; i < p.length; i++) {
                p[i] = text(r, r.nextInt(6));
            }
            String q = text(r, 1 + r.nextInt(6));
            double[] got = KeywordScoring.keywordScoring(p, q), want = model(p, q, false);
            double[] twice = KeywordScoring.keywordScoring(p, q + q), rep = model(p, q + q, true);
            check(got.length == p.length, "one score per passage");
            for (int i = 0; i < p.length; i++) {
                double tol = 64 * Math.ulp(1.0) * (1 + want[i]);
                check(Math.abs(got[i] - want[i]) <= tol, "model");
                check(got[i] == twice[i], "repeats ignored");
                differs += Math.abs(rep[i] - got[i]) > tol ? 1 : 0;
            }
            String[] all = p.clone();
            for (int i = 0; i < all.length; i++) {
                all[i] = all[i] + "z";
            }
            for (double s : KeywordScoring.keywordScoring(all, "z y")) {
                check(s == 0, "a word everywhere adds nothing, an absent word too");
            }
        }
        check(differs > 0, "the variant that counts repeats must differ");
        // eight passages, one per presence pattern of three words: each word in half, any two in a quarter
        String[] cube = new String[8];
        for (int i = 0; i < 8; i++) {
            cube[i] = ((i & 1) != 0 ? "u " : "") + ((i & 2) != 0 ? "v " : "") + ((i & 4) != 0 ? "w " : "");
        }
        double[] s = KeywordScoring.keywordScoring(cube, "u v w");
        for (int i = 0; i < 8; i++) {
            int holders = 0;
            for (int j = 0; j < 8; j++) {
                holders += (j & i) == i ? 1 : 0;
            }
            check(holders == 8 >> Integer.bitCount(i), "chances multiply");
            check(Math.abs(s[i] - Math.log(8.0 / holders)) <= 64 * Math.ulp(1.0) * 4, "surprises add");
        }
        double[] page = KeywordScoring.keywordScoring(
                new String[] {"the pump error code e42", "the pump manual", "the valve manual"}, "the pump e42");
        check(Math.abs(page[0] - 1.504) <= 5e-4, "page first");
        check(Math.abs(page[1] - 0.405) <= 5e-4, "page second");
        check(page[2] == 0, "page third");
        System.out.println("OK B-keyword-scoring checks=" + checks);
        if (args.length > 0) {
            System.out.println(page[0] + " " + page[1] + " " + page[2]);
        }
    }
}
