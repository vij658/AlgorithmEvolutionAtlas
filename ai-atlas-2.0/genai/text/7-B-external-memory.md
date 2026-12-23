<!-- V2 · 2026-12-23 16:26 CST -->
# B-external-memory · Notes that outlive the window

Layer 7 · level 19 · keep or derive: DERIVE

## The pressure

The summary kept "looked at five orders" and dropped their numbers. Tomorrow a new task starts with an empty history, and last week is gone altogether.

## The block

**Picture.** A notebook beside a forgetful clerk. Everything done is written in it; before answering, the clerk looks up the few lines that concern this customer.

**Rule.** `before shrinking: notes[call] = call + result;  later: put the k notes that best match the query into the input`. The notes live outside the history and outside the model.

**Cost.** Storage grows with the number of different calls. A recall searches the notes and adds k of them to one input, whatever the total is.

**Breaks when.** the search misses the note, for instance because it shares no whole word with the query, or every note holds that word, which then weighs nothing; a note is out of date; one user's notes are searched for another; planted text is saved and returns in every later task.

**Unlocks.** none yet.

## Logic, Fact and Story

**Logic** B-context-compaction throws detail away to fit the window. B-retrieval-augmented-generation shows how text outside the window gets back in: search, number the passages, write them before the question. So save first and shrink second, and treat the agent's own steps as the documents. A newer result of the same call replaces the older one, so a repeated look-up does not leave two answers; for actions, where each attempt matters, the key would have to include the attempt. What is recalled is data, with the same caution as any retrieved passage, and access must be filtered before the search (B-permission-filtered-retrieval).

**Fact** F-S2-017: MemGPT moves text between tiers of memory, after the virtual memory of operating systems, so that a model with a limited window can handle longer work, as of 2026-12-23.

**Story** [label: documented] Packer and others described it in 2023 [src: src-packer-2023].

## In numbers

With a thousand notes of 200 tokens each, the store holds 200000 tokens, and a recall of five adds 1000 to the input (drill DR-L7b-006).

## In code

Uses: `ContextCompaction`, `HybridRetrieval`, `RetrievalAugmentedGeneration`

```java
package atlas;

import java.util.Map;
import java.util.function.Function;
import java.util.function.ToIntFunction;

/** Write every step down outside the history, then search the notes when something is needed again. */
public class ExternalMemory {
    /** One note per call; a newer result of the same call replaces the older one. */
    public static void write(Map<String, String> notes, String history) {
        for (String step : ContextCompaction.steps(history)) {
            if (step.startsWith("call: ")) {
                notes.put(step.substring(0, step.indexOf('\n')), step.trim().replace('\n', ' '));
            }
        }
    }

    /** Save first, shrink second: what the summary drops can still be found. */
    public static String externalMemory(Map<String, String> notes, String history, int keep,
            Function<String, String> summarise, ToIntFunction<String> count, int limit, String[] must) {
        write(notes, history);
        return ContextCompaction.contextCompaction(history, keep, summarise, count, limit, must);
    }

    /** The k notes that share the rarest words with the query, numbered for the next input. */
    public static String recall(Map<String, String> notes, String query, int k) {
        String[] all = notes.values().toArray(new String[0]);
        int[] ids = HybridRetrieval.keywordRanking(all, query, k);
        return RetrievalAugmentedGeneration.numbered(all, ids);
    }
}
```

## On the shelf

No NumPy or PyTorch name. On AWS: Amazon Bedrock AgentCore Memory, Amazon DynamoDB for records by key.

## Referee

`referee/BkExternalMemory.java` checks one note per call with the newest result, that every step is saved even when the shrink drops or fails, and that recall ranks by exact fractions, numbers its notes and skips words every note holds. Five 200-character notes add 1000 from a store of any size; shrinking first loses a step.
