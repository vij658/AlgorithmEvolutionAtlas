<!-- V1 · 2026-12-23 15:16 CST -->
# PR-P1-002 · From documents to the ids a model reads

## The ask

Learn four merges from `low low low lower lowest`. Encode new text with them, keep two documents apart, cut to a window of four ids and find the vectors.

## The walk

B-subword-encoding replays the merges in the order they were learned. B-special-tokens adds an end mark whose id no text can produce. B-context-window keeps the newest ids. B-token-embedding copies one row of a table for each id. The merges themselves are learned by the pair-merging step that the first of these needs.

## The answer

```java
import atlas.*;
import java.util.List;

public class TrainingRows {
    public static void main(String[] args) {
        String line = "low low low lower lowest";
        List<int[]> merges = BytePairMerges.bytePairMerges(line, 4);
        System.out.println(SubwordEncoding.subwordEncoding(merges, "lowest"));
        System.out.println(SpecialTokens.end(merges));
        System.out.println(SpecialTokens.specialTokens(merges, List.of("low", "lowest")));
        System.out.println(ContextWindow.contextWindow(merges, line, 4));
        double[][] table = new double[SpecialTokens.end(merges) + 1][3];
        System.out.println(TokenEmbedding.tokenEmbedding(table, merges, "lowest").length);
    }
}
```

The word `lowest` encodes as `[257, 101, 115, 116]`: the learned piece `low`, then three bytes. The bytes take ids 0 to 255 and the merges 256 to 259, so the end mark is 260. The documents `low` and `lowest` become `[257, 260, 257, 101, 115, 116, 260]`, which is 1 + 4 + 2 = 7 ids (drill DR-P1-002).

A window of 4 on the whole training line leaves `[114, 259, 115, 116]` and drops 4 ids (drill DR-L1a-008). The table needs one row for each of the 261 ids; with width 3 that is 783 numbers (drill DR-L1a-007). The word `lowest` picks 4 of those rows.

Note the order of work: the end mark is added by the program after encoding. Typing its name inside a document would only make ordinary bytes.
