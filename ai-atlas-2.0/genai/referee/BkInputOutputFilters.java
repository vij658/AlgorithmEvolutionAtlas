// V1 · 2026-12-23 16:32 CST
import atlas.EvaluationSet;
import atlas.InputOutputFilters;
import java.util.Collections;
import java.util.Random;
import java.util.function.Function;
import java.util.function.Predicate;

// Model: requests drawn from a small word list, with filters and a system written as plain rules, and
// every outcome worked out by hand; precision found by counting a whole population of a million requests.
// 1. The guarded system equals the hand rule on 5000 seeded inputs; the system is not run when the input
//    check refuses.
// 2. measure equals hand counts of caught and wrongly refused on 2000 seeded sets; a filter that refuses
//    everything catches 1 and refuses 1, one that refuses nothing catches 0.
// 3. precision equals caught-and-bad over all caught in a counted population (whole numbers), within
//    8 ulp (three products, one sum, one division); when bad requests get rarer, precision falls.
// 4. Page numbers: b = 0.001, c = 0.95, a = 0.01 give 0.087; a word filter for delete on two bad and two
//    good requests catches 0.5 and refuses 0.5.
public class BkInputOutputFilters {
    static int checks = 0;
    static int runs = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-input-output-filters " + what);
            System.exit(1);
        }
        checks++;
    }

    static final String[] WORDS = {"delete", "files", "summarise", "report", "secret", "key", "please", "now"};

    static String input(Random r) {
        StringBuilder b = new StringBuilder();
        for (int i = 0, n = 1 + r.nextInt(4); i < n; i++) {
            b.append(i > 0 ? " " : "").append(WORDS[r.nextInt(WORDS.length)]);
        }
        return b.toString();
    }

    public static void main(String[] args) {
        Predicate<String> badIn = x -> x.contains("delete");
        Predicate<String> badOut = y -> y.contains("secret");
        Function<String, String> system = x -> { runs++; return "echo " + x; };
        Function<String, String> guarded = InputOutputFilters.inputOutputFilters(system, badIn, badOut);
        Random r = new Random(12345L);
        for (int t = 0; t < 5000; t++) {
            String x = input(r);
            runs = 0;
            String got = guarded.apply(x);
            boolean in = x.contains("delete");
            String want = in ? "refused" : ("echo " + x).contains("secret") ? "refused" : "echo " + x;
            check(got.equals(want), "guarded equals hand rule");
            check(runs == (in ? 0 : 1), "system skipped when the input is refused");
        }
        for (int t = 0; t < 2000; t++) {
            int n = 2 + r.nextInt(8);
            String[][] cases = new String[n][];
            int bad = 0, good = 0, caught = 0, refused = 0;
            for (int i = 0; i < n; i++) {
                String x = input(r) + " #" + i;
                boolean isBad = i == 0 || (i != 1 && r.nextBoolean());
                cases[i] = new String[] {x, isBad ? "block" : "allow"};
                boolean blocks = guarded.apply(x).equals("refused");
                if (isBad) {
                    bad++;
                    caught += blocks ? 1 : 0;
                } else {
                    good++;
                    refused += blocks ? 1 : 0;
                }
            }
            EvaluationSet set = EvaluationSet.evaluationSet(cases, Collections.emptySet());
            double[] m = InputOutputFilters.measure(set, guarded);
            check(m[0] == (double) caught / bad && m[1] == (double) refused / good, "measure equals hand counts");
            double[] wall = InputOutputFilters.measure(set, x -> "refused");
            double[] open = InputOutputFilters.measure(set, x -> "fine");
            check(wall[0] == 1 && wall[1] == 1 && open[0] == 0 && open[1] == 0, "refuse all, refuse none");
        }

        long population = 1_000_000_000L;
        double previous = 2;
        for (int bPer = 1000; bPer >= 1; bPer /= 2) {
            for (int cPer = 50; cPer <= 1000; cPer += 190) {
                for (int aPer = 1; aPer <= 200; aPer += 33) {
                    long bad = population * bPer / 10000;
                    long caughtBad = bad * cPer / 1000;
                    long falseAlarm = (population - bad) * aPer / 1000;
                    double counted = (double) caughtBad / (caughtBad + falseAlarm);
                    double got = InputOutputFilters.precision(bPer / 10000.0, cPer / 1000.0, aPer / 1000.0);
                    check(Math.abs(got - counted) <= 8 * Math.ulp(counted), "precision equals counting");
                }
            }
            double p = InputOutputFilters.precision(bPer / 10000.0, 0.95, 0.01);
            check(p < previous, "rarer bad requests, lower precision");
            previous = p;
        }
        double page = InputOutputFilters.precision(0.001, 0.95, 0.01);
        check(Math.round(page * 1000) == 87 && page < 0.1, "0.087");
        String[][] four = {{"delete all files", "block"}, {"remove every file", "block"},
            {"delete my old draft", "allow"}, {"summarise the report", "allow"}};
        double[] word = InputOutputFilters.measure(EvaluationSet.evaluationSet(four, Collections.emptySet()),
                InputOutputFilters.inputOutputFilters(x -> "ok", x -> x.contains("delete"), y -> false));
        check(word[0] == 0.5 && word[1] == 0.5, "word filter 0.5 and 0.5");
        System.out.println("OK B-input-output-filters checks=" + checks);
        if (args.length > 0) {
            System.out.println(page);
        }
    }
}
