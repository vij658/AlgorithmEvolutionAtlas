<!-- V2 · 2026-12-23 16:23 CST -->
# B-plan-then-act · Writing a plan first

Layer 7 · level 14 · keep or derive: DERIVE

## The pressure

A ten step task run one step at a time calls the model eleven times and reads the growing history each time. It can also drift: each call chooses only the next move.

## The block

**Picture.** A shopping list written before leaving home. You walk the aisles in order and stop to rethink only when the shelf is empty.

**Rule.** `p = model(task + history); for each request in p: history += request + result; on an error: ask for a new p; p = "Answer: a" ends it`.

**Cost.** With no surprise, 2 model calls reading 2s + n·g tokens, against n + 1 calls reading (n+1)·s + g·n(n+1)/2 step by step (s starting prompt, g added per step, n steps). Each failed step adds one planning call.

**Breaks when.** a later request needs a value that only an earlier result holds, so it cannot be written in advance; a step succeeds with a wrong or surprising result that is not marked as an error, and the plan runs on.

**Unlocks.** B-delegated-agents.

## Logic, Fact and Story

**Logic** Two needs give it. B-worked-steps: writing the steps before the answer gives the model room to work them out, and marks where the answer starts. B-agent-loop: running a request and appending its result needs no model call by itself. So when the requests are known in advance, one call can write them all. The price is that no result is read before the next step starts. This version calls the model again only on an error, which keeps the saving while the plan holds. The two limits are in the code because a plan that fails can be written again without end.

**Fact** F-S2-015: plan-and-solve prompting has the model first divide a task into parts and then work through them in order, to reduce skipped steps, as of 2026-12-23.

**Story** [label: documented] Wang and others proposed it in 2023 for reasoning questions, without tools [src: src-wang-2023].

## In numbers

With s = 2000, g = 500 and ten steps, step by step reads 49500 input tokens (drill DR-L7b-002) and a plan that holds reads 9000 (drill DR-L7b-003).

## In code

Uses: `AgentLoop`, `ToolCall`, `WorkedSteps`

```java
package atlas;

import java.util.Map;
import java.util.function.Function;
import java.util.function.UnaryOperator;

/** Ask for all the requests at once, run them in order, and ask again only when one fails. */
public class PlanThenAct {
    /**
     * A reply is either "Answer: ..." or a plan with one request per line. shrink is applied to the history
     * after each step (x -> x keeps everything). Ends with "stopped: ..." when a limit is reached.
     */
    public static String planThenAct(Function<String, String> model, String task,
            Map<String, ToolCall.Tool> tools, int maxPlans, int maxSteps, UnaryOperator<String> shrink) {
        String history = "";
        int steps = 0;
        for (int plan = 0; plan < maxPlans; plan++) {
            String reply = AgentLoop.decide(model, task, history);
            if (reply.startsWith(WorkedSteps.MARK)) {
                return WorkedSteps.result(reply);
            }
            for (String request : reply.split("\n")) {
                if (steps++ >= maxSteps) {
                    return "stopped: steps";
                }
                history = AgentLoop.observe(history, request, tools);
                boolean failed = history.startsWith("result: error: ",
                        history.lastIndexOf("\nresult: ") + 1);
                history = shrink.apply(history);
                if (failed) {
                    break;
                }
            }
        }
        return "stopped: plans";
    }
}
```

## On the shelf

No NumPy or PyTorch name. On AWS: Amazon Bedrock Agents, AWS Step Functions when the plan is fixed by a person.

## Referee

`referee/BkPlanThenAct.java` counts every character a scripted model reads: step by step costs (n+1)s + g·n(n+1)/2 in n+1 calls, a plan that holds 2s + n·g in 2, giving 49500 and 9000. Each failed step adds one call; both limits stop it; a variant ignoring errors differs; a wrong result that is not an error runs on.
