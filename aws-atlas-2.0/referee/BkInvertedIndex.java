// V1 · 2026-12-22 22:22 CST
/*
 * B-inverted-index referee (layer 3). Standard library only, fixed seeds, no clock, no files, no network.
 *
 * What the page says: for each word keep a posting list, the sorted ids of the documents that hold it; a query for two
 * words walks two lists side by side and keeps the ids found in both, so the work follows the length of the lists and
 * not the size of the collection; adding a document adds its id to the list of every distinct word it holds (200
 * distinct words touch 200 lists); new documents wait in a small fresh index that is merged into the big one later, so
 * they show up after a delay, and deletes are marks that a later merge cleans; it breaks when a word is in most
 * documents (a scan again), and on the split: over 50 shards by document every query asks all 50 and waits for the
 * slowest (DR-128, 39.5 percent), by word one popular word lands on one hot shard. Q07FanOut checks the formula of the
 * tail of a fan-out; this class checks the index itself.
 *
 * Checks (every number derived by hand, or by arithmetic, before the first run; bounds are 6 sigma or exact):
 *  1. Identity with a scan. 20,000 documents of 40 tokens drawn from a Zipf law over 2,000 words (the most common word
 *     is in 99.5 percent of the documents, the rare ones in a few). 600 queries of 2 words (400) or 3 words (200): the
 *     walk over the lists gives the same ids as testing every document; both empty and non-empty answers occur. The
 *     entries number the distinct words of all documents and every list is strictly ascending. A walk over two lists
 *     reads at most their total length. Broken: the same lists in shuffled order give a wrong answer at least once.
 *  2. The pressure and DR-082. 10^9 documents x 10,000 bytes = 10^13 bytes; at 10^9 bytes a second: 10,000 s. A word in
 *     90 percent of 10^9 documents with 4-byte entries is 3.6 x 10^9 bytes, 3.6 s at that speed (a scan again); in
 *     1 percent 4 x 10^7 bytes, 0.04 s. DR-082 with 10,000,000 documents, a common word in 1 in 5 and two rare words in 1
 *     in 1,000 (integer draws): the three lists total 2,020,000 entries within 6 sigma = 6 x sqrt(1,265^2 + 2 x 100^2)
 *     = 7,640; the common list is 100 times the two rare ones together, within 5 percent (relative sd 0.06 and 0.7
 *     percent). Reading the three lists whole costs their total (a chained walk reads each list once and the
 *     intermediate list once more; each walk reads at most its two inputs); the skip-ahead (merge the two rare lists, then
 *     binary-search the common list for each id found in both) gives the same ids for at most 20,850 + 21 x 40 =
 *     21,690 reads and probes (the two rare lists total 20,000 +- 6 x 141; ids in both are Poisson with mean 10, below
 *     40; 21 probes is ceil(log2) of 2,100,000), so at least 90 times less (2,012,360 / 21,690 = 92.8). Starting from the
 *     common word instead reads at least its whole list.
 *  3. Writes multiply. One entry per distinct word of each document: appends equal the distinct words; a 500-token
 *     email of 200 distinct words touches 200 lists with 200 appends; indexing every token instead makes 500 appends
 *     (200 lists, entries repeated) and gives a wrong answer (repeated ids) in at least one query. DR-081: 10^7 x 300 x
 *     4 = 12 x 10^9 bytes; a model of 5,000 documents of exactly 300 distinct words has 1,500,000 entries, 6,000,000
 *     bytes, and x 2,000 = 12 x 10^9.
 *  4. Fresh index, refresh, merge, deletes. 3,000 ticks, one document a tick (30 tokens from a Zipf law over 300 words
 *     and one marker word of its own). The new documents wait in a buffer; every 10 ticks (end of ticks 9, 19, ...)
 *     the buffer becomes a segment, so a document made at tick d is searchable from tick 10 x ceil((d + 1) / 10) - 1,
 *     a delay of 0 to 9 ticks (9 when d is a multiple of 10, 0 when d + 1 is). A delete is a mark; queries skip marked ids.
 *     Every 37 ticks (end of ticks 36, 73, ..., 81 times in 3,000) all segments are merged into one without the marked
 *     documents. Over all of it: every 2-word query equals a scan of the searchable, not deleted documents (2 x 3,000
 *     queries); a probe of each document's marker in the 20 ticks from its birth sees it exactly when it is searchable
 *     and not deleted; the first sighting is on the day above for every document not deleted before; the entries held
 *     equal the sum of the distinct words of the documents in segments and not yet cleaned (every 7th tick); each merge
 *     leaves exactly the entries before minus those of the marked documents it merged; after each merge the marks left
 *     are exactly the deleted documents still in the buffer. Broken: queries that ignore the marks, and a merge that
 *     clears every mark (a document deleted while in the buffer comes back after the next refresh) each give a wrong
 *     answer and a probe that sees a deleted document, at least once.
 *  5. The split over 50 shards. By document (id mod 50): the union of the 50 answers equals the unsplit answer for 300
 *     queries; 50 calls a query, exactly; asking 49 shards loses answers at least once. By word (word mod 50): 1 or 2
 *     calls a query. 200,000 word lookups drawn from the same law: the shard of the most common word gets at least
 *     N p1 - 6 sqrt(N p1 (1 - p1)) lookups (p1 = 1 / H(2000) = 0.1223, so 23,575 of a mean 4,000: at least 5.5 times the
 *     mean); by document the entries read per shard are within 15 percent of the mean (relative sd of the total about
 *     0.7 percent) and sum to the unsplit total. DR-128: 100 x (1 - 0.99^50) = 39.49939329; 400,000 simulated queries
 *     over 50 shards that are slow 1 time in 100 land within 6 sigma (0.0046) of it; by word the chance is
 *     0.01 x P(same shard) + 0.0199 x P(two shards), computed from the law, also within 6 sigma, and the by-document
 *     chance is at least 15 times the by-word chance (0.395 / 0.0199 = 19.9).
 * Not modelled: scoring and the best k (B-ranked-index), compression, positions of words in a document.
 */
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Random;

public class BkInvertedIndex {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-inverted-index " + why);
            System.exit(1);
        }
    }

    static void eq(String what, long got, long want) {
        need(got == want, what + ": got " + got + ", want " + want);
    }

    static void note(String s) {
        notes.append(s).append('\n');
    }

    public static void main(String[] args) {
        partIdentity();
        partPressure();
        partWrites();
        partSegments();
        partSplit();
        System.out.println("OK B-inverted-index checks=" + checks);
        if (args.length > 0 && args[0].equals("show")) System.out.print(notes);
    }

    // ------------------------------------------------------------------ the corpus

    static double[] zipfCum(int v) {
        double[] c = new double[v];
        double s = 0;
        for (int i = 0; i < v; i++) {
            s += 1.0 / (i + 1);
            c[i] = s;
        }
        return c;
    }

    static int zipf(Random g, double[] cum) {
        double u = g.nextDouble() * cum[cum.length - 1];
        int lo = 0, hi = cum.length - 1;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (cum[mid] > u) hi = mid;
            else lo = mid + 1;
        }
        return lo;
    }

    static final int V = 2000, N = 20_000, TOK = 40;
    static final double[] CUM = zipfCum(V);
    static final int[][] tokens = new int[N][], distinct = new int[N][];

    static {
        Random g = new Random(20261230L);
        for (int d = 0; d < N; d++) {
            int[] t = new int[TOK];
            for (int i = 0; i < TOK; i++) t[i] = zipf(g, CUM);
            tokens[d] = t;
            int[] s = t.clone();
            Arrays.sort(s);
            int m = 0;
            for (int i = 0; i < TOK; i++) if (i == 0 || s[i] != s[i - 1]) s[m++] = s[i];
            distinct[d] = Arrays.copyOf(s, m);
        }
    }

    /** Posting lists, ascending ids: one entry per distinct word of each document, or (broken) one per token. */
    static int[][] build(boolean perToken, long[] appends) {
        int[] len = new int[V];
        for (int d = 0; d < N; d++) for (int w : perToken ? tokens[d] : distinct[d]) len[w]++;
        int[][] lists = new int[V][];
        for (int w = 0; w < V; w++) lists[w] = new int[len[w]];
        int[] at = new int[V];
        long a = 0;
        for (int d = 0; d < N; d++) {
            for (int w : perToken ? tokens[d] : distinct[d]) {
                lists[w][at[w]++] = d;
                a++;
            }
        }
        appends[0] = a;
        return lists;
    }

    static long walkReads;

    /** The page's walk: two lists side by side, keep the ids found in both. */
    static int[] walk(int[] a, int[] b) {
        int[] out = new int[Math.min(a.length, b.length)];
        int i = 0, j = 0, m = 0;
        while (i < a.length && j < b.length) {
            if (a[i] == b[j]) {
                out[m++] = a[i];
                i++;
                j++;
            } else if (a[i] < b[j]) {
                i++;
            } else {
                j++;
            }
        }
        walkReads += i + j;
        return Arrays.copyOf(out, m);
    }

    /** The truth: test every document. */
    static int[] scan(int[] words) {
        int[] out = new int[N];
        int m = 0;
        for (int d = 0; d < N; d++) {
            boolean all = true;
            for (int w : words) {
                if (Arrays.binarySearch(distinct[d], w) < 0) {
                    all = false;
                    break;
                }
            }
            if (all) out[m++] = d;
        }
        return Arrays.copyOf(out, m);
    }

    static int[] queryWords(Random g, int k, double[] cum) {
        int[] words = new int[k];
        for (int i = 0; i < k; i++) {
            int w;
            boolean dup;
            do {
                w = zipf(g, cum);
                dup = false;
                for (int j = 0; j < i; j++) if (words[j] == w) dup = true;
            } while (dup);
            words[i] = w;
        }
        return words;
    }

    // ------------------------------------------------------------------ 1. identity with a scan

    static void partIdentity() {
        long[] ap = new long[1];
        int[][] lists = build(false, ap);
        long distinctTotal = 0;
        for (int d = 0; d < N; d++) distinctTotal += distinct[d].length;
        long sumLen = 0, notAscending = 0;
        for (int w = 0; w < V; w++) {
            sumLen += lists[w].length;
            for (int i = 1; i < lists[w].length; i++) if (lists[w][i] <= lists[w][i - 1]) notAscending++;
        }
        eq("1a appends, one per distinct word of each document", ap[0], distinctTotal);
        eq("1a entries held", sumLen, distinctTotal);
        eq("1b list positions out of order", notAscending, 0);

        int[][] shuffled = new int[V][];
        Random sh = new Random(20261231L);
        for (int w = 0; w < V; w++) {
            shuffled[w] = lists[w].clone();
            for (int i = shuffled[w].length - 1; i > 0; i--) {
                int j = sh.nextInt(i + 1);
                int tmp = shuffled[w][i];
                shuffled[w][i] = shuffled[w][j];
                shuffled[w][j] = tmp;
            }
        }
        Random g = new Random(20261232L);
        int queries = 600, wrong = 0, wrongBroken = 0, empty = 0, nonEmpty = 0, overBound = 0, twoWord = 0;
        long walked = 0, lengths = 0;
        for (int q = 0; q < queries; q++) {
            int k = (q % 3 == 2) ? 3 : 2;
            int[] words = queryWords(g, k, CUM);
            int[] truth = scan(words);
            walkReads = 0;
            int[] got = lists[words[0]];
            int[] bad = shuffled[words[0]];
            for (int i = 1; i < k; i++) {
                got = walk(got, lists[words[i]]);
                bad = walk(bad, shuffled[words[i]]);
            }
            if (!Arrays.equals(got, truth)) wrong++;
            if (!Arrays.equals(bad, truth)) wrongBroken++;
            if (truth.length == 0) empty++;
            else nonEmpty++;
            if (k == 2) {
                twoWord++;
                long total = (long) lists[words[0]].length + lists[words[1]].length;
                // the walk over the correct lists was the first of the two walks per round: recompute its reads alone
                walkReads = 0;
                walk(lists[words[0]], lists[words[1]]);
                if (walkReads > total) overBound++;
                walked += walkReads;
                lengths += total;
            }
        }
        eq("1c queries", queries, 600);
        eq("1c answers that differ from the scan", wrong, 0);
        need(empty >= 1 && nonEmpty >= 1, "1c both empty and non-empty answers must occur, empty " + empty + ", non-empty " + nonEmpty);
        eq("1d two-word queries whose walk read more than the two lists hold", overBound, 0);
        need(walked <= lengths, "1d reads over all two-word queries, " + walked + ", within the lists' total, " + lengths);
        need(wrongBroken >= 1, "1e shuffled lists must give a wrong answer at least once");
        note("a. " + N + " documents, " + distinctTotal + " entries; " + queries + " queries: " + nonEmpty + " answered, " + empty
                + " empty, 0 differ from the scan; shuffled lists wrong in " + wrongBroken + "; two-word walks read " + walked
                + " of " + lengths + " entries held in their lists");
    }

    // ------------------------------------------------------------------ 2. the pressure and DR-082

    static int[] grow(int[] a, int n) {
        return Arrays.copyOf(a, n);
    }

    static void partPressure() {
        long docs = 1_000_000_000L, size = 10_000, speed = 1_000_000_000L;
        eq("2a the collection in bytes", docs * size, 10_000_000_000_000L);
        eq("2a seconds to read it at 1 GB a second", docs * size / speed, 10_000);
        eq("2b a word in 90 percent of the documents, 4-byte entries, in bytes", docs * 90 / 100 * 4, 3_600_000_000L);
        eq("2b read at 1 GB a second, tenths of a second", docs * 90 / 100 * 4 * 10 / speed, 36);
        eq("2b a word in 1 percent of the documents, in bytes", docs / 100 * 4, 40_000_000L);
        eq("2b read at 1 GB a second, hundredths of a second", docs / 100 * 4 * 100 / speed, 4);

        int n = 10_000_000;
        Random g = new Random(20261233L);
        int[] a = new int[2_100_000], b = new int[20_000], c = new int[20_000];
        int la = 0, lb = 0, lc = 0, bothRare = 0, allThree = 0;
        int[] bc = new int[1_000], all3 = new int[1_000];
        for (int d = 0; d < n; d++) {
            boolean ha = g.nextInt(5) == 0, hb = g.nextInt(1000) == 0, hc = g.nextInt(1000) == 0;
            if (ha) a[la++] = d;
            if (hb) b[lb++] = d;
            if (hc) c[lc++] = d;
            if (hb && hc) {
                bc[bothRare++] = d;
                if (ha) all3[allThree++] = d;
            }
        }
        need(la < a.length && lb < b.length && lc < c.length, "2c list buffers large enough");
        int[] listA = grow(a, la), listB = grow(b, lb), listC = grow(c, lc);
        int[] truthBC = grow(bc, bothRare), truth3 = grow(all3, allThree);
        long total = (long) la + lb + lc;
        need(Math.abs(total - 2_020_000L) <= 7_640, "2c the three lists total " + total + ", expected 2,020,000 within 7,640");
        eq("2c the drill's expected total, 10,000,000 x (200 + 2) / 1,000", 10_000_000L * (200 + 2) / 1000, 2_020_000L);
        double ratio = (double) la / (lb + lc);
        need(ratio > 95 && ratio < 105, "2c the common list is about 100 times the two rare lists together, ratio " + ratio);

        walkReads = 0;
        int[] viaAB = walk(listA, listB);
        long readsAB = walkReads;
        walkReads = 0;
        int[] viaNaive = walk(viaAB, listC);
        long readsABC = walkReads;
        walkReads = 0;
        int[] rareBoth = walk(listB, listC);
        long mergeReads = walkReads;
        long probes = 0;
        int[] viaSkip = new int[rareBoth.length];
        int m = 0;
        for (int x : rareBoth) {
            int lo = 0, hi = listA.length;
            while (lo < hi) {
                probes++;
                int mid = (lo + hi) >>> 1;
                if (listA[mid] < x) lo = mid + 1;
                else hi = mid;
            }
            if (lo < listA.length && listA[lo] == x) viaSkip[m++] = x;
        }
        viaSkip = Arrays.copyOf(viaSkip, m);
        need(Arrays.equals(viaNaive, truth3), "2d the three-way walk gives the ids that hold all three words");
        need(Arrays.equals(viaSkip, truth3), "2d the skip-ahead gives the same ids");
        need(Arrays.equals(rareBoth, truthBC), "2d the two rare lists meet exactly where both words are held");
        need(rareBoth.length >= 1 && rareBoth.length <= 40, "2d ids in both rare lists, expected about 10, got " + rareBoth.length);
        need(probes <= 21L * rareBoth.length, "2d at most 21 probes for each id");
        long skipCost = mergeReads + probes;
        need(skipCost <= 21_690, "2e skip-ahead cost " + skipCost + " within 21,690");
        need(total >= 90 * skipCost, "2e reading the lists whole costs at least 90 times the skip-ahead: " + total + " against " + skipCost);
        need(readsAB <= (long) la + lb, "2e the first walk reads no more than the two lists it was given");
        need(readsABC <= (long) viaAB.length + lc, "2e the second walk reads no more than the shorter list it got and the third");
        need(readsAB + readsABC <= total + viaAB.length, "2e the chain reads each list once and the intermediate list once more");
        long fromCommon = listA.length + listB.length;           // merging the common list with one rare list reads both whole
        need(fromCommon >= la, "2f starting from the common word reads at least its list: " + fromCommon);
        need(fromCommon >= 90 * skipCost, "2f starting from the common word costs at least 90 times the skip-ahead");
        note("b. DR-082: lists " + la + " + " + lb + " + " + lc + " = " + total + " entries; both rare words " + rareBoth.length
                + " ids, all three " + truth3.length + "; skip-ahead " + mergeReads + " reads + " + probes + " probes = " + skipCost
                + ", " + (total / skipCost) + " times less than reading the lists whole");
    }

    // ------------------------------------------------------------------ 3. writes multiply

    /** Add document id to the list of each word; returns the entries added. */
    static int insert(HashMap<Integer, ArrayList<Integer>> idx, int id, int[] toks, boolean perToken) {
        int appended = 0;
        if (perToken) {
            for (int w : toks) {
                idx.computeIfAbsent(w, ignored -> new ArrayList<>()).add(id);
                appended++;
            }
        } else {
            HashSet<Integer> seen = new HashSet<>();
            for (int w : toks) {
                if (seen.add(w)) {
                    idx.computeIfAbsent(w, ignored -> new ArrayList<>()).add(id);
                    appended++;
                }
            }
        }
        return appended;
    }

    static void partWrites() {
        long[] apD = new long[1], apT = new long[1];
        int[][] good = build(false, apD);
        int[][] perToken = build(true, apT);
        long distinctTotal = 0;
        for (int d = 0; d < N; d++) distinctTotal += distinct[d].length;
        long tokenTotal = (long) N * TOK, lenToken = 0;
        for (int[] l : perToken) lenToken += l.length;
        eq("3a appends, one per distinct word", apD[0], distinctTotal);
        eq("3a appends, one per token (broken)", apT[0], tokenTotal);
        eq("3a entries of the per-token index", lenToken, tokenTotal);
        need(tokenTotal > distinctTotal, "3a repeated words make the per-token index larger");
        Random g = new Random(20261234L);
        int differ = 0, queries = 300;
        for (int q = 0; q < queries; q++) {
            int[] words = queryWords(g, 2, CUM);
            int[] truth = walk(good[words[0]], good[words[1]]);
            int[] got = walk(perToken[words[0]], perToken[words[1]]);
            if (!Arrays.equals(truth, got)) differ++;
        }
        need(differ >= 1, "3b the per-token index must give a wrong answer at least once");

        int[] email = new int[500];
        for (int t = 0; t < 500; t++) email[t] = 100 + (t % 200);
        HashMap<Integer, ArrayList<Integer>> byWord = new HashMap<>(), byToken = new HashMap<>();
        eq("3c email: entries added, one per distinct word", insert(byWord, 0, email, false), 200);
        eq("3c email: lists touched", byWord.size(), 200);
        eq("3c email, per token: entries added", insert(byToken, 0, email, true), 500);
        eq("3c email, per token: lists touched", byToken.size(), 200);

        eq("3d DR-081 in bytes, 10^7 x 300 x 4", 10_000_000L * 300 * 4, 12_000_000_000L);
        int n2 = 5_000, v2 = 3_000, per = 300;
        HashMap<Integer, ArrayList<Integer>> model = new HashMap<>();
        Random h = new Random(20261235L);
        int[] pool = new int[v2];
        for (int i = 0; i < v2; i++) pool[i] = i;
        long appended = 0;
        for (int d = 0; d < n2; d++) {
            for (int i = 0; i < per; i++) {
                int j = i + h.nextInt(v2 - i);
                int tmp = pool[i];
                pool[i] = pool[j];
                pool[j] = tmp;
            }
            appended += insert(model, d, Arrays.copyOf(pool, per), false);
        }
        long entries = 0;
        for (ArrayList<Integer> l : model.values()) entries += l.size();
        eq("3e entries of the model, documents x distinct words", entries, (long) n2 * per);
        eq("3e appends equal entries", appended, entries);
        eq("3e bytes at 4 each, scaled to 10,000,000 documents", entries * 4 * (10_000_000L / n2), 12_000_000_000L);
        note("c. appends " + apD[0] + " for " + N + " documents (" + tokenTotal + " tokens); the 500-token email: 200 appends, 200 lists; "
                + "per token: 500 appends and a wrong answer in " + differ + " of " + queries + " queries; model 5,000 x 300 = " + entries + " entries");
    }

    // ------------------------------------------------------------------ 4. fresh index, refresh, merge, deletes

    static final int TV = 300, TICKS = 3000, REFRESH = 10, MERGE_EVERY = 37, TTOK = 30;
    static final double[] TCUM = zipfCum(TV);
    static int[][] dw;
    static int[] delTarget;
    static int[][] qw;

    enum Fault { NONE, CLEAR_ALL_MARKS, IGNORE_MARKS }

    static final class Seg {
        final HashMap<Integer, ArrayList<Integer>> lists = new HashMap<>();
        final ArrayList<Integer> docs = new ArrayList<>();
        long entries = 0;
    }

    static final class Out {
        long wrong, ghosts, probeWrong, accountingBad, marksBad, entriesBad, refreshBad, delayBad, merges;
        int maxDelay = -1, minDelay = Integer.MAX_VALUE;
    }

    static void makeWorld() {
        Random g = new Random(20261236L);
        dw = new int[TICKS][];
        delTarget = new int[TICKS];
        qw = new int[TICKS][4];
        for (int t = 0; t < TICKS; t++) {
            int[] toks = new int[TTOK];
            for (int i = 0; i < TTOK; i++) toks[i] = zipf(g, TCUM);
            Arrays.sort(toks);
            int m = 0;
            int[] s = new int[TTOK + 1];
            for (int i = 0; i < TTOK; i++) if (i == 0 || toks[i] != toks[i - 1]) s[m++] = toks[i];
            s[m++] = TV + t;                                   // the marker word of this document alone
            dw[t] = Arrays.copyOf(s, m);
            if (g.nextInt(3) == 0) {
                if (g.nextInt(3) < 2) delTarget[t] = Math.max(0, t - REFRESH + 1) + g.nextInt(Math.min(REFRESH, t + 1));
                else delTarget[t] = g.nextInt(t + 1);
            } else {
                delTarget[t] = -1;
            }
            int[] p1 = queryWords(g, 2, TCUM), p2 = queryWords(g, 2, TCUM);
            qw[t] = new int[] {p1[0], p1[1], p2[0], p2[1]};
        }
    }

    static void addDoc(Seg s, int d) {
        for (int w : dw[d]) {
            s.lists.computeIfAbsent(w, ignored -> new ArrayList<>()).add(d);
            s.entries++;
        }
        s.docs.add(d);
    }

    static int[] toArray(ArrayList<Integer> l) {
        int[] r = new int[l.size()];
        for (int i = 0; i < r.length; i++) r[i] = l.get(i);
        return r;
    }

    static int[] query(ArrayList<Seg> segs, HashSet<Integer> marks, Fault fault, int... words) {
        ArrayList<Integer> out = new ArrayList<>();
        for (Seg s : segs) {
            ArrayList<Integer> first = s.lists.get(words[0]);
            if (first == null) continue;
            int[] cur = toArray(first);
            for (int i = 1; i < words.length && cur.length > 0; i++) {
                ArrayList<Integer> next = s.lists.get(words[i]);
                if (next == null) {
                    cur = new int[0];
                    break;
                }
                cur = walk(cur, toArray(next));
            }
            for (int d : cur) if (fault == Fault.IGNORE_MARKS || !marks.contains(d)) out.add(d);
        }
        return toArray(out);
    }

    /** The truth: the documents already searchable (refreshed), not deleted, holding every word. */
    static int[] oracle(int refreshedMax, int[] deleteTick, int... words) {
        int[] out = new int[refreshedMax + 1];
        int m = 0;
        for (int d = 0; d <= refreshedMax; d++) {
            if (deleteTick[d] >= 0) continue;
            boolean all = true;
            for (int w : words) {
                if (Arrays.binarySearch(dw[d], w) < 0) {
                    all = false;
                    break;
                }
            }
            if (all) out[m++] = d;
        }
        return Arrays.copyOf(out, m);
    }

    static Out runSegments(Fault fault) {
        Out o = new Out();
        ArrayList<Seg> segs = new ArrayList<>();
        ArrayList<Integer> buffer = new ArrayList<>();
        HashSet<Integer> marks = new HashSet<>();
        int[] deleteTick = new int[TICKS];
        Arrays.fill(deleteTick, -1);
        boolean[] cleaned = new boolean[TICKS];
        int[] firstSeen = new int[TICKS];
        Arrays.fill(firstSeen, -1);
        int refreshedMax = -1;
        for (int t = 0; t < TICKS; t++) {
            buffer.add(t);
            int target = delTarget[t];
            if (target >= 0 && deleteTick[target] < 0) {
                deleteTick[target] = t;
                marks.add(target);
            }
            if ((t + 1) % REFRESH == 0) {
                Seg s = new Seg();
                for (int d : buffer) addDoc(s, d);
                segs.add(s);
                buffer.clear();
                refreshedMax = t;
            }
            if (refreshedMax != REFRESH * ((t + 1) / REFRESH) - 1) o.refreshBad++;
            if (t % MERGE_EVERY == MERGE_EVERY - 1 && segs.size() > 1) {
                long before = 0;
                for (Seg s : segs) before += s.entries;
                long removed = 0;
                Seg merged = new Seg();
                ArrayList<Integer> gone = new ArrayList<>();
                for (Seg s : segs) {
                    for (int d : s.docs) {
                        if (marks.contains(d)) {
                            removed += dw[d].length;
                            cleaned[d] = true;
                            gone.add(d);
                        } else {
                            addDoc(merged, d);
                        }
                    }
                }
                o.merges++;
                if (merged.entries != before - removed) o.accountingBad++;
                if (fault == Fault.CLEAR_ALL_MARKS) marks.clear();
                else marks.removeAll(gone);
                segs.clear();
                segs.add(merged);
                if (fault != Fault.CLEAR_ALL_MARKS) {
                    int expectedMarks = 0;
                    for (int d = refreshedMax + 1; d <= t; d++) {
                        if (deleteTick[d] >= 0) {
                            expectedMarks++;
                            if (!marks.contains(d)) o.marksBad++;
                        }
                    }
                    if (marks.size() != expectedMarks) o.marksBad++;
                }
            }
            if (t % 7 == 0) {
                long actual = 0;
                for (Seg s : segs) for (ArrayList<Integer> l : s.lists.values()) actual += l.size();
                long want = 0;
                for (int d = 0; d <= refreshedMax; d++) if (!cleaned[d]) want += dw[d].length;
                if (actual != want) o.entriesBad++;
            }
            for (int q = 0; q < 2; q++) {
                int w1 = qw[t][2 * q], w2 = qw[t][2 * q + 1];
                int[] got = query(segs, marks, fault, w1, w2);
                int[] want = oracle(refreshedMax, deleteTick, w1, w2);
                if (!Arrays.equals(got, want)) o.wrong++;
                for (int d : got) if (deleteTick[d] >= 0) o.ghosts++;
            }
            for (int d = Math.max(0, t - 2 * REFRESH + 1); d <= t; d++) {
                int[] got = query(segs, marks, fault, TV + d);
                boolean shouldSee = d <= refreshedMax && deleteTick[d] < 0;
                boolean sees = got.length == 1 && got[0] == d;
                if (got.length > 1 || (got.length == 1 && got[0] != d)) o.probeWrong++;
                if (shouldSee != sees) o.probeWrong++;
                if (sees && firstSeen[d] < 0) firstSeen[d] = t;
            }
        }
        for (int d = 0; d <= TICKS - 2 * REFRESH; d++) {
            int visibleTick = ((d + REFRESH) / REFRESH) * REFRESH - 1;
            boolean eligible = deleteTick[d] < 0 || deleteTick[d] > visibleTick;
            int want = eligible ? visibleTick : -1;
            if (firstSeen[d] != want) {
                o.delayBad++;
            } else if (eligible) {
                int delay = visibleTick - d;
                o.maxDelay = Math.max(o.maxDelay, delay);
                o.minDelay = Math.min(o.minDelay, delay);
            }
        }
        return o;
    }

    static void partSegments() {
        makeWorld();
        Out ok = runSegments(Fault.NONE);
        eq("4a merges in 3,000 ticks, one every 37 ticks", ok.merges, 81);
        eq("4a refreshed documents against 10 x floor((t + 1) / 10) - 1, ticks wrong", ok.refreshBad, 0);
        eq("4b queries that differ from a scan of the searchable, not deleted documents", ok.wrong, 0);
        eq("4b deleted documents returned", ok.ghosts, 0);
        eq("4c probes of a marker that differ from the searchable-and-not-deleted rule", ok.probeWrong, 0);
        eq("4c documents first seen on a tick other than the refresh after their birth", ok.delayBad, 0);
        eq("4c the longest delay, a document made right after a refresh", ok.maxDelay, REFRESH - 1);
        eq("4c the shortest delay, a document made on the refresh tick", ok.minDelay, 0);
        eq("4d ticks where the entries held differ from the documents in segments not yet cleaned", ok.entriesBad, 0);
        eq("4d merges whose entries after differ from entries before minus the marked documents merged", ok.accountingBad, 0);
        eq("4e merges after which the marks are not exactly the deleted documents in the buffer", ok.marksBad, 0);
        Out ignore = runSegments(Fault.IGNORE_MARKS);
        need(ignore.wrong >= 1 && ignore.ghosts >= 1 && ignore.probeWrong >= 1,
                "4f queries that ignore the marks must return a deleted document: wrong " + ignore.wrong + ", ghosts " + ignore.ghosts);
        Out clear = runSegments(Fault.CLEAR_ALL_MARKS);
        need(clear.probeWrong >= 1 && clear.ghosts >= 1 && clear.wrong >= 1,
                "4g a merge that clears every mark must bring a deleted document back: wrong " + clear.wrong + ", ghosts " + clear.ghosts
                        + ", probes " + clear.probeWrong);
        note("d. segments: 81 merges, 0 wrong of 6,000 queries, delays 0 to 9 ticks; ignoring the marks: " + ignore.wrong
                + " wrong answers, " + ignore.ghosts + " deleted ids returned; clearing every mark at a merge: " + clear.wrong
                + " wrong answers, " + clear.probeWrong + " wrong probes");
    }

    // ------------------------------------------------------------------ 5. the split over 50 shards

    static void partSplit() {
        final int shards = 50;
        long[] ap = new long[1];
        int[][] lists = build(false, ap);
        int[][][] part = new int[shards][V][];
        for (int w = 0; w < V; w++) {
            int[] cnt = new int[shards];
            for (int d : lists[w]) cnt[d % shards]++;
            for (int s = 0; s < shards; s++) part[s][w] = new int[cnt[s]];
            int[] at = new int[shards];
            for (int d : lists[w]) {
                int s = d % shards;
                part[s][w][at[s]++] = d;
            }
        }
        Random g = new Random(20261237L);
        int queries = 300, unionWrong = 0, skipLoses = 0, callsDoc = 0, callsWord = 0, callsWordMax = 0, callsWordMin = 3;
        for (int q = 0; q < queries; q++) {
            int[] words = queryWords(g, 2, CUM);
            int[] whole = walk(lists[words[0]], lists[words[1]]);
            int[] union = new int[whole.length];
            int u = 0, partial = 0;
            for (int s = 0; s < shards; s++) {
                int[] r = walk(part[s][words[0]], part[s][words[1]]);
                callsDoc++;
                for (int d : r) {
                    if (u < union.length) union[u] = d;
                    u++;
                    if (s != 17) partial++;
                }
            }
            if (u != whole.length) {
                unionWrong++;
            } else {
                Arrays.sort(union);
                if (!Arrays.equals(union, whole)) unionWrong++;
            }
            if (partial != whole.length) skipLoses++;
            int calls = (words[0] % shards == words[1] % shards) ? 1 : 2;
            callsWord += calls;
            callsWordMax = Math.max(callsWordMax, calls);
            callsWordMin = Math.min(callsWordMin, calls);
        }
        eq("5a by document: union of the 50 answers against the unsplit answer, queries that differ", unionWrong, 0);
        eq("5a by document: calls, 50 a query", callsDoc, 50 * queries);
        need(skipLoses >= 1, "5b asking only 49 shards must lose answers at least once");
        need(callsWordMin == 1 || callsWordMin == 2, "5c by word: calls a query at least 1");
        need(callsWordMax <= 2 && callsWord >= queries && callsWord <= 2 * queries, "5c by word: 1 or 2 calls a query, got " + callsWord + " for " + queries);

        double h = CUM[V - 1], p1 = 1.0 / h;
        int lookups = 200_000;
        long[] count = new long[V];
        long[] byWord = new long[shards];
        for (int i = 0; i < lookups; i++) {
            int w = zipf(g, CUM);
            count[w]++;
            byWord[w % shards]++;
        }
        long busiest = 0;
        for (long x : byWord) busiest = Math.max(busiest, x);
        double lower = lookups * p1 - 6 * Math.sqrt(lookups * p1 * (1 - p1)), mean = lookups / (double) shards;
        need(busiest >= lower, "5d the shard of the most common word gets at least " + lower + " of the lookups, got " + busiest);
        need(busiest >= 5.5 * mean, "5d the busiest shard by word is at least 5.5 times the mean: " + busiest + " against " + mean);
        long[] loadDoc = new long[shards];
        long whole = 0, shardTotal = 0;
        for (int w = 0; w < V; w++) {
            whole += count[w] * lists[w].length;
            for (int s = 0; s < shards; s++) loadDoc[s] += count[w] * part[s][w].length;
        }
        long busiestDoc = 0;
        for (long x : loadDoc) {
            shardTotal += x;
            busiestDoc = Math.max(busiestDoc, x);
        }
        eq("5e by document: entries read over the shards add up to the unsplit total", shardTotal, whole);
        need(busiestDoc <= 1.15 * shardTotal / shards, "5e by document: the busiest shard reads within 15 percent of the mean: " + busiestDoc + " against " + shardTotal / shards);

        double exactDoc = 100 * (1 - Math.pow(0.99, 50));
        need(Math.abs(exactDoc - 39.49939329) < 1e-6, "5f DR-128 gives 39.49939329, got " + exactDoc);
        double[] mass = new double[shards];
        for (int w = 0; w < V; w++) mass[w % shards] += 1.0 / ((w + 1) * h);
        double pSame = 0;
        for (int w = 0; w < V; w++) {
            double p = 1.0 / ((w + 1) * h);
            pSame += p / (1 - p) * (mass[w % shards] - p);
        }
        double wordExact = pSame * 0.01 + (1 - pSame) * (1 - 0.99 * 0.99);
        int trials = 400_000, slowDoc = 0, slowWord = 0;
        Random r = new Random(20261238L);
        for (int i = 0; i < trials; i++) {
            boolean slow = false;
            for (int s = 0; s < shards; s++) if (r.nextInt(100) == 0) slow = true;
            if (slow) slowDoc++;
            int w1 = zipf(r, CUM), w2;
            do {
                w2 = zipf(r, CUM);
            } while (w2 == w1);
            int touched = (w1 % shards == w2 % shards) ? 1 : 2;
            boolean slowW = false;
            for (int s = 0; s < touched; s++) if (r.nextInt(100) == 0) slowW = true;
            if (slowW) slowWord++;
        }
        double fDoc = (double) slowDoc / trials, fWord = (double) slowWord / trials;
        double bandDoc = 6 * Math.sqrt(exactDoc / 100 * (1 - exactDoc / 100) / trials), bandWord = 6 * Math.sqrt(wordExact * (1 - wordExact) / trials);
        need(Math.abs(fDoc - exactDoc / 100) <= bandDoc, "5g by document: slow queries " + fDoc + " against " + exactDoc / 100 + " within " + bandDoc);
        need(Math.abs(fWord - wordExact) <= bandWord, "5g by word: slow queries " + fWord + " against " + wordExact + " within " + bandWord);
        need(fDoc >= 15 * fWord, "5h by document waits for a slow shard at least 15 times as often as by word: " + fDoc + " against " + fWord);
        note("e. split: " + callsDoc / queries + " calls a query by document, " + (double) callsWord / queries + " by word; by word the busiest shard takes "
                + busiest + " of " + lookups + " lookups (mean " + (long) mean + "); by document the busiest reads " + busiestDoc * shards / (double) shardTotal
                + " times the mean; slow queries " + String.format("%.4f", fDoc) + " by document (formula " + String.format("%.4f", exactDoc / 100)
                + "), " + String.format("%.4f", fWord) + " by word (" + String.format("%.4f", wordExact) + ")");
    }
}
