<!-- V2 · 2026-12-23 16:27 CST -->
# B-delegated-agents · Handing part of a task to another loop

Layer 7 · level 19 · keep or derive: DERIVE

## The pressure

A task in four parts of ten steps drags every page read for part one through all the calls of parts two, three and four.

## The block

**Picture.** A manager sends a colleague to check the archive. The colleague reads forty files and comes back with three lines.

**Rule.** `delegate(task) = run a new loop with an empty history, its own tools and limits; return only its answer, if it is short enough`. The parent sees one tool call and one result.

**Cost.** For k independent parts of n steps with returns of r tokens, k·(n·s + g·n(n−1)/2) + k·s + r·k(k−1)/2 input tokens, against one loop of k·n steps that grows with (k·n)².

**Breaks when.** the part needs a fact that the task text did not carry; parts depend on each other's details; the returned line is wrong and the parent cannot tell, since it never saw the steps; a child can delegate again without a limit on depth.

**Unlocks.** none yet.

## Logic, Fact and Story

**Logic** B-context-compaction shows that the history is the cost and the limit. B-plan-then-act gives a whole loop that takes a task as text and returns an answer, which is exactly the shape of a tool. Wrap the loop as a tool and its history is separate by construction: the parent gets the answer and none of the steps. The reading grows with the square of the steps in one history, so cutting one history into k shorter ones cuts the sum. The child gets a copy of its tools, without the delegate tool, so depth stops at one, and every gate on a tool stays on it. A child that stops at a limit returns an error, never a half answer.

**Fact** F-S2-018: AutoGen composes an application from agents that exchange messages, each backed by a model, a person, tools or a mix, as of 2026-12-23.

**Story** [label: documented] Wu and others presented it in 2023 [src: src-wu-2023].

## In numbers

With s = 2000 and g = 500, one loop of 40 steps reads 470000 input tokens (drill DR-L7b-009). Four parts of 10 steps returning 200 tokens each read 179200 with the parent (drill DR-L7b-010). Both counts take steps one at a time and leave out final calls.

## In code

Uses: `PlanThenAct`, `ContextCompaction`, `ToolCall`

```java
package atlas;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.ToIntFunction;

/** A tool whose work is another loop: it starts with an empty history and hands back one short answer. */
public class DelegatedAgents {
    /** childTools are copied here, so a delegate added to the caller's map later is not passed down. */
    public static ToolCall.Tool delegatedAgents(Function<String, String> model,
            Map<String, ToolCall.Tool> childTools, int maxPlans, int maxSteps, int keep,
            Function<String, String> summarise, ToIntFunction<String> count, int limit, int maxAnswer) {
        Map<String, ToolCall.Tool> tools = new LinkedHashMap<>(childTools);
        return new ToolCall.Tool(new String[][] {{"task", "text"}}, args -> {
            String answer = PlanThenAct.planThenAct(model, (String) args.get("task"), tools, maxPlans, maxSteps,
                    h -> ContextCompaction.contextCompaction(h, keep, summarise, count, limit, new String[0]));
            if (answer.startsWith("stopped: ")) {
                return "error: the part " + answer;
            }
            if (count.applyAsInt(answer) > maxAnswer) {
                return "error: the answer of the part is too long";
            }
            return answer;
        });
    }
}
```

## On the shelf

No NumPy or PyTorch name. On AWS: multi-agent collaboration in Amazon Bedrock Agents. See also aws/B-scatter-gather when the parts run side by side.

## Referee

`referee/BkDelegatedAgents.java` counts what parent and parts read call by call and matches the cost formula, sums 470000 and 179200 for the page, and checks that a part starts with only its task, that the parent sees one call and one answer, that depth stops at one, and that a stopped or long-winded part returns an error.
