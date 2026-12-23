// V1 · 2026-12-22 22:42 CST
/*
 * B-ranked-index referee (layer 3). Standard library only, fixed seeds, no clock, no files, no network.
 *
 * What the page says: keep the items in a structure sorted by score (a balanced tree, a skip list or, when only one end
 * matters, a heap); insert, remove and move cost about log2 n steps (ceil(log2 10,000,000) = 24, DR-061); the top k is
 * a walk of k steps from the end; the k-th item is a lookup when each node counts what is under it; a median is two
 * heaps within one item of each other (LC-0295); a score change is a move (the old entry goes, the new one comes), and
 * the index is a second copy of every item; at 50,000 updates a second x 24 steps = 1,200,000 steps a second on one
 * structure; split over m shards the global top k needs a merge of m x k candidates. DR-062: ten million entries of 64
 * bytes = 0.64 GB.
 *
 * Model. Items are (score, id) pairs packed into one long, score in the high bits, so equal scores are ordered by id and
 * every key is unique. The balanced trees are Java's red-black TreeMap and a treap of my own with a size in every node
 * (random priorities, so its shape is that of a random search tree whatever the insertion order). Every structure is
 * compared with the plain answer: scan every item and sort.
 *
 * Checks (every number below was derived by hand or by a separate program before the first run and was never widened):
 *  1  ceil(log2 10,000,000) = 24 in integers and as DR-061 writes it (ln n / ln 2); 50,000 x 24 = 1,200,000;
 *     10,000,000 x 64 = 640,000,000 bytes (DR-062). For n = 1 to 2,100 and every one of the n + 1 slots a new score can
 *     take, the worst binary search needs ceil(log2(n + 1)) comparisons, which differs from the page's ceil(log2 n)
 *     exactly at the 12 powers of two from 1 to 2,048; at 10,000,000 both are 24, and a complete tree of that size has 24 levels.
 *  2  Eight treaps of 100,000 random keys: the mean number of nodes visited by a search is within 1.4 of
 *     2 (1 + 1/n) H(n) - 3 = 21.18 (6 sigma = 6 x 0.648 / sqrt 8 = 1.37), never below the 15.69 of a complete tree, and
 *     the height is at least 17 (a complete tree of 100,000 keys); the walk for the top 10 visits between 10 and 10 +
 *     height nodes; the k-th from the top by counts takes at most height steps where a walk takes k.
 *  3  2,000 players, 20,000 score changes, top 10 compared every 10th change: the TreeMap and the treap (old entry
 *     removed, new one added) equal scan and sort every time; the rank of 20 players and the k-th item for k = 0, 9, 99,
 *     999, 1,999 equal the scan at 200 points; both indexes hold exactly 2,000 entries. Broken: leaving the old entry
 *     holds as many entries as distinct (score, id) pairs ever written and gives a wrong top 10 at least once.
 *  4  LC-0703: a heap of the 10 largest over 100,000 random values: its top equals the treap's 10th largest after every
 *     add, no add needs more than 3 swaps (floor(log2 10)), and the number of adds that replace the top is within 6 sigma
 *     of k (H(N) - H(k)) = 91.6 (sigma^2 = sum of p (1 - p), p = k / i).
 *  5  LC-0295: all 40,320 permutations of 1 to 8, two heaps (low half and high half, sizes within one, every low
 *     item at most every high item) give the median at all 322,560 steps. Broken: insert by value only, 212,976 wrong
 *     steps in 40,176 permutations; alternate halves, 234,144 in 39,744. 100,000 random values with ties: the two-heap
 *     median equals the treap's order statistic at every step.
 *  6  Shards. Exhaustive: 2 shards, 6 scores, top 3: keeping ceil(k / m) = 2 per shard is wrong for 16 of 64 placements,
 *     3 shards, 7 scores, top 3: keeping 1 per shard is wrong for 1,701 of 2,187; keeping k per shard, 0 of both. 100,000
 *     items on 16 shards, k = 10: 160 candidates, their top 10 equal the global top 10. A shard of 10,000,000 / 16 items
 *     has 20 levels: 50,000 / 16 = 3,125 updates a second x 20 = 62,500 steps a second against 1,200,000.
 *
 * Printed with the argument show: the numbers behind each part.
 */
import java.util.*;

public class BkRankedIndex {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-ranked-index " + why);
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
        partLevels();
        partTreaps();
        partIdentity();
        partHeap();
        partMedian();
        partShards();
        System.out.println("OK B-ranked-index checks=" + checks);
        if (args.length > 0 && args[0].equals("show")) System.out.print(notes);
    }

    // ------------------------------------------------------------------ helpers

    static long key(long score, int id) {
        return (score << 20) | id;
    }

    static int ceilLog2(long n) { // smallest b with 2^b >= n
        int b = 0;
        while ((1L << b) < n) b++;
        return b;
    }

    static int completeLevels(long n) { // levels of a complete binary tree of n nodes: smallest L with 2^L - 1 >= n
        int l = 1;
        while ((1L << l) - 1 < n) l++;
        return l;
    }

    static double harmonic(int n) {
        double h = 0;
        for (int i = 1; i <= n; i++) h += 1.0 / i;
        return h;
    }

    static double completeAverage(int n) { // least possible mean of (depth + 1) over the nodes of a binary tree
        long total = 0, left = n, cap = 1;
        int level = 1;
        while (left > 0) {
            long take = Math.min(cap, left);
            total += take * level;
            left -= take;
            cap *= 2;
            level++;
        }
        return total / (double) n;
    }

    /** A treap with a size in every node: insert, remove, k-th from the top, rank from the top, walk from the top. */
    static final class Treap {
        static final class Node {
            final long key;
            final int pri;
            int size = 1;
            Node l, r;

            Node(long key, int pri) {
                this.key = key;
                this.pri = pri;
            }
        }

        Node root;
        final Random rnd;
        long steps; // nodes visited by the last kth or topK

        Treap(long seed) {
            rnd = new Random(seed);
        }

        static int sz(Node t) {
            return t == null ? 0 : t.size;
        }

        static void upd(Node t) {
            t.size = 1 + sz(t.l) + sz(t.r);
        }

        static Node merge(Node a, Node b) {
            if (a == null) return b;
            if (b == null) return a;
            if (a.pri > b.pri) {
                a.r = merge(a.r, b);
                upd(a);
                return a;
            }
            b.l = merge(a, b.l);
            upd(b);
            return b;
        }

        static Node[] split(Node t, long key) { // keys below key, keys from key up
            if (t == null) return new Node[] {null, null};
            if (t.key < key) {
                Node[] s = split(t.r, key);
                t.r = s[0];
                upd(t);
                return new Node[] {t, s[1]};
            }
            Node[] s = split(t.l, key);
            t.l = s[1];
            upd(t);
            return new Node[] {s[0], t};
        }

        void insert(long key) {
            Node[] s = split(root, key);
            root = merge(merge(s[0], new Node(key, rnd.nextInt())), s[1]);
        }

        void remove(long key) {
            Node[] a = split(root, key);
            Node[] b = split(a[1], key + 1);
            root = merge(a[0], b[1]);
        }

        int size() {
            return sz(root);
        }

        long kthFromTop(int k) { // k = 0 is the largest
            Node t = root;
            steps = 0;
            int idx = sz(root) - 1 - k; // position counted from the smallest
            while (t != null) {
                steps++;
                int ls = sz(t.l);
                if (idx == ls) return t.key;
                if (idx < ls) t = t.l;
                else {
                    idx -= ls + 1;
                    t = t.r;
                }
            }
            throw new IllegalStateException("k out of range");
        }

        int rankFromTop(long key) { // how many keys are larger
            int greater = 0;
            Node t = root;
            while (t != null) {
                if (key < t.key) {
                    greater += 1 + sz(t.r);
                    t = t.l;
                } else if (key > t.key) t = t.r;
                else return greater + sz(t.r);
            }
            return -1;
        }

        long[] topK(int k) { // reverse in-order walk, counting the nodes visited
            long[] out = new long[Math.min(k, sz(root))];
            steps = 0;
            Deque<Node> st = new ArrayDeque<>();
            Node t = root;
            while (t != null) {
                st.push(t);
                steps++;
                t = t.r;
            }
            int c = 0;
            while (c < out.length && !st.isEmpty()) {
                Node x = st.pop();
                out[c++] = x.key;
                t = x.l;
                while (t != null) {
                    st.push(t);
                    steps++;
                    t = t.r;
                }
            }
            return out;
        }

        static long pathSum(Node t, int depth) { // sum of (depth + 1) over the nodes
            return t == null ? 0 : (depth + 1) + pathSum(t.l, depth + 1) + pathSum(t.r, depth + 1);
        }

        static int height(Node t) {
            return t == null ? 0 : 1 + Math.max(height(t.l), height(t.r));
        }
    }

    // ------------------------------------------------------------------ part 1: the number of steps

    static int placeComparisons(int n, int slot) { // binary search for the slot a new score takes among n sorted scores
        int lo = 0, hi = n, c = 0;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            c++;
            if (mid < slot) lo = mid + 1;
            else hi = mid;
        }
        return c;
    }

    static void partLevels() {
        eq("1a ceil(log2 10,000,000)", ceilLog2(10_000_000L), 24);
        eq("1a DR-061 as the drill writes it", (long) Math.ceil(Math.log(1e7) / Math.log(2)), 24);
        eq("1a complete tree of 10,000,000 keys: levels", completeLevels(10_000_000L), 24);
        eq("1b 50,000 updates a second x 24 steps", 50_000L * 24, 1_200_000);
        eq("1c DR-062: ten million entries of 64 bytes", 10_000_000L * 64, 640_000_000L);

        long worstWrong = 0, pageWrong = 0;
        List<Integer> off = new ArrayList<>();
        for (int n = 1; n <= 2_100; n++) {
            int worst = 0;
            for (int slot = 0; slot <= n; slot++) worst = Math.max(worst, placeComparisons(n, slot));
            if (worst != ceilLog2(n + 1L)) worstWrong++;
            if (worst != ceilLog2(n)) {
                pageWrong++;
                off.add(n);
            }
        }
        eq("1d worst binary search against ceil(log2(n + 1))", worstWrong, 0);
        eq("1d worst binary search against the page's ceil(log2 n): sizes that differ", pageWrong, 12);
        eq("1e at 10,000,000 the two agree", ceilLog2(10_000_001L), ceilLog2(10_000_000L));
        note("1. ceil(log2 10,000,000) = 24 (a complete tree of that size has 24 levels); a score is placed among n sorted ones in"
                + " ceil(log2(n + 1)) comparisons at worst, so the page's ceil(log2 n) is one short at exactly " + off
                + " (n = 1048576: " + ceilLog2(1_048_576L) + " against " + completeLevels(1_048_576L) + " levels); 50,000 x 24 = 1,200,000 steps a second");
    }

    // ------------------------------------------------------------------ part 2: what a real tree costs

    static void partTreaps() {
        int N = 100_000, R = 8;
        double expect = 2 * (1 + 1.0 / N) * harmonic(N) - 3, floor = completeAverage(N);
        double sum = 0;
        int minHeight = Integer.MAX_VALUE, maxHeight = 0;
        long badWalk = 0, badKth = 0;
        Random r = new Random(20261401L);
        for (int t = 0; t < R; t++) {
            Treap tr = new Treap(20261402L + t);
            for (int i = 0; i < N; i++) tr.insert(r.nextLong() >>> 1);
            double mean = Treap.pathSum(tr.root, 0) / (double) N;
            sum += mean;
            int h = Treap.height(tr.root);
            minHeight = Math.min(minHeight, h);
            maxHeight = Math.max(maxHeight, h);
            need(mean >= floor, "2b a tree cannot beat the complete tree: " + mean + " against " + floor);
            tr.topK(10);
            if (tr.steps < 10 || tr.steps > 10 + h) badWalk++;
            for (int k : new int[] {0, 9, 999, 49_999, 99_999}) {
                tr.kthFromTop(k);
                if (tr.steps > h) badKth++;
            }
        }
        double mean = sum / R;
        need(Math.abs(mean - expect) <= 1.4, "2a mean nodes visited " + mean + " against " + expect);
        need(minHeight >= 17, "2c height at least 17: " + minHeight);
        eq("2d top-10 walk visits between 10 and 10 + height nodes", badWalk, 0);
        eq("2e the k-th by counts takes at most height steps", badKth, 0);
        note("2. a treap of 100,000 keys visits " + mean + " nodes per search (expected " + expect + ", complete tree " + floor
                + ", log2 n = " + (Math.log(N) / Math.log(2)) + "), height " + minHeight + " to " + maxHeight
                + "; the k-th by counts takes at most the height where a walk takes k");
    }

    // ------------------------------------------------------------------ part 3: updates are moves

    static long[] topScan(int[] score, int k) { // the plain answer: every item, sorted
        long[] all = new long[score.length];
        for (int i = 0; i < score.length; i++) all[i] = key(score[i], i);
        Arrays.sort(all);
        long[] out = new long[k];
        for (int i = 0; i < k; i++) out[i] = all[all.length - 1 - i];
        return out;
    }

    static long[] topOf(TreeMap<Long, Integer> m, int k) {
        long[] out = new long[k];
        int c = 0;
        for (long x : m.descendingKeySet()) {
            out[c++] = x;
            if (c == k) break;
        }
        return out;
    }

    static boolean hasRepeatedId(long[] top) {
        HashSet<Long> ids = new HashSet<>();
        for (long x : top) if (!ids.add(x & 0xFFFFF)) return true;
        return false;
    }

    static void partIdentity() {
        int P = 2000, U = 20_000, K = 10;
        Random r = new Random(20261301L);
        int[] score = new int[P];
        TreeMap<Long, Integer> tm = new TreeMap<>();
        TreeMap<Long, Integer> stale = new TreeMap<>(); // broken: the old entry stays
        HashSet<Long> ever = new HashSet<>();
        Treap tr = new Treap(20261302L);
        for (int i = 0; i < P; i++) {
            score[i] = r.nextInt(1000); // many ties
            long k = key(score[i], i);
            tm.put(k, i);
            stale.put(k, i);
            ever.add(k);
            tr.insert(k);
        }
        long badTree = 0, badTreap = 0, wrongStale = 0, repeatStale = 0, badRank = 0, badKth = 0, compared = 0, points = 0;
        for (int u = 1; u <= U; u++) {
            int i = r.nextInt(P);
            int ns = r.nextInt(1000);
            long oldKey = key(score[i], i), newKey = key(ns, i); // the record store gives the old score
            tm.remove(oldKey);
            tm.put(newKey, i);
            tr.remove(oldKey);
            tr.insert(newKey);
            stale.put(newKey, i);
            ever.add(newKey);
            score[i] = ns;
            if (u % 10 == 0) {
                compared++;
                long[] truth = topScan(score, K);
                if (!Arrays.equals(topOf(tm, K), truth)) badTree++;
                if (!Arrays.equals(tr.topK(K), truth)) badTreap++;
                long[] st = topOf(stale, K);
                if (!Arrays.equals(st, truth)) wrongStale++;
                if (hasRepeatedId(st)) repeatStale++;
            }
            if (u % 100 == 0) {
                points++;
                long[] all = new long[P];
                for (int j = 0; j < P; j++) all[j] = key(score[j], j);
                long[] sorted = all.clone();
                Arrays.sort(sorted);
                for (int s = 0; s < 20; s++) {
                    int pl = r.nextInt(P);
                    int greater = 0;
                    for (long x : all) if (x > all[pl]) greater++;
                    if (tr.rankFromTop(all[pl]) != greater) badRank++;
                }
                for (int k : new int[] {0, 9, 99, 999, 1999}) if (tr.kthFromTop(k) != sorted[P - 1 - k]) badKth++;
            }
        }
        eq("3a TreeMap top 10 against scan and sort", badTree, 0);
        eq("3a treap top 10 against scan and sort", badTreap, 0);
        eq("3b ranks from counts against the scan", badRank, 0);
        eq("3b k-th from counts against the sorted list", badKth, 0);
        eq("3c entries in the TreeMap index", tm.size(), P);
        eq("3c entries in the treap index", tr.size(), P);
        eq("3d broken: entries held = distinct (score, id) pairs ever written", stale.size(), ever.size());
        need(stale.size() > 5L * P, "3d broken: the index grows with every update, " + stale.size() + " entries for " + P + " players");
        need(wrongStale >= 1, "3d broken: a wrong top 10 at least once");
        note("3. " + compared + " top-10 comparisons over " + U + " score changes of " + P + " players (ties common): TreeMap and treap equal"
                + " scan and sort every time, " + points + " rank and k-th checks agree; both indexes hold " + P
                + " entries. Without removing the old entry the index holds " + stale.size() + " entries, gives a wrong top 10 in " + wrongStale
                + " of " + compared + " comparisons, one player twice in " + repeatStale);
    }

    // ------------------------------------------------------------------ part 4: a heap when only one end matters

    static final class MinHeap {
        final long[] a;
        int size;

        MinHeap(int k) {
            a = new long[k];
        }

        void swap(int i, int j) {
            long t = a[i];
            a[i] = a[j];
            a[j] = t;
        }

        int add(long x) { // returns the swaps this add needed
            int sw = 0;
            if (size < a.length) {
                int i = size++;
                a[i] = x;
                while (i > 0 && a[(i - 1) / 2] > a[i]) {
                    swap(i, (i - 1) / 2);
                    i = (i - 1) / 2;
                    sw++;
                }
            } else if (x > a[0]) {
                a[0] = x;
                int i = 0;
                while (true) {
                    int l = 2 * i + 1, rr = l + 1, m = i;
                    if (l < size && a[l] < a[m]) m = l;
                    if (rr < size && a[rr] < a[m]) m = rr;
                    if (m == i) break;
                    swap(i, m);
                    i = m;
                    sw++;
                }
            }
            return sw;
        }
    }

    static void partHeap() {
        int N = 100_000, K = 10;
        Random r = new Random(20261501L);
        MinHeap h = new MinHeap(K);
        Treap tr = new Treap(20261502L);
        long bad = 0, replaced = 0;
        int maxSwaps = 0;
        for (int i = 0; i < N; i++) {
            long x = ((r.nextLong() >>> 24) << 20) | i; // 40-bit value, index in the low bits: unique
            long before = h.size == K ? h.a[0] : Long.MIN_VALUE;
            int sw = h.add(x);
            maxSwaps = Math.max(maxSwaps, sw);
            tr.insert(x);
            if (h.size == K) {
                if (h.a[0] != tr.kthFromTop(K - 1)) bad++;
                if (i >= K && h.a[0] != before) replaced++;
            }
        }
        eq("4a heap top against the treap's 10th largest, after every add", bad, 0);
        need(maxSwaps <= 3, "4b no add needs more than floor(log2 10) = 3 swaps: " + maxSwaps);
        double mean = 0, var = 0;
        for (int i = K + 1; i <= N; i++) {
            double p = (double) K / i;
            mean += p;
            var += p * (1 - p);
        }
        need(Math.abs(replaced - mean) <= 6 * Math.sqrt(var), "4c adds that replaced the top: " + replaced + " against " + mean);
        note("4. a heap of the 10 largest over " + N + " values: top equals the treap's 10th largest after every add, at most " + maxSwaps
                + " swaps an add, only " + replaced + " adds changed the top (expected " + mean + ")");
    }

    // ------------------------------------------------------------------ part 5: the median with two heaps

    static boolean permNext(int[] a) { // next permutation in lexicographic order
        int i = a.length - 2;
        while (i >= 0 && a[i] >= a[i + 1]) i--;
        if (i < 0) return false;
        int j = a.length - 1;
        while (a[j] <= a[i]) j--;
        int t = a[i];
        a[i] = a[j];
        a[j] = t;
        for (int lo = i + 1, hi = a.length - 1; lo < hi; lo++, hi--) {
            t = a[lo];
            a[lo] = a[hi];
            a[hi] = t;
        }
        return true;
    }

    static void partMedian() {
        int n = 8;
        long perms = 0, steps = 0;
        long[] wrongSteps = new long[3], wrongPerms = new long[3];
        long badInvariant = 0;
        int[] perm = new int[n];
        for (int i = 0; i < n; i++) perm[i] = i + 1;
        do {
            perms++;
            for (int variant = 0; variant < 3; variant++) {
                PriorityQueue<Integer> low = new PriorityQueue<>(Collections.reverseOrder()), high = new PriorityQueue<>();
                boolean[] present = new boolean[n + 1];
                int wrong = 0;
                for (int i = 0; i < n; i++) {
                    int x = perm[i];
                    present[x] = true;
                    if (variant == 0) {
                        low.add(x);
                        high.add(low.poll());
                        if (high.size() > low.size()) low.add(high.poll());
                        int d = low.size() - high.size();
                        if (d < 0 || d > 1 || (!high.isEmpty() && low.peek() > high.peek())) badInvariant++;
                    } else if (variant == 1) {
                        if (low.isEmpty() || x <= low.peek()) low.add(x);
                        else high.add(x);
                    } else {
                        if (i % 2 == 0) low.add(x);
                        else high.add(x);
                    }
                    int want = i / 2, seen = -1, med = -1; // the lower median: the (i/2)-th smallest so far
                    for (int v = 1; v <= n; v++)
                        if (present[v]) {
                            seen++;
                            if (seen == want) {
                                med = v;
                                break;
                            }
                        }
                    if (low.peek() != med) wrong++;
                    if (variant == 0) steps++;
                }
                wrongSteps[variant] += wrong;
                if (wrong > 0) wrongPerms[variant]++;
            }
        } while (permNext(perm));
        eq("5a permutations", perms, 40_320);
        eq("5a steps", steps, 322_560);
        eq("5b two heaps: wrong medians", wrongSteps[0], 0);
        eq("5b two heaps: sizes within one and low <= high violations", badInvariant, 0);
        eq("5c broken, insert by value only: wrong steps", wrongSteps[1], 212_976);
        eq("5c broken, insert by value only: permutations with a wrong step", wrongPerms[1], 40_176);
        eq("5d broken, alternate halves: wrong steps", wrongSteps[2], 234_144);
        eq("5d broken, alternate halves: permutations with a wrong step", wrongPerms[2], 39_744);

        int N = 100_000;
        Random r = new Random(20261601L);
        PriorityQueue<Long> low = new PriorityQueue<>(Collections.reverseOrder()), high = new PriorityQueue<>();
        Treap tr = new Treap(20261602L);
        long bad = 0, badSize = 0;
        for (int i = 0; i < N; i++) {
            long v = r.nextInt(10_000); // ties
            low.add(v);
            high.add(low.poll());
            if (high.size() > low.size()) low.add(high.poll());
            tr.insert((v << 20) | i);
            int cnt = i + 1;
            long med = tr.kthFromTop(cnt - 1 - (cnt - 1) / 2) >> 20; // lower median from the order statistic
            if (low.peek() != med) bad++;
            int d = low.size() - high.size();
            if (d < 0 || d > 1) badSize++;
        }
        eq("5e 100,000 values with ties: two-heap median against the treap", bad, 0);
        eq("5e sizes within one at every step", badSize, 0);
        note("5. two heaps give the median at all " + steps + " steps of " + perms + " permutations of 1 to 8; inserting by value only is wrong at "
                + wrongSteps[1] + " steps (" + wrongPerms[1] + " permutations), alternating halves at " + wrongSteps[2] + " (" + wrongPerms[2]
                + "); 100,000 values with ties agree with the order statistic");
    }

    // ------------------------------------------------------------------ part 6: shards

    static long wrongPlacements(int m, int n, int per, int k) {
        long wrong = 0, total = 1;
        for (int i = 0; i < n; i++) total *= m;
        for (long code = 0; code < total; code++) {
            int[] shard = new int[n + 1]; // score s (1..n) sits on shard[s]
            long c = code;
            for (int s = 1; s <= n; s++) {
                shard[s] = (int) (c % m);
                c /= m;
            }
            List<Integer> cand = new ArrayList<>();
            for (int sh = 0; sh < m; sh++) {
                int kept = 0;
                for (int s = n; s >= 1 && kept < per; s--)
                    if (shard[s] == sh) {
                        cand.add(s);
                        kept++;
                    }
            }
            cand.sort(Collections.reverseOrder());
            boolean ok = true;
            for (int i = 0; i < k; i++) if (cand.size() <= i || cand.get(i) != n - i) ok = false;
            if (!ok) wrong++;
        }
        return wrong;
    }

    static void partShards() {
        eq("6a 2 shards, 6 scores, top 3, keeping ceil(k / m) = 2 per shard: wrong placements", wrongPlacements(2, 6, 2, 3), 16);
        eq("6a 2 shards, 6 scores, top 3, keeping k = 3 per shard: wrong placements", wrongPlacements(2, 6, 3, 3), 0);
        eq("6b 3 shards, 7 scores, top 3, keeping 1 per shard: wrong placements", wrongPlacements(3, 7, 1, 3), 1_701);
        eq("6b 3 shards, 7 scores, top 3, keeping k = 3 per shard: wrong placements", wrongPlacements(3, 7, 3, 3), 0);

        int N = 100_000, M = 16, K = 10;
        Random r = new Random(20261701L);
        long[] all = new long[N];
        List<List<Long>> shards = new ArrayList<>();
        for (int s = 0; s < M; s++) shards.add(new ArrayList<>());
        for (int i = 0; i < N; i++) {
            long k = key(r.nextInt(1_000_000), i);
            all[i] = k;
            shards.get((int) Long.remainderUnsigned(mix64(i), M)).add(k);
        }
        Arrays.sort(all);
        List<Long> cand = new ArrayList<>();
        int smallest = Integer.MAX_VALUE;
        for (List<Long> s : shards) {
            smallest = Math.min(smallest, s.size());
            Collections.sort(s, Collections.reverseOrder());
            cand.addAll(s.subList(0, K));
        }
        cand.sort(Collections.reverseOrder());
        eq("6c candidates to merge: m x k", cand.size(), 160);
        long bad = 0;
        for (int i = 0; i < K; i++) if (cand.get(i) != all[N - 1 - i]) bad++;
        eq("6c merged top 10 against the global top 10", bad, 0);
        eq("6d levels of a shard holding 10,000,000 / 16 items", ceilLog2(10_000_000L / 16), 20);
        eq("6d steps a second on one shard", 50_000L / 16 * 20, 62_500);
        eq("6e candidates at 1,000 shards and k = 10", 1_000L * 10, 10_000);
        note("6. keeping ceil(k / m) per shard loses the top 3 in 16 of 64 placements (2 shards) and 1,701 of 2,187 (3 shards); keeping k loses none;"
                + " 16 shards of " + smallest + "+ items give 160 candidates whose top 10 is the global top 10; one shard of a sixteenth does"
                + " 62,500 steps a second against 1,200,000");
    }

    static long mix64(long z) {
        z += 0x9E3779B97F4A7C15L;
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }
}
