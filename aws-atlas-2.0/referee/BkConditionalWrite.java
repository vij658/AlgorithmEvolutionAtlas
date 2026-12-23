// V1 · 2026-12-22 23:12 CST
/*
 * B-conditional-write referee (layer 2). Standard library only, fixed seeds, no clock, no files, no network.
 *
 * What the page says: when several machines read a record and then write it back, a second writer can silently replace
 * the first (two people hold one seat) and a lock on one machine cannot stop a writer on another. The fix is a write
 * that carries a condition, "only if the version is still 7", which the store checks and applies in one step; a loser
 * is refused, reads again and decides. The store applies the winning writes one at a time, so every reader sees one
 * history. On a hot record most of the work is losing: at 10 buyers a second, with a gap of 0.05 s from the read to the
 * write, the odds that another write lands in that gap are 1 - e^(-10 x 0.05) = 39 percent (39.35). DR-057: 50 writes
 * a second and 40 ms give a first-time success of e^(-2) = 0.1353; DR-058: e^2 = 7.389 attempts per success. A condition
 * that looks at the wrong thing, such as a flag the write never changes, protects nothing.
 *
 * Model: one record with a value and a version, both 0 at the start. A writer reads both, then writes value + 1 (a
 * counter) or "sold to me" (a seat). Every schedule, that is every order in which the steps of the writers can happen,
 * is tried. A blind write always lands; a version-checked write lands only if the version is still the one read, and a
 * refused writer reads again.
 *
 * Checks (every number is derived before the first run, by a separate program; none is widened afterwards):
 *  1. Blind counter writes by n = 2, 3, 4 writers: all (2n)!/2^n = 6, 90, 2,520 schedules. Final value: for 2 writers
 *     1 in 4 schedules and 2 in 2; for 3 writers 1 in 48, 2 in 36, 3 in 6; for 4 writers 1 in 1,152, 2 in 1,056, 3 in
 *     288, 4 in 24. The schedules that lose nothing are n! = 2, 6, 24, and they are exactly the schedules in which no two
 *     read-to-write windows overlap (a second model that compares step positions: no schedule is lossless with an
 *     overlap and none is lossy without one).
 *  2. A seat sold by n buyers who write "sold to me" without a condition after reading it free: 6, 90, 2,520
 *     schedules; the number of buyers who believe they hold the seat is 1 or 2 for n = 2 (2 and 4 schedules), 1, 2 or
 *     3 for n = 3 (18, 36, 36) and 1 to 4 for n = 4 (360, 720, 864, 576).
 *  3. Version-checked counter writes with retry, n = 1 to 4, every schedule: 1, 6, 498 and 1,033,272 schedules, the final
 *     value and version are n in every one, the refusals per schedule are {0:2, 1:4} for 2 writers, {0:6, 1:60, 2:216,
 *     3:216} for 3, and {0:24, 1:672, 2:8,736, 3:59,616, 4:222,912, 5:430,272, 6:311,040} for 4 (the most is n(n-1)/2),
 *     and the schedules without a refusal number n!. Every read sees a value equal to its version and every landed write
 *     takes the version from k to k + 1 and the value to k + 1, so the readers see one history. A state-space search by
 *     a second method agrees on the refusal range 0 to n(n-1)/2 and on the final (n, n) for n = 2 to 5, with 18, 185,
 *     2,620 and 45,097 distinct states.
 *  4. The seat with a version condition: exactly one buyer holds it in every schedule (6, 498 and 207,000 schedules for
 *     2, 3 and 4 buyers); the refusals per schedule are {0:2, 1:4}, {0:18, 1:120, 2:360} and {0:360, 1:5,040, 2:40,320,
 *     3:161,280}, at most n - 1: each loser reads again, finds the seat sold and stops.
 *  5. A flag condition the write never changes refuses nothing: for 2, 3 and 4 writers the schedules, final values and
 *     the lossless count equal those of check 1, with zero refusals.
 *  6. Locks. Steps lock, read, write, unlock. Two writers on one lock: 2 schedules, both end at 2. Two writers each
 *     holding a lock of their own machine: 70 schedules, 36 end at 1 and 34 at 2, and an update is lost exactly when
 *     the read-to-write windows overlap. Three writers of which two share a lock: 990 schedules (1 in 36, 2 in 564, 3 in
 *     390), so the third still breaks the other two; all three on one lock: 6 schedules, all at 3.
 *  7. A hot record, in lock step: n writers read together, one lands and the rest are refused and read again. Attempts
 *     n(n+1)/2, refusals n(n-1)/2, a refused share of (n-1)/(n+1), for n = 1 to 12: more than half of the attempts are
 *     lost from n = 4 (3/5; at n = 3 exactly half) and at n = 10, 45 of 55. The refusals equal the largest number the
 *     exhaustive search finds for n = 2 to 5 (1, 3, 6, 10).
 *  8. The chance of a clash, simulated with a Poisson stream of other writes on a seeded generator, an attempt every
 *     second so that the windows are disjoint and independent: 100,000 attempts at 10 writes a second and a window of
 *     0.05 s give a clash fraction within 6 sigma = 0.009269 of 1 - e^(-0.5) = 0.393469; 100,000 attempts at 50 a
 *     second and 0.04 s give a no-clash fraction within 6 sigma = 0.006490 of e^(-2) = 0.135335 (DR-057); retrying
 *     straight away until 20,000 writes have landed takes 7.389056 attempts per success within 6 sigma = 0.2915
 *     (DR-058; the per-success spread is sqrt(1 - p)/p = 6.871 with p = e^(-2)). The page's 39 percent is the rounded
 *     39.35 (within 0.005 of 39.3469). A 30-term series for 1 - e^(-0.5) agrees with the library to 1e-12, and the
 *     drills' printed 0.1353352832 and 7.389056099 agree with e^(-2) and e^2 to 1e-9.
 */
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;

public class BkConditionalWrite {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-conditional-write " + why);
            System.exit(1);
        }
    }

    static void eq(String what, long got, long want) {
        need(got == want, what + ": got " + got + ", want " + want);
    }

    static void eqs(String what, String got, String want) {
        need(got.equals(want), what + ": got " + got + ", want " + want);
    }

    static void near(String what, double got, double want, double tol) {
        need(Math.abs(got - want) <= tol, what + ": got " + got + ", want " + want + " within " + tol);
    }

    static void note(String s) {
        notes.append(s).append('\n');
    }

    static String f(double x, int digits) {
        return String.format(Locale.ROOT, "%." + digits + "f", x);
    }

    static String dist(TreeMap<Integer, Long> m) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<Integer, Long> e : m.entrySet()) {
            if (sb.length() > 0) sb.append(',');
            sb.append(e.getKey()).append(':').append(e.getValue());
        }
        return sb.toString();
    }

    static long factorial(int n) {
        long r = 1;
        for (int i = 2; i <= n; i++) r *= i;
        return r;
    }

    static final int BLIND = 0, FLAG = 1, VERSION = 2;

    // ---------- a counter: read the value and the version, then write value + 1 ----------
    static final class Counter {
        final int n, mode;
        final int[] pc, readValue, readVersion, readAt, writeAt;
        int value, version, refused, pos;
        long schedules, readViolations, landViolations;
        long disjointLossless, disjointLossy, overlapLossless, overlapLossy;
        final TreeMap<Integer, Long> finals = new TreeMap<>();
        final TreeMap<Integer, Long> refusals = new TreeMap<>();

        Counter(int n, int mode) {
            this.n = n;
            this.mode = mode;
            pc = new int[n];
            readValue = new int[n];
            readVersion = new int[n];
            readAt = new int[n];
            writeAt = new int[n];
        }

        void rec() {
            boolean all = true;
            for (int w = 0; w < n; w++) {
                if (pc[w] != 2) {
                    all = false;
                    break;
                }
            }
            if (all) {
                finish();
                return;
            }
            for (int w = 0; w < n; w++) {
                if (pc[w] == 0) {
                    if (mode == VERSION && value != version) readViolations++;
                    int oldValue = readValue[w], oldVersion = readVersion[w], oldAt = readAt[w];
                    readValue[w] = value;
                    readVersion[w] = version;
                    readAt[w] = pos;
                    pc[w] = 1;
                    pos++;
                    rec();
                    pos--;
                    pc[w] = 0;
                    readValue[w] = oldValue;
                    readVersion[w] = oldVersion;
                    readAt[w] = oldAt;
                } else if (pc[w] == 1) {
                    boolean lands = mode != VERSION || readVersion[w] == version;
                    if (lands) {
                        int oldValue = value, oldVersion = version, oldAt = writeAt[w];
                        value = readValue[w] + 1;
                        version = version + 1;
                        if (mode == VERSION && (value != version || version != oldVersion + 1)) landViolations++;
                        writeAt[w] = pos;
                        pc[w] = 2;
                        pos++;
                        rec();
                        pos--;
                        pc[w] = 1;
                        writeAt[w] = oldAt;
                        value = oldValue;
                        version = oldVersion;
                    } else {
                        refused++;
                        pc[w] = 0;
                        pos++;
                        rec();
                        pos--;
                        pc[w] = 1;
                        refused--;
                    }
                }
            }
        }

        void finish() {
            schedules++;
            finals.merge(value, 1L, Long::sum);
            refusals.merge(refused, 1L, Long::sum);
            if (mode != VERSION) {
                boolean disjoint = true;
                for (int a = 0; a < n; a++) {
                    for (int b = a + 1; b < n; b++) {
                        if (!(writeAt[a] < readAt[b] || writeAt[b] < readAt[a])) disjoint = false;
                    }
                }
                boolean lossless = value == n;
                if (disjoint) {
                    if (lossless) disjointLossless++;
                    else disjointLossy++;
                } else {
                    if (lossless) overlapLossless++;
                    else overlapLossy++;
                }
            }
        }
    }

    static Counter runCounter(int n, int mode) {
        Counter c = new Counter(n, mode);
        c.rec();
        return c;
    }

    // ---------- a seat: read the owner; if it was free, write "sold to me" ----------
    static final class Seat {
        final int n, mode;
        final int[] pc, sawOwner, sawVersion;
        int owner = -1, version = 0, refused = 0, believers = 0;
        long schedules;
        final TreeMap<Integer, Long> believersDist = new TreeMap<>();
        final TreeMap<Integer, Long> refusalsDist = new TreeMap<>();

        Seat(int n, int mode) {
            this.n = n;
            this.mode = mode;
            pc = new int[n];
            sawOwner = new int[n];
            sawVersion = new int[n];
        }

        void rec() {
            boolean all = true;
            for (int w = 0; w < n; w++) {
                if (pc[w] != 2) {
                    all = false;
                    break;
                }
            }
            if (all) {
                schedules++;
                believersDist.merge(believers, 1L, Long::sum);
                refusalsDist.merge(refused, 1L, Long::sum);
                return;
            }
            for (int w = 0; w < n; w++) {
                if (pc[w] == 0) {
                    int oldOwner = sawOwner[w], oldVersion = sawVersion[w];
                    sawOwner[w] = owner;
                    sawVersion[w] = version;
                    pc[w] = 1;
                    rec();
                    pc[w] = 0;
                    sawOwner[w] = oldOwner;
                    sawVersion[w] = oldVersion;
                } else if (pc[w] == 1) {
                    if (sawOwner[w] != -1) {
                        pc[w] = 2;                       // saw it sold: stops
                        rec();
                        pc[w] = 1;
                    } else if (mode != VERSION || sawVersion[w] == version) {
                        int oldOwner = owner, oldVersion = version;
                        owner = w;
                        version++;
                        believers++;
                        pc[w] = 2;
                        rec();
                        pc[w] = 1;
                        believers--;
                        version = oldVersion;
                        owner = oldOwner;
                    } else {
                        refused++;
                        pc[w] = 0;                       // refused: reads again
                        rec();
                        pc[w] = 1;
                        refused--;
                    }
                }
            }
        }
    }

    static Seat runSeat(int n, int mode) {
        Seat s = new Seat(n, mode);
        for (int w = 0; w < n; w++) s.sawOwner[w] = -1;
        s.rec();
        return s;
    }

    // ---------- locks: lock, read, write, unlock ----------
    static final class Locks {
        final int n;
        final int[] lockOf, pc, readValue, readAt, writeAt;
        final boolean[] held = new boolean[4];
        int value, pos;
        long schedules, overlapLost, overlapOk, disjointLost, disjointOk;
        final TreeMap<Integer, Long> finals = new TreeMap<>();

        Locks(int[] lockOf) {
            this.n = lockOf.length;
            this.lockOf = lockOf;
            pc = new int[n];
            readValue = new int[n];
            readAt = new int[n];
            writeAt = new int[n];
        }

        void rec() {
            boolean all = true;
            for (int w = 0; w < n; w++) {
                if (pc[w] != 4) {
                    all = false;
                    break;
                }
            }
            if (all) {
                schedules++;
                finals.merge(value, 1L, Long::sum);
                boolean disjoint = true;
                for (int a = 0; a < n; a++) {
                    for (int b = a + 1; b < n; b++) {
                        if (!(writeAt[a] < readAt[b] || writeAt[b] < readAt[a])) disjoint = false;
                    }
                }
                boolean lost = value < n;
                if (disjoint) {
                    if (lost) disjointLost++;
                    else disjointOk++;
                } else {
                    if (lost) overlapLost++;
                    else overlapOk++;
                }
                return;
            }
            for (int w = 0; w < n; w++) {
                int k = lockOf[w];
                if (pc[w] == 0) {
                    if (held[k]) continue;
                    held[k] = true;
                    pc[w] = 1;
                    pos++;
                    rec();
                    pos--;
                    pc[w] = 0;
                    held[k] = false;
                } else if (pc[w] == 1) {
                    int oldValue = readValue[w], oldAt = readAt[w];
                    readValue[w] = value;
                    readAt[w] = pos;
                    pc[w] = 2;
                    pos++;
                    rec();
                    pos--;
                    pc[w] = 1;
                    readValue[w] = oldValue;
                    readAt[w] = oldAt;
                } else if (pc[w] == 2) {
                    int oldValue = value, oldAt = writeAt[w];
                    value = readValue[w] + 1;
                    writeAt[w] = pos;
                    pc[w] = 3;
                    pos++;
                    rec();
                    pos--;
                    pc[w] = 2;
                    writeAt[w] = oldAt;
                    value = oldValue;
                } else if (pc[w] == 3) {
                    held[k] = false;
                    pc[w] = 4;
                    pos++;
                    rec();
                    pos--;
                    pc[w] = 3;
                    held[k] = true;
                }
            }
        }
    }

    static Locks runLocks(int... lockOf) {
        Locks l = new Locks(lockOf);
        l.rec();
        return l;
    }

    // ---------- state-space search by a second method: refusal range and distinct states ----------
    static int[] searchStates(int n) {
        int len = 3 + 3 * n;                     // value, version, refused, pc[n], readValue[n], readVersion[n]
        ArrayDeque<int[]> stack = new ArrayDeque<>();
        HashSet<String> seen = new HashSet<>();
        int[] start = new int[len];
        seen.add(Arrays.toString(start));
        stack.push(start);
        int min = Integer.MAX_VALUE, max = -1, wrong = 0;
        while (!stack.isEmpty()) {
            int[] s = stack.pop();
            boolean all = true;
            for (int w = 0; w < n; w++) if (s[3 + w] != 2) all = false;
            if (all) {
                min = Math.min(min, s[2]);
                max = Math.max(max, s[2]);
                if (s[0] != n || s[1] != n) wrong++;
                continue;
            }
            for (int w = 0; w < n; w++) {
                int[] t = s.clone();
                if (s[3 + w] == 0) {
                    t[3 + w] = 1;
                    t[3 + n + w] = s[0];
                    t[3 + 2 * n + w] = s[1];
                } else if (s[3 + w] == 1) {
                    if (s[3 + 2 * n + w] == s[1]) {
                        t[0] = s[3 + n + w] + 1;
                        t[1] = s[1] + 1;
                        t[3 + w] = 2;
                    } else {
                        t[2] = s[2] + 1;
                        t[3 + w] = 0;
                    }
                } else {
                    continue;
                }
                if (seen.add(Arrays.toString(t))) stack.push(t);
            }
        }
        return new int[]{min, max, wrong, seen.size()};
    }

    // ---------- part 1: blind writes ----------
    static void partBlind() {
        String[] wantFinals = {"1:4,2:2", "1:48,2:36,3:6", "1:1152,2:1056,3:288,4:24"};
        for (int n = 2; n <= 4; n++) {
            Counter c = runCounter(n, BLIND);
            long interleavings = factorial(2 * n) / (1L << n);
            eq("1a schedules for " + n + " blind writers", c.schedules, interleavings);
            eqs("1b final values for " + n + " writers", dist(c.finals), wantFinals[n - 2]);
            eq("1c schedules that lose nothing for " + n + " writers are n!", c.finals.get(n), factorial(n));
            eq("1d lossless schedules with overlapping windows", c.overlapLossless, 0);
            eq("1e lossy schedules without overlapping windows", c.disjointLossy, 0);
            eq("1f disjoint-window schedules are n!", c.disjointLossless, factorial(n));
            eq("1g refusals with blind writes", c.refusals.size() == 1 && c.refusals.containsKey(0) ? 0 : 1, 0);
        }
        Counter two = runCounter(2, BLIND);
        eq("1h two writers: schedules that lose an update", two.schedules - two.finals.get(2), 4);
        note("1. blind writes: 2 writers lose an update in 4 of 6 schedules, 3 writers in 84 of 90, 4 writers in 2,496 of 2,520; the lossless ones are the n! with no overlap");
    }

    // ---------- part 2: the seat sold twice ----------
    static void partSeatBlind() {
        String[] want = {"1:2,2:4", "1:18,2:36,3:36", "1:360,2:720,3:864,4:576"};
        for (int n = 2; n <= 4; n++) {
            Seat s = runSeat(n, BLIND);
            eq("2a schedules for " + n + " buyers", s.schedules, factorial(2 * n) / (1L << n));
            eqs("2b buyers who believe they hold the seat, " + n + " buyers", dist(s.believersDist), want[n - 2]);
            need(s.believersDist.lastKey() == n, "2c all " + n + " buyers can end up believing it is theirs");
        }
        note("2. seat, no condition: with 2 buyers 4 of 6 schedules sell it twice; with 3 buyers 72 of 90 sell it at least twice");
    }

    // ---------- part 3: the version condition on a counter ----------
    static void partVersion() {
        long[] wantSchedules = {1, 6, 498, 1033272};
        String[] wantRefusals = {
                "0:1",
                "0:2,1:4",
                "0:6,1:60,2:216,3:216",
                "0:24,1:672,2:8736,3:59616,4:222912,5:430272,6:311040"};
        for (int n = 1; n <= 4; n++) {
            Counter c = runCounter(n, VERSION);
            eq("3a schedules for " + n + " checked writers", c.schedules, wantSchedules[n - 1]);
            eqs("3b final value for " + n + " writers", dist(c.finals), n + ":" + wantSchedules[n - 1]);
            eqs("3c refusals per schedule for " + n + " writers", dist(c.refusals), wantRefusals[n - 1]);
            eq("3d most refusals is n(n-1)/2", c.refusals.lastKey(), n * (n - 1) / 2);
            eq("3e schedules without a refusal are n!", c.refusals.get(0), factorial(n));
            eq("3f reads that saw a value different from the version", c.readViolations, 0);
            eq("3g landed writes that did not take version k to k + 1 and value to k + 1", c.landViolations, 0);
            long sum = 0;
            for (long v : c.refusals.values()) sum += v;
            eq("3h refusal counts add up to the schedules", sum, c.schedules);
        }
        long[] wantStates = {0, 0, 18, 185, 2620, 45097};
        for (int n = 2; n <= 5; n++) {
            int[] r = searchStates(n);
            eq("3i state search, fewest refusals for " + n + " writers", r[0], 0);
            eq("3j state search, most refusals for " + n + " writers", r[1], n * (n - 1) / 2);
            eq("3k state search, final states that are not (n, n)", r[2], 0);
            eq("3l distinct states for " + n + " writers", r[3], wantStates[n]);
        }
        note("3. version condition with retry: every one of 1,033,272 schedules of 4 writers ends at 4, with 0 to 6 refusals (n(n-1)/2); schedules without a refusal are the 24 that do not overlap");
    }

    // ---------- part 4: the seat with a version condition ----------
    static void partSeatChecked() {
        long[] wantSchedules = {6, 498, 207000};
        String[] wantRefusals = {"0:2,1:4", "0:18,1:120,2:360", "0:360,1:5040,2:40320,3:161280"};
        for (int n = 2; n <= 4; n++) {
            Seat s = runSeat(n, VERSION);
            eq("4a schedules for " + n + " checked buyers", s.schedules, wantSchedules[n - 2]);
            eqs("4b exactly one buyer holds the seat in every schedule, " + n + " buyers", dist(s.believersDist), "1:" + wantSchedules[n - 2]);
            eqs("4c refusals per schedule, " + n + " buyers", dist(s.refusalsDist), wantRefusals[n - 2]);
            eq("4d most refusals is n - 1", s.refusalsDist.lastKey(), n - 1);
        }
        note("4. seat with a version condition: one holder in every schedule; a lost race costs at most n - 1 refusals in all, one extra read per loser");
    }

    // ---------- part 5: a condition on a flag the write never changes ----------
    static void partFlag() {
        for (int n = 2; n <= 4; n++) {
            Counter blind = runCounter(n, BLIND);
            Counter flag = runCounter(n, FLAG);
            eq("5a schedules, " + n + " writers", flag.schedules, blind.schedules);
            eqs("5b final values equal those of blind writes, " + n + " writers", dist(flag.finals), dist(blind.finals));
            eqs("5c a flag refuses nothing, " + n + " writers", dist(flag.refusals), "0:" + flag.schedules);
            eq("5d lossless schedules, " + n + " writers", flag.finals.get(n), factorial(n));
            Counter checked = runCounter(n, VERSION);
            need(checked.finals.size() == 1 && checked.finals.firstKey() == n, "5e the version condition ends every schedule at " + n);
            need(flag.finals.size() > 1, "5f the flag leaves lost updates for " + n + " writers");
        }
        note("5. a condition on a flag the write does not change refuses nothing: 2 writers still lose an update in 4 of 6 schedules");
    }

    // ---------- part 6: locks ----------
    static void partLocks() {
        Locks one = runLocks(0, 0);
        eq("6a one shared lock: schedules", one.schedules, 2);
        eqs("6b one shared lock: final values", dist(one.finals), "2:2");
        Locks apart = runLocks(0, 1);
        eq("6c a lock on each machine: schedules", apart.schedules, 70);
        eqs("6d a lock on each machine: final values", dist(apart.finals), "1:36,2:34");
        eq("6e lost updates with disjoint windows", apart.disjointLost, 0);
        eq("6f lossless schedules with overlapping windows", apart.overlapOk, 0);
        eq("6g lost updates are exactly the overlapping schedules", apart.overlapLost, 36);
        Locks mixed = runLocks(0, 0, 1);
        eq("6h two share a lock, third apart: schedules", mixed.schedules, 990);
        eqs("6i two share a lock, third apart: final values", dist(mixed.finals), "1:36,2:564,3:390");
        eq("6j lost updates without overlap in that case", mixed.disjointLost, 0);
        eq("6k lossless schedules with an overlap in that case", mixed.overlapOk, 0);
        Locks all = runLocks(0, 0, 0);
        eq("6l three on one lock: schedules", all.schedules, 6);
        eqs("6m three on one lock: final values", dist(all.finals), "3:6");
        note("6. two writers each with the lock of their own machine: 36 of 70 schedules lose an update; one shared lock: 0 of 2");
    }

    // ---------- part 7: a hot record in lock step ----------
    static long[] lockstep(int n) {
        int version = 0;
        int[] readVersion = new int[n];
        boolean[] done = new boolean[n];
        int remaining = n;
        long attempts = 0, refused = 0;
        while (remaining > 0) {
            for (int w = 0; w < n; w++) if (!done[w]) readVersion[w] = version;
            for (int w = 0; w < n; w++) {
                if (done[w]) continue;
                attempts++;
                if (readVersion[w] == version) {
                    version++;
                    done[w] = true;
                    remaining--;
                } else {
                    refused++;
                }
            }
        }
        return new long[]{attempts, refused, version};
    }

    static void partHot() {
        for (int n = 1; n <= 12; n++) {
            long[] r = lockstep(n);
            eq("7a attempts for " + n + " writers", r[0], (long) n * (n + 1) / 2);
            eq("7b refusals for " + n + " writers", r[1], (long) n * (n - 1) / 2);
            eq("7c writes landed for " + n + " writers", r[2], n);
            if (n >= 4) need(2 * r[1] > r[0], "7d more than half of the attempts lost for " + n + " writers");
            if (n == 3) eq("7e at three writers exactly half are lost", 2 * r[1], r[0]);
        }
        long[] ten = lockstep(10);
        eq("7f ten writers: attempts", ten[0], 55);
        eq("7g ten writers: refusals", ten[1], 45);
        int[] wantMost = {0, 0, 1, 3, 6, 10};
        for (int n = 2; n <= 5; n++) eq("7h lock step is the worst case for " + n + " writers", lockstep(n)[1], wantMost[n]);
        note("7. lock step: 10 writers need 55 attempts and 45 of them are refused; from 4 writers more than half of the attempts are lost");
    }

    // ---------- part 8: the chance of a clash ----------
    static double gap(Random rnd, double rate) {
        return -StrictMath.log(1.0 - rnd.nextDouble()) / rate;
    }

    static double clashFraction(double rate, double window, int attempts, long seed) {
        Random rnd = new Random(seed);
        double next = gap(rnd, rate);
        int clashes = 0;
        for (int i = 0; i < attempts; i++) {
            double start = i;                                  // one attempt a second: windows never overlap
            while (next < start) next += gap(rnd, rate);
            if (next <= start + window) clashes++;
        }
        return (double) clashes / attempts;
    }

    static double attemptsPerSuccess(double rate, double window, int successes, long seed) {
        Random rnd = new Random(seed);
        double t = 0, next = gap(rnd, rate);
        long attempts = 0;
        int landed = 0;
        while (landed < successes) {
            while (next < t) next += gap(rnd, rate);
            attempts++;
            if (next <= t + window) {
                t = t + window;                                // refused: read again at once
            } else {
                landed++;
                t = t + window + 1.0;                          // landed: the next write starts later
            }
        }
        return (double) attempts / successes;
    }

    static double series(double x) {                           // 1 - e^(-x) by its alternating series
        double term = 1, sum = 0;
        for (int k = 1; k <= 30; k++) {
            term = term * x / k;
            sum += (k % 2 == 1 ? 1 : -1) * term;
        }
        return sum;
    }

    static void partClash() {
        double p = 1 - StrictMath.exp(-0.5);
        near("8a series for 1 - e^(-0.5)", series(0.5), p, 1e-12);
        near("8b the page's 39.35", 100 * p, 39.35, 0.005);
        eq("8c the page's 39 is the rounded value", Math.round(100 * p), 39);
        near("8d DR-057 printed value", StrictMath.exp(-2), 0.1353352832, 1e-9);
        near("8e DR-058 printed value", StrictMath.exp(2), 7.389056099, 1e-9);

        int n = 100000;
        double sd1 = Math.sqrt(p * (1 - p) / n);
        near("8f 6 sigma for the clash fraction", 6 * sd1, 0.009269, 0.000001);
        double got1 = clashFraction(10, 0.05, n, 20261222L);
        near("8g clash fraction at 10 writes a second and 0.05 s", got1, p, 6 * sd1);

        double ok = StrictMath.exp(-2);
        double sd2 = Math.sqrt(ok * (1 - ok) / n);
        near("8h 6 sigma for the first-time success", 6 * sd2, 0.006490, 0.000001);
        double got2 = 1 - clashFraction(50, 0.04, n, 20261223L);
        near("8i first-time success at 50 writes a second and 40 ms", got2, ok, 6 * sd2);

        int k = 20000;
        double sd3 = Math.sqrt(1 - ok) / ok / Math.sqrt(k);
        near("8j 6 sigma for attempts per success", 6 * sd3, 0.2915, 0.0001);
        double got3 = attemptsPerSuccess(50, 0.04, k, 20261224L);
        near("8k attempts per success at 50 writes a second and 40 ms", got3, StrictMath.exp(2), 6 * sd3);
        note("8. clash: " + f(got1, 4) + " against " + f(p, 4) + " at 10 a second and 50 ms; first-time success " + f(got2, 4) + " against " + f(ok, 4)
                + " at 50 a second and 40 ms; attempts per success " + f(got3, 3) + " against " + f(StrictMath.exp(2), 3));
    }

    public static void main(String[] args) {
        partBlind();
        partSeatBlind();
        partVersion();
        partSeatChecked();
        partFlag();
        partLocks();
        partHot();
        partClash();
        System.out.println("OK B-conditional-write checks=" + checks);
        if (args.length > 0 && args[0].equals("show")) System.out.print(notes);
    }
}
