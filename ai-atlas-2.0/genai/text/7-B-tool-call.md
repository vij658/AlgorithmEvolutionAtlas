<!-- V1 · 2026-12-23 15:45 CST -->
# B-tool-call · The model asks a program to act

Layer 7 · level 12 · keep or derive: KEEP

## The pressure

Ask for 4815 + 2907 and the model produces likely digits, not a computed sum. Ask what is in stock today and it can only guess: its weights were fixed before today. It needs something that computes and looks up.

## The block

**Picture.** A customer at a counter fills in a slip: which service, with what details. The clerk checks the slip and does the work. The customer never goes behind the counter.

**Rule.** `request = {tool, arguments}; if tool is in the list and arguments match its schema: result = run(arguments) else result = "error: ..."`. The model writes request; only the program runs anything.

**Cost.** One structured answer per call, plus the time of the tool. Every tool description is part of the prompt, so it is read on every call.

**Breaks when.** the request is well formed but wrong, such as the right tool with another customer's number. The schema passes it. Access must be decided by the program from who is asking, not from what the model wrote.

**Unlocks.** B-agent-loop, B-tool-protocol.

## Logic, Fact and Story

**Logic** Nothing here executes text. The name is looked up in a map the programmer filled, so an unknown name can do nothing, and arguments of the wrong type never reach the function. An error goes back as ordinary text, which lets a later step correct itself. The list of tools is therefore the full list of what the model can cause.

**Fact** F-S2-011: in Toolformer a model learned from a few demonstrations when to call a calculator, a search engine or a calendar, as of 2026-12-23.

**Story** [label: documented] Schick and others reported in 2023 that the model also learned how to use what the call returned [src: src-schick-2023].

## In numbers

`{"tool":"add","a":4815,"b":2907}` returns 7722. The request `{"tool":"drop"}` returns an error and runs nothing. With 20 tools of 150 tokens of description each, every call reads 3000 tokens before the question (drill DR-L7a-002).

## In code

Uses: `StructuredOutput`

```java
package atlas;

import java.util.Map;
import java.util.function.Function;

/** The model only writes a request; the program checks it and does the work. */
public class ToolCall {
    /** fields are the schema of the arguments; run is the only code that acts. */
    public static final class Tool {
        public final String[][] fields;
        public final Function<Map<String, Object>, String> run;

        public Tool(String[][] fields, Function<Map<String, Object>, String> run) {
            this.fields = fields;
            this.run = run;
        }
    }

    /** request is a record such as {"tool":"add","a":2,"b":3}. A bad one runs nothing and returns why. */
    public static String toolCall(String request, Map<String, Tool> tools) {
        try {
            Map<String, Object> args = StructuredOutput.parse(request);
            Object name = args.remove("tool");
            Tool tool = tools.get(name);
            if (tool == null) {
                return "error: no tool named " + name;
            }
            StructuredOutput.check(args, tool.fields);
            return tool.run.apply(args);
        } catch (RuntimeException e) {
            return "error: " + e.getMessage();
        }
    }
}
```

## On the shelf

No NumPy or PyTorch name. On AWS: tool use in the Amazon Bedrock Converse API, AWS Lambda for the functions.

## Referee

none: cited
