// V1 · 2026-12-22 18:56 CST
import java.util.*;

/*
 * Referee for B-change-stream: the store logs each change in the same step as the write, each reader keeps its own position, order holds per key and not across the store, a reader
 * applies a change only if its sequence number is newer than the one last applied for that key, a live move is a snapshot plus a replay from the snapshot's position, and a reader
 * that applies 1,500 of 2,000 changes a second is 500 a second behind (300,000 after 10 minutes, 200 s of work even if writes stopped).
 * Model: a store of rows keyed by name; a change is (sequence number, key, new value or delete); the stream design changes the row and appends the change in one step, the two-step
 * design changes the row, then sends the change in a second step that a crash can skip. A reader's copy keeps the rows, a mark per key (the newest sequence number applied, kept
 * after a delete), a count of stale applications (a change older than one already applied to the same key) and a warehouse of one row per applied change. A crash loses the reader's
 * place since its last saved position and nothing else. Time is whole seconds where it appears.
 * Not run, and why: the price of the log and the throughput of one lane (Q08), which are a bill and a rate; what a real service keeps for how long (a Fact on the page).
 * Bounds worked out before the first run (the run only confirms them):
 *  a. One step against two. Five writes: set a=1, set b=1, set b=2, delete a, set c=1; the crash skips the send of the third and fourth. The store ends {b=2, c=1}; the two-step copy ends
 *     {a=1, b=1, c=1} (a ghost row for a, a stale b), 2 keys wrong and 2 changes lost; the stream copy ends {b=2, c=1}. Random: 10,000 writes over 50 keys, 10 percent deletes, a crash
 *     between the two steps with chance 1 in 50: the stream log holds all 10,000 with sequence numbers 1 to 10,000 and its copy equals the store; in the two-step design the changes lost
 *     equal the crashes, every key that differs has at least one lost change, and every key whose last change was a lost set differs (the new value is unique). Polling: 1,000 rows copied once,
 *     then 100 deleted and 100 updated: a poll scans the 900 rows left, finds the 100 updated and misses the 100 deletes, leaving 100 ghost rows; the stream reader reads 200 changes and
 *     leaves 0 ghosts and 900 rows.
 *  b. Seeing a change twice, one batch. Ten changes to keys a, b, a, c, a, b, d, a, c, b (4 keys) applied and then delivered again because the crash came before the position was saved.
 *     Without the guard the second pass applies all 10 again: 10 extra warehouse rows and 10 - 4 = 6 stale applications (each key's changes but the last are older than the value in the
 *     copy), the copy ends right. With the guard all 10 are skipped, no extra rows, no stale one. Random: 10,000 changes over 8 keys in batches of 10, a crash before the save with chance 1 in 5
 *     (a batch may be delivered again several times, r times): with the guard the warehouse holds exactly 10,000 rows, one per sequence number, 10 r skipped per batch, 0 stale;
 *     without it the warehouse holds 10,000 + 10 (sum of r), and the stale applications equal the sum over batches of r x (10 - distinct keys in the batch); both copies equal the store.
 *  c. Order per key. Six changes alternate between keys a and b with sequence numbers 1 to 6; partition 0 holds a's (1, 3, 5) and partition 1 holds b's (2, 4, 6). A reader that drains
 *     partition 0 and then 1 sees 1, 3, 5, 2, 4, 6: 3 pairs out of order ((3,2), (5,2), (5,4)); the other way round 2, 4, 6, 1, 3, 5 gives 6; taking turns gives 0; each key is in order
 *     every time. Random: 10,000 changes over 40 keys in 4 partitions (key number mod 4): every partition and every key has strictly rising sequence numbers, and draining partition 0,
 *     then 1, 2, 3 puts some pairs out of order.
 *  d. Lag. Writes 2,000 a second, the reader applies 1,500: after t seconds the backlog is 500 t, so 300,000 at t = 600; if writes stop it drains in 300,000 / 1,500 = 200 s (199 s leaves
 *     1,500). The backlog passes 600,000, which is 300 s of writes (the 5 minutes of the pressure), first at t = 1,201 (500 x 1,200 is exactly 600,000). DR-087: (5,000 - 4,000) x 600 = 600,000.
 *     DR-088: 600,000 at a spare 6,000 - 5,000 = 1,000 a second clears in exactly 600 s.
 *  e. Falling off the log. The log keeps the newest 1,200 s of changes, 2,400,000 at 2,000 a second; at second t the writer has written 2,000 t and the first 2,000 t - 2,400,000 are gone. A
 *     reader applying r a second (at most the writer's rate) has lost its place when r t < 2,000 t - 2,400,000, that is t > 2,400,000 / (2,000 - r): r = 1,500 first at t = 4,801, r = 1,900 first
 *     at t = 24,001, and r = 2,000 and r = 2,500 never (checked to second 30,000). At t = 4,800 the reader at 1,500 is exactly at the edge and not lost.
 *  f. Snapshot and replay. 100 keys set to 1 (sequence numbers 1 to 100), snapshot copy taken at position 100, the same keys set to 2 (101 to 200): the snapshot plus the replay from position
 *     100 equals the store (all 2); a replay that starts at 150 leaves k0 to k49 at 1, exactly 50 rows wrong; a replay that starts at 80 (a restart before the snapshot position) with the guard
 *     still equals the store and skips 20. Random: 20,000 writes over 50 keys with 10 percent deletes, a copy built at positions 0, 1, 5,000, 12,345 and 20,000 plus the replay from there equals
 *     the store.
 *  g. The live move. Copying 1,000,000 MB at 200 MB a second takes 5,000 s while changes arrive at 1 MB a second, 5,000 MB. Replaying at 200 MB a second takes 5,000 / 200 = 25 s if
 *     nothing more arrived (DR-131: 1,000,000 / 200 x 1 / 200); with the 1 MB a second still arriving the net drain is 199, so 5,000 / 199 = 25.13 s, which is 26 whole seconds (25 x 199 = 4,975
 *     is short of 5,000, 26 x 199 = 5,174 is past it).
 */
public class BkChangeStream {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-change-stream " + why);
            System.exit(1);
        }
    }

    /** One change: the sequence number it was logged with, the key, and the new value or a delete. */
    static final class Change {
        final long seq;
        final String key;
        final int value;
        final boolean delete;
        Change(long seq, String key, int value, boolean delete) { this.seq = seq; this.key = key; this.value = value; this.delete = delete; }
    }

    /** The store that also logs: one step changes the row and appends the change with the next sequence number. */
    static final class Store {
        final Map<String, Integer> rows = new TreeMap<>();
        final List<Change> log = new ArrayList<>();
        void set(String key, int value) { rows.put(key, value); log.add(new Change(log.size() + 1, key, value, false)); }
        void delete(String key) { rows.remove(key); log.add(new Change(log.size() + 1, key, 0, true)); }
    }

    /** A reader's copy. With the guard it applies a change only if its number is newer than the one last applied for that key; the mark outlives a delete. */
    static final class Copy {
        final boolean guard;
        final Map<String, Integer> rows = new TreeMap<>();
        final Map<String, Long> mark = new HashMap<>();
        long stale = 0, skipped = 0;
        final List<Long> warehouse = new ArrayList<>();
        Copy(boolean guard) { this.guard = guard; }
        void apply(Change c) {
            long seen = mark.getOrDefault(c.key, 0L);
            if (guard && c.seq <= seen) { skipped++; return; }
            if (c.seq < seen) stale++;
            if (c.delete) rows.remove(c.key); else rows.put(c.key, c.value);
            mark.put(c.key, Math.max(seen, c.seq));
            warehouse.add(c.seq);
        }
    }

    /** Apply log[from] to the end of the log, where from is a position (0 is the first change). */
    static void replay(Copy c, List<Change> log, int from) {
        for (int i = from; i < log.size(); i++) c.apply(log.get(i));
    }

    /** n random writes over the given number of keys; every set carries a value no earlier write carried. */
    static Store randomStore(Random rnd, int n, int keys, int deletePercent) {
        Store s = new Store();
        for (int i = 0; i < n; i++) {
            String key = "k" + rnd.nextInt(keys);
            if (rnd.nextInt(100) < deletePercent) s.delete(key); else s.set(key, i + 1);
        }
        return s;
    }

    static int wrongKeys(Map<String, Integer> a, Map<String, Integer> b) {
        Set<String> all = new TreeSet<>(a.keySet());
        all.addAll(b.keySet());
        int wrong = 0;
        for (String k : all) if (!Objects.equals(a.get(k), b.get(k))) wrong++;
        return wrong;
    }

    static int inversions(long[] order) {
        int n = 0;
        for (int i = 0; i < order.length; i++) for (int j = i + 1; j < order.length; j++) if (order[i] > order[j]) n++;
        return n;
    }

    public static void main(String[] args) {
        // a. one step against two
        {
            Store s = new Store();
            Map<String, Integer> rows2 = new TreeMap<>();
            Copy fed = new Copy(true);
            String[] k = {"a", "b", "b", "a", "c"};
            int[] v = {1, 1, 2, 0, 1};
            boolean[] del = {false, false, false, true, false};
            boolean[] crash = {false, false, true, true, false};
            int lost = 0;
            for (int i = 0; i < 5; i++) {
                if (del[i]) { s.delete(k[i]); rows2.remove(k[i]); } else { s.set(k[i], v[i]); rows2.put(k[i], v[i]); }
                if (crash[i]) lost++; else fed.apply(new Change(i + 1, k[i], v[i], del[i]));
            }
            need(s.rows.toString().equals("{b=2, c=1}") && rows2.equals(s.rows), "the store should end {b=2, c=1}, but " + s.rows);
            need(fed.rows.toString().equals("{a=1, b=1, c=1}"), "the two-step copy should end {a=1, b=1, c=1}, but " + fed.rows);
            need(wrongKeys(fed.rows, s.rows) == 2 && lost == 2, "two keys should be wrong and two changes lost in the two-step design");
            Copy viaLog = new Copy(true);
            replay(viaLog, s.log, 0);
            need(viaLog.rows.toString().equals("{b=2, c=1}") && s.log.size() == 5, "the stream copy should end {b=2, c=1} from 5 logged changes, but " + viaLog.rows);
            notes.append("a. five writes, two sends skipped: two-step copy " + fed.rows + " against store " + s.rows + "; stream copy " + viaLog.rows + "\n");
        }
        {
            Random rnd = new Random(20261222L);
            int n = 10_000;
            Store stream = new Store();
            Map<String, Integer> rows2 = new TreeMap<>();
            Copy fed = new Copy(true);
            List<Change> truth = new ArrayList<>();
            boolean[] lostFlag = new boolean[n];
            int crashes = 0;
            for (int i = 0; i < n; i++) {
                String key = "k" + rnd.nextInt(50);
                boolean del = rnd.nextInt(10) == 0;
                boolean crash = rnd.nextInt(50) == 0;
                if (del) stream.delete(key); else stream.set(key, i + 1);
                Change c = new Change(i + 1, key, i + 1, del);
                if (del) rows2.remove(key); else rows2.put(key, i + 1);
                if (crash) { crashes++; lostFlag[i] = true; } else fed.apply(c);
                truth.add(c);
            }
            need(stream.log.size() == n, "the stream log should hold all " + n + " changes, but " + stream.log.size());
            for (int i = 0; i < n; i++) {
                Change c = stream.log.get(i);
                need(c.seq == i + 1 && c.key.equals(truth.get(i).key) && c.delete == truth.get(i).delete, "log entry " + i + " should carry sequence number " + (i + 1) + " and the write's key");
            }
            need(rows2.equals(stream.rows), "both designs should hold the same rows in the store");
            Copy viaLog = new Copy(true);
            replay(viaLog, stream.log, 0);
            need(viaLog.rows.equals(stream.rows) && viaLog.stale == 0 && viaLog.skipped == 0, "the stream copy should equal the store");
            int lostCount = 0;
            Map<String, Integer> lostPerKey = new HashMap<>(), lastIndex = new HashMap<>();
            for (int i = 0; i < n; i++) {
                String key = truth.get(i).key;
                lastIndex.put(key, i);
                if (lostFlag[i]) { lostCount++; lostPerKey.merge(key, 1, Integer::sum); }
            }
            need(lostCount == crashes && crashes == n - fed.warehouse.size(), "the changes lost should equal the crashes, " + crashes + ", but " + lostCount);
            Set<String> all = new TreeSet<>(fed.rows.keySet());
            all.addAll(rows2.keySet());
            int differ = 0;
            for (String key : all) {
                if (!Objects.equals(fed.rows.get(key), rows2.get(key))) {
                    differ++;
                    need(lostPerKey.getOrDefault(key, 0) >= 1, "key " + key + " differs, so it should have lost a change");
                }
            }
            int lastLostSets = 0;
            for (Map.Entry<String, Integer> e : lastIndex.entrySet()) {
                int i = e.getValue();
                if (lostFlag[i] && !truth.get(i).delete) {
                    lastLostSets++;
                    need(!Objects.equals(fed.rows.get(e.getKey()), rows2.get(e.getKey())), "key " + e.getKey() + " lost its last change, a set, so it should differ");
                }
            }
            need(differ >= lastLostSets, "the keys that differ should include every key whose last change was a lost set");
            notes.append("a. 10,000 writes, crash between the two steps 1 in 50: " + crashes + " changes lost, " + differ + " of 50 keys differ; stream log complete, copy equal\n");
        }
        {
            Map<String, Integer> table = new TreeMap<>();
            Copy polled = new Copy(true);
            for (int i = 0; i < 1_000; i++) { table.put("k" + i, 1); polled.rows.put("k" + i, 1); }
            for (int i = 0; i < 100; i++) table.remove("k" + i);
            for (int i = 100; i < 200; i++) table.put("k" + i, 2);
            int scanned = table.size(), found = 0;
            for (int i = 100; i < 200; i++) if (table.get("k" + i) == 2) { polled.rows.put("k" + i, 2); found++; }
            int ghost = 0;
            for (String key : polled.rows.keySet()) if (!table.containsKey(key)) ghost++;
            need(scanned == 900 && found == 100 && ghost == 100, "a poll should scan 900 rows, find 100 updates and leave 100 ghost rows, but " + scanned + ", " + found + ", " + ghost);
            Store s = new Store();
            Copy fromStream = new Copy(true);
            for (int i = 0; i < 1_000; i++) s.set("k" + i, 1);
            replay(fromStream, s.log, 0);
            int already = s.log.size();
            for (int i = 0; i < 100; i++) s.delete("k" + i);
            for (int i = 100; i < 200; i++) s.set("k" + i, 2);
            replay(fromStream, s.log, already);
            int ghost2 = 0;
            for (String key : fromStream.rows.keySet()) if (!s.rows.containsKey(key)) ghost2++;
            need(s.log.size() - already == 200 && ghost2 == 0 && fromStream.rows.size() == 900 && fromStream.rows.equals(s.rows), "the stream reader should read 200 changes and leave 0 ghosts and 900 rows");
            notes.append("a. polling: scans 900 rows, misses 100 deletes (100 ghost rows); stream: reads 200 changes, 0 ghosts\n");
        }

        // b. seeing a change twice
        {
            String[] ks = {"a", "b", "a", "c", "a", "b", "d", "a", "c", "b"};
            List<Change> batch = new ArrayList<>();
            for (int i = 0; i < 10; i++) batch.add(new Change(i + 1, ks[i], i + 1, false));
            Copy blind = new Copy(false), guarded = new Copy(true);
            for (Copy c : new Copy[]{blind, guarded}) { replay(c, batch, 0); replay(c, batch, 0); }
            need(blind.warehouse.size() == 20 && blind.stale == 6 && blind.skipped == 0, "without the guard: 20 rows and 6 stale applications, but " + blind.warehouse.size() + " and " + blind.stale);
            need(guarded.warehouse.size() == 10 && guarded.stale == 0 && guarded.skipped == 10, "with the guard: 10 rows, 0 stale, 10 skipped, but " + guarded.warehouse.size() + ", " + guarded.stale + ", " + guarded.skipped);
            need(blind.rows.equals(guarded.rows), "both copies should end with the same rows");
            Set<String> distinct = new TreeSet<>(Arrays.asList(ks));
            need(distinct.size() == 4 && 10 - distinct.size() == 6, "four distinct keys should give 10 - 4 = 6");
            notes.append("b. one batch delivered twice: without the guard 20 warehouse rows and 6 stale applications; with it 10 rows, 0 stale\n");
        }
        {
            Random rnd = new Random(7_007L);
            Store s = randomStore(rnd, 10_000, 8, 0);
            Copy blind = new Copy(false), guarded = new Copy(true);
            long extraRows = 0, expectedStale = 0, skippedExpected = 0;
            for (int b = 0; b < 1_000; b++) {
                int r = 0;
                while (rnd.nextInt(5) == 0) r++;     // delivered again r times
                List<Change> batch = s.log.subList(10 * b, 10 * b + 10);
                Set<String> distinct = new HashSet<>();
                for (Change c : batch) distinct.add(c.key);
                for (int pass = 0; pass <= r; pass++) { replay(blind, batch, 0); replay(guarded, batch, 0); }
                extraRows += 10L * r;
                skippedExpected += 10L * r;
                expectedStale += (long) r * (10 - distinct.size());
            }
            need(guarded.warehouse.size() == 10_000 && guarded.stale == 0 && guarded.skipped == skippedExpected, "with the guard the warehouse should hold exactly 10,000 rows and " + skippedExpected + " skipped, but " + guarded.warehouse.size() + " and " + guarded.skipped);
            for (int i = 0; i < 10_000; i++) need(guarded.warehouse.get(i) == i + 1, "with the guard row " + i + " should be sequence number " + (i + 1));
            need(blind.warehouse.size() == 10_000 + extraRows, "without the guard the warehouse should hold " + (10_000 + extraRows) + " rows, but " + blind.warehouse.size());
            need(blind.stale == expectedStale, "without the guard the stale applications should be " + expectedStale + ", but " + blind.stale);
            need(blind.rows.equals(s.rows) && guarded.rows.equals(s.rows), "both copies should equal the store");
            need(extraRows > 0 && expectedStale > 0, "the random run should include repeats");
            notes.append("b. 1,000 batches of 10, crash 1 in 5: guard keeps 10,000 rows, 0 stale; without it " + extraRows + " doubled rows and " + expectedStale + " stale applications\n");
        }

        // c. order per key, not across the store
        {
            long[] p0 = {1, 3, 5}, p1 = {2, 4, 6};
            long[] zeroFirst = {1, 3, 5, 2, 4, 6}, oneFirst = {2, 4, 6, 1, 3, 5}, turns = {1, 2, 3, 4, 5, 6};
            need(inversions(zeroFirst) == 3 && inversions(oneFirst) == 6 && inversions(turns) == 0, "the readers should see 3, 6 and 0 pairs out of order");
            need(inversions(p0) == 0 && inversions(p1) == 0, "each key (each partition) should be in order");
            notes.append("c. two partitions: a reader draining 0 then 1 sees 3 pairs out of order, 1 then 0 sees 6, taking turns 0; each key in order every time\n");
        }
        {
            Random rnd = new Random(11_011L);
            Store s = randomStore(rnd, 10_000, 40, 10);
            List<List<Change>> parts = new ArrayList<>();
            for (int p = 0; p < 4; p++) parts.add(new ArrayList<>());
            Map<String, Long> lastOfKey = new HashMap<>();
            for (Change c : s.log) {
                parts.get(Integer.parseInt(c.key.substring(1)) % 4).add(c);
                long before = lastOfKey.getOrDefault(c.key, 0L);
                need(c.seq > before, "key " + c.key + " should have rising sequence numbers");
                lastOfKey.put(c.key, c.seq);
            }
            List<Long> drained = new ArrayList<>();
            for (int p = 0; p < 4; p++) {
                long prev = 0;
                for (Change c : parts.get(p)) { need(c.seq > prev, "partition " + p + " should have rising sequence numbers"); prev = c.seq; drained.add(c.seq); }
            }
            need(drained.size() == 10_000, "every change should sit in one partition");
            int out = 0;
            for (int i = 1; i < drained.size(); i++) if (drained.get(i) < drained.get(i - 1)) out++;
            need(out >= 3, "draining the partitions one after another should put the stream out of order at least at the 3 joins, but " + out);
            notes.append("c. 4 partitions: each partition and each key strictly rising; drained one after another the stream steps back " + out + " times\n");
        }

        // d. lag
        {
            long backlog = 0;
            for (int t = 1; t <= 600; t++) {
                backlog += 2_000 - 1_500;
                need(backlog == 500L * t, "after " + t + " s the backlog should be " + (500 * t) + ", but " + backlog);
            }
            need(backlog == 300_000, "after 10 minutes 300,000 changes should wait");
            long left = backlog;
            int secs = 0;
            while (left > 0) {
                if (secs == 199) need(left == 1_500, "after 199 s 1,500 changes should remain, but " + left);
                left -= Math.min(left, 1_500);
                secs++;
            }
            need(secs == 200 && 300_000 / 1_500 == 200, "draining 300,000 at 1,500 a second should take 200 s, but " + secs);
            long b2 = 0;
            int first = -1;
            for (int t = 1; t <= 1_300 && first < 0; t++) {
                b2 += 500;
                if (t == 1_200) need(b2 == 600_000, "at t = 1,200 the backlog should be exactly 600,000");
                if (b2 > 600_000) first = t;
            }
            need(first == 1_201 && 600_000 / 2_000 == 300, "the backlog should pass 600,000 (300 s of writes) first at t = 1,201, but " + first);
            long g = 0;
            for (int t = 0; t < 600; t++) g += 5_000 - 4_000;
            need(g == 600_000, "DR-087: the gap after 600 s should be 600,000, but " + g);
            long bl = 600_000;
            int catchUp = 0;
            while (bl > 0) { bl -= 6_000 - 5_000; catchUp++; }
            need(catchUp == 600 && 600_000 / (6_000 - 5_000) == 600, "DR-088: 600,000 at a spare 1,000 a second should clear in 600 s, but " + catchUp);
            notes.append("d. reader 1,500 of 2,000 a second: 300,000 behind after 10 minutes, 200 s to drain, 5 minutes of lag passed at t = 1,201\n");
        }

        // e. falling off the log
        {
            long keep = 2_400_000;
            long[] rates = {1_500, 1_900, 2_000, 2_500};
            long[] firstLost = {4_801, 24_001, -1, -1};
            for (int i = 0; i < rates.length; i++) {
                long applied = 0, written = 0, found = -1;
                for (long t = 1; t <= 30_000; t++) {
                    written += 2_000;
                    applied = Math.min(written, applied + rates[i]);
                    long gone = Math.max(0, written - keep);
                    if (applied < gone) { found = t; break; }
                }
                need(found == firstLost[i], "a reader at " + rates[i] + " a second should first lose its place at " + firstLost[i] + ", but " + found);
            }
            long applied = 1_500L * 4_800, written = 2_000L * 4_800;
            need(applied == written - keep, "at t = 4,800 the reader at 1,500 should be exactly at the edge");
            notes.append("e. log keeping 1,200 s: a reader at 1,500 a second falls off at t = 4,801, at 1,900 at t = 24,001, at 2,000 or more never\n");
        }

        // f. snapshot and replay
        {
            Store s = new Store();
            for (int i = 0; i < 100; i++) s.set("k" + i, 1);
            Copy snap = new Copy(true);
            replay(snap, s.log, 0);
            Map<String, Integer> snapshotRows = new TreeMap<>(snap.rows);
            Map<String, Long> snapshotMarks = new HashMap<>(snap.mark);
            for (int i = 0; i < 100; i++) s.set("k" + i, 2);
            need(s.log.size() == 200, "the log should hold 200 changes");
            for (int from : new int[]{100, 150, 80}) {
                Copy c = new Copy(true);
                c.rows.putAll(snapshotRows);
                c.mark.putAll(snapshotMarks);
                replay(c, s.log, from);
                int wrong = wrongKeys(c.rows, s.rows);
                if (from == 100) need(wrong == 0 && c.skipped == 0, "snapshot plus replay from 100 should equal the store");
                if (from == 150) need(wrong == 50 && c.rows.get("k0") == 1 && c.rows.get("k99") == 2, "a replay from 150 should leave exactly 50 rows wrong (k0 to k49), but " + wrong);
                if (from == 80) need(wrong == 0 && c.skipped == 20, "a replay from 80 with the guard should equal the store and skip 20, but " + wrong + " wrong and " + c.skipped + " skipped");
            }
            notes.append("f. 100 keys: snapshot at 100 plus replay equals the store; replay from 150 leaves 50 rows wrong; from 80 the guard skips 20\n");
        }
        {
            Random rnd = new Random(31_013L);
            Store s = randomStore(rnd, 20_000, 50, 10);
            for (int at : new int[]{0, 1, 5_000, 12_345, 20_000}) {
                Store prefix = new Store();
                Copy c = new Copy(true);
                for (int i = 0; i < at; i++) {
                    Change ch = s.log.get(i);
                    if (ch.delete) prefix.delete(ch.key); else prefix.set(ch.key, ch.value);
                    c.apply(ch);
                }
                need(c.rows.equals(prefix.rows), "the snapshot at position " + at + " should equal the store at that point");
                replay(c, s.log, at);
                need(c.rows.equals(s.rows) && c.skipped == 0, "the snapshot at " + at + " plus the replay from there should equal the store, but " + wrongKeys(c.rows, s.rows) + " rows are wrong");
            }
            notes.append("f. 20,000 random writes: copy at positions 0, 1, 5,000, 12,345, 20,000 plus replay equals the store each time\n");
        }

        // g. the live move
        {
            long sizeMb = 1_000_000, speed = 200, change = 1;
            long copySecs = sizeMb / speed;
            long piled = copySecs * change;
            need(copySecs == 5_000 && piled == 5_000, "the copy should take 5,000 s and 5,000 MB should pile up");
            need(sizeMb / speed * change / speed == 25 && piled / speed == 25, "DR-131: the replay should take 25 s if nothing more arrived");
            long left = piled;
            int secs = 0;
            while (left > 0) {
                left -= speed - change;
                secs++;
                if (secs == 25) need(left == 25, "after 25 s of replay 25 MB should remain, but " + left);
            }
            need(secs == 26 && 199 * 25 == 4_975 && 199 * 26 == 5_174 && 199 * 25 < piled && piled <= 199 * 26, "with changes still arriving the replay should take 26 whole seconds (25.13 s), but " + secs);
            notes.append("g. live move: copy 5,000 s, 5,000 MB of changes, replay 25 s if nothing more arrives (DR-131), 25.13 s (26 whole seconds) with 1 MB a second still arriving\n");
        }

        System.out.println("OK B-change-stream checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
