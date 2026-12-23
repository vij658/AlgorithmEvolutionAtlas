<!-- V2 · 2026-12-23 15:51 CST -->
# B-prefix-cache · Reusing the work of a shared prompt

Layer 5 · level 12 · keep or derive: KEEP

## The pressure

An assistant sends the same 1000 tokens of instructions before every question. A key-value cache that dies with its request computes those 1000 positions again for each user.

## The block

**Picture.** A library of finished first chapters. A new book that opens the same way borrows the pages and writes only from where it first differs.

**Rule.** `name(block k) = all token ids from the start to the end of block k`. `reused = B · (number of leading blocks of the prompt found)`, B tokens to a block, never counting the last prompt token. Positions left: `n + m − 1 − reused`. When full, evict the least recently used, tail before head.

**Cost.** one look-up per block; memory for each stored block is that of B tokens of keys and values.

**Breaks when.** one token early in the prompt differs, such as a date or a user name at the top: every later block gets a new name. Also when the weights or an adapter change and the name does not include them.

**Unlocks.** B-cache-aware-routing.

## Logic, Fact and Story

**Logic** By B-kv-cache, the key and value of token i depend only on tokens 1 to i under a causal mask. Two requests with the same first i tokens, on the same weights, therefore have the same first i rows. The name of a block must cover the whole prefix, not the block alone, because the same words after different openings give different rows. The class uses the full ids as the name; a real engine hashes them.

**Fact** F-S1-057: vLLM hashes each full block of prompt tokens together with the block before it, reuses matching blocks and evicts the least recently used first, as of 2026-12-23. F-S1-056: SGLang introduced RadixAttention to reuse the cache across calls that share text, as of 2026-12-23.

**Story** [label: documented] SGLang's authors kept cached work in a tree shaped by shared text, so that related calls could find it [src: src-zheng-sglang-2023].

## In numbers

Blocks of 16 tokens, a shared opening of 1000 tokens and 50 new ones. The second request reuses 62 full blocks, 992 tokens (drill DR-L5b-005). With an answer of 100 tokens it computes 1050 + 100 − 1 − 992 = 157 positions (drill DR-L5b-006) instead of 1149.

## In code

Uses: `KvCache`

```java
package atlas;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;

/** Keys and values of whole blocks of tokens, named by everything up to the end of the block. */
public class PrefixCache {
    private final int blockTokens;
    private final int capacity;
    private final LinkedHashMap<String, Boolean> blocks = new LinkedHashMap<>(16, 0.75f, true);

    public PrefixCache(int blockTokens, int capacity) {
        this.blockTokens = blockTokens;
        this.capacity = capacity;
    }

    private List<String> names(int[] prompt, int tokens) {
        List<String> names = new ArrayList<>();
        for (int end = blockTokens; end <= tokens; end += blockTokens) {
            names.add(Arrays.toString(Arrays.copyOf(prompt, end)));
        }
        return names;
    }

    /** Leading tokens already stored. The last prompt token is always computed: its output is needed. */
    public int match(int[] prompt) {
        int matched = 0;
        for (String name : names(prompt, prompt.length - 1)) {
            if (!blocks.containsKey(name)) {
                break;
            }
            matched += blockTokens;
        }
        return matched;
    }

    /** Reuse what matches, then store the prompt's whole blocks; returns the tokens reused. */
    public int prefixCache(int[] prompt) {
        int reused = match(prompt);
        List<String> names = names(prompt, prompt.length);
        for (int i = names.size() - 1; i >= 0; i--) {   // first block touched last, so evicted last
            blocks.put(names.get(i), true);
        }
        while (blocks.size() > capacity) {
            blocks.remove(blocks.keySet().iterator().next());
        }
        return reused;
    }

    /** Positions left to compute for a request of n prompt and m answer tokens. */
    public static long positions(int n, int m, int reused) {
        return KvCache.positionsWith(n, m) - reused;
    }
}
```

## On the shelf

No NumPy or PyTorch name. See aws/B-cache-aside for the same habit of keeping a computed answer. On AWS: Amazon Bedrock.

## Referee

`BkPrefixCache`: reuse read straight from the earlier prompts, and a block-by-block clock model for every small capacity, on seeded streams; the last prompt token never reused; one changed token keeps only the blocks before it; the page numbers 992, 157 and 1149.
