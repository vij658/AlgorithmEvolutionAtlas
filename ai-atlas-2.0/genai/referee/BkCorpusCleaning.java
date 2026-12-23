// V1 · 2026-12-23 15:36 CST
import atlas.CorpusCleaning;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

// Model: each run of k words is a list, sets are lists without repeats compared pair by pair,
// and the Jaccard value is kept as a fraction of two integers.
// 1. Same kept documents as the model, limit tested exactly.  2. One changed word spoils at most k runs.
// 3. Order decides which copy stays.  4. Page numbers.
public class BkCorpusCleaning {
    static int checks = 0;
    static final double EPS = Math.ulp(1.0);

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-corpus-cleaning " + what);
            System.exit(1);
        }
        checks++;
    }

    static List<List<String>> runs(String text, int k) {
        List<String> words = new ArrayList<>();
        for (String w : text.split("[ \t\n]+")) {
            if (!w.isEmpty()) {
                words.add(w.toLowerCase(java.util.Locale.ROOT));
            }
        }
        List<List<String>> out = new ArrayList<>();
        if (words.size() < k) {
            out.add(words);
            return out;
        }
        for (int i = k; i <= words.size(); i++) {
            List<String> run = words.subList(i - k, i);
            if (!out.contains(run)) {
                out.add(run);
            }
        }
        return out;
    }

    static int shared(List<List<String>> a, List<List<String>> b) {
        int n = 0;
        for (List<String> x : a) {
            for (List<String> y : b) {
                n += x.equals(y) ? 1 : 0;
            }
        }
        return n;
    }

    static int count(String text) {
        String s = text.trim();
        return s.isEmpty() ? 0 : s.split("[ \t\n]+").length;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        String[] alphabet = {"a", "B", "c", "d"};
        String[] gaps = {" ", "  ", "\n", "\t"};
        for (int t = 0; t < 3000; t++) {
            List<String> docs = new ArrayList<>();
            int n = 1 + r.nextInt(7);
            for (int d = 0; d < n; d++) {
                StringBuilder s = new StringBuilder();
                int length = r.nextInt(9);
                for (int i = 0; i < length; i++) {
                    s.append(alphabet[r.nextInt(alphabet.length)]).append(gaps[r.nextInt(gaps.length)]);
                }
                docs.add(s.toString());
            }
            int k = 1 + r.nextInt(3), m = 1 + r.nextInt(3), q = 2 + r.nextInt(5), p = 1 + r.nextInt(q);
            List<String> model = new ArrayList<>();
            for (String doc : docs) {
                boolean drop = count(doc) < m;
                for (String old : model) {
                    List<List<String>> a = runs(doc, k), b = runs(old, k);
                    int both = shared(a, b);
                    drop |= both * q >= p * (a.size() + b.size() - both);
                }
                if (!drop) {
                    model.add(doc);
                }
            }
            check(CorpusCleaning.corpusCleaning(docs, k, (double) p / q, m).equals(model), "model");
        }
        for (int t = 0; t < 2000; t++) {
            int k = 1 + r.nextInt(4), n = k + r.nextInt(12);
            String[] a = new String[n];
            for (int i = 0; i < n; i++) {
                a[i] = "w" + i;
            }
            String[] b = a.clone();
            int at = r.nextInt(n);
            b[at] = "new";
            int runs = n - k + 1, spoiled = 0;
            for (int i = 0; i < runs; i++) {
                spoiled += i <= at && at < i + k ? 1 : 0;
            }
            double j = CorpusCleaning.similarity(CorpusCleaning.shingles(a, k), CorpusCleaning.shingles(b, k));
            check(spoiled <= k && j == (double) (runs - spoiled) / (runs + spoiled), "one changed word");
        }
        String base = "one two three four five six seven eight nine ten";
        String last = base.replace("ten", "eleven"), sixth = base.replace("six", "zero");
        check(runs(base, 3).size() == 8 && shared(runs(base, 3), runs(last, 3)) == 7, "8 runs, 7 shared");
        double jl = CorpusCleaning.similarity(CorpusCleaning.shingles(CorpusCleaning.words(base), 3),
                CorpusCleaning.shingles(CorpusCleaning.words(last), 3));
        double js = CorpusCleaning.similarity(CorpusCleaning.shingles(CorpusCleaning.words(base), 3),
                CorpusCleaning.shingles(CorpusCleaning.words(sixth), 3));
        check(jl == 7.0 / 9 && Math.abs(jl - 0.7778) <= 5e-5, "page 0.7778");
        check(js == 5.0 / 11 && Math.abs(js - 0.4545) <= 5e-5, "page 0.4545");
        List<String> kept = CorpusCleaning.corpusCleaning(Arrays.asList(base, last, sixth), 3, 0.7, 3);
        check(kept.equals(Arrays.asList(base, sixth)), "page: first edit dropped, second kept");
        check(CorpusCleaning.corpusCleaning(Arrays.asList(last, base), 3, 0.7, 3).equals(Arrays.asList(last)), "order");
        check(CorpusCleaning.corpusCleaning(Arrays.asList("too short"), 3, 0.7, 3).isEmpty(), "scraps");
        System.out.println("OK B-corpus-cleaning checks=" + checks);
    }
}
