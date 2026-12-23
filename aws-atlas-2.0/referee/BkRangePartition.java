// V1 · 2026-12-22 20:10 CST
import java.util.*;

/*
 * Referee for B-range-partition: the ordered key space is cut into ranges, each held by one store, with a table of boundaries that everyone must know. The page: a one-week query asks 1 store with weekly ranges and 52 with hash over 52 stores;
 * a week that starts in the middle of a range spans 2 ranges (DR-068); a range that is too big or too hot is split in two at a middle key; keys that grow with time put every new write on the newest range, so the write capacity is one store's,
 * 52 times lower than 52 stores give (DR-067: 52,000 writes against a limit of 5,000 are 10.4 times over it, while hash gives each of 52 stores 1,000); the fix is a bucket in front, key = (hash of id mod 10, time): writes spread over 10
 * stores and a range query asks 10; it also breaks when a few ranges are far more popular than the rest.
 * Model. Universe 1 (exhaustive): 364 days of 1,000 keys, key = day x 1,000 + slot, 364,000 keys; a table is a sorted list of range starts, each with a store; the weekly cut is 52 ranges of 7,000 keys on 52 stores; a split adds a boundary and gives
 * the right half a new store; lookup is a binary search. Two other ways to the same facts, built differently: ownership by painting every key from the ranges (no search), and the stores of a query by looking at every key in it. Universe 2 (writes):
 * 70,000 keys a week (10,000 a day), 52 weekly ranges; 52,000 writes in the newest week (week 51) at 52,000 distinct seeded random keys, arriving in key order, ids 0 to 51,999 in arrival order. Hash design: store = mix(id) mod 52 (a 64-bit mixer).
 * Bucket design: bucket = mix'(id) mod 10, key' = bucket x 3,640,000 + key, ranges by (bucket, week), store = 10 x week + bucket. Ingest with splits: a range that holds more than 5,000 records is split at its median record.
 * Not run, and why: real stores, their capacity and their clocks; a store's capacity is the count of writes it takes.
 * Bounds worked out before the first run (the run only confirms them):
 *  a. The weekly table: 52 ranges of 7,000 keys that tile 0 to 363,999 (first start 0, starts increasing, sizes add up to 364,000); every key is in exactly one range and the binary search agrees with the painting: 0 bad keys. A copy with one start
 *     moved 10 keys back (start 4 := start 3 - 10) must fail both tests: not a tiling, and at least 10 keys (the 10 covered twice) bad.
 *  b. Split the largest range (lowest index among equals) at its middle, over and over: after 52 splits 104 ranges of 3,500, after 156 splits 208 of 1,750, after 364 splits 416 of 875 (7,000 / 2^j), each state a tiling with 0 bad keys, and 416 stores
 *     at the end (52 + 364). One more split of a range of 875 gives 437 and 438 keys. A table from before the first 52 splits sends exactly 52 x 3,500 = 182,000 keys to a wrong store (the right halves moved), the others to the right one.
 *  c. 300 seeded splits at random places of random ranges: 352 ranges, a tiling, 0 bad keys; 2,000 seeded query intervals of 1 to 30,000 keys: the stores found through the table equal the stores found by looking at every key.
 *  d. Queries on the weekly table. The 52 aligned weeks: 1 store by range and 52 by hash (a given store is missed by the 7,000 hashed keys of a week with chance (51/52)^7,000 = 9 x 10^-60). Over the 358 start days of a week that fits (0 to 357): the
 *     52 starts that are multiples of 7 visit 1 store and the other 306 visit 2 (DR-068), hash visits 52 for all 358. A query of k whole weeks (k = 1 to 8) visits k ranges when aligned and k + 1 otherwise, which is ceil(L/R) + 1 for L = k R. For
 *     any length L from 1 to 30 days the most ranges a query can touch is ceil((L - 1)/7) + 1; the drill's ceil(L/7) + 1 is the same except one too high when L is 1 more than a multiple of 7 (L = 1, 8, 15, 22, 29), where the page's case L = 7 is exact.
 *  e. The 52,000 writes of week 51: by weekly range the one store of week 51 takes all 52,000 and no other takes any, 52,000 / 5,000 = 10.4 times its limit (DR-067); by hash each of the 52 stores takes 1,000 +- 6 x 31.3, so 813 to 1,187, 52,000 in all,
 *     each under the limit. In each of the 52 windows of 1,000 consecutive writes the busiest store takes all 1,000 by range and at most 60 by hash (the chance that one store takes 60 or more of 1,000 is below 1.2 x 10^-12, so below 3.1 x 10^-9 for
 *     the 52 x 52 cases).
 *  f. Ingest with splits at the median record whenever a range passes 5,000: every write goes to the last range of the table. Splits come at writes 5,001 + 2,500 j for j = 0 to 18 (each leaves 2,500 records on the left and 2,501 on the right, which fills
 *     again after 2,500 writes), so 19 splits and 71 ranges; 20 stores take writes: 5,001, then 18 stores of 2,500, then 1,999; at the end every range holds at most 4,500 records and the records add up to 52,000. In the 52 windows of 1,000 consecutive
 *     writes a cut falls inside 19 of them, after write 1 or write 501 of its window, so the busiest store takes at least 501 in every window, 999 or 501 in those 19 and 1,000 in the other 33: splitting spreads the volume over time, not the rate.
 *  g. The bucket in front: all 10 stores of week 51 take writes, each 5,200 +- 6 x 68.4 = 4,790 to 5,610, 52,000 in all; a one-week query asks 10 stores when aligned (all 52 weeks) and 20 otherwise (306 of the 358 start days, 52 aligned).
 *  h. Popular ranges: 1,000,000 seeded queries, week w with weight 1/(w+1), a uniform key inside the week. The busiest store is week 0's with share 1/H(52) = 0.22036, so 217,873 to 222,846 queries (11.46 times the fair share 1/52). Split that
 *     range at its middle key: its two halves and week 1's store each have true share 0.11018, so no store takes more than 112,058.
 */
public class BkRangePartition {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-range-partition " + why);
            System.exit(1);
        }
    }

    static final int WEEKS = 52, DAYS = 7 * WEEKS, SLOTS = 1_000, WEEK_KEYS = 7 * SLOTS, K = DAYS * SLOTS;   // 364,000 keys
    static final int FW = 70_000, WRITES = 52_000, LIMIT = 5_000;

    /** A 64-bit mixing hash (the splitmix64 finaliser). */
    static long mix(long z) {
        z += 0x9E3779B97F4A7C15L;
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }

    static int hashStore(long key) { return (int) Long.remainderUnsigned(mix(key), WEEKS); }

    static int bucketOf(long id) { return (int) Long.remainderUnsigned(mix(id + 0x5851F42D4C957F2DL), 10); }

    /** The table of boundaries: range i is [lo[i], hi(i)) and is held by store[i]; cnt[i] is a record count used by the ingest. */
    static final class Table {
        int[] lo = new int[2_048], store = new int[2_048], cnt = new int[2_048];
        int n, end, nextStore;

        Table(int end) { this.end = end; }

        static Table weekly(int weekKeys, int weeks) {
            Table t = new Table(weekKeys * weeks);
            for (int w = 0; w < weeks; w++) {
                t.lo[w] = w * weekKeys;
                t.store[w] = w;
            }
            t.n = weeks;
            t.nextStore = weeks;
            return t;
        }

        Table copy() {
            Table c = new Table(end);
            c.lo = lo.clone();
            c.store = store.clone();
            c.cnt = cnt.clone();
            c.n = n;
            c.nextStore = nextStore;
            return c;
        }

        int hi(int i) { return i + 1 < n ? lo[i + 1] : end; }

        /** The last range whose start is at most key. */
        int rangeOf(int key) {
            int a = 0, b = n - 1;
            while (a < b) {
                int m = (a + b + 1) >>> 1;
                if (lo[m] <= key) a = m; else b = m - 1;
            }
            return a;
        }

        /** Splits range i at key mid (lo < mid < hi); the right half goes to a new store. */
        void split(int i, int mid) {
            need(lo[i] < mid && mid < hi(i), "a split key should lie strictly inside its range");
            System.arraycopy(lo, i + 1, lo, i + 2, n - i - 1);
            System.arraycopy(store, i + 1, store, i + 2, n - i - 1);
            System.arraycopy(cnt, i + 1, cnt, i + 2, n - i - 1);
            lo[i + 1] = mid;
            store[i + 1] = nextStore++;
            cnt[i + 1] = 0;
            n++;
        }

        /** The stores of the ranges that overlap the keys from to to - 1, found through the table. */
        BitSet storesOf(int from, int to) {
            BitSet s = new BitSet();
            for (int i = rangeOf(from), last = rangeOf(to - 1); i <= last; i++) s.set(store[i]);
            return s;
        }
    }

    /** The number of keys that are not in exactly one range when every range is painted, or whose binary-search range differs from the painted one. */
    static int badKeys(Table t) {
        byte[] covered = new byte[t.end];
        int[] painted = new int[t.end];
        for (int i = 0; i < t.n; i++) for (int k = t.lo[i]; k < t.hi(i); k++) { covered[k]++; painted[k] = i; }
        int bad = 0;
        for (int k = 0; k < t.end; k++) if (covered[k] != 1 || t.rangeOf(k) != painted[k]) bad++;
        return bad;
    }

    /** Contiguous and disjoint: the first start is 0, every range is non-empty and the sizes add up to the whole space. */
    static boolean tiles(Table t) {
        if (t.lo[0] != 0) return false;
        long sum = 0;
        for (int i = 0; i < t.n; i++) {
            if (t.hi(i) <= t.lo[i]) return false;
            sum += t.hi(i) - t.lo[i];
        }
        return sum == t.end;
    }

    static boolean allSizes(Table t, int size) {
        for (int i = 0; i < t.n; i++) if (t.hi(i) - t.lo[i] != size) return false;
        return true;
    }

    static BitSet storesByHash(int from, int to) {
        BitSet s = new BitSet();
        for (int k = from; k < to; k++) s.set(hashStore(k));
        return s;
    }

    static int lowerBound(double[] cum, double x) {
        int a = 0, b = cum.length - 1;
        while (a < b) {
            int m = (a + b) >>> 1;
            if (cum[m] >= x) b = m; else a = m + 1;
        }
        return a;
    }

    /** For windows of 1,000 consecutive writes: the busiest store's share in each window; returns {smallest, largest}. */
    static int[] windowMaxima(int[] storeOfWrite, int stores) {
        int lowest = Integer.MAX_VALUE, highest = 0;
        for (int w = 0; w < WRITES / 1_000; w++) {
            int[] c = new int[stores];
            int mx = 0;
            for (int i = w * 1_000; i < (w + 1) * 1_000; i++) mx = Math.max(mx, ++c[storeOfWrite[i]]);
            lowest = Math.min(lowest, mx);
            highest = Math.max(highest, mx);
        }
        return new int[]{lowest, highest};
    }

    public static void main(String[] args) {
        // a. the weekly table, and a broken one
        Table t0 = Table.weekly(WEEK_KEYS, WEEKS);
        need(t0.n == 52 && allSizes(t0, 7_000) && tiles(t0) && badKeys(t0) == 0, "the weekly table should be 52 ranges of 7,000 keys that tile the key space with 0 bad keys");
        Table broken = t0.copy();
        broken.lo[4] = broken.lo[3] - 10;
        int brokenBad = badKeys(broken);
        need(!tiles(broken) && brokenBad >= 10, "a start moved 10 keys back should fail the tiling test and leave at least 10 bad keys, but " + brokenBad);
        notes.append("a. weekly table: 52 ranges of 7,000 keys, a tiling, 0 bad keys over 364,000; with one start moved 10 keys back: not a tiling, " + brokenBad + " bad keys\n");

        // b. splitting the largest range at its middle
        Table cur = t0.copy();
        Table afterFirst = null;
        int[] stops = {52, 156, 364}, wantN = {104, 208, 416}, wantSize = {3_500, 1_750, 875};
        int splits = 0, stop = 0;
        while (stop < stops.length) {
            int best = 0;
            for (int i = 1; i < cur.n; i++) if (cur.hi(i) - cur.lo[i] > cur.hi(best) - cur.lo[best]) best = i;
            int size = cur.hi(best) - cur.lo[best];
            cur.split(best, cur.lo[best] + size / 2);
            splits++;
            if (splits == stops[stop]) {
                need(cur.n == wantN[stop] && allSizes(cur, wantSize[stop]), "after " + stops[stop] + " splits there should be " + wantN[stop] + " ranges of " + wantSize[stop] + " keys, but " + cur.n);
                need(tiles(cur) && badKeys(cur) == 0, "after " + stops[stop] + " splits every key should be in exactly one range");
                if (stop == 0) afterFirst = cur.copy();
                stop++;
            }
        }
        need(cur.nextStore == 416, "after 364 splits there should be 416 stores, but " + cur.nextStore);
        Table odd = cur.copy();
        odd.split(0, odd.lo[0] + 875 / 2);
        need(odd.hi(0) - odd.lo[0] == 437 && odd.hi(1) - odd.lo[1] == 438, "a range of 875 split at its middle should give 437 and 438 keys");
        int wrong = 0;
        for (int k = 0; k < K; k++) if (t0.store[t0.rangeOf(k)] != afterFirst.store[afterFirst.rangeOf(k)]) wrong++;
        need(wrong == 52 * 3_500, "a table from before the first 52 splits should send 182,000 keys to a wrong store, but " + wrong);
        notes.append("b. splitting the largest range at its middle: 52 splits give 104 ranges of 3,500, 156 give 208 of 1,750, 364 give 416 of 875 (always a tiling, 0 bad keys); 875 splits into 437 and 438; a table from before the first 52 splits misroutes "
                + wrong + " of " + K + " keys\n");

        // c. random splits, and queries against looking at every key
        Table rt = Table.weekly(WEEK_KEYS, WEEKS);
        Random rs = new Random(17L);
        for (int c = 0; c < 300; c++) {
            int i = rs.nextInt(rt.n);
            int size = rt.hi(i) - rt.lo[i];
            if (size < 2) { c--; continue; }
            rt.split(i, rt.lo[i] + 1 + rs.nextInt(size - 1));
        }
        need(rt.n == 352 && tiles(rt) && badKeys(rt) == 0, "after 300 random splits there should be 352 ranges that tile the key space with 0 bad keys, but " + rt.n);
        int[] storeAt = new int[K];
        for (int i = 0; i < rt.n; i++) for (int k = rt.lo[i]; k < rt.hi(i); k++) storeAt[k] = rt.store[i];
        Random rq = new Random(23L);
        int touched = 0;
        for (int q = 0; q < 2_000; q++) {
            int from = rq.nextInt(K);
            int to = from + 1 + rq.nextInt(Math.min(30_000, K - from));
            BitSet brute = new BitSet();
            for (int k = from; k < to; k++) brute.set(storeAt[k]);
            BitSet byTable = rt.storesOf(from, to);
            need(brute.equals(byTable), "query " + from + " to " + to + ": the stores found through the table should be the stores of its keys");
            touched += byTable.cardinality();
        }
        notes.append("c. 300 random splits: 352 ranges, a tiling, 0 bad keys; 2,000 random queries touch " + touched + " stores in all and every set equals the stores of the keys\n");

        // d. queries: ranges against hash
        int one = 0, hashAll = 0;
        for (int w = 0; w < WEEKS; w++) {
            if (t0.storesOf(w * WEEK_KEYS, (w + 1) * WEEK_KEYS).cardinality() == 1) one++;
            if (storesByHash(w * WEEK_KEYS, (w + 1) * WEEK_KEYS).cardinality() == WEEKS) hashAll++;
        }
        need(one == 52 && hashAll == 52, "each of the 52 aligned weeks should visit 1 store by range and 52 by hash, but " + one + " and " + hashAll);
        int ones = 0, twos = 0, hashFull = 0, off = 0;
        for (int d = 0; d + 7 <= DAYS; d++) {
            int from = d * SLOTS, to = from + WEEK_KEYS;
            int c = t0.storesOf(from, to).cardinality();
            if (c == 1) ones++;
            else if (c == 2) twos++;
            if (c != (d % 7 == 0 ? 1 : 2)) off++;
            if (storesByHash(from, to).cardinality() == WEEKS) hashFull++;
        }
        need(ones == 52 && twos == 306 && off == 0, "of the 358 start days 52 should visit 1 store and 306 should visit 2, but " + ones + " and " + twos);
        need(hashFull == 358, "hash should visit 52 stores from all 358 start days, but " + hashFull);
        int wholeOff = 0;
        for (int k = 1; k <= 8; k++)
            for (int d = 0; d + 7 * k <= DAYS; d++)
                if (t0.storesOf(d * SLOTS, (d + 7 * k) * SLOTS).cardinality() != (d % 7 == 0 ? k : k + 1)) wholeOff++;
        need(wholeOff == 0, "a query of k whole weeks should visit k ranges when aligned and k + 1 otherwise (" + wholeOff + " starts differ)");
        int formulaOff = 0, drillHigh = 0;
        StringBuilder drillNote = new StringBuilder();
        for (int len = 1; len <= 30; len++) {
            int mostRanges = 0;
            for (int d = 0; d + len <= DAYS; d++) mostRanges = Math.max(mostRanges, t0.storesOf(d * SLOTS, (d + len) * SLOTS).cardinality());
            if (mostRanges != (len + 5) / 7 + 1) formulaOff++;
            int drill = (len + 6) / 7 + 1;
            if (drill != mostRanges) { drillHigh++; drillNote.append(" L=" + len + ":" + mostRanges + " (formula " + drill + ")"); }
            need((drill == mostRanges) == (len % 7 != 1), "the drill formula should be exact except when the length is 1 more than a multiple of 7, but not for L = " + len);
        }
        need(formulaOff == 0, "the most ranges a query of L days can touch should be ceil((L - 1)/7) + 1 for all L from 1 to 30 (" + formulaOff + " differ)");
        notes.append("d. one-week queries: 52 aligned weeks visit 1 store by range and 52 by hash; over the 358 start days " + ones + " visit 1 store and " + twos + " visit 2, hash 52 for " + hashFull + "; k whole weeks visit k or k + 1 ranges; the most ranges for L = 1 to 30 days is ceil((L-1)/7)+1, "
                + "so the drill's ceil(L/7)+1 is one high for" + drillNote + "\n");

        // e. a week of writes: range against hash
        Random rw = new Random(31L);
        Integer[] pool = new Integer[FW];
        for (int i = 0; i < FW; i++) pool[i] = 51 * FW + i;
        Collections.shuffle(Arrays.asList(pool), rw);
        int[] wkey = new int[WRITES];
        for (int i = 0; i < WRITES; i++) wkey[i] = pool[i];
        Arrays.sort(wkey);
        Table wk = Table.weekly(FW, WEEKS);
        long[] loadR = new long[WEEKS], loadH = new long[WEEKS];
        int[] storeR = new int[WRITES], storeH = new int[WRITES];
        for (int i = 0; i < WRITES; i++) {
            storeR[i] = wk.store[wk.rangeOf(wkey[i])];
            storeH[i] = hashStore(i);
            loadR[storeR[i]]++;
            loadH[storeH[i]]++;
        }
        int rangeStores = 0;
        for (long l : loadR) if (l > 0) rangeStores++;
        need(rangeStores == 1 && loadR[51] == WRITES, "by weekly range one store should take all 52,000 writes, but " + rangeStores + " stores, " + loadR[51] + " on the newest");
        need(loadR[51] * 10 == 104L * LIMIT, "52,000 writes against a limit of 5,000 should be 10.4 times over");
        long hashSum = 0, hashMin = Long.MAX_VALUE, hashMax = 0;
        for (long l : loadH) { hashSum += l; hashMin = Math.min(hashMin, l); hashMax = Math.max(hashMax, l); }
        need(hashSum == WRITES && hashMin >= 813 && hashMax <= 1_187, "by hash each of 52 stores should take 813 to 1,187 of 52,000 writes, but " + hashMin + " to " + hashMax + " (sum " + hashSum + ")");
        int[] wr = windowMaxima(storeR, WEEKS), wh = windowMaxima(storeH, WEEKS);
        need(wr[0] == 1_000 && wr[1] == 1_000, "by range the busiest store should take all 1,000 writes of every window, but " + wr[0] + " to " + wr[1]);
        need(wh[1] <= 60, "by hash the busiest store should take at most 60 of 1,000 writes in every window, but " + wh[1]);
        notes.append("e. 52,000 writes in the newest week: by range 1 store takes all " + loadR[51] + " (10.4 times a limit of 5,000); by hash 52 stores take " + hashMin + " to " + hashMax + "; in windows of 1,000 writes the busiest store takes " + wr[0] + " by range and at most " + wh[1] + " by hash\n");

        // f. ingest with splits at the median record
        Table tt = Table.weekly(FW, WEEKS);
        long[] clientWrites = new long[2_048];
        int[] storeS = new int[WRITES];
        int cuts = 0, notLast = 0;
        for (int i = 0; i < WRITES; i++) {
            int r = tt.rangeOf(wkey[i]);
            if (r != tt.n - 1) notLast++;
            storeS[i] = tt.store[r];
            clientWrites[tt.store[r]]++;
            tt.cnt[r]++;
            if (tt.cnt[r] > LIMIT) {
                int c = tt.cnt[r];
                int firstIdx = i - c + 1;
                int mid = wkey[firstIdx + c / 2];
                tt.split(r, mid);
                tt.cnt[r] = c / 2;
                tt.cnt[r + 1] = c - c / 2;
                cuts++;
            }
        }
        need(notLast == 0, "every write should go to the last range of the table, but " + notLast + " did not");
        need(cuts == 19 && tt.n == 71, "the ingest should split 19 times into 71 ranges, but " + cuts + " and " + tt.n);
        int writers = 0;
        for (int s = 0; s < tt.nextStore; s++) if (clientWrites[s] > 0) writers++;
        boolean loadsOk = clientWrites[51] == 5_001 && clientWrites[70] == 1_999;
        for (int s = 52; s <= 69; s++) loadsOk &= clientWrites[s] == 2_500;
        need(writers == 20 && loadsOk, "20 stores should take writes: 5,001, then 18 of 2,500, then 1,999 (" + writers + " stores)");
        long recSum = 0;
        int recMax = 0;
        for (int i = 0; i < tt.n; i++) { recSum += tt.cnt[i]; recMax = Math.max(recMax, tt.cnt[i]); }
        need(recSum == WRITES && recMax == 4_500, "the ranges should hold 52,000 records, at most 4,500 each, but " + recSum + " and " + recMax);
        int[] ws = windowMaxima(storeS, 2_048);
        need(ws[0] == 501 && ws[1] == 1_000, "with splits the busiest store should take 501 to 1,000 of every 1,000 writes, but " + ws[0] + " to " + ws[1]);
        notes.append("f. ingest with splits at 5,000 records: " + cuts + " splits, " + tt.n + " ranges, " + writers + " stores took writes (" + clientWrites[51] + ", then 2,500 each, then " + clientWrites[70] + "), every range at most " + recMax
                + " records; every write went to the last range; in windows of 1,000 writes the busiest store still takes " + ws[0] + " to " + ws[1] + " (hash: at most " + wh[1] + ")\n");

        // g. a bucket in front
        int kt = FW * WEEKS;
        Table bt = new Table(10 * kt);
        for (int b = 0; b < 10; b++) for (int w = 0; w < WEEKS; w++) {
            bt.lo[b * WEEKS + w] = b * kt + w * FW;
            bt.store[b * WEEKS + w] = 10 * w + b;
        }
        bt.n = 10 * WEEKS;
        bt.nextStore = 10 * WEEKS;
        long[] loadB = new long[10 * WEEKS];
        for (int i = 0; i < WRITES; i++) loadB[bt.store[bt.rangeOf(bucketOf(i) * kt + wkey[i])]]++;
        int bStores = 0;
        long bSum = 0, bMin = Long.MAX_VALUE, bMax = 0;
        for (int s = 510; s < 520; s++) { if (loadB[s] > 0) bStores++; bSum += loadB[s]; bMin = Math.min(bMin, loadB[s]); bMax = Math.max(bMax, loadB[s]); }
        need(bStores == 10 && bSum == WRITES && bMin >= 4_790 && bMax <= 5_610, "with a bucket in front 10 stores should take 4,790 to 5,610 writes each, but " + bStores + " stores, " + bMin + " to " + bMax + " (sum " + bSum + ")");
        int ten = 0, twenty = 0, bOff = 0;
        for (int d = 0; d + 7 <= DAYS; d++) {
            BitSet u = new BitSet();
            for (int b = 0; b < 10; b++) u.or(bt.storesOf(b * kt + d * 10_000, b * kt + d * 10_000 + FW));
            int c = u.cardinality();
            if (c == 10) ten++;
            else if (c == 20) twenty++;
            if (c != (d % 7 == 0 ? 10 : 20)) bOff++;
        }
        need(ten == 52 && twenty == 306 && bOff == 0, "with a bucket in front a one-week query should ask 10 stores (52 start days) or 20 (306), but " + ten + " and " + twenty);
        notes.append("g. bucket in front: the 10 stores of the newest week take " + bMin + " to " + bMax + " writes each (against " + loadR[51] + " on one store); a one-week query asks 10 stores (aligned) or 20 (" + ten + " and " + twenty + " of 358 start days)\n");

        // h. a few ranges far more popular
        double[] cumW = new double[WEEKS];
        double tw = 0;
        for (int w = 0; w < WEEKS; w++) { tw += 1.0 / (w + 1); cumW[w] = tw; }
        Random rz = new Random(41L);
        int nq = 1_000_000;
        int[] qkey = new int[nq];
        Table zt = Table.weekly(FW, WEEKS);
        long[] loadZ = new long[WEEKS];
        for (int q = 0; q < nq; q++) {
            int w = lowerBound(cumW, rz.nextDouble() * tw);
            qkey[q] = w * FW + rz.nextInt(FW);
            loadZ[zt.store[zt.rangeOf(qkey[q])]]++;
        }
        long busiest = 0;
        int busiestStore = -1;
        for (int s = 0; s < WEEKS; s++) if (loadZ[s] > busiest) { busiest = loadZ[s]; busiestStore = s; }
        need(busiestStore == 0 && busiest >= 217_873 && busiest <= 222_846, "the busiest store should be week 0's with 217,873 to 222,846 of 1,000,000 queries, but store " + busiestStore + " with " + busiest);
        Table z2 = zt.copy();
        z2.split(0, FW / 2);
        long[] loadZ2 = new long[z2.nextStore];
        for (int q = 0; q < nq; q++) loadZ2[z2.store[z2.rangeOf(qkey[q])]]++;
        long after = 0;
        for (long l : loadZ2) after = Math.max(after, l);
        need(after <= 112_058, "after splitting the hottest range no store should take more than 112,058 queries, but " + after);
        notes.append("h. popular ranges: the busiest of 52 stores takes " + busiest + " of 1,000,000 queries (" + String.format("%.2f", busiest * 52.0 / nq) + " times the fair share); after splitting that range at its middle key no store takes more than " + after + "\n");

        System.out.println("OK B-range-partition checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
