// V1 · 2026-12-23 16:22 CST
import atlas.AgentLoop;
import atlas.CheckAndRetry;
import atlas.ToolCall;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.function.Function;

// Model: (a) every sequence of at most t tries, each right, wrong-and-caught or wrong-and-missed, enumerated
// and summed by its own chance; (b) seeded runs of checkAndRetry itself with a random model and a random test.
// 1. Exhaustive: for t = 1..6 and a grid of p and c, the enumerated chances equal odds() within 1e-12
//    (sums of at most 3^6 products of numbers in [0, 1]; each product has a rounding error near 1e-16).
// 2. The page: p = 0.9, c = 0.8, t = 3 gives 0.97776, 0.0217 and 0.0005 at the page's rounding.
// 3. c = 0 leaves the right share at p for every t.
// 4. Simulation: 100000 runs of checkAndRetry for p = 0.9, c = 0.8, t = 3 land within six standard deviations
//    (sqrt(x(1-x)/N), x the predicted share) of each predicted share.
// 5. Mechanics: the reason is written into the next input; an error is refused without asking the test; every
//    refused call has run; no pass returns null; a pass returns the history with the step added.
// 6. Can fail: with no reason in the history, a model that needs it never passes; and a model that repeats its
//    first try (tries not independent) is right only about p of the time, below the formula.
public class BkCheckAndRetry {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-check-and-retry " + what);
            System.exit(1);
        }
        checks++;
    }

    /** Sums over every sequence of outcomes: 0 right (ends), 1 wrong and missed (ends), 2 wrong and caught. */
    static double[] enumerate(double p, double c, int t) {
        double[] out = new double[3];
        int seqs = (int) Math.pow(3, t);
        for (int code = 0; code < seqs; code++) {
            double chance = 1;
            int x = code;
            int end = -1;
            for (int i = 0; i < t; i++) {
                int o = x % 3;
                x /= 3;
                if (end >= 0) {
                    // after the end, only one filler outcome is counted so each path is counted once
                    if (o != 0) {
                        chance = 0;
                    }
                    continue;
                }
                chance *= o == 0 ? p : o == 1 ? (1 - p) * (1 - c) : (1 - p) * c;
                if (o != 2) {
                    end = o;
                }
            }
            if (chance == 0) {
                continue;
            }
            out[end < 0 ? 2 : end] += chance;
        }
        return out;
    }

    static int runs = 0;

    static Map<String, ToolCall.Tool> tools() {
        Map<String, ToolCall.Tool> t = new HashMap<>();
        t.put("ans", new ToolCall.Tool(new String[][] {{"k", "text"}}, a -> {
            runs++;
            return (String) a.get("k");
        }));
        return t;
    }

    static String req(String k) {
        return "{\"tool\":\"ans\",\"k\":\"" + k + "\"}";
    }

    public static void main(String[] args) {
        // 1. exhaustive
        double[] ps = {0, 0.1, 0.5, 0.9, 1};
        double[] cs = {0, 0.3, 0.8, 1};
        for (int t = 1; t <= 6; t++) {
            for (double p : ps) {
                for (double c : cs) {
                    if (p == 0 && c == 1) {
                        continue; // q = 1: the formula divides by zero; the case is "never passes"
                    }
                    double[] e = enumerate(p, c, t);
                    double[] f = CheckAndRetry.odds(p, c, t);
                    for (int k = 0; k < 3; k++) {
                        check(Math.abs(e[k] - f[k]) < 1e-12, "t=" + t + " p=" + p + " c=" + c + " k=" + k);
                    }
                    check(Math.abs(e[0] + e[1] + e[2] - 1) < 1e-12, "shares add to one");
                }
            }
        }
        // 2. the page
        double[] page = CheckAndRetry.odds(0.9, 0.8, 3);
        check(Math.round(page[0] * 1e5) == 97776, "page right " + page[0]);
        check(Math.round(page[1] * 1e4) == 217, "page wrong " + page[1]);
        check(Math.round(page[2] * 1e4) == 5, "page none " + page[2]);
        // 3. a test that catches nothing buys nothing
        for (int t = 1; t <= 8; t++) {
            for (double p : ps) {
                check(Math.abs(CheckAndRetry.odds(p, 0, t)[0] - p) < 1e-15, "c=0 t=" + t + " p=" + p);
            }
        }
        // 4. simulation
        Random r = new Random(12345L);
        int n = 100000;
        int[] count = new int[3];
        Function<String, String> model = in -> req(r.nextDouble() < 0.9 ? "right" : "wrong");
        Function<String, String> test = res -> res.equals("wrong") && r.nextDouble() < 0.8 ? "wrong value" : null;
        for (int i = 0; i < n; i++) {
            String h = CheckAndRetry.checkAndRetry(model, "t", "", tools(), test, 3);
            count[h == null ? 2 : h.endsWith("result: right\n") ? 0 : 1]++;
        }
        for (int k = 0; k < 3; k++) {
            double x = page[k];
            double sd = Math.sqrt(x * (1 - x) / n);
            check(Math.abs(count[k] / (double) n - x) <= 6 * sd, "simulated share " + k + " " + count[k]);
        }

        // 5. mechanics
        StringBuilder seen = new StringBuilder();
        runs = 0;
        int[] call = {0};
        Function<String, String> needsReason = in -> {
            seen.append(in).append('|');
            return req(in.contains("rejected: too small") ? "big" : "small");
        };
        Function<String, String> bigOnly = res -> res.equals("big") ? null : "too small";
        String h = CheckAndRetry.checkAndRetry(needsReason, "t", "", tools(), bigOnly, 3);
        check(h != null && h.endsWith("call: " + req("big") + "\nresult: big\n"), "pass on second try " + h);
        check(h.contains("rejected: too small\n"), "reason kept in history");
        check(runs == 2, "both calls ran " + runs);
        runs = 0;
        String none = CheckAndRetry.checkAndRetry(in -> req("small"), "t", "", tools(), bigOnly, 4);
        check(none == null && runs == 4, "no pass returns null after four runs " + runs);
        int[] asked = {0};
        Function<String, String> counting = res -> {
            asked[0]++;
            return null;
        };
        String err = CheckAndRetry.checkAndRetry(in -> "{\"tool\":\"missing\"}", "t", "", tools(), counting, 2);
        check(err == null && asked[0] == 0, "an error is refused without the test");
        String multi = CheckAndRetry.checkAndRetry(in -> in.contains("line\\nbreak") ? req("big") : req("small"),
                "t", "", tools(), res -> res.equals("big") ? null : "line\nbreak", 2);
        check(multi != null && multi.contains("rejected: line\\nbreak\n"), "a reason stays on one line");

        // 6. can fail: no reason in the history, and tries that are not independent
        String history = "";
        boolean passed = false;
        for (int i = 0; i < 3 && !passed; i++) {
            String next = AgentLoop.observe(history, AgentLoop.decide(needsReason, "t", history), tools());
            passed = next.endsWith("result: big\n");
            // the broken variant forgets the reason, so the history never changes
        }
        check(!passed, "without the reason the model should never pass");
        int sticky = 0;
        Random rs = new Random(12345L);
        for (int i = 0; i < n; i++) {
            String first = rs.nextDouble() < 0.9 ? "right" : "wrong";
            Function<String, String> repeat = in -> req(first);
            Function<String, String> tst = res -> res.equals("wrong") && rs.nextDouble() < 0.8 ? "wrong" : null;
            String got = CheckAndRetry.checkAndRetry(repeat, "t", "", tools(), tst, 3);
            if (got != null && got.endsWith("result: right\n")) {
                sticky++;
            }
        }
        double sd = Math.sqrt(0.9 * 0.1 / n);
        check(Math.abs(sticky / (double) n - 0.9) <= 6 * sd, "repeating model right about p " + sticky);
        check(sticky / (double) n < page[0] - 6 * sd, "repeating model below the formula");

        System.out.println("OK B-check-and-retry checks=" + checks);
        if (args.length > 0) {
            System.out.println("odds " + page[0] + " " + page[1] + " " + page[2] + "; simulated " + count[0] + " "
                    + count[1] + " " + count[2] + " of " + n + "; repeating model right " + sticky);
        }
    }
}
