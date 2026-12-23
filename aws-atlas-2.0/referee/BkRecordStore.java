// V1 · 2026-12-23 00:15 CST
/*
 * B-record-store referee (layer 1). Standard library only, fixed seeds, no clock, no files, no network.
 *
 * What the page claims: scanning costs as many reads as there are records, at most n; with f entries to a page an ordered
 * index needs about log base f of n page reads (4 for 100,000,000 records and f = 100, DR-102); a hash index answers a single-key question in one step, yet with no
 * key order kept it has no way to serve a range; one hot key lands on one page however quickly the index finds it. Fact F458 (limits of one vendor's store)
 * and the story are not played; the cost line (one write for the table plus one for each of its indexes) is a count of
 * moves and is left to the page.
 *
 * Model. Records are sorted keys (strictly increasing even numbers drawn by seed, or the virtual key 3 rank + 1 for a
 * hundred million records that are never stored). The index is built bottom-up: leaf pages of f records, then pages of f
 * pages, until one page remains, and the first key under every page of every level is kept; a lookup reads one page per
 * level, choosing a child by binary search inside the page, and every page read is counted. A scan walks records in
 * order. The hash index maps a key to one of 131,072 buckets with a bit mixer; a second map that keeps key order is the
 * broken variant that shows the range test can fail.
 *
 * Checks (bounds derived before the first run, none widened):
 *  1. 1a: the smallest h with f^h at least n, by integer multiplication, for 14 pairs (n, f): (2,2) 1; (3,2) 2; (5,2) 3;
 *     (100,10) 2; (101,10) 3; (1,000,10) 3; (1,001,10) 4; (10,000,100) 2; (10,001,100) 3; (65,536,16) 4; (65,537,16) 5;
 *     (1,000,000,100) 3; (1,000,001,100) 4; (1,000,000,2) 20; every lookup on the built index reads exactly h pages (all
 *     keys when n is at most 10,001, else 2,000 seeded keys). A single record is left out: the formula says 0 pages, a real
 *     index still reads its one page. 1b: every present key is found and every absent odd key between them is not.
 *     1c: for 99,999,999, 100,000,000 and 100,000,001 virtual records at f = 100 the heights are 4, 4, 5; 1,000 seeded
 *     lookups on each real index read exactly that many pages and find their keys.
 *  2. 2a: a plain scan over 100,000 seeded keys reads rank + 1 records for 1,000 seeded present keys (rank by binary
 *     search) and exactly 100,000 for a key beyond the last.
 *  3. Ranges of 1,000 consecutive keys, 200 seeded, on n = 100,000 and f = 100 (height 3). 3a: the ordered index reads
 *     h + (last rank / f) - (first rank / f) pages and returns exactly those 1,000 keys. 3b: with the bit mixer the
 *     buckets of every range span at least 95 percent of the table (a range misses it with chance 1000 s^999 - 999 s^1000 =
 *     2.84e-21 at s = 0.95, about 5.7e-19 over 200 ranges). 3c: with the order-preserving map every range stays within 5
 *     percent of the table (mean span 0.00999, standard deviation 0.00032). 3d: no bucket holds more than 14 of the keys
 *     (buckets expected over 14, from Poisson(0.7629): 8.3e-10).
 *  4. A stream of 100,000 lookups, 30 percent for one fixed key and 70 percent uniform. 4a: every lookup reads exactly 3 pages
 *     and finds its key. 4b: every hot lookup ends on one leaf, that leaf receives at least (0.30 - 6 sqrt(0.3 x 0.7 /
 *     100,000)) x 100,000 = 29,130 leaf reads, and no other leaf receives more than 140 (union bound over 999 leaves of
 *     Poisson(70): 6e-11).
 */
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Locale;
import java.util.Random;

public class BkRecordStore {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-record-store " + why);
            System.exit(1);
        }
    }

    static void note(String s) {
        notes.append(s).append('\n');
    }

    static String c(long x) {
        return String.format(Locale.ROOT, "%,d", x);
    }

    // ---------- records and the built index ----------
    interface Keys {
        long at(long rank);
    }

    static final class StoredKeys implements Keys {
        final long[] a;

        StoredKeys(long[] a) {
            this.a = a;
        }

        public long at(long rank) {
            return a[(int) rank];
        }
    }

    static final class ThreeTimes implements Keys {
        public long at(long rank) {
            return 3 * rank + 1;
        }
    }

    static long[] seededKeys(int n, long seed) {
        Random rnd = new Random(seed);
        long[] k = new long[n];
        long cur = 0;
        for (int i = 0; i < n; i++) {
            cur += 2L * (1 + rnd.nextInt(20));
            k[i] = cur;
        }
        return k;
    }

    static int heightByLoop(long n, long f) {
        long p = 1;
        int h = 0;
        while (p < n) {
            p *= f;
            h++;
        }
        return Math.max(h, 1);
    }

    static final class PagedIndex {
        final long n;
        final int f;
        final Keys keys;
        final long[][] first;
        final int height;
        long pageReads = 0;
        long lastLeaf = -1;

        PagedIndex(long n, int f, Keys keys) {
            this.n = n;
            this.f = f;
            this.keys = keys;
            ArrayList<long[]> levels = new ArrayList<>();
            levels.add(new long[0]);
            int leafPages = (int) ((n + f - 1) / f);
            long[] cur = new long[leafPages];
            for (int p = 0; p < leafPages; p++) cur[p] = keys.at((long) p * f);
            levels.add(cur);
            while (cur.length > 1) {
                int up = (cur.length + f - 1) / f;
                long[] next = new long[up];
                for (int q = 0; q < up; q++) next[q] = cur[q * f];
                levels.add(next);
                cur = next;
            }
            first = levels.toArray(new long[0][]);
            height = first.length - 1;
        }

        /** Among the children (pages of level l - 1) of page p at level l, the last whose first key is at most key; -1 if none. */
        long child(int l, long p, long key) {
            long[] below = first[l - 1];
            long lo = p * f, hi = Math.min(lo + f, below.length), best = -1;
            while (lo < hi) {
                long mid = (lo + hi) >>> 1;
                if (below[(int) mid] <= key) {
                    best = mid;
                    lo = mid + 1;
                } else {
                    hi = mid;
                }
            }
            return best;
        }

        boolean contains(long key) {
            long p = 0;
            for (int l = height; l >= 2; l--) {
                pageReads++;
                p = child(l, p, key);
                if (p < 0) return false;
            }
            pageReads++;
            lastLeaf = p;
            long lo = p * f, hi = Math.min(lo + f, n);
            while (lo < hi) {
                long mid = (lo + hi) >>> 1;
                long k = keys.at(mid);
                if (k == key) return true;
                if (k < key) lo = mid + 1;
                else hi = mid;
            }
            return false;
        }

        /** Reads the pages that hold the keys from a to b (a is a present key); returns the pages read. */
        long rangeReads(long a, long b, ArrayList<Long> sink) {
            long before = pageReads;
            long p = 0;
            for (int l = height; l >= 2; l--) {
                pageReads++;
                p = child(l, p, a);
            }
            pageReads++;
            while (true) {
                long lo = p * f, hi = Math.min(lo + f, n);
                for (long r = lo; r < hi; r++) {
                    long k = keys.at(r);
                    if (k >= a && k <= b) sink.add(k);
                }
                if (p + 1 < first[1].length && first[1][(int) (p + 1)] <= b) {
                    p++;
                    pageReads++;
                } else {
                    break;
                }
            }
            return pageReads - before;
        }
    }

    static long scanReads(long[] keys, long key) {
        long reads = 0;
        for (long k : keys) {
            reads++;
            if (k == key) break;
        }
        return reads;
    }

    // ---------- part 1: heights on built indexes ----------
    static void partHeights() {
        long[][] pairs = {{2, 2}, {3, 2}, {5, 2}, {100, 10}, {101, 10}, {1_000, 10}, {1_001, 10}, {10_000, 100}, {10_001, 100}, {65_536, 16}, {65_537, 16},
                {1_000_000, 100}, {1_000_001, 100}, {1_000_000, 2}};
        long[] wantHeight = {1, 2, 3, 2, 3, 3, 4, 2, 3, 4, 5, 3, 4, 20};
        long[][] got = new long[pairs.length][], want = new long[pairs.length][];
        long wrongFound = 0;
        for (int i = 0; i < pairs.length; i++) {
            int n = (int) pairs[i][0], f = (int) pairs[i][1];
            long[] keys = seededKeys(n, 20270101L + i);
            PagedIndex idx = new PagedIndex(n, f, new StoredKeys(keys));
            Random rnd = new Random(20270201L + i);
            int lookups = n <= 10_001 ? n : 2_000;
            long min = Long.MAX_VALUE, max = 0;
            for (int j = 0; j < lookups; j++) {
                int rank = n <= 10_001 ? j : rnd.nextInt(n);
                long before = idx.pageReads;
                if (!idx.contains(keys[rank])) wrongFound++;
                long used = idx.pageReads - before;
                min = Math.min(min, used);
                max = Math.max(max, used);
                if (idx.contains(keys[rank] + 1)) wrongFound++;
            }
            got[i] = new long[]{min, max, heightByLoop(n, f)};
            want[i] = new long[]{wantHeight[i], wantHeight[i], wantHeight[i]};
        }
        need(Arrays.deepEquals(got, want), "1a pages read per lookup (min, max, loop height): " + Arrays.deepToString(got));
        need(wrongFound == 0, "1b lookups that found an absent key or missed a present one: " + wrongFound);

        long[] counts = {99_999_999L, 100_000_000L, 100_000_001L};
        long[] expected = {4, 4, 5};
        long[] measured = new long[3];
        long missed = 0;
        for (int i = 0; i < 3; i++) {
            PagedIndex idx = new PagedIndex(counts[i], 100, new ThreeTimes());
            Random rnd = new Random(20270301L + i);
            long min = Long.MAX_VALUE, max = 0;
            for (int j = 0; j < 1_000; j++) {
                long rank = (rnd.nextLong() >>> 1) % counts[i];
                long before = idx.pageReads;
                if (!idx.contains(3 * rank + 1)) missed++;
                long used = idx.pageReads - before;
                min = Math.min(min, used);
                max = Math.max(max, used);
            }
            measured[i] = (min == max && max == idx.height && idx.height == heightByLoop(counts[i], 100)) ? max : -1;
        }
        need(missed == 0 && Arrays.equals(measured, expected), "1c virtual hundred million: reads " + Arrays.toString(measured) + ", missed " + missed);
        note("built indexes: heights for (n, f) pairs " + Arrays.toString(wantHeight) + "; a hundred million records at f = 100 are found in 4 page reads, one record more needs 5");
    }

    // ---------- part 2 and 3: scan, ranges, hash ----------
    static long mix(long x) {
        long z = x + 0x9E3779B97F4A7C15L;
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }

    static void partScanRangeHash() {
        final int n = 100_000, f = 100, buckets = 131_072;
        long[] keys = seededKeys(n, 20270401L);
        Random rnd = new Random(20270402L);
        long scanWrong = 0, scanTotal = 0;
        for (int i = 0; i < 1_000; i++) {
            int rank = rnd.nextInt(n);
            long reads = scanReads(keys, keys[rank]);
            if (reads != Arrays.binarySearch(keys, keys[rank]) + 1L) scanWrong++;
            scanTotal += reads;
        }
        need(scanWrong == 0 && scanReads(keys, keys[n - 1] + 2) == n, "2a scan reads: wrong " + scanWrong + ", absent key " + scanReads(keys, keys[n - 1] + 2));

        PagedIndex idx = new PagedIndex(n, f, new StoredKeys(keys));
        long rangeWrong = 0, hashSlim = 0, orderWide = 0, minReads = Long.MAX_VALUE, maxReads = 0;
        int[] hashBucket = new int[n], orderBucket = new int[n];
        long maxKey = keys[n - 1] + 1;
        int[] occupancy = new int[buckets];
        for (int r = 0; r < n; r++) {
            hashBucket[r] = (int) ((mix(keys[r]) >>> 1) % buckets);
            orderBucket[r] = (int) (keys[r] * (long) buckets / maxKey);
            occupancy[hashBucket[r]]++;
        }
        double minHashSpan = 1, maxOrderSpan = 0;
        for (int i = 0; i < 200; i++) {
            int ra = rnd.nextInt(n - 999), rb = ra + 999;
            ArrayList<Long> got = new ArrayList<>();
            long reads = idx.rangeReads(keys[ra], keys[rb], got);
            minReads = Math.min(minReads, reads);
            maxReads = Math.max(maxReads, reads);
            boolean same = got.size() == 1_000;
            for (int j = 0; same && j < 1_000; j++) same = got.get(j) == keys[ra + j];
            if (reads != idx.height + rb / f - ra / f || !same) rangeWrong++;
            int hLo = Integer.MAX_VALUE, hHi = -1, oLo = Integer.MAX_VALUE, oHi = -1;
            for (int r = ra; r <= rb; r++) {
                hLo = Math.min(hLo, hashBucket[r]);
                hHi = Math.max(hHi, hashBucket[r]);
                oLo = Math.min(oLo, orderBucket[r]);
                oHi = Math.max(oHi, orderBucket[r]);
            }
            double hashSpan = (hHi - hLo + 1.0) / buckets, orderSpan = (oHi - oLo + 1.0) / buckets;
            minHashSpan = Math.min(minHashSpan, hashSpan);
            maxOrderSpan = Math.max(maxOrderSpan, orderSpan);
            if (hashSpan < 0.95) hashSlim++;
            if (orderSpan >= 0.05) orderWide++;
        }
        int maxBucket = 0;
        for (int o : occupancy) maxBucket = Math.max(maxBucket, o);
        need(rangeWrong == 0, "3a ordered range scans with wrong page count or keys: " + rangeWrong);
        need(hashSlim == 0, "3b ranges whose hash buckets span under 95 percent: " + hashSlim);
        need(orderWide == 0, "3c ranges whose order-preserving buckets span 5 percent or more: " + orderWide);
        need(maxBucket <= 14, "3d fullest bucket holds " + maxBucket);
        note("scan: " + c(scanTotal / 1_000) + " records read on average for a present key, " + c(n) + " for an absent one; index height " + idx.height + " pages");
        note("ranges of 1,000 keys: ordered index reads " + minReads + " to " + maxReads + " pages; with the bit mixer the buckets of the narrowest range still span "
                + String.format(Locale.ROOT, "%.4f", minHashSpan) + " of the table, with an order-preserving map at most " + String.format(Locale.ROOT, "%.4f", maxOrderSpan) + "; fullest hash bucket " + maxBucket);

        // ---------- part 4: one hot key ----------
        final int requests = 100_000, hotRank = 54_321, hotLeaf = hotRank / f;
        Random rnd2 = new Random(20270403L);
        long[] leafHits = new long[(n + f - 1) / f];
        long hotRequests = 0, offLeaf = 0, notFound = 0;
        idx.pageReads = 0;
        for (int i = 0; i < requests; i++) {
            boolean hot = rnd2.nextInt(10) < 3;
            int rank = hot ? hotRank : rnd2.nextInt(n);
            if (!idx.contains(keys[rank])) notFound++;
            leafHits[(int) idx.lastLeaf]++;
            if (hot) {
                hotRequests++;
                if (idx.lastLeaf != hotLeaf) offLeaf++;
            }
        }
        need(idx.pageReads == 3L * requests && notFound == 0, "4a pages read " + idx.pageReads + " for " + requests + " lookups, not found " + notFound);
        long second = 0;
        for (int l = 0; l < leafHits.length; l++) if (l != hotLeaf) second = Math.max(second, leafHits[l]);
        double lowest = (0.30 - 6 * Math.sqrt(0.3 * 0.7 / requests)) * requests;
        need(offLeaf == 0 && leafHits[hotLeaf] >= lowest && second <= 140, "4b hot leaf got " + leafHits[hotLeaf] + " (at least " + lowest + "), next busiest " + second + ", hot lookups elsewhere " + offLeaf);
        note("hot key: " + c(hotRequests) + " of " + c(requests) + " lookups, each read 3 pages and ended on leaf " + hotLeaf + ", which received " + c(leafHits[hotLeaf]) + " leaf reads; the next busiest leaf received " + second);
    }

    public static void main(String[] args) {
        partHeights();
        partScanRangeHash();
        System.out.println("OK B-record-store checks=" + checks);
        if (args.length > 0 && args[0].equals("show")) System.out.print(notes);
    }
}
