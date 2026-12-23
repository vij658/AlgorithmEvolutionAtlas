<!-- V3 · 2026-12-23 15:16 CST -->
# B-subword-encoding · Encoding text with learned merges

Layer 1 · level 3 · keep or derive: KEEP

## The pressure

The merges were learned on one sample. A new text must be cut the same way every time, or the model meets ids it was never trained on.

## The block

**Picture.** Start from the bytes of the new text. Apply the first merge everywhere, then the second, and so on. Decoding opens each id back into the two it was made from until only bytes remain.

**Rule.** `ids = bytes(text); for k = 0 .. K−1: replace merges[k] by 256 + k`. Decoding expands id 256 + k into the pair merges[k], again and again, down to bytes.

**Cost.** Encoding reads the row once per merge, about K times n steps in this simple form. Decoding is linear in the number of bytes written.

**Breaks when.** the merges are replayed in another order, or the text was cleaned differently from the training sample.

**Unlocks.** B-special-tokens, B-token-embedding, B-context-window.

## Logic, Fact and Story

**Logic** A later merge may use the result of an earlier one, so the order is part of the code. In the example under In numbers, the reversed order leaves the later pairs nothing to join at their turn, because their parts do not exist yet; other merge lists can behave differently. Decoding is exact because every id stands for a fixed byte string, so the round trip of A-tokens-are-a-code holds for every well formed text.

**Fact** none.

**Story** [label: documented] The merges came into translation so that rare words could be written as known smaller pieces [src: src-sennrich-2015].

## In numbers

With the four merges of B-byte-pair-merges, `slow lowly` is 10 bytes. The pair l+o applies twice, +w twice and space+low once, so 10 − 2 − 2 − 1 = 5 ids: `[115, 257, 258, 108, 121]` (drill DR-L1a-005). Replaying the same merges backwards gives 8 ids instead: a different code.

## In code

Uses: `BytePairMerges`, `ByteTokens`

```java
package atlas;

import java.util.ArrayList;
import java.util.List;

/** Encodes new text by replaying learned merges in the order they were learned. */
public class SubwordEncoding {
    public static List<Integer> subwordEncoding(List<int[]> merges, String text) {
        List<Integer> ids = ByteTokens.byteTokens(text);
        for (int k = 0; k < merges.size(); k++) {
            ids = BytePairMerges.merge(ids, merges.get(k)[0], merges.get(k)[1], 256 + k);
        }
        return ids;
    }

    public static String decode(List<int[]> merges, List<Integer> ids) {
        List<Integer> bytes = new ArrayList<>();
        for (int id : ids) {
            expand(merges, id, bytes);
        }
        return ByteTokens.decode(bytes);
    }

    private static void expand(List<int[]> merges, int id, List<Integer> out) {
        if (id < 256) {
            out.add(id);
            return;
        }
        expand(merges, merges.get(id - 256)[0], out);
        expand(merges, merges.get(id - 256)[1], out);
    }
}
```

## On the shelf

no NumPy or PyTorch name.

## Referee

`BkSubwordEncoding`: seeded merge lists against a lowest-rank-first encoder; decoding returns the text; the page numbers, and reversed order differs.
