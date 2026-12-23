// V5 · 2026-12-23 14:49 CST
import java.util.*;

/**
 * Referee for chapter 2, the architecture ladder, rungs AR-00 to AR-11 (DESIGN-CH2.md). The model is the invented product Notes; every
 * figure below is an assumption of the walk and none is a fact about AWS. This class checks the arithmetic and the order that the walk
 * draws from it, each limit by a second route: the disk by filling it day by day, the load by searching for the largest crowd that fits,
 * availability by listing every up and down state of the parts, the slow tail by listing every pattern of slow calls.
 *
 * Worked out by hand before the first run (a user is a daily active user):
 *  - Load. 4 cores run 60 percent busy: 2,400 core-ms a second, so a day holds 2,400 x 86,400 = 207,360,000 core-ms. The busiest second is
 *    3 times the average, so a user who costs c ms a day uses 3c of that. A user's day: 24 feed loads (database 12 ms, program 10 ms),
 *    72 light reads (1 ms, 10 ms), 4 writes (4 ms, 10 ms). Database 24 x 12 + 72 x 1 + 4 x 4 = 288 + 72 + 16 = 376 ms; program 100 x 10 =
 *    1,000 ms; both on one box 1,376 ms.
 *    Program alone: 207,360,000 / 3,000 = 69,120 (exact). Database alone: 207,360,000 / 1,128 = 183,829.78, so 183,829 users fit
 *    (1,128 x 183,829 = 207,359,112; one more user, 207,360,240, is over). One box: 207,360,000 / 4,128 = 50,232.56, so 50,232.
 *  - Disk. 800 GB = 8,000,000,000 units of 0.0001 MB. A user-day adds 0.3 x 2 MB = 6,000 units of photos and 13 of rows (0.4745 MB = 4,745
 *    units a year, 4,745 / 365 = 13), 6,013 a day, 2,194,745 a year. 3,645 users hold 7,999,845,525 after a year (fits, with 154,475 to
 *    spare); 3,646 hold 8,002,040,270 and fill the disk on day 365 (day 364 is 7,980,116,872). Rows alone, photos moved to object
 *    storage: 8,000,000,000 / 4,745 = 1,685,985.25, so 1,685,985 users fill one primary in a year; two shards, 3,371,970 (3,371,970.49).
 *    The disk comes first on one box: 3,645 against 50,232, nearly fourteen times sooner. At 3,645 users the processor uses
 *    3,645 x 13,760 tenth-ms x 3 = 150,465,600 of the 2,073,600,000 in its planned budget: 7.26 percent.
 *  - Availability. Machines and volumes 0.999 each, a zone event 0.0003 (invented). One box, machine and volume: 0.999^2 = 0.998001, down
 *    0.001999, 17.5 hours a year. Program machine, database machine and its volume in series: 0.999^3 = 0.997003, down 0.002997 x 43,800
 *    minutes = 131.3 minutes a month; 99.9 percent allows 43.8, so it is 2.997 times over (my first note said three times, which is
 *    not quite so). Series is worse than one box. One box alone: 0.001999 x 43,800 = 87.56 minutes a month, also over.
 *    Pairs in one zone: program pair 1 - 0.001^2 = 0.999999; database pair, each side machine and volume, 1 - 0.001999^2 = 0.999996004;
 *    times 0.9997 for the zone: 0.999695005, down 0.000304995 x 8,760 = 2.67 hours a year; 99.99 percent allows 52.6 minutes.
 *    Zones: program servers in 3 zones (down each 1 - 0.9997 x 0.999 = 0.0012997, cubed 2.2e-9), database pair in 2 zones (down each
 *    1 - 0.9997 x 0.999 x 0.999 = 0.0022984, squared 5.28e-6): down 5.285e-6 x 525,600 = 2.78 minutes a year. The product ignores that
 *    the program server and the database node of one zone share its zone event; listing every state includes it, and the two differ by
 *    about 1e-10, so they agree to 1e-9. Both database nodes in one zone: down about 0.0003 + 4e-6 = 3.04e-4, 57 times worse.
 *  - Cache. 90 percent of the reads hit: database 0.1 x (288 + 72) + 16 = 52 ms, 207,360,000 / 156 = 1,329,230.77, so 1,329,230.
 *    Replicas take every read: writes only, 16 ms, 207,360,000 / 48 = 4,320,000 (exact), a cap that no hit ratio can pass.
 *    To carry 500,000 users the cost must be at most 207,360,000 / 1,500,000 = 138.24 ms: 3.6 x (100 - h) + 16 <= 138.24, so h >= 66.04,
 *    and the smallest whole percent is 67 (66 gives 139.6 ms, over).
 *  - Tail. A call is slow with chance 0.01; a feed load that waits for S calls is slow with 1 - 0.99^S: 0.01, 0.0199, 0.029701,
 *    0.039404 for 1 to 4, 0.0772553 for 8, 0.1485422 for 16 (0.99^16 = 0.9227447^2 = 0.8514578). The most that keeps it at or under 2 percent: S = 2.
 *  - Feeds filled on write. A post is 200 inserts at 1 ms, the post itself and 3 reactions are 4 writes at 4 ms, and 10 percent of 96 reads
 *    miss at 1 ms: 200 + 16 + 9.6 = 225.6 ms. 207,360,000 / 676.8 = 306,382.98, so 306,382 users a shard. 10,000,000 / 306,382 = 32.64: 33
 *    shards. Feeds of 200 entries at 40 bytes: 306,382 x 200 x 40 = 2,451,056,000 bytes, 2.45 GB, under 1 percent of the 800 GB disk.
 *    10,000,000 / 69,120 = 144.68: 145 program servers. With a standby for every shard: 145 + 66 = 211 machines; one failure in 1,000
 *    days each is 1,000 / 211 = 4.74 days between failures. 33 shards, a primary failing once in 1,000 days each: 1,000 / 33 = 30.30 days.
 *  - Cells and distance. One release to one of 10 cells reaches 100 / 10 = 10 percent. 8,000 km each way at 200 km a millisecond: 80 ms
 *    there and back, 320 ms for 4 trips one after the other.
 *  - Order. The limits, in users: disk 3,645; target 99.9 percent from 10,000; database processor 183,829; target 99.99 percent from
 *    500,000; rows disk 1,685,985; tail and two shards 3,371,970. If the 99.99 percent target comes at 150,000 instead, it lands before
 *    the processor limit (150,000 < 183,829), so the third and fourth swap: the ladder follows the numbers.
 *  - Rungs 07 to 11 (added at V3; the sums on those pages are now the drills DR-341 to DR-363). Retry storm: 10,000,000 x 24 x 3
 *    / 86,400 = 8,333.33 feed loads a second; one layer of 3 tries sends a failing store 3 calls for every original, two layers 3 x 3 = 9,
 *    and a retry budget of 10 percent (one retry token for every 10 original calls) 1.1 for every original, 9,166.67 a second. One retry
 *    for a call that is slow 1 time in 100: both tries slow 0.0001, a load of 8 calls left with a part missing 1 - 0.9999^8 = 0.00079972.
 *    Majorities: floor(n / 2) + 1, so 2 of 3 and 3 of 5; any two groups of that size from the same voters share one; one fewer does not
 *    (2 + 2 - 3 = 1, 3 + 3 - 5 = 1). A write to 2 and a read from 2 of 3 copies meet; 2 and 1 do not. 145 + 33 x 3 = 244 machines,
 *    1,000 / 244 = 4.10 days between failures. A 10 s lease is 10 / 3,153.6 = 0.317 percent of the 3,153.6 s a year that 99.99 percent
 *    allows. Cells: 1,000,000 users a cell need ceil(1,000,000 / 306,382) = 4 shards of 3 copies and ceil(1,000,000 / 69,120) = 15
 *    program servers, 12 + 15 = 27 machines, 270 for ten cells, 26 more than 244 (10.66 percent). A bug that fails 10 percent of requests
 *    in one cell of ten fails 1 percent of all; burn rate 0.01 / 0.0001 = 100 empties a 30-day budget (259.2 s of full outage) in 25,920 s,
 *    7.2 hours, and in all cells (burn 1,000) in 2,592 s, 43.2 minutes. A cell as up as the zone design (0.9999947152) behind a router
 *    up 0.99999: 0.9999847152, down 8.03 minutes a year; the router alone is down 5.26. Distance: 2 x 1,000 / 200 = 10 ms, 40 ms for four
 *    trips. 10,000,000 x 4 x 3 / 86,400 = 1,388.9 writes a second, so a lag of 1 s puts up to 1,389 at risk. Two Regions fit one failure
 *    only while each runs at 50 percent or less. Machines: 2 x 270 = 540 live in both, 1.5 x 270 = 405 warm. Money (all invented): 10
 *    cents a machine-hour x 730 hours = 73 dollars; 540 x 73 = 39,420 and 244 x 73 = 17,812 a month; 30 percent off the 240 data
 *    machines saves 5,256. A quota of 300 against 270 is headroom 1.11; at 5 percent growth a month it is passed in month 3 (270 x 1.05^2
 *    = 297.7, 270 x 1.05^3 = 312.6) and reached at 2.16 months. A recovery of 30 minutes is 30 / 52.56 = 57.1 percent of a 99.99 percent
 *    year's budget, 5 + 10 + 25 + 7 = 47 minutes is 89.4 percent, 17 minutes over.
 *  - Sums the pages first proposed (V4: the drills DR-328 to DR-340 that this class did not yet replay). A dead server of three still gets a
 *    third of the peak calls until the probe drops it: 183,829 x 100 x 3 / 86,400 = 638.295 calls a second, a third is 212.765, and 30 s of it
 *    is 6,382.95, so 6,383. Both pairs up with no zone event: 0.999999 x 0.999996004 = 0.999995004, down 0.000004996 x 43,800 = 0.2188 minutes
 *    a month. Fewer than 3 of 4 program servers up: 0.999^4 + 4 x 0.001 x 0.999^3 = 0.999994008, down 5.992e-6 x 43,800 = 0.2624 minutes.
 *    Zones: 25 program servers carry 1,685,985 users (24 carry 1,658,880; 25 carry 1,728,000). Losing the biggest zone must leave 25: over
 *    3 zones 38 (13, 13, 12; 37 leaves 24), over 4 zones 34 (9, 9, 8, 8; 33 leaves 24), over 2 zones 50 (49 leaves 24). The 99.99 percent target
 *    allows 52.56 minutes a year, the zone design spends 2.78, so 49.78 are left; a failover of 120 s is 2 minutes: 24 fit (48), the 25th (50)
 *    does not. Two shards at the peak: 3,371,970 x 24 x 3 / 86,400 = 2,809.975 feed loads a second, each asking both shards: 5,619.95 calls.
 *    Going from 2 shards to 3 by hash mod n, a key stays when its hash mod 2 equals its hash mod 3, which is 2 of the 6 residues, so 2/3 move.
 *    A user with 1,000,000 followers costs 1,000,000 / 200 = 5,000 times an average post.
 *  - What if (V4: one input of the model changed at a time; the drills DR-364 to DR-372). A photo of 1 MB instead of 2: 0.3 x 10,000 = 3,000
 *    units a day plus 13 = 3,013, 8,000,000,000 / (3,013 x 365 = 1,099,745) = 7,274.4, so 7,274 (7,275 fill the disk inside the year), under
 *    10,000. One post in ten with a photo: 0.1 x 20,000 = 2,000 + 13 = 2,013 a day, 8,000,000,000 / 734,745 = 10,888.1, so 10,888, past 10,000:
 *    the target comes first. A 2 TB disk is 20,000,000,000 units: rows alone 20,000,000,000 / 4,745 = 4,214,963.1; two such disks 8,429,926.
 *    Cache hits 80 percent: database 0.2 x (288 + 72) + 16 = 88 ms, 207,360,000 / 264 = 785,454.5, so 785,454. A target of 99.95 percent
 *    allows 0.0005 x 525,600 = 262.8 minutes a year; the pair in one zone is down 160.31, so 102.49 minutes are to spare. A peak of twice the
 *    average: 207,360,000 / (2 x 376) = 275,744.7. 400 followed accounts: a feed load costs 24 ms (taken as linear in the accounts read), the
 *    database 24 x 24 + 72 + 16 = 664 ms, 207,360,000 / 1,992 = 104,096.4. Store calls slow 0.5 percent of the time: 1 - 0.995^4 = 0.0198505
 *    stays under 2 percent and 1 - 0.995^5 = 0.0248 does not, so 4 shards, 4 x 1,685,985 = 6,743,940. 400 followers: 400 + 12 + 9.6 = 421.6 ms,
 *    207,360,000 / 1,264.8 = 163,946.9, so 163,946 a shard, and 10,000,000 / 163,946 = 60.996: 61 shards.
 */
public class ArLadder {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL AR-ladder " + why);
            System.exit(1);
        }
    }

    static void near(String what, double got, double want, double tol) {
        need(Math.abs(got - want) <= tol, what + ": expected " + want + " within " + tol + " but got " + got);
    }

    // ---- load, in whole tenths of a millisecond so that every sum is exact ----
    static final long BUDGET = 4L * 600 * 86_400 * 10;                    // core-tenth-ms in a day at 4 cores x 60 percent: 2,073,600,000
    static final long PEAK = 3;
    // a user-day: number of calls, database tenth-ms, program tenth-ms. Feed loads, light reads, writes.
    static final long[][] KINDS = {{24, 120, 100}, {72, 10, 100}, {4, 40, 100}};

    static long dbCost() { long s = 0; for (long[] k : KINDS) s += k[0] * k[1]; return s; }
    static long appCost() { long s = 0; for (long[] k : KINDS) s += k[0] * k[2]; return s; }

    /** Database cost of a user-day when hitPct percent of the reads (feed loads and light reads) are answered by a cache. */
    static long dbCostCached(int hitPct) {
        long reads = KINDS[0][0] * KINDS[0][1] + KINDS[1][0] * KINDS[1][1];
        long writes = KINDS[2][0] * KINDS[2][1];
        return reads * (100 - hitPct) / 100 + writes;
    }

    static boolean fits(long users, long cost) { return users * cost * PEAK <= BUDGET; }

    /** The most users that fit, found by bisection on the question "does it fit?", not by dividing. */
    static long mostUsers(long cost) {
        long lo = 0, hi = 4_000_000_000L;
        while (lo < hi) {
            long mid = (lo + hi + 1) >>> 1;
            if (fits(mid, cost)) lo = mid; else hi = mid - 1;
        }
        return lo;
    }

    // ---- disk, in whole units of 0.0001 MB, filled day by day ----
    static final long DISK = 8_000_000_000L;      // 800 GB
    static final long PHOTO_PER_DAY = 6_000;      // one post a day, 3 in 10 with a 2 MB photo (20,000 units): 0.3 x 20,000
    static final long ROWS_PER_DAY = 13;          // 0.4745 MB a year is 4,745 units, 13 a day

    /** The day on which users fill disks of 800 GB each, counted day by day; 0 if they last the whole year. */
    static int fillDay(long users, long perUserDay, long disks) {
        long used = 0;
        for (int day = 1; day <= 365; day++) {
            used += users * perUserDay;
            if (used > DISK * disks) return day;
        }
        return 0;
    }

    static long mostForYear(long perUserDay, long disks) {
        long lo = 0, hi = 1_000_000_000L;
        while (lo < hi) {
            long mid = (lo + hi + 1) >>> 1;
            if (fillDay(mid, perUserDay, disks) == 0) lo = mid; else hi = mid - 1;
        }
        return lo;
    }

    // ---- V4: a disk of any size, another peak, and servers spread over zones ----
    static final long UNITS_PER_MB = 10_000;      // the disk is counted in units of 0.0001 MB

    /** The day on which users fill a disk of diskUnits, counted day by day; 0 if they last the whole year. */
    static int fillDayUnits(long users, long perUserDay, long diskUnits) {
        long used = 0;
        for (int day = 1; day <= 365; day++) {
            used += users * perUserDay;
            if (used > diskUnits) return day;
        }
        return 0;
    }

    static long mostForYearUnits(long perUserDay, long diskUnits) {
        long lo = 0, hi = 1_000_000_000L;
        while (lo < hi) {
            long mid = (lo + hi + 1) >>> 1;
            if (fillDayUnits(mid, perUserDay, diskUnits) == 0) lo = mid; else hi = mid - 1;
        }
        return lo;
    }

    static boolean fitsAt(long users, long cost, long peak) { return users * cost * peak <= BUDGET; }

    /** The most users that fit when the busiest second is peak times the average, found by bisection. */
    static long mostUsersAt(long cost, long peak) {
        long lo = 0, hi = 4_000_000_000L;
        while (lo < hi) {
            long mid = (lo + hi + 1) >>> 1;
            if (fitsAt(mid, cost, peak)) lo = mid; else hi = mid - 1;
        }
        return lo;
    }

    /** Over every way to place n servers in z zones, the most that survive the loss of the biggest zone (every placement listed). */
    static int bestLeft(int n, int z) { return place(n, z, 0, n); }

    private static int place(int left, int zonesLeft, int biggestSoFar, int n) {
        if (zonesLeft == 1) return n - Math.max(biggestSoFar, left);
        int best = 0;
        for (int k = 0; k <= left; k++) best = Math.max(best, place(left - k, zonesLeft - 1, Math.max(biggestSoFar, k), n));
        return best;
    }

    static int fewestOverZones(int needed, int z) { int n = needed; while (bestLeft(n, z) < needed) n++; return n; }

    static int upCount(boolean[] s) { int c = 0; for (boolean b : s) if (b) c++; return c; }

    /** Minutes a year that 99.99 percent allows. */
    static double yearBudgetMinutes() { return 525_600 / 10_000.0; }

    // ---- availability, by listing every state of the parts ----
    interface Up { boolean test(boolean[] s); }

    /** Chance that the system is down: the chances of every combination of part states in which it is not up, added. */
    static double down(double[] up, Up f) {
        int n = up.length;
        double total = 0;
        for (int mask = 0; mask < (1 << n); mask++) {
            boolean[] s = new boolean[n];
            double p = 1;
            for (int i = 0; i < n; i++) {
                s[i] = ((mask >> i) & 1) == 1;
                p *= s[i] ? up[i] : 1 - up[i];
            }
            if (!f.test(s)) total += p;
        }
        return total;
    }

    /** Chance that a request waiting for s calls is slow, by listing every pattern of slow and quick calls. */
    static double slow(int s, double p) {
        double total = 0;
        for (int mask = 1; mask < (1 << s); mask++) {
            int k = Integer.bitCount(mask);
            total += Math.pow(p, k) * Math.pow(1 - p, s - k);
        }
        return total;
    }

    static final double M = 0.999, V = 0.999, Z = 1 - 0.0003;

    static int smallest(long need, long each) { long k = 0; while (k * each < need) k++; return (int) k; }

    // ---- rungs 07 to 11: replays and listings, not formulas ----

    /** True if every group of a voters and every group of b voters, from the same n, share at least one voter (every pair listed). */
    static boolean allMeet(int n, int a, int b) {
        for (int x = 0; x < (1 << n); x++) {
            if (Integer.bitCount(x) != a) continue;
            for (int y = 0; y < (1 << n); y++) {
                if (Integer.bitCount(y) == b && (x & y) == 0) return false;
            }
        }
        return true;
    }

    /** Calls that reach a store which always fails, for one original call, when layer i makes tries[i] tries and each try calls the next layer. */
    static long storm(int[] tries, int layer) {
        if (layer == tries.length) return 1;
        long calls = 0;
        for (int k = 0; k < tries[layer]; k++) calls += storm(tries, layer + 1);
        return calls;
    }

    /** Calls sent to a store that always fails: each original call tries once, and may try again up to maxTries in all, but a retry
     *  costs one token and each original call earns budgetPct hundredths of a token. */
    static long sentWithBudget(long originals, int maxTries, int budgetPct) {
        long tokens = 0, sent = 0;
        for (long i = 0; i < originals; i++) {
            sent++;
            tokens += budgetPct;
            for (int t = 1; t < maxTries && tokens >= 100; t++) { tokens -= 100; sent++; }
        }
        return sent;
    }

    /** Seconds until a budget (in milliseconds of full outage) is used up when every second of the burn uses drain milliseconds of it. */
    static int secondsToEmpty(long budgetMillis, long drainMillisPerSecond) {
        long used = 0;
        int s = 0;
        while (used < budgetMillis) { used += drainMillisPerSecond; s++; }
        return s;
    }

    public static void main(String[] args) {
        // ---------- AR-00: one box ----------
        long app = appCost(), db = dbCost();
        need(app == 10_000 && db == 3_760, "program 1,000 ms and database 376 ms a user-day, but " + app + " and " + db + " tenth-ms");
        long appUsers = mostUsers(app), dbUsers = mostUsers(db), boxUsers = mostUsers(app + db);
        need(appUsers == 69_120 && fits(69_120, app) && !fits(69_121, app), "one program server carries 69,120, but " + appUsers);
        need(dbUsers == 183_829 && fits(183_829, db) && !fits(183_830, db), "the database alone carries 183,829, but " + dbUsers);
        need(boxUsers == 50_232 && !fits(50_233, app + db), "one box carries 50,232 on the processor, but " + boxUsers);
        need(ROWS_PER_DAY * 365 == 4_745 && PHOTO_PER_DAY * 365 == 2_190_000, "a year is 2,190,000 units of photos and 4,745 of rows");
        long perDay = PHOTO_PER_DAY + ROWS_PER_DAY;
        long diskUsers = mostForYear(perDay, 1);
        need(diskUsers == 3_645, "the disk lasts the year for 3,645 users, but " + diskUsers);
        need(fillDay(3_645, perDay, 1) == 0 && fillDay(3_646, perDay, 1) == 365, "one more user fills it on day 365, but day " + fillDay(3_646, perDay, 1));
        need(fillDay(3_646, perDay, 1) > 364, "the disk is not yet full on day 364");
        need(diskUsers < boxUsers && boxUsers / diskUsers == 13, "the disk limit comes first, nearly 14 times sooner: " + boxUsers + " / " + diskUsers);
        near("share of the planned processor budget used at 3,645 users, percent", 100.0 * 3_645L * (app + db) * PEAK / BUDGET, 7.26, 0.01);
        notes.append(String.format("one box: program %d, database %d, both %d; disk %d users (one more fills it on day %d)%n",
                appUsers, dbUsers, boxUsers, diskUsers, fillDay(3_646, perDay, 1)));

        // ---------- AR-01: two tiers; one box, in series ----------
        double oneBox = down(new double[]{M, V}, s -> s[0] && s[1]);
        double twoTiers = down(new double[]{M, M, V}, s -> s[0] && s[1] && s[2]);
        near("one box down", oneBox, 1 - M * V, 1e-12);
        near("two tiers down", twoTiers, 1 - M * M * V, 1e-12);
        need(twoTiers > oneBox, "machines in series are worse than one box: " + twoTiers + " against " + oneBox);
        double monthMinutes = 43_800;
        need(Math.abs(twoTiers * monthMinutes - 131.27) < 0.01 && twoTiers * monthMinutes / 43.8 > 2.99 && twoTiers * monthMinutes / 43.8 < 3.0, "two tiers are down 131.3 minutes a month, 2.997 times what 99.9 percent allows, but " + twoTiers * monthMinutes);
        need(oneBox * monthMinutes > 43.8, "even one box misses 99.9 percent (43.8 minutes a month)");
        near("one box, minutes a month", oneBox * monthMinutes, 87.5562, 0.001);
        need(Math.abs(oneBox * 8_760 - 17.51) < 0.01, "one box is down 17.5 hours a year, but " + oneBox * 8_760);

        // ---------- AR-02: a pair behind a balancer; the database is the serial part ----------
        need(3 * appUsers >= dbUsers && 2 * appUsers < dbUsers, "three program servers carry the database limit, two do not: " + 3 * appUsers + ", " + 2 * appUsers);
        // ---------- AR-03: copies nearby ----------
        double pairZone = down(new double[]{Z, M, M, M, V, M, V},
                s -> s[0] && (s[1] || s[2]) && ((s[3] && s[4]) || (s[5] && s[6])));
        near("pair in one zone down", pairZone, 1 - (1 - Math.pow(1 - M, 2)) * (1 - Math.pow(1 - M * V, 2)) * Z, 1e-13);
        need(Math.abs(pairZone * 8_760 - 2.6718) < 0.001, "one zone is down 2.67 hours a year, but " + pairZone * 8_760);
        need(pairZone * monthMinutes < 43.8 && pairZone * 525_600 > 52.56, "one zone passes 99.9 percent a month and fails 99.99 percent a year");
        long cached = mostUsers(dbCostCached(90)), writesOnly = mostUsers(KINDS[2][0] * KINDS[2][1]);
        need(dbCostCached(0) == db && mostUsers(dbCostCached(0)) == dbUsers, "with no cache the limit is the database's own");
        need(cached == 1_329_230 && fits(1_329_230, dbCostCached(90)) && !fits(1_329_231, dbCostCached(90)), "90 percent hits carry 1,329,230, but " + cached);
        need(writesOnly == 4_320_000 && fits(4_320_000, 160) && !fits(4_320_001, 160), "writes only carry exactly 4,320,000, but " + writesOnly);
        int enough = -1;
        for (int h = 0; h <= 100 && enough < 0; h++) if (fits(500_000, dbCostCached(h))) enough = h;
        need(enough == 67 && !fits(500_000, dbCostCached(66)), "the cache must hit 67 percent for 500,000 users, but " + enough);
        for (int h = 0; h <= 100; h++) need(mostUsers(dbCostCached(h)) <= writesOnly, "no hit ratio passes the writes-only cap (hit " + h + ")");
        need(mostUsers(dbCostCached(100)) == writesOnly, "a perfect cache reaches the cap and no more");
        notes.append(String.format("cache: none %d, 90%% hits %d, replicas for every read %d; smallest hit ratio for 500,000 users %d%%%n", dbUsers, cached, writesOnly, enough));

        // ---------- AR-04: zones ----------
        double[] zup = {Z, Z, Z, M, M, M, M, M, V, V};      // zone events 0..2, program machines 3..5, database machines 6..7, volumes 8..9
        double zones = down(zup, s -> (s[0] && s[3] || s[1] && s[4] || s[2] && s[5]) && (s[0] && s[6] && s[8] || s[1] && s[7] && s[9]));
        double pa = 1 - Z * M, pd = 1 - Z * M * V;
        double product = 1 - (1 - pa * pa * pa) * (1 - pd * pd);
        near("zones, listed against products", zones, product, 1e-9);
        need(Math.abs(zones * 525_600 - 2.78) < 0.01, "the zone design is down 2.78 minutes a year, but " + zones * 525_600);
        need(zones * 525_600 < 52.56, "the zone design meets 99.99 percent a year (52.56 minutes)");
        double sameZone = down(new double[]{Z, Z, Z, M, M, M, M, M, V, V},
                s -> (s[0] && s[3] || s[1] && s[4] || s[2] && s[5]) && (s[0] && (s[6] && s[8] || s[7] && s[9])));
        need(sameZone > 50 * zones, "both database nodes in one zone are over 50 times worse: " + sameZone + " against " + zones);
        long rowsUsers = mostForYear(ROWS_PER_DAY, 1);
        need(rowsUsers == 1_685_985 && fillDay(1_685_986, ROWS_PER_DAY, 1) == 365, "rows fill one primary at 1,685,985, but " + rowsUsers);
        need(rowsUsers < writesOnly && rowsUsers > 500_000, "the data limit comes before the writes-only processor cap");
        notes.append(String.format("zones: down %.4g (product %.4g, differ %.2g), %.2f minutes a year; both database nodes in one zone %.3g; rows disk %d%n",
                zones, product, Math.abs(zones - product), zones * 525_600, sameZone, rowsUsers));

        // ---------- AR-05: shards ----------
        for (int s = 1; s <= 16; s++) near("slow with " + s + " shards", slow(s, 0.01), 1 - Math.pow(0.99, s), 1e-12);
        near("two shards", slow(2, 0.01), 0.0199, 1e-12);
        near("three shards", slow(3, 0.01), 0.029701, 1e-12);
        near("eight stores", slow(8, 0.01), 0.0772553, 1e-7);
        near("sixteen", slow(16, 0.01), 0.1485422, 1e-7);
        int most = 0;
        for (int s = 1; s <= 16; s++) if (slow(s, 0.01) <= 0.02) most = s;
        need(most == 2, "at most 2 shards keep slow loads to 2 percent, but " + most);
        long twoShards = mostForYear(ROWS_PER_DAY, 2);
        need(twoShards == 3_371_970 && twoShards == 2 * rowsUsers, "two shards hold 3,371,970 users, but " + twoShards);

        // ---------- AR-06: feeds filled on write ----------
        long push = 200 * 10 + 4 * 40 + 96 * 10 * 10 / 100;
        need(push == 2_256, "feeds filled on write cost 225.6 ms a user-day, but " + push / 10.0);
        long perShard = mostUsers(push);
        need(perShard == 306_382 && !fits(306_383, push), "one shard carries 306,382, but " + perShard);
        int shards = smallest(10_000_000, perShard), servers = smallest(10_000_000, appUsers);
        need(shards == 33 && servers == 145, "ten million users need 33 shards and 145 program servers, but " + shards + " and " + servers);
        int machines = servers + 2 * shards;
        need(machines == 211 && Math.abs(1000.0 / machines - 4.74) < 0.01, "211 machines fail every 4.74 days, but " + machines + ", " + 1000.0 / machines);
        need(perShard > diskUsers && perShard < rowsUsers && perShard * 200L * 40 == 2_451_056_000L && perShard * 200L * 40 < 800_000_000_000L / 100,
                "the write side limits a shard before its disk does, and feeds of 200 entries at 40 bytes are 2.45 GB, under 1 percent of the disk");

        // ---------- AR-07: guarded calls; a retry storm replayed, the one retry listed ----------
        long loadsDay = 10_000_000L * 24 * PEAK;                          // feed loads a day at the busiest rate; a second is 1 / 86,400 of it
        double loadsSec = loadsDay / 86_400.0;
        need(loadsDay % 86_400 == 28_800 && Math.abs(loadsSec - 8_333.3333) < 0.0001, "8,333.3 feed loads a second at the peak, but " + loadsSec);
        need(storm(new int[]{3}, 0) == 3 && storm(new int[]{3, 3}, 0) == 9, "three tries in one layer send a failing store 3 calls, in two layers 9");
        long originals = 100_000;
        long sentFree = sentWithBudget(originals, 3, 1_000), sentBudget = sentWithBudget(originals, 3, 10);
        need(sentFree == 3 * originals, "with no limit on retries each original sends 3 calls, but " + sentFree + " for " + originals);
        need(sentBudget * 100 == 110 * originals, "a retry budget of 10 percent holds the calls to 1.1 for each original, but " + sentBudget + " for " + originals);
        need(Math.round(3 * loadsSec) == 25_000 && Math.round(9 * loadsSec) == 75_000 && Math.round(1.1 * loadsSec) == 9_167,
                "25,000, 75,000 and 9,167 calls a second at the worst moment");
        near("one retry: both tries slow", 0.01 * 0.01, 0.0001, 1e-15);
        near("one retry: a load of 8 calls left with a part missing", slow(8, 0.0001), 1 - Math.pow(0.9999, 8), 1e-12);
        need(Math.abs(slow(8, 0.0001) - 0.0008) < 0.00001, "left with a part missing 0.08 percent of the time, but " + slow(8, 0.0001));
        need(1 / slow(8, 0.01) > 12.9 && 1 / slow(8, 0.01) < 13.0, "nearly one load in thirteen is slow with 8 stores");
        notes.append(String.format("retry storm: %.1f loads a second; calls per original, one layer %d, two layers %d, with a 10%% budget %.2f%n",
                loadsSec, storm(new int[]{3}, 0), storm(new int[]{3, 3}, 0), (double) sentBudget / originals));

        // ---------- AR-08: agree; majorities and quorums by listing every pair of groups ----------
        need(Math.abs(1000.0 / 33 - 30.30) < 0.01, "33 shards, a primary failing once in 1,000 days each: one failover every 30.30 days");
        int[] voters = {2, 3, 4, 5, 6, 7}, survive = {0, 1, 1, 2, 2, 3};
        for (int i = 0; i < voters.length; i++) {
            int n = voters[i], maj = n / 2 + 1;
            need(allMeet(n, maj, maj), "two majorities of " + n + " voters always share a voter");
            need(!allMeet(n, maj - 1, maj - 1), "two groups one short of a majority of " + n + " voters can miss each other");
            need(n - maj == survive[i], n + " voters survive " + survive[i] + " failures, but " + (n - maj));
        }
        need(2 * 2 - 3 == 1 && 2 * 3 - 5 == 1 && 2 < 4 / 2 + 1, "2 + 2 - 3 = 1 and 3 + 3 - 5 = 1; four voters split 2 and 2 leave no majority on either side");
        need(allMeet(3, 2, 2) && !allMeet(3, 2, 1) && !allMeet(3, 1, 1), "a write to 2 and a read from 2 of 3 copies meet; 2 and 1, or 1 and 1, can miss");
        int oneFleet = servers + 3 * shards;
        need(oneFleet == 244, "145 program servers and 33 shards of 3 copies are 244 machines, but " + oneFleet);
        near("days between failures with 244 machines", 1000.0 / oneFleet, 4.10, 0.005);
        need(1000.0 / oneFleet < 1000.0 / machines, "more machines, so failures come sooner than the 4.74 days of 211");
        double yearSeconds = 365 * 86_400 / 10_000.0;                      // seconds a year that 99.99 percent allows
        near("seconds a year that 99.99 percent allows", yearSeconds, 3_153.6, 1e-9);
        near("a lease of 10 s as a share of it, percent", 100.0 * 10 / yearSeconds, 0.317, 0.001);

        // ---------- AR-09: cells; the machines counted, the blast counted, the burn replayed ----------
        need(100.0 / 10 == 10.0 && 100.0 / 1 == 100.0, "ten cells cap a bad release at 10 percent, one big pool at 100");
        int cellShards = smallest(1_000_000, perShard), cellServers = smallest(1_000_000, appUsers);
        need(cellShards == 4 && cellServers == 15, "a cell of 1,000,000 users needs 4 shards and 15 program servers, but " + cellShards + " and " + cellServers);
        int cellMachines = 3 * cellShards + cellServers, tenCells = 10 * cellMachines;
        need(cellMachines == 27 && tenCells == 270 && tenCells - oneFleet == 26, "27 machines a cell, 270 for ten, 26 more than one fleet, but " + cellMachines + ", " + tenCells + ", " + (tenCells - oneFleet));
        near("extra machines for cells, percent", 100.0 * (tenCells - oneFleet) / oneFleet, 10.7, 0.05);
        long everyone = 1_000_000, inBadCell = 0;
        for (long id = 0; id < everyone; id++) if (id % 10 == 0) inBadCell++;      // users sit in cells by id; the bad release is in cell 0
        need(inBadCell * 100 / everyone == 10, "a release in one cell of ten reaches 10 percent of the users, but " + inBadCell);
        double failShare = (double) inBadCell / everyone * 0.10;                   // that cell's requests fail 10 percent of the time
        near("share of all requests that fail, one cell of ten", failShare, 0.01, 1e-12);
        near("burn rate, one cell", failShare / 0.0001, 100, 1e-9);
        near("burn rate, all cells", 0.10 / 0.0001, 1_000, 1e-9);
        long budgetMs = 30L * 86_400 * 1000 / 10_000;                              // 30 days at 99.99 percent: 259,200 ms of full outage
        need(budgetMs == 259_200, "a 30-day budget is 259.2 s of full outage, but " + budgetMs + " ms");
        int oneCellSeconds = secondsToEmpty(budgetMs, 10), allCellSeconds = secondsToEmpty(budgetMs, 100);   // 1 and 10 percent failing use 10 and 100 ms a second
        near("hours to empty the budget, one cell", oneCellSeconds / 3_600.0, 7.2, 1e-9);
        near("minutes to empty the budget, all cells", allCellSeconds / 60.0, 43.2, 1e-9);
        double cellUp = 1 - product, routerUp = 0.99999, withRouter = cellUp * routerUp;      // DR-314 is the product formula; the listing agrees to 1e-9
        near("a cell behind the router, up", withRouter, 0.9999847152, 1e-10);
        near("a cell behind the router, minutes a year down", (1 - withRouter) * 525_600, 8.03, 0.01);
        need((1 - routerUp) * 525_600 > product * 525_600, "the router alone is down more than the cell, so it is the weakest part");
        notes.append(String.format("cells: %d machines a cell, %d for ten (%d more); bad release in one cell fails %.2f%% of requests, budget empty in %.1f h (all cells %.1f min); router behind: %.2f minutes a year%n",
                cellMachines, tenCells, tenCells - oneFleet, 100 * failShare, oneCellSeconds / 3_600.0, allCellSeconds / 60.0, (1 - withRouter) * 525_600));

        // ---------- AR-10: a second Region ----------
        need(2 * 8_000 / 200 == 80 && 4 * 2 * 8_000 / 200 == 320 && 320 > 200, "8,000 km: 80 ms there and back, 320 ms for four trips, over a 200 ms target");
        need(2 * 1_000 / 200 == 10 && 4 * (2 * 1_000 / 200) == 40 && 40 < 200, "a Region 1,000 km away: 10 ms a round trip, 40 ms for four, inside the target");
        need(3 * 10 + 60 == 90, "three checks 10 s apart and a lifetime of 60 s move users within 90 s");
        double writesSec = 10_000_000L * 4 * PEAK / 86_400.0;
        need(Math.abs(writesSec - 1_388.89) < 0.01 && Math.ceil(writesSec * 1) == 1_389, "a lag of 1 s puts up to 1,389 writes at risk, but " + writesSec);
        int fitsOne = 0;
        for (int load = 0; load <= 100; load++) if (2 * load <= 100) fitsOne = load;   // when one Region fails the other carries both loads
        need(fitsOne == 50 && 2 * 60 > 100, "two Regions survive the loss of one only at 50 percent or less each; at 60 the survivor faces 120");
        need(2 * tenCells == 540 && tenCells * 3 / 2 == 405, "both live is 2 x 270 = 540 machines, a warm standby 1.5 x 270 = 405");

        // ---------- AR-11: run it; money, quota and game day (every price and quota here is invented) ----------
        need(8_760 % 12 == 0 && 8_760 / 12 == 730, "a month is 730 hours");
        long machineMonth = 10 * 730;                                              // cents: 10 cents an hour
        need(machineMonth == 7_300, "a machine costs 73 dollars a month at 10 cents an hour");
        need(540 * machineMonth == 3_942_000 && 244 * machineMonth == 1_781_200, "540 machines cost 39,420 dollars a month, 244 cost 17,812");
        int dataMachines = 2 * 10 * 3 * cellShards, programMachines = 2 * 10 * cellServers;
        need(dataMachines == 240 && programMachines == 300 && dataMachines + programMachines == 540, "240 data machines and 300 program machines make 540");
        need(30 * dataMachines * machineMonth / 100 == 525_600, "30 percent off the 240 data machines saves 5,256 dollars a month");
        need(300.0 / 270 > 1.11 && 300.0 / 270 < 1.12, "a quota of 300 against 270 is headroom 1.11");
        int monthPassed = 0;
        double demand = 270;
        while (demand <= 300) { demand *= 1.05; monthPassed++; }
        need(monthPassed == 3 && 270 * Math.pow(1.05, 2) < 300 && 270 * Math.pow(1.05, 3) > 300, "the quota is passed in month 3 (297.7 after two, 312.6 after three)");
        near("months until the quota, continuous", Math.log(300.0 / 270) / Math.log(1.05), 2.159, 0.001);
        double yearBudget = 525_600 / 10_000.0;                                    // minutes a year that 99.99 percent allows
        near("a 99.99 percent year's budget, minutes", yearBudget, 52.56, 1e-9);
        near("a recovery of 30 minutes as a share of it, percent", 100.0 * 30 / yearBudget, 57.08, 0.01);
        need(5 + 10 + 25 + 7 == 47 && 47 - 30 == 17, "the measured steps add to 47 minutes, 17 over the plan");
        near("the measured recovery as a share of it, percent", 100.0 * 47 / yearBudget, 89.42, 0.01);
        notes.append(String.format("run it: a machine %d dollars a month; 540 machines %d dollars, 244 machines %d; lever %d dollars; quota passed in month %d (%.2f months); recovery %.1f%% then %.1f%% of the year's budget%n",
                machineMonth / 100, 540 * machineMonth / 100, 244 * machineMonth / 100, 30 * dataMachines * machineMonth / 10_000, monthPassed,
                Math.log(300.0 / 270) / Math.log(1.05), 100.0 * 30 / yearBudget, 100.0 * 47 / yearBudget));

        // ---------- V4: the sums the pages first proposed (DR-328 to DR-340), each by a second route ----------
        // DR-328: a dead server of three still gets its share; replay 30 s of the busiest rate, handing each call to the next server in turn
        long callsDay = 183_829L * 100 * PEAK, carryCalls = 0, callNo = 0, sentDead = 0;
        for (int sec = 0; sec < 30; sec++) {
            carryCalls += callsDay;
            long callsNow = carryCalls / 86_400;
            carryCalls %= 86_400;
            for (long c = 0; c < callsNow; c++) { if (callNo % 3 == 0) sentDead++; callNo++; }
        }
        need(sentDead == 6_383 && Math.abs(callsDay * 30.0 / 86_400 / 3 - 6_382.95) < 0.01, "a dead server of three gets 6,383 calls in 30 s, but " + sentDead);
        // DR-329 and DR-330: the pairs and the three of four, every state listed
        double bothPairs = down(new double[]{M, M, M, V, M, V}, s -> (s[0] || s[1]) && ((s[2] && s[3]) || (s[4] && s[5])));
        near("both pairs, no zone event", bothPairs, 1 - (1 - Math.pow(1 - M, 2)) * (1 - Math.pow(1 - M * V, 2)), 1e-13);
        near("both pairs, minutes a month", bothPairs * monthMinutes, 0.2188, 0.0001);
        double threeOfFour = down(new double[]{M, M, M, M}, s -> upCount(s) >= 3);
        near("three of four, closed form", threeOfFour, 1 - (Math.pow(M, 4) + 4 * (1 - M) * Math.pow(M, 3)), 1e-13);
        near("fewer than three of four program servers, minutes a month", threeOfFour * monthMinutes, 0.2624, 0.0001);
        // DR-332 and DR-333: servers over zones, every placement listed
        int carryServers = smallest(1_685_985, appUsers);
        need(carryServers == 25 && 24 * appUsers < 1_685_985 && 25 * appUsers >= 1_685_985, "25 program servers carry 1,685,985 users, but " + carryServers);
        int over3 = fewestOverZones(carryServers, 3), over4 = fewestOverZones(carryServers, 4), over2 = fewestOverZones(carryServers, 2);
        need(over3 == 38 && bestLeft(37, 3) == 24 && bestLeft(38, 3) == 25, "over 3 zones 38 servers (37 leave 24), but " + over3);
        need(over4 == 34 && bestLeft(33, 4) == 24 && bestLeft(34, 4) == 25, "over 4 zones 34 servers (33 leave 24), but " + over4);
        need(over2 == 50 && bestLeft(49, 2) == 24 && bestLeft(50, 2) == 25, "over 2 zones 50 servers (49 leave 24), but " + over2);
        need(over3 - carryServers == 13 && 100 * (over3 - carryServers) / carryServers == 52, "38 is 13 more than 25, 52 percent extra");
        // DR-334 and DR-335: what the zone design leaves of the 99.99 percent year, and the failovers that fit in it
        double leftMinutes = yearBudgetMinutes() - zones * 525_600;
        near("minutes of the 99.99 percent year the zone design leaves", leftMinutes, 49.78, 0.005);
        int failovers = 0;
        double spentMinutes = 0;
        while (spentMinutes + 2.0 <= leftMinutes) { spentMinutes += 2.0; failovers++; }
        need(failovers == 24 && spentMinutes == 48.0 && spentMinutes + 2.0 > leftMinutes, "24 failovers of 120 s fit and a 25th does not, but " + failovers);
        // DR-336: two shards each asked by every feed load
        double loadsSecShards = twoShards * 24.0 * PEAK / 86_400;
        near("feed loads a second at the limit of two shards", loadsSecShards, 2_809.975, 0.0005);
        near("calls a second when each feed load asks both shards", 2 * loadsSecShards, 5_619.95, 0.001);
        // DR-337: keys that move when 2 shards become 3 by hash mod n, every residue listed (6000 hashes)
        int stayKeys = 0;
        for (int h = 0; h < 6_000; h++) if (h % 2 == h % 3) stayKeys++;
        need(stayKeys == 2_000 && 3 * (6_000 - stayKeys) == 2 * 6_000, "a third of the keys stay and two thirds move when 2 shards become 3 by hash mod n, but " + stayKeys + " stay");
        // DR-340: the famous author
        need(1_000_000 / 200 == 5_000, "1,000,000 followers are 5,000 times the work of 200");

        // ---------- V4: what if, one input changed at a time (DR-364 to DR-372), each limit found again by a second route ----------
        String baseOrder = order(diskUsers, dbUsers, rowsUsers, twoShards, 500_000);
        // DR-364 and DR-365: the photo
        long perDayHalfPhoto = 3 * UNITS_PER_MB / 10 + ROWS_PER_DAY;               // a photo of 1 MB on 3 posts in 10
        long perDayRarePhoto = 2 * UNITS_PER_MB / 10 + ROWS_PER_DAY;               // a photo of 2 MB on 1 post in 10
        need(perDayHalfPhoto == 3_013 && perDayRarePhoto == 2_013, "3,013 and 2,013 units a user-day");
        long halfPhoto = mostForYearUnits(perDayHalfPhoto, DISK), rarePhoto = mostForYearUnits(perDayRarePhoto, DISK);
        need(halfPhoto == 7_274 && fillDayUnits(7_275, perDayHalfPhoto, DISK) > 0 && fillDayUnits(7_274, perDayHalfPhoto, DISK) == 0, "a photo of 1 MB: the disk lasts the year for 7,274 users, but " + halfPhoto);
        need(rarePhoto == 10_888 && fillDayUnits(10_889, perDayRarePhoto, DISK) > 0 && fillDayUnits(10_888, perDayRarePhoto, DISK) == 0, "photos on 1 post in 10: the disk lasts the year for 10,888 users, but " + rarePhoto);
        need(diskUsers < halfPhoto && halfPhoto < rarePhoto && halfPhoto < 10_000 && rarePhoto > 10_000, "3,645 < 7,274 < 10,000 < 10,888");
        need(order(halfPhoto, dbUsers, rowsUsers, twoShards, 500_000).equals(baseOrder), "with photos of 1 MB the order of the limits holds");
        need(order(rarePhoto, dbUsers, rowsUsers, twoShards, 500_000).equals("AR-01 AR-00 AR-02 AR-03 AR-04 AR-05"), "with photos on 1 post in 10 the target comes before the disk");
        // DR-366: a 2 TB disk
        long twoTB = 2_000_000 * UNITS_PER_MB;
        long rows2TB = mostForYearUnits(ROWS_PER_DAY, twoTB), shards2TB = mostForYearUnits(ROWS_PER_DAY, 2 * twoTB);
        need(rows2TB == 4_214_963 && fillDayUnits(4_214_964, ROWS_PER_DAY, twoTB) > 0, "rows fill a 2 TB primary at 4,214,963, but " + rows2TB);
        need(shards2TB == 8_429_926 && shards2TB == 2 * rows2TB && rows2TB > rowsUsers, "two 2 TB shards hold 8,429,926, but " + shards2TB);
        need(order(diskUsers, dbUsers, rows2TB, shards2TB, 500_000).equals(baseOrder), "with 2 TB disks the order of the limits holds");
        // DR-367: a cache that hits 80 percent
        long cache80 = mostUsers(dbCostCached(80));
        need(dbCostCached(80) == 880 && cache80 == 785_454 && fits(785_454, 880) && !fits(785_455, 880), "80 percent hits carry 785,454, but " + cache80);
        need(cache80 < cached && cache80 > 500_000, "1,329,230 > 785,454 > 500,000");
        // DR-368: a target of 99.95 percent
        double allowed9995 = 0.0005 * 525_600, pairMinutes = pairZone * 525_600;
        near("minutes a year that 99.95 percent allows", allowed9995, 262.8, 1e-9);
        near("minutes a year the one-zone pair design is down", pairMinutes, 160.305, 0.001);
        need(pairMinutes < allowed9995 && pairMinutes > yearBudgetMinutes() && Math.abs(allowed9995 - pairMinutes - 102.4949) < 0.001,
                "the pair in one zone meets 99.95 percent with 102.49 minutes to spare and misses 99.99 percent");
        // DR-369: a peak of twice the average
        long peak2 = mostUsersAt(db, 2);
        need(mostUsersAt(db, PEAK) == dbUsers && peak2 == 275_744 && fitsAt(275_744, db, 2) && !fitsAt(275_745, db, 2), "a peak of twice the average carries 275,744, but " + peak2);
        need(peak2 > dbUsers && peak2 < 500_000 && order(diskUsers, peak2, rowsUsers, twoShards, 500_000).equals(baseOrder), "275,744 is under the 500,000 and the order holds");
        // DR-370: each user follows 400 accounts, so a feed load reads twice as much and costs 24 ms
        long db400 = 24 * 240 + 72 * 10 + 4 * 40;
        long followed400 = mostUsers(db400);
        need(db400 == 6_640 && followed400 == 104_096 && fits(104_096, db400) && !fits(104_097, db400), "400 followed accounts: the database carries 104,096, but " + followed400);
        need(followed400 < dbUsers && followed400 > 10_000 && order(diskUsers, followed400, rowsUsers, twoShards, 500_000).equals(baseOrder), "104,096 is under 183,829 and the order holds");
        // DR-371: each store call is slow 0.5 percent of the time
        int most5 = 0;
        for (int sh = 1; sh <= 16; sh++) if (slow(sh, 0.005) <= 0.02) most5 = sh;
        long shards5 = mostForYear(ROWS_PER_DAY, most5);
        need(most5 == 4 && slow(4, 0.005) < 0.02 && slow(5, 0.005) > 0.02, "four shards keep slow loads under 2 percent when calls are slow 0.5 percent of the time, but " + most5);
        need(shards5 == 6_743_940 && shards5 == 4 * rowsUsers && shards5 > twoShards, "four shards hold 6,743,940, but " + shards5);
        need(order(diskUsers, dbUsers, rowsUsers, shards5, 500_000).equals(baseOrder), "with four shards the order of the limits holds");
        // DR-372: a post is copied into 400 feeds
        long push400 = 400 * 10 + 3 * 40 + 96 * 10 * 10 / 100;
        long perShard400 = mostUsers(push400);
        int shards400 = smallest(10_000_000, perShard400);
        need(push400 == 4_216 && perShard400 == 163_946 && fits(163_946, push400) && !fits(163_947, push400), "400 followers: a shard carries 163,946, but " + perShard400);
        need(shards400 == 61 && 60 * perShard400 < 10_000_000 && perShard400 < perShard && perShard400 < rowsUsers, "ten million users need 61 shards, but " + shards400);
        notes.append(String.format("what if: photo 1 MB %d; photos on 1 post in 10 %d (order %s); 2 TB disk %d (two %d); cache 80%% %d; 99.95%% leaves %.2f of %.1f minutes; peak 2: %d; 400 followed: %d; slow 0.5%%: %d shards, %d users; 400 followers: %d a shard, %d shards%n",
                halfPhoto, rarePhoto, order(rarePhoto, dbUsers, rowsUsers, twoShards, 500_000), rows2TB, shards2TB, cache80, allowed9995 - pairMinutes, allowed9995, peak2, followed400, most5, shards5, perShard400, shards400));

        // ---------- the order follows from the numbers ----------
        String base = order(diskUsers, dbUsers, rowsUsers, twoShards, 500_000);
        String swapped = order(diskUsers, dbUsers, rowsUsers, twoShards, 150_000);
        need(base.equals("AR-00 AR-01 AR-02 AR-03 AR-04 AR-05"), "default order of the limits, but " + base);
        need(swapped.equals("AR-00 AR-01 AR-03 AR-02 AR-04 AR-05"), "with the 99.99 percent target at 150,000 the third and fourth swap, but " + swapped);
        notes.append("order of the limits: " + base + "; with the 99.99 percent target at 150,000: " + swapped + "\n");

        System.out.println("OK AR-00,AR-01,AR-02,AR-03,AR-04,AR-05,AR-06,AR-07,AR-08,AR-09,AR-10,AR-11 checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }

    /** The rungs in the order their limits arrive. The 99.9 percent target comes at 10,000 users, the 99.99 percent target at target9999. */
    static String order(long disk, long processor, long rows, long shards, long target9999) {
        long[] at = {disk, 10_000, processor, target9999, rows, shards};
        Integer[] idx = {0, 1, 2, 3, 4, 5};
        Arrays.sort(idx, Comparator.comparingLong(i -> at[i]));
        StringBuilder sb = new StringBuilder();
        for (int i : idx) sb.append(sb.length() > 0 ? " " : "").append(String.format("AR-%02d", i));
        return sb.toString();
    }
}
