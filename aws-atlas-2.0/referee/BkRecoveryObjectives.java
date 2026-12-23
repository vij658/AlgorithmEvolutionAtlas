// V1 · 2026-12-22 18:12 CST
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/*
 * Referee for B-recovery-objectives: the downtime a year that an availability target allows, how many outages of a given length fit in it, the recovery time (RTO) and recovery
 * point (RPO) against a restore and against a copy interval, a recovery that is a chain of steps, and the way a tighter pair selects a dearer rung of the ladder.
 * Model: time in whole seconds; a year has 365 x 24 x 3,600 = 31,536,000 s (525,600 minutes); availabilities are exact decimals (BigDecimal). The copy model is the one of
 * BkBackupRestore: a copy is taken at the end of every G-th second, the loss strikes at the end of second T of the cycle (T = 0 to G - 1, every one equally likely) and the
 * gap, the writes since the last copy, is T + 1 seconds. The restore (5,000,000 MB at 200 MB a second = 25,000 s) is DR-147; the other recovery steps and the rung table are
 * invented for the check, in the same table as BkRecoveryLadder, and the page does not state them.
 * Not run, and why: whether a real business can name its numbers (that is the page's story), and the price of a real rung.
 * Bounds worked out before the first run (the run only confirms them):
 *  a. Allowance. A = 0.99, 0.995, 0.999, 0.9995, 0.9999, 0.99999 allow 315,360, 157,680, 31,536, 15,768, 3,153.6 and 315.36 s, which is 5,256, 2,628, 525.6, 262.8 (DR-009),
 *     52.56 and 5.256 minutes, each equal to the page's (1 - A) x 525,600. The page's 52.6 is 52.56 rounded to one decimal. 99.9 allows exactly twice what 99.95 does and
 *     ten times what 99.99 does.
 *  b. Outages that fit. The greatest n with n x x <= allowance: 30-minute recoveries (1,800 s) at 99.95 percent (15,768 s): 8 (14,400 fit, 16,200 do not); 1-hour recoveries
 *     (3,600 s): 4 (14,400 fit, 18,000 do not); the 25,000 s restore: 1 at 99.9 percent (31,536 s), 0 at 99.95 percent (15,768) and 0 at 99.99 percent (3,153.6); 90 s recoveries
 *     at 99.99 percent: 35 (3,150 fit, 3,240 do not).
 *  c. The restore against an RTO. 5,000,000 / 200 = 25,000 s = 6.944 hours, which the page writes 6.9; against an RTO of 3,600 s it is 6.94 times longer (6 x 3,600 = 21,600 <= 25,000
 *     < 25,200 = 7 x 3,600) and misses it by 21,400 s.
 *  d. The recovery point. With a copy every G seconds and a recovery point R (1 <= R <= G), the loss times that break it are those with T + 1 > R, that is G - R of the G: for
 *     G = 14,400 (a copy every four hours) and R = 3,600, 10,800 of 14,400 (exactly three quarters); for R = 14,400, 0; for R = 14,399, 1; a copy interval no longer than the recovery
 *     point never breaks it (G = 3,600, R = 3,600: 0; G = 3,601: 1). The worst gap is G, the best 1, the sum of gaps G(G + 1)/2 = 103,687,200 for G = 14,400 (mean 7,200.5). At 50 writes
 *     a second the worst loss is 50 x 14,400 = 720,000 (DR-095), four times the 180,000 that R = 3,600 allows. With replication lag L the gap is L for every loss time: 5 s at 50 a
 *     second loses 250 writes and meets R = 60 but not R = 4.
 *  e. A chain. Restore 25,000 s, start the application 600 s, warm the caches 1,200 s, move traffic 300 s: every one of the 24 orders totals 27,100 s (7.53 hours), 2,100 s more
 *     than the restore alone (2,100 x 10,000 / 27,100 = 774 hundredths of a percent, 7.7 percent); taking the longest step instead of the sum gives 25,000 and understates by exactly
 *     2,100. Four steps of 900 s each fit a per-part budget of 1,000 s, yet total 3,600 s against a whole-system RTO of 3,000 s.
 *  f. The pair. With the invented rung table (recovery 26,800, 1,020, 360 and 90 s; copy gap 86,400, 5, 5 and 1 s; cost 105, 120, 150, 200 hundredths of one site), the cheapest rung
 *     for (RTO, RPO) is: (86,400, 86,400) rung 1; (86,400, 3,600) rung 2; (1,800, 86,400) rung 2; (360, 5) rung 3; (360, 1) rung 4; (90, 1) rung 4; (90, 0) none; (60, 86,400) none.
 *     Over the grid RTO 60, 90, 360, 1,020, 1,800, 26,800, 86,400 and RPO 0, 1, 5, 3,600, 86,400, a pair that is smaller in both numbers never selects a cheaper rung: there are
 *     28 ordered RTO pairs (7 x 8 / 2) times 15 ordered RPO pairs (5 x 6 / 2) = 420 such pairs, the equal ones included. A target of 30 minutes (1,800 s) rules out rung 1 for every RPO.
 */
public class BkRecoveryObjectives {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-recovery-objectives " + why);
            System.exit(1);
        }
    }

    static BigDecimal bd(String s) { return new BigDecimal(s); }

    static final long YEAR_S = 365L * 24 * 3600;

    static BigDecimal allowanceSeconds(String availability) {
        return BigDecimal.ONE.subtract(bd(availability)).multiply(BigDecimal.valueOf(YEAR_S));
    }

    /** The greatest n with n x x <= allowance. */
    static long incidentsThatFit(BigDecimal allowance, long x) {
        long n = 0;
        while (BigDecimal.valueOf((n + 1) * x).compareTo(allowance) <= 0) n++;
        return n;
    }

    /** Loss times (second T of a cycle of g seconds, T = 0 to g - 1) at which the gap T + 1 is more than r; also returns the sum of gaps and the worst gap. */
    static long[] gaps(long g, long r) {
        long violating = 0, sum = 0, worst = 0, best = Long.MAX_VALUE;
        for (long t = 0; t < g; t++) {
            long gap = t + 1;
            if (gap > r) violating++;
            sum += gap;
            worst = Math.max(worst, gap);
            best = Math.min(best, gap);
        }
        return new long[]{violating, sum, worst, best};
    }

    // The invented rung table, the same as in BkRecoveryLadder: recovery seconds, copy gap seconds, cost in hundredths of one site.
    static final long[] REC = {26_800, 1_020, 360, 90};
    static final long[] GAP = {86_400, 5, 5, 1};
    static final long[] COST = {105, 120, 150, 200};

    /** The cheapest rung (1 to 4) that recovers within rto and loses at most rpo, or 0 when none does. */
    static int cheapest(long rto, long rpo) {
        int best = 0;
        for (int i = 0; i < 4; i++) {
            if (REC[i] <= rto && GAP[i] <= rpo && (best == 0 || COST[i] < COST[best - 1])) best = i + 1;
        }
        return best;
    }

    static void permute(long[] steps, int k, List<Long> totals) {
        if (k == steps.length) {
            long sum = 0;
            for (long s : steps) sum += s;
            totals.add(sum);
            return;
        }
        for (int i = k; i < steps.length; i++) {
            long t = steps[k]; steps[k] = steps[i]; steps[i] = t;
            permute(steps, k + 1, totals);
            t = steps[k]; steps[k] = steps[i]; steps[i] = t;
        }
    }

    public static void main(String[] args) {
        // a. allowance
        need(YEAR_S == 31_536_000L && YEAR_S / 60 == 525_600L, "a year should be 31,536,000 s, 525,600 minutes");
        String[] avail = {"0.99", "0.995", "0.999", "0.9995", "0.9999", "0.99999"};
        String[] seconds = {"315360", "157680", "31536", "15768", "3153.6", "315.36"};
        String[] minutes = {"5256", "2628", "525.6", "262.8", "52.56", "5.256"};
        for (int i = 0; i < avail.length; i++) {
            BigDecimal s = allowanceSeconds(avail[i]);
            need(s.compareTo(bd(seconds[i])) == 0, avail[i] + " should allow " + seconds[i] + " s, but " + s);
            BigDecimal m = s.divide(BigDecimal.valueOf(60));
            need(m.compareTo(bd(minutes[i])) == 0, avail[i] + " should allow " + minutes[i] + " minutes, but " + m);
            need(m.compareTo(BigDecimal.ONE.subtract(bd(avail[i])).multiply(bd("525600"))) == 0, avail[i] + ": the page's (1 - A) x 525,600 should give the same minutes");
        }
        need(allowanceSeconds("0.9999").divide(BigDecimal.valueOf(60)).setScale(1, RoundingMode.HALF_UP).compareTo(bd("52.6")) == 0, "52.56 should round to the page's 52.6");
        need(allowanceSeconds("0.999").compareTo(allowanceSeconds("0.9995").multiply(BigDecimal.valueOf(2))) == 0, "99.9 should allow exactly twice what 99.95 does");
        need(allowanceSeconds("0.999").compareTo(allowanceSeconds("0.9999").multiply(BigDecimal.valueOf(10))) == 0, "99.9 should allow exactly ten times what 99.99 does");
        notes.append("allowance a year: 99.9 percent " + allowanceSeconds("0.999").divide(BigDecimal.valueOf(60)) + " min, 99.95 " + allowanceSeconds("0.9995").divide(BigDecimal.valueOf(60)) + " min, 99.99 " + allowanceSeconds("0.9999").divide(BigDecimal.valueOf(60)) + " min\n");

        // b. outages that fit
        Object[][] fits = {{"0.9995", 1_800L, 8L}, {"0.9995", 3_600L, 4L}, {"0.999", 25_000L, 1L}, {"0.9995", 25_000L, 0L}, {"0.9999", 25_000L, 0L}, {"0.9999", 90L, 35L}};
        for (Object[] f : fits) {
            BigDecimal allowance = allowanceSeconds((String) f[0]);
            long x = (Long) f[1], n = incidentsThatFit(allowance, x), want = (Long) f[2];
            need(n == want, "at " + f[0] + " outages of " + x + " s: " + want + " should fit, but " + n);
            need(BigDecimal.valueOf(n * x).compareTo(allowance) <= 0 && BigDecimal.valueOf((n + 1) * x).compareTo(allowance) > 0, "n x x should be within the allowance and one more should not");
        }

        // c. the restore against an RTO
        long sizeMb = 5_000_000L, speed = 200L, restore = sizeMb / speed;
        need(sizeMb % speed == 0 && restore == 25_000L, "5,000,000 MB at 200 MB a second should take exactly 25,000 s (DR-147)");
        need(BigDecimal.valueOf(restore).divide(BigDecimal.valueOf(3_600), 10, RoundingMode.HALF_UP).setScale(1, RoundingMode.HALF_UP).compareTo(bd("6.9")) == 0, "25,000 s should be 6.9 hours");
        need(6 * 3_600 <= restore && restore < 7 * 3_600 && restore - 3_600 == 21_400, "25,000 s should be 6.9 times 3,600 and miss it by 21,400 s");
        need(restore > allowanceSeconds("0.9995").longValue() && restore < allowanceSeconds("0.999").longValue(), "one restore should break the 99.95 allowance but fit the 99.9 one");

        // d. the recovery point
        long[] four = gaps(14_400, 3_600);
        need(four[0] == 10_800 && 4 * four[0] == 3 * 14_400L, "a copy every 4 hours against R = 3,600 should break at 10,800 of 14,400 loss times, but " + four[0]);
        need(four[1] == 14_400L * 14_401L / 2 && four[1] == 103_687_200L && four[2] == 14_400 && four[3] == 1, "the sum of gaps should be 103,687,200, the worst 14,400 and the best 1");
        need(gaps(14_400, 14_400)[0] == 0 && gaps(14_400, 14_399)[0] == 1, "R = 14,400 should never break and R = 14,399 only at the worst second");
        need(gaps(3_600, 3_600)[0] == 0 && gaps(3_601, 3_600)[0] == 1, "a copy interval no longer than R should never break it, one second longer breaks once");
        long writesPerSecond = 50;
        need(writesPerSecond * four[2] == 720_000L && writesPerSecond * 3_600 == 180_000L && 720_000L == 4 * 180_000L, "the worst loss should be 720,000 writes, four times the 180,000 that R = 3,600 allows (DR-095)");
        long lag = 5, worstLagLoss = 0;
        boolean meets60 = true, meets4 = true;
        for (int t = 0; t < 14_400; t++) {
            long gap = lag;                                   // the copy trails the original by the lag at every loss time
            worstLagLoss = Math.max(worstLagLoss, writesPerSecond * gap);
            if (gap > 60) meets60 = false;
            if (gap > 4) meets4 = false;
        }
        need(worstLagLoss == 250 && meets60 && !meets4, "a lag of 5 s should lose 250 writes, meet R = 60 and miss R = 4");
        notes.append("recovery point: a copy every 4 hours against 1 hour breaks at " + four[0] + " of 14,400 loss times (worst loss " + writesPerSecond * four[2] + " writes at 50 a second)\n");

        // e. a chain
        long[] steps = {25_000, 600, 1_200, 300};
        List<Long> totals = new ArrayList<>();
        permute(steps.clone(), 0, totals);
        need(totals.size() == 24, "four steps should have 24 orders");
        for (long total : totals) need(total == 27_100, "every order should total 27,100 s, but " + total);
        long longest = 0;
        for (long s : steps) longest = Math.max(longest, s);
        need(longest == 25_000 && 27_100 - longest == 2_100 && 2_100L * 10_000 / 27_100 == 774, "the longest step alone should understate the chain by exactly 2,100 s");
        need(BigDecimal.valueOf(27_100).divide(BigDecimal.valueOf(3_600), 10, RoundingMode.HALF_UP).setScale(2, RoundingMode.HALF_UP).compareTo(bd("7.53")) == 0, "27,100 s should be 7.53 hours");
        long[] parts = {900, 900, 900, 900};
        long chain = 0;
        for (long p : parts) { need(p <= 1_000, "each part should fit its budget of 1,000 s"); chain += p; }
        need(chain == 3_600 && chain > 3_000, "four parts that each fit 1,000 s should total 3,600 s, over a whole-system RTO of 3,000 s");
        notes.append("chain: restore 25,000 + 600 + 1,200 + 300 = " + totals.get(0) + " s in all 24 orders; the longest step alone understates by " + (27_100 - longest) + " s\n");

        // f. the pair selects a rung
        need(cheapest(86_400, 86_400) == 1 && cheapest(86_400, 3_600) == 2 && cheapest(1_800, 86_400) == 2 && cheapest(360, 5) == 3, "the hand-derived choices (86,400 / 86,400, 86,400 / 3,600, 1,800 / 86,400, 360 / 5) should be rungs 1, 2, 2 and 3");
        need(cheapest(360, 1) == 4 && cheapest(90, 1) == 4 && cheapest(90, 0) == 0 && cheapest(60, 86_400) == 0, "360 / 1 and 90 / 1 should be rung 4, and 90 / 0 and 60 / 86,400 should have none");
        long[] rtos = {60, 90, 360, 1_020, 1_800, 26_800, 86_400};
        long[] rpos = {0, 1, 5, 3_600, 86_400};
        long pairs = 0;
        for (long r1 : rtos) for (long p1 : rpos) for (long r2 : rtos) for (long p2 : rpos) {
            if (r1 <= r2 && p1 <= p2) {
                pairs++;
                int a = cheapest(r1, p1), b = cheapest(r2, p2);
                long costA = a == 0 ? Long.MAX_VALUE : COST[a - 1], costB = b == 0 ? Long.MAX_VALUE : COST[b - 1];
                need(costA >= costB, "(" + r1 + ", " + p1 + ") is smaller than (" + r2 + ", " + p2 + ") in both numbers and should not select a cheaper rung");
            }
        }
        need(pairs == 420, "the grid should contain 420 pairs that are smaller in both numbers, but " + pairs);
        for (long p : rpos) need(cheapest(1_800, p) != 1, "a target of 30 minutes should rule out rung 1 at once");
        notes.append("pair: " + pairs + " ordered pairs of the grid never select a cheaper rung for smaller numbers\n");

        System.out.println("OK B-recovery-objectives checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
