// V1 · 2026-12-23 16:27 CST
import atlas.AgentLoop;
import atlas.DelegatedAgents;
import atlas.ToolCall;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;
import java.util.function.Function;

// Model: counting models for the parent and the parts (one character stands for one token, scaled down), with
// each part taking one step per call, so the reading is summed call by call; and plain sums for the page.
// 1. Measured: k parts of n steps read k(n s + g n(n-1)/2) and the parent k s + r k(k-1)/2, final calls left out,
//    r being what one delegate step adds to the parent's history (its call line and its answer).
// 2. One loop of k n steps reads k n s + g k n(k n - 1)/2; the page's sums give 470000 and 179200.
// 3. A part starts with an empty history: its first input is only its own task.
// 4. The parent sees one call and one result: none of a part's steps reaches its history.
// 5. Depth stops at one: a delegate added to the caller's map after the tool was made is unknown to the part.
// 6. A part that stops at a limit, or answers too long, returns an error and never a half answer.
// 7. Can fail: a part that carried the parent's history would read more than the measured sum.
public class BkDelegatedAgents {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-delegated-agents " + what);
            System.exit(1);
        }
        checks++;
    }

    static long childRead = 0;
    static long parentRead = 0;
    static String firstChildInput = null;

    static int steps(String in) {
        int c = 0;
        for (int i = in.indexOf("call: "); i >= 0; i = in.indexOf("call: ", i + 1)) {
            c++;
        }
        return c;
    }

    static String xs(int n) {
        return "x".repeat(Math.max(0, n));
    }

    /** A request whose step adds exactly g characters with the result "ok". */
    static String request(int g) {
        String head = "{\"tool\":\"pad\",\"k\":\"";
        return head + xs(g - 18 - head.length() - 2) + "\"}";
    }

    static Map<String, ToolCall.Tool> padTools() {
        Map<String, ToolCall.Tool> t = new LinkedHashMap<>();
        t.put("pad", new ToolCall.Tool(new String[][] {{"k", "text"}}, a -> "ok"));
        return t;
    }

    /** A part that takes one step per call until n are done, then answers. */
    static Function<String, String> child(int n, int g) {
        return in -> {
            int done = steps(in);
            if (firstChildInput == null) {
                firstChildInput = in;
            }
            if (done < n) {
                childRead += in.length();
                return request(g);
            }
            return "Answer: a" + in.charAt(6);
        };
    }

    static ToolCall.Tool delegate(Function<String, String> model, Map<String, ToolCall.Tool> tools, int n,
            int maxAnswer) {
        return DelegatedAgents.delegatedAgents(model, tools, n + 2, n + 1, 1000, h -> h, String::length,
                Integer.MAX_VALUE, maxAnswer);
    }

    static String partTask(int j, int s) {
        return j + xs(s - 7 - 1);
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int trial = 0; trial < 200; trial++) {
            int s = 40 + r.nextInt(100);
            int g = 40 + r.nextInt(100);
            int n = 1 + r.nextInt(8);
            int k = 1 + r.nextInt(6);
            childRead = 0;
            parentRead = 0;
            Map<String, ToolCall.Tool> parentTools = new HashMap<>();
            parentTools.put("delegate", delegate(child(n, g), padTools(), n, 100));
            Function<String, String> parent = in -> {
                int done = steps(in);
                if (done < k) {
                    parentRead += in.length();
                    return "{\"task\":\"" + partTask(done, s) + "\",\"tool\":\"delegate\"}";
                }
                return "final: done";
            };
            String out = AgentLoop.agentLoop(parent, xs(s - 7), parentTools);
            check(out.equals("done"), "parent ends");
            String req = "{\"task\":\"" + partTask(0, s) + "\",\"tool\":\"delegate\"}";
            int step = ("call: " + req + "\nresult: a0\n").length();
            check(childRead == (long) k * ((long) n * s + (long) g * n * (n - 1) / 2), "parts read " + childRead);
            check(parentRead == (long) k * s + (long) step * k * (k - 1) / 2, "parent read " + parentRead);
            // one loop of k n steps
            long one = 0;
            for (int j = 0; j < k * n; j++) {
                one += s + (long) j * g;
            }
            check(one == (long) k * n * s + (long) g * k * n * (k * n - 1) / 2, "one loop sum");
            // 7. a part that carried the parent's history reads more whenever the parent has any
            long carried = 0;
            for (int j = 0; j < k; j++) {
                for (int i = 0; i < n; i++) {
                    carried += s + (long) j * step + (long) i * g;
                }
            }
            if (k > 1) {
                check(carried > childRead, "carrying the parent's history should cost more");
            }
        }

        // 2. the page's sums
        long loop40 = 0;
        for (int j = 0; j < 40; j++) {
            loop40 += 2000 + 500L * j;
        }
        long parts = 0;
        for (int p = 0; p < 4; p++) {
            for (int j = 0; j < 10; j++) {
                parts += 2000 + 500L * j;
            }
            parts += 2000 + 200L * p;
        }
        check(loop40 == 470000, "page one loop " + loop40);
        check(parts == 179200, "page four parts " + parts);

        // 3 and 4: an empty start, and nothing of the part's steps reaches the parent
        firstChildInput = null;
        Map<String, ToolCall.Tool> pt = new HashMap<>();
        pt.put("delegate", delegate(child(3, 60), padTools(), 3, 100));
        String[] parentHistory = {""};
        Function<String, String> parent = in -> {
            parentHistory[0] = in;
            return steps(in) < 1 ? "{\"task\":\"7look\",\"tool\":\"delegate\"}" : "final: done";
        };
        AgentLoop.agentLoop(parent, "big task", pt);
        check(firstChildInput.equals("task: 7look\n"), "part starts empty " + firstChildInput);
        check(steps(parentHistory[0]) == 1 && !parentHistory[0].contains("pad"), "parent sees one call");
        check(parentHistory[0].endsWith("result: a7\n"), "parent gets the answer " + parentHistory[0]);

        // 5. depth stops at one
        Map<String, ToolCall.Tool> shared = new LinkedHashMap<>(padTools());
        String[] childSaw = {null};
        Function<String, String> nested = in -> {
            if (steps(in) == 0) {
                return "{\"task\":\"again\",\"tool\":\"delegate\"}";
            }
            childSaw[0] = in;
            return "Answer: stop";
        };
        ToolCall.Tool d = DelegatedAgents.delegatedAgents(nested, shared, 3, 3, 1000, h -> h, String::length,
                Integer.MAX_VALUE, 100);
        shared.put("delegate", d);
        String res = d.run.apply(new LinkedHashMap<>(Map.of("task", "start")));
        check(res.equals("stop") && childSaw[0].contains("result: error: no tool named delegate"), "depth one");

        // 6. limits and long answers
        ToolCall.Tool endless = DelegatedAgents.delegatedAgents(in -> request(60), padTools(), 5, 3, 1000, h -> h,
                String::length, Integer.MAX_VALUE, 100);
        String e1 = endless.run.apply(new LinkedHashMap<>(Map.of("task", "t")));
        check(e1.equals("error: the part stopped: steps"), "stopped part " + e1);
        ToolCall.Tool wordy = DelegatedAgents.delegatedAgents(in -> "Answer: " + xs(50), padTools(), 2, 3, 1000,
                h -> h, String::length, Integer.MAX_VALUE, 20);
        String e2 = wordy.run.apply(new LinkedHashMap<>(Map.of("task", "t")));
        check(e2.equals("error: the answer of the part is too long"), "long answer " + e2);

        System.out.println("OK B-delegated-agents checks=" + checks);
        if (args.length > 0) {
            System.out.println("page: one loop of 40 reads " + loop40 + ", four parts with the parent " + parts);
        }
    }
}
