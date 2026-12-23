// V1 · 2026-12-22 18:14 CST
import java.util.*;

/*
 * Referee for B-recovery-ladder: four ways to recover (backup and restore, pilot light, warm standby, both sites live), each dearer and faster than the one before; the choice of
 * the cheapest rung whose recovery fits the RTO and whose copy gap fits the RPO; the growth time of a small standby; how many outages a year each rung can absorb; and a recovery
 * tool that sits in the place that failed.
 * Model: each rung has a recovery time in seconds, a copy gap in seconds and a cost in hundredths of one site. The page gives the costs as invented ratios (1.05, 1.2, 1.5, 2.0) and
 * two sums: the restore of 5 TB (5,000,000 MB at 200 MB a second = 25,000 s, DR-147) and the growth of a standby from 2 to 20 hosts at 3 a minute (6 minutes, DR-096). Everything
 * else in the table is invented for the check and the page does not state it: rebuild before a restore 1,800 s; start and check the application of a pilot light 600 s; the
 * time to reroute (a cached address 60 s, noticing the failure 30 s); the copy gaps (a nightly copy 86,400 s; live replication 5, 5 and 1 s). The same table is in BkRecoveryObjectives.
 * Not run, and why: what a real rung costs or how long a real recovery takes (the page says to measure it, and B-game-day does).
 * Bounds worked out before the first run (the run only confirms them):
 *  a. Growth. From 2 hosts at 3 a minute the target of 20 is reached after ceil(18 / 3) = 6 minutes (DR-096); from none, after ceil(20 / 3) = 7 (21 hosts at minute 7, 18 at minute 6).
 *  b. The table. Recovery: rung 1 = 1,800 + 25,000 = 26,800 s; rung 2 = 600 + 7 x 60 = 1,020 s; rung 3 = 6 x 60 = 360 s; rung 4 = 60 + 30 = 90 s. The page's words fit the numbers:
 *     hours (at least 3,600 s) for rung 1, tens of minutes (600 to 3,599) for rung 2, minutes (60 to 599) for rung 3, seconds to minutes (1 to 599) for rung 4. Recovery falls strictly
 *     (26,800 > 1,020 > 360 > 90), cost rises strictly (105 < 120 < 150 < 200), and the copy gap never rises (86,400 >= 5 >= 5 >= 1).
 *  c. The choice. Over RTO 60, 90, 300, 360, 1,020, 1,800, 3,600, 26,800, 86,400 and RPO 0, 1, 5, 3,600, 86,400 (45 pairs), the cheapest feasible rung is the first feasible rung (cost rises
 *     with the rung), and once a rung is feasible every higher one is. By hand: RTO 90 and 300 select rung 4 for every RPO from 1 up; RTO 360 selects rung 4 at RPO 1 and rung 3 otherwise;
 *     RTO 1,020, 1,800 and 3,600 select rung 4 at RPO 1 and rung 2 otherwise; RTO 26,800 and 86,400 select rung 4 at RPO 1, rung 2 at RPO 5 and 3,600, rung 1 at RPO 86,400; RPO 0 and RTO
 *     60 select none. Counts: none 13, rung 1: 2, rung 2: 13, rung 3: 3, rung 4: 14 (13 + 2 + 13 + 3 + 14 = 45). A target of 30 minutes (1,800 s) rules out rung 1 for every RPO.
 *  d. Honest time. A warm standby that is counted as ready (growth time left out, recovery 0) would be chosen at RTO 300 and RPO 86,400; the true choice there is rung 4, because 360 > 300.
 *  e. Outages a year. At 99.95 percent (15,768 s) the rungs absorb 0, 15, 43 and 175 outages (15 x 1,020 = 15,300 fit, 16 x 1,020 = 16,320 do not; 43 x 360 = 15,480 fit, 44 x 360 = 15,840
 *     do not; 175 x 90 = 15,750 fit, 176 x 90 = 15,840 do not); at 99.9 percent (31,536 s) they absorb 1, 30, 87 and 350 (one restore of 26,800 fits, two make 53,600 and do not).
 *  f. A tool in the failed place. Three places, a failure of one of them. With one copy of the tool: 3 x 3 = 9 cases, 6 recover and 3 cannot start (the tool sits where the failure is).
 *     With two copies in different places: 3 pairs x 3 = 9 cases, all 9 recover; with three copies: 3 cases, all recover.
 */
public class BkRecoveryLadder {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-recovery-ladder " + why);
            System.exit(1);
        }
    }

    static int ceilDiv(int a, int b) { return (a + b - 1) / b; }

    /** Minutes for a fleet that starts at `start` hosts and adds `perMin` hosts every minute to reach `target`. */
    static int minutesToGrow(int start, int target, int perMin) {
        int hosts = start, minutes = 0;
        while (hosts < target) { hosts += perMin; minutes++; }
        return minutes;
    }

    static boolean feasible(long[] rec, long[] gap, int rung, long rto, long rpo) { return rec[rung] <= rto && gap[rung] <= rpo; }

    /** The cheapest rung (1 to 4) that is feasible, found over all rungs; 0 when none is. */
    static int cheapest(long[] rec, long[] gap, long[] cost, long rto, long rpo) {
        int best = 0;
        for (int i = 0; i < rec.length; i++) {
            if (feasible(rec, gap, i, rto, rpo) && (best == 0 || cost[i] < cost[best - 1])) best = i + 1;
        }
        return best;
    }

    /** The first feasible rung scanning from rung 1; 0 when none is. */
    static int firstFeasible(long[] rec, long[] gap, long rto, long rpo) {
        for (int i = 0; i < rec.length; i++) if (feasible(rec, gap, i, rto, rpo)) return i + 1;
        return 0;
    }

    static long fit(long allowance, long x) {
        long n = 0;
        while ((n + 1) * x <= allowance) n++;
        return n;
    }

    public static void main(String[] args) {
        // a. growth
        need(minutesToGrow(2, 20, 3) == 6 && ceilDiv(20 - 2, 3) == 6, "a standby growing from 2 to 20 hosts at 3 a minute should take 6 minutes (DR-096)");
        need(minutesToGrow(0, 20, 3) == 7 && ceilDiv(20, 3) == 7, "growing from no hosts should take 7 minutes");
        need(2 + 3 * 6 == 20 && 0 + 3 * 6 == 18 && 3 * 7 == 21, "the host counts at minutes 6 and 7 should be 20 (from 2), 18 and 21 (from none)");

        // b. the table
        long restore = 5_000_000L / 200;
        need(restore == 25_000, "the restore should take 25,000 s (DR-147)");
        long[] rec = {1_800 + restore, 600 + minutesToGrow(0, 20, 3) * 60L, minutesToGrow(2, 20, 3) * 60L, 60 + 30};
        long[] gap = {86_400, 5, 5, 1};
        long[] cost = {105, 120, 150, 200};
        need(Arrays.equals(rec, new long[]{26_800, 1_020, 360, 90}), "the recovery times should be 26,800, 1,020, 360 and 90 s, but " + Arrays.toString(rec));
        need(rec[0] >= 3_600 && rec[1] >= 600 && rec[1] < 3_600 && rec[2] >= 60 && rec[2] < 600 && rec[3] >= 1 && rec[3] < 600, "the page's words (hours, tens of minutes, minutes, seconds to minutes) should fit the four recovery times");
        for (int i = 1; i < 4; i++) {
            need(rec[i] < rec[i - 1], "recovery should fall from rung " + i + " to rung " + (i + 1));
            need(cost[i] > cost[i - 1], "cost should rise from rung " + i + " to rung " + (i + 1));
            need(gap[i] <= gap[i - 1], "the copy gap should not rise from rung " + i + " to rung " + (i + 1));
        }
        notes.append("table: recovery " + Arrays.toString(rec) + " s, gap " + Arrays.toString(gap) + " s, cost " + Arrays.toString(cost) + " hundredths of one site\n");

        // c. the choice
        long[] rtos = {60, 90, 300, 360, 1_020, 1_800, 3_600, 26_800, 86_400};
        long[] rpos = {0, 1, 5, 3_600, 86_400};
        int[] counts = new int[5];
        int cells = 0;
        for (long rto : rtos) for (long rpo : rpos) {
            cells++;
            int pick = cheapest(rec, gap, cost, rto, rpo);
            need(pick == firstFeasible(rec, gap, rto, rpo), "(" + rto + ", " + rpo + "): the cheapest feasible rung should be the first feasible one, but " + pick + " against " + firstFeasible(rec, gap, rto, rpo));
            for (int i = 0; i < 4; i++) {
                if (!feasible(rec, gap, i, rto, rpo)) continue;
                for (int j = i + 1; j < 4; j++) need(feasible(rec, gap, j, rto, rpo), "(" + rto + ", " + rpo + "): rung " + (j + 1) + " should be feasible once rung " + (i + 1) + " is");
            }
            counts[pick]++;
            if (rto == 1_800) need(pick != 1, "a target of 30 minutes should rule out rung 1");
        }
        need(cells == 45, "the grid should have 45 pairs");
        need(counts[0] == 13 && counts[1] == 2 && counts[2] == 13 && counts[3] == 3 && counts[4] == 14, "the choices should be none 13, rung 1: 2, rung 2: 13, rung 3: 3, rung 4: 14, but " + Arrays.toString(counts));
        long[][] byHand = {
            {86_400, 86_400, 1}, {26_800, 86_400, 1}, {86_400, 3_600, 2}, {3_600, 86_400, 2}, {1_800, 86_400, 2}, {1_020, 5, 2}, {360, 5, 3}, {360, 1, 4},
            {300, 86_400, 4}, {90, 1, 4}, {90, 0, 0}, {60, 86_400, 0}, {3_600, 1, 4}
        };
        for (long[] h : byHand) need(cheapest(rec, gap, cost, h[0], h[1]) == h[2], "the choice for (" + h[0] + ", " + h[1] + ") should be rung " + h[2] + ", but " + cheapest(rec, gap, cost, h[0], h[1]));
        notes.append("choice over 45 pairs: none " + counts[0] + ", rung 1: " + counts[1] + ", rung 2: " + counts[2] + ", rung 3: " + counts[3] + ", rung 4: " + counts[4] + "\n");

        // d. honest time
        long[] recNoGrowth = rec.clone();
        recNoGrowth[2] = 0;
        need(cheapest(rec, gap, cost, 300, 86_400) == 4, "with the growth time counted, a 5-minute target should select rung 4");
        need(cheapest(recNoGrowth, gap, cost, 300, 86_400) == 3, "with the growth time left out, a 5-minute target would wrongly select rung 3");

        // e. outages a year
        long a9995 = 31_536_000L * 5 / 10_000, a999 = 31_536_000L / 1_000;
        need(a9995 == 15_768 && a999 == 31_536, "the allowances should be 15,768 s and 31,536 s");
        long[] absorb9995 = {0, 15, 43, 175}, absorb999 = {1, 30, 87, 350};
        for (int i = 0; i < 4; i++) {
            need(fit(a9995, rec[i]) == absorb9995[i], "rung " + (i + 1) + " should absorb " + absorb9995[i] + " outages a year at 99.95 percent, but " + fit(a9995, rec[i]));
            need(fit(a999, rec[i]) == absorb999[i], "rung " + (i + 1) + " should absorb " + absorb999[i] + " outages a year at 99.9 percent, but " + fit(a999, rec[i]));
        }
        need(2 * rec[0] == 53_600 && 2 * rec[0] > a999, "two restores should make 53,600 s and break 99.9 percent");
        notes.append("outages a year at 99.95 percent: " + Arrays.toString(absorb9995) + "; at 99.9 percent: " + Arrays.toString(absorb999) + "\n");

        // f. a tool in the failed place
        int oneCopyRecovers = 0, oneCopyCases = 0, twoCopyRecovers = 0, twoCopyCases = 0, threeCopyRecovers = 0, threeCopyCases = 0;
        for (int mask = 1; mask < 8; mask++) {                      // which of the three places hold a copy of the tool
            int copies = Integer.bitCount(mask);
            for (int failed = 0; failed < 3; failed++) {
                boolean recovers = (mask & ~(1 << failed)) != 0;   // some copy survives outside the failed place
                if (copies == 1) { oneCopyCases++; if (recovers) oneCopyRecovers++; }
                if (copies == 2) { twoCopyCases++; if (recovers) twoCopyRecovers++; }
                if (copies == 3) { threeCopyCases++; if (recovers) threeCopyRecovers++; }
            }
        }
        need(oneCopyCases == 9 && oneCopyRecovers == 6, "with one copy of the tool 6 of 9 cases should recover, but " + oneCopyRecovers + " of " + oneCopyCases);
        need(twoCopyCases == 9 && twoCopyRecovers == 9, "with two copies all 9 cases should recover, but " + twoCopyRecovers + " of " + twoCopyCases);
        need(threeCopyCases == 3 && threeCopyRecovers == 3, "with three copies all 3 cases should recover");
        notes.append("tool placement: one copy recovers " + oneCopyRecovers + " of " + oneCopyCases + " cases, two copies " + twoCopyRecovers + " of " + twoCopyCases + "\n");

        System.out.println("OK B-recovery-ladder checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
