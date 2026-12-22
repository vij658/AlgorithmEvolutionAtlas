// V2 · 2026-12-22 09:42 CST
import java.util.*;

/**
 * Referee for chapter 2, the architecture ladder, rungs AR-00 to AR-10 (DESIGN-CH2.md). The model is the invented product Notes; every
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
 *  - Feeds filled on write. A post is 200 inserts at 1 ms, 3 reactions at 4 ms, and 10 percent of 96 reads miss at 1 ms:
 *    200 + 12 + 9.6 = 221.6 ms. 207,360,000 / 664.8 = 311,913.36, so 311,913 users a shard. 10,000,000 / 311,913 = 32.06: 33 shards.
 *    10,000,000 / 69,120 = 144.68: 145 program servers. With a standby for every shard: 145 + 66 = 211 machines; one failure in 1,000
 *    days each is 1,000 / 211 = 4.74 days between failures. 33 shards, one failover a year each: 365 / 33 = 11.06 days.
 *  - Cells and distance. One release to one of 10 cells reaches 100 / 10 = 10 percent. 8,000 km each way at 200 km a millisecond: 80 ms
 *    there and back, 320 ms for 4 trips one after the other.
 *  - Order. The limits, in users: disk 3,645; target 99.9 percent from 10,000; database processor 183,829; target 99.99 percent from
 *    500,000; rows disk 1,685,985; tail and two shards 3,371,970. If the 99.99 percent target comes at 150,000 instead, it lands before
 *    the processor limit (150,000 < 183,829), so the third and fourth swap: the ladder follows the numbers.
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
        long push = 200 * 10 + 3 * 40 + 96 * 10 * 10 / 100;
        need(push == 2_216, "feeds filled on write cost 221.6 ms a user-day, but " + push / 10.0);
        long perShard = mostUsers(push);
        need(perShard == 311_913 && !fits(311_914, push), "one shard carries 311,913, but " + perShard);
        int shards = smallest(10_000_000, perShard), servers = smallest(10_000_000, appUsers);
        need(shards == 33 && servers == 145, "ten million users need 33 shards and 145 program servers, but " + shards + " and " + servers);
        int machines = servers + 2 * shards;
        need(machines == 211 && Math.abs(1000.0 / machines - 4.74) < 0.01, "211 machines fail every 4.74 days, but " + machines + ", " + 1000.0 / machines);
        need(perShard > diskUsers && perShard < rowsUsers, "the write side limits a shard before its disk does");

        // ---------- AR-07 to AR-10 ----------
        need(Math.abs(365.0 / 33 - 11.06) < 0.01, "33 shards, one failover a year each: one every 11.06 days");
        need(100.0 / 10 == 10.0 && 100.0 / 1 == 100.0, "ten cells cap a bad release at 10 percent, one big pool at 100");
        need(2 * 8_000 / 200 == 80 && 4 * 2 * 8_000 / 200 == 320 && 320 > 200, "8,000 km: 80 ms there and back, 320 ms for four trips, over a 200 ms target");

        // ---------- the order follows from the numbers ----------
        String base = order(diskUsers, dbUsers, rowsUsers, twoShards, 500_000);
        String swapped = order(diskUsers, dbUsers, rowsUsers, twoShards, 150_000);
        need(base.equals("AR-00 AR-01 AR-02 AR-03 AR-04 AR-05"), "default order of the limits, but " + base);
        need(swapped.equals("AR-00 AR-01 AR-03 AR-02 AR-04 AR-05"), "with the 99.99 percent target at 150,000 the third and fourth swap, but " + swapped);
        notes.append("order of the limits: " + base + "; with the 99.99 percent target at 150,000: " + swapped + "\n");

        System.out.println("OK AR-00,AR-01,AR-02,AR-03,AR-04,AR-05,AR-06,AR-07,AR-08,AR-09,AR-10 checks=" + checks);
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
