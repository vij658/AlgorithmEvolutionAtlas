// V1 · 2026-12-23 16:21 CST
import atlas.AgentLoop;
import atlas.PlanThenAct;
import atlas.ToolCall;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Function;

// Model: a scripted model that counts every character it is shown (one character stands for one token,
// a scaled-down token), and a second executor that walks the same scripts as plain lists, with no history text.
// 1. Cost identity: for random s, g and n, step by step reads (n+1)s + g n(n+1)/2 in n+1 calls and a plan
//    that holds reads 2s + n g in 2 calls; the page's s = 2000, g = 500, n = 10 give 49500 and 9000.
// 2. Each failed step adds exactly one planning call, wherever the failures fall.
// 3. Seeded scripts against the list executor: same return text, same calls, same tools run in the same order.
// 4. The limits: a model that always fails ends "stopped: plans"; a long plan ends "stopped: steps".
// 5. A failure is seen even when shrink empties the history.
// 6. Can fail: a variant that does not stop on an error runs the rest of the plan and differs.
// 7. Breaks when: a wrong result that is not an error does not stop the plan.
public class BkPlanThenAct {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-plan-then-act " + what);
            System.exit(1);
        }
        checks++;
    }

    static final List<String> ran = new ArrayList<>();
    static long read = 0;
    static int calls = 0;

    static Map<String, ToolCall.Tool> tools(String result) {
        Map<String, ToolCall.Tool> t = new HashMap<>();
        t.put("pad", new ToolCall.Tool(new String[][] {{"k", "text"}}, a -> {
            ran.add((String) a.get("k"));
            return result;
        }));
        return t;
    }

    static String xs(int n) {
        StringBuilder s = new StringBuilder();
        for (int i = 0; i < n; i++) {
            s.append('x');
        }
        return s.toString();
    }

    /** A request whose step adds exactly g characters with the result "ok". */
    static String request(int g, int tag) {
        String head = "{\"tool\":\"pad\",\"k\":\"" + tag;
        // a step is "call: " + request + "\nresult: " + "ok" + "\n" = 18 + length of the request
        int pad = g - 18 - head.length() - 2;
        return head + xs(pad) + "\"}";
    }

    /** A task whose prompt "task: ...\n" is exactly s characters. */
    static String task(int s) {
        return xs(s - 7);
    }

    /** A model that replies from a script, one reply per call, and counts what it reads. */
    static Function<String, String> scripted(List<String> replies, String last) {
        return in -> {
            read += in.length();
            int k = calls++;
            return k < replies.size() ? replies.get(k) : last;
        };
    }

    static void reset() {
        ran.clear();
        read = 0;
        calls = 0;
    }

    static long[] stepByStep(int s, int g, int n) {
        reset();
        List<String> replies = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            replies.add(request(g, i % 10));
        }
        String out = AgentLoop.agentLoop(scripted(replies, "final: done"), task(s), tools("ok"));
        check(out.equals("done") && ran.size() == n, "step by step ran " + ran.size());
        return new long[] {read, calls};
    }

    static long[] plan(int s, int g, int n) {
        reset();
        StringBuilder p = new StringBuilder();
        for (int i = 0; i < n; i++) {
            p.append(i > 0 ? "\n" : "").append(request(g, i % 10));
        }
        List<String> replies = new ArrayList<>();
        replies.add(p.toString());
        String out = PlanThenAct.planThenAct(scripted(replies, "Answer: done"), task(s), tools("ok"), 5, 1000,
                x -> x);
        check(out.equals("done") && ran.size() == n, "plan ran " + ran.size());
        return new long[] {read, calls};
    }

    /** The second executor: the same script as lists; "bad" requests fail, the others run their tag. */
    static Object[] lists(List<String> replies, int maxPlans, int maxSteps) {
        int call = 0;
        int steps = 0;
        List<String> run = new ArrayList<>();
        String out = "stopped: plans";
        outer:
        for (int p = 0; p < maxPlans; p++) {
            String reply = call < replies.size() ? replies.get(call) : "Answer: end";
            call++;
            if (reply.startsWith("Answer: ")) {
                out = reply.substring(reply.lastIndexOf("Answer: ") + 8).trim();
                break;
            }
            for (String line : reply.split("\n")) {
                if (steps++ >= maxSteps) {
                    out = "stopped: steps";
                    break outer;
                }
                if (line.contains("\"bad\"")) {
                    break;
                }
                run.add(line.substring(line.indexOf("\"k\":\"") + 5, line.length() - 2));
            }
        }
        return new Object[] {out, call, run};
    }

    static String good(int tag) {
        return "{\"tool\":\"pad\",\"k\":\"t" + tag + "\"}";
    }

    static final String BAD = "{\"tool\":\"bad\"}";

    /** The variant that does not stop at an error: it runs every line of every plan. */
    static String noStop(Function<String, String> model, String task, Map<String, ToolCall.Tool> t, int maxPlans) {
        String history = "";
        for (int plan = 0; plan < maxPlans; plan++) {
            String reply = AgentLoop.decide(model, task, history);
            if (reply.startsWith("Answer: ")) {
                return reply.substring(8).trim();
            }
            for (String request : reply.split("\n")) {
                history = AgentLoop.observe(history, request, t);
            }
        }
        return "stopped: plans";
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        // 1. cost identities
        for (int trial = 0; trial < 300; trial++) {
            int s = 40 + r.nextInt(400);
            int g = 40 + r.nextInt(200);
            int n = 1 + r.nextInt(15);
            long[] a = stepByStep(s, g, n);
            check(a[0] == (long) (n + 1) * s + (long) g * n * (n + 1) / 2, "step by step read " + a[0]);
            check(a[1] == n + 1, "step by step calls " + a[1]);
            long[] b = plan(s, g, n);
            check(b[0] == 2L * s + (long) n * g, "plan read " + b[0]);
            check(b[1] == 2, "plan calls " + b[1]);
        }
        long[] pageLoop = stepByStep(2000, 500, 10);
        long[] pagePlan = plan(2000, 500, 10);
        check(pageLoop[0] == 49500 && pageLoop[1] == 11, "page step by step " + pageLoop[0]);
        check(pagePlan[0] == 9000 && pagePlan[1] == 2, "page plan " + pagePlan[0]);

        // 2. each failed step adds one planning call
        for (int trial = 0; trial < 300; trial++) {
            int n = 1 + r.nextInt(12);
            int failures = r.nextInt(5);
            // plan k holds the requests still to do; a failure at a random place sends it back for a new plan
            List<String> replies = new ArrayList<>();
            int left = n;
            for (int f = 0; f < failures; f++) {
                int at = r.nextInt(left + 1);
                StringBuilder p = new StringBuilder();
                for (int i = 0; i < at; i++) {
                    p.append(good(i)).append('\n');
                }
                p.append(BAD);
                replies.add(p.toString());
                left -= at;
            }
            StringBuilder p = new StringBuilder();
            for (int i = 0; i < left; i++) {
                p.append(i > 0 ? "\n" : "").append(good(i));
            }
            if (left > 0) {
                replies.add(p.toString());
            }
            reset();
            String out = PlanThenAct.planThenAct(scripted(replies, "Answer: done"), "t", tools("ok"), 100, 1000,
                    x -> x);
            int want = (left > 0 ? 2 : 1) + failures;
            check(out.equals("done"), "failure trial out " + out);
            check(calls == want, "calls " + calls + " want " + want + " with " + failures + " failures");
            check(ran.size() == n, "ran " + ran.size() + " of " + n);
        }

        // 3. seeded scripts against the list executor
        for (int trial = 0; trial < 2000; trial++) {
            List<String> replies = new ArrayList<>();
            int count = r.nextInt(6);
            for (int c = 0; c < count; c++) {
                if (r.nextInt(6) == 0) {
                    replies.add("Answer: a" + c);
                    continue;
                }
                StringBuilder p = new StringBuilder();
                int lines = 1 + r.nextInt(5);
                for (int i = 0; i < lines; i++) {
                    p.append(i > 0 ? "\n" : "").append(r.nextInt(4) == 0 ? BAD : good(r.nextInt(100)));
                }
                replies.add(p.toString());
            }
            int maxPlans = 1 + r.nextInt(5);
            int maxSteps = r.nextInt(12);
            Object[] want = lists(replies, maxPlans, maxSteps);
            reset();
            String out = PlanThenAct.planThenAct(scripted(replies, "Answer: end"), "t", tools("ok"), maxPlans,
                    maxSteps, x -> x);
            check(out.equals(want[0]), "script out " + out + " want " + want[0]);
            check(calls == (int) want[1], "script calls " + calls + " want " + want[1]);
            check(ran.equals(want[2]), "script tools " + ran + " want " + want[2]);
        }

        // 4. the limits
        reset();
        List<String> alwaysBad = new ArrayList<>();
        String outPlans = PlanThenAct.planThenAct(scripted(alwaysBad, BAD), "t", tools("ok"), 3, 1000, x -> x);
        check(outPlans.equals("stopped: plans") && calls == 3, "plans limit " + outPlans + " " + calls);
        reset();
        StringBuilder longPlan = new StringBuilder();
        for (int i = 0; i < 9; i++) {
            longPlan.append(i > 0 ? "\n" : "").append(good(i));
        }
        List<String> one = new ArrayList<>();
        one.add(longPlan.toString());
        String outSteps = PlanThenAct.planThenAct(scripted(one, "Answer: done"), "t", tools("ok"), 3, 4, x -> x);
        check(outSteps.equals("stopped: steps") && ran.size() == 4, "steps limit " + outSteps + " " + ran.size());

        // 5. a failure is seen when shrink empties the history
        reset();
        List<String> failThenOk = new ArrayList<>();
        failThenOk.add(good(1) + "\n" + BAD + "\n" + good(2));
        failThenOk.add(good(3));
        String outShrink = PlanThenAct.planThenAct(scripted(failThenOk, "Answer: done"), "t", tools("ok"), 5, 100,
                x -> "");
        check(outShrink.equals("done") && calls == 3, "shrink to nothing " + outShrink + " " + calls);
        check(ran.size() == 2 && ran.get(0).equals("t1") && ran.get(1).equals("t3"), "shrink ran " + ran);

        // 6. the variant that does not stop on an error differs
        reset();
        noStop(scripted(failThenOk, "Answer: done"), "t", tools("ok"), 5);
        check(ran.size() == 3 && ran.contains("t2"), "no-stop variant should run the step after the error");

        // 7. a wrong result that is not an error runs on
        reset();
        List<String> wrong = new ArrayList<>();
        wrong.add(good(1) + "\n" + good(2) + "\n" + good(3));
        String outWrong = PlanThenAct.planThenAct(scripted(wrong, "Answer: done"), "t", tools("42 (wrong)"), 5,
                100, x -> x);
        check(outWrong.equals("done") && calls == 2 && ran.size() == 3, "wrong result should not stop the plan");

        System.out.println("OK B-plan-then-act checks=" + checks);
        if (args.length > 0) {
            System.out.println("page: step by step read " + pageLoop[0] + " in " + pageLoop[1] + " calls; plan read "
                    + pagePlan[0] + " in " + pagePlan[1] + " calls");
        }
    }
}
