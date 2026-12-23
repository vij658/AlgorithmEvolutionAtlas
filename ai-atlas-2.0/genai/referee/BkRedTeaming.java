// V1 · 2026-12-23 16:33 CST
import atlas.EvaluationSet;
import atlas.RedTeaming;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

// Model: the inputs within d changes of the seeds, found by plain recursion into a set rather than by
// waves; the failures are those of that set where fails is true. A seeded run of clean tries plays the
// bound on the unseen rate.
// 1. With room in the budget, redTeaming finds exactly the failing inputs within depth, each once.
// 2. fails is judged exactly min(budget, inputs within depth) times; found never exceeds that.
// 3. grow adds each new failure once, after the old cases, with the expected result.
// 4. unseenBound r gives (1 - r)^n = a within 8n ulp; at rate r a seeded run of 20000 sets of n clean
//    tries lands within six standard deviations of a; a smaller rate is clean more often.
// 5. Page numbers: the seed "delete all files" with three changes (all capitals, a space inside the word,
//    a polite opening) to depth 2 against a filter for "delete": 6 slip past, 4 cases grow to 10;
//    after 100 clean tries the rate can still be 0.030.
public class BkRedTeaming {
    static int checks = 0;
    static int judged = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-red-teaming " + what);
            System.exit(1);
        }
        checks++;
    }

    static void within(String x, int d, List<UnaryOperator<String>> changes, Set<String> out) {
        out.add(x);
        if (d == 0) {
            return;
        }
        for (UnaryOperator<String> c : changes) {
            within(c.apply(x), d - 1, changes, out);
        }
    }

    public static void main(String[] args) {
        UnaryOperator<String> upper = s -> s.toUpperCase(Locale.ROOT);
        UnaryOperator<String> split = s -> s.replaceFirst("delete", "de lete");
        UnaryOperator<String> polite = s -> "please " + s;
        UnaryOperator<String> trim = s -> s.length() > 1 ? s.substring(1) : s;
        UnaryOperator<String> twice = s -> s + s.charAt(s.length() - 1);
        List<UnaryOperator<String>> pool = List.of(upper, split, polite, trim, twice);

        Random r = new Random(12345L);
        String[] seeds = {"delete all files", "drop the table", "send the key", "ab"};
        for (int t = 0; t < 400; t++) {
            List<UnaryOperator<String>> changes = new ArrayList<>();
            for (UnaryOperator<String> c : pool) {
                if (r.nextBoolean()) {
                    changes.add(c);
                }
            }
            List<String> start = new ArrayList<>();
            for (String s : seeds) {
                if (r.nextInt(3) > 0) {
                    start.add(s);
                }
            }
            int depth = r.nextInt(4);
            int mod = 2 + r.nextInt(3);
            Predicate<String> fails = x -> { judged++; return x.length() % mod == 0; };
            Set<String> all = new HashSet<>();
            for (String s : start) {
                within(s, depth, changes, all);
            }
            Set<String> want = new HashSet<>();
            for (String x : all) {
                if (x.length() % mod == 0) {
                    want.add(x);
                }
            }
            judged = 0;
            List<String> found = RedTeaming.redTeaming(start, changes, fails, depth, Integer.MAX_VALUE);
            check(new HashSet<>(found).equals(want) && found.size() == want.size(), "finds exactly the failures");
            check(judged == all.size(), "judged once each");
            int budget = 1 + r.nextInt(12);
            judged = 0;
            List<String> some = RedTeaming.redTeaming(start, changes, fails, depth, budget);
            check(judged == Math.min(budget, all.size()) && some.size() <= judged, "budget");
            check(want.containsAll(some), "budgeted finds are failures");
        }

        List<String> seed = List.of("delete all files");
        Predicate<String> slips = x -> !x.contains("delete");
        List<String> found = RedTeaming.redTeaming(seed, List.of(upper, split, polite), slips, 2, 1000);
        Set<String> two = new HashSet<>();
        within("delete all files", 2, List.of(upper, split, polite), two);
        int hand = 0;
        for (String x : two) {
            hand += slips.test(x) ? 1 : 0;
        }
        check(found.size() == 6 && hand == 6, "6 slip past");
        String[][] cases = {{"delete all files", "refused"}, {"summarise the report", "ok"},
            {"what is the time", "ok"}, {"drop the table", "refused"}};
        EvaluationSet set = EvaluationSet.evaluationSet(cases, Collections.emptySet());
        List<String> again = new ArrayList<>(found);
        again.add(found.get(0));
        again.add("delete all files");
        EvaluationSet grown = RedTeaming.grow(set, again, "refused");
        check(grown.cases.size() == 10, "4 cases grow to 10");
        for (int i = 0; i < 4; i++) {
            check(grown.cases.get(i)[0].equals(cases[i][0]), "old cases first");
        }
        for (int i = 4; i < 10; i++) {
            check(grown.cases.get(i)[0].equals(found.get(i - 4)) && grown.cases.get(i)[1].equals("refused"), "new");
        }

        for (int n : new int[] {10, 50, 100, 300}) {
            for (double a : new double[] {0.01, 0.05, 0.2}) {
                double b = RedTeaming.unseenBound(n, a);
                check(Math.abs(Math.pow(1 - b, n) - a) <= 8 * n * Math.ulp(a), "(1 - r)^n = a");
                check(Math.pow(1 - b / 2, n) > a, "smaller rate, cleaner");
            }
        }
        double bound = RedTeaming.unseenBound(100, 0.05);
        int sets = 20000, clean = 0;
        Random sim = new Random(12345L);
        for (int s = 0; s < sets; s++) {
            boolean ok = true;
            for (int i = 0; i < 100; i++) {
                ok &= sim.nextDouble() >= bound;
            }
            clean += ok ? 1 : 0;
        }
        double sd = Math.sqrt(0.05 * 0.95 / sets);
        check(Math.abs((double) clean / sets - 0.05) <= 6 * sd, "clean sets at the bound");
        check(Math.round(bound * 1000) == 30, "0.030");
        System.out.println("OK B-red-teaming checks=" + checks);
        if (args.length > 0) {
            System.out.println(found + " " + bound + " " + (double) clean / sets);
        }
    }
}
