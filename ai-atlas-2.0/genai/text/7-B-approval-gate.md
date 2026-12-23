<!-- V1 · 2026-12-23 15:45 CST -->
# B-approval-gate · Asking a person before harm

Layer 7 · level 14 · keep or derive: KEEP

## The pressure

A wrong search can be run again. A deleted record, a sent mail or a paid invoice cannot be taken back, and the loop will do any of them as readily as a search.

## The block

**Picture.** A second key on a launch panel. Harmless switches work at once. The dangerous ones stay locked until a person reads exactly what is about to happen and turns the key.

**Rule.** `run(args): if harmful(args) and not ask(name + args): refuse; else act(args)`. harmful is code; the text shown is built from the same args that act receives.

**Cost.** One person's attention and waiting time for each gated call.

**Breaks when.** harmful misses a dangerous case; or the person is shown the model's summary and not the arguments; or so many questions arrive that yes becomes a reflex.

**Unlocks.** B-narrow-permissions.

## Logic, Fact and Story

**Logic** The check sits in the program between the request and the function, so no wording in the input can skip it. The arguments are copied, made read-only, shown in one fixed spelling and then used, so what was approved is what runs. A refusal returns to the loop as a result. Which calls are harmful must be decided by rule, such as by tool or by amount, never by asking the model whether its own action is safe.

**Fact** F-S2-036: the Model Context Protocol asks a host to get the user's explicit consent before any tool is invoked, as of 2026-12-23.

**Story** [label: documented] The same specification says tool descriptions are to be treated as untrusted unless the server is trusted [src: src-mcp-2026].

## In numbers

A refused call shows `send {"to":"bo"}` to the person, returns an error and sends nothing. If an agent makes 500 actions a day and 4 in 100 are gated, a person answers 20 questions a day (drill DR-L7a-006).

## In code

Uses: `ToolCall`, `StructuredOutput`

```java
package atlas;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Predicate;

/** A tool that asks a person before it acts, showing the very arguments it will act on. */
public class ApprovalGate {
    /** harmful decides in code which calls need a person; ask returns true only for a clear yes. */
    public static ToolCall.Tool approvalGate(String name, ToolCall.Tool tool,
            Predicate<Map<String, Object>> harmful, Predicate<String> ask) {
        return new ToolCall.Tool(tool.fields, args -> {
            Map<String, Object> frozen = Collections.unmodifiableMap(new LinkedHashMap<>(args));
            if (harmful.test(frozen)) {
                String shown = name + " " + StructuredOutput.write(frozen);
                if (!ask.test(shown)) {
                    return "error: not approved: " + shown;
                }
            }
            return tool.run.apply(frozen);
        });
    }
}
```

## On the shelf

No NumPy or PyTorch name. On AWS: user confirmation in Amazon Bedrock Agents, AWS Step Functions waiting for a task token.

## Referee

none: cited
