<!-- V1 · 2026-12-23 16:29 CST -->
# PR-P7-001 · A request that code can run, or refuse

## The ask

A model is given one tool, add, whose two arguments a and b must be whole numbers. The model writes requests as text, and sometimes the text is wrong: a number written as a word in quotes, a missing argument, a tool that does not exist, or a friendly word before the record. Show which requests run, what the others return, and what it costs when the model must try again or read the tool list on every call.

## The walk

B-structured-output reads a reply strictly as one flat record and checks it against a schema: every field present, none extra, each of its type. B-tool-call stands on it: the model only names a tool and its arguments, and the program looks the tool up, checks the record, and is the only thing that acts. A request that fails any check runs nothing and returns a line that says why, so the model can read the reason on its next turn.

## The answer

```java
import atlas.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class RunOnlyWhatFits {
    public static void main(String[] args) {
        Map<String, ToolCall.Tool> tools = new LinkedHashMap<>();
        tools.put("add", new ToolCall.Tool(new String[][] {{"a", "integer"}, {"b", "integer"}},
                a -> String.valueOf((Long) a.get("a") + (Long) a.get("b"))));
        String[] requests = {
            "{\"tool\":\"add\",\"a\":2,\"b\":3}",
            "{\"tool\":\"add\",\"a\":\"2\",\"b\":3}",
            "{\"tool\":\"add\",\"a\":2}",
            "{\"tool\":\"sub\",\"a\":2,\"b\":3}",
            "Sure! {\"tool\":\"add\",\"a\":2,\"b\":3}",
        };
        for (String r : requests) {
            System.out.println(ToolCall.toolCall(r, tools));
        }
    }
}
```

The program prints 5 for the good request. The others print error: a must be integer, error: need exactly 2 fields, error: no tool named sub and error: expected { at 0. Nothing was added for any of them: the add function never saw a bad record.

Retries are the price of strictness. If a reply is a valid record with chance 0.9 and tries are independent, 1000 requests leave 100 without a valid record after one try (drill DR-P7-001) and 1 after three tries (drill DR-P7-002), at an expected 1.11 model calls a request (drill DR-P7-003). The lane drill DR-L7a-001 gives the same per request: 0.999 within three tries.

The tool list costs too. Twenty tools of 150 tokens each are 3000 tokens of descriptions on every call (drill DR-L7a-002), and 30000 over a ten-call task (drill DR-P7-004). That is a reason to offer the tools a task needs, not every tool there is.

Two cautions. A record that passes the schema can still be wrong: a well-formed add of the wrong numbers runs. And the error line goes back into the model's input, so it should say what was wrong in plain words and carry nothing the model should not act on.
