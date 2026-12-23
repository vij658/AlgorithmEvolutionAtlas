// V1 · 2026-12-22 18:06 CST
import java.math.BigDecimal;
import java.util.*;

/*
 * Referee for B-multi-az-service: a service with a copy of every layer in two or more zones, what its availability is when the failures are independent, what a shared
 * cause does to it, and what happens when the survivor cannot carry the load.
 * Model: every copy of a layer, every zone and every machine is up or down independently with a stated chance; probabilities are exact decimals (BigDecimal), so every
 * availability below is found twice, by adding up the probability of every up state (an enumeration of all 2^n states) and by a closed form, and the two must be equal.
 * A seeded simulation checks the k-of-n case within the mean +- 6 standard deviations. Not run, and why: whether the failures of real zones are independent (that is
 * the claim of the page's Fact and is a matter of how zones are built), the health check that moves traffic (B-health-check) and the data store's failover time (F733, F734).
 * Bounds worked out before the first run (the run only confirms them):
 *  a. One zone at 0.999 is down 0.001 x 8,760 = 8.76 hours a year ("about 8.8"). Two independent zones are both down with chance 0.001 x 0.001 = 0.000001, so the pair is up
 *     0.999999 exactly (DR-008: 100 x (1 - 0.001^2) = 99.9999 percent). Two servers at 0.0001 failure chance each are both down with 10^-8 = 0.000001 percent (the Fact of F410).
 *  b. Series (Q05, Q06). Three layers in two zones each: 6 copies, 64 states, availability 0.999999^3 = 0.999997000002999999 (the page: 99.9997 percent). The same chain with the third
 *     layer in one zone: 5 copies, 32 states, 0.999999^2 x 0.999 = 0.998998002000999 (the page: 99.8998 percent); the single-zone layer costs 0.000998998002000999 in availability.
 *  c. A shared cause (a bad deploy, a shared setting) that takes both zones down with chance c, on top of independent zone failures at 0.001: the pair is up with chance
 *     (1 - c) x 0.999999, so its unavailability is at least c however many zones there are. c = 0, 10^-6, 10^-5, 10^-4, 10^-3 give 0.999999, 0.999998000001,
 *     0.99998900001, 0.9998990001 and 0.998999001. At c = 10^-3 the pair (0.998999001) is less available than one zone alone (0.999). Each is an enumeration of 8 states.
 *  d. Capacity. z zones carrying a load of u percent of the fleet's capacity, evenly: when one zone is lost the rest carry u x z / (z - 1) percent, which must stay at or under 100:
 *     the greatest whole percent that survives is 50, 66, 75, 80 for z = 2, 3, 4, 5. Two zones at 60 percent each (u = 60) face 120 percent: the service is down although
 *     every availability sum said 99.9999.
 *  e. k of n. Two zones of 5 machines each, zone and machine availability 0.999, the service up when at least k machines in up zones are up. The enumeration (2^12 = 4,096 states)
 *     must equal q^2 x P(Bin(10) >= k) + 2 x q x (1 - q) x P(Bin(5) >= k) with q = 0.999. For k = 5 (the survivor can carry everything) availability is at least 0.99998; for k = 6 (it
 *     cannot) the one-zone term is zero and availability lies between q^2 x (1 - 10^-9) and q^2 = 0.998001, so about 0.998 against 0.99999: a gap of at least 0.0019. A seeded run of
 *     8,000,000 days for each k stays within 6 x sqrt(N x A x (1 - A)) down days of N x (1 - A).
 */
public class BkMultiAzService {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-multi-az-service " + why);
            System.exit(1);
        }
    }

    static final BigDecimal ONE = BigDecimal.ONE;

    static BigDecimal bd(String s) { return new BigDecimal(s); }

    /** Adds up the probability of every state in which each layer has at least one copy up; layers are consecutive groups of copies. */
    static BigDecimal enumerateSeries(int[] copiesPerLayer, BigDecimal a) {
        int n = 0;
        for (int c : copiesPerLayer) n += c;
        BigDecimal down = ONE.subtract(a), sum = BigDecimal.ZERO;
        for (int mask = 0; mask < (1 << n); mask++) {
            BigDecimal p = ONE;
            for (int i = 0; i < n; i++) p = p.multiply((mask >> i & 1) == 1 ? a : down);
            int pos = 0;
            boolean up = true;
            for (int c : copiesPerLayer) {
                boolean any = false;
                for (int i = 0; i < c; i++) if ((mask >> (pos + i) & 1) == 1) any = true;
                if (!any) up = false;
                pos += c;
            }
            if (up) sum = sum.add(p);
        }
        return sum;
    }

    static BigDecimal closedSeries(int[] copiesPerLayer, BigDecimal a) {
        BigDecimal r = ONE;
        for (int c : copiesPerLayer) r = r.multiply(ONE.subtract(ONE.subtract(a).pow(c)));
        return r;
    }

    /** Two zones, a shared cause with chance c, independent zones at 0.999: the pair is up when there is no shared cause and a zone is up. */
    static BigDecimal pairWithSharedCause(BigDecimal c) {
        BigDecimal q = bd("0.999"), sum = BigDecimal.ZERO;
        for (int mask = 0; mask < 8; mask++) {                                   // bit 0: shared cause, bit 1: zone A up, bit 2: zone B up
            BigDecimal p = ((mask & 1) == 1 ? c : ONE.subtract(c)).multiply((mask >> 1 & 1) == 1 ? q : ONE.subtract(q)).multiply((mask >> 2 & 1) == 1 ? q : ONE.subtract(q));
            boolean up = (mask & 1) == 0 && ((mask >> 1 & 1) == 1 || (mask >> 2 & 1) == 1);
            if (up) sum = sum.add(p);
        }
        return sum;
    }

    /** P(Bin(n, a) >= k), exactly. */
    static BigDecimal binomialAtLeast(int n, int k, BigDecimal a) {
        BigDecimal sum = BigDecimal.ZERO;
        for (int j = k; j <= n; j++) {
            long choose = 1;
            for (int i = 1; i <= j; i++) choose = choose * (n - j + i) / i;
            sum = sum.add(BigDecimal.valueOf(choose).multiply(a.pow(j)).multiply(ONE.subtract(a).pow(n - j)));
        }
        return sum;
    }

    /** Two zones of m machines, zone and machine availability a; up when at least k machines of the up zones are up; all 2^(2 + 2m) states. */
    static BigDecimal enumerateKofN(int m, int k, BigDecimal a) {
        int bits = 2 + 2 * m;
        BigDecimal down = ONE.subtract(a), sum = BigDecimal.ZERO;
        for (int mask = 0; mask < (1 << bits); mask++) {
            BigDecimal p = ONE;
            for (int i = 0; i < bits; i++) p = p.multiply((mask >> i & 1) == 1 ? a : down);
            int up = 0;
            for (int zone = 0; zone < 2; zone++) {
                if ((mask >> zone & 1) == 0) continue;
                for (int i = 0; i < m; i++) if ((mask >> (2 + zone * m + i) & 1) == 1) up++;
            }
            if (up >= k) sum = sum.add(p);
        }
        return sum;
    }

    static BigDecimal closedKofN(int m, int k, BigDecimal a) {
        BigDecimal both = a.multiply(a).multiply(binomialAtLeast(2 * m, k, a));
        BigDecimal one = BigDecimal.valueOf(2).multiply(a).multiply(ONE.subtract(a)).multiply(binomialAtLeast(m, k, a));
        return both.add(one);
    }

    public static void main(String[] args) {
        BigDecimal q = bd("0.999");
        // a. one zone, two zones
        need(bd("0.001").multiply(bd("8760")).compareTo(bd("8.76")) == 0 && Math.abs(8.76 - 8.8) < 0.05, "one zone at 0.999 should be down 8.76 hours a year");
        BigDecimal pair = ONE.subtract(bd("0.001").multiply(bd("0.001")));
        need(pair.compareTo(bd("0.999999")) == 0 && enumerateSeries(new int[]{2}, q).compareTo(bd("0.999999")) == 0, "two independent zones at 0.999 should be up 0.999999 (DR-008)");
        need(pair.multiply(bd("100")).compareTo(bd("99.9999")) == 0, "that should be 99.9999 percent");
        need(bd("0.0001").multiply(bd("0.0001")).multiply(bd("100")).compareTo(bd("0.000001")) == 0, "two servers at 0.01 percent should both be down 0.000001 percent of the time (F410)");
        notes.append("zones: one zone 8.76 h a year down; two independent zones up " + pair + "\n");

        // b. series
        BigDecimal three = enumerateSeries(new int[]{2, 2, 2}, q);
        need(three.compareTo(closedSeries(new int[]{2, 2, 2}, q)) == 0 && three.compareTo(bd("0.999997000002999999")) == 0, "three layers in two zones each should be 0.999997000002999999, but " + three);
        BigDecimal withOne = enumerateSeries(new int[]{2, 2, 1}, q);
        need(withOne.compareTo(closedSeries(new int[]{2, 2, 1}, q)) == 0 && withOne.compareTo(bd("0.998998002000999")) == 0, "the chain with one single-zone layer should be 0.998998002000999, but " + withOne);
        need(three.subtract(withOne).compareTo(bd("0.000998998002000999")) == 0, "the single-zone layer should cost 0.000998998002000999 of availability");
        need(three.multiply(bd("100")).setScale(4, java.math.RoundingMode.HALF_UP).compareTo(bd("99.9997")) == 0 && withOne.multiply(bd("100")).setScale(4, java.math.RoundingMode.HALF_UP).compareTo(bd("99.8998")) == 0, "the page's 99.9997 and 99.8998 percent should come out");
        notes.append("series: 3 layers in 2 zones " + three + "; one layer in one zone " + withOne + "\n");

        // c. a shared cause
        String[] causes = {"0", "0.000001", "0.00001", "0.0001", "0.001"};
        String[] expected = {"0.999999", "0.999998000001", "0.99998900001", "0.9998990001", "0.998999001"};
        for (int i = 0; i < causes.length; i++) {
            BigDecimal got = pairWithSharedCause(bd(causes[i]));
            BigDecimal closed = ONE.subtract(bd(causes[i])).multiply(bd("0.999999"));
            need(got.compareTo(closed) == 0 && got.compareTo(bd(expected[i])) == 0, "shared cause " + causes[i] + ": the pair should be up " + expected[i] + ", but " + got);
            need(ONE.subtract(got).compareTo(bd(causes[i])) >= 0, "shared cause " + causes[i] + ": the unavailability should be at least the shared cause");
        }
        need(pairWithSharedCause(bd("0.001")).compareTo(q) < 0, "with a shared cause of 0.001 the pair should be less available than one zone");
        notes.append("shared cause 0.001: two zones up " + pairWithSharedCause(bd("0.001")) + " against one zone 0.999\n");

        // d. capacity
        int[] zones = {2, 3, 4, 5};
        int[] greatest = {50, 66, 75, 80};
        for (int i = 0; i < zones.length; i++) {
            int z = zones[i], best = 0;
            for (int u = 0; u <= 100; u++) if ((long) u * z <= 100L * (z - 1)) best = u;
            need(best == greatest[i], z + " zones: the greatest whole percent that survives a zone loss should be " + greatest[i] + ", but " + best);
            need(((long) (best + 1) * z > 100L * (z - 1)), z + " zones: one percent more should fail");
        }
        need(60 * 2 / (2 - 1) == 120, "two zones at 60 percent each should face 120 percent after one fails");
        notes.append("capacity: the greatest load that survives a zone loss is 50, 66, 75, 80 percent for 2, 3, 4, 5 zones; 60 percent in each of two zones faces 120\n");

        // e. k of n
        BigDecimal[] avail = new BigDecimal[7];
        for (int k = 5; k <= 6; k++) {
            avail[k] = enumerateKofN(5, k, q);
            need(avail[k].compareTo(closedKofN(5, k, q)) == 0, "k = " + k + ": the enumeration of 4,096 states should equal the closed form");
        }
        need(avail[5].compareTo(bd("0.99998")) >= 0, "k = 5: the availability should be at least 0.99998, but " + avail[5]);
        need(avail[6].compareTo(bd("0.998001")) <= 0 && avail[6].compareTo(bd("0.998001").multiply(bd("0.999999999"))) >= 0, "k = 6: the availability should lie between 0.998001 x (1 - 10^-9) and 0.998001, but " + avail[6]);
        need(avail[5].subtract(avail[6]).compareTo(bd("0.0019")) >= 0, "a survivor that can carry the load should be at least 0.0019 more available");
        SplittableRandom rnd = new SplittableRandom(20261222L);
        int days = 8_000_000;
        for (int k = 5; k <= 6; k++) {
            int downDays = 0;
            for (int d = 0; d < days; d++) {
                int up = 0;
                for (int zone = 0; zone < 2; zone++) {
                    boolean zoneUp = rnd.nextInt(1000) != 0;                      // 0.999
                    for (int i = 0; i < 5; i++) {
                        boolean machineUp = rnd.nextInt(1000) != 0;
                        if (zoneUp && machineUp) up++;
                    }
                }
                if (up < k) downDays++;
            }
            double a = avail[k].doubleValue();
            double bound = 6 * Math.sqrt(days * a * (1 - a));
            need(Math.abs(downDays - days * (1 - a)) <= bound, "k = " + k + ": " + downDays + " down days in " + days + " should be within " + bound + " of " + days * (1 - a));
            notes.append("k = " + k + " of 10: availability " + avail[k].setScale(9, java.math.RoundingMode.HALF_UP) + "; " + downDays + " down days of " + days + " (expected " + String.format(Locale.ROOT, "%.0f", days * (1 - a)) + ", bound " + String.format(Locale.ROOT, "%.0f", bound) + ")\n");
        }

        System.out.println("OK B-multi-az-service checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
