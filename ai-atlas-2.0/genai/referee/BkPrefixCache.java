// V1 · 2026-12-23 15:51 CST
import atlas.KvCache;
import atlas.PrefixCache;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

// Model 1 (no eviction): reuse is read from the earlier prompts themselves: the most whole blocks of B tokens,
// within the first n - 1 tokens, that the new prompt shares with some earlier prompt at least that long.
// Model 2 (eviction): each block is a list of token ids with a last-use clock; a prompt touches its blocks from
// last to first, and while too many are kept the one with the oldest clock goes.
// 1. prefixCache() and match() equal model 1 on seeded streams of prompts over 2 or 3 token ids, B = 1 to 4.
// 2. They equal model 2 for capacities 1 to 6 on the same streams.
// 3. The last prompt token is never reused: a repeated prompt of k whole blocks reuses (k - 1) blocks.
// 4. One changed token in block j leaves exactly the j - 1 blocks before it (the "Breaks when" line).
// 5. positions() equals the cache's n + m - 1 less the tokens reused.
// 6. Page numbers: 992 tokens reused, 157 positions, 1149 without the cache.
// Left out: the keys and values themselves; a block here stands for its stored numbers.
public class BkPrefixCache {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-prefix-cache " + what);
            System.exit(1);
        }
        checks++;
    }

    static int shared(int[] a, int[] b) {
        int k = 0;
        while (k < a.length && k < b.length && a[k] == b[k]) {
            k++;
        }
        return k;
    }

    static int fromHistory(List<int[]> earlier, int[] prompt, int blockTokens) {
        int best = 0;
        for (int[] p : earlier) {
            int whole = Math.min(Math.min(shared(p, prompt), p.length), prompt.length - 1) / blockTokens;
            best = Math.max(best, whole * blockTokens);
        }
        return best;
    }

    static class Clocked {
        final int blockTokens, capacity;
        final Map<List<Integer>, Long> used = new HashMap<>();
        long clock = 0;

        Clocked(int blockTokens, int capacity) {
            this.blockTokens = blockTokens;
            this.capacity = capacity;
        }

        List<Integer> block(int[] prompt, int k) {
            List<Integer> name = new ArrayList<>();
            for (int i = 0; i < k * blockTokens; i++) {
                name.add(prompt[i]);
            }
            return name;
        }

        int serve(int[] prompt) {
            int reused = 0;
            for (int k = 1; k * blockTokens <= prompt.length - 1 && used.containsKey(block(prompt, k)); k++) {
                reused += blockTokens;
            }
            for (int k = prompt.length / blockTokens; k >= 1; k--) {
                used.put(block(prompt, k), ++clock);
            }
            while (used.size() > capacity) {
                List<Integer> oldest = null;
                for (Map.Entry<List<Integer>, Long> e : used.entrySet()) {
                    if (oldest == null || e.getValue() < used.get(oldest)) {
                        oldest = e.getKey();
                    }
                }
                used.remove(oldest);
            }
            return reused;
        }
    }

    static int[] randomPrompt(Random r, int ids) {
        int[] p = new int[1 + r.nextInt(12)];
        for (int i = 0; i < p.length; i++) {
            p[i] = r.nextInt(ids);
        }
        return p;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int run = 0; run < 400; run++) {
            int blockTokens = 1 + r.nextInt(4);
            int ids = 2 + r.nextInt(2);
            PrefixCache open = new PrefixCache(blockTokens, Integer.MAX_VALUE);
            List<int[]> earlier = new ArrayList<>();
            PrefixCache[] small = new PrefixCache[6];
            Clocked[] models = new Clocked[6];
            for (int cap = 1; cap <= 6; cap++) {
                small[cap - 1] = new PrefixCache(blockTokens, cap);
                models[cap - 1] = new Clocked(blockTokens, cap);
            }
            for (int q = 0; q < 30; q++) {
                int[] prompt = randomPrompt(r, ids);
                int want = fromHistory(earlier, prompt, blockTokens);
                check(open.match(prompt) == want, "match without eviction");
                check(open.prefixCache(prompt) == want, "reuse without eviction");
                earlier.add(prompt);
                for (int cap = 1; cap <= 6; cap++) {
                    int m = models[cap - 1].serve(prompt);
                    check(small[cap - 1].prefixCache(prompt) == m, "reuse with eviction");
                    check(m <= want, "eviction never adds reuse");
                }
            }
        }
        for (int blockTokens = 1; blockTokens <= 8; blockTokens++) {
            for (int k = 1; k <= 6; k++) {
                int[] prompt = new int[k * blockTokens];
                for (int i = 0; i < prompt.length; i++) {
                    prompt[i] = i;
                }
                PrefixCache c = new PrefixCache(blockTokens, 100);
                check(c.prefixCache(prompt) == 0, "first sight");
                check(c.prefixCache(prompt) == (k - 1) * blockTokens, "last token computed");
                for (int j = 1; j <= k; j++) {
                    int[] changed = prompt.clone();
                    changed[(j - 1) * blockTokens] = -1;
                    check(c.match(changed) == (j - 1) * blockTokens, "one changed token");
                }
            }
        }
        for (int n = 1; n <= 40; n++) {
            for (int m = 1; m <= 40; m++) {
                for (int reused = 0; reused < n; reused++) {
                    check(PrefixCache.positions(n, m, reused) == KvCache.positionsWith(n, m) - reused, "positions");
                }
            }
        }
        int[] first = new int[1050];
        int[] second = new int[1050];
        for (int i = 0; i < 1050; i++) {
            first[i] = i < 1000 ? i : 5000 + i;
            second[i] = i < 1000 ? i : 9000 + i;
        }
        PrefixCache page = new PrefixCache(16, 1000);
        Clocked model = new Clocked(16, 1000);
        check(page.prefixCache(first) == 0 && model.serve(first) == 0, "page first");
        int reused = page.prefixCache(second);
        check(reused == 992 && model.serve(second) == 992, "page reuse");
        check(PrefixCache.positions(1050, 100, reused) == 157, "page positions");
        check(KvCache.positionsWith(1050, 100) == 1149, "page without");
        System.out.println("OK B-prefix-cache checks=" + checks);
        if (args.length > 0) {
            System.out.println(reused + " " + PrefixCache.positions(1050, 100, reused));
        }
    }
}
