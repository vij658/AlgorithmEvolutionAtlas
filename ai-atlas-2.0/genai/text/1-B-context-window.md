<!-- V3 · 2026-12-23 16:03 CST -->
# B-context-window · The window of tokens a model sees

Layer 1 · level 4 · keep or derive: KEEP

## The pressure

A text can be as long as you like, but the memory and work of a model grow with the number of tokens it reads at once.

## The block

**Picture.** Lay the ids in a row and place a frame of fixed width over the end. The model sees what is inside the frame. Whatever falls outside does not exist for it.

**Rule.** `window = ids[max(0, n − W) : n]` for n ids and a window of W tokens. This keeps the newest; other programs cut or summarise other parts.

**Cost.** The model is run on at most W tokens, whatever n is. Cutting costs a copy of at most W ids.

**Breaks when.** n is larger than W and something needed for the answer is in the part that was cut. A program can test n > W and say so instead of cutting in silence.

**Unlocks.** B-document-packing, B-prompting, B-chunking.

## Logic, Fact and Story

**Logic** The window is counted in tokens, not in characters or words, so the tokeniser decides how much text fits. Better merges put more text into the same W. Anything the model should use must be inside the window or already stored in the weights.

**Fact** none.

**Story** [label: unknown] Early language models looked back a fixed few words, and the limit has grown since. We have not read a source that fixes where the term context window began.

## In numbers

The training line of B-byte-pair-merges encodes to 8 ids. With W = 4 the model sees `[114, 259, 115, 116]`, and 8 − 4 = 4 ids are dropped (drill DR-L1a-008). The four kept are `r`, ` lowe`, `s` and `t`.

## In code

Uses: `SubwordEncoding`

```java
package atlas;

import java.util.ArrayList;
import java.util.List;

/** A model reads at most max tokens; the rest is cut. Here the newest are kept. */
public class ContextWindow {
    public static List<Integer> contextWindow(List<int[]> merges, String text, int max) {
        if (max < 0) {
            throw new IllegalArgumentException("need max >= 0");
        }
        List<Integer> ids = SubwordEncoding.subwordEncoding(merges, text);
        return new ArrayList<>(ids.subList(Math.max(0, ids.size() - max), ids.size()));
    }
}
```

## On the shelf

no NumPy or PyTorch name. The size W of a given model is a dated vendor fact and is not quoted here.

## Referee

`BkContextWindow`: every width from 0 past the length against a keep-from-the-end model, plus the page numbers.
