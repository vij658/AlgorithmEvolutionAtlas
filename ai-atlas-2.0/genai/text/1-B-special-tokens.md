<!-- V2 · 2026-12-23 14:59 CST -->
# B-special-tokens · Marks that no text can spell

Layer 1 · level 4 · keep or derive: KEEP

## The pressure

Documents and turns are joined into one row of ids. If the mark between them is ordinary text, any text can type it and fake a boundary.

## The block

**Picture.** Keep a few ids above the range that the encoder can ever produce. Only the program places them. Whatever a user writes, it comes out as ordinary pieces.

**Rule.** `end = 256 + K`, one past the last merged id; `row = encode(doc 1), end, encode(doc 2), end, ...`. The encoder returns only ids below `256 + K`.

**Cost.** One extra id per document, one extra row in the vocabulary per kind of mark.

**Breaks when.** some path turns user text into a reserved id, for example an encoder that treats the typed name of a mark as the mark.

**Unlocks.** B-document-packing, B-chat-template.

## Logic, Fact and Story

**Logic** A-flat-input says that a function of one joined sequence cannot see where its parts came from unless the sequence marks it. A mark made of text does not help, since data can write the same text. A reserved id can be written only by the program. It tells the model where a boundary is; it does not force the model to respect it.

**Fact** One vendor described marking each chat message with start and end tokens and a role, so that typed text cannot pass as a boundary (F-S1-035, as of 2026-12-23).

**Story** [label: documented] OpenAI described this kind of marking for chat messages, giving safety against typed look-alikes as a reason [src: src-chatml-2023].

## In numbers

With 256 bytes and 4 merges the end mark is id 256 + 4 = 260 (drill DR-L1a-006). The documents `low` and `lower` become `[257, 260, 257, 101, 114, 260]`. The typed text `<end>` stays five byte ids, `[60, 101, 110, 100, 62]`, and never becomes 260.

## In code

Uses: `SubwordEncoding`, `FlatInput`

```java
package atlas;

import java.util.ArrayList;
import java.util.List;

/** Marks with ids above every text id, so that no text can produce them. */
public class SpecialTokens {
    /** The end-of-document id: the first id after the bytes and the merges. */
    public static int end(List<int[]> merges) {
        return 256 + merges.size();
    }

    /** Each document encoded as text, then the end mark, which the program adds. */
    public static List<Integer> specialTokens(List<int[]> merges, List<String> documents) {
        List<Integer> ids = new ArrayList<>();
        for (String doc : documents) {
            ids.addAll(SubwordEncoding.subwordEncoding(merges, doc));
            ids.add(end(merges));
        }
        return ids;
    }

    /** True when two ways of joining two parts give the same flat string: a typed mark is only text. */
    public static boolean typedMarkFails(String mark) {
        String one = FlatInput.flatInput(s -> s, "a" + mark, "b");
        String other = FlatInput.flatInput(s -> s, "a", mark + "b");
        return one.equals(other);
    }
}
```

## On the shelf

no NumPy or PyTorch name.

## Referee

`BkSpecialTokens`: seeded documents, typed marks included; no text id reaches the end id and splitting at it recovers each document. A name-matching encoder fails.
