// V1 · 2026-12-22 22:14 CST
/*
 * B-interval-index referee (layer 3). Standard library only, fixed seeds, no clock, no files, no network.
 *
 * What the page says: the ranges of one room are kept as half-open intervals [start, end) ordered by start; a new
 * [s, e) overlaps nothing iff the neighbour before it (the greatest start <= s) ends at or before s and the
 * neighbour after it (the smallest start > s) starts at or after e; finding the two takes about log2(n) steps (17
 * for 100,000 bookings, against 100,000 for a scan); the test and the insert must be one conditional write on a
 * version kept for the room; one version per room makes a popular room a hot key, and one record per night needs
 * 30 conditional writes for 30 nights, all to succeed or be undone; it breaks when overlap is allowed up to a count
 * and when ends are closed. The old referee (D04SameOrder) tests the order of writes, not this test.
 *
 * Checks (every number derived by hand, or by a second program in another language, before the first run):
 *  1. Exhaustive, 12 days. Ranges [s, e), 0 <= s < e <= 12, back-to-back allowed. h(12) = 1 and h(i) = h(i+1) +
 *     (h(i+1) + ... + h(12)) count the sets of disjoint ranges that start on day i or later: h(0) = F(25) = 75,025
 *     sets, each tried against all C(13, 2) = 78 candidates: 5,851,950 tests. A candidate that is free of a set
 *     is that set with one range marked, so the free pairs number the total size of all sets, by the same
 *     recursion on (count, total size): 411,900 free, 5,440,050 clashing. The scan, the two-neighbour test (binary
 *     search) and the recursion must agree on these numbers, and the test must agree with the scan in every case.
 *     Broken, each must accept a clash at least once and none may reject a free candidate (they only err one way):
 *     the neighbour before alone ([7,9) held, [5,8) asked), the neighbour after alone ([1,4) held, [3,6) asked),
 *     and the lookup of a booking that starts on the candidate's first day (the page's case: [3,6) held, [5,8) asked).
 *  2. At scale. 100,000 bookings (booking i starts at 10 i + r, r in 0..2, lasts 1 to 7 days: disjoint and sorted)
 *     against 200,000 random candidates of 1 to 12 days, tested night by night in a bitmap: the sorted-array test and
 *     a tree-based test (floor and higher entries) both agree with the bitmap, and both answers occur. A search for the
 *     position takes at most 17 probes and at least 16: the search tree has 100,000 inner nodes in 100,001
 *     leaves; 16 levels hold 65,535 inner nodes, so no leaf is above depth 16 and, with 34,465 inner nodes on the
 *     17th level, some leaf is at depth 16 and none below 17; 17 = ceil(log2(100,000)) = bit length of 99,999.
 *  3. One record per room. Two requests of two steps (read, then write): C(4,2) = 6 interleavings. Overlapping [3,6)
 *     and [5,8), plain write: both pass when both read before either writes, 4 of 6, ending overlapped; 2 serial
 *     runs hold 1 each, the 4 hold 2 each: 10 bookings in all. Conditional write on the version: 0 overlapped, one
 *     booking in each run (6 in all) and 4 retries (the second write meets a changed version). Disjoint [3,6) and
 *     [8,10): both held in all 6 runs either way (12 in all), the conditional write still retries 4 times (a false
 *     conflict). Ten disjoint stays started together on one version: each round one write wins, 10 + 9 + ... + 1 = 55
 *     attempts, 45 failed, 10 rounds; one record per night: 10 stays of 3 nights make 30 attempts, none fails. A
 *     30-night stay with one record per night: 30 writes when free; when night k is held, k writes (k - 1 won, 1
 *     failed) and k - 1 undo writes = 2k - 1 (31 for k = 16); one range record: 1 write when free, 0 when refused.
 *  4. Overlap allowed up to a count. Over days 0..4 there are 15 ranges, so 32,768 sets. The ranges that overlap at
 *     once are counted three ways (night by night, a sweep line with ends before starts, a greedy room assignment
 *     with a heap of ends, LC-0253): equal in all 32,768; a sweep that puts starts first never counts fewer and
 *     counts more in at least one. Capacity 1, 2, 3: sets whose busiest night is within it 89 (= F(11), as in 1),
 *     1,049, 4,869; cases (set x 15 candidates) 1,335, 15,735, 73,035; a candidate fits iff every night of it is
 *     below capacity, equal to the sweep line on the set plus the candidate. The two-neighbour test never accepts a
 *     candidate that does not fit (an accepted clash would need c holders of one night that all start by the
 *     candidate's first day and so cover its first night as well as the before-neighbour's nights: more than c
 *     there), but refuses ones that fit: 0, 3,783 and 29,727 of those cases (hand case: [0,4) and [2,5) held, [4,5)
 *     asked, night 4 held once, the neighbour before ends on 5).
 *  5. The ends. Back-to-back pairs [s, m), [m, e) over days 0..8: C(9,3) = 84. As checkout days (nights s..m-1 and
 *     m..e-1) all 84 are free: the half-open test accepts all 84, a test with closed ends refuses all 84. As last
 *     nights (nights s..m and m..e) all 84 share night m: the half-open test still accepts all 84 (84 double
 *     bookings), the closed test refuses all 84.
 *  6. The cited drills. DR-083: an arrival every 30 s (120 an hour), 5,400 s each (1.5 hours): from the 180th
 *     arrival on exactly 180 are in progress at each arrival (5,400 / 30), the mean; with random arrivals (mean gap
 *     30 s) over 200 hours the busiest moment holds at least 191: the count at a moment is Poisson(180), P(>= 191) =
 *     0.2169 by the normal approximation ((190.5 - 180) / 13.416 = 0.783), 133 moments 5,400 s apart are independent,
 *     so P(peak <= 190) < 8e-15, and the busiest moment is at an arrival. DR-084: 10 claims on 40 slots clash with
 *     probability 1 - (40 x 39 x ... x 31) / 40^10 = 0.70665068, above the drill's approximation 1 - exp(-10 x 9 /
 *     80) = 0.67534753 (the drill's 67.53475326 percent) and far above the guess of 25 percent; 400,000 trials land
 *     within 6 sqrt(p (1 - p) / 400,000) = 0.00432 of the exact value, and the approximation is 43 sigma away.
 * Not modelled: the conditional write itself (B-conditional-write), hot-key limits, deletes and moves of a stay.
 */
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Random;
import java.util.TreeMap;

public class BkIntervalIndex {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-interval-index " + why);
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
        partExhaustive();
        partScale();
        partConcurrent();
        partCapacity();
        partEnds();
        partDrills();
        System.out.println("OK B-interval-index checks=" + checks);
        if (args.length > 0 && args[0].equals("show")) System.out.print(notes);
    }

    // ------------------------------------------------------------------ the tests on sorted arrays

    /** How many starts are <= s (binary search; st sorted, k entries). */
    static int startsAtMost(int[] st, int k, int s) {
        int lo = 0, hi = k;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (st[mid] <= s) lo = mid + 1;
            else hi = mid;
        }
        return lo;
    }

    /** The page's test: the neighbour before ends at or before s, the neighbour after starts at or after e. */
    static boolean neighbourFree(int[] st, int[] en, int k, int s, int e) {
        int i = startsAtMost(st, k, s);
        if (i > 0 && en[i - 1] > s) return false;
        if (i < k && st[i] < e) return false;
        return true;
    }

    /** The same with closed ends: an end day is a held day, so touching ranges clash. */
    static boolean neighbourFreeClosed(int[] st, int[] en, int k, int s, int e) {
        int i = startsAtMost(st, k, s);
        if (i > 0 && en[i - 1] >= s) return false;
        if (i < k && st[i] <= e) return false;
        return true;
    }

    static boolean beforeOnlyFree(int[] st, int[] en, int k, int s, int e) {
        int i = startsAtMost(st, k, s);
        return !(i > 0 && en[i - 1] > s);
    }

    static boolean afterOnlyFree(int[] st, int[] en, int k, int s, int e) {
        int i = startsAtMost(st, k, s);
        return !(i < k && st[i] < e);
    }

    /** The page's pressure: look for a booking that starts on the candidate's first day. */
    static boolean sameStartFree(int[] st, int[] en, int k, int s, int e) {
        for (int j = 0; j < k; j++) if (st[j] == s) return false;
        return true;
    }

    /** The truth: scan every range, half-open overlap. */
    static boolean scanFree(int[] st, int[] en, int k, int s, int e) {
        for (int i = 0; i < k; i++) if (st[i] < e && s < en[i]) return false;
        return true;
    }

    // ------------------------------------------------------------------ 1. exhaustive

    static final int NEX = 12;
    static long sets, tests, freeScan, freeNeighbour, disagree, freeRejectedByBroken;
    static final long[] acceptedClash = new long[3];

    static void gen(int pos, int[] st, int[] en, int k) {
        if (pos == NEX) {
            evaluate(st, en, k);
            return;
        }
        gen(pos + 1, st, en, k);
        for (int e = pos + 1; e <= NEX; e++) {
            st[k] = pos;
            en[k] = e;
            gen(e, st, en, k + 1);
        }
    }

    static void evaluate(int[] st, int[] en, int k) {
        sets++;
        for (int s = 0; s < NEX; s++) {
            for (int e = s + 1; e <= NEX; e++) {
                tests++;
                boolean truth = scanFree(st, en, k, s, e);
                boolean nb = neighbourFree(st, en, k, s, e);
                if (truth) freeScan++;
                if (nb) freeNeighbour++;
                if (nb != truth) disagree++;
                boolean b0 = beforeOnlyFree(st, en, k, s, e), b1 = afterOnlyFree(st, en, k, s, e), b2 = sameStartFree(st, en, k, s, e);
                if (b0 && !truth) acceptedClash[0]++;
                if (b1 && !truth) acceptedClash[1]++;
                if (b2 && !truth) acceptedClash[2]++;
                if ((!b0 || !b1 || !b2) && truth) freeRejectedByBroken++;
            }
        }
    }

    /** Second model: the number of sets and the total number of ranges in all of them, by recursion on the first free day. */
    static long[] recursion() {
        long[] cnt = new long[NEX + 1], tot = new long[NEX + 1];
        cnt[NEX] = 1;
        for (int pos = NEX - 1; pos >= 0; pos--) {
            long c = cnt[pos + 1], t = tot[pos + 1];
            for (int e = pos + 1; e <= NEX; e++) {
                c += cnt[e];
                t += tot[e] + cnt[e];
            }
            cnt[pos] = c;
            tot[pos] = t;
        }
        return new long[] {cnt[0], tot[0]};
    }

    static long fib(int n) {
        long a = 0, b = 1;
        for (int i = 0; i < n; i++) {
            long c = a + b;
            a = b;
            b = c;
        }
        return a;
    }

    static void partExhaustive() {
        gen(0, new int[NEX], new int[NEX], 0);
        long[] rec = recursion();
        eq("1a sets of disjoint ranges over 12 days, F(25)", sets, 75_025);
        eq("1a sets by the recursion", rec[0], sets);
        eq("1a sets by the Fibonacci number", fib(25), sets);
        eq("1a tests, 75,025 x 78", tests, 5_851_950L);
        eq("1b free pairs by the scan", freeScan, 411_900);
        eq("1b free pairs as the total size of all sets", rec[1], freeScan);
        eq("1b clashing pairs", tests - freeScan, 5_440_050L);
        eq("1c free pairs by the two-neighbour test", freeNeighbour, freeScan);
        eq("1c two-neighbour test against the scan, disagreements", disagree, 0);
        need(acceptedClash[0] >= 1, "1d the neighbour before alone must accept a clash");
        need(acceptedClash[1] >= 1, "1d the neighbour after alone must accept a clash");
        need(acceptedClash[2] >= 1, "1d the lookup of the same start must accept a clash");
        eq("1d free candidates rejected by the broken tests", freeRejectedByBroken, 0);
        // the hand cases
        int[] stA = {3}, enA = {6};
        need(!scanFree(stA, enA, 1, 5, 8) && sameStartFree(stA, enA, 1, 5, 8) && !neighbourFree(stA, enA, 1, 5, 8),
                "1e page case: [3,6) held, [5,8) asked; the lookup of a start on day 5 finds none and accepts");
        int[] stB = {7}, enB = {9};
        need(!scanFree(stB, enB, 1, 5, 8) && beforeOnlyFree(stB, enB, 1, 5, 8) && !neighbourFree(stB, enB, 1, 5, 8),
                "1e [7,9) held, [5,8) asked: the neighbour before alone accepts, the neighbour after refuses");
        int[] stC = {1}, enC = {4};
        need(!scanFree(stC, enC, 1, 3, 6) && afterOnlyFree(stC, enC, 1, 3, 6) && !neighbourFree(stC, enC, 1, 3, 6),
                "1e [1,4) held, [3,6) asked: the neighbour after alone accepts, the neighbour before refuses");
        note("a. exhaustive: " + sets + " sets, " + tests + " tests, " + freeScan + " free; accepted clashes: before-only "
                + acceptedClash[0] + ", after-only " + acceptedClash[1] + ", same-start " + acceptedClash[2]);
    }

    // ------------------------------------------------------------------ 2. at scale

    static int probesFor(int[] st, int k, int s) {
        int lo = 0, hi = k, p = 0;
        while (lo < hi) {
            p++;
            int mid = (lo + hi) >>> 1;
            if (st[mid] <= s) lo = mid + 1;
            else hi = mid;
        }
        return p;
    }

    static final class Room {
        final TreeMap<Integer, Integer> m = new TreeMap<>();
        long version = 0;

        boolean free(int s, int e) {
            Map.Entry<Integer, Integer> before = m.floorEntry(s), after = m.higherEntry(s);
            if (before != null && before.getValue() > s) return false;
            if (after != null && after.getKey() < e) return false;
            return true;
        }

        void insert(int s, int e) {
            m.put(s, e);
            version++;
        }

        boolean disjoint() {
            int prevEnd = Integer.MIN_VALUE;
            for (Map.Entry<Integer, Integer> x : m.entrySet()) {
                if (x.getKey() < prevEnd) return false;
                prevEnd = x.getValue();
            }
            return true;
        }
    }

    static void partScale() {
        int n = 100_000;
        Random g = new Random(20261225L);
        int[] st = new int[n], en = new int[n];
        boolean[] occ = new boolean[10 * n + 64];
        Room tree = new Room();
        for (int i = 0; i < n; i++) {
            int s = 10 * i + g.nextInt(3), len = 1 + g.nextInt(7);
            st[i] = s;
            en[i] = s + len;
            tree.m.put(s, s + len);
            for (int d = s; d < s + len; d++) occ[d] = true;
        }
        int badArray = 0, badTree = 0, clash = 0, cand = 200_000;
        for (int q = 0; q < cand; q++) {
            int s = g.nextInt(10 * n), e = s + 1 + g.nextInt(12);
            boolean truth = true;
            for (int d = s; d < e; d++) {
                if (occ[d]) {
                    truth = false;
                    break;
                }
            }
            if (!truth) clash++;
            if (neighbourFree(st, en, n, s, e) != truth) badArray++;
            if (tree.free(s, e) != truth) badTree++;
        }
        eq("2a candidates", cand, 200_000);
        eq("2a sorted-array test against the bitmap, disagreements", badArray, 0);
        eq("2a tree test against the bitmap, disagreements", badTree, 0);
        need(clash > 0 && clash < cand, "2a both answers must occur, clashes " + clash);
        int maxP = probesFor(st, n, -1), minP = maxP;
        for (int i = 0; i < n; i++) {
            int p = probesFor(st, n, st[i]);
            maxP = Math.max(maxP, p);
            minP = Math.min(minP, p);
        }
        eq("2b most probes of a search", maxP, 17);
        eq("2b fewest probes of a search", minP, 16);
        eq("2c ceil(log2(100,000)) as the bit length of 99,999", 64 - Long.numberOfLeadingZeros(n - 1L), 17);
        eq("2c a scan reads every booking", n, 100_000);
        note("b. " + n + " bookings: " + clash + " of " + cand + " candidates clash; a search takes " + minP + " to " + maxP
                + " probes against a scan of " + n);
    }

    // ------------------------------------------------------------------ 3. one record per room

    /** Two requests of two steps each in all 6 interleavings. Returns {runs ending with overlap, retries, bookings held in all runs}. */
    static long[] twoRequests(int[] a, int[] b, boolean conditional) {
        long overlapRuns = 0, retries = 0, held = 0, runs = 0;
        int[][] rq = {a, b};
        for (int mask = 0; mask < 16; mask++) {
            if (Integer.bitCount(mask) != 2) continue;
            runs++;
            Room room = new Room();
            int[] next = new int[2];
            long[] seen = new long[2];
            boolean[] passed = new boolean[2];
            for (int slot = 0; slot < 4; slot++) {
                int who = ((mask >> slot) & 1) == 1 ? 0 : 1;
                int s = rq[who][0], e = rq[who][1];
                if (next[who] == 0) {
                    seen[who] = room.version;
                    passed[who] = room.free(s, e);
                    next[who] = 1;
                } else if (passed[who]) {
                    if (!conditional || room.version == seen[who]) {
                        room.insert(s, e);
                    } else {
                        retries++;
                        if (room.free(s, e)) room.insert(s, e);     // read again, test again, write
                    }
                }
            }
            if (!room.disjoint()) overlapRuns++;
            held += room.m.size();
        }
        eq("3a interleavings of two requests", runs, 6);
        return new long[] {overlapRuns, retries, held};
    }

    /** n disjoint stays started together against one version. Returns {attempts, failures, rounds, held}. */
    static long[] rounds(int n) {
        Room room = new Room();
        ArrayList<int[]> pending = new ArrayList<>();
        for (int i = 0; i < n; i++) pending.add(new int[] {4 * i, 4 * i + 3});
        long attempts = 0, failures = 0, rounds = 0;
        while (!pending.isEmpty()) {
            rounds++;
            long seen = room.version;
            ArrayList<int[]> again = new ArrayList<>();
            for (int[] q : pending) {
                attempts++;
                if (room.version == seen) {
                    room.insert(q[0], q[1]);
                } else {
                    failures++;
                    again.add(q);
                }
            }
            pending = again;
        }
        return new long[] {attempts, failures, rounds, room.m.size()};
    }

    /** One record per night: conditional writes night by night, undone if a night is held. Returns the writes made. */
    static long nightWrites(boolean[] taken, int from, int nights) {
        long writes = 0;
        int done = 0;
        for (int i = 0; i < nights; i++) {
            writes++;
            if (taken[from + i]) break;
            taken[from + i] = true;
            done++;
        }
        if (done < nights) {
            for (int i = 0; i < done; i++) {
                writes++;
                taken[from + i] = false;
            }
        }
        return writes;
    }

    static void partConcurrent() {
        int[] a = {3, 6}, b = {5, 8}, c = {8, 10};
        long[] plain = twoRequests(a, b, false);
        long[] cond = twoRequests(a, b, true);
        eq("3b overlapping, plain write: runs with overlap", plain[0], 4);
        eq("3b overlapping, plain write: bookings held in all runs", plain[2], 10);
        eq("3c overlapping, conditional write: runs with overlap", cond[0], 0);
        eq("3c overlapping, conditional write: retries", cond[1], 4);
        eq("3c overlapping, conditional write: bookings held (one a run)", cond[2], 6);
        long[] plainD = twoRequests(a, c, false);
        long[] condD = twoRequests(a, c, true);
        eq("3d disjoint, plain: overlap runs", plainD[0], 0);
        eq("3d disjoint, plain: held", plainD[2], 12);
        eq("3d disjoint, conditional: overlap runs", condD[0], 0);
        eq("3d disjoint, conditional: held", condD[2], 12);
        eq("3d disjoint, conditional: retries (false conflicts)", condD[1], 4);

        long[] hot = rounds(10);
        eq("3e ten stays on one version: attempts", hot[0], 55);
        eq("3e ten stays on one version: failures", hot[1], 45);
        eq("3e ten stays on one version: rounds", hot[2], 10);
        eq("3e ten stays on one version: held", hot[3], 10);
        boolean[] nights = new boolean[200];
        long perNight = 0;
        for (int i = 0; i < 10; i++) perNight += nightWrites(nights, 4 * i, 3);
        eq("3f ten stays of three nights, one record a night: attempts", perNight, 30);

        boolean[] free = new boolean[100];
        eq("3g 30-night stay, free: conditional writes", nightWrites(free, 10, 30), 30);
        boolean[] clash = new boolean[100];
        clash[10 + 15] = true;                                   // night 16 of the stay is held
        eq("3g 30-night stay, night 16 held: writes with undo", nightWrites(clash, 10, 30), 31);
        int leftTaken = 0;
        for (int i = 10; i < 40; i++) if (clash[i] && i != 10 + 15) leftTaken++;
        eq("3g nights of the refused stay left taken", leftTaken, 0);

        Room room = new Room();
        room.insert(30, 40);
        long v0 = room.version;
        if (room.free(50, 80)) room.insert(50, 80);
        eq("3h range record: writes for a free 30-night stay", room.version - v0, 1);
        long v1 = room.version;
        if (room.free(35, 45)) room.insert(35, 45);
        eq("3h range record: writes for a clashing stay", room.version - v1, 0);
        note("c. two requests, overlapping: plain write " + plain[0] + " of 6 end overlapped; conditional " + cond[0] + " with "
                + cond[1] + " retries; ten stays on one version " + hot[0] + " attempts, " + hot[1] + " failed; per night "
                + perNight + " attempts; a 30-night stay 30 writes, 31 with a clash at night 16");
    }

    // ------------------------------------------------------------------ 4. overlap allowed up to a count

    /** The most ranges at once by a sweep line; endsFirst: at the same day the ends are counted before the starts. */
    static int sweepPeak(ArrayList<int[]> held, boolean endsFirst) {
        int k = held.size();
        int[] ev = new int[2 * k];
        for (int i = 0; i < k; i++) {
            int[] r = held.get(i);
            ev[2 * i] = r[0] * 4 + (endsFirst ? 2 : 0) + 1;      // a start: counted second when ends come first
            ev[2 * i + 1] = r[1] * 4 + (endsFirst ? 0 : 2);      // an end
        }
        Arrays.sort(ev);
        int cur = 0, peak = 0;
        for (int x : ev) {
            cur += (x & 1) == 1 ? 1 : -1;
            peak = Math.max(peak, cur);
        }
        return peak;
    }

    /** LC-0253: the fewest rooms, greedy by start with a heap of ends. */
    static int roomsNeeded(ArrayList<int[]> held) {
        ArrayList<int[]> byStart = new ArrayList<>(held);
        byStart.sort((x, y) -> x[0] != y[0] ? Integer.compare(x[0], y[0]) : Integer.compare(x[1], y[1]));
        PriorityQueue<Integer> ends = new PriorityQueue<>();
        int rooms = 0;
        for (int[] r : byStart) {
            if (!ends.isEmpty() && ends.peek() <= r[0]) ends.poll();
            ends.add(r[1]);
            rooms = Math.max(rooms, ends.size());
        }
        return rooms;
    }

    static void partCapacity() {
        final int n = 5;
        int[] rs = new int[15], re = new int[15];
        int m = 0;
        for (int s = 0; s < n; s++) {
            for (int e = s + 1; e <= n; e++) {
                rs[m] = s;
                re[m] = e;
                m++;
            }
        }
        eq("4a ranges over 5 days, C(6,2)", m, 15);

        long threeWaysDiffer = 0, brokenDiffers = 0, brokenBelow = 0;
        for (int mask = 0; mask < (1 << 15); mask++) {
            int[] night = new int[n];
            ArrayList<int[]> held = new ArrayList<>();
            for (int i = 0; i < 15; i++) {
                if (((mask >> i) & 1) == 1) {
                    held.add(new int[] {rs[i], re[i]});
                    for (int d = rs[i]; d < re[i]; d++) night[d]++;
                }
            }
            int byNights = 0;
            for (int d = 0; d < n; d++) byNights = Math.max(byNights, night[d]);
            int bySweep = sweepPeak(held, true), byRooms = roomsNeeded(held), byBroken = sweepPeak(held, false);
            if (byNights != bySweep || bySweep != byRooms) threeWaysDiffer++;
            if (byBroken != byNights) brokenDiffers++;
            if (byBroken < byNights) brokenBelow++;
        }
        eq("4a night count, sweep line and room assignment differ on sets", threeWaysDiffer, 0);
        need(brokenDiffers >= 1, "4b a sweep with starts first must count wrongly at least once");
        eq("4b a sweep with starts first counting fewer", brokenBelow, 0);

        long[] wantSets = {89, 1_049, 4_869}, wantCases = {1_335, 15_735, 73_035}, wantRefuse = {0, 3_783, 29_727};
        for (int cap = 1; cap <= 3; cap++) {
            long setsOk = 0, cases = 0, sweepWrong = 0, falseAccept = 0, falseRefuse = 0;
            for (int mask = 0; mask < (1 << 15); mask++) {
                int[] night = new int[n];
                int[] st = new int[15], en = new int[15];
                int k = 0;
                ArrayList<int[]> held = new ArrayList<>();
                for (int i = 0; i < 15; i++) {
                    if (((mask >> i) & 1) == 1) {
                        st[k] = rs[i];
                        en[k] = re[i];
                        k++;
                        held.add(new int[] {rs[i], re[i]});
                        for (int d = rs[i]; d < re[i]; d++) night[d]++;
                    }
                }
                int busiest = 0;
                for (int d = 0; d < n; d++) busiest = Math.max(busiest, night[d]);
                if (busiest > cap) continue;
                setsOk++;
                for (int i = 0; i < 15; i++) {
                    cases++;
                    boolean fits = true;
                    for (int d = rs[i]; d < re[i]; d++) if (night[d] + 1 > cap) fits = false;
                    ArrayList<int[]> plus = new ArrayList<>(held);
                    plus.add(new int[] {rs[i], re[i]});
                    if ((sweepPeak(plus, true) <= cap) != fits) sweepWrong++;
                    boolean nb = neighbourFree(st, en, k, rs[i], re[i]);
                    if (nb && !fits) falseAccept++;
                    if (!nb && fits) falseRefuse++;
                }
            }
            eq("4c capacity " + cap + ": sets within it", setsOk, wantSets[cap - 1]);
            eq("4c capacity " + cap + ": cases", cases, wantCases[cap - 1]);
            eq("4c capacity " + cap + ": sweep line against the night count, disagreements", sweepWrong, 0);
            eq("4d capacity " + cap + ": neighbour test accepting a candidate that does not fit", falseAccept, 0);
            eq("4d capacity " + cap + ": neighbour test refusing a candidate that fits", falseRefuse, wantRefuse[cap - 1]);
            note("d. capacity " + cap + ": " + setsOk + " sets, " + cases + " cases; the neighbour test refuses " + falseRefuse
                    + " that fit and accepts " + falseAccept + " that do not");
        }
        eq("4e capacity 1 sets equal the Fibonacci number F(11) of part 1", wantSets[0], fib(11));
        int[] hs = {0, 2}, he = {4, 5};
        need(!neighbourFree(hs, he, 2, 4, 5), "4f hand case: [0,4) and [2,5) held, [4,5) asked: the neighbour test refuses");
        int holders = 0;
        for (int i = 0; i < 2; i++) if (hs[i] <= 4 && 4 < he[i]) holders++;
        eq("4f night 4 is held by", holders, 1);
        need(holders + 1 <= 2, "4f so a second room can still take it");
    }

    // ------------------------------------------------------------------ 5. the ends

    static boolean[] nightsOf(int a, int b, boolean lastNightIncluded) {
        boolean[] x = new boolean[12];
        for (int d = a; d < (lastNightIncluded ? b + 1 : b); d++) x[d] = true;
        return x;
    }

    static boolean share(boolean[] x, boolean[] y) {
        for (int d = 0; d < x.length; d++) if (x[d] && y[d]) return true;
        return false;
    }

    static void partEnds() {
        int pairs = 0, freeH = 0, openAcceptH = 0, closedRefuseH = 0, clashC = 0, openAcceptC = 0, closedRefuseC = 0;
        for (int s = 0; s <= 8; s++) {
            for (int mid = s + 1; mid <= 8; mid++) {
                for (int e = mid + 1; e <= 8; e++) {
                    pairs++;
                    int[] st = {s}, en = {mid};
                    boolean open = neighbourFree(st, en, 1, mid, e);          // [s,mid) held, [mid,e) asked
                    boolean closed = neighbourFreeClosed(st, en, 1, mid, e);
                    boolean sharedH = share(nightsOf(s, mid, false), nightsOf(mid, e, false));   // checkout days
                    boolean sharedC = share(nightsOf(s, mid, true), nightsOf(mid, e, true));     // last nights
                    if (!sharedH) freeH++;
                    if (open) openAcceptH++;
                    if (!closed) closedRefuseH++;
                    if (sharedC) clashC++;
                    if (open) openAcceptC++;
                    if (!closed) closedRefuseC++;
                }
            }
        }
        eq("5a back-to-back pairs over days 0..8, C(9,3)", pairs, 84);
        eq("5b checkout days: pairs that really are free", freeH, 84);
        eq("5b checkout days: half-open test accepts", openAcceptH, 84);
        eq("5b checkout days: closed test refuses (false conflicts)", closedRefuseH, 84);
        eq("5c last nights: pairs that really share a night", clashC, 84);
        eq("5c last nights: half-open test accepts (double bookings)", openAcceptC, 84);
        eq("5c last nights: closed test refuses", closedRefuseC, 84);
        note("e. ends: 84 back-to-back pairs; as checkout days the closed test refuses all 84 free pairs; as last nights the half-open test double-books all 84");
    }

    // ------------------------------------------------------------------ 6. the drills

    /** The most and the fewest ranges in progress at the moments of arrival (the fewest from the 180th arrival on). */
    static long[] activeAtStarts(long[] starts, long[] ends) {
        long[] sortedEnds = ends.clone();
        Arrays.sort(sortedEnds);
        long most = 0, fewest = Long.MAX_VALUE;
        int ended = 0;
        for (int i = 0; i < starts.length; i++) {
            while (ended < sortedEnds.length && sortedEnds[ended] <= starts[i]) ended++;
            long active = (i + 1) - ended;
            most = Math.max(most, active);
            if (i >= 179 && i < starts.length - 1) fewest = Math.min(fewest, active);
        }
        return new long[] {most, fewest};
    }

    static void partDrills() {
        int arrivals = 2_000;
        long[] starts = new long[arrivals], ends = new long[arrivals];
        for (int k = 0; k < arrivals; k++) {
            starts[k] = 30L * k;
            ends[k] = starts[k] + 5_400;
        }
        long[] steady = activeAtStarts(starts, ends);
        eq("6a most in progress with an arrival every 30 s", steady[0], 180);
        eq("6a fewest in progress from the 180th arrival on", steady[1], 180);
        eq("6a the drill's mean, 120 an hour x 1.5 hours x 2 / 2", 120 * 3 / 2, 180);
        Random g = new Random(20261226L);
        ArrayList<Long> sList = new ArrayList<>();
        double t = 0;
        while (t < 720_000) {
            t += -30.0 * Math.log(1.0 - g.nextDouble());
            sList.add((long) t);
        }
        long[] ps = new long[sList.size()], pe = new long[sList.size()];
        for (int i = 0; i < ps.length; i++) {
            ps[i] = sList.get(i);
            pe[i] = ps[i] + 5_400;
        }
        long[] poisson = activeAtStarts(ps, pe);
        need(poisson[0] >= 191, "6b random arrivals: the busiest moment must hold at least 191, got " + poisson[0]);
        need(poisson[0] > steady[0], "6b the peak of random arrivals exceeds the mean the drill gives");

        double no = 1;
        for (int i = 0; i < 10; i++) no *= (40.0 - i) / 40.0;
        double exact = 1 - no, approx = 1 - Math.exp(-10.0 * 9 / (2 * 40));
        need(Math.abs(approx * 100 - 67.53475326) < 1e-6, "6c the drill's formula gives 67.53475326, got " + approx * 100);
        need(Math.abs(exact - 0.70665068) < 1e-8, "6c the exact chance is 0.70665068, got " + exact);
        int trials = 400_000, hits = 0;
        Random h = new Random(20261227L);
        for (int i = 0; i < trials; i++) {
            boolean[] seen = new boolean[40];
            boolean dup = false;
            for (int c = 0; c < 10; c++) {
                int slot = h.nextInt(40);
                if (seen[slot]) dup = true;
                seen[slot] = true;
            }
            if (dup) hits++;
        }
        double f = (double) hits / trials, band = 6 * Math.sqrt(exact * (1 - exact) / trials);
        need(Math.abs(f - exact) <= band, "6d trials " + f + " against " + exact + " within " + band);
        need(Math.abs(f - approx) > band, "6d the drill's approximation must lie outside the band, trials " + f);
        need(f > 0.25 + band, "6d far above the guess of 25 percent");
        note("f. DR-083: steady " + steady[0] + ", random arrivals peak " + poisson[0] + " (mean 180); DR-084: exact "
                + String.format("%.8f", exact) + ", drill approximation " + String.format("%.8f", approx) + ", trials " + f);
    }
}
