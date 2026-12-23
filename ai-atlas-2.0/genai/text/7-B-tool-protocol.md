<!-- V2 · 2026-12-23 16:23 CST -->
# B-tool-protocol · One way to describe and call tools

Layer 7 · level 13 · keep or derive: DERIVE

## The pressure

Four applications and six tools, each pair wired by hand, make 24 pieces of glue. A new tool means touching all four applications again.

## The block

**Picture.** Wall sockets. Every appliance has one kind of plug and every wall one kind of socket, so nobody rewires the house for a new kettle.

**Rule.** `list → {name, fields} per tool;  call {tool, arguments} → result text`. A server holds the tools; an application reads the list once and makes a local stand-in for each, named prefix.name, whose run sends the call to the server.

**Cost.** m applications and n tools need m + n adapters instead of m · n. One listing exchange per connection, and one message out and one back per call. Every listed tool still adds its description to the prompt.

**Breaks when.** two servers give a tool the same local name; a server changes its fields after the list was read, so calls built from the old list return an error; a listing comes from a server nobody trusts and its words steer the model.

**Unlocks.** none yet.

## Logic, Fact and Story

**Logic** This follows from B-tool-call. A call there is already data: a name and checked arguments. The only things tied to one program are the list of names and the way the data reaches the function. Put both behind two messages and either side can be replaced. Counting gives the saving: each application learns the agreement once and each tool is wrapped once. The server checks the arguments again, because it cannot know who sent them. The agreement says nothing about who may call: that stays in the program.

**Fact** F-S2-035: the Model Context Protocol links host applications, clients and servers by JSON-RPC 2.0 messages, and lets servers offer tools, resources and prompts, as of 2026-12-23.

**Story** [label: documented] The protocol's specification credits the idea to the Language Server Protocol, which did the same between editors and languages [src: src-mcp-2026].

## In numbers

With 4 applications and 6 tools, hand wiring needs 24 adapters (drill DR-L7b-007) and one agreement needs 10 (drill DR-L7b-008).

## In code

Uses: `ToolCall`, `StructuredOutput`

```java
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
```

## On the shelf

No NumPy or PyTorch name. On AWS: Amazon Bedrock AgentCore Gateway. See also aws/B-serialization-framing for how messages are cut apart on a wire.

## Referee

`referee/BkToolProtocol.java` calls seeded tools both directly and through the listed stand-ins and gets the same results, counts one list message per connection and one message per call, refuses clashing names, gets an error after a server changes its fields, and counts 24 against 10. With one application the agreement costs one more.
