// V1 · 2026-12-23 16:23 CST
import atlas.StructuredOutput;
import atlas.ToolCall;
import atlas.ToolProtocol;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;
import java.util.function.Function;

// Model: the same tools called directly on the server's own map (B-tool-call with no agreement in between),
// against the same calls made through the listed local stand-ins; a counter on the wire counts messages.
// 1. Seeded tool sets and requests, good and bad: the result through the agreement equals the direct one.
// 2. One "list" message per connection, and exactly one message out per call that passes the local check.
// 3. Two tools with one local name are refused and the application's map is left as it was.
// 4. A server that changes its fields after the list was read: the old call returns an error.
// 5. The server checks again: a bad record sent straight to it runs nothing.
// 6. Field names the listing cannot carry are refused.
// 7. The count: m·n against m + n for m, n up to 12, and the page's 24 and 10. With one application the
//    agreement costs one more than wiring by hand (n + 1 against n): checked, so the claim is read for m, n >= 2.
// 8. Can fail: a calling side that forgets to name the tool gets errors where the agreement gets results.
// Not decided by code: whether a listing's words steer a model (the third "breaks when").
public class BkToolProtocol {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-tool-protocol " + what);
            System.exit(1);
        }
        checks++;
    }

    static int wire = 0;
    static int ran = 0;

    static String word(Random r, int len) {
        StringBuilder s = new StringBuilder();
        for (int i = 0; i < len; i++) {
            s.append((char) ('a' + r.nextInt(6)));
        }
        return s.toString();
    }

    static Map<String, ToolCall.Tool> randomTools(Random r) {
        Map<String, ToolCall.Tool> tools = new LinkedHashMap<>();
        int n = 1 + r.nextInt(5);
        for (int t = 0; t < n; t++) {
            String name = word(r, 1 + r.nextInt(3));
            int k = r.nextInt(4);
            Map<String, String> f = new LinkedHashMap<>();
            for (int i = 0; i < k; i++) {
                f.put(word(r, 1 + r.nextInt(3)), r.nextBoolean() ? "text" : "integer");
            }
            String[][] fields = new String[f.size()][];
            int i = 0;
            for (Map.Entry<String, String> e : f.entrySet()) {
                fields[i++] = new String[] {e.getKey(), e.getValue()};
            }
            String tag = name;
            tools.put(name, new ToolCall.Tool(fields, a -> {
                ran++;
                return tag + ":" + StructuredOutput.write(a);
            }));
        }
        return tools;
    }

    static Map<String, Object> randomArgs(Random r, String[][] fields) {
        Map<String, Object> a = new LinkedHashMap<>();
        for (String[] f : fields) {
            boolean right = r.nextInt(5) > 0;
            boolean text = f[1].equals("text") == right;
            a.put(f[0], text ? (Object) word(r, r.nextInt(4)) : (Object) (long) (r.nextInt(201) - 100));
        }
        if (r.nextInt(6) == 0 && !a.isEmpty()) {
            a.remove(a.keySet().iterator().next());
        }
        if (r.nextInt(6) == 0) {
            a.put("zz", 1L);
        }
        return a;
    }

    static Function<String, String> counted(Function<String, String> server) {
        return m -> {
            wire++;
            return server.apply(m);
        };
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        // 1 and 2: through the agreement against direct
        int good = 0;
        for (int trial = 0; trial < 2000; trial++) {
            Map<String, ToolCall.Tool> tools = randomTools(r);
            Map<String, ToolCall.Tool> app = new HashMap<>();
            wire = 0;
            ToolProtocol.connect(app, "s", counted(ToolProtocol.toolProtocol(tools)));
            check(wire == 1, "one list message per connection " + wire);
            check(app.size() == tools.size(), "every tool listed");
            for (int c = 0; c < 5; c++) {
                String name = (String) tools.keySet().toArray()[r.nextInt(tools.size())];
                Map<String, Object> a = randomArgs(r, tools.get(name).fields);
                Map<String, Object> direct = new LinkedHashMap<>(a);
                direct.put("tool", name);
                Map<String, Object> local = new LinkedHashMap<>(a);
                local.put("tool", "s." + name);
                String want = ToolCall.toolCall(StructuredOutput.write(direct), tools);
                wire = 0;
                String got = ToolCall.toolCall(StructuredOutput.write(local), app);
                check(got.equals(want), "through the agreement " + got + " direct " + want);
                if (!want.startsWith("error: ")) {
                    good++;
                    check(wire == 1, "one message out per call " + wire);
                } else {
                    check(wire == 0, "a call refused locally sends nothing " + wire);
                }
            }
        }
        check(good > 1000, "enough good calls " + good);

        // 3. two tools with one local name
        Map<String, ToolCall.Tool> one = new LinkedHashMap<>();
        one.put("add", new ToolCall.Tool(new String[][] {{"a", "integer"}}, a -> "1"));
        Map<String, ToolCall.Tool> app = new HashMap<>();
        ToolProtocol.connect(app, "m", ToolProtocol.toolProtocol(one));
        Map<String, ToolCall.Tool> other = new LinkedHashMap<>();
        other.put("sub", new ToolCall.Tool(new String[0][], a -> "2"));
        other.put("add", new ToolCall.Tool(new String[0][], a -> "3"));
        ToolCall.Tool before = app.get("m.add");
        boolean refused = false;
        try {
            ToolProtocol.connect(app, "m", ToolProtocol.toolProtocol(other));
        } catch (IllegalArgumentException e) {
            refused = true;
        }
        check(refused, "same local name refused");
        check(app.size() == 1 && app.get("m.add") == before, "map left as it was " + app.keySet());
        ToolProtocol.connect(app, "n", ToolProtocol.toolProtocol(other));
        check(app.size() == 3, "another prefix keeps them apart");

        // 4. the fields change after the list was read
        Map<String, ToolCall.Tool> moving = new LinkedHashMap<>();
        moving.put("f", new ToolCall.Tool(new String[][] {{"a", "integer"}}, a -> "ok"));
        Function<String, String> server = ToolProtocol.toolProtocol(moving);
        Map<String, ToolCall.Tool> app2 = new HashMap<>();
        ToolProtocol.connect(app2, "x", server);
        check(ToolCall.toolCall("{\"a\":5,\"tool\":\"x.f\"}", app2).equals("ok"), "call before the change");
        moving.put("f", new ToolCall.Tool(new String[][] {{"b", "text"}}, a -> "ok"));
        check(ToolCall.toolCall("{\"a\":5,\"tool\":\"x.f\"}", app2).startsWith("error: "), "old call after change");

        // 5. the server checks again
        ran = 0;
        Map<String, ToolCall.Tool> guarded = new LinkedHashMap<>();
        guarded.put("g", new ToolCall.Tool(new String[][] {{"n", "integer"}}, a -> {
            ran++;
            return "ran";
        }));
        String straight = ToolProtocol.toolProtocol(guarded).apply("{\"n\":\"five\",\"tool\":\"g\"}");
        check(straight.startsWith("error: ") && ran == 0, "server refuses a bad record " + straight);

        // 6. field names the listing cannot carry
        for (String bad : new String[] {"tool", "a:b", "a,b"}) {
            Map<String, ToolCall.Tool> t = new LinkedHashMap<>();
            t.put("h", new ToolCall.Tool(new String[][] {{bad, "text"}}, a -> ""));
            boolean no = false;
            try {
                ToolProtocol.toolProtocol(t).apply("list");
            } catch (IllegalArgumentException e) {
                no = true;
            }
            check(no, "field name " + bad + " refused");
        }

        // 7. the count
        for (int m = 1; m <= 12; m++) {
            for (int n = 1; n <= 12; n++) {
                int byHand = m * n;
                int agreed = m + n;
                if (m >= 2 && n >= 2) {
                    check(agreed <= byHand, "m+n <= m*n at " + m + "," + n);
                } else {
                    check(agreed == byHand + 1, "one side alone costs one more at " + m + "," + n);
                }
            }
        }
        check(4 * 6 == 24 && 4 + 6 == 10, "page counts");

        // 8. a calling side that forgets the tool's name
        Map<String, ToolCall.Tool> plain = new LinkedHashMap<>();
        plain.put("echo", new ToolCall.Tool(new String[][] {{"s", "text"}}, a -> (String) a.get("s")));
        Function<String, String> srv = ToolProtocol.toolProtocol(plain);
        ToolCall.Tool broken = new ToolCall.Tool(new String[][] {{"s", "text"}},
                a -> srv.apply(StructuredOutput.write(a)));
        Map<String, ToolCall.Tool> app3 = new HashMap<>();
        ToolProtocol.connect(app3, "e", srv);
        app3.put("e.broken", broken);
        check(ToolCall.toolCall("{\"s\":\"hi\",\"tool\":\"e.echo\"}", app3).equals("hi"), "agreement echoes");
        check(ToolCall.toolCall("{\"s\":\"hi\",\"tool\":\"e.broken\"}", app3).startsWith("error: "),
                "the broken side should fail");

        System.out.println("OK B-tool-protocol checks=" + checks);
        if (args.length > 0) {
            System.out.println("good calls " + good + " of 10000; 4 apps and 6 tools: 24 by hand, 10 agreed");
        }
    }
}
