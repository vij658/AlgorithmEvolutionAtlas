// V1 · 2026-12-23 16:04 CST
package atlas;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

/** Two messages are the whole agreement: "list" says what there is, a record with "tool" calls it. */
public class ToolProtocol {
    /** The serving side, written once per set of tools. */
    public static Function<String, String> toolProtocol(Map<String, ToolCall.Tool> tools) {
        return message -> message.equals("list") ? list(tools) : ToolCall.toolCall(message, tools);
    }

    private static String list(Map<String, ToolCall.Tool> tools) {
        StringBuilder out = new StringBuilder();
        tools.forEach((name, tool) -> {
            StringBuilder fields = new StringBuilder();
            for (String[] f : tool.fields) {
                if (f[0].equals("tool") || f[0].contains(":") || f[0].contains(",")) {
                    throw new IllegalArgumentException("field name not allowed: " + f[0]);
                }
                fields.append(fields.length() > 0 ? "," : "").append(f[0]).append(':').append(f[1]);
            }
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("name", name);
            row.put("fields", fields.toString());
            out.append(StructuredOutput.write(row)).append('\n');
        });
        return out.toString();
    }

    /** The calling side, written once per application: each listed tool becomes a local one, "prefix.name". */
    public static void connect(Map<String, ToolCall.Tool> into, String prefix, Function<String, String> server) {
        Map<String, ToolCall.Tool> found = new LinkedHashMap<>();
        for (String line : server.apply("list").split("\n")) {
            if (line.isEmpty()) {
                continue;
            }
            Map<String, Object> row = StructuredOutput.parse(line);
            StructuredOutput.check(row, new String[][] {{"name", "text"}, {"fields", "text"}});
            String name = (String) row.get("name");
            String listed = (String) row.get("fields");
            String[] parts = listed.isEmpty() ? new String[0] : listed.split(",");
            String[][] fields = new String[parts.length][];
            for (int i = 0; i < parts.length; i++) {
                fields[i] = parts[i].split(":");
            }
            ToolCall.Tool local = new ToolCall.Tool(fields, args -> {
                Map<String, Object> request = new LinkedHashMap<>(args);
                request.put("tool", name);
                return server.apply(StructuredOutput.write(request));
            });
            String as = prefix + "." + name;
            if (into.containsKey(as) || found.put(as, local) != null) {
                throw new IllegalArgumentException("two tools named " + as);
            }
        }
        into.putAll(found);
    }
}
