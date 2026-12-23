<!-- V2 · 2026-12-23 16:25 CST -->
# B-context-compaction · Shrinking a long history

Layer 7 · level 18 · keep or derive: DERIVE

## The pressure

A history that gains 500 tokens a step reaches 40000 after 80 steps, is read again on every call, and in the end does not fit the window at all.

## The block

**Picture.** The minutes of a long meeting. The last few remarks stay word for word; the hours before become half a page, with the decisions and numbers kept.

**Rule.** `if size(history) > limit: history = summary(older steps) + last k steps`. Every text the program marks as still needed, found in the older steps and missing from the summary, is appended to it.

**Cost.** One model call that reads the older steps. With H the history, H' the shortened one, s the rest of the prompt and n calls still to come, it saves n·(H + s) − (H + s) − n·(H' + s) input tokens, the summary's own output not counted.

**Breaks when.** a detail that turns out to matter was neither marked nor kept by the summary; the kept steps alone pass the limit; an order planted in a tool result is copied into the summary and reads as the agent's own note.

**Unlocks.** B-external-memory, B-delegated-agents.

## Logic, Fact and Story

**Logic** From B-agent-loop: the model knows only what is in the history, and the history only grows, so something must go. From B-context-or-retrieval: compare the bill of sending everything on every call with the bill of paying once to prepare less. Carrying costs n·(H + s). Compacting costs H + s once and then n·(H' + s). It wins when n·(H − H') exceeds H + s, so it does not pay just before the task ends. A summary loses information by design; what the program already knows it needs, such as an order number, is checked by code and not left to the summariser.

**Fact** F-S2-064: Anthropic describes compaction as summarising a conversation that nears the window limit and starting a new window from the summary, as of 2026-12-23.

**Story** [label: documented] The same article says decisions and open bugs are kept and repeated tool output is dropped [src: src-anthropic-context-2025].

## In numbers

With H = 40000, H' = 4000, s = 2000 and ten calls left, carrying reads 420000 tokens (drill DR-L7b-004) and compacting reads 102000 (drill DR-L7b-005).

## In code

Uses: `ContextOrRetrieval`

```java
package atlas;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.ToIntFunction;

/** Keep the newest steps word for word, replace the older ones by a summary that may not lose the facts. */
public class ContextCompaction {
    /** A history cut before every "call: " line; an earlier summary is its own first part. */
    public static List<String> steps(String history) {
        List<String> out = new ArrayList<>();
        for (String part : history.split("(?m)^(?=call: )")) {
            if (!part.isEmpty()) {
                out.add(part);
            }
        }
        return out;
    }

    /** must holds texts the program knows are still needed; one that the summary drops is appended. */
    public static String contextCompaction(String history, int keep, Function<String, String> summarise,
            ToIntFunction<String> count, int limit, String[] must) {
        if (count.applyAsInt(history) <= limit) {
            return history;
        }
        List<String> parts = steps(history);
        int cut = Math.max(0, parts.size() - keep);
        String old = String.join("", parts.subList(0, cut));
        String summary = summarise.apply(old).replace("\r", "\\r").replace("\n", "\\n");
        for (String fact : must) {
            if (old.contains(fact) && !summary.contains(fact)) {
                summary += " | " + fact;
            }
        }
        String out = "summary: " + summary + "\n" + String.join("", parts.subList(cut, parts.size()));
        if (count.applyAsInt(out) > limit) {
            throw new IllegalStateException("still too long after compaction");
        }
        return out;
    }

    /** Input tokens saved over the calls that remain: carry it all, or read it once and carry less. */
    public static double saved(double calls, double history, double after, double rest) {
        double carry = ContextOrRetrieval.longInput(calls, history, rest, 1);
        double compact = ContextOrRetrieval.longInput(1, history, rest, 1)
                + ContextOrRetrieval.longInput(calls, after, rest, 1);
        return carry - compact;
    }
}
```

## On the shelf

No NumPy or PyTorch name. On AWS: Amazon Bedrock AgentCore Memory.

## Referee

`referee/BkContextCompaction.java` builds seeded histories from known steps and checks the summary line, the kept steps word for word, every needed text kept and the error when still too long. A counting model gives the saving exactly, 420000 against 102000, and it is positive only when n(H − H') exceeds H + s.
