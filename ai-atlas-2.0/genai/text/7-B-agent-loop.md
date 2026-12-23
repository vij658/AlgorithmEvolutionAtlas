<!-- V1 · 2026-12-23 15:45 CST -->
# B-agent-loop · Act, observe, decide again

Layer 7 · level 13 · keep or derive: KEEP

## The pressure

"Find the order, check its status, then write the reply" takes three calls, and the second cannot be written before the first has answered. One request and one result are not enough.

## The block

**Picture.** A cook who tastes. Do one thing, look at the result, decide the next thing, and stop when the dish is done. The notes of everything so far lie on the bench and are read again each time.

**Rule.** `history = empty; repeat: r = model(task + history); if r is final: return it; else history += r + run(r)`.

**Cost.** n steps make n model calls. Call i reads s + i·g tokens (i from 0, s the starting prompt, g added per step), so the total read grows as n².

**Breaks when.** the model never says final, or repeats one failing call: nothing here stops it. Also when a tool result contains instructions and the model follows them.

**Unlocks.** B-step-budget, B-repeat-safe-action, B-approval-gate, B-multi-step-success, B-plan-then-act, B-check-and-retry, B-context-compaction, B-prompt-injection.

## Logic, Fact and Story

**Logic** The model keeps nothing between calls, so whatever it should know must be in the sequence: the loop's memory is the history string. A-flat-input gives the warning that comes with it. Task, requests and results arrive as one sequence. This class escapes line breaks so that a result cannot write a line that looks like a call, but that mark does not force the model to treat the result as data.

**Fact** F-S2-012: ReAct has a model alternate written reasoning with actions such as Wikipedia lookups, as of 2026-12-23.

**Story** [label: documented] Yao and others reported in 2022 that this raised success on two interactive task sets [src: src-yao-2022].

## In numbers

With s = 2000 and g = 500, ten steps read 42500 input tokens in all (drill DR-L7a-003), though the last call alone reads 6500.

## In code

Uses: `ToolCall`, `FlatInput`

```java
package atlas;

import java.util.Map;
import java.util.function.Function;

/** Ask, run what was asked, append what happened, ask again. */
public class AgentLoop {
    /** The model reads the task and everything so far as one sequence. */
    public static String decide(Function<String, String> model, String task, String history) {
        return FlatInput.flatInput(model, "task: " + oneLine(task) + "\n", history);
    }

    /** Runs the request and adds both lines. A result cannot start a line of its own. */
    public static String observe(String history, String request, Map<String, ToolCall.Tool> tools) {
        String result = ToolCall.toolCall(request, tools);
        return history + "call: " + oneLine(request) + "\nresult: " + oneLine(result) + "\n";
    }

    private static String oneLine(String s) {
        return s.replace("\r", "\\r").replace("\n", "\\n");
    }

    /** Ends only when the model writes "final: ..."; B-step-budget is what makes it end regardless. */
    public static String agentLoop(Function<String, String> model, String task, Map<String, ToolCall.Tool> tools) {
        String history = "";
        while (true) {
            String reply = decide(model, task, history);
            if (reply.startsWith("final: ")) {
                return reply.substring(7);
            }
            history = observe(history, reply, tools);
        }
    }
}
```

## On the shelf

No NumPy or PyTorch name; it is a while loop. On AWS: Amazon Bedrock Agents, Amazon Bedrock AgentCore.

## Referee

none: cited
