// V1 · 2026-12-22 17:00 CST
import java.math.BigInteger;
import java.util.*;

/**
 * Referee for B-capacity-planning: growth is exponential, a limit is fixed, so the day they meet can be computed; and the
 * moment to ask for a higher limit is a sum of the time a change takes and the gap between two looks at the numbers.
 * Model: a load that grows by a whole fraction a/b a month, stepped month by month in exact whole numbers (BigInteger), so
 * "the first month in which the load is at or over the limit" is decided without rounding, against the page's closed form
 * ln(limit / load) / ln(1 + g). Bounds worked out before the first run (the run only confirms them):
 *  a. The page's numbers: headroom 1,000 / 80 = 12.5; months to the limit ln(12.5) / ln(1.2) = 2.525729 / 0.182322 = 13.853
 *     (DR-163); stepped in whole months the first month at or over the limit is the next whole number, 14, because
 *     80 x 1.2^13 = 855.9 is under 1,000 and 80 x 1.2^14 = 1,027.1 is over it. Ten times today's load comes after
 *     ln(10) / ln(1.2) = 12.63 months, so it is reached in month 13.
 *  b. For any load, limit above it, and growth a/b, the first month found by stepping equals the ceiling of the closed
 *     form (the equal case, such as 100 growing 20 percent to 144 in exactly 2 months, included).
 *  c. A bisection on the continuous curve load x (1 + g)^t = limit agrees with the closed form to 1e-9.
 *  d. When to ask. A change takes D months. A person who looks at the numbers every month and asks in the first month in
 *     which the time left is shorter than D asks when t - m < D, that is in month m = floor(t - D) + 1, and the change
 *     arrives in month m + D, which is later than t: always late, by between 0 and 1 month (the gap between two looks). Asking
 *     in the first month in which the time left is at most D + 1 gives m < t - D, so the change arrives before the limit.
 *     So the rule must add the gap between looks: ask when the time left is no longer than D plus that gap.
 *  e. The plan at ten times today's load lists the limits it meets, in the order it meets them, which is the order of their
 *     headroom (limit / usage now), smallest first; a limit is met at ten times the load exactly when its headroom is at
 *     most 10. For the six invented limits of the plan below the headrooms are 2.22, 8.33, 12, 12.5, 13.33 and 15, so the
 *     months to meet them are 4.38, 11.63, 13.63, 13.85, 14.21 and 14.85, the first whole months 5, 12, 14, 14, 15 and 15,
 *     and only the first two are met by month 13 (the ten-times load is reached in month 13).
 *  f. A design that makes k calls to the limited service for every request meets the limit ln(k) / ln(1 + g) months
 *     earlier: for k = 10 and 20 percent growth 12.63 months, 800 calls a second in month 0 instead of 80, and the
 *     first month over 1,000 is 2 instead of 14.
 * Left out: the real quotas of any service (they are looked up, never guessed), and how long a change really takes.
 */
public class BkCapacityPlanning {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-capacity-planning " + why);
            System.exit(1);
        }
    }

    /** First whole month in which load x (1 + a/b)^m is at least limit, in exact whole numbers. */
    static int firstMonth(long load, long limit, long a, long b) {
        BigInteger up = BigInteger.valueOf(a + b), base = BigInteger.valueOf(b), lim = BigInteger.valueOf(limit);
        BigInteger num = BigInteger.valueOf(load), den = BigInteger.ONE;      // the load in month m is num / den
        for (int m = 0; m < 20_000; m++) {
            if (num.compareTo(lim.multiply(den)) >= 0) return m;
            num = num.multiply(up);
            den = den.multiply(base);
        }
        return -1;
    }

    static double months(double load, double limit, double g) { return Math.log(limit / load) / Math.log(1 + g); }

    static double bisect(double load, double limit, double g) {
        double lo = 0, hi = 5_000;
        for (int i = 0; i < 200; i++) {
            double mid = (lo + hi) / 2;
            if (load * Math.pow(1 + g, mid) >= limit) hi = mid; else lo = mid;
        }
        return hi;
    }

    public static void main(String[] args) {
        // a. the page's numbers
        double headroom = 1_000.0 / 80;
        double t = months(80, 1_000, 0.2);
        need(headroom == 12.5, "headroom should be 12.5");
        need(Math.abs(t - 13.85315422) < 1e-6, "months to the limit should be 13.853, but " + t);
        need(firstMonth(80, 1_000, 1, 5) == 14, "the first whole month over the limit should be 14");
        need(80 * Math.pow(1.2, 13) < 1_000 && 80 * Math.pow(1.2, 14) >= 1_000, "month 13 should be under the limit and month 14 over it");
        need(firstMonth(1, 10, 1, 5) == 13 && Math.abs(months(1, 10, 0.2) - 12.6287) < 1e-3, "ten times the load should come after 12.63 months, in month 13");
        notes.append("page: headroom " + headroom + ", months to the limit " + String.format("%.4f", t) + ", first whole month " + firstMonth(80, 1_000, 1, 5) + "\n");

        // b. every load, limit and growth: stepping agrees with the ceiling of the closed form
        need(firstMonth(100, 144, 1, 5) == 2, "100 growing 20 percent a month reaches 144 exactly in month 2");
        long[][] growths = {{1, 100}, {1, 20}, {1, 10}, {1, 5}, {1, 2}, {1, 1}, {3, 2}};
        Random rnd = new Random(20261222);
        int worstMonths = 0;
        for (int i = 0; i < 3_000; i++) {
            long load = 1 + rnd.nextInt(10_000);
            double ratio = 1.01 + rnd.nextDouble() * 998.99;
            long limit = (long) Math.ceil(load * ratio);
            long[] g = growths[rnd.nextInt(growths.length)];
            int stepped = firstMonth(load, limit, g[0], g[1]);
            double closed = months(load, limit, (double) g[0] / g[1]);
            need(stepped == (int) Math.ceil(closed - 1e-9), "load " + load + " limit " + limit + " growth " + g[0] + "/" + g[1] + ": stepped month " + stepped + " should be the ceiling of " + closed);
            worstMonths = Math.max(worstMonths, stepped);
        }
        notes.append("3,000 seeded scenarios: the stepped month is the ceiling of the closed form in all; the longest wait was " + worstMonths + " months\n");

        // c. bisection on the continuous curve
        for (double g : new double[] {0.01, 0.05, 0.1, 0.2, 0.5, 1.0}) {
            for (double ratio : new double[] {1.5, 2, 10, 12.5, 100, 1000}) {
                need(Math.abs(bisect(80, 80 * ratio, g) - months(80, 80 * ratio, g)) < 1e-9, "bisection should match the closed form for g=" + g + " ratio=" + ratio);
            }
        }

        // d. when to ask: a person who looks once a month
        int lateLiteral = 0, inTimeMargin = 0; double worstLate = 0;
        int[] lead = {1, 2, 3, 6, 12};
        for (int i = 0; i < 2_000; i++) {
            int d = lead[i % lead.length];
            double crossing = d + 2 + rnd.nextDouble() * 48;            // months until the limit, at least D + 2 so that there is time to act
            int literal = -1, margin = -1;
            for (int m = 0; literal < 0 || margin < 0; m++) {          // look at the numbers at the start of each month
                double left = crossing - m;
                if (literal < 0 && left < d) literal = m;                // ask when the time left is shorter than the time a change takes
                if (margin < 0 && left <= d + 1) margin = m;            // ask when it is no longer than that plus the month between two looks
            }
            double late = literal + d - crossing;
            need(late > 0 && late <= 1, "asking once the time left is shorter than " + d + " months should be late by up to a month, but by " + late);
            lateLiteral++;
            worstLate = Math.max(worstLate, late);
            need(margin + d <= crossing, "asking at the margin of " + d + " + 1 months should be in time");
            inTimeMargin++;
        }
        notes.append("2,000 seeded scenarios: asking when the time left is shorter than the change time was late in " + lateLiteral + " (by up to " + String.format("%.2f", worstLate) + " month); adding the month between looks was in time in " + inTimeMargin + "\n");

        // e. the plan at ten times today's load
        String[] names = {"calls a second", "resources in a Region", "concurrent executions", "connections", "snapshots", "rules in a group"};
        long[] limit = {1_000, 500, 3_000, 20_000, 1_000, 60};
        long[] usage = {80, 60, 200, 1_500, 450, 5};
        double[] expectHeadroom = {12.5, 500.0 / 60, 15, 20_000.0 / 1_500, 1_000.0 / 450, 12};
        Integer[] byStep = new Integer[names.length], byHeadroom = new Integer[names.length];
        int[] first = new int[names.length];
        for (int i = 0; i < names.length; i++) {
            byStep[i] = i; byHeadroom[i] = i;
            first[i] = firstMonth(usage[i], limit[i], 1, 5);
            need(Math.abs((double) limit[i] / usage[i] - expectHeadroom[i]) < 1e-12, names[i] + ": headroom");
        }
        Arrays.sort(byStep, (x, y) -> first[x] != first[y] ? Integer.compare(first[x], first[y]) : Double.compare((double) limit[x] / usage[x], (double) limit[y] / usage[y]));
        Arrays.sort(byHeadroom, (x, y) -> Double.compare((double) limit[x] / usage[x], (double) limit[y] / usage[y]));
        need(Arrays.equals(byStep, byHeadroom), "the order in which limits are met should be the order of their headroom");
        int month10 = firstMonth(1, 10, 1, 5);                          // the month in which the load is ten times today's
        List<String> met = new ArrayList<>();
        for (int i : byStep) {
            boolean metAt10 = 10 * usage[i] >= limit[i];
            boolean metByStepping = first[i] <= month10;
            need(metAt10 == ((double) limit[i] / usage[i] <= 10), names[i] + ": met at ten times the load exactly when the headroom is at most 10");
            need(metAt10 == metByStepping, names[i] + ": stepping and the ten-times test should agree on whether the limit is met");
            if (metAt10) met.add(names[i]);
        }
        need(met.equals(Arrays.asList("snapshots", "resources in a Region")), "the plan at ten times should list snapshots, then resources in a Region, but " + met);
        need(first[4] == 5 && first[1] == 12 && first[5] == 14 && first[0] == 14 && first[3] == 15 && first[2] == 15, "the months in which the six limits are first met should be 5, 12, 14, 14, 15, 15");
        for (int i = 0; i < names.length; i++) notes.append(names[i] + ": headroom " + String.format("%.2f", (double) limit[i] / usage[i]) + ", " + String.format("%.2f", months(usage[i], limit[i], 0.2)) + " months, first whole month " + first[i] + "\n");
        notes.append("limits met by month " + month10 + " (ten times today's load): " + met + "\n");

        // f. a call for every item: the limit comes ln(k) / ln(1 + g) months sooner
        int k = 10;
        double sooner = months(80, 1_000, 0.2) - months(80L * k, 1_000, 0.2);
        need(Math.abs(sooner - Math.log(k) / Math.log(1.2)) < 1e-12 && Math.abs(sooner - 12.6287) < 1e-3, "ten calls per request should bring the limit 12.63 months closer");
        need(firstMonth(80L * k, 1_000, 1, 5) == 2 && firstMonth(80, 1_000, 1, 5) - firstMonth(80L * k, 1_000, 1, 5) == 12, "ten calls per request should reach the limit in month 2 instead of 14");
        notes.append("ten calls per request: the limit comes " + String.format("%.2f", sooner) + " months sooner (month " + firstMonth(80L * k, 1_000, 1, 5) + " instead of 14)\n");

        System.out.println("OK B-capacity-planning checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
