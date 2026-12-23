<!-- V2 · 2026-12-23 15:35 CST -->
# B-chunking · Cutting documents into passages

Layer 6 · level 9 · keep or derive: KEEP

## The pressure

A whole manual given one vector blurs every topic into a point near nothing, and a text past the window is cut off. Cut into single sentences, a piece often loses the name it was talking about.

## The block

**Picture.** Slide a frame of fixed size along the tokens. Each step moves less than the frame is wide, so the end of one piece is the start of the next.

**Rule.** `piece k = ids[k·(s − o) : k·(s − o) + s]` for k = 0, 1, … until a piece reaches the end; s is the size in tokens, o the overlap, and 0 ≤ o < s ≤ window.

**Cost.** for n > s there are ⌈(n − o) / (s − o)⌉ pieces, and they hold n + (pieces − 1)·o tokens to be embedded and stored.

**Breaks when.** a fact needs two places more than one piece apart, or a cut falls inside a table or a list whose heading stays in the earlier piece.

**Unlocks.** B-retrieval-augmented-generation, B-index-freshness.

## Logic, Fact and Story

**Logic** Pieces start every s − o tokens. A run of at most o + 1 neighbouring tokens that begins at position p lies wholly inside the piece starting at the last start not after p: p is at most s − o − 1 past it, so the run ends inside its s tokens. A longer run can be split in every piece. Overlap therefore buys safety for short statements and costs stored tokens. The size itself cannot be derived; measure it on your own questions.

**Fact** as of 2026-12-23, F-S2-057: the dense passage retrieval authors cut English Wikipedia into separate blocks of 100 words, each with its article title in front.

**Story** [label: documented] For dense passage retrieval, Karpukhin and others chose pieces that do not overlap and are counted in words [src: src-karpukhin-2020].

## In numbers

A document of 1000 tokens, pieces of 200 with an overlap of 50: the pieces start at 0, 150, …, 900, which makes 7 (drill DR-L6a-004), holding 1300 tokens in all.

## In code

Uses: `ContextWindow`

```java
package atlas;

import java.util.ArrayList;
import java.util.List;

/** Cut a document's ids into pieces of size tokens; each piece repeats the last overlap of the one before. */
public class Chunking {
    public static List<List<Integer>> chunking(List<int[]> merges, String text, int size, int overlap, int window) {
        if (overlap < 0 || size <= overlap || size > window) {
            throw new IllegalArgumentException("need 0 <= overlap < size <= window");
        }
        return cut(ContextWindow.contextWindow(merges, text, Integer.MAX_VALUE), size, overlap);
    }

    public static List<List<Integer>> cut(List<Integer> ids, int size, int overlap) {
        List<List<Integer>> out = new ArrayList<>();
        for (int start = 0; start < ids.size(); start += size - overlap) {
            int end = Math.min(ids.size(), start + size);
            out.add(new ArrayList<>(ids.subList(start, end)));
            if (end == ids.size()) {
                break;
            }
        }
        return out;
    }
}
```

## On the shelf

No NumPy or PyTorch name. A piece is a slice of a list of ids.

## Referee

`referee/BkChunking.java` tries every n to 60 with every size and overlap: pieces rebuilt start by start, the piece count and token total formulas, short runs always whole in one piece, some longer run split everywhere when n exceeds s, bad sizes refused, and 7 pieces holding 1300 tokens.
