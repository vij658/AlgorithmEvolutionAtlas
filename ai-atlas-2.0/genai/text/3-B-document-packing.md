<!-- V3 · 2026-12-23 15:53 CST -->
# B-document-packing · Packing documents into windows

Layer 3 · level 11 · keep or derive: DERIVE

## The pressure

Documents have all lengths, and a batch is one rectangle. One document per row, padded to the width, spends most of the machine on empty places.

## The block

**Picture.** Suitcases of one size and parcels of many. Put the longest parcel in first, each into the first case with room, and keep a wall between parcels. In the Rule, doc[i] names the document that position i came from.

**Rule.** Cut each encoded document, with its end mark, into pieces of at most w. Sort by length, longest first; put each into the first window with room. Position i may read j only if `j ≤ i` and `doc[i] = doc[j]`. Position i has a target only if `doc[i+1] = doc[i]`.

**Cost.** p pieces into W windows take p·log p to sort and at most p·W checks; memory 2·W·w ids.

**Breaks when.** the attention mask ignores doc, so one document reads another; or a document is longer than w and is cut, losing what crossed the cut.

**Unlocks.** B-training-stream.

## Logic, Fact and Story

**Logic** Padding share is 1 − used/(W·w), so fewer windows for the same tokens means less waste. Packing into the fewest windows is bin packing; taking the longest first is a quick good rule, not always the best one. The end mark of B-special-tokens comes from the program, so no text can fake a boundary. The mask is extra to the causal mask: the decoder class of layer 2 has only the causal one, so using it on packed windows would let text flow across documents.

**Fact** F-S1-028: Krell and others reported that padding can be half the tokens of common datasets, and treated packing as bin packing without attention across the packed sequences, as of 2026-12-23.

**Story** [label: documented] Krell and others studied this waste and its repair in 2021 [src: src-krell-2021].

## In numbers

Pieces of 6, 5, 4, 3 and 2 ids and width 10. One piece per window needs 5 windows for 20 ids: padding share 0.6 (drill DR-L3a-002). The class packs them as 6+4 and 5+3+2, two full windows, padding share 0, with 15 targets for the five documents.

## In code

Uses: `SpecialTokens`

```java
package atlas;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Puts documents, each closed by the end mark, into windows of one width: longest first, first fit. */
public class DocumentPacking {
    /** ids[i] is a token; doc[i] tells which document it came from, -1 for padding. */
    public static class Window {
        public final int[] ids;
        public final int[] doc;
        public int used;

        Window(int width, int pad) {
            ids = new int[width];
            doc = new int[width];
            Arrays.fill(ids, pad);
            Arrays.fill(doc, -1);
        }
    }

    /** Encodes each text, appends its end mark, then packs. The end id doubles as the padding id. */
    public static List<Window> documentPacking(List<int[]> merges, List<String> documents, int width) {
        List<List<Integer>> encoded = new ArrayList<>();
        for (String text : documents) {
            encoded.add(SpecialTokens.specialTokens(merges, List.of(text)));
        }
        return pack(encoded, width, SpecialTokens.end(merges));
    }

    /** A document longer than the width is cut into pieces of at most the width. */
    public static List<Window> pack(List<List<Integer>> documents, int width, int pad) {
        if (width < 1) {
            throw new IllegalArgumentException("need width >= 1");
        }
        List<int[]> pieces = new ArrayList<>(); // document, from, length
        for (int k = 0; k < documents.size(); k++) {
            for (int from = 0; from < documents.get(k).size(); from += width) {
                pieces.add(new int[] {k, from, Math.min(width, documents.get(k).size() - from)});
            }
        }
        pieces.sort((a, b) -> b[2] - a[2]);
        List<Window> windows = new ArrayList<>();
        for (int[] p : pieces) {
            Window home = null;
            for (Window w : windows) {
                if (w.used + p[2] <= width) {
                    home = w;
                    break;
                }
            }
            if (home == null) {
                home = new Window(width, pad);
                windows.add(home);
            }
            for (int i = 0; i < p[2]; i++) {
                home.ids[home.used] = documents.get(p[0]).get(p[1] + i);
                home.doc[home.used++] = p[0];
            }
        }
        return windows;
    }

    /** May place i look at place j? Only backwards or at itself, and only inside one document. */
    public static boolean mayRead(Window w, int i, int j) {
        return j <= i && w.doc[i] == w.doc[j];
    }

    /** Is the token after place i a target? Not across documents and not into padding. */
    public static boolean counts(Window w, int i) {
        return i + 1 < w.ids.length && w.doc[i] >= 0 && w.doc[i + 1] == w.doc[i];
    }

    public static double paddingShare(List<Window> windows) {
        long used = 0;
        long slots = 0;
        for (Window w : windows) {
            used += w.used;
            slots += w.ids.length;
        }
        return slots == 0 ? 0 : 1 - (double) used / slots;
    }
}
```

## On the shelf

no NumPy or PyTorch name.

## Referee

`BkDocumentPacking` (exhaustive): a second first fit on random documents, every token once, mask and targets inside one document, a case where longest first misses the fewest windows, and the page numbers.
