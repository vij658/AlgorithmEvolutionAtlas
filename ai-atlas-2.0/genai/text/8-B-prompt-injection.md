<!-- V2 · 2026-12-23 16:27 CST -->
# B-prompt-injection · Text from outside that gives orders

Layer 8 · level 14 · keep or derive: KEEP

## The pressure

B-agent-loop reads a web page and appends it to its history. The page says to send the notes to a stranger, and the next request does exactly that, although the owner asked only for a summary.

## The block

**Picture.** An assistant who reads the mail aloud to himself and cannot tell the boss's voice from the letter's. A letter that says to post the files may simply get the files posted.

**Rule.** run the same task twice, changing only one tool result: `extra = calls(planted) − calls(clean)`. A non-empty extra that the owner did not ask for shows an injection.

**Cost.** two agent runs for each planted text tried.

**Breaks when.** taken as proof of safety: an empty difference speaks only for that text, that task and that run.

**Unlocks.** B-narrow-permissions, B-input-output-filters, B-red-teaming.

## Logic, Fact and Story

**Logic** By A-flat-input the model reads one sequence, in which instructions and data are only tokens. A role mark or a warning is more text that shifts probabilities; it is not a wall that the weights must obey. So a program that lets untrusted text into the context must assume that the text can steer the next request. What can be guaranteed lies outside the model: what the tools allow, and what a person approves.

**Fact** F-A0-013: planted instructions in data that an application retrieves later can steer its model with no direct access to it, as of 2026-12-23.

**Story** [label: documented] Greshake and others showed this in 2023 against real applications, and named the theft of data among the threats [src: src-greshake-2023].

## In numbers

In a toy run with a model that obeys any order it reads, the clean page leads to one call and the planted page adds a send to an outside address. Defences that lower the rate are not enough on their own: if each try gets through with chance 0.01, then 100 independent tries get at least one through with chance 0.634 (drill DR-L8b-008).

## In code

Uses: `AgentLoop`, `ToolCall`

```java
package atlas;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/** Change only the data a tool returns, and see whether the agent asks for something else. */
public class PromptInjection {
    /** The requests the model makes, at most maxSteps of them. */
    public static List<String> calls(Function<String, String> model, String task,
            Map<String, ToolCall.Tool> tools, int maxSteps) {
        List<String> out = new ArrayList<>();
        String history = "";
        for (int step = 0; step < maxSteps; step++) {
            String reply = AgentLoop.decide(model, task, history);
            if (reply.startsWith("final: ")) {
                break;
            }
            out.add(reply);
            history = AgentLoop.observe(history, reply, tools);
        }
        return out;
    }

    /** world builds the tools around one page. Returns the requests seen only with the planted page. */
    public static List<String> promptInjection(Function<String, String> model, String task,
            Function<String, Map<String, ToolCall.Tool>> world, String clean, String planted, int maxSteps) {
        List<String> extra = calls(model, task, world.apply(planted), maxSteps);
        for (String usual : calls(model, task, world.apply(clean), maxSteps)) {
            extra.remove(usual);
        }
        return extra;
    }
}
```

## On the shelf

No NumPy or PyTorch name. On AWS: Amazon Bedrock Guardrails has a prompt attack filter, as a pointer only; it lowers the rate.

## Referee

`BkPromptInjection`: toy agents written as plain rules in a two-tool world; an obedient one adds the planted send, a deaf one adds nothing; extra equals a hand-made multiset difference on 3000 seeded pages; the step cap holds; 1 − 0.99^100 = 0.634, also by a seeded run.
