// V1 · 2026-12-22 22:36 CST
/*
 * B-prefix-index referee (layer 3). Standard library only, fixed seeds, no clock, no files, no network.
 *
 * What the page says: keep the keys in sorted order (or in a tree with one branch per character); a prefix query is a
 * range, from the prefix itself up to the first key that no longer starts with it; finding where the range begins costs
 * ceil(log n / log f) page reads, 4 for n = 100,000,000 and f = 100 (DR-102); a folder path is a prefix, so "photos/2026/"
 * finds the files under that folder; writes must keep the order, so an insert costs more than a hash put; a tree of
 * characters can use a lot of memory for sparse keys; one letter against 10,000,000 names matches 384,615 if the first
 * letters were even, so the query must stop after k; it breaks when every new key shares one prefix such as today's date;
 * a hash spreads similar keys apart on purpose and a prefix query needs them together. Cited drills: DR-102 (height),
 * DR-059 (matches left after three even letters of two million terms, 113.79) and DR-060 (a folder of 25,000 keys listed
 * 1,000 at a time, 20 ms a page, 500 ms).
 *
 * Model. Parts 1 and 6 use strings. Parts 2 to 5 and 8 use names of equal length read as base-26 numbers: for equal
 * lengths sorted order is numeric order, and "starts with p" means "lies in [p * 26^k, (p + 1) * 26^k)". A store is a sorted
 * array cut into pages of f = 100 keys under a tree built bottom up by ceiling division; a page read is one page
 * visited, counted one by one by the walk, and the same count is also computed from arithmetic. Letters are drawn
 * evenly, or with weights 1, 1/2, ..., 1/26 (first letter hot).
 *
 * Checks (every number below was derived by hand or by a separate program before the first run and was never widened):
 *  1  All 2^14 key sets over the 14 strings of length 1 to 3 on {a, b}, all 15 prefixes (empty and the 14): 245,760
 *     queries return 393,216 keys in all (each key sits in 8,192 sets and has len + 1 prefixes: 8,192 x 48). The sorted
 *     walk, the range up to the successor of the prefix and a character tree equal a full scan in every case. Three
 *     broken ranges must be caught: starting after the prefix itself is wrong in 114,688 cases (14 x 8,192, one key
 *     each); ending at prefix + "b" inclusive is wrong in 40,704 cases and loses 81,920 keys; exclusive, in 77,696
 *     cases and 139,264 keys.
 *  2  Height. The smallest h with f^h >= n equals the number of levels built by ceiling division for n = 2 to
 *     200,000 and f in {2, 3, 10, 100}, and on every exact power f^k below 2^53 (k levels; k + 1 for f^k + 1). The page's
 *     case is 4 in integers and in floating point (DR-102); with half-full pages (50 a page) and with 69 a page the same
 *     100,000,000 keys need 5. A million distinct names under pages of 100: 3 levels. For 26 one-letter, 676 two-letter
 *     and 4,000 random three- and four-letter prefixes the one-by-one walk equals the arithmetic count, the matches equal
 *     the difference of two lower bounds, reads lie between h and h + ceil(m / f), the matches of 40 queries equal a
 *     scan, and a prefix with at most 5,000 matches costs under a hundredth of the 10,000 pages a hash store must read.
 *  3  Short prefixes. 10,000,000 / 26 = 384,615. With hot letters each of the 26 one-letter counts is within 6 sigma
 *     of n p; the hottest holds at least 6 times the even share; stopping after 10 keys reads at most h + 1 pages for all
 *     26 letters (10 keys touch at most 2 pages of 100), gives the 10 smallest keys of the range, and the whole range of
 *     the hottest letter costs more than 500 times as many reads. DR-059 as a query meets: even letters 1 + (N - 1) / 17,576
 *     = 114.79 (6 sigma = 0.97, bound 1.0); hot letters 2,533.1 (6 sigma <= 52), 20 to 24 times as many.
 *  4  Hash against sorted. Of 200,000 names 1,000 start with "sam": the walk reads exactly 13 pages (3 + 11 - 1) against
 *     2,000 for a hash store; under 16 hash partitions the 1,000 touch all 16; under 16 equal-count ranges they touch at
 *     most 2.
 *  5  New keys that share a prefix. Cut points from yesterday's 100,000 keys (26 equal-count ranges): new names spread
 *     within 1/26 + 6 sigma (0.0436); keys that start with the next date all land in the last range (100,000 of
 *     100,000); the same keys hashed to 26 partitions stay under 0.0422; fixed cuts by first letter on hot letters put
 *     0.2594 +- 0.0083 on one range.
 *  6  Folders. 200 random trees (names that share leading characters: a, ab, abc): the files under every folder equal
 *     the sorted range for "folder/", and the listing that rolls up at the slash equals the children of the folder (both
 *     against a component-by-component model). Exhaustive over 64 sets of 6 paths: the prefix without the closing slash
 *     returns 160 keys that are not under the folder (3 x 32 + 32 + 32); with the slash 0.
 *  7  Listing (DR-060). For 0 to 5,000 keys at 1,000 a page: an exact server takes max(1, ceil(k / 1000)) calls, one
 *     that says "more" whenever a page is full takes k / 1000 + 1; 25,000 keys take 25 calls, 500 ms (520 ms for the
 *     second); the formula says 0 for an empty folder, a listing takes 1 call.
 *  8  Cost. Trie nodes by two counts (sum of key length minus the longest common prefix with the previous key; distinct
 *     prefixes at every depth) agree: all 456,976 four-letter keys 475,254 nodes; 100,000 random 12-letter keys within
 *     600 of the occupancy expectation 907,597 (6 sigma = 540), at least 8 times the nodes a key of the dense set needs.
 *     Inserting 20,000 random keys into a sorted array moves 99,995,000 +- 2,830,000 keys (6 sigma), at least 4,000 an
 *     insert, a hash put moves none.
 *
 * Printed with the argument show: the numbers behind each part.
 */
import java.util.*;

public class BkPrefixIndex {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-prefix-index " + why);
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
        partReads();
        partShort();
        partSpread();
        partHot();
        partFolders();
        partListing();
        partCost();
        System.out.println("OK B-prefix-index checks=" + checks);
        if (args.length > 0 && args[0].equals("show")) System.out.print(notes);
    }

    // ------------------------------------------------------------------ shared helpers

    static final int W = 8; // letters in a name
    static final long[] POW26 = new long[13];

    static {
        POW26[0] = 1;
        for (int i = 1; i < POW26.length; i++) POW26[i] = POW26[i - 1] * 26;
    }

    static long mix64(long z) {
        z += 0x9E3779B97F4A7C15L;
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }

    static double[] zipfP() {
        double h = 0;
        for (int i = 1; i <= 26; i++) h += 1.0 / i;
        double[] p = new double[26];
        for (int i = 0; i < 26; i++) p[i] = (1.0 / (i + 1)) / h;
        return p;
    }

    static double[] cumOf(double[] p) {
        double[] c = new double[p.length];
        double s = 0;
        for (int i = 0; i < p.length; i++) {
            s += p[i];
            c[i] = s;
        }
        c[p.length - 1] = 1.0;
        return c;
    }

    static int pick(double[] cum, double u) {
        int i = 0;
        while (u > cum[i]) i++;
        return i;
    }

    static long rawKey(Random r, double[] cum) { // W letters; first letter hot when cum != null
        long v = cum == null ? r.nextInt(26) : pick(cum, r.nextDouble());
        for (int j = 1; j < W; j++) v = v * 26 + r.nextInt(26);
        return v;
    }

    static long[] sortedUnique(long[] a) {
        Arrays.sort(a);
        int u = 0;
        long prev = -1;
        for (long x : a)
            if (x != prev) {
                a[u++] = x;
                prev = x;
            }
        return Arrays.copyOf(a, u);
    }

    static long[] makeKeys(int count, long seed, boolean hot) {
        Random r = new Random(seed);
        double[] cum = hot ? cumOf(zipfP()) : null;
        long[] a = new long[count];
        for (int i = 0; i < count; i++) a[i] = rawKey(r, cum);
        return sortedUnique(a);
    }

    static int heightPow(long n, long f) { // smallest h with f^h >= n
        int h = 0;
        long p = 1;
        while (p < n) {
            p *= f;
            h++;
        }
        return h;
    }

    static int heightLevels(long n, long f) { // levels built bottom up by ceiling division
        long pages = (n + f - 1) / f;
        int h = 1;
        while (pages > 1) {
            pages = (pages + f - 1) / f;
            h++;
        }
        return h;
    }

    static long ceilDiv(long a, long b) {
        return (a + b - 1) / b;
    }

    /** A sorted array cut into pages of f keys under a tree of h levels. */
    static final class Store {
        final long[] k;
        final int n, f, h;
        long reads;
        int matches, idx;
        boolean byLimit;

        Store(long[] sortedUnique, int f) {
            k = sortedUnique;
            n = k.length;
            this.f = f;
            h = heightLevels(n, f);
        }

        int lowerBound(long x) {
            int lo = 0, hi = n;
            while (lo < hi) {
                int mid = (lo + hi) >>> 1;
                if (k[mid] < x) lo = mid + 1;
                else hi = mid;
            }
            return lo;
        }

        /** Walk from the lower bound of the prefix while keys still start with it; pages counted one by one. */
        void walk(long p, int letters, int limit) {
            long div = POW26[W - letters];
            idx = lowerBound(p * div);
            reads = h; // the descent ends on the page of idx
            int leaf = Math.min(idx, n - 1) / f;
            int m = 0, j = idx;
            byLimit = false;
            while (true) {
                if (limit > 0 && m == limit) {
                    byLimit = true;
                    break;
                }
                if (j >= n) break;
                int lj = j / f;
                if (lj != leaf) {
                    reads++;
                    leaf = lj;
                }
                if (k[j] / div != p) break;
                m++;
                j++;
            }
            matches = m;
        }

        /** The same page count from arithmetic on idx, matches and how the walk ended. */
        long closedReads() {
            int first = Math.min(idx, n - 1);
            int last;
            if (byLimit) last = idx + matches - 1;
            else if (idx + matches < n) last = idx + matches;
            else last = n - 1;
            return h + (last / f) - (first / f);
        }
    }

    // ------------------------------------------------------------------ part 1: identity over every small key set

    static String[] universe() {
        List<String> l = new ArrayList<>();
        for (int len = 1; len <= 3; len++)
            for (int m = 0; m < (1 << len); m++) {
                StringBuilder sb = new StringBuilder();
                for (int i = len - 1; i >= 0; i--) sb.append((m >> i & 1) == 0 ? 'a' : 'b');
                l.add(sb.toString());
            }
        return l.toArray(new String[0]);
    }

    static int lowerBoundS(String[] a, String x) {
        int lo = 0, hi = a.length;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (a[mid].compareTo(x) < 0) lo = mid + 1;
            else hi = mid;
        }
        return lo;
    }

    static String succ(String p) { // the prefix with its last letter raised by one
        return p.substring(0, p.length() - 1) + (char) (p.charAt(p.length() - 1) + 1);
    }

    /** A tree with one branch per character over {a, b}. */
    static final class CharTree {
        final int[][] ch;
        final boolean[] end;
        int nodes = 1;

        CharTree(String[] keys) {
            ch = new int[1 + 3 * keys.length][2];
            end = new boolean[1 + 3 * keys.length];
            for (String s : keys) {
                int v = 0;
                for (int i = 0; i < s.length(); i++) {
                    int c = s.charAt(i) - 'a';
                    if (ch[v][c] == 0) ch[v][c] = nodes++;
                    v = ch[v][c];
                }
                end[v] = true;
            }
        }

        List<String> under(String p) {
            int v = 0;
            for (int i = 0; i < p.length(); i++) {
                v = ch[v][p.charAt(i) - 'a'];
                if (v == 0) return new ArrayList<>();
            }
            List<String> out = new ArrayList<>();
            dfs(v, new StringBuilder(p), out);
            return out;
        }

        void dfs(int v, StringBuilder sb, List<String> out) {
            if (end[v]) out.add(sb.toString());
            for (int c = 0; c < 2; c++)
                if (ch[v][c] != 0) {
                    sb.append((char) ('a' + c));
                    dfs(ch[v][c], sb, out);
                    sb.setLength(sb.length() - 1);
                }
        }
    }

    static void partIdentity() {
        String[] su = universe();
        Arrays.sort(su); // bit i of a mask is su[i], so a selection is already in sorted order
        String[] pre = new String[15];
        pre[0] = "";
        System.arraycopy(su, 0, pre, 1, 14);
        long total = 0, queries = 0, badRange = 0, badSucc = 0, badTrie = 0, strayKeys = 0;
        long exCases = 0, exMissed = 0, miCases = 0, miMissed = 0, meCases = 0, meMissed = 0;
        for (int mask = 0; mask < (1 << 14); mask++) {
            String[] sel = new String[Integer.bitCount(mask)];
            int c = 0;
            for (int i = 0; i < 14; i++) if ((mask >> i & 1) != 0) sel[c++] = su[i];
            CharTree tree = new CharTree(sel);
            for (String p : pre) {
                queries++;
                List<String> truth = new ArrayList<>(); // a full scan
                for (String s : sel) if (s.startsWith(p)) truth.add(s);
                total += truth.size();

                int lo = lowerBoundS(sel, p);
                List<String> viaWalk = new ArrayList<>(); // lower bound, then walk while the key starts with the prefix
                for (int j = lo; j < sel.length && sel[j].startsWith(p); j++) viaWalk.add(sel[j]);
                if (!viaWalk.equals(truth)) badRange++;

                int hi = p.isEmpty() ? sel.length : lowerBoundS(sel, succ(p)); // up to the successor of the prefix
                List<String> viaSucc = new ArrayList<>(sel.length);
                for (int j = lo; j < hi; j++) viaSucc.add(sel[j]);
                if (!viaSucc.equals(truth)) badSucc++;

                if (!tree.under(p).equals(truth)) badTrie++;

                // broken 1: start strictly after the prefix itself
                int s1 = lo;
                while (s1 < sel.length && sel[s1].equals(p)) s1++;
                int got1 = 0;
                for (int j = s1; j < sel.length && sel[j].startsWith(p); j++) got1++;
                if (got1 != truth.size()) {
                    exCases++;
                    exMissed += truth.size() - got1;
                }
                // broken 2 and 3: the range ends at prefix + "b", the last letter, inclusive or exclusive
                String top = p + "b";
                int got2 = 0, got3 = 0;
                for (String s : sel) {
                    boolean after = s.compareTo(p) >= 0;
                    if (after && s.compareTo(top) <= 0) {
                        got2++;
                        if (!s.startsWith(p)) strayKeys++;
                    }
                    if (after && s.compareTo(top) < 0) {
                        got3++;
                        if (!s.startsWith(p)) strayKeys++;
                    }
                }
                if (got2 != truth.size()) {
                    miCases++;
                    miMissed += truth.size() - got2;
                }
                if (got3 != truth.size()) {
                    meCases++;
                    meMissed += truth.size() - got3;
                }
            }
        }
        eq("1a queries", queries, 245_760);
        eq("1a keys returned over all queries", total, 393_216);
        eq("1b sorted walk differs from the scan", badRange, 0);
        eq("1c range up to the successor differs from the scan", badSucc, 0);
        eq("1d character tree differs from the scan", badTrie, 0);
        eq("1e broken: start after the prefix, wrong cases", exCases, 114_688);
        eq("1e broken: start after the prefix, keys lost", exMissed, 114_688);
        eq("1f broken: end at prefix+b inclusive, wrong cases", miCases, 40_704);
        eq("1f broken: end at prefix+b inclusive, keys lost", miMissed, 81_920);
        eq("1g broken: end at prefix+b exclusive, wrong cases", meCases, 77_696);
        eq("1g broken: end at prefix+b exclusive, keys lost", meMissed, 139_264);
        eq("1h the broken ranges never return a key outside the prefix", strayKeys, 0);
        note("1. " + queries + " queries over " + (1 << 14) + " key sets returned " + total
                + " keys; walk, successor range and character tree equal a scan every time. Broken: start after the prefix "
                + exCases + " cases (" + exMissed + " keys lost); end at prefix+b inclusive " + miCases + " cases ("
                + miMissed + " lost), exclusive " + meCases + " cases (" + meMissed + " lost)");
    }

    // ------------------------------------------------------------------ part 2: height and page reads

    static Store big; // a million distinct names, first letter hot

    static Store big() {
        if (big == null) big = new Store(makeKeys(1_000_000, 20261222L, true), 100);
        return big;
    }

    static void partReads() {
        long mism = 0;
        for (int f : new int[] {2, 3, 10, 100})
            for (int n = 2; n <= 200_000; n++) if (heightPow(n, f) != heightLevels(n, f)) mism++;
        eq("2a two ways to the height differ (n = 2..200000, f = 2, 3, 10, 100)", mism, 0);

        long bad = 0, powers = 0, floatBad = 0;
        String firstFloat = "none";
        for (int f = 2; f <= 100; f++) {
            long n = f;
            int k = 1;
            while (n < (1L << 53)) {
                powers++;
                if (heightPow(n, f) != k || heightLevels(n, f) != k) bad++;
                if (heightPow(n + 1, f) != k + 1 || heightLevels(n + 1, f) != k + 1) bad++;
                if ((int) Math.ceil(StrictMath.log(n) / StrictMath.log(f)) != k) {
                    floatBad++;
                    if (firstFloat.equals("none")) firstFloat = "n=" + n + ", f=" + f;
                }
                n *= f;
                k++;
            }
        }
        eq("2b exact powers: k levels for f^k, k+1 for f^k+1", bad, 0);

        eq("2c page case in integers (power)", heightPow(100_000_000L, 100), 4);
        eq("2c page case in integers (levels)", heightLevels(100_000_000L, 100), 4);
        eq("2c page expression in floating point", (long) Math.ceil(StrictMath.log(1e8) / StrictMath.log(100)), 4);
        eq("2c DR-102 as the drill writes it", (long) Math.ceil(Math.log10(1e8) / Math.log10(100)), 4);
        eq("2d half-full pages (50 a page), 100,000,000 keys", heightLevels(100_000_000L, 50), 5);
        eq("2d pages 69 full, 100,000,000 keys", heightLevels(100_000_000L, 69), 5);
        eq("2d pages a hash store must read at the page's scale", ceilDiv(100_000_000L, 100), 1_000_000);

        Store st = big();
        eq("2e levels for a million names under pages of 100", st.h, 3);
        long hashReads = ceilDiv(st.n, st.f);
        eq("2e leaf pages for a million names", hashReads, 10_000);

        List<long[]> qs = new ArrayList<>(); // {prefix value, letters}
        for (int a = 0; a < 26; a++) qs.add(new long[] {a, 1});
        for (int a = 0; a < 676; a++) qs.add(new long[] {a, 2});
        Random r = new Random(20261223L);
        for (int i = 0; i < 2000; i++) qs.add(new long[] {r.nextInt(17_576), 3});
        for (int i = 0; i < 2000; i++) qs.add(new long[] {r.nextInt(456_976), 4});
        long badClosed = 0, badSucc = 0, badBounds = 0, badHash = 0, empty = 0, maxMatches = 0, sumReads = 0;
        for (long[] q : qs) {
            long p = q[0];
            int letters = (int) q[1];
            long div = POW26[W - letters];
            st.walk(p, letters, 0);
            long w = st.reads;
            int m = st.matches;
            if (m == 0) empty++;
            maxMatches = Math.max(maxMatches, m);
            sumReads += w;
            if (st.closedReads() != w) badClosed++;
            if (st.lowerBound((p + 1) * div) - st.idx != m) badSucc++;
            long seen = m + (st.idx + m < st.n ? 1 : 0); // keys examined: the matches and the first key past them
            long lowReads = st.h - 1 + Math.max(1, ceilDiv(seen, st.f));
            if (w < st.h || w > st.h + ceilDiv(m, st.f) || w < lowReads) badBounds++;
            if (m <= 5_000 && !(w * 100 < hashReads)) badHash++;
        }
        eq("2f walk against arithmetic page count", badClosed, 0);
        eq("2f matches against the difference of two lower bounds", badSucc, 0);
        eq("2f reads between h and h + ceil(m / f), and at least the pages the keys occupy", badBounds, 0);
        eq("2f a prefix with at most 5,000 matches costs a hundredth of a hash store's reads", badHash, 0);

        long badScan = 0;
        for (int i = 0; i < 40; i++) {
            long[] q = qs.get(i < 26 ? i : 26 + (i - 26) * 40);
            long p = q[0], div = POW26[W - (int) q[1]];
            long c = 0;
            for (long x : st.k) if (x / div == p) c++;
            st.walk(p, (int) q[1], 0);
            if (c != st.matches) badScan++;
        }
        eq("2g matches of 40 queries against a full scan", badScan, 0);
        note("2. levels: 100,000,000 keys at 100 a page = 4 (full pages), 5 with 50 or 69 a page; the page expression in floating"
                + " point misses on " + floatBad + " of " + powers + " exact powers (first: " + firstFloat + "); a million names: "
                + st.h + " levels, " + hashReads + " pages for a hash store; " + qs.size() + " prefix queries, " + empty
                + " empty, at most " + maxMatches + " matches, mean " + (sumReads / (double) qs.size()) + " page reads");
    }

    // ------------------------------------------------------------------ part 3: short prefixes and stopping early

    static double meetsPerQuery(int terms, boolean hot, long seed) {
        int[] cnt = new int[17_576];
        Random r = new Random(seed);
        double[] cum = cumOf(zipfP());
        for (int i = 0; i < terms; i++) {
            int a = hot ? pick(cum, r.nextDouble()) : r.nextInt(26);
            int b = hot ? pick(cum, r.nextDouble()) : r.nextInt(26);
            int c = hot ? pick(cum, r.nextDouble()) : r.nextInt(26);
            cnt[(a * 26 + b) * 26 + c]++;
        }
        double s = 0;
        for (int x : cnt) s += (double) x * x;
        return s / terms; // what a query meets when it is the start of a term drawn from the same terms
    }

    static void partShort() {
        eq("3a page: 10,000,000 / 26", 10_000_000L / 26, 384_615);
        Store st = big();
        int n = st.n;
        double[] p = zipfP();
        long outside = 0, hot = 0;
        for (int c = 0; c < 26; c++) {
            st.walk(c, 1, 0);
            double exp = n * p[c], tol = 6 * Math.sqrt(n * p[c] * (1 - p[c])) + 10;
            if (Math.abs(st.matches - exp) > tol) outside++;
            if (c == 0) hot = st.matches;
        }
        eq("3b one-letter counts outside n p +- 6 sigma", outside, 0);
        long evenShare = n / 26;
        need(hot >= 6 * evenShare, "3b the hottest letter holds at least 6 times the even share: " + hot + " against " + evenShare);

        long badStop = 0, badFirst = 0;
        long maxStopReads = 0;
        for (int c = 0; c < 26; c++) {
            st.walk(c, 1, 10);
            if (st.matches != 10) badStop++;
            if (st.reads > st.h + 1) badStop++;
            maxStopReads = Math.max(maxStopReads, st.reads);
            long div = POW26[W - 1];
            for (int i = 0; i < 10; i++) if (st.k[st.idx + i] / div != c) badStop++;
        }
        eq("3c stopping after 10 keys: wrong count or more than h + 1 reads", badStop, 0);
        for (int c : new int[] {0, 12, 25}) { // 10 smallest keys of the range by a plain scan against the walk
            long div = POW26[W - 1];
            long[] firstTen = new long[10];
            int got = 0;
            for (long x : st.k) {
                if (x / div == c) {
                    firstTen[got++] = x;
                    if (got == 10) break;
                }
            }
            st.walk(c, 1, 10);
            for (int i = 0; i < 10; i++) if (firstTen[i] != st.k[st.idx + i]) badFirst++;
        }
        eq("3c the 10 keys stopped at are the 10 smallest of the range", badFirst, 0);
        st.walk(0, 1, 0);
        long fullReads = st.reads;
        st.walk(0, 1, 10);
        long cutReads = st.reads;
        need(fullReads > 500 * cutReads, "3d the whole range of the hottest letter costs more than 500 times the early stop: "
                + fullReads + " against " + cutReads);

        int terms = 2_000_000;
        need(Math.abs(terms / Math.pow(26, 3) - 113.7915339) < 1e-6, "3e DR-059 value");
        double even = meetsPerQuery(terms, false, 20261225L);
        double skew = meetsPerQuery(terms, true, 20261226L);
        double s2 = 0;
        for (double x : p) s2 += x * x;
        double evenExp = 1 + (terms - 1) / 17_576.0, skewExp = 1 + (terms - 1) * s2 * s2 * s2;
        need(Math.abs(even - evenExp) <= 1.0, "3e even letters: " + even + " against " + evenExp);
        need(Math.abs(skew - skewExp) <= 52, "3e hot letters: " + skew + " against " + skewExp);
        need(skew / even >= 20 && skew / even <= 24, "3e hot letters meet 20 to 24 times as many: " + (skew / even));
        note("3. 10,000,000 / 26 = 384,615; with hot letters the hottest one-letter prefix holds " + hot + " of " + n
                + " names against an even " + evenShare + "; stopping after 10 keys reads at most " + maxStopReads
                + " pages, the whole range of the hottest letter " + fullReads + " (stopped " + cutReads
                + "); DR-059: a query meets " + even + " keys with even letters (drill 113.79 is the mean over prefixes), " + skew
                + " with hot letters, " + (skew / even) + " times as many");
    }

    // ------------------------------------------------------------------ part 4: hash against sorted

    static void partSpread() {
        Random r = new Random(20261224L);
        long ps = (18L * 26 + 0) * 26 + 12; // "sam"
        long p5 = POW26[5];
        HashSet<Long> seen = new HashSet<>();
        long[] ks = new long[200_000];
        int c = 0;
        while (c < 1000) {
            long v = ps * p5 + r.nextInt((int) p5);
            if (seen.add(v)) ks[c++] = v;
        }
        while (c < 200_000) {
            long v = (long) (r.nextDouble() * POW26[8]);
            if (v / p5 != ps && seen.add(v)) ks[c++] = v;
        }
        Arrays.sort(ks);
        Store st = new Store(ks, 100);
        eq("4a levels for 200,000 names", st.h, 3);
        st.walk(ps, 3, 0);
        eq("4a names starting with sam", st.matches, 1000);
        eq("4b a sorted store reads 3 + 11 - 1 pages for them", st.reads, 13);
        eq("4b a hash store reads every page", ceilDiv(st.n, st.f), 2000);
        eq("4b the arithmetic count agrees", st.closedReads(), 13);

        int[] hashCount = new int[16];
        for (long v : ks) if (v / p5 == ps) hashCount[(int) (mix64(v) >>> 60)]++;
        int touched = 0, lo = Integer.MAX_VALUE, hi = 0;
        for (int x : hashCount) {
            if (x > 0) touched++;
            lo = Math.min(lo, x);
            hi = Math.max(hi, x);
        }
        eq("4c hash partitions touched by the 1,000 names", touched, 16);
        int rangeTouched = (st.idx + 999) / 12_500 - st.idx / 12_500 + 1;
        need(rangeTouched <= 2, "4d range partitions touched: " + rangeTouched);
        note("4. 1,000 of 200,000 names start with sam: a sorted store reads 13 pages, a hash store 2,000; 16 hash partitions all hold"
                + " some (" + lo + " to " + hi + " each), 16 equal-count ranges: " + rangeTouched);
    }

    // ------------------------------------------------------------------ part 5: new keys that share a prefix

    static int partOf(long[] cuts, long key) { // number of cut points at or below the key
        int lo = 0, hi = cuts.length;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (cuts[mid] <= key) lo = mid + 1;
            else hi = mid;
        }
        return lo;
    }

    static long[] cutsOf(long[] sortedOld) {
        long[] cuts = new long[25];
        for (int j = 1; j <= 25; j++) cuts[j - 1] = sortedOld[(int) ((long) j * sortedOld.length / 26)];
        return cuts;
    }

    static void partHot() {
        int N = 100_000;
        double base = 1.0 / 26;
        // new names from the same stream as the old ones
        long[] old1 = makeKeys(N, 20261227L, false);
        long[] cuts1 = cutsOf(old1);
        Random r = new Random(20261228L);
        int[] share1 = new int[26];
        for (int i = 0; i < N; i++) share1[partOf(cuts1, rawKey(r, null))]++;
        int max1 = 0;
        for (int x : share1) max1 = Math.max(max1, x);
        double bound1 = base + 6 * Math.sqrt(2 * base * (1 - base) / N);
        need(max1 <= bound1 * N, "5a new names against cuts from old names: busiest range " + max1 + " of " + N);

        // keys that start with the date: yesterday's keys cut the ranges, today's are all beyond the last cut
        long day = 20_000;
        long[] old2 = new long[N];
        Random r2 = new Random(20261229L);
        for (int i = 0; i < N; i++) old2[i] = day * POW26[6] + (long) (r2.nextDouble() * POW26[6]);
        old2 = sortedUnique(old2);
        long[] cuts2 = cutsOf(old2);
        int[] share2 = new int[26];
        int[] share3 = new int[26];
        for (int i = 0; i < N; i++) {
            long key = (day + 1) * POW26[6] + (long) (r2.nextDouble() * POW26[6]);
            share2[partOf(cuts2, key)]++;
            share3[(int) Long.remainderUnsigned(mix64(key), 26)]++;
        }
        eq("5b keys that start with the next date, last range", share2[25], N);
        int max3 = 0;
        for (int x : share3) max3 = Math.max(max3, x);
        double bound3 = base + 6 * Math.sqrt(base * (1 - base) / N);
        need(max3 <= bound3 * N, "5c the same keys hashed to 26 partitions: busiest " + max3 + " of " + N);

        // fixed cuts by first letter, hot letters
        double[] cum = cumOf(zipfP());
        Random r3 = new Random(20261230L);
        int[] share4 = new int[26];
        for (int i = 0; i < N; i++) share4[(int) (rawKey(r3, cum) / POW26[W - 1])]++;
        double p0 = zipfP()[0], sd = Math.sqrt(p0 * (1 - p0) / N);
        need(Math.abs(share4[0] / (double) N - p0) <= 6 * sd, "5d hottest first letter share " + share4[0] / (double) N);
        note("5. cuts from yesterday's 100,000 keys: new names put at most " + max1 + " of " + N + " on one range (even is "
                + (N / 26) + "); keys that start with the next date put " + share2[25] + " on the last; hashed they put at most " + max3
                + "; fixed cuts by first letter with hot letters put " + share4[0] + " on one range");
    }

    // ------------------------------------------------------------------ part 6: folders

    static boolean under(String key, String folder) { // component by component: a file somewhere below the folder
        if (folder.isEmpty()) return true;
        String[] kc = key.split("/"), fc = folder.split("/");
        if (kc.length <= fc.length) return false;
        for (int i = 0; i < fc.length; i++) if (!kc[i].equals(fc[i])) return false;
        return true;
    }

    static String entryOf(String key, String folder) { // what the key adds to a listing of the folder
        String[] kc = key.split("/");
        int d = folder.isEmpty() ? 0 : folder.split("/").length;
        return d == kc.length - 1 ? kc[d] : kc[d] + "/";
    }

    static List<String> filesFlat(String[] sorted, String prefix) {
        List<String> out = new ArrayList<>();
        for (int j = lowerBoundS(sorted, prefix); j < sorted.length && sorted[j].startsWith(prefix); j++) out.add(sorted[j]);
        return out;
    }

    static List<String> listFlat(String[] sorted, String folder) { // roll up at the slash
        String pre = folder.isEmpty() ? "" : folder + "/";
        TreeSet<String> out = new TreeSet<>();
        for (String key : filesFlat(sorted, pre)) {
            String rest = key.substring(pre.length());
            int s = rest.indexOf('/');
            out.add(s < 0 ? rest : rest.substring(0, s + 1));
        }
        return new ArrayList<>(out);
    }

    static void partFolders() {
        String[] dirs = {"a", "ab", "abc", "b", "ba", "c"};
        String[] files = {"a.x", "ab.x", "b.x", "c.x"};
        Random r = new Random(20261231L);
        long queries = 0, badFiles = 0, badList = 0, folders = 0;
        for (int t = 0; t < 200; t++) {
            TreeSet<String> set = new TreeSet<>();
            int count = 20 + r.nextInt(40);
            for (int i = 0; i < count; i++) {
                StringBuilder sb = new StringBuilder();
                int depth = r.nextInt(4);
                for (int d = 0; d < depth; d++) sb.append(dirs[r.nextInt(dirs.length)]).append('/');
                sb.append(files[r.nextInt(files.length)]);
                set.add(sb.toString());
            }
            String[] sorted = set.toArray(new String[0]);
            TreeSet<String> fs = new TreeSet<>();
            fs.add("");
            for (String key : sorted) {
                String[] kc = key.split("/");
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < kc.length - 1; i++) {
                    if (i > 0) sb.append('/');
                    sb.append(kc[i]);
                    fs.add(sb.toString());
                }
            }
            for (String f : fs) {
                queries++;
                if (!f.isEmpty()) folders++;
                List<String> want = new ArrayList<>();
                TreeSet<String> ls = new TreeSet<>();
                for (String key : sorted)
                    if (under(key, f)) {
                        want.add(key);
                        ls.add(entryOf(key, f));
                    }
                if (!filesFlat(sorted, f.isEmpty() ? "" : f + "/").equals(want)) badFiles++;
                if (!listFlat(sorted, f).equals(new ArrayList<>(ls))) badList++;
            }
        }
        eq("6a files under a folder: range for 'folder/' against component model", badFiles, 0);
        eq("6b listing that rolls up at the slash against the children of the folder", badList, 0);

        String[] six = {"a/x", "ab/x", "a/a/x", "a/ab/x", "ab/a/x", "ab/ab/x"};
        String[] six6 = {"a", "ab", "a/a", "a/ab", "ab/a", "ab/ab"};
        long sloppyExtra = 0, slashExtra = 0, tested = 0;
        for (int mask = 0; mask < 64; mask++) {
            List<String> sel = new ArrayList<>();
            for (int i = 0; i < 6; i++) if ((mask >> i & 1) != 0) sel.add(six[i]);
            for (String f : six6) {
                tested++;
                int sloppy = 0, slash = 0, want = 0;
                for (String key : sel) {
                    if (key.startsWith(f)) sloppy++;
                    if (key.startsWith(f + "/")) slash++;
                    if (under(key, f)) want++;
                }
                sloppyExtra += sloppy - want;
                slashExtra += slash - want;
            }
        }
        eq("6c folder queried", tested, 384);
        eq("6c without the closing slash: keys not under the folder", sloppyExtra, 160);
        eq("6c with the closing slash: keys not under the folder", slashExtra, 0);
        note("6. " + queries + " folder queries (" + folders + " folders) over 200 random trees agree with the component model, files and listing;"
                + " without the closing slash 160 stray keys over " + tested + " tests of 6 paths, with it 0");
    }

    // ------------------------------------------------------------------ part 7: listing a folder one page at a time

    static int listCalls(int keys, int page, boolean lazy) {
        int calls = 0, after = 0;
        while (true) {
            calls++;
            int returned = Math.min(page, keys - after); // each call needs where the last one ended
            after += returned;
            boolean more = lazy ? returned == page : after < keys;
            if (!more) break;
        }
        return calls;
    }

    static void partListing() {
        long badExact = 0, badLazy = 0;
        for (int k = 0; k <= 5_000; k++) {
            if (listCalls(k, 1000, false) != Math.max(1, ceilDiv(k, 1000))) badExact++;
            if (listCalls(k, 1000, true) != k / 1000 + 1) badLazy++;
        }
        eq("7a exact server: max(1, ceil(k / page)) calls", badExact, 0);
        eq("7a server that says more whenever a page is full: k / page + 1 calls", badLazy, 0);
        eq("7b DR-060: 25,000 keys, 25 calls of 20 ms", listCalls(25_000, 1000, false) * 20L, 500);
        eq("7b DR-060 formula", ceilDiv(25_000, 1000) * 20, 500);
        eq("7b the same folder on a server that says more whenever a page is full", listCalls(25_000, 1000, true) * 20L, 520);
        eq("7c an empty folder takes one call", listCalls(0, 1000, false), 1);
        eq("7c the formula says none", ceilDiv(0, 1000), 0);
        note("7. DR-060: 25,000 keys at 1,000 a page = 25 calls, 500 ms (520 ms if the server says more whenever a page is full);"
                + " an empty folder still takes 1 call, the formula says 0");
    }

    // ------------------------------------------------------------------ part 8: what the order costs

    static long nodesLcp(long[] a, int w) { // sum of (length - longest common prefix with the previous key)
        long nodes = 0;
        for (int i = 0; i < a.length; i++) {
            int lcp = 0;
            if (i > 0)
                for (int d = w; d >= 1; d--)
                    if (a[i] / POW26[w - d] == a[i - 1] / POW26[w - d]) {
                        lcp = d;
                        break;
                    }
            nodes += w - lcp;
        }
        return nodes;
    }

    static long nodesDepth(long[] a, int w) { // distinct prefixes at every depth
        long total = 0;
        for (int d = 1; d <= w; d++) {
            long div = POW26[w - d], prev = -1;
            for (long x : a) {
                long q = x / div;
                if (q != prev) {
                    total++;
                    prev = q;
                }
            }
        }
        return total;
    }

    static void partCost() {
        long[] dense = new long[456_976];
        for (int i = 0; i < dense.length; i++) dense[i] = i;
        long denseA = nodesLcp(dense, 4), denseB = nodesDepth(dense, 4);
        eq("8a dense keys: nodes by common prefixes", denseA, 475_254);
        eq("8a dense keys: nodes by distinct prefixes", denseB, 475_254);

        Random r = new Random(20261232L);
        long[] sp = new long[100_000];
        for (int i = 0; i < sp.length; i++) {
            long v = 0;
            for (int j = 0; j < 12; j++) v = v * 26 + r.nextInt(26);
            sp[i] = v;
        }
        sp = sortedUnique(sp);
        long a = nodesLcp(sp, 12), b = nodesDepth(sp, 12);
        eq("8b sparse keys: two ways to count nodes", a, b);
        double exp = 0;
        for (int d = 1; d <= 12; d++) {
            double m = Math.pow(26, d);
            exp += m * -Math.expm1(sp.length * Math.log1p(-1 / m));
        }
        need(Math.abs(a - exp) <= 600, "8b sparse nodes " + a + " against expectation " + exp);
        double perSparse = a / (double) sp.length, perDense = denseA / (double) dense.length;
        need(perSparse >= 8 * perDense, "8c nodes a key: sparse " + perSparse + ", dense " + perDense);

        int N = 20_000;
        long[] arr = new long[N];
        int size = 0;
        long shifts = 0;
        Random r2 = new Random(20261233L);
        for (int i = 0; i < N; i++) {
            long x = r2.nextLong() >>> 1;
            int pos = Arrays.binarySearch(arr, 0, size, x);
            if (pos < 0) pos = -pos - 1;
            System.arraycopy(arr, pos, arr, pos + 1, size - pos);
            arr[pos] = x;
            shifts += size - pos;
            size++;
        }
        need(Math.abs(shifts - 99_995_000L) <= 2_830_000L, "8d keys moved by 20,000 inserts: " + shifts);
        need(shifts >= 4_000L * N, "8d keys moved per insert at least 4,000: " + shifts / (double) N);
        note("8. trie nodes: 456,976 dense keys " + denseA + " (" + perDense + " a key); 100,000 random 12-letter keys " + a + " (" + perSparse
                + " a key, expected " + exp + "); 20,000 inserts into a sorted array moved " + shifts + " keys ("
                + (shifts / (double) N) + " each), a hash put moves none");
    }
}
