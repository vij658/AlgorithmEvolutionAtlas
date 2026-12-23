// V1 · 2026-12-22 22:57 CST
/*
 * B-stateless-fleet referee (layer 2). Standard library only, fixed seeds, no clock, no files, no network.
 *
 * What the page says: identical machines that keep nothing can be lost and replaced at will. A fleet of n machines
 * that needs k is up when at least k are up. At 99 percent each, 10 machines with 8 needed are up 99.989 percent of the
 * time (DR-110: 99.98861509), while 8 machines with all 8 needed give 92.3 percent (DR-111: 92.27446944), so keep
 * spare: plan n = k + 2 or more, and any one machine can be killed unnoticed. State goes to a shared store, at the cost
 * of a call per request. It breaks when a machine holds something after all, or when the machines share a flaw (one
 * image, one deploy) and fail together: the sum assumes independent failures.
 *
 * Model: every machine is up with probability a = 0.99 on its own; the fleet is up when at least k machines are up.
 * Two ways to the same number: every up-and-down pattern added up, and a recursion over the machines one by one; the
 * closed sum of binomial terms is a third.
 *
 * Checks (every bound is derived before the first run; none is widened afterwards):
 *  1. All 1,024 patterns of 10 machines: at least 8 up is 0.9998861509 (DR-110, tolerance 0.0001 percent; the page's
 *     99.989 is this rounded to three decimals, within 0.0005). All 256 patterns of 8: all up is 0.9227446944 (DR-111;
 *     the page's 92.3 within 0.05). The 8 with no spare are worse than one machine (0.9227 below 0.99); two spares
 *     are far above it. The enumeration, the recursion and the binomial sum agree to 1e-12.
 *  2. Spares for 8 needed, n = 8 to 13 (up to 8,192 patterns): the enumeration equals the binomial sum, and each
 *     spare cuts the unavailability by more than 20 times (the exact steps are 22.49, 30.18, 36.49, 41.77, 46.23).
 *  3. Kills. For 10 machines with 8 needed the fleet is up in 56 of 1,024 patterns (0, 1 or 2 down: 1 + 10 + 45); every
 *     one of the 10 single kills and all 45 double kills leave it up, all 120 triple kills take it down. With 8 needed
 *     of 8, none of the 8 single kills is survived.
 *  4. Spares for a bigger fleet, at 99 percent each and a target of 99.98 percent (0.9998). The smallest s with
 *     A(k + s, k) >= 0.9998, for k = 1 to 200: 1 for k = 1; 2 for 2 to 9; 3 for 10 to 26; 4 for 27 to 49; 5 for
 *     50 to 78; 6 for 79 to 111; 7 for 112 to 149; 8 for 150 to 190; 9 for 191 to 200. The recursion and the binomial
 *     sum give the same table; the closest any k comes to the target is 3.5e-7 (k = 112), far above rounding error.
 *     So k + 2 holds for 2 to 9 needed machines and not beyond.
 *  5. A big fleet by simulation. 100 machines with 98 needed: the exact chance is 0.9206267977 (the sum of the
 *     binomial terms for 0, 1 and 2 down), not the 0.99989 of the small fleet. 500,000 seeded ticks: the number of
 *     ticks with at least 98 up is within 6 sigma of 460,313.4, sigma = 191.145, bound 1,147.
 *  6. A flaw all machines share (probability 0.001, one bad image or deploy): the fleet is up when there is no flaw and
 *     at least 8 machines are up. The exact sum over all patterns, n = 8 to 13, equals (1 - 0.001) x A(n, 8) to 1e-12
 *     and stays under 0.999 for every n (0.9988862647 at n = 10, 0.9989999984 at n = 13); at n = 10 the unavailability is
 *     9.7826 times that of independent failures (tolerance 0.001).
 *  7. State. 100,000 sessions placed on 10 machines at random; a machine that dies takes with it every session whose
 *     only copy sat there. All state kept on the machines: each of the 10 kills loses 10,000 within 570 (6 sigma,
 *     sigma 94.868) and together exactly all 100,000. All state in a shared store: every kill loses 0. A store where
 *     2 percent of the sessions keep their only copy on a machine: the leaked sessions number 2,000 within 266 (6
 *     sigma, sigma 44.27), the ten kills together lose exactly those, and each kill loses 200 within 85 (6 sigma, sigma
 *     14.13): one leak is enough for a kill to cost something. 1,000,000 requests to a random machine with state kept
 *     on the machines: 100,000 find their session (6 sigma = 1,800).
 */
import java.util.Locale;
import java.util.Random;

public class BkStatelessFleet {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-stateless-fleet " + why);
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

    static final double UP = 0.99;

    // probability of exactly this set of machines being up (bit i set: machine i up)
    static double patternProb(int mask, int n, double a) {
        double p = 1;
        for (int i = 0; i < n; i++) p *= (((mask >> i) & 1) == 1) ? a : 1 - a;
        return p;
    }

    // method 1: add up every pattern
    static double upAtLeastEnum(int n, int k, double a) {
        double sum = 0;
        for (int mask = 0; mask < (1 << n); mask++) {
            if (Integer.bitCount(mask) >= k) sum += patternProb(mask, n, a);
        }
        return sum;
    }

    // with a flaw that reaches every machine at once, probability r
    static double upAtLeastEnumShared(int n, int k, double a, double r) {
        double sum = 0;
        for (int mask = 0; mask < (1 << n); mask++) {
            if (Integer.bitCount(mask) >= k) sum += (1 - r) * patternProb(mask, n, a);
        }
        return sum;                      // the patterns with the flaw are all down: they add nothing
    }

    // method 2: machine by machine, down[j] = chance that exactly j are down so far
    static double upAtLeastRecursion(int n, int k, double a) {
        double[] down = new double[n + 1];
        down[0] = 1;
        for (int i = 1; i <= n; i++) {
            for (int j = i; j >= 1; j--) down[j] = down[j] * a + down[j - 1] * (1 - a);
            down[0] *= a;
        }
        double p = 0;
        for (int j = 0; j <= n - k; j++) p += down[j];
        return p;
    }

    // method 3: sum of C(n, j) q^j a^(n-j) for j = 0 .. n - k
    static double upAtLeastSum(int n, int k, double a) {
        double q = 1 - a;
        double c = 1;
        double p = 0;
        for (int j = 0; j <= n - k; j++) {
            if (j > 0) c = c * (n - j + 1) / j;
            p += c * Math.pow(q, j) * Math.pow(a, n - j);
        }
        return p;
    }

    // ---------- part 1: the page's numbers ----------
    static void partPageNumbers() {
        double e10 = upAtLeastEnum(10, 8, UP);
        double e8 = upAtLeastEnum(8, 8, UP);
        double p = UP, q = 1 - UP;
        double drill110 = 100 * (Math.pow(p, 10) + 10 * Math.pow(p, 9) * q + 45 * Math.pow(p, 8) * q * q);
        near("1a DR-110, 8 of 10 up, percent", 100 * e10, 99.98861509, 0.0001);
        near("1b the drill's own sum", drill110, 100 * e10, 1e-9);
        near("1c the page's 99.989", 100 * e10, 99.989, 0.0005);
        near("1d DR-111, 8 of 8 up, percent", 100 * e8, 92.27446944, 0.0001);
        near("1e the page's 92.3", 100 * e8, 92.3, 0.05);
        near("1f the recursion agrees for 10 and 8", upAtLeastRecursion(10, 8, UP) + upAtLeastRecursion(8, 8, UP), e10 + e8, 1e-12);
        near("1g the binomial sum agrees for 10 and 8", upAtLeastSum(10, 8, UP) + upAtLeastSum(8, 8, UP), e10 + e8, 1e-12);
        need(e8 < UP, "1h eight with no spare are worse than one machine");
        need(e10 > UP, "1i two spares lift the fleet above one machine");
        need(1 - e10 < 0.0002, "1j the fleet with two spares is down less than 0.02 percent of the time");
        note("1. 8 of 10 up: " + f(e10, 10) + " (DR-110); 8 of 8 up: " + f(e8, 10) + " (DR-111)");
    }

    // ---------- part 2: each spare ----------
    static void partSpares() {
        double prevDown = -1;
        StringBuilder steps = new StringBuilder();
        for (int n = 8; n <= 13; n++) {
            double e = upAtLeastEnum(n, 8, UP);
            near("2a n = " + n + ": the enumeration equals the binomial sum", e, upAtLeastSum(n, 8, UP), 1e-12);
            double down = 1 - e;
            if (prevDown > 0) {
                need(prevDown / down > 20, "2b a spare cuts the unavailability by more than 20 times, n = " + n);
                steps.append(f(prevDown / down, 2)).append(' ');
            }
            prevDown = down;
        }
        note("2. each added spare cuts the unavailability of a fleet needing 8 by " + steps.toString().trim());
    }

    // ---------- part 3: killing machines ----------
    static void partKills() {
        int n = 10, k = 8;
        long[] killsOf = new long[n + 1];
        long[] stillUp = new long[n + 1];
        long upPatterns = 0;
        for (int down = 0; down < (1 << n); down++) {       // bit i set: machine i is killed
            int c = Integer.bitCount(down);
            killsOf[c]++;
            if (n - c >= k) {
                stillUp[c]++;
                upPatterns++;
            }
        }
        eq("3a patterns with the fleet up", upPatterns, 56);
        eq("3b single kills", killsOf[1], 10);
        eq("3c single kills survived", stillUp[1], 10);
        eq("3d double kills", killsOf[2], 45);
        eq("3e double kills survived", stillUp[2], 45);
        eq("3f triple kills", killsOf[3], 120);
        eq("3g triple kills survived", stillUp[3], 0);
        long single8 = 0;
        for (int m = 0; m < 8; m++) {                               // 8 machines, all 8 needed: kill each alone
            int up = ((1 << 8) - 1) & ~(1 << m);
            if (Integer.bitCount(up) >= 8) single8++;
        }
        eq("3h single kills survived with no spare", single8, 0);
        // the same count by the model: leave machine m out of the up set and ask the fleet
        long survivedByModel = 0;
        for (int m = 0; m < 10; m++) {
            int up = ((1 << 10) - 1) & ~(1 << m);
            if (Integer.bitCount(up) >= 8) survivedByModel++;
        }
        eq("3i killing each machine of 10 in turn leaves 8 or more", survivedByModel, 10);
        note("3. 10 machines, 8 needed: up in 56 of 1,024 patterns; every single and double kill is survived (10 and 45), no triple kill (0 of 120); with no spare no single kill is survived");
    }

    // ---------- part 4: spares as the fleet grows ----------
    static int sparesNeeded(int k, boolean byRecursion) {
        int s = 0;
        while (true) {
            double a = byRecursion ? upAtLeastRecursion(k + s, k, UP) : upAtLeastSum(k + s, k, UP);
            if (a >= 0.9998) return s;
            s++;
        }
    }

    static void partGrowth() {
        int[] lastK = {1, 9, 26, 49, 78, 111, 149, 190, 200};   // last k with s = 1, 2, ... 9
        long badRecursion = 0, badSum = 0;
        double maxDiff = 0;
        StringBuilder row = new StringBuilder();
        for (int k = 1; k <= 200; k++) {
            int want = 1;
            while (k > lastK[want - 1]) want++;
            int viaRecursion = sparesNeeded(k, true);
            int viaSum = sparesNeeded(k, false);
            if (viaRecursion != want) badRecursion++;
            if (viaSum != want) badSum++;
            maxDiff = Math.max(maxDiff, Math.abs(upAtLeastRecursion(k + want, k, UP) - upAtLeastSum(k + want, k, UP)));
            if (k == 1 || k == 8 || k == 16 || k == 64 || k == 128) row.append("k=").append(k).append(": ").append(viaRecursion).append("  ");
        }
        eq("4a values of k where the recursion's spares differ from the table", badRecursion, 0);
        eq("4b values of k where the binomial sum's spares differ from the table", badSum, 0);
        need(maxDiff < 1e-12, "4c the two methods agree to 1e-12 at every k: " + maxDiff);
        eq("4d two spares do for 8 needed", sparesNeeded(8, true), 2);
        eq("4e two spares do for 9 needed", sparesNeeded(9, true), 2);
        eq("4f three are needed for 10", sparesNeeded(10, true), 3);
        eq("4g five are needed for 64", sparesNeeded(64, true), 5);
        eq("4h seven are needed for 128", sparesNeeded(128, true), 7);
        need(upAtLeastRecursion(64 + 2, 64, UP) < 0.9998, "4i two spares leave 64 needed below the target");
        note("4. spares to reach 99.98 percent at 99 percent each: " + row.toString().trim() + "; two spares hold for 2 to 9 needed machines, not beyond");
    }

    // ---------- part 5: a big fleet by simulation ----------
    static void partBigFleet() {
        double exact = upAtLeastSum(100, 98, UP);
        near("5a the exact chance for 98 of 100", exact, 0.9206267977, 1e-9);
        near("5b the recursion agrees", upAtLeastRecursion(100, 98, UP), exact, 1e-12);
        need(exact < 0.93, "5c two spares leave a big fleet far below the small fleet's figure");
        final int ticks = 500000;
        Random rnd = new Random(20261223L);
        long upTicks = 0;
        for (int t = 0; t < ticks; t++) {
            int down = 0;
            for (int m = 0; m < 100; m++) if (rnd.nextInt(100) == 0) down++;
            if (down <= 2) upTicks++;
        }
        near("5d ticks with at least 98 of 100 up", upTicks, 460313.4, 1147);
        note("5. 98 of 100 needed: exact " + f(exact, 10) + "; simulated " + f((double) upTicks / ticks, 6) + " over " + ticks + " ticks");
    }

    // ---------- part 6: a flaw the machines share ----------
    static void partSharedFlaw() {
        double r = 0.001;
        boolean allUnder = true;
        double a10 = 0, a13 = 0;
        for (int n = 8; n <= 13; n++) {
            double shared = upAtLeastEnumShared(n, 8, UP, r);
            near("6a n = " + n + ": the sum over patterns equals (1 - r) x A", shared, (1 - r) * upAtLeastSum(n, 8, UP), 1e-12);
            if (!(shared < 1 - r)) allUnder = false;
            if (n == 10) a10 = shared;
            if (n == 13) a13 = shared;
        }
        need(allUnder, "6b no number of spares gets a fleet past 1 - r = 0.999");
        near("6c with the flaw, 10 machines", a10, 0.9988862647, 1e-9);
        near("6d with the flaw, 13 machines", a13, 0.9989999984, 1e-9);
        near("6e the flaw multiplies the unavailability of 10 by", (1 - a10) / (1 - upAtLeastEnum(10, 8, UP)), 9.7826, 0.001);
        note("6. a flaw all machines share (0.001): 10 machines " + f(a10, 10) + ", 13 machines " + f(a13, 10)
                + "; no number of spares gets past 0.999");
    }

    // ---------- part 7: where the state lives ----------
    // a session's copy sits on one machine (0..9) or in the shared store (10); a kill loses what sat on that machine
    static long lostByKilling(int[] where, int machine) {
        long lost = 0;
        for (int w : where) if (w == machine) lost++;
        return lost;
    }

    static void partState() {
        final int sessions = 100000;
        final int store = 10;
        Random place = new Random(5150L);
        int[] home = new int[sessions];
        for (int s = 0; s < sessions; s++) home[s] = place.nextInt(10);

        int[] local = home.clone();                          // all state on the machine that served the session
        int[] shared = new int[sessions];                    // all state in the shared store
        java.util.Arrays.fill(shared, store);
        Random leak = new Random(5152L);
        int[] leaky = new int[sessions];                     // 2 percent keep their only copy on the machine
        long leaked = 0;
        for (int s = 0; s < sessions; s++) {
            if (leak.nextInt(50) == 0) {
                leaky[s] = home[s];
                leaked++;
            } else {
                leaky[s] = store;
            }
        }

        long outsideLocal = 0, lostShared = 0, outsideLeaky = 0, sumLeaky = 0, sumLocal = 0;
        for (int m = 0; m < 10; m++) {
            long a = lostByKilling(local, m);
            long b = lostByKilling(shared, m);
            long c = lostByKilling(leaky, m);
            sumLocal += a;
            lostShared += b;
            sumLeaky += c;
            if (Math.abs(a - 10000.0) > 570) outsideLocal++;
            if (Math.abs(c - 200.0) > 85) outsideLeaky++;
        }
        eq("7a machines whose loss with state kept on it is outside 10,000 +/- 570", outsideLocal, 0);
        eq("7b every session is on some machine when state is kept on machines", sumLocal, sessions);
        eq("7c sessions lost over the ten kills with a shared store", lostShared, 0);
        near("7d sessions that keep their only copy on a machine, 2 percent", leaked, 2000, 266);
        eq("7e the ten kills together lose exactly the leaked sessions", sumLeaky, leaked);
        eq("7f machines whose loss with 2 percent leaked is outside 200 +/- 85", outsideLeaky, 0);
        need(sumLeaky > 0, "7g one leak is enough for a kill to be noticed");

        final int requests = 1000000;
        Random route = new Random(5151L);
        long foundLocal = 0;
        for (int i = 0; i < requests; i++) {
            int session = route.nextInt(sessions);
            int machine = route.nextInt(10);
            if (machine == home[session]) foundLocal++;
        }
        near("7h state on one machine, random routing: requests that find their session", foundLocal, 100000, 1800);
        note("7. kill one of 10 machines: state kept on the machines loses " + lostByKilling(local, 0) + " of 100,000 sessions, a shared store 0, and a store with 2 percent leaked "
                + lostByKilling(leaky, 0) + " (" + leaked + " leaked in all); random routing finds the session of only " + foundLocal + " of " + requests + " requests when state is local");
    }

    public static void main(String[] args) {
        partPageNumbers();
        partSpares();
        partKills();
        partGrowth();
        partBigFleet();
        partSharedFlaw();
        partState();
        System.out.println("OK B-stateless-fleet checks=" + checks);
        if (args.length > 0 && args[0].equals("show")) System.out.print(notes);
    }
}
