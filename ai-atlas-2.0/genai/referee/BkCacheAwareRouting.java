// V1 · 2026-12-23 15:55 CST
import atlas.CacheAwareRouting;
import atlas.PrefixCache;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// Model: each replica keeps the list of prompts it has served (no eviction), and a replica's reuse for a new
// prompt is read from that list: the most whole blocks, within the first n - 1 tokens, shared with some prompt
// it served. The router is replayed by hand: replicas within slack of the idlest, longest reuse, then lower
// load, then lower number.
// 1. cacheAwareRouting() picks the same replica and reports the same reuse on seeded streams, slack 0 to 4.
// 2. With nothing finishing, the busiest minus the idlest stays at most slack + 1 (the "Breaks when" test);
//    with slack 0 it is at most 1 (plain balancing).
// 3. done() lowers a load, and the replay follows it on streams that mix arrivals and finishes.
// 4. Page numbers: 4432 positions of prompt at slack 0 with loads 2, 2, 2, 2; 3440 at slack 2 with
//    3, 3, 2, 0; 1456 at slack 100 with all eight on one replica.
// Left out: an index that is out of date; here each replica's cache is read exactly.
public class BkCacheAwareRouting {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-cache-aware-routing " + what);
            System.exit(1);
        }
        checks++;
    }

    static int reuse(List<int[]> served, int[] prompt, int blockTokens) {
        int best = 0;
        for (int[] p : served) {
            int k = 0;
            while (k < p.length && k < prompt.length && p[k] == prompt[k]) {
                k++;
            }
            best = Math.max(best, Math.min(k, prompt.length - 1) / blockTokens * blockTokens);
        }
        return best;
    }

    static int[] replay(List<List<int[]>> served, int[] load, int slack, int[] prompt, int blockTokens) {
        int idlest = Integer.MAX_VALUE;
        for (int l : load) {
            idlest = Math.min(idlest, l);
        }
        int pick = -1, pickReuse = -1;
        for (int rep = 0; rep < load.length; rep++) {
            if (load[rep] - idlest > slack) {
                continue;
            }
            int u = reuse(served.get(rep), prompt, blockTokens);
            boolean better = pick < 0 || u > pickReuse || (u == pickReuse && load[rep] < load[pick]);
            if (better) {
                pick = rep;
                pickReuse = u;
            }
        }
        load[pick]++;
        served.get(pick).add(prompt);
        return new int[] {pick, pickReuse};
    }

    static int[] page(int slack, int[] loadsOut) {
        CacheAwareRouting router = new CacheAwareRouting(4, 16, 1_000_000, slack);
        int computed = 0;
        for (int q = 0; q < 8; q++) {
            int[] prompt = new int[1050];
            for (int i = 0; i < 1050; i++) {
                prompt[i] = i < 1000 ? i : 100000 * (q + 1) + i;
            }
            computed += 1050 - router.cacheAwareRouting(prompt)[1];
        }
        System.arraycopy(router.load, 0, loadsOut, 0, 4);
        return new int[] {computed};
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int run = 0; run < 3000; run++) {
            int replicas = 1 + r.nextInt(4), blockTokens = 1 + r.nextInt(3), slack = r.nextInt(5);
            boolean finishes = r.nextBoolean();
            CacheAwareRouting router = new CacheAwareRouting(replicas, blockTokens, Integer.MAX_VALUE, slack);
            List<List<int[]>> served = new ArrayList<>();
            for (int i = 0; i < replicas; i++) {
                served.add(new ArrayList<>());
            }
            int[] load = new int[replicas];
            for (int q = 0; q < 30; q++) {
                if (finishes && r.nextInt(3) == 0) {
                    int rep = r.nextInt(replicas);
                    if (load[rep] > 0) {
                        load[rep]--;
                        router.done(rep);
                    }
                    continue;
                }
                int[] prompt = new int[1 + r.nextInt(10)];
                for (int i = 0; i < prompt.length; i++) {
                    prompt[i] = r.nextInt(2);
                }
                int[] want = replay(served, load, slack, prompt, blockTokens);
                int[] got = router.cacheAwareRouting(prompt);
                check(got[0] == want[0] && got[1] == want[1], "same pick and reuse");
                int hi = 0, lo = Integer.MAX_VALUE;
                for (int i = 0; i < replicas; i++) {
                    check(router.load[i] == load[i], "loads");
                    hi = Math.max(hi, load[i]);
                    lo = Math.min(lo, load[i]);
                }
                if (!finishes) {
                    check(hi - lo <= slack + 1, "spread at most slack + 1");
                }
            }
        }
        int[] loads = new int[4];
        int c0 = page(0, loads)[0];
        check(c0 == 4432 && c0 == 8 * 1050 - 4 * 992, "page slack 0");
        check(loads[0] == 2 && loads[1] == 2 && loads[2] == 2 && loads[3] == 2, "page loads 0");
        int c2 = page(2, loads)[0];
        check(c2 == 3440 && loads[0] == 3 && loads[1] == 3 && loads[2] == 2 && loads[3] == 0, "page slack 2");
        int c100 = page(100, loads)[0];
        check(c100 == 1456 && c100 == 8 * 1050 - 7 * 992 && loads[0] == 8, "page slack 100");
        check(new PrefixCache(16, 10).match(new int[1050]) == 0, "an empty cache reuses nothing");
        System.out.println("OK B-cache-aware-routing checks=" + checks);
        if (args.length > 0) {
            System.out.println(c0 + " " + c2 + " " + c100);
        }
    }
}
