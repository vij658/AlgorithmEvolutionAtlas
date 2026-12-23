<!-- V1 · 2026-12-23 16:29 CST -->
# PR-P7-008 · Hand a part to a helper loop

## The ask

A large task falls into parts that do not need each other's details. Give each part to a helper that starts with an empty history, works with its own tools and limits, and hands back only a short answer. Show a part that answers, one whose answer is too long, and one that never settles. Then count the input tokens of four parts of ten steps against one loop of forty.

## The walk

B-delegated-agents makes a helper look like one more tool. Its work is B-plan-then-act on the part's task with a copy of the child tools, and its history is kept short by B-context-compaction. The caller sees only the final answer, capped in length; a helper that stops on a limit returns an error line instead of a partial answer.

## The answer

```java
import atlas.*;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

public class HandAPart {
    public static void main(String[] args) {
        Map<String, ToolCall.Tool> childTools = new LinkedHashMap<>();
        childTools.put("length", new ToolCall.Tool(new String[][] {{"word", "text"}},
                a -> String.valueOf(((String) a.get("word")).length())));
        // the helper's model sees only its own task and its own steps
        Function<String, String> child = input -> {
            String task = input.substring(6, input.indexOf('\n'));
            if (task.startsWith("stuck")) {
                return "{\"tool\":\"length\"}";
            }
            if (!input.contains("result: ")) {
                return "{\"tool\":\"length\",\"word\":\"" + task.substring(task.lastIndexOf(' ') + 1) + "\"}";
            }
            String r = input.substring(input.lastIndexOf("result: ") + 8).trim();
            return task.startsWith("essay") ? "Answer: " + "a long reply ".repeat(10) + r : "Answer: " + r;
        };
        Map<String, ToolCall.Tool> tools = new LinkedHashMap<>();
        tools.put("part", DelegatedAgents.delegatedAgents(child, childTools, 2, 4, 2, old -> "earlier steps",
                String::length, 400, 20));
        System.out.println(ToolCall.toolCall("{\"tool\":\"part\",\"task\":\"length of apple\"}", tools));
        System.out.println(ToolCall.toolCall("{\"tool\":\"part\",\"task\":\"essay on apple\"}", tools));
        System.out.println(ToolCall.toolCall("{\"tool\":\"part\",\"task\":\"stuck on apple\"}", tools));
    }
}
```

The first part asks the length of apple, and the caller gets back 5 and nothing of the helper's steps. The essay part writes an answer longer than the cap of 20 characters, and the caller gets error: the answer of the part is too long. The stuck part keeps sending a request with no word, every plan fails, and after two plans the caller gets error: the part stopped: plans.

The saving is input. With 2000 tokens of task and tools and 500 per step, one loop of forty steps reads 470000 input tokens (drill DR-L7b-009), and its fortieth call alone reads 21500 (drill DR-P7-006). Four parts of ten steps with answers of 200 tokens read 179200 (drill DR-L7b-010), a saving of 290800 (drill DR-P7-023), and no single call reads more than 6500 (drill DR-P7-024).

The cost is what the helper cannot see. A part that needed a detail from another part does not have it, and a short answer can hide a mistake that the long history would have shown. So the parts are cut where they truly do not depend on each other, and the caller checks the answers it gets back.
