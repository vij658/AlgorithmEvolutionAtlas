// V1 · 2026-12-22 17:59 CST
import java.util.*;

/*
 * Referee for B-capacity-floor: the least fleet that still serves the peak after one zone is lost, a tool that may not remove capacity below it, a limit on the
 * speed of removal, tools that act at once, and a floor setting that is missing.
 * Model: n machines spread as evenly as possible over z zones (zone sizes n / z rounded down, the first n mod z zones one larger); every machine serves 500 requests a
 * second; the peak is 30,000. A fleet survives when, for every zone in turn, the machines outside that zone can still serve the peak. Whole machines only.
 * Not run, and why: who may override a floor in an emergency and how that override is logged (a process), and what a real health checker does (B-health-check).
 * Bounds worked out before the first run (the run only confirms them):
 *  a. Sweep. After losing the largest zone n - ceil(n / z) = floor(n x (z - 1) / z) machines remain, and 60 are needed (30,000 / 500). Three zones: n = 89 (zones 30, 30, 29)
 *     fails when either 30-zone is lost (59 left) and survives the loss of the 29-zone: 2 of 3 zones break it; n = 90 survives every loss (30 each, 60 left) and so does every
 *     n from 90 to 300. Least fleets for z = 2, 3, 4, 5, 6, 9 are 120, 90, 80, 75, 72 and 68 (60 x z / (z - 1), rounded up: 67.5 gives 68). Three even zones of 3 machines
 *     leave 6 of 9: 66.67 percent (DR-112). Placements of 90 machines: 30/30/30 survives (60 left after any loss), 31/30/29 fails (59 left), 45/30/15 fails (45 left).
 *  b. Growth. For peaks of 30,000, 31,000, ..., 60,000 the least fleet is 3 x peak / 1,000: 90, 93, ..., 180 (a peak that makes the host count even, so 1.5 x hosts is whole).
 *     For every peak from 30,000 to 60,000 in steps of 100 the least fleet is ceil(3 x H / 2) where H = ceil(peak / 500) is the number of machines needed, because the loss of
 *     the largest zone leaves floor(2n / 3) of them. The page's expression ceil(peak / per_host / (2/3)) rounds only once, at the end: it agrees when peak / per_host is a whole
 *     number (as at 30,000 / 500 = 60) and can be one too low when it is not, for example peak 30,200: H = 61, the page gives ceil(90.6) = 91, but 91 machines (31, 30, 30) leave
 *     60 after the loss of the 31-zone and 92 are needed.
 *  c. Speed of removal (DR-093, DR-094). A tool that removes r hosts a minute and looks at health every 5 minutes, from a fleet of 200 with a floor of 150, crosses the floor
 *     before the first look exactly when 5 x r > 50: the largest rate that cannot is 200 x 25 / 100 / 5 = 10 a minute. Without a floor check every rate from 1 to 40 falls below the floor
 *     within 60 minutes, first at minute floor(50 / r) + 1. A tool that checks the floor itself leaves 200 - min(asked, 50) after 60 minutes whatever it is asked (190, 150, 150, 150
 *     for 10, 50, 120 and 200) and never goes below 150. From 100 hosts losing 8 a minute the 60 percent floor is reached at minute 5 (100 - 8 x 5 = 60); without a floor the fleet is empty at minute 13.
 *  d. Tools that act at once. Three tools each remove 50 of 200 hosts if they see that 150 would remain. Each does a check, then an act: 6 steps in order within each tool, 90
 *     interleavings (6! / (2! x 2! x 2!)). If the decision is made at the check, k tools whose check comes before the first act all pass: k = 1 in 18, k = 2 in 36 and k = 3 in 36
 *     interleavings, leaving 150, 100 and 50 hosts, so 72 of 90 break the floor and 150 hosts can go. If the act re-checks the current fleet, all 90 leave 150.
 *  e. A missing floor. Fleet 200, floor setting 150, commands to remove 10, 50, 120 and 200. A valid setting leaves 190, 150, 150, 150. With the setting missing or unreadable (2 cases),
 *     a tool that uses a low default of 1 breaks the floor on the commands 120 and 200: 4 of the 12 cases; a tool that refuses breaks it in 0, and refuses 4 commands (10 and 50, twice)
 *     that were safe.
 */
public class BkCapacityFloor {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-capacity-floor " + why);
            System.exit(1);
        }
    }

    /** Zone sizes of n machines spread as evenly as possible over z zones. */
    static int[] spread(int n, int z) {
        int[] s = new int[z];
        for (int i = 0; i < z; i++) s[i] = n / z + (i < n % z ? 1 : 0);
        return s;
    }

    static int total(int[] zones) {
        int n = 0;
        for (int s : zones) n += s;
        return n;
    }

    /** Number of zones whose loss leaves too little capacity for the peak. */
    static int breakingZones(int[] zones, int perHost, int peak) {
        int n = total(zones), breaking = 0;
        for (int s : zones) if ((long) (n - s) * perHost < peak) breaking++;
        return breaking;
    }

    static int leastFleet(int z, int perHost, int peak) {
        for (int n = 1; n <= 100_000; n++) if (breakingZones(spread(n, z), perHost, peak) == 0) return n;
        return -1;
    }

    static int ceilDiv(long a, long b) { return (int) ((a + b - 1) / b); }

    /** The page's expression, evaluated exactly: ceil(peak / per_host / (2/3)) = ceil(3 x peak / (2 x per_host)). */
    static int pageFormula(int peak, int perHost) { return ceilDiv(3L * peak, 2L * perHost); }

    /** Rounds the machines needed up first, then applies the two thirds: ceil(3 x H / 2) with H = ceil(peak / per_host). */
    static int roundedFirst(int peak, int perHost) { return ceilDiv(3L * ceilDiv(peak, perHost), 2); }

    /** A tool without a floor check: the fleet after some minutes at a fixed rate. */
    static int blindFleet(int fleet, int perMinute, int minutes) { return Math.max(0, fleet - perMinute * minutes); }

    /** A tool that checks the floor itself and removes at most perMinute a minute until it has removed what it was asked. */
    static int guardedFleet(int fleet, int perMinute, int minutes, int floor, int asked) {
        int f = fleet, remaining = asked;
        for (int m = 0; m < minutes; m++) {
            int step = Math.min(Math.min(perMinute, remaining), Math.max(0, f - floor));
            f -= step;
            remaining -= step;
        }
        return f;
    }

    /** Every interleaving of the steps (check, then act) of several tools; counts the final fleet sizes. */
    static void walk(int[] step, boolean[] ok, int size, boolean recheck, int floor, int cut, TreeMap<Integer, Integer> out) {
        boolean any = false;
        for (int i = 0; i < step.length; i++) {
            if (step[i] == 2) continue;
            any = true;
            int[] s2 = step.clone();
            boolean[] ok2 = ok.clone();
            int size2 = size;
            if (step[i] == 0) ok2[i] = size - cut >= floor;
            else if (ok2[i] && (!recheck || size - cut >= floor)) size2 = size - cut;
            s2[i]++;
            walk(s2, ok2, size2, recheck, floor, cut, out);
        }
        if (!any) out.merge(size, 1, Integer::sum);
    }

    /** Fleet left after a command to remove k hosts from n, when the floor setting is valid, or missing (then default or refuse). */
    static int removeWith(int n, int k, int setting, boolean missing, boolean refuse, int lowDefault) {
        int floor;
        if (missing) {
            if (refuse) return n;
            floor = lowDefault;
        } else floor = setting;
        return n - Math.min(k, Math.max(0, n - floor));
    }

    public static void main(String[] args) {
        // a. sweep
        int perHost = 500, peak = 30_000;
        need(leastFleet(3, perHost, peak) == 90, "the least fleet for three zones should be 90, but " + leastFleet(3, perHost, peak));
        for (int n = 1; n < 90; n++) need(breakingZones(spread(n, 3), perHost, peak) > 0, "a fleet of " + n + " should fail for some zone");
        for (int n = 90; n <= 300; n++) need(breakingZones(spread(n, 3), perHost, peak) == 0, "a fleet of " + n + " should survive every zone loss");
        need(Arrays.equals(spread(89, 3), new int[]{30, 30, 29}) && breakingZones(spread(89, 3), perHost, peak) == 2, "89 machines (30, 30, 29) should fail for 2 of 3 zones");
        need(breakingZones(spread(90, 3), perHost, peak) == 0 && (90 - 30) * perHost == peak, "90 machines should leave exactly the peak after a zone is lost");
        int[] zs = {2, 3, 4, 5, 6, 9};
        int[] expectedFleet = {120, 90, 80, 75, 72, 68};
        for (int i = 0; i < zs.length; i++) {
            int least = leastFleet(zs[i], perHost, peak);
            need(least == expectedFleet[i], zs[i] + " zones: the least fleet should be " + expectedFleet[i] + ", but " + least);
            need(breakingZones(spread(least - 1, zs[i]), perHost, peak) > 0, zs[i] + " zones: one machine fewer should fail");
        }
        need(Math.abs(100.0 * (total(spread(9, 3)) - spread(9, 3)[0]) / 9 - 66.66666667) < 1e-6, "three even zones of 3 should leave 66.67 percent (DR-112)");
        need(breakingZones(new int[]{30, 30, 30}, perHost, peak) == 0, "30/30/30 should survive");
        need(breakingZones(new int[]{31, 30, 29}, perHost, peak) == 1 && (90 - 31) * perHost == 29_500, "31/30/29 should fail when the 31-zone is lost (59 left)");
        need(breakingZones(new int[]{45, 30, 15}, perHost, peak) == 1 && (90 - 45) * perHost == 22_500, "45/30/15 should fail when the 45-zone is lost (45 left)");
        notes.append("sweep: least fleet 90 for three zones; 89 fails for 2 of 3 zones; by zones 2,3,4,5,6,9: 120,90,80,75,72,68\n");

        // b. growth
        for (int p = 30_000; p <= 60_000; p += 1_000) {
            int least = leastFleet(3, perHost, p);
            need(least == 3 * p / 1_000, "peak " + p + ": the least fleet should be " + (3 * p / 1_000) + ", but " + least);
            need(least == pageFormula(p, perHost), "peak " + p + ": the page's expression should agree when peak / per_host is a whole number");
        }
        int differ = 0, tooLow = 0;
        for (int p = 30_000; p <= 60_000; p += 100) {
            int least = leastFleet(3, perHost, p);
            need(least == roundedFirst(p, perHost), "peak " + p + ": rounding the hosts up first should give the least fleet " + least + ", but " + roundedFirst(p, perHost));
            if (pageFormula(p, perHost) != least) {
                differ++;
                if (pageFormula(p, perHost) < least) tooLow++;
            }
        }
        need(differ == tooLow && differ > 0, "wherever the page's expression differs it should be too low, and it should differ somewhere");
        need(pageFormula(30_200, perHost) == 91 && leastFleet(3, perHost, 30_200) == 92, "peak 30,200: the page's expression gives 91, but 92 are needed");
        need(breakingZones(spread(91, 3), perHost, 30_200) == 1 && (91 - 31) * perHost == 30_000, "91 machines (31, 30, 30) should leave 60 after the 31-zone is lost, too few for 30,200");
        notes.append("growth: least fleet = 3 x peak / 1,000 at whole thousands; the page's expression is too low for " + tooLow + " of 301 peaks from 30,000 to 60,000 in steps of 100 (30,200: 91, needs 92)\n");

        // c. speed of removal
        int fleet = 200, floor = 150, look = 5;
        int maxSafe = 0;
        for (int rate = 1; rate <= 40; rate++) {
            boolean crossesFirst = blindFleet(fleet, rate, look) < floor;
            need(crossesFirst == (rate > 10), "rate " + rate + ": crossing the floor before the first look should hold exactly above 10 a minute");
            if (!crossesFirst) maxSafe = rate;
            int first = 0;
            while (blindFleet(fleet, rate, first) >= floor) first++;
            need(first == 50 / rate + 1 && first <= 51, "rate " + rate + ": the first minute below the floor should be " + (50 / rate + 1) + ", but " + first);
            for (int asked : new int[]{10, 50, 120, 200}) {
                int left = guardedFleet(fleet, rate, 60, floor, asked);
                need(left == 200 - Math.min(asked, 50) && left >= floor, "rate " + rate + ", asked " + asked + ": a tool that checks the floor should leave " + (200 - Math.min(asked, 50)) + ", but " + left);
            }
        }
        need(maxSafe == 10 && maxSafe == fleet * 25 / 100 / look, "the largest rate that cannot cross before the first look should be 10 (DR-093), but " + maxSafe);
        int minutes = 0;
        while (100 - 8 * minutes > 60) minutes++;
        need(minutes == 5, "from 100 hosts losing 8 a minute the 60 percent floor should be reached at minute 5 (DR-094), but " + minutes);
        int empty = 0;
        while (blindFleet(100, 8, empty) > 0) empty++;
        need(empty == 13, "without a floor the fleet should be empty at minute 13, but " + empty);
        notes.append("speed: largest rate that cannot cross the floor before the first look = " + maxSafe + " a minute; without a floor every rate crosses within 51 minutes; DR-094 floor reached at minute " + minutes + ", empty at minute " + empty + "\n");

        // d. tools that act at once
        TreeMap<Integer, Integer> atCheck = new TreeMap<>(), atAct = new TreeMap<>();
        walk(new int[3], new boolean[3], 200, false, 150, 50, atCheck);
        walk(new int[3], new boolean[3], 200, true, 150, 50, atAct);
        need(atCheck.equals(new TreeMap<>(Map.of(150, 18, 100, 36, 50, 36))), "deciding at the check: the final fleets should be {150=18, 100=36, 50=36}, but " + atCheck);
        need(atAct.equals(new TreeMap<>(Map.of(150, 90))), "re-checking at the act: every one of 90 interleavings should leave 150, but " + atAct);
        int broken = atCheck.get(100) + atCheck.get(50);
        need(broken == 72 && 200 - atCheck.firstKey() == 150, "72 of 90 interleavings should break the floor and 150 hosts can go");
        notes.append("tools at once: deciding at the check leaves " + atCheck + " of 90 interleavings; re-checking at the act leaves " + atAct + "\n");

        // e. a missing floor
        int[] commands = {10, 50, 120, 200};
        int[] validLeft = {190, 150, 150, 150};
        int defaultBreaks = 0, refuseBreaks = 0, refusedSafe = 0, cases = 0;
        for (int c = 0; c < commands.length; c++) {
            need(removeWith(200, commands[c], 150, false, false, 1) == validLeft[c], "a valid setting should leave " + validLeft[c] + " after removing " + commands[c]);
            for (int missingCase = 0; missingCase < 2; missingCase++) {               // 0 = missing, 1 = unreadable: both give no value
                int viaDefault = removeWith(200, commands[c], -1, true, false, 1);
                int viaRefuse = removeWith(200, commands[c], -1, true, true, 1);
                cases++;
                if (viaDefault < floor) defaultBreaks++;
                if (viaRefuse < floor) refuseBreaks++;
                if (viaRefuse == 200 && 200 - commands[c] >= floor) refusedSafe++;
            }
            cases++;                                                                  // the valid setting is the third case of each command
            need(validLeft[c] >= floor, "a valid setting should never break the floor");
        }
        need(cases == 12 && defaultBreaks == 4 && refuseBreaks == 0 && refusedSafe == 4, "a low default should break the floor in 4 of 12 cases, refusing in 0 and refusing 4 safe commands, but " + defaultBreaks + ", " + refuseBreaks + ", " + refusedSafe);
        notes.append("missing floor: a low default breaks it in " + defaultBreaks + " of " + cases + " cases; refusing in " + refuseBreaks + " and refuses " + refusedSafe + " safe commands\n");

        System.out.println("OK B-capacity-floor checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
