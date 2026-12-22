// V1 · 2026-12-22 17:28 CST
import java.math.BigDecimal;
import java.util.*;

/**
 * Referee for B-slo-error-budget: the budget that an objective leaves, in time and in requests; how it is spent and when it is
 * empty; the longest chain of parts an objective can carry; and what goes wrong when the objective is measured at the wrong place.
 * Kept with Q05Q06Availability: the product rule for series parts and the sum over all up and down patterns. This class uses the
 * product only to find the longest chain that an objective can carry.
 * Model: a year is 365 days = 31,536,000 s, a month is 30 days = 2,592,000 s = 43,200 minutes. An objective is a whole number of
 * parts per million (99.95 percent = 999,500). The budget is kept in whole numbers: (1,000,000 - objective) x seconds is the failure
 * it allows in microseconds, and requests x (1,000,000 - objective) / 1,000,000 is the same in requests, with no rounding.
 * Traffic has a day shaped like a hill, in requests a minute: 500 from 00:00 to 06:00, 2,000 to 10:00, 4,000 to 18:00, 2,000 to
 * 22:00 and 500 to 24:00. A day holds 360 x 500 + 240 x 2,000 + 480 x 4,000 + 240 x 2,000 + 120 x 500 = 3,120,000 requests and a
 * 30-day month 93,600,000.
 * Bounds worked out before the first run (the run only confirms them):
 *  a. Calculator. 99.95 percent over a year allows 500 x 31,536,000 = 15,768,000,000 microseconds = 262.8 minutes, over 30 days
 *     500 x 2,592,000 = 1,296,000,000 = 21.6 minutes (DR-009); the double formula (1 - 0.9995) x 365 x 24 x 60 agrees to 1e-9. For
 *     the nines 90, 99, 99.9, 99.99, 99.999 and 99.9999 percent each budget is exactly ten times the next (a year allows 525.6,
 *     52.56 and 5.256 minutes at three, four and five nines). Over 10,000 objectives, 90.000 to 99.999 percent in steps of 0.001,
 *     the budget falls at every step and matches the double formula to 1e-6 minutes.
 *  b. The same objective in requests. 93,600,000 x 500 / 1,000,000 = 46,800 requests a month. At the flat traffic of 3,120,000 /
 *     1,440 requests a minute that is 46,800 x 1,440 / 3,120,000 = 21.6 minutes, the page's figure. But a total outage spends 500,
 *     2,000 or 4,000 requests a minute, so the budget lasts 46,800 / 4,000 = 11.7 minutes at the peak, 46,800 / 2,000 = 23.4 on the
 *     shoulders and 46,800 / 500 = 93.6 at night. Over the 1,440 minutes at which such an outage can start, the answer is never
 *     under 11.7 or over 93.6; it is exactly 11.7 for the 469 starts from 10:00 to 17:48 (minutes 600 to 1,068), 23.4 for the 434
 *     starts whose 24 minutes stay on one shoulder (360 to 576 and 1,080 to 1,296) and 93.6 for the 387 starts from 22:00 to 04:26
 *     (minutes 1,320 to 1,439 and 0 to 266).
 *  c. Two views of one budget, three total outages (day, start minute, minutes). Sequence S: day 2 at 02:00 for 20, day 8 at
 *     03:00 for 10, day 15 at 12:00 for 8. In requests they spend 20 x 500 = 10,000, 10 x 500 = 5,000 and 8 x 4,000 = 32,000 of
 *     46,800, leaving 36,800, 31,800 and -200; in time they spend 20, 10 and 8 of 21.6 minutes, leaving 1.6, -8.4 and -16.4. The
 *     time view is empty at the second outage (day 8), the request view at the third (day 15). Sequence T: day 4 at 11:00 for 8,
 *     day 10 at 15:00 for 4. Requests: 32,000 and 16,000, leaving 14,800 and -1,200; time: 8 and 4 minutes, leaving 13.6 and 9.6.
 *     The request view is empty at the second outage (day 10), the time view never.
 *  d. Calendar and rolling window. Two outages: day 2 at 02:00 for 20 minutes (minutes 3,000 to 3,019 of the run, 10,000
 *     requests) and day 29 at 12:00 for 8 minutes (minutes 42,480 to 42,487, 32,000 requests). Budget left at minute t counts the
 *     failed requests of the minutes from t - 43,199 to t in a rolling window, and from the start of the calendar month (a
 *     multiple of 43,200) to t in a calendar one. At t = 42,500 both leave 46,800 - 42,000 = 4,800. At t = 43,500 a fresh calendar
 *     month leaves 46,800 and the rolling window still 4,800. The rolling window gives the first outage back minute by minute:
 *     at t = 46,218 it still holds the last minute (500 requests), leaving 14,300; at 46,219 it leaves 14,800. The second outage
 *     is given back at t = 85,680 to 85,687: at 85,686 the window holds one minute of 4,000 and leaves 42,800, at 85,687 it leaves 46,800.
 *     A second way of computing the rolling figure (prefix sums) agrees with the direct sum at 2,000 seeded minutes.
 *  e. Chains. Parts of availability 99, 99.9, 99.99, 99.999 and 99.9999 percent in series, product kept exactly with BigDecimal,
 *     chain lengths 1 to 600. The longest chain whose product still meets 99.95 percent is 0, 0, 5, 50 and 500 (0.9999^5 =
 *     0.99950009999 meets it, 0.9999^6 = 0.99940015 does not; each extra nine in the parts allows ten times as many parts, and a part
 *     of 99.9 percent misses 99.95 on its own). For n = 1 to 10 and all five availabilities the chain's failure 1 - product is at
 *     most the sum of the parts' budgets (n b) and at least n b - C(n,2) b^2. Four million seeded requests through five parts of
 *     99.99 percent: failures p = 1 - 0.9999^5 = 0.000499900009999, mean 4,000,000 p = 1,999.6, sd 44.7, so within 6 sd = 268.2.
 *  f. Measured where it is easy. Thirty days at 2,000 requests a minute = 86,400,000 requests, budget 43,200. A defect fails every
 *     request whose number is a multiple of 100: 20 a minute, 864,000 in all, an availability of exactly 99 percent, 20 times the
 *     budget; a burn rate of 0.01 / 0.0005 = 20, so the budget is empty after 43,200 / 20 = 2,160 minutes (36 hours, day 1.5). A
 *     health probe once a second is down for 259 seconds in the 2,592,000: 99.990008 percent, which meets 99.99, and spends 259 /
 *     1,296 = 19.98 percent of the time budget: it shows more than 80 percent left all month, including at minute 2,160.
 * Left out: how an indicator is chosen, what an extra nine costs (a claim about money, not code), and the alarms that watch the
 * burn rate (BkAlarm).
 */
public class BkSloErrorBudget {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-slo-error-budget " + why);
            System.exit(1);
        }
    }

    static final long YEAR_S = 365L * 24 * 60 * 60, MONTH_S = 30L * 24 * 60 * 60, MONTH_MIN = 43_200, PPM = 1_000_000;

    /** Failure allowed, in microseconds: whole numbers, nothing rounded. */
    static long budgetMicros(long objectivePpm, long seconds) { return (PPM - objectivePpm) * seconds; }

    /** Failure allowed, in requests: must come out whole. */
    static long budgetRequests(long requests, long objectivePpm) {
        long top = requests * (PPM - objectivePpm);
        need(top % PPM == 0, requests + " requests at " + objectivePpm + " ppm should give a whole number of requests");
        return top / PPM;
    }

    /** Requests a minute for a minute of the day. */
    static int rate(int minuteOfDay) {
        if (minuteOfDay < 360) return 500;
        if (minuteOfDay < 600) return 2_000;
        if (minuteOfDay < 1_080) return 4_000;
        if (minuteOfDay < 1_320) return 2_000;
        return 500;
    }

    /** Requests lost in a total outage of the given length that starts at a minute of the day. */
    static long failedIn(int startMinute, int minutes) {
        long f = 0;
        for (int i = 0; i < minutes; i++) f += rate((startMinute + i) % 1_440);
        return f;
    }

    /** Tenths of a minute of total outage that a request budget lasts, from a starting minute of the day (rounded down). */
    static long outageTenths(int start, long budget) {
        long left = budget, tenths = 0;
        int m = start;
        while (true) {
            int r = rate(m % 1_440);
            if (left < r) return tenths + left * 10 / r;
            left -= r;
            tenths += 10;
            m++;
            if (left == 0) return tenths;
        }
    }

    /** Spends a list of total outages {day, start minute, minutes}; returns the 1-based number of the outage that first empties the request view and the time view (0 = never). */
    static int[] walk(String name, int[][] outages, long[] requestsLeftExpected, long[] timeLeftExpected, long budgetRequests, long budgetTenths) {
        long reqLeft = budgetRequests, timeLeft = budgetTenths;
        int reqFreeze = 0, timeFreeze = 0;
        for (int i = 0; i < outages.length; i++) {
            reqLeft -= failedIn(outages[i][1], outages[i][2]);
            timeLeft -= 10L * outages[i][2];
            need(reqLeft == requestsLeftExpected[i], name + " outage " + (i + 1) + ": requests left should be " + requestsLeftExpected[i] + ", but " + reqLeft);
            need(timeLeft == timeLeftExpected[i], name + " outage " + (i + 1) + ": tenths of a minute left should be " + timeLeftExpected[i] + ", but " + timeLeft);
            if (reqFreeze == 0 && reqLeft <= 0) reqFreeze = i + 1;
            if (timeFreeze == 0 && timeLeft <= 0) timeFreeze = i + 1;
        }
        return new int[] {reqFreeze, timeFreeze};
    }

    static long leftRollingDirect(long[] failed, int t, long budget) {
        long s = 0;
        for (int m = Math.max(0, t - (int) MONTH_MIN + 1); m <= t; m++) s += failed[m];
        return budget - s;
    }

    static long leftRollingPrefix(long[] prefix, int t, long budget) {
        return budget - (prefix[t + 1] - prefix[Math.max(0, t - (int) MONTH_MIN + 1)]);
    }

    static long leftCalendar(long[] failed, int t, long budget) {
        long s = 0;
        for (int m = (int) (t / MONTH_MIN * MONTH_MIN); m <= t; m++) s += failed[m];
        return budget - s;
    }

    public static void main(String[] args) {
        // a. the calculator in whole numbers
        long y = budgetMicros(999_500, YEAR_S), mo = budgetMicros(999_500, MONTH_S);
        need(YEAR_S == 525_600L * 60 && MONTH_S == MONTH_MIN * 60, "a year should be 525,600 minutes and a month 43,200");
        need(y == 15_768_000_000L && y % 6_000_000L == 0 && y / 6_000_000L == 2_628, "99.95 percent over a year should allow 262.8 minutes, but " + y + " microseconds");
        need(mo == 1_296_000_000L && mo % 6_000_000L == 0 && mo / 6_000_000L == 216, "99.95 percent over 30 days should allow 21.6 minutes, but " + mo + " microseconds");
        double a = 0.9995;
        need(Math.abs((1 - a) * 365 * 24 * 60 - 262.8) < 1e-9, "the drill's formula should give 262.8 minutes");
        long previous = Long.MAX_VALUE;
        int swept = 0;
        for (long ppm = 900_000; ppm <= 999_990; ppm += 10) {
            long b = budgetMicros(ppm, YEAR_S);
            need(Math.abs(b / 60e6 - (1 - ppm / 1e6) * 525_600) < 1e-6, "objective " + ppm + " ppm: the whole-number budget should match the formula");
            need(b < previous, "the budget should fall as the objective rises (at " + ppm + " ppm)");
            previous = b;
            swept++;
        }
        need(swept == 10_000, "10,000 objectives should have been swept, but " + swept);
        long[] nines = {900_000, 990_000, 999_000, 999_900, 999_990, 999_999};
        for (int i = 0; i + 1 < nines.length; i++)
            need(budgetMicros(nines[i], YEAR_S) == 10 * budgetMicros(nines[i + 1], YEAR_S), "each extra nine should cut the budget by exactly 10 (from " + nines[i] + " ppm)");
        need(budgetMicros(999_000, YEAR_S) == 31_536_000_000L && budgetMicros(999_900, YEAR_S) == 3_153_600_000L && budgetMicros(999_990, YEAR_S) == 315_360_000L,
             "three, four and five nines should allow 525.6, 52.56 and 5.256 minutes a year");
        notes.append("99.95 percent: year " + y / 60_000_000.0 + " min, 30 days " + mo / 60_000_000.0 + " min; each extra nine cuts the budget by exactly 10 (525.6, 52.56, 5.256 min a year at three, four, five nines)\n");

        // b. the same objective in requests, with a day shaped like a hill
        long daily = 0;
        for (int m = 0; m < 1_440; m++) daily += rate(m);
        long month = daily * 30;
        long budget = budgetRequests(month, 999_500);
        need(daily == 3_120_000L && month == 93_600_000L && budget == 46_800L, "a day should hold 3,120,000 requests, a month 93,600,000 and the budget 46,800, but " + daily + ", " + month + ", " + budget);
        need(budget * 1_440 * 10 == 216 * daily, "at flat traffic the request budget should be exactly 21.6 minutes");
        need(outageTenths(0, budget) == 936 && outageTenths(360, budget) == 234 && outageTenths(600, budget) == 117,
             "a total outage should spend the budget in 93.6, 23.4 and 11.7 minutes from 00:00, 06:00 and 10:00");
        long lo = Long.MAX_VALUE, hi = 0;
        int atLo = 0, atMid = 0, atHi = 0;
        for (int s = 0; s < 1_440; s++) {
            long t = outageTenths(s, budget);
            need(t >= 117 && t <= 936, "start " + s + ": the budget should last between 11.7 and 93.6 minutes, but " + t + " tenths");
            lo = Math.min(lo, t);
            hi = Math.max(hi, t);
            if (t == 117) atLo++;
            if (t == 234) atMid++;
            if (t == 936) atHi++;
        }
        need(lo == 117 && hi == 936, "the shortest and longest lasting should be 11.7 and 93.6 minutes, but " + lo + " and " + hi + " tenths");
        need(atLo == 469 && atMid == 434 && atHi == 387, "the numbers of starts at 11.7, 23.4 and 93.6 minutes should be 469, 434 and 387, but " + atLo + ", " + atMid + ", " + atHi);
        notes.append("30 days of a hill-shaped day: " + month + " requests, budget " + budget + " requests = 21.6 min at flat traffic; a total outage empties it in " + lo / 10.0 + " to " + hi / 10.0 + " min (starts at the peak " + atLo + ", shoulders " + atMid + ", night " + atHi + " of 1,440)\n");

        // c. two views of one budget
        int[][] seqS = {{2, 120, 20}, {8, 180, 10}, {15, 720, 8}};
        int[][] seqT = {{4, 660, 8}, {10, 900, 4}};
        int[] fs = walk("S", seqS, new long[] {36_800, 31_800, -200}, new long[] {16, -84, -164}, budget, 216);
        int[] ft = walk("T", seqT, new long[] {14_800, -1_200}, new long[] {136, 96}, budget, 216);
        need(fs[0] == 3 && fs[1] == 2, "sequence S: the request view should empty at the 3rd outage and the time view at the 2nd, but " + fs[0] + " and " + fs[1]);
        need(ft[0] == 2 && ft[1] == 0, "sequence T: the request view should empty at the 2nd outage and the time view never, but " + ft[0] + " and " + ft[1]);
        need(seqS[fs[1] - 1][0] == 8 && seqS[fs[0] - 1][0] == 15 && seqT[ft[0] - 1][0] == 10, "the days of emptying should be 8 and 15 in S and 10 in T");
        notes.append("same outages, two views: in S the time budget is empty on day " + seqS[fs[1] - 1][0] + " and the request budget on day " + seqS[fs[0] - 1][0] + "; in T the request budget is empty on day " + seqT[ft[0] - 1][0] + " with 9.6 of 21.6 minutes of time budget left\n");

        // d. calendar and rolling window
        int[][] two = {{2, 120, 20}, {29, 720, 8}};
        long[] failed = new long[3 * (int) MONTH_MIN + 10];
        for (int[] x : two) for (int i = 0; i < x[2]; i++) failed[x[0] * 1_440 + x[1] + i] = rate((x[1] + i) % 1_440);
        long[] prefix = new long[failed.length + 1];
        for (int i = 0; i < failed.length; i++) prefix[i + 1] = prefix[i] + failed[i];
        need(failed[3_000] == 500 && failed[3_019] == 500 && failed[3_020] == 0 && failed[42_480] == 4_000 && failed[42_487] == 4_000 && failed[42_488] == 0, "the two outages should sit at minutes 3,000 to 3,019 and 42,480 to 42,487");
        int[] at = {42_500, 43_500, 46_218, 46_219, 85_686, 85_687};
        long[] rollingExpected = {4_800, 4_800, 14_300, 14_800, 42_800, 46_800};
        long[] calendarExpected = {4_800, 46_800, 46_800, 46_800, 46_800, 46_800};
        for (int i = 0; i < at.length; i++) {
            need(leftRollingDirect(failed, at[i], budget) == rollingExpected[i], "minute " + at[i] + ": a rolling window should leave " + rollingExpected[i] + ", but " + leftRollingDirect(failed, at[i], budget));
            need(leftRollingPrefix(prefix, at[i], budget) == rollingExpected[i], "minute " + at[i] + ": the prefix sums should agree with " + rollingExpected[i]);
            need(leftCalendar(failed, at[i], budget) == calendarExpected[i], "minute " + at[i] + ": a calendar month should leave " + calendarExpected[i] + ", but " + leftCalendar(failed, at[i], budget));
        }
        SplittableRandom rnd = new SplittableRandom(20261222L);
        for (int i = 0; i < 2_000; i++) {
            int t = rnd.nextInt(failed.length);
            need(leftRollingDirect(failed, t, budget) == leftRollingPrefix(prefix, t, budget), "minute " + t + ": the two ways of computing a rolling window should agree");
        }
        notes.append("rolling and calendar window at minute 43,500 (a fresh month): calendar " + leftCalendar(failed, 43_500, budget) + " requests left, rolling " + leftRollingDirect(failed, 43_500, budget) + "; the rolling window gives an outage back minute by minute (14,300 then 14,800 at minutes 46,218 and 46,219)\n");

        // e. chains
        BigDecimal objective = new BigDecimal("0.9995");
        String[] parts = {"0.99", "0.999", "0.9999", "0.99999", "0.999999"};
        int[] expectedChain = {0, 0, 5, 50, 500};
        StringBuilder chainLine = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            BigDecimal av = new BigDecimal(parts[i]), b = BigDecimal.ONE.subtract(av), product = BigDecimal.ONE;
            int meets = 0, lastMeeting = 0;
            for (int n = 1; n <= 600; n++) {
                product = product.multiply(av);
                BigDecimal fail = BigDecimal.ONE.subtract(product);
                if (product.compareTo(objective) >= 0) {
                    meets++;
                    lastMeeting = n;
                }
                if (n <= 10) {
                    BigDecimal sum = b.multiply(BigDecimal.valueOf(n));
                    BigDecimal pairs = b.multiply(b).multiply(BigDecimal.valueOf((long) n * (n - 1) / 2));
                    need(fail.compareTo(sum) <= 0, "parts " + parts[i] + ", n = " + n + ": the chain's failure should not exceed the sum of the parts' budgets");
                    need(fail.compareTo(sum.subtract(pairs)) >= 0, "parts " + parts[i] + ", n = " + n + ": the chain's failure should be at least the sum minus the pairs");
                }
            }
            need(meets == lastMeeting, "parts " + parts[i] + ": the chains that meet the objective should be the short ones, 1 to " + meets + ", but the last is " + lastMeeting);
            need(meets == expectedChain[i], "parts " + parts[i] + ": the longest chain that meets 99.95 percent should be " + expectedChain[i] + ", but " + meets);
            chainLine.append(parts[i]).append(" -> ").append(meets).append("; ");
        }
        BigDecimal four = new BigDecimal("0.9999");
        need(four.pow(5).compareTo(objective) >= 0 && four.pow(6).compareTo(objective) < 0 && four.pow(5).toPlainString().startsWith("0.99950009999"), "0.9999^5 should meet 0.9995 and 0.9999^6 should not");
        double pf = BigDecimal.ONE.subtract(four.pow(5)).doubleValue();
        int requests = 4_000_000;
        long bad = 0;
        for (int r = 0; r < requests; r++) {
            boolean ok = true;
            for (int p = 0; p < 5; p++) if (rnd.nextInt(10_000) == 0) ok = false;
            if (!ok) bad++;
        }
        double mean = requests * pf, sd = Math.sqrt(requests * pf * (1 - pf));
        need(Math.abs(bad - mean) <= 6 * sd, "failures through five parts of 99.99 percent: " + bad + " should be within " + 6 * sd + " of " + mean);
        notes.append("longest chain that meets 99.95 percent, parts at 99, 99.9, 99.99, 99.999, 99.9999 percent: " + chainLine + "four million requests through five 99.99 parts: " + bad + " failed (mean " + String.format("%.1f", mean) + ", 6 sd " + String.format("%.1f", 6 * sd) + ")\n");

        // f. measured where it is easy
        int perMinute = 2_000;
        long total = MONTH_MIN * perMinute;
        long flatBudget = budgetRequests(total, 999_500);
        need(total == 86_400_000L && flatBudget == 43_200L, "thirty days at 2,000 a minute should be 86,400,000 requests with a budget of 43,200");
        long failedAll = 0, spent = 0, goneAt = -1;
        for (long minute = 0; minute < MONTH_MIN; minute++) {
            long here = 0;
            for (long id = minute * perMinute; id < (minute + 1) * perMinute; id++) if (id % 100 == 0) here++;
            need(here == 20, "every minute should lose 20 requests");
            failedAll += here;
            spent += here;
            if (goneAt < 0 && spent >= flatBudget) goneAt = minute + 1;
        }
        need(failedAll == 864_000L && failedAll * 100 == total, "one request in a hundred should fail: 864,000, an availability of exactly 99 percent");
        need(failedAll == 20 * flatBudget, "the failures should be 20 times the budget");
        need(goneAt == 2_160L && goneAt == MONTH_MIN / 20, "the budget should be empty after 2,160 minutes (36 hours), but " + goneAt);
        boolean[] up = new boolean[(int) MONTH_S];
        Arrays.fill(up, true);
        int downFrom = rnd.nextInt((int) MONTH_S - 259);
        for (int i = 0; i < 259; i++) up[downFrom + i] = false;
        long ups = 0, downByGone = 0;
        for (int s = 0; s < up.length; s++) {
            if (up[s]) ups++;
            else if (s < goneAt * 60) downByGone++;
        }
        need(ups == MONTH_S - 259, "the health probe should be up for 2,591,741 of 2,592,000 seconds");
        need(ups * 10_000 >= MONTH_S * 9_999L, "the health probe should meet 99.99 percent");
        long healthSpent = (MONTH_S - ups) * 1_000_000L;
        need(healthSpent * 10_000 / mo == 1_998, "the health view should have spent 19.98 percent of the time budget, but " + healthSpent * 10_000 / mo + " hundredths of a percent");
        need(downByGone * 1_000_000L < mo, "at minute 2,160 the health view should still have budget left");
        notes.append("a defect on 1 request in 100 (availability 99 percent, burn rate 20): the request budget is empty after " + goneAt + " minutes (" + goneAt / 60 + " hours); the health probe (99.99 percent up, " + 259 + " s down) has spent " + healthSpent * 10_000 / mo / 100.0 + " percent of its budget and shows green all month\n");

        System.out.println("OK B-slo-error-budget checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
