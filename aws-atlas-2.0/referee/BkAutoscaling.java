// V1 · 2026-12-22 23:04 CST
/*
 * B-autoscaling referee (layer 2). Standard library only, fixed seeds, no clock, no files, no network.
 *
 * What the page says: target tracking keeps one measure near a target: machines wanted = machines now x measure /
 * target, so 10 machines at 80 percent busy with a target of 50 want 10 x 80 / 50 = 16 (DR-103). From measuring to a
 * machine serving takes about 6 minutes, and load growing 10 percent a minute is 1.1^6 = 1.77 times larger when the new
 * machines arrive (DR-104), so the target has to leave headroom for that growth. The fleet should grow at once and
 * shrink only after a quiet spell (a cooldown), so that it does not flap between sizes; it also keeps a floor (at
 * least one machine in each zone, and no fewer than the quietest hour needs once a whole zone is gone) and a ceiling.
 * With 6,000 requests a second at the peak and 2,000 at night, a fleet kept at the peak size all day wastes two
 * thirds of the night. It breaks when the load jumps faster than machines start (schedule capacity before
 * it), when the measure lies (machines waiting on a slow dependency look idle), or when the ceiling is a quota that
 * was never raised.
 *
 * Model: one machine serves CAP = 100 requests a second at 100 percent busy; a machine ordered in minute t serves from
 * minute t + 6; the busy share is the load over CAP times the machines serving.
 *
 * Checks (every bound is derived before the first run; none is widened afterwards):
 *  1. The recipe. The page's recipe (machines now x measure / target, the measure taken exactly) gives 16 for the page's
 *     case, the same as the smallest fleet whose busy share is at or under the target found by search, and 16 machines
 *     carrying 800 requests a second are exactly at 50 percent. The recipe, the closed form ceil(100 load / (CAP x
 *     target)) and the search agree for the targets 30, 40, ... 90 and the loads 0, 137, 274, ... up to 12,000, whatever the number of
 *     machines now (1, 2, 7, 10, 64, 300): 4,312 comparisons. A fleet kept at the peak: 60 machines at 100 percent busy, 20 at night, idle 40 of 60,
 *     two thirds.
 *  2. Room for the lag. Ten percent a minute for six minutes is 1,771,561 / 1,000,000 by exact integer steps (the page's
 *     1.77 within 0.005). A fleet sized for the load of six minutes ago runs at target x 1.771561 busy: the largest
 *     whole-percent target for which that stays at or under 100 is floor(100 x 1,000,000 / 1,771,561) = 56. A ramp
 *     simulation (100,000 requests a second growing 10 percent a minute, minutes 0 to 120, the fleet serving in minute t
 *     sized for minute t - 6) agrees: no minute over 100 percent busy for targets 1 to 56, and every target 57 to 99 has
 *     overloaded minutes; targets 57 and 60 have exactly 115 (minutes 6 to 120). The busiest minute after the lag is
 *     within 0.0005 of target x 1.771561 / 100 (0.88578, 0.99207, 1.00979, 1.06294 for 50, 56, 57, 60).
 *  3. A step in the load, 2,000 to 6,000 requests a second at minute 0, target 50, a start-up lag of 6 minutes, minutes
 *     -6 to 30. The fleet at the start is 40 and 120 are wanted after the step. A controller that counts machines still
 *     starting orders 80 once and ends at 120. One that ignores them orders 80 in each of minutes 0 to 5 (480) and
 *     ends at 520, an overshoot of (6 - 1) x 80 = 400, and it holds 8,800 machine-minutes more over minutes 0 to 30
 *     (3,240 against 12,040). Both are short by 2,000 a second for 6 minutes: 2,000 x 60 x 6 = 720,000 requests. A
 *     controller told the step six minutes ahead orders in minute -6 and loses none (3,720 machine-minutes).
 *  4. Flapping. The number of direction changes (turning points) of a random permutation of n distinct values has mean
 *     2(n - 2)/3 and variance (16 n - 29)/90 for n >= 4: checked over every permutation of 4 to 8 (the variance formula
 *     fails at n = 3, where it is 2/9), then used for n = 240 minutes of wanted machine counts, 400 plus a seeded
 *     permutation of 0 to 239: without a cooldown the fleet follows the wanted count and flips 158.67 times on average; the
 *     run must lie within 6 sigma = 39.04 of that. With scale-out at once and scale-in only when 10 minutes have passed since the last change,
 *     scale-ins number at most ceil(240 / 10) = 24, so flips are at most 2 x 24 = 48, the fleet is never below the wanted
 *     count, and it flips less than half as often (at least 119.6 against at most 48) at the price of more
 *     machine-minutes. The broken variant, which also waits to scale out, falls short of the wanted count.
 *  5. A measure that lies. Offered 1,000 requests a second to machines that wait on a dependency that lets only 400
 *     through, at target 50: the busy share is that of 400 requests a second, so the fleet settles at ceil(400 / (CAP x
 *     0.5)) = 8 from 10 (it scales in while 600 requests a second fail, 60 percent) and from 2, and at the same 8 when
 *     100,000 a second are offered; the measure that counts the offered load wants 20.
 *  6. Floor and ceiling. For three zones, CAP = 100 and a quiet load of 0 to 3,000 requests a second in steps of 10,
 *     the smallest fleet of at least 3 whose even spread still carries the load after the biggest zone is lost equals
 *     max(3, ceil(ceil(load/CAP) x 3 / 2)): 30 for the page's 2,000, 3 for 0 to 200 (two machines of load, and three
 *     machines hold two after a zone is lost) and 5 for 201 to 300. At the peak of 6,000 a ceiling of 50
 *     drops 1,000 requests a second, the smallest ceiling that drops none is 60 (a fleet held at it is 100 percent
 *     busy, where the 50 percent target would hold it at half that), and the ceiling for the 50 percent target is 120.
 */
import java.util.Locale;
import java.util.Random;

public class BkAutoscaling {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-autoscaling " + why);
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

    static final int CAP = 100;
    static final int LAG = 6;

    static long ceilDiv(long a, long b) {
        return (a + b - 1) / b;
    }

    // closed form: the smallest M with 100 load <= target x CAP x M
    static long wanted(long load, int target) {
        return ceilDiv(100 * load, (long) CAP * target);
    }

    // the same by search
    static long wantedBySearch(long load, int target) {
        long m = 0;
        while (100 * load > (long) target * CAP * m) m++;
        return m;
    }

    // the page's recipe: machines now x measure / target, with the measure (busy share in percent) taken exactly
    static long wantedFromMeasure(long machinesNow, long load, int target) {
        long num = machinesNow * 100 * load;               // machines now x (100 load / (CAP machines now))
        long den = (long) CAP * machinesNow * target;      // divided by the target
        return ceilDiv(num, den);
    }

    // ---------- part 1: the recipe ----------
    static void partRecipe() {
        long load = 10L * CAP * 80 / 100;
        eq("1a the load of 10 machines at 80 percent busy", load, 800);
        eq("1b DR-103: the recipe for 10 machines at 80 percent, target 50", wantedFromMeasure(10, load, 50), 16);
        eq("1c the smallest fleet at or under the target, by search", wantedBySearch(load, 50), 16);
        eq("1d 16 machines are exactly at the target", 100 * load, (long) 50 * CAP * 16);
        long bad = 0, tried = 0;
        long[] machinesNow = {1, 2, 7, 10, 64, 300};
        for (int target = 30; target <= 90; target += 10) {
            for (long l = 0; l <= 12000; l += 137) {
                long viaSearch = wantedBySearch(l, target);
                tried++;
                if (wanted(l, target) != viaSearch) bad++;
                for (long m : machinesNow) {
                    tried++;
                    if (wantedFromMeasure(m, l, target) != viaSearch) bad++;
                }
            }
        }
        need(tried > 4000, "1e comparisons made: " + tried);
        eq("1f loads and fleets where the recipe, the closed form and the search differ", bad, 0);
        long peakFleet = wanted(6000, 100);
        long nightFleet = wanted(2000, 100);
        eq("1g machines at 100 percent busy for the peak", peakFleet, 60);
        eq("1h machines at 100 percent busy for the night", nightFleet, 20);
        eq("1i idle share of the peak-sized fleet at night is two thirds", (peakFleet - nightFleet) * 3, 2 * peakFleet);
        note("1. 10 machines at 80 percent, target 50: " + wantedFromMeasure(10, 800, 50) + " by the recipe, " + wantedBySearch(800, 50)
                + " by search; a fleet kept at the peak idles " + (peakFleet - nightFleet) + " of " + peakFleet + " at night");
    }

    // ---------- part 2: room for the lag ----------
    static int rampOverloadMinutes(int target, double[] busiestAfterLag) {
        final double start = 100000.0;
        int over = 0;
        double busiest = 0;
        for (int t = 0; t <= 120; t++) {
            double loadNow = start * Math.pow(1.1, t);
            int orderedAt = Math.max(0, t - LAG);               // the fleet serving now was sized LAG minutes ago
            double loadThen = start * Math.pow(1.1, orderedAt);
            long ready = (long) Math.ceil(loadThen * 100 / ((double) CAP * target));
            double busy = loadNow / ((double) CAP * ready);
            if (busy > 1) over++;
            if (t >= LAG) busiest = Math.max(busiest, busy);
        }
        busiestAfterLag[0] = busiest;
        return over;
    }

    static void partLag() {
        long growth = 1000000;
        for (int step = 0; step < LAG; step++) {
            eq("2a growth step " + step + " leaves no remainder", (growth * 11) % 10, 0);
            growth = growth * 11 / 10;
        }
        eq("2b DR-104: ten percent a minute for six minutes, in millionths", growth, 1771561);
        near("2c the page's 1.77", growth / 1e6, 1.77, 0.005);
        int byFormula = 0;
        for (int target = 1; target <= 100; target++) if (target * growth <= 100L * 1000000L) byFormula = target;
        eq("2d largest whole-percent target with room for the lag, by formula", byFormula, 56);

        int largestSafe = 0, safeAbove = 0, overloadedBelow = 0;
        double[] busiest = new double[1];
        for (int target = 1; target <= 99; target++) {
            int over = rampOverloadMinutes(target, busiest);
            if (over == 0 && target > largestSafe) largestSafe = target;
            if (over == 0 && target > 56) safeAbove++;
            if (over > 0 && target <= 56) overloadedBelow++;
        }
        eq("2e largest target with no overloaded minute, by simulation", largestSafe, byFormula);
        eq("2f targets above 56 with no overloaded minute", safeAbove, 0);
        eq("2g targets up to 56 with an overloaded minute", overloadedBelow, 0);
        int[] shown = {50, 56, 57, 60};
        int[] wantOver = {0, 0, 115, 115};
        for (int i = 0; i < shown.length; i++) {
            int over = rampOverloadMinutes(shown[i], busiest);
            eq("2h overloaded minutes at target " + shown[i], over, wantOver[i]);
            near("2i busiest minute after the lag at target " + shown[i], busiest[0], shown[i] / 100.0 * 1.771561, 0.0005);
        }
        note("2. growth over the lag " + f(growth / 1e6, 6) + "; the target must be at most 56; at 57 the fleet is overloaded in 115 of 121 minutes; at 50 its busiest minute is "
                + f(busiestOf(50), 5));
    }

    static double busiestOf(int target) {
        double[] b = new double[1];
        rampOverloadMinutes(target, b);
        return b[0];
    }

    // ---------- part 3: a step in the load ----------
    static final class Run {
        long finalFleet, ordered, shortfall, machineMinutes;
    }

    static long stepLoad(int minute) {
        return minute < 0 ? 2000 : 6000;
    }

    static Run stepRun(boolean countStarting, int lead) {
        final int from = -LAG, to = 30;
        long[] arrivals = new long[(to - from) + LAG + 2];
        long ready = wanted(2000, 50);
        long starting = 0;
        Run run = new Run();
        for (int t = from; t <= to; t++) {
            ready += arrivals[t - from];
            starting -= arrivals[t - from];
            long want = wanted(stepLoad(t + lead), 50);
            long have = countStarting ? ready + starting : ready;
            long order = Math.max(0, want - have);
            if (order > 0) {
                arrivals[t - from + LAG] += order;
                starting += order;
                run.ordered += order;
            }
            if (t >= 0) run.machineMinutes += ready;
            run.shortfall += Math.max(0, stepLoad(t) - (long) CAP * ready) * 60;
        }
        run.finalFleet = ready;
        return run;
    }

    static void partStep() {
        eq("3a fleet at the start", wanted(2000, 50), 40);
        eq("3b fleet wanted after the step", wanted(6000, 50), 120);
        Run aware = stepRun(true, 0);
        Run naive = stepRun(false, 0);
        Run scheduled = stepRun(true, LAG);
        eq("3c counting machines still starting: orders", aware.ordered, 80);
        eq("3d counting machines still starting: final fleet", aware.finalFleet, 120);
        eq("3e ignoring them: orders", naive.ordered, 480);
        eq("3f ignoring them: final fleet", naive.finalFleet, 520);
        eq("3g overshoot is (lag - 1) x 80", naive.finalFleet - aware.finalFleet, (LAG - 1) * 80);
        eq("3h machine-minutes 0 to 30, counting", aware.machineMinutes, 3240);
        eq("3i machine-minutes 0 to 30, ignoring", naive.machineMinutes, 12040);
        eq("3j the extra machine-minutes", naive.machineMinutes - aware.machineMinutes, 8800);
        eq("3k requests lost in the lag, counting", aware.shortfall, 720000);
        eq("3l requests lost in the lag, ignoring", naive.shortfall, 720000);
        eq("3m requests lost, capacity scheduled six minutes ahead", scheduled.shortfall, 0);
        eq("3n scheduled: final fleet", scheduled.finalFleet, 120);
        eq("3o scheduled: machine-minutes 0 to 30", scheduled.machineMinutes, 3720);
        note("3. step 2,000 to 6,000: counting the machines still starting ends at " + aware.finalFleet + ", ignoring them at " + naive.finalFleet
                + "; both lose " + aware.shortfall + " requests in the lag, scheduled ahead " + scheduled.shortfall);
    }

    // ---------- part 4: flapping ----------
    // direction changes in the sequence of non-zero changes
    static int flips(int[] fleet) {
        int count = 0, last = 0;
        for (int t = 1; t < fleet.length; t++) {
            int d = Integer.compare(fleet[t], fleet[t - 1]);
            if (d == 0) continue;
            if (last != 0 && d != last) count++;
            last = d;
        }
        return count;
    }

    static long permutations, sumTurns, sumTurnsSquared;

    static void permute(int[] a, int k) {
        if (k == a.length) {
            int turns = flips(a);
            permutations++;
            sumTurns += turns;
            sumTurnsSquared += (long) turns * turns;
            return;
        }
        for (int i = k; i < a.length; i++) {
            int tmp = a[k];
            a[k] = a[i];
            a[i] = tmp;
            permute(a, k + 1);
            tmp = a[k];
            a[k] = a[i];
            a[i] = tmp;
        }
    }

    // scale out at once; scale in only when the cooldown has passed since the last change; with slowOutToo the
    // cooldown also holds back scale-out (the broken variant)
    static int[] controller(int[] wantedNow, int cooldown, boolean slowOutToo, int[] scaleIns) {
        int[] fleet = new int[wantedNow.length];
        int size = wantedNow[0];
        int last = 0;
        int ins = 0;
        fleet[0] = size;
        for (int t = 1; t < wantedNow.length; t++) {
            boolean quiet = t - last >= cooldown;
            if (wantedNow[t] > size && (!slowOutToo || quiet)) {
                size = wantedNow[t];
                last = t;
            } else if (wantedNow[t] < size && quiet) {
                size = wantedNow[t];
                last = t;
                ins++;
            }
            fleet[t] = size;
        }
        scaleIns[0] = ins;
        return fleet;
    }

    static long total(int[] a) {
        long s = 0;
        for (int x : a) s += x;
        return s;
    }

    static long shortMinutes(int[] fleet, int[] wantedNow) {
        long s = 0;
        for (int t = 0; t < fleet.length; t++) if (fleet[t] < wantedNow[t]) s++;
        return s;
    }

    static void partFlapping() {
        for (int n = 4; n <= 8; n++) {
            permutations = 0;
            sumTurns = 0;
            sumTurnsSquared = 0;
            int[] a = new int[n];
            for (int i = 0; i < n; i++) a[i] = i;
            permute(a, 0);
            long factorial = 1;
            for (int i = 2; i <= n; i++) factorial *= i;
            eq("4a permutations of " + n, permutations, factorial);
            double mean = (double) sumTurns / permutations;
            double variance = (double) sumTurnsSquared / permutations - mean * mean;
            near("4b mean turning points for n = " + n, mean, 2.0 * (n - 2) / 3, 1e-9);
            near("4c variance of turning points for n = " + n, variance, (16.0 * n - 29) / 90, 1e-9);
        }

        final int minutes = 240;
        final int cooldown = 10;
        Random rnd = new Random(424242L);
        int[] order = new int[minutes];
        for (int i = 0; i < minutes; i++) order[i] = i;
        for (int i = minutes - 1; i > 0; i--) {
            int j = rnd.nextInt(i + 1);
            int tmp = order[i];
            order[i] = order[j];
            order[j] = tmp;
        }
        int[] wantedNow = new int[minutes];
        for (int t = 0; t < minutes; t++) wantedNow[t] = 400 + order[t];

        int flipsA = flips(wantedNow);
        double mean = 2.0 * (minutes - 2) / 3;
        double sigma = Math.sqrt((16.0 * minutes - 29) / 90);
        near("4d flips with no cooldown", flipsA, mean, 6 * sigma);

        int[] ins = new int[1];
        int[] fleetB = controller(wantedNow, cooldown, false, ins);
        int flipsB = flips(fleetB);
        eq("4e minutes the page's fleet is below the wanted count", shortMinutes(fleetB, wantedNow), 0);
        need(ins[0] <= ceilDiv(minutes, cooldown), "4f scale-ins are at most ceil(240 / 10) = 24: " + ins[0]);
        need(flipsB <= 2 * ceilDiv(minutes, cooldown), "4g flips are at most 2 x 24 = 48: " + flipsB);
        need(flipsA > 2 * flipsB, "4h without a cooldown the fleet flips more than twice as often: " + flipsA + " against " + flipsB);
        need(total(fleetB) > total(wantedNow), "4i the cooldown costs machine-minutes");

        int[] insC = new int[1];
        int[] fleetC = controller(wantedNow, cooldown, true, insC);
        need(shortMinutes(fleetC, wantedNow) > 0, "4j scaling out slowly leaves minutes below the wanted count");
        note("4. 240 minutes of noisy demand: following the wanted count flips " + flipsA + " times (expected " + f(mean, 1) + ", 6 sigma " + f(6 * sigma, 1)
                + "); scale out at once and in after 10 quiet minutes flips " + flipsB + " (at most 48) and costs "
                + f((double) total(fleetB) / total(wantedNow), 3) + " times the machine-minutes; also waiting to scale out leaves "
                + shortMinutes(fleetC, wantedNow) + " minutes short");
    }

    // ---------- part 5: a measure that lies ----------
    static long settle(long start, long offered, long dependencyLimit, int target) {
        long size = start;
        for (int round = 0; round < 100; round++) {
            long served = Math.min(offered, dependencyLimit);
            long next = wantedFromMeasure(size, served, target);
            if (next == size) return size;
            size = next;
        }
        return -1;
    }

    static void partLie() {
        eq("5a from 10 machines the fleet settles at", settle(10, 1000, 400, 50), 8);
        eq("5b from 2 machines it settles at", settle(2, 1000, 400, 50), 8);
        eq("5c with 100,000 requests a second offered it settles at the same", settle(2, 100000, 400, 50), 8);
        eq("5d the measure that counts the offered load wants", wanted(1000, 50), 20);
        need(settle(10, 1000, 400, 50) < 10, "5e the fleet scales in while requests are failing");
        eq("5f requests a second that fail", 1000 - Math.min(1000, 400), 600);
        eq("5g busy share of 8 machines serving 400, in percent", 100 * 400 / ((long) CAP * 8), 50);
        note("5. dependency passes 400 of 1,000 requests a second: the fleet settles at " + settle(10, 1000, 400, 50) + " machines, 600 a second fail, the offered load wants "
                + wanted(1000, 50));
    }

    // ---------- part 6: floor and ceiling ----------
    static long floorBySearch(long load, int zones) {
        long need = ceilDiv(load, CAP);
        long size = zones;
        while (true) {
            long biggest = ceilDiv(size, zones);
            if (size - biggest >= need) return size;
            size++;
        }
    }

    static long floorByFormula(long load, int zones) {
        long need = ceilDiv(load, CAP);
        return Math.max(zones, ceilDiv(need * zones, zones - 1));
    }

    static long servedWithCeiling(long load, int target, long ceiling) {
        long fleet = Math.min(wanted(load, target), ceiling);
        return Math.min(load, CAP * fleet);
    }

    static void partFloorCeiling() {
        long bad = 0, tried = 0;
        for (long load = 0; load <= 3000; load += 10) {
            tried++;
            if (floorBySearch(load, 3) != floorByFormula(load, 3)) bad++;
        }
        eq("6a quiet loads tried", tried, 301);
        eq("6b quiet loads where the search and the formula differ", bad, 0);
        eq("6c floor for the quiet hour of 2,000 requests a second", floorBySearch(2000, 3), 30);
        eq("6d floor for no load at all is one machine in each zone", floorBySearch(0, 3), 3);
        eq("6e floor for 100 requests a second", floorBySearch(100, 3), 3);
        eq("6f floor at 200 requests a second: two machines of load, three hold two after a zone is lost", floorBySearch(200, 3), 3);
        eq("6f2 floor at 201 requests a second: three machines of load need five", floorBySearch(201, 3), 5);
        eq("6f3 floor at 300 requests a second", floorBySearch(300, 3), 5);
        long peak = 6000;
        eq("6g a ceiling of 50 drops", peak - servedWithCeiling(peak, 50, 50), 1000);
        long smallest = 0;
        for (long ceiling = 1; ceiling <= 200; ceiling++) {
            if (servedWithCeiling(peak, 50, ceiling) == peak) {
                smallest = ceiling;
                break;
            }
        }
        eq("6h smallest ceiling that drops nothing", smallest, 60);
        eq("6i ceiling for the 50 percent target", wanted(peak, 50), 120);
        eq("6j busy share of the peak at the smallest ceiling, in percent: the target of 50 would hold it at half", 100 * peak / (CAP * smallest), 100);
        note("6. floor for a quiet hour of 2,000 requests a second over three zones: " + floorBySearch(2000, 3) + "; at the peak of 6,000 a ceiling under "
                + smallest + " drops requests and 120 are wanted for the 50 percent target");
    }

    public static void main(String[] args) {
        partRecipe();
        partLag();
        partStep();
        partFlapping();
        partLie();
        partFloorCeiling();
        System.out.println("OK B-autoscaling checks=" + checks);
        if (args.length > 0 && args[0].equals("show")) System.out.print(notes);
    }
}
