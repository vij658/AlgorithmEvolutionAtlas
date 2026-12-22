// V1 · 2026-12-22 08:30 CST
import java.util.*;

/**
 * Referee for B-cache-aside: read = look in the cache, on a miss read the store and put the value in the cache; write = update
 * the store, then delete the cache entry. The page says the next read then fills it afresh. Every step is its own move, so a
 * reader and a writer can interleave. Counted by hand first (events in order; the reader has 3, a writer 2):
 *  - one reader R1 R2 R3 (look, read store, fill) and one writer W1 W2 interleave in C(5,2) = 10 ways;
 *  - update then delete (W1 = store, W2 = delete): the cache ends holding the old value only if R2 < W1 and W2 < R3, which
 *    forces R1 R2 W1 W2 R3, so 1 of 10;
 *  - delete then update (W1 = delete, W2 = store): the fill R3 comes after the delete (R3 > W1) and the read before the
 *    store update (R2 < W2). The writer sits at positions (a, b) of 5; R3 > W1 fails only for (4, 5); R2 < W2 needs b >= 4;
 *    that leaves (1,4), (2,4), (3,4), (1,5), (2,5), (3,5), so 6 of 10;
 *  - update then set the entry: the old value stays only if R2 < W1 and R3 > W2, the same single order, so 1 of 10;
 *  - two writers, no reader, C(4,2) = 6 orders. Update-then-delete and delete-then-update end with the entry absent in all 6.
 *    Update-then-set ends wrong when the later store write and the later cache write come from different writers:
 *    A1 B1 B2 A2 and B1 A1 A2 B2, so 2 of 6;
 *  - a read that finds the old value in the cache while the store is already updated: the reader's look sits between W1 and W2,
 *    1 of the 3 orders of (look, W1, W2).
 * Then the page's arithmetic, and a least-recently-used cache of 10,000 slots over a million keys read evenly: in steady state
 * the chance that a read finds its key is 10,000 / 1,000,000 = 1 percent.
 */
public class BkCacheAside {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-cache-aside " + why);
            System.exit(1);
        }
    }

    static final int ABSENT = -1;
    static int total, staleEnd;

    /**
     * kinds: R = reader (look, read the store, fill), U = writer that updates the store then deletes the entry,
     * D = writer that deletes the entry then updates the store, S = writer that updates the store then sets the entry.
     * st = {store, cache}. A step that follows a hit does nothing but still takes its place in the order.
     */
    static void walk(String kinds, int[] pc, int[] got, boolean[] hit, int[] st) {
        boolean moved = false;
        for (int a = 0; a < kinds.length(); a++) {
            int steps = kinds.charAt(a) == 'R' ? 3 : 2;
            if (pc[a] >= steps) continue;
            moved = true;
            int[] pc2 = pc.clone(), got2 = got.clone(), st2 = st.clone();
            boolean[] hit2 = hit.clone();
            step(kinds.charAt(a), pc2[a], a, 1 + a, got2, hit2, st2);
            pc2[a]++;
            walk(kinds, pc2, got2, hit2, st2);
        }
        if (!moved) {
            total++;
            if (st[1] != ABSENT && st[1] != st[0]) staleEnd++;
        }
    }

    static void step(char k, int pc, int a, int version, int[] got, boolean[] hit, int[] st) {
        if (k == 'R') {
            if (pc == 0) { if (st[1] != ABSENT) hit[a] = true; }
            else if (hit[a]) return;
            else if (pc == 1) got[a] = st[0];
            else st[1] = got[a];
        } else if (k == 'U') { if (pc == 0) st[0] = version; else st[1] = ABSENT; }
        else if (k == 'D') { if (pc == 0) st[1] = ABSENT; else st[0] = version; }
        else { if (pc == 0) st[0] = version; else st[1] = version; }
    }

    static int[] count(String kinds) {
        total = 0;
        staleEnd = 0;
        walk(kinds, new int[kinds.length()], new int[kinds.length()], new boolean[kinds.length()], new int[]{0, ABSENT});
        return new int[]{total, staleEnd};
    }

    public static void main(String[] args) {
        // one read and one write
        int[] ru = count("RU"), rd = count("RD"), rs = count("RS");
        need(ru[0] == 10 && rd[0] == 10 && rs[0] == 10, "one read and one write interleave in 10 ways, but " + ru[0] + ", " + rd[0] + ", " + rs[0]);
        need(ru[1] == 1, "update then delete leaves the old value in the cache in 1 of 10, but " + ru[1]);
        need(rd[1] == 6, "delete then update leaves the old value in the cache in 6 of 10, but " + rd[1]);
        need(rs[1] == 1, "update then set leaves the old value in the cache in 1 of 10, but " + rs[1]);
        // two writes
        int[] uu = count("UU"), dd = count("DD"), ss = count("SS");
        need(uu[0] == 6 && dd[0] == 6 && ss[0] == 6, "two writes interleave in 6 ways");
        need(uu[1] == 0 && dd[1] == 0, "two deleting writers always leave the entry absent, but " + uu[1] + " and " + dd[1] + " of 6 did not");
        need(ss[1] == 2, "two writers that set the entry leave it wrong in 2 of 6, but " + ss[1]);
        notes.append("one read + one write, of 10 orders the old value stays in the cache: update-then-delete " + ru[1] + ", delete-then-update " + rd[1] + ", update-then-set " + rs[1] + "\n");
        notes.append("two writes, of 6 orders the cache ends wrong: update-then-delete " + uu[1] + ", delete-then-update " + dd[1] + ", update-then-set " + ss[1] + "\n");
        // more actors: a second reader, a second writer; the deleting order never reaches a wrong end without a reader
        int[] ruu = count("RUU"), rru = count("RRU");
        need(ruu[0] == 210 && rru[0] == 560, "three actors interleave in 7!/(3!2!2!) = 210 and 8!/(3!3!2!) = 560 ways, but " + ruu[0] + " and " + rru[0]);
        need(ruu[1] > 0 && rru[1] > 0, "with more actors the old value still gets into the cache");
        notes.append("one read + two writes (update-then-delete): " + ruu[1] + " of " + ruu[0] + "; two reads + one write: " + rru[1] + " of " + rru[0] + "\n");

        // a read that finds the old value after the store has changed: orders of (look, W1, W2) with W1 before W2
        int window = 0, orders = 0;
        for (int look = 0; look < 3; look++) {      // position of the look among the three events
            orders++;
            int store = 0, cache = 0;
            int[] w = {1, 2};                       // the writer's two events in order: store update, delete
            int wi = 0;
            for (int pos = 0; pos < 3; pos++) {
                if (pos == look) { if (cache != ABSENT && cache != store) window++; }
                else { if (w[wi] == 1) store = 1; else cache = ABSENT; wi++; }
            }
        }
        need(orders == 3 && window == 1, "a look between the store update and the delete finds the old value in 1 of 3 orders, but " + window);

        // the page's arithmetic
        need(Math.abs(0.95 * 1 + 0.05 * 10 - 1.45) < 1e-9, "mean time at a 95 percent hit rate is 1.45 ms");
        need(Math.abs(10_000 * (1 - 0.95) - 500) < 1e-9 && Math.abs(10_000 / 500.0 - 20) < 1e-9, "the store sees 500 reads, and 20 times that when the cache is lost");

        // a least-recently-used cache of 10,000 slots over a million keys read evenly
        final int keys = 1_000_000, slots = 10_000, warm = 3_000_000, reads = 3_000_000;
        Random rnd = new Random(2468L);
        LinkedHashMap<Integer, Boolean> lru = new LinkedHashMap<Integer, Boolean>(slots * 2, 0.75f, true) {
            protected boolean removeEldestEntry(Map.Entry<Integer, Boolean> e) { return size() > slots; }
        };
        long hits = 0;
        for (int i = 0; i < warm + reads; i++) {
            int key = rnd.nextInt(keys);
            boolean hit = lru.get(key) != null;
            if (!hit) lru.put(key, Boolean.TRUE);
            else if (i >= warm) hits++;
        }
        double rate = hits / (double) reads, p = slots / (double) keys, sd = Math.sqrt(p * (1 - p) / reads);
        need(Math.abs(rate - p) <= 6 * sd, "evenly read keys: the hit rate should be 0.01, but " + rate);
        notes.append("least-recently-used cache of 10,000 slots, a million keys read evenly: hit rate " + rate + "\n");

        System.out.println("OK B-cache-aside checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
