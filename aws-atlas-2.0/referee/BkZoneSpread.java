// V1 · 2026-12-22 22:53 CST
/*
 * B-zone-spread referee (layer 2). Standard library only, fixed seeds, no clock, no files, no network.
 *
 * What the page says: put the machines of a fleet in equal numbers in every zone, with a balancer node in every zone.
 * Losing one zone of three then leaves 6 of 9 machines (DR-112: 100 x 6 / 9 = 66.66666667 percent), so the fleet must
 * run at no more than that share of its capacity in ordinary times; an uneven spread of 5, 2 and 2 leaves 4 of 9
 * when the big zone goes (DR-113: 44.44444444 percent). Zones fail separately only for faults of the place, not for
 * a fault in our own code or settings that hits every zone together is not covered (Q06). The cost is more machines and traffic
 * between zones (a balancer may keep traffic in its own zone, cheaper, or spread it evenly, steadier). It breaks
 * when the store behind the fleet sits in one zone, or when a balancer node keeps sending to a zone in which no
 * machine is healthy.
 *
 * Model: a placement is the number of machines in each zone. Each zone fails in turn; the balancer spreads all the
 * load evenly over the machines that are left.
 *
 * Checks (every bound is derived before the first run; none is widened afterwards):
 *  1. All 15,498 placements of 1 to 14 machines over 1 to 5 zones (the sum of C(n+z-1, z-1)). The worst zone loss
 *     leaves n - (largest zone) machines. Some zone always holds at least ceil(n/z), so no placement does better than
 *     n - ceil(n/z), and the number of placements that reach it equals a second count, by inclusion and exclusion
 *     (placements with every zone at most ceil(n/z)). For 9 machines over 3 zones: 55 placements; the largest zone
 *     holds 3, 4, 5, 6, 7, 8, 9 machines in 1, 9, 15, 12, 9, 6, 3 of them; only the even 3, 3, 3 keeps 6 of 9 and the
 *     other 54 keep fewer; DR-112 and DR-113 agree with the drill tolerance 0.0001.
 *  2. Survivable load. u percent of n machines of work has to fit on the n - c machines left. Swept over whole
 *     percent, the largest u that survives every zone loss is floor(100 (n - largest)/n): 66 for 3, 3, 3, 55 for
 *     4, 3, 2, 44 for 5, 2, 2 and 0 for 9, 0, 0, and the same for all 55 placements of 9 machines and for the even
 *     spread of 2 to 60 machines over 2 to 6 zones. A run at 67 percent overloads the survivors: 67 x 9 = 603 is more
 *     than 100 x 6 = 600. Swept over tenths of a percent the limit is 66.6 (667 x 9 = 6003 is over 6000, 666 x 9 is not).
 *  3. Routing. 600,000 requests from zones A, B and C with demand 5, 3 and 2 tenths, three machines in each zone.
 *     Demand per zone is within 6 sigma of 300,000, 180,000 and 120,000 (bounds 2,324, 2,130 and 1,860). Spread over
 *     all nine machines, a request crosses zones with probability 2/3: 400,000 within 2,191 (6 sigma), and the busiest
 *     machine is within 1,461 of N/9 = 66,667. Local first: no request crosses a zone (exactly 0), and the busiest
 *     machine, in zone A, is within 1,733 of N/6 = 100,000, which is 1.5 times the even share.
 *  4. The store. Three zones, each up with probability 0.999. All in one zone: 0.999. A fleet that needs two of three
 *     zones with its single-zone store in zone A: 0.999 x (1 - 0.001^2) = 0.998999001, a little worse than one zone
 *     (by 9.99e-7). Fleet and store both needing two of three zones: 0.999997002. The downtime of the first is 333.889
 *     times that of the third (tolerance 0.001) and 1.000999 times that of one zone.
 *  5. A shared cause. A fault of our own that reaches every zone at once, probability 0.001, with the zones failing
 *     separately at 0.001. With the fleet up when no shared fault has happened and at least z - 1 of z zones are up,
 *     the exact sum over all patterns equals (1 - q) x A(z), and stays under 1 - q = 0.999 for z = 2 to 8; for three
 *     zones it is 0.998997005, and the shared cause costs 333.555 times what the zone faults cost (tolerance 0.001).
 *  6. A zone with no healthy machine. 90,000 requests in round robin over the zones. Zone C of three has no healthy
 *     machine: a balancer that keeps sending there fails exactly 30,000; one that skips it fails none, and each of the
 *     six survivors takes 15,000, against 10,000 each when all nine are up.
 *  7. Balancer nodes. For every non-empty set of zones that hold a balancer node (7 sets) and every zone lost, the
 *     service is reachable only if a node is left outside the lost zone: 4 of the 7 sets survive every loss (the 3
 *     pairs and all three), and each single-zone set fails exactly once (the loss of its own zone).
 *  8. The price. The smallest fleet that still carries a peak of P machines of work after any zone loss, found by
 *     building the even spread and failing each zone, is ceil(P z / (z - 1)) for P = 1 to 60 and z = 2 to 8; 6 machines
 *     of work need 12, 9, 8, 8, 8, 7, 7 machines for z = 2 to 8, so 3 zones cost 3 extra machines, 50 percent.
 */
import java.util.Locale;
import java.util.Random;

public class BkZoneSpread {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-zone-spread " + why);
            System.exit(1);
        }
    }

    static void eq(String what, long got, long want) {
        need(got == want, what + ": got " + got + ", want " + want);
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

    // ---------- binomials by Pascal's rule ----------
    static final long[][] BIN = new long[80][80];

    static {
        for (int i = 0; i < 80; i++) {
            BIN[i][0] = 1;
            for (int j = 1; j <= i; j++) BIN[i][j] = BIN[i - 1][j - 1] + BIN[i - 1][j];
        }
    }

    static long binom(int n, int k) {
        return (k < 0 || n < 0 || k > n) ? 0 : BIN[n][k];
    }

    // placements of n machines over z zones with no zone above m, by inclusion and exclusion
    static long countAtMost(int n, int z, int m) {
        long total = 0;
        for (int j = 0; j <= z; j++) {
            int rest = n - j * (m + 1);
            if (rest < 0) break;
            long term = binom(z, j) * binom(rest + z - 1, z - 1);
            total += (j % 2 == 0) ? term : -term;
        }
        return total;
    }

    // ---------- part 1: every placement ----------
    static long placementsSeen;
    static long worstBest;
    static long bestCount;
    static final long[] hist93 = new long[10];
    static long keeps6, keepsLess;
    static int evenWorst = -1, skewWorst = -1;

    static void visit(int n, int z, int[] c) {
        placementsSeen++;
        int worst = n;
        int largest = 0;
        for (int lost = 0; lost < z; lost++) {          // each zone fails in turn
            worst = Math.min(worst, n - c[lost]);
            largest = Math.max(largest, c[lost]);
        }
        if (worst > worstBest) {
            worstBest = worst;
            bestCount = 1;
        } else if (worst == worstBest) {
            bestCount++;
        }
        if (n == 9 && z == 3) {
            hist93[largest]++;
            if (c[0] == 3 && c[1] == 3 && c[2] == 3) evenWorst = worst;
            if (c[0] == 5 && c[1] == 2 && c[2] == 2) skewWorst = worst;
            if (worst == 6) keeps6++;
            else keepsLess++;
        }
    }

    static void fill(int n, int z, int idx, int left, int[] c) {
        if (idx == z - 1) {
            c[idx] = left;
            visit(n, z, c);
            return;
        }
        for (int a = 0; a <= left; a++) {
            c[idx] = a;
            fill(n, z, idx + 1, left - a, c);
        }
    }

    static void partPlacements() {
        long badBest = 0, badCount = 0, badTotal = 0, expectTotal = 0;
        for (int z = 1; z <= 5; z++) {
            for (int n = 1; n <= 14; n++) {
                worstBest = -1;
                bestCount = 0;
                long before = placementsSeen;
                fill(n, z, 0, n, new int[z]);
                long seen = placementsSeen - before;
                long all = binom(n + z - 1, z - 1);
                expectTotal += all;
                int m = (n + z - 1) / z;                 // ceil(n / z)
                if (seen != all) badTotal++;
                if (worstBest != n - m) badBest++;
                if (bestCount != countAtMost(n, z, m)) badCount++;
            }
        }
        eq("1a placements enumerated", placementsSeen, 15498);
        eq("1b placements enumerated against the binomial count", expectTotal, 15498);
        eq("1c sizes whose count of placements is wrong", badTotal, 0);
        eq("1d sizes whose best worst-case loss is not n - ceil(n/z)", badBest, 0);
        eq("1e sizes whose optimal-placement count differs from inclusion and exclusion", badCount, 0);
        long[] want = {0, 0, 0, 1, 9, 15, 12, 9, 6, 3};
        long sum = 0;
        for (int m = 3; m <= 9; m++) {
            eq("1f placements of 9 over 3 with the largest zone at " + m, hist93[m], want[m]);
            sum += hist93[m];
        }
        eq("1g placements of 9 machines over 3 zones", sum, 55);
        eq("1h placements that keep 6 of 9 after the worst loss", keeps6, 1);
        eq("1i placements that keep fewer", keepsLess, 54);
        near("1j DR-112: capacity left from the even spread, in percent", 100.0 * evenWorst / 9, 66.66666667, 0.0001);
        near("1k DR-113: capacity left from the spread of 5, 2, 2, in percent", 100.0 * skewWorst / 9, 44.44444444, 0.0001);
        note("1. " + placementsSeen + " placements; 9 machines over 3 zones: 55 placements, the largest zone holds 3 to 9 machines in 1, 9, 15, 12, 9, 6, 3 of them; only 3, 3, 3 keeps 6 of 9");
    }

    // ---------- part 2: how much load survives ----------
    // u per mille of capacity, spread over all machines, must fit on the machines left after any one zone is lost
    static boolean carries(int n, int[] c, int perMille) {
        for (int lost = 0; lost < c.length; lost++) {
            long load = (long) perMille * n;
            long capacity = 1000L * (n - c[lost]);
            if (load > capacity) return false;
        }
        return true;
    }

    static int largestWholePercent(int n, int[] c) {
        int best = -1;
        for (int u = 0; u <= 100; u++) if (carries(n, c, 10 * u)) best = u;
        return best;
    }

    static int largestPerMille(int n, int[] c) {
        int best = -1;
        for (int u = 0; u <= 1000; u++) if (carries(n, c, u)) best = u;
        return best;
    }

    static int[] spreadEvenly(int n, int z) {
        int[] c = new int[z];
        for (int k = 0; k < n; k++) c[k % z]++;
        return c;
    }

    static int largest(int[] c) {
        int m = 0;
        for (int x : c) m = Math.max(m, x);
        return m;
    }

    static void partUtilisation() {
        eq("2a limit for 3, 3, 3 in whole percent", largestWholePercent(9, new int[] {3, 3, 3}), 66);
        eq("2b limit for 4, 3, 2", largestWholePercent(9, new int[] {4, 3, 2}), 55);
        eq("2c limit for 5, 2, 2", largestWholePercent(9, new int[] {5, 2, 2}), 44);
        eq("2d limit for 9, 0, 0", largestWholePercent(9, new int[] {9, 0, 0}), 0);
        need(!carries(9, new int[] {3, 3, 3}, 670), "2e the page's 67 percent overloads the survivors");
        need(carries(9, new int[] {3, 3, 3}, 660), "2f 66 percent is carried");
        eq("2g limit for 3, 3, 3 in tenths of a percent", largestPerMille(9, new int[] {3, 3, 3}), 666);
        need(!carries(9, new int[] {3, 3, 3}, 667), "2h 66.7 percent is already over");
        long badAll = 0;
        for (int a = 0; a <= 9; a++) {
            for (int b = 0; a + b <= 9; b++) {
                int[] c = {a, b, 9 - a - b};
                if (largestWholePercent(9, c) != (100 * (9 - largest(c))) / 9) badAll++;
            }
        }
        eq("2k placements of 9 whose limit differs from floor(100 (n - largest) / n)", badAll, 0);
        long badEven = 0, tried = 0;
        for (int z = 2; z <= 6; z++) {
            for (int n = 2; n <= 60; n++) {
                int[] c = spreadEvenly(n, z);
                int m = (n + z - 1) / z;
                tried++;
                if (largest(c) != m) badEven++;
                if (largestWholePercent(n, c) != (100 * (n - m)) / n) badEven++;
            }
        }
        eq("2l even spreads tried", tried, 295);
        eq("2m even spreads whose limit or largest zone differs from the formula", badEven, 0);
        note("2. limit in whole percent: 66 for 3, 3, 3; 55 for 4, 3, 2; 44 for 5, 2, 2; the page's 67 overloads (603 > 600); in tenths the limit is 66.6");
    }

    // ---------- part 3: keep traffic local or spread it ----------
    static void partRouting() {
        final int n = 600000;
        Random demand = new Random(20261222L);
        int[] zoneOf = new int[n];
        long[] perZone = new long[3];
        for (int i = 0; i < n; i++) {
            int r = demand.nextInt(10);                 // 0-4 zone A, 5-7 zone B, 8-9 zone C
            int zne = r < 5 ? 0 : (r < 8 ? 1 : 2);
            zoneOf[i] = zne;
            perZone[zne]++;
        }
        near("3a demand from zone A", perZone[0], 300000, 2324);
        near("3b demand from zone B", perZone[1], 180000, 2130);
        near("3c demand from zone C", perZone[2], 120000, 1860);

        Random spread = new Random(7001L);
        long[] evenLoad = new long[9];
        long evenCross = 0;
        for (int i = 0; i < n; i++) {
            int m = spread.nextInt(9);
            evenLoad[m]++;
            if (m / 3 != zoneOf[i]) evenCross++;
        }
        near("3d spread evenly: requests that cross zones", evenCross, 400000, 2191);
        long evenBusiest = 0;
        for (long x : evenLoad) evenBusiest = Math.max(evenBusiest, x);
        near("3e spread evenly: busiest machine", evenBusiest, n / 9.0, 1461);

        Random local = new Random(7002L);
        long[] localLoad = new long[9];
        long localCross = 0;
        for (int i = 0; i < n; i++) {
            int m = zoneOf[i] * 3 + local.nextInt(3);
            localLoad[m]++;
            if (m / 3 != zoneOf[i]) localCross++;
        }
        eq("3f local first: requests that cross zones", localCross, 0);
        long localBusiest = 0;
        int busiestAt = -1;
        for (int m = 0; m < 9; m++) {
            if (localLoad[m] > localBusiest) {
                localBusiest = localLoad[m];
                busiestAt = m;
            }
        }
        near("3g local first: busiest machine", localBusiest, n / 6.0, 1733);
        need(busiestAt >= 0 && busiestAt < 3, "3h the busiest machine is in zone A, the one with half the demand");
        need(localBusiest * 10 > evenBusiest * 14, "3i local first loads its busiest machine more than 1.4 times the even spread's");
        need(localBusiest * 10 < evenBusiest * 16, "3j and less than 1.6 times");
        note("3. spread evenly: " + evenCross + " of " + n + " requests cross zones, busiest machine " + evenBusiest
                + "; local first: 0 cross, busiest machine " + localBusiest + " (ratio " + f((double) localBusiest / evenBusiest, 3) + ")");
    }

    // ---------- part 4: a spread fleet on a single-zone store ----------
    static double patternProb(int mask, int zones, double up) {
        double p = 1;
        for (int i = 0; i < zones; i++) p *= (((mask >> i) & 1) == 1) ? up : 1 - up;
        return p;
    }

    static void partStore() {
        double a = 0.999;
        double oneZone = 0, fleetSpreadStoreInA = 0, bothSpread = 0;
        for (int mask = 0; mask < 8; mask++) {
            double p = patternProb(mask, 3, a);
            int upZones = Integer.bitCount(mask);
            boolean zoneA = (mask & 1) == 1;
            if (zoneA) oneZone += p;
            if (zoneA && upZones >= 2) fleetSpreadStoreInA += p;
            if (upZones >= 2) bothSpread += p;
        }
        near("4a everything in one zone", oneZone, 0.999, 1e-12);
        near("4b spread fleet, store in zone A", fleetSpreadStoreInA, 0.998999001, 1e-12);
        near("4c fleet and store both across three zones", bothSpread, 0.999997002, 1e-12);
        near("4d the closed form for the second", fleetSpreadStoreInA, a * (1 - (1 - a) * (1 - a)), 1e-12);
        near("4e the closed form for the third", bothSpread, 3 * a * a * (1 - a) + a * a * a, 1e-12);
        need(fleetSpreadStoreInA < oneZone, "4f a single-zone store leaves the service no better than one zone");
        near("4g the shortfall against one zone", oneZone - fleetSpreadStoreInA, 9.99e-7, 1e-12);
        near("4h downtime against the fully spread service", (1 - fleetSpreadStoreInA) / (1 - bothSpread), 333.889, 0.001);
        near("4i downtime against one zone", (1 - fleetSpreadStoreInA) / (1 - oneZone), 1.000999, 1e-6);
        note("4. one zone 0.999; spread fleet on a single-zone store " + f(fleetSpreadStoreInA, 9) + "; everything across three zones "
                + f(bothSpread, 9) + " (downtime ratio " + f((1 - fleetSpreadStoreInA) / (1 - bothSpread), 3) + ")");
    }

    // ---------- part 5: a fault that reaches every zone ----------
    static void partSharedCause() {
        double a = 0.999, q = 0.001;
        double worstGap = 0;
        double avail3 = 0, zones3 = 0;
        boolean allUnder = true;
        for (int z = 2; z <= 8; z++) {
            double exact = 0;
            for (int shared = 0; shared < 2; shared++) {
                double ps = shared == 1 ? q : 1 - q;
                for (int mask = 0; mask < (1 << z); mask++) {
                    double p = ps * patternProb(mask, z, a);
                    if (shared == 0 && Integer.bitCount(mask) >= z - 1) exact += p;
                }
            }
            double zonesOnly = Math.pow(a, z) + z * Math.pow(a, z - 1) * (1 - a);
            near("5a z = " + z + ": the sum over all patterns equals (1 - q) x A(z)", exact, (1 - q) * zonesOnly, 1e-12);
            if (!(exact < 1 - q)) allUnder = false;
            if (z == 3) {
                avail3 = exact;
                zones3 = zonesOnly;
            }
            worstGap = Math.max(worstGap, (1 - q) - exact);
        }
        need(allUnder, "5b no number of zones gets past 1 - q = 0.999");
        near("5c three zones with the shared cause", avail3, 0.998997005, 1e-9);
        near("5d three zones with zone faults only", zones3, 0.999997002, 1e-12);
        near("5e the shared cause costs this many times the zone faults", (zones3 - avail3) / (1 - zones3), 333.555, 0.001);
        need(worstGap > 0, "5f the shared cause always leaves a gap to 1 - q");
        note("5. three zones: zone faults alone " + f(zones3, 9) + ", with a shared fault of 0.001 " + f(avail3, 9)
                + "; the shared fault costs " + f((zones3 - avail3) / (1 - zones3), 3) + " times as much");
    }

    // ---------- part 6: a zone with no healthy machine ----------
    static long[] routeRoundRobin(int requests, boolean[] healthy, boolean skipDeadZones, long[] failedOut) {
        long[] load = new long[9];
        int[] nextInZone = new int[3];
        int[] liveZones = new int[3];
        int live = 0;
        for (int zne = 0; zne < 3; zne++) {
            boolean any = false;
            for (int k = 0; k < 3; k++) if (healthy[zne * 3 + k]) any = true;
            if (any || !skipDeadZones) liveZones[live++] = zne;
        }
        long failed = 0;
        for (int i = 0; i < requests; i++) {
            int zne = liveZones[i % live];
            int m = zne * 3 + (nextInZone[zne]++ % 3);
            if (healthy[m]) load[m]++;
            else failed++;
        }
        failedOut[0] = failed;
        return load;
    }

    static void partDeadZone() {
        final int requests = 90000;
        boolean[] allUp = new boolean[9];
        java.util.Arrays.fill(allUp, true);
        boolean[] cDown = allUp.clone();
        for (int m = 6; m < 9; m++) cDown[m] = false;
        long[] failed = new long[1];

        long[] before = routeRoundRobin(requests, allUp, true, failed);
        eq("6a all nine up: failed requests", failed[0], 0);
        eq("6b all nine up: load on each machine", before[0], 10000);
        long evenBefore = 0;
        for (long x : before) if (x != 10000) evenBefore++;
        eq("6c machines not at 10,000", evenBefore, 0);

        long[] naive = routeRoundRobin(requests, cDown, false, failed);
        eq("6d keeps sending to the dead zone: failed requests", failed[0], 30000);
        eq("6e keeps sending: load on a survivor", naive[0], 10000);

        long[] aware = routeRoundRobin(requests, cDown, true, failed);
        eq("6f skips the dead zone: failed requests", failed[0], 0);
        long off = 0;
        for (int m = 0; m < 6; m++) if (aware[m] != 15000) off++;
        for (int m = 6; m < 9; m++) if (aware[m] != 0) off++;
        eq("6g machines off their expected load", off, 0);
        eq("6h survivors take 1.5 times their old load", aware[0] * 2, before[0] * 3);
        note("6. zone C down: a balancer that keeps sending there fails 30,000 of 90,000; one that skips it fails 0 and the six survivors take 15,000 each instead of 10,000");
    }

    // ---------- part 7: where the balancer nodes are ----------
    static void partBalancerNodes() {
        int surviving = 0;
        int singleZoneFailures = 0;
        for (int set = 1; set < 8; set++) {
            boolean survivesAll = true;
            int failures = 0;
            for (int lost = 0; lost < 3; lost++) {
                int left = set & ~(1 << lost);
                if (left == 0) {
                    survivesAll = false;
                    failures++;
                }
            }
            if (survivesAll) surviving++;
            if (Integer.bitCount(set) == 1) {
                eq("7a a node in one zone only fails exactly once, set " + set, failures, 1);
                singleZoneFailures++;
            } else {
                eq("7b two or three zones fail never, set " + set, failures, 0);
            }
        }
        eq("7c sets that survive every zone loss", surviving, 4);
        eq("7d single-zone sets", singleZoneFailures, 3);
        note("7. balancer nodes in one zone only: the service goes with that zone; 4 of the 7 sets of zones survive any one loss");
    }

    // ---------- part 8: what the spread costs ----------
    static void partPrice() {
        long bad = 0;
        long[] six = new long[9];
        for (int z = 2; z <= 8; z++) {
            for (int peak = 1; peak <= 60; peak++) {
                int n = peak;
                while (true) {
                    int[] c = spreadEvenly(n, z);
                    int worst = n;
                    for (int lost = 0; lost < z; lost++) worst = Math.min(worst, n - c[lost]);
                    if (worst >= peak) break;
                    n++;
                }
                long formula = (long) (peak * z + z - 2) / (z - 1);   // ceil(peak z / (z - 1))
                if (n != formula) bad++;
                if (peak == 6) six[z] = n;
            }
        }
        eq("8a peaks and zone counts where the search differs from ceil(P z / (z - 1))", bad, 0);
        long[] want = {0, 0, 12, 9, 8, 8, 8, 7, 7};
        for (int z = 2; z <= 8; z++) eq("8b machines for a peak of 6 over " + z + " zones", six[z], want[z]);
        eq("8c extra machines for 6 over 3 zones", six[3] - 6, 3);
        note("8. a peak of 6 machines of work needs 12, 9, 8, 8, 8, 7, 7 machines over 2 to 8 zones; three zones cost 3 extra, 50 percent");
    }

    public static void main(String[] args) {
        partPlacements();
        partUtilisation();
        partRouting();
        partStore();
        partSharedCause();
        partDeadZone();
        partBalancerNodes();
        partPrice();
        System.out.println("OK B-zone-spread checks=" + checks);
        if (args.length > 0 && args[0].equals("show")) System.out.print(notes);
    }
}
