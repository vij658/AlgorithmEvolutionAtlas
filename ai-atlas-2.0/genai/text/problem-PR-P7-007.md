<!-- V1 · 2026-12-23 16:29 CST -->
# PR-P7-007 · Four apps and six tools

## The ask

A team has applications that each want to use the same tools. Wired one by one, every pairing is built separately. Serve two tools, read and count, through one agreement on how tools are listed and called; connect one application to them under the prefix files; call both; and show what happens when the same tools are connected twice under the same names. Count the adapters both ways.

## The walk

B-tool-protocol stands on B-tool-call. The serving side answers two messages: list, which returns one record per tool with its name and fields, and a record with a tool name, which it runs. The calling side asks for the list once and turns each listed tool into a local tool named prefix.name that forwards its record to the server.

## The answer

```java
import atlas.*;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

public class OneAgreement {
    public static void main(String[] args) {
        Map<String, ToolCall.Tool> served = new LinkedHashMap<>();
        served.put("read", new ToolCall.Tool(new String[][] {{"path", "text"}}, a -> "the text of " + a.get("path")));
        served.put("count", new ToolCall.Tool(new String[][] {{"text", "text"}},
                a -> String.valueOf(((String) a.get("text")).trim().split("\\s+").length)));
        Function<String, String> server = ToolProtocol.toolProtocol(served);
        System.out.print(server.apply("list"));

        Map<String, ToolCall.Tool> mine = new LinkedHashMap<>();
        ToolProtocol.connect(mine, "files", server);
        System.out.println(mine.keySet());
        System.out.println(ToolCall.toolCall("{\"tool\":\"files.count\",\"text\":\"one two three\"}", mine));
        System.out.println(ToolCall.toolCall("{\"tool\":\"files.read\",\"path\":\"notes.txt\"}", mine));
        try {
            ToolProtocol.connect(mine, "files", server);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }
}
```

The list is two records, {"fields":"path:text","name":"read"} and {"fields":"text:text","name":"count"}. After connecting, the caller has files.read and files.count. Counting the words of one two three returns 3, and reading notes.txt returns the server's text. Connecting again under the same prefix is refused with two tools named files.read, so one name never means two tools.

The count of adapters is the reason for the agreement. Four applications and six tools wired by hand need 24 adapters (drill DR-L7b-007); through one agreement, each side is written once, 10 (drill DR-L7b-008). With ten applications and thirty tools it is 300 against 40 (drills DR-P7-020 and DR-P7-021).

One cost does not go away. Listing all thirty tools in the model's input, at 150 tokens each, is 4500 tokens on every call (drill DR-P7-022). So an application connects many tools but shows the model only the ones a task needs.

The agreement does not make a tool safe. A connected server's tool descriptions are text that ends up in the model's input, so they are data to check, and a tool that acts still needs the gate and the keys of PR-P7-004.
