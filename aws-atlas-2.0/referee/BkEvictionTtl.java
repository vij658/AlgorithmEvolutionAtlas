// V1 · 2026-12-22 04:46 CST
import java.util.*;

/**
 * Referee for B-eviction-ttl: a bounded cache that must forget, and a lifetime on every entry.
 * Checked here:
 *  1. the cache (an access-ordered map that drops its eldest entry, and drops an entry past its lifetime when it is
 *     asked for) agrees, operation by operation, with a plain list model of "evict the entry unused for longest; an
 *     entry past its lifetime is gone", over 200,000 random operations; it never holds more than its capacity, and
 *     no value it returns is older than its own lifetime;
 *  2. LRU and LFU each win where the page says: when the working set moves, LRU follows it (only the first use of each
 *     new key misses) and LFU stays on the old favourites; when one scan of 5,000 keys goes through a cache of 1,000,
 *     LRU loses every one of 100 hot entries and LFU keeps all of them;
 *  3. a cache smaller than the hot set: with equal chances over 1,000 keys, the hit rate is capacity / 1,000;
 *  4. refresh load: with one caller at a time rebuilding an expired entry, a key is never read twice within a lifetime,
 *     so the store sees at most hot keys / TTL = 1,000 / 60 = 16.7 reads a second however many requests arrive;
 *     without that guard the same traffic costs many times more;
 *  5. jitter: 1,000 entries made at the same moment expire together (1,000 reads in one second); with up to 20 percent
 *     taken off each lifetime the reads spread over 12 s, no lifetime passes the TTL, and the refresh bound becomes
 *     hot keys / (0.8 x TTL) = 20.8 a second.
 * Fixed seeds, so every run gives the same numbers.
 */
public class BkEvictionTtl {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-eviction-ttl " + why);
            System.exit(1);
        }
    }

    // ---- the code under test: an LRU map with a lifetime on each entry -------------------------------------------

    static class Cache {
        final int capacity;
        final LinkedHashMap<Integer, long[]> map = new LinkedHashMap<>(16, 0.75f, true);   // key -> {value, expires at}; eldest = least recently used

        Cache(int capacity) { this.capacity = capacity; }

        Integer get(int key, long now) {
            long[] e = map.get(key);                       // a hit moves the entry to the recent end
            if (e == null) return null;
            if (now >= e[1]) { map.remove(key); return null; }
            return (int) e[0];
        }

        void put(int key, int value, long now, long ttl) {
            map.put(key, new long[]{value, now + ttl});
            while (map.size() > capacity) {
                Iterator<Integer> it = map.keySet().iterator();
                it.next();
                it.remove();
            }
        }
    }

    /** The same rules the slow, obvious way: a list from least to most recently used. */
    static class Model {
        final int capacity;
        final ArrayList<long[]> list = new ArrayList<>();      // {key, value, expires at}
        long hits, expired, evicted;

        Model(int capacity) { this.capacity = capacity; }

        Integer get(int key, long now) {
            for (int i = 0; i < list.size(); i++) {
                long[] e = list.get(i);
                if (e[0] == key) {
                    list.remove(i);
                    if (now >= e[2]) { expired++; return null; }
                    list.add(e);
                    hits++;
                    return (int) e[1];
                }
            }
            return null;
        }

        void put(int key, int value, long now, long ttl) {
            for (int i = 0; i < list.size(); i++) if (list.get(i)[0] == key) { list.remove(i); break; }
            list.add(new long[]{key, value, now + ttl});
            while (list.size() > capacity) { list.remove(0); evicted++; }
        }
    }

    // ---- two eviction policies, for the patterns -------------------------------------------------------------------

    interface Policy {
        boolean access(int key);            // true on a hit; on a miss the key is stored
        boolean has(int key);               // is it stored now (not an access)
    }

    static class LruPolicy implements Policy {
        final int capacity;
        final LinkedHashMap<Integer, Boolean> map = new LinkedHashMap<>(16, 0.75f, true);

        LruPolicy(int capacity) { this.capacity = capacity; }

        public boolean access(int key) {
            boolean hit = map.get(key) != null;
            if (!hit) {
                map.put(key, Boolean.TRUE);
                if (map.size() > capacity) {
                    Iterator<Integer> it = map.keySet().iterator();
                    it.next();
                    it.remove();
                }
            }
            return hit;
        }

        public boolean has(int key) { return map.containsKey(key); }
    }

    static class LfuPolicy implements Policy {
        final int capacity;
        long clock;
        final HashMap<Integer, long[]> map = new HashMap<>();   // key -> {uses, last use}

        LfuPolicy(int capacity) { this.capacity = capacity; }

        public boolean access(int key) {
            clock++;
            long[] e = map.get(key);
            if (e != null) { e[0]++; e[1] = clock; return true; }
            if (map.size() >= capacity) {                       // drop the least used; among equals, the one unused longest
                int victim = -1;
                long[] best = null;
                for (Map.Entry<Integer, long[]> x : map.entrySet()) {
                    long[] v = x.getValue();
                    if (best == null || v[0] < best[0] || (v[0] == best[0] && v[1] < best[1])) { best = v; victim = x.getKey(); }
                }
                map.remove(victim);
            }
            map.put(key, new long[]{1, clock});
            return false;
        }

        public boolean has(int key) { return map.containsKey(key); }
    }

    // ---- refresh load -------------------------------------------------------------------------------------------

    static class Load {
        int[] perSecond;                    // reads started in each second
        long minGap = Long.MAX_VALUE;       // the shortest time between two reads of one key, in ms
        long total;
    }

    /**
     * K hot keys; perMs requests arrive every millisecond for a random key; an entry lives ttl ms, less up to a share
     * `shave` of it; a read takes loadMs. With the guard, one caller at a time reads an expired key and the others wait.
     */
    static Load refreshLoad(int K, int perMs, int durationMs, int ttl, double shave, int loadMs, boolean guard, long seed) {
        Random rnd = new Random(seed);
        boolean[] valid = new boolean[K], inFlight = new boolean[K];
        long[] expiresAt = new long[K], doneAt = new long[K], lastStart = new long[K];
        Arrays.fill(lastStart, -1);
        Load ld = new Load();
        ld.perSecond = new int[durationMs / 1000 + 1];
        for (int t = 0; t < durationMs; t++) {
            for (int c = 0; c < perMs; c++) {
                int k = rnd.nextInt(K);
                if (inFlight[k] && t >= doneAt[k]) {
                    inFlight[k] = false;
                    valid[k] = true;
                    expiresAt[k] = doneAt[k] + (long) (ttl * (1 - shave * rnd.nextDouble()));
                }
                if (valid[k] && t >= expiresAt[k]) valid[k] = false;
                if (valid[k]) continue;                                  // a hit
                if (inFlight[k] && guard) continue;                      // somebody is already reading it: wait
                ld.total++;
                ld.perSecond[t / 1000]++;
                if (!inFlight[k]) {
                    inFlight[k] = true;
                    doneAt[k] = t + loadMs;
                    if (lastStart[k] >= 0) ld.minGap = Math.min(ld.minGap, t - lastStart[k]);
                    lastStart[k] = t;
                }
            }
        }
        return ld;
    }

    static int readsIn(Load l, int fromSec, int toSec) {
        int s = 0;
        for (int i = fromSec; i < toSec; i++) s += l.perSecond[i];
        return s;
    }

    public static void main(String[] args) {
        // 1. the cache against the model
        final int CAP = 10, KEYS = 25, OPS = 200_000;
        Cache cache = new Cache(CAP);
        Model model = new Model(CAP);
        Random rnd = new Random(2024);
        long now = 0;
        long[] putAt = new long[OPS + 1], ttlOf = new long[OPS + 1];
        int nextValue = 1;
        boolean agree = true, bounded = true, fresh = true;
        for (int op = 0; op < OPS; op++) {
            now += rnd.nextInt(3);
            int key = rnd.nextInt(KEYS);
            if (rnd.nextInt(10) < 7) {
                Integer a = cache.get(key, now), b = model.get(key, now);
                if (!Objects.equals(a, b)) agree = false;
                if (a != null && now - putAt[a] >= ttlOf[a]) fresh = false;       // a value past its lifetime came back
            } else {
                long ttl = 5 + rnd.nextInt(30);
                int v = nextValue++;
                putAt[v] = now;
                ttlOf[v] = ttl;
                cache.put(key, v, now, ttl);
                model.put(key, v, now, ttl);
            }
            if (cache.map.size() > CAP || model.list.size() > CAP) bounded = false;
        }
        notes.append("cache against model: " + model.hits + " hits, " + model.expired + " expired on lookup, " + model.evicted + " evictions over " + OPS + " operations\n");
        need(agree, "the cache and the list model gave different answers");
        need(bounded, "the cache held more than its capacity");
        need(fresh, "the cache returned a value past its lifetime");
        need(model.hits >= 1000 && model.expired >= 100 && model.evicted >= 1000, "the random operations should reach hits, expiries and evictions");

        Cache c2 = new Cache(10);
        for (int k = 0; k < 10; k++) c2.put(k, k, 0, 1000);
        c2.get(0, 1);                                               // key 0 is used again, so key 1 is now the one unused for longest
        c2.put(10, 10, 2, 1000);
        need(c2.get(1, 3) == null && c2.get(0, 3) != null && c2.get(10, 3) != null, "the entry unused for longest should be the one that goes");
        Cache c3 = new Cache(10);
        c3.put(1, 7, 0, 60);
        need(c3.get(1, 59) != null && c3.get(1, 60) == null, "an entry must be gone once its lifetime has passed");

        // 2. LRU and LFU against two patterns
        Policy[] moved = {new LruPolicy(100), new LfuPolicy(100)};
        int[] hits2 = new int[2];
        final int PHASE2 = 20_000;
        for (int p = 0; p < 2; p++) {
            Random rr = new Random(7);
            for (int round = 0; round < 20; round++) for (int k = 0; k < 100; k++) moved[p].access(k);        // old favourites, 20 uses each
            for (int i = 0; i < PHASE2; i++) if (moved[p].access(100 + rr.nextInt(100))) hits2[p]++;           // the working set moves to 100 new keys
        }
        notes.append("working set moves: LRU " + hits2[0] + " hits of " + PHASE2 + ", LFU " + hits2[1] + "\n");
        need(hits2[0] == PHASE2 - 100, "LRU should miss only the first use of each of the 100 new keys, but hit " + hits2[0]);
        need(hits2[1] <= 0.05 * PHASE2, "LFU should stay on the old favourites and hit about 1 percent, but hit " + hits2[1]);

        Policy[] scanned = {new LruPolicy(1000), new LfuPolicy(1000)};
        int[] survivors = new int[2];
        for (int p = 0; p < 2; p++) {
            Random rr = new Random(8);
            for (int i = 0; i < 5000; i++) scanned[p].access(rr.nextInt(100));                                // 100 hot keys, about 50 uses each
            for (int k = 0; k < 5000; k++) scanned[p].access(10_000 + k);                                       // one scan, every key once
            for (int k = 0; k < 100; k++) if (scanned[p].has(k)) survivors[p]++;
        }
        notes.append("after a scan of 5,000 keys, hot entries left of 100: LRU " + survivors[0] + ", LFU " + survivors[1] + "\n");
        need(survivors[0] == 0, "one scan should push every hot entry out of an LRU cache, but " + survivors[0] + " stayed");
        need(survivors[1] == 100, "LFU should keep every hot entry through one scan, but kept " + survivors[1]);

        // 3. a cache smaller than the hot set
        int[] caps = {250, 500, 1000};
        for (int i = 0; i < 3; i++) {
            Policy p = new LruPolicy(caps[i]);
            Random rr = new Random(9 + i);
            int hit = 0, measured = 0;
            for (int a = 0; a < 300_000; a++) {
                boolean h = p.access(rr.nextInt(1000));
                if (a >= 100_000) { measured++; if (h) hit++; }
            }
            double rate = (double) hit / measured;
            notes.append("capacity " + caps[i] + " of 1,000 equally likely keys: hit rate " + rate + "\n");
            need(Math.abs(rate - caps[i] / 1000.0) <= 0.01, "capacity " + caps[i] + ": hit rate " + rate + ", expected " + caps[i] / 1000.0);
        }

        // 4. refresh load: 1,000 hot keys, a 60 s lifetime, a read that takes 1 s, 20,000 requests a second for 180 s
        final int K = 1000, TTL = 60_000, LOAD = 1000, DUR = 180_000, PER_MS = 20;
        Load guarded = refreshLoad(K, PER_MS, DUR, TTL, 0.0, LOAD, true, 31);
        Load open = refreshLoad(K, PER_MS, DUR, TTL, 0.0, LOAD, false, 31);
        int gWin = readsIn(guarded, 60, 180), oWin = readsIn(open, 60, 180);
        notes.append("refresh reads in 120 s: " + gWin + " with one caller at a time (" + gWin / 120.0 + " a second, bound " + K / 60.0 + "), " + oWin + " without\n");
        need(Math.round(K / 60.0 * 10) / 10.0 == 16.7, "the page's number: 1,000 / 60 = 16.7");
        need(guarded.minGap >= TTL, "with the guard a key was read again after only " + guarded.minGap + " ms");
        need(gWin <= K * (120_000.0 / TTL) + 1e-9, "with the guard the reads in 120 s were " + gWin + ", more than hot keys x time / TTL");
        need(oWin >= 10.0 * gWin, "without the guard the same traffic should cost at least ten times more, but cost " + oWin + " against " + gWin);

        // 5. jitter: take up to 20 percent off each lifetime
        Load shaved = refreshLoad(K, PER_MS, DUR, TTL, 0.2, LOAD, true, 32);
        int peakPlain = 0, peakShaved = 0;
        for (int s = 2; s < guarded.perSecond.length; s++) {                   // from the second wave on; the first second is the cold start
            peakPlain = Math.max(peakPlain, guarded.perSecond[s]);
            peakShaved = Math.max(peakShaved, shaved.perSecond[s]);
        }
        double spread = 0.2 * 60;                                                // seconds over which the expiries now fall
        double bound = K / spread + 6 * Math.sqrt(K * (1 / spread) * (1 - 1 / spread));
        notes.append("most refresh reads in one second: " + peakPlain + " without jitter, " + peakShaved + " with up to 20 percent off (bound " + Math.round(bound) + "); shortest gap between reads of a key " + shaved.minGap + " ms\n");
        need(peakPlain >= 0.95 * K, "without jitter the entries made together should expire together, but the busiest second had " + peakPlain);
        need(peakShaved <= bound, "with jitter the busiest second should stay near " + Math.round(K / spread) + ", but had " + peakShaved);
        need(shaved.minGap >= 0.8 * TTL, "with up to 20 percent off, a key was read again after only " + shaved.minGap + " ms");
        need(Math.round(K / (0.8 * 60) * 10) / 10.0 == 20.8, "the bound with jitter: 1,000 / 48 = 20.8");

        System.out.println("OK B-eviction-ttl checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
