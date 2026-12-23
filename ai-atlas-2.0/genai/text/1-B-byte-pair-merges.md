<!-- V2 · 2026-12-23 14:59 CST -->
# B-byte-pair-merges · Learning merges of frequent pairs

Layer 1 · level 2 · keep or derive: KEEP

## The pressure

Bytes make sequences too long, and whole words leave new words with no id. A middle size of piece is needed, chosen by the data itself.

## The block

**Picture.** Look at a row of bytes. Find the two neighbours that occur together most often and glue them into a new piece. Repeat on the shorter row until you have enough pieces.

**Rule.** `for k = 0, 1, ...: (a, b) = most frequent neighbouring pair; merges[k] = (a, b); replace every (a, b), left to right, by id 256 + k`. Ties go to the smallest pair, and learning stops when no pair occurs twice.

**Cost.** Each merge reads the whole row once, so K merges on n ids take at most about K times n steps here, plus sorting the pair counts. The result is a list of K pairs.

**Breaks when.** the training sample is unlike the text met later: the merges then rarely apply and the ids stay near one per byte. A tie rule that differs between two programs also gives different merges.

**Unlocks.** B-subword-encoding.

## Logic, Fact and Story

**Logic** Each merge shortens the row by the number of places it replaces, and adds one piece to the vocabulary. The single bytes stay in the vocabulary, so every text can still be written, and A-tokens-are-a-code still holds. The counts that choose a pair come from the sample alone; the merges are a fitted object, like any other model.

**Fact** none.

**Story** [label: documented] Byte pair encoding began as a compression method, and work on translating rare words adapted it so that they split into smaller known pieces [src: src-sennrich-2015].

## In numbers

Learn 4 merges from `low low low lower lowest`, which is 24 bytes. They are l+o (id 256), then 256+w (257), then space+257 (258), then 258+e (259). The merges replace 5, 5, 4 and 2 places, so the row shrinks to 24 − 5 − 5 − 4 − 2 = 8 ids (drill DR-L1a-004).

## In code

Uses: `ByteTokens`

```java
package atlas;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Learns merges: the most frequent neighbouring pair becomes one new id, again and again. */
public class BytePairMerges {
    /** Replaces each pair (a, b), scanning left to right without overlap, by the id fresh. */
    public static List<Integer> merge(List<Integer> ids, int a, int b, int fresh) {
        List<Integer> out = new ArrayList<>();
        for (int i = 0; i < ids.size(); i++) {
            if (i + 1 < ids.size() && ids.get(i) == a && ids.get(i + 1) == b) {
                out.add(fresh);
                i++;
            } else {
                out.add(ids.get(i));
            }
        }
        return out;
    }

    /** Merge number k is {a, b} and makes id 256 + k. A tie goes to the smallest pair. */
    public static List<int[]> bytePairMerges(String text, int count) {
        List<Integer> ids = ByteTokens.byteTokens(text);
        List<int[]> merges = new ArrayList<>();
        while (merges.size() < count) {
            Map<Long, Integer> seen = new TreeMap<>();
            for (int i = 0; i + 1 < ids.size(); i++) {
                seen.merge(((long) ids.get(i) << 32) | ids.get(i + 1), 1, Integer::sum);
            }
            long best = 0;
            int times = 1;
            for (Map.Entry<Long, Integer> e : seen.entrySet()) {
                if (e.getValue() > times) {
                    best = e.getKey();
                    times = e.getValue();
                }
            }
            if (times < 2) {
                break;
            }
            int a = (int) (best >> 32);
            int b = (int) best;
            ids = merge(ids, a, b, 256 + merges.size());
            merges.add(new int[] {a, b});
        }
        return merges;
    }
}
```

## On the shelf

no NumPy or PyTorch name.

## Referee

`BkBytePairMerges`: all strings up to length 8 over three letters and seeded longer ones against a second learner; ties, stopping and page numbers. A largest-pair tie rule differs.
