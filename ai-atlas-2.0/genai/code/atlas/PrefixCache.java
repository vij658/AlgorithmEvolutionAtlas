// V1 · 2026-12-23 15:34 CST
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
