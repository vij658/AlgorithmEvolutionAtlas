<!-- V1 · 2026-12-23 15:45 CST -->
# B-retrieval-augmented-generation · Answering from retrieved passages

Layer 6 · level 12 · keep or derive: KEEP

## The pressure

The weights were fixed on the day training stopped and never held your private files. Asked about yesterday's change, a model can only guess, and the guess reads as smoothly as a fact.

## The block

**Picture.** An open-book exam. Look up the few pages that matter, lay them on the desk with their numbers, write the question underneath, and answer from the desk.

**Rule.** `input = instruction + [1] d1 + [2] d2 + … + [u] du + question` where d1 … du are the ranked passages and u is the largest count whose prompt fits in `max` ids. The model then writes from that input.

**Cost.** one search and rerank, then a prompt of about instruction + u passages + question tokens on every call.

**Breaks when.** no passage fits (u = 0), or the passages hold no answer: the model is still free to answer from its weights.

**Unlocks.** B-citation-grounding, B-context-or-retrieval, B-permission-filtered-retrieval, B-external-memory, B-prompt-retrieve-or-tune.

## Logic, Fact and Story

**Logic** A model reads one joined sequence (A-flat-input). Text in that sequence can shape the output; text outside it cannot. So new knowledge needs no new weights, only the right passages inside the window. The same law cuts the other way: a passage that contains an order looks like any other text, so passages from outside are untrusted. Adding passages best first means that when room runs out, the weakest are dropped.

**Fact** F-S2-062, as of 2026-12-23: the 2020 paper joined a pretrained generator to a searchable index of Wikipedia, using either one set of passages for a whole answer or different ones per token.

**Story** [label: documented] Lewis and others gave the method its name in 2020: a generator that looks things up before and while it writes [src: src-lewis-2020].

## In numbers

Ids here are single bytes. Instruction 39, passages of 24 and 23 bytes with 5 bytes of numbering each, question line 34 and 5 role and end marks make 135 ids (drill DR-L6b-003). A third passage would make 169, so with a limit of 140 it is left out.

## In code

Uses: `Chunking`, `SubwordEncoding`, `FlatInput`, `Prompting`

```java
package atlas;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.DoubleSupplier;
import java.util.function.Function;

/** Number the best passages, write them into the input before the question, and let the model write. */
public class RetrievalAugmentedGeneration {
    /** Cut every document into passages of at most size tokens and turn each back into text. */
    public static String[] passages(List<int[]> merges, String[] documents, int size, int overlap, int window) {
        List<String> out = new ArrayList<>();
        for (String doc : documents) {
            for (List<Integer> piece : Chunking.chunking(merges, doc, size, overlap, window)) {
                out.add(SubwordEncoding.decode(merges, piece));
            }
        }
        return out.toArray(new String[0]);
    }

    /** "[1] text" for the first id, "[2] text" for the second, and so on. */
    public static String numbered(String[] passages, int[] ids) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < ids.length; i++) {
            out.append('[').append(i + 1).append("] ").append(passages[ids[i]]).append('\n');
        }
        return out.toString();
    }

    /** How many of the ranked passages fit, best first, in a prompt of max ids. */
    public static int fits(List<int[]> merges, String instruction, String[] passages, int[] ranked,
            String question, int max) {
        int used = 0;
        while (used < ranked.length) {
            try {
                prompt(merges, instruction, passages, Arrays.copyOf(ranked, used + 1), question, max);
            } catch (IllegalArgumentException full) {
                break;
            }
            used++;
        }
        return used;
    }

    /** Passages and question are one flat string in the user turn. */
    public static List<Integer> prompt(List<int[]> merges, String instruction, String[] passages, int[] ids,
            String question, int max) {
        String turn = FlatInput.flatInput(s -> s, numbered(passages, ids), "Question: " + question);
        return Prompting.prompt(merges, instruction, new String[0][], turn, max);
    }

    public static List<Integer> retrievalAugmentedGeneration(List<int[]> merges, String instruction,
            String[] passages, int[] ranked, String question, int max,
            Function<List<Integer>, double[]> next, double temperature, DoubleSupplier uniform, int limit) {
        int used = fits(merges, instruction, passages, ranked, question, max);
        List<Integer> ids = prompt(merges, instruction, passages, Arrays.copyOf(ranked, used), question, max);
        return Prompting.prompting(merges, ids, next, temperature, uniform, limit);
    }
}
```

## On the shelf

No NumPy or PyTorch name. On AWS: Amazon Bedrock Knowledge Bases.

## Referee

none: cited
