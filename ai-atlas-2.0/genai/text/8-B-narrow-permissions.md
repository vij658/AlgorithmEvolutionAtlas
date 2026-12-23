<!-- V2 · 2026-12-23 16:32 CST -->
# B-narrow-permissions · Giving tools no more power than needed

Layer 8 · level 15 · keep or derive: KEEP

## The pressure

B-prompt-injection cannot be ruled out, yet the agent holds every tool its builder ever wrote, with the builder's own rights. One steered request can then read anything and send it anywhere.

## The block

**Picture.** A courier who is given one key and a list of two addresses. Fooled or not, he cannot open other doors or drive elsewhere, and a person signs before anything leaves.

**Rule.** `reachable = actions of granted tools, to allowed addresses, approved by a person`. The program decides all three; the model decides none of them.

**Cost.** one set lookup for each call, and a person's time for each send.

**Breaks when.** one granted tool can do anything (a shell, a free web fetch), an address hides in another argument, or people approve without reading.

**Unlocks.** none yet. See also aws/B-least-privilege.

## Logic, Fact and Story

**Logic** From B-prompt-injection, assume the model can ask for any call. Then safety cannot depend on what it asks, only on what the program will run. A tool that was not given does not exist for this task. An address outside the list is refused before anyone is asked, so people are not worn down by hopeless requests. The sends that remain pass B-approval-gate, which shows the exact arguments. Private data, untrusted text and a way out are dangerous together: remove one.

**Fact** F-S2-075: OWASP advises keeping credentials and state-changing powers in application code and re-checking each privileged call in fixed code, as of 2026-12-23.

**Story** [label: documented] The 2026 OWASP entry on prompt injection says no reliable prevention is known and asks for layered defences [src: src-owasp-2026].

## In numbers

Three reading tools and 50 reachable addresses make 150 ways for something read to leave (drill DR-L8b-009). One reading tool and two addresses make 2 (drill DR-L8b-010). In a toy run with such a model the planted send is still requested, and nothing is sent.

## In code

Uses: `ApprovalGate`, `ToolCall`

```java
package atlas;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

/** The model gets only the tools of this task, and nothing leaves for an address outside the list. */
public class NarrowPermissions {
    /** An argument named "to" marks a tool that sends: its address is checked, then a person is asked. */
    public static Map<String, ToolCall.Tool> narrowPermissions(Map<String, ToolCall.Tool> all,
            Set<String> granted, Set<String> destinations, Predicate<String> ask) {
        Map<String, ToolCall.Tool> out = new LinkedHashMap<>();
        for (String name : granted) {
            ToolCall.Tool tool = all.get(name);
            ToolCall.Tool gated = ApprovalGate.approvalGate(name, tool, args -> args.containsKey("to"), ask);
            out.put(name, new ToolCall.Tool(tool.fields, args -> {
                if (args.containsKey("to") && !destinations.contains(String.valueOf(args.get("to")))) {
                    return "error: address not allowed";
                }
                return gated.run.apply(args);
            }));
        }
        return out;
    }

    /** Ways for something read to leave: each reading tool with each address. */
    public static long leakPaths(int readingTools, int addresses) {
        return (long) readingTools * addresses;
    }
}
```

## On the shelf

No NumPy or PyTorch name. On AWS: AWS IAM policies limit what a tool's role may do, and a VPC endpoint policy can limit where calls go; pointers only.

## Referee

`BkNarrowPermissions`: every set of granted tools, allowed addresses and answer of the person, each request judged by hand; an address off the list is refused before anyone is asked; an address hidden in another argument leaks; a steered toy agent asks for the send and nothing leaves; 150 and 2 paths counted pair by pair.
