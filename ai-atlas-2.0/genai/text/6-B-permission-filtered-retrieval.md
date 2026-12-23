<!-- V1 · 2026-12-23 15:45 CST -->
# B-permission-filtered-retrieval · Searching only what the asker may see

Layer 6 · level 13 · keep or derive: KEEP

## The pressure

One index holds everyone's files. A question from one person matches another person's salary letter best, and the model, asked to be helpful, reads it out.

## The block

**Picture.** A librarian checks your card first and searches only the shelves it opens. Books you may not read are never pulled, counted or mentioned.

**Rule.** `visible = { d : readers(d) ∩ groups(asker) ≠ ∅ }`, then search and rerank inside visible only. A passage with no readers listed is visible to nobody. The asker's groups come from the server's login, never from the question.

**Cost.** a set test per passage, then the search over the visible ones. An index that filters while it searches avoids the copy this class makes.

**Breaks when.** the filter runs after the top k is chosen: the asker gets fewer than k results, or none, although allowed passages exist. Or the readers stored in the index are older than the source's.

**Unlocks.** B-personal-data-handling.

## Logic, Fact and Story

**Logic** Whatever enters the input can appear in the output (B-retrieval-augmented-generation), and an instruction to keep quiet is only more text. So the only sure barrier is that the passage never enters. Filtering first also keeps hidden passages out of the rare-word counts of the keyword score, which would otherwise shift with files the asker cannot see. Permissions change, so they need the same prompt updates as content.

**Fact** F-S2-061, as of 2026-12-23: OWASP warns that a shared index may search all tenants before access control runs, and advises applying the tenant limit inside the index query, enforced by the server.

**Story** [label: documented] The OWASP list of 2026 for generative AI treats the vector store as a place where one customer's data can reach another, and asks for the limit down to single chunks [src: src-owasp-vector-2026].

## In numbers

Of 1,000 passages the asker may see 100. If permission had nothing to do with rank, a filter applied after the top 10 would leave 1 on average, 10 × 100 / 1,000 (drill DR-L6b-008). Filtering first returns a full 10.

## In code

Uses: `HybridRetrieval`, `Reranking`

```java
package atlas;

import java.util.Collections;
import java.util.Set;
import java.util.function.IntToDoubleFunction;
import java.util.stream.IntStream;

/** Drop what the asker may not see before anything is scored, counted or shown. */
public class PermissionFilteredRetrieval {
    /** The ids whose reader groups include one of the asker's. No listed group means nobody. */
    public static int[] visible(Set<String>[] readers, Set<String> asker) {
        return IntStream.range(0, readers.length)
                .filter(i -> !Collections.disjoint(readers[i], asker))
                .toArray();
    }

    /** Search and rerank a copy that holds only the visible passages; answers are ids of the full set. */
    public static int[] permissionFilteredRetrieval(String[] passages, double[][] vectors, Set<String>[] readers,
            Set<String> asker, String query, double[] queryVector, int n, IntToDoubleFunction score, int k) {
        int[] ids = visible(readers, asker);
        String[] text = new String[ids.length];
        double[][] some = new double[ids.length][];
        for (int i = 0; i < ids.length; i++) {
            text[i] = passages[ids[i]];
            some[i] = vectors[ids[i]];
        }
        int[] best = Reranking.search(text, some, query, queryVector, n, i -> score.applyAsDouble(ids[i]), k);
        for (int r = 0; r < best.length; r++) {
            best[r] = ids[best[r]];
        }
        return best;
    }

    /** The broken order, kept for contrast: rank everything, then drop. It can return fewer than k. */
    public static int[] filterAfter(int[] topOfAll, Set<String>[] readers, Set<String> asker) {
        return IntStream.of(topOfAll).filter(i -> !Collections.disjoint(readers[i], asker)).toArray();
    }
}
```

## On the shelf

No NumPy or PyTorch name. On AWS: Amazon Bedrock Knowledge Bases (metadata filtering); see aws/B-tenant-isolation and aws/B-least-privilege.

## Referee

none: cited
