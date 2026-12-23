// V1 · 2026-12-22 18:19 CST
import java.util.*;

/*
 * Referee for B-static-stability: a fleet that holds spare capacity in advance, so that losing a zone needs no new machine, against a fleet that must create machines after the loss.
 * Model: a machine serves 100 requests a second; the peak is 1,200 a second (12 machines' worth); machines sit in zones, spread as evenly as possible; when a zone is lost the balancer
 * spreads the peak request by request over the machines that remain and a machine serves at most 100 (a second, explicit model that does not use the page's formula). A fleet survives
 * when every request is served after the loss of any one zone. Creating a machine is a call to a control plane that is busy or degraded; the numbers of that part are invented for the
 * check and the page does not state them: 100 creates a minute shared by all customers, a create that succeeds with chance a each minute it is tried, and 2 minutes for a created
 * machine to boot.
 * Not run, and why: the real control plane of any cloud, and whether the health check moves traffic on its own (B-health-check and B-game-day).
 * Bounds worked out before the first run (the run only confirms them):
 *  a. The limit. z zones at utilisation u (whole percent) survive a loss when u x z <= 100 x (z - 1): the greatest whole percent for z = 2, 3, 4, 5, 6, 7, 8 is 50, 66, 75, 80, 83, 85, 87.
 *     The page's "67 percent for three" is 66.67 rounded up: at 67 the survivors would face 67 x 3 / 2 = 100.5 percent (201 > 200), at 66 they face 99. In machines the limit is exact:
 *     12 busy of 18 gives 12 x 3 = 36 = 18 x 2, so the survivors are at exactly 100 percent.
 *  b. Fleets for a peak of 12. The least fleet with an even spread that survives the loss of any zone for z = 2 to 13 is 24, 18, 16, 15, 15, 14, 14, 14, 14, 14, 14, 13 (the page's 12 x 2,
 *     12 x 3 / 2 and 12 x 4 / 3 are 24, 18 and 16); one machine fewer fails in every case. For every whole peak from 1 to 200 and z = 2 to 8 the least fleet is ceil(peak x z / (z - 1))
 *     exactly (n - ceil(n / z) = floor(n x (z - 1) / z), and a whole peak is reached only when n x (z - 1) / z >= peak), so the page's formula needs no rounding of hosts first when the peak
 *     is counted in machines.
 *  c. The spare. Machines above the peak for z = 2 to 13: 12, 6, 4, 3, 3, 2, 2, 2, 2, 2, 2, 1, which never rises; 100, 50 and 33 percent of the peak for two, three and four zones
 *     (12 x 1 = 12, 6 x 2 = 12, 4 x 3 = 12).
 *  d. Placement. All placements of identical machines in labelled zones: 18 machines in 3 zones are C(20, 2) = 190 placements and only (6, 6, 6) survives (a zone of 7 leaves 11); 17 in 3 zones
 *     are 171 placements and none survives; 24 in 2 zones are 25 and only (12, 12) survives; 16 in 4 zones are C(19, 3) = 969 and only (4, 4, 4, 4) survives.
 *  e. The second model. For z = 2, 3, 4 and 12 to 30 machines, the request-by-request balancer serves all 1,200 after every zone loss exactly when n - (largest zone) >= 12. Served after the
 *     loss: 12 machines in 3 zones (4, 4, 4) leave 8 and serve 800 of 1,200 (66.67 percent); 17 machines (6, 6, 5) serve 1,100 when a 6 is lost and 1,200 when the 5 is; 18 and 24 serve 1,200.
 *  f. A fleet that must create. Machines to create after the worst loss: 12 machines over 2, 3, 4 zones need 6, 4, 3 creates; the fleets of 24, 18, 16 need 0. If 100 creates a minute are
 *     shared and C customers each need 4, the last waits ceil(4C / 100) minutes: C = 1, 25, 26, 1,000, 10,000 give 1, 1, 2, 40, 400; the static fleet waits 0 for any C. If each create is tried
 *     once a minute and succeeds with chance a, restoring 4 machines takes 2 + the largest of 4 geometric waits; the mean of the largest is the sum over k = 1 to 4 of
 *     (-1)^(k+1) x C(4, k) / (1 - (1 - a)^k): 1 for a = 1 (so even a healthy plane leaves the reactive fleet short for 3 minutes), 368 / 105 = 3.50476 for a = 1/2, 20.2734 for a = 1/10.
 *     That agrees with the sum over the exact distribution to 1e-9, and a seeded run of 400,000 trials stays within 6 sd / sqrt(N) of it (sd from the exact distribution). The chance that the
 *     largest wait is at most 8 minutes (restored within 10 minutes of the loss) is (1 - (1 - a)^8)^4: 0.9845 for a = 1/2, 0.1052 for a = 1/10; the seeded frequency stays within
 *     6 x sqrt(p x (1 - p) / N) of it.
 *  g. Growth. The 18-machine fleet in 3 zones holds a real peak up to 12 machines' worth and no more: at 13 it serves 1,200 of 1,300 (92.3 percent) after a loss; the greatest peak it survives
 *     is 12, which is 12 / 18 = 66.67 percent of the fleet.
 */
public class BkStaticStability {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-static-stability " + why);
            System.exit(1);
        }
    }

    static int sum(int[] a) { int s = 0; for (int x : a) s += x; return s; }

    static int[] spread(int n, int z) {
        int[] s = new int[z];
        for (int i = 0; i < z; i++) s[i] = n / z + (i < n % z ? 1 : 0);
        return s;
    }

    /** True when the loss of any one zone leaves at least `peak` machines. */
    static boolean survivesEveryZoneLoss(int[] zones, int peak) {
        int n = sum(zones);
        for (int s : zones) if (n - s < peak) return false;
        return true;
    }

    static int leastFleet(int z, int peak) {
        for (int n = 1; n <= 100_000; n++) if (survivesEveryZoneLoss(spread(n, z), peak)) return n;
        return -1;
    }

    static int ceilDiv(long a, long b) { return (int) ((a + b - 1) / b); }

    /** Requests served when `load` requests go one by one round the `healthy` machines and each serves at most `cap`. */
    static long served(int healthy, int load, int cap) {
        if (healthy <= 0) return 0;
        int[] got = new int[healthy];
        for (int k = 0; k < load; k++) got[k % healthy]++;
        long total = 0;
        for (int g : got) total += Math.min(g, cap);
        return total;
    }

    /** All placements of `remaining` identical machines into the zones from index `at`; returns {placements, placements that survive}. */
    static long[] placements(int remaining, int at, int[] cur, int peak) {
        if (at == cur.length - 1) {
            cur[at] = remaining;
            return new long[]{1, survivesEveryZoneLoss(cur, peak) ? 1 : 0};
        }
        long total = 0, good = 0;
        for (int k = 0; k <= remaining; k++) {
            cur[at] = k;
            long[] r = placements(remaining - k, at + 1, cur, peak);
            total += r[0];
            good += r[1];
        }
        return new long[]{total, good};
    }

    static long choose(int n, int k) {
        long c = 1;
        for (int i = 1; i <= k; i++) c = c * (n - k + i) / i;
        return c;
    }

    /** Mean of the largest of n independent geometric waits (minutes to the first success, success chance a each minute), by inclusion and exclusion. */
    static double meanOfLargest(int n, double a) {
        double sum = 0;
        for (int k = 1; k <= n; k++) sum += (k % 2 == 1 ? 1 : -1) * (double) choose(n, k) / (1 - Math.pow(1 - a, k));
        return sum;
    }

    /** Mean and variance of the largest of n geometric waits from the exact distribution, summed to t = limit. */
    static double[] exactMeanVariance(int n, double a, int limit) {
        double q = 1 - a, mean = 0, second = 0, prev = 0;
        for (int t = 1; t <= limit; t++) {
            double cdf = Math.pow(1 - Math.pow(q, t), n);
            double p = cdf - prev;
            mean += t * p;
            second += (double) t * t * p;
            prev = cdf;
        }
        return new double[]{mean, second - mean * mean};
    }

    static int minutesToServe(long customers, long createsEach, long perMinute) {
        long remaining = customers * createsEach;
        int minutes = 0;
        while (remaining > 0) { remaining -= perMinute; minutes++; }
        return minutes;
    }

    public static void main(String[] args) {
        // a. the limit
        int[] zonesList = {2, 3, 4, 5, 6, 7, 8};
        int[] greatest = {50, 66, 75, 80, 83, 85, 87};
        for (int i = 0; i < zonesList.length; i++) {
            int z = zonesList[i], best = -1;
            for (int u = 0; u <= 100; u++) if (u * z <= 100 * (z - 1)) best = u;
            need(best == greatest[i], z + " zones: the greatest whole percent that survives a zone loss should be " + greatest[i] + ", but " + best);
            need((best + 1) * z > 100 * (z - 1), z + " zones: one percent more should fail");
        }
        need(67 * 3 > 100 * 2 && 66 * 3 <= 100 * 2 && 67 * 3 * 10 / 2 == 1_005 && 66 * 3 * 10 / 2 == 990, "at 67 percent three zones should leave the survivors at 100.5 percent, at 66 percent at 99");
        need(12 * 3 == 18 * 2, "12 busy machines of 18 should leave the survivors of three zones at exactly 100 percent");
        notes.append("limit: the greatest whole percent for 2 to 8 zones is " + Arrays.toString(greatest) + "; the page's 67 for three zones would leave the survivors at 100.5\n");

        // b. fleets for a peak of 12
        int[] wantFleet = {24, 18, 16, 15, 15, 14, 14, 14, 14, 14, 14, 13};
        int[] extra = new int[12];
        for (int z = 2; z <= 13; z++) {
            int n = leastFleet(z, 12);
            need(n == wantFleet[z - 2], z + " zones: the least fleet for a peak of 12 should be " + wantFleet[z - 2] + ", but " + n);
            need(n == ceilDiv(12L * z, z - 1), z + " zones: the least fleet should be ceil(12 x z / (z - 1))");
            need(!survivesEveryZoneLoss(spread(n - 1, z), 12), z + " zones: one machine fewer should fail");
            extra[z - 2] = n - 12;
        }
        need(12 * 2 == 24 && 12 * 3 / 2 == 18 && 12 * 4 / 3 == 16, "the page's 12 x 2, 12 x 3 / 2 and 12 x 4 / 3 should be 24, 18 and 16");
        long sweep = 0;
        for (int peak = 1; peak <= 200; peak++) {
            for (int z = 2; z <= 8; z++) {
                int n = leastFleet(z, peak);
                need(n == ceilDiv((long) peak * z, z - 1), "peak " + peak + ", " + z + " zones: the least fleet should be ceil(peak x z / (z - 1)), but " + n);
                need(!survivesEveryZoneLoss(spread(n - 1, z), peak), "peak " + peak + ", " + z + " zones: one machine fewer should fail");
                sweep++;
            }
        }
        notes.append("fleets for a peak of 12 over 2 to 13 zones: " + Arrays.toString(wantFleet) + "; the formula held for " + sweep + " peak and zone pairs\n");

        // c. the spare
        need(Arrays.equals(extra, new int[]{12, 6, 4, 3, 3, 2, 2, 2, 2, 2, 2, 1}), "the spare machines should be 12, 6, 4, 3, 3, 2, 2, 2, 2, 2, 2, 1, but " + Arrays.toString(extra));
        for (int i = 1; i < extra.length; i++) need(extra[i] <= extra[i - 1], "more zones should never need more spare");
        need(extra[0] * 1 == 12 && extra[1] * 2 == 12 && extra[2] * 3 == 12, "the spare should be 100, 50 and 33 percent of the peak for two, three and four zones");

        // d. placement
        long[] p18 = placements(18, 0, new int[3], 12), p17 = placements(17, 0, new int[3], 12), p24 = placements(24, 0, new int[2], 12), p16 = placements(16, 0, new int[4], 12);
        need(p18[0] == 190 && p18[0] == choose(20, 2) && p18[1] == 1, "18 machines in 3 zones should be 190 placements with 1 surviving, but " + p18[0] + " and " + p18[1]);
        need(p17[0] == 171 && p17[0] == choose(19, 2) && p17[1] == 0, "17 machines in 3 zones should be 171 placements with none surviving, but " + p17[0] + " and " + p17[1]);
        need(p24[0] == 25 && p24[1] == 1, "24 machines in 2 zones should be 25 placements with 1 surviving, but " + p24[0] + " and " + p24[1]);
        need(p16[0] == 969 && p16[0] == choose(19, 3) && p16[1] == 1, "16 machines in 4 zones should be 969 placements with 1 surviving, but " + p16[0] + " and " + p16[1]);
        notes.append("placements: 18 in 3 zones " + p18[1] + " of " + p18[0] + " survive; 17 in 3 zones " + p17[1] + " of " + p17[0] + "\n");

        // e. the second model
        for (int z = 2; z <= 4; z++) {
            for (int n = 12; n <= 30; n++) {
                int[] zones = spread(n, z);
                boolean everyLossServed = true;
                for (int lost = 0; lost < z; lost++) if (served(n - zones[lost], 1_200, 100) != 1_200) everyLossServed = false;
                need(everyLossServed == survivesEveryZoneLoss(zones, 12), z + " zones, " + n + " machines: the request-by-request balancer and the machine count should agree");
            }
        }
        need(served(8, 1_200, 100) == 800 && served(11, 1_200, 100) == 1_100 && served(12, 1_200, 100) == 1_200, "8, 11 and 12 machines should serve 800, 1,100 and 1,200 of 1,200");
        need(spread(12, 3)[0] == 4 && served(12 - 4, 1_200, 100) == 800, "12 machines in three zones should serve 800 after a loss");
        int[] z17 = spread(17, 3);
        need(Arrays.equals(z17, new int[]{6, 6, 5}) && served(17 - 6, 1_200, 100) == 1_100 && served(17 - 5, 1_200, 100) == 1_200, "17 machines (6, 6, 5) should serve 1,100 when a 6 is lost and 1,200 when the 5 is");
        need(served(18 - 6, 1_200, 100) == 1_200 && served(24 - 12, 1_200, 100) == 1_200, "18 in three zones and 24 in two should serve everything after a loss");

        // f. a fleet that must create
        int[] reactive = {12, 12, 12}, reactiveZones = {2, 3, 4}, creates = {6, 4, 3}, staticFleet = {24, 18, 16};
        for (int i = 0; i < 3; i++) {
            int[] r = spread(reactive[i], reactiveZones[i]), s = spread(staticFleet[i], reactiveZones[i]);
            int shortR = 0, shortS = 0;
            for (int lost : r) shortR = Math.max(shortR, 12 - (sum(r) - lost));
            for (int lost : s) shortS = Math.max(shortS, 12 - (sum(s) - lost));
            need(shortR == creates[i] && shortS == 0, reactiveZones[i] + " zones: the reactive fleet should need " + creates[i] + " creates and the static one 0, but " + shortR + " and " + shortS);
        }
        long[] customers = {1, 25, 26, 1_000, 10_000};
        int[] waits = {1, 1, 2, 40, 400};
        for (int i = 0; i < customers.length; i++) {
            int w = minutesToServe(customers[i], 4, 100);
            need(w == waits[i] && w == ceilDiv(4 * customers[i], 100), customers[i] + " customers: the last should wait " + waits[i] + " minutes, but " + w);
            need(minutesToServe(customers[i], 0, 100) == 0, customers[i] + " customers: the static fleet should wait 0 minutes");
        }
        need(Math.abs(meanOfLargest(4, 1.0) - 1.0) < 1e-12, "with a = 1 the largest wait should average 1 minute");
        need(Math.abs(meanOfLargest(4, 0.5) - 368.0 / 105) < 1e-12, "with a = 1/2 the largest wait should average 368 / 105 minutes");
        need(Math.abs(meanOfLargest(4, 0.1) - 20.2734) < 5e-5, "with a = 1/10 the largest wait should average about 20.2734 minutes");
        double[] chances = {0.5, 0.1};
        double[] hand = {0.9845, 0.1052};
        int trials = 400_000;
        for (int i = 0; i < chances.length; i++) {
            double a = chances[i], q = 1 - a;
            double closed = meanOfLargest(4, a);
            double[] exact = exactMeanVariance(4, a, 600);
            need(Math.abs(exact[0] - closed) < 1e-9, "a = " + a + ": the exact distribution should give mean " + closed + ", but " + exact[0]);
            SplittableRandom rnd = new SplittableRandom(20261222L + i);
            double total = 0;
            int within8 = 0;
            for (int t = 0; t < trials; t++) {
                int largest = 0;
                for (int m = 0; m < 4; m++) {
                    int wait = 1;
                    while (rnd.nextDouble() >= a) wait++;
                    largest = Math.max(largest, wait);
                }
                total += largest;
                if (largest <= 8) within8++;
            }
            double meanBound = 6 * Math.sqrt(exact[1] / trials), mean = total / trials;
            need(Math.abs(mean - closed) <= meanBound, "a = " + a + ": the seeded mean " + mean + " should be within " + meanBound + " of " + closed);
            double p8 = Math.pow(1 - Math.pow(q, 8), 4), freqBound = 6 * Math.sqrt(p8 * (1 - p8) / trials);
            need(Math.abs(p8 - hand[i]) < 5e-5, "a = " + a + ": the chance of restoring within 10 minutes should be " + hand[i] + ", but " + p8);
            need(Math.abs(within8 / (double) trials - p8) <= freqBound, "a = " + a + ": the seeded frequency " + within8 / (double) trials + " should be within " + freqBound + " of " + p8);
            notes.append("retry with a = " + a + ": the largest of 4 waits averages " + String.format(Locale.ROOT, "%.4f", closed) + " (seeded " + String.format(Locale.ROOT, "%.4f", mean) + "), restored within 10 minutes with chance " + String.format(Locale.ROOT, "%.4f", p8) + "\n");
        }
        notes.append("creates: 12 machines over 2, 3, 4 zones need 6, 4, 3; the last of 1,000 customers waits 40 minutes; the static fleet waits 0\n");

        // g. growth
        int[] fleet18 = spread(18, 3);
        for (int peakNow = 8; peakNow <= 18; peakNow++) {
            long servedNow = served(18 - fleet18[0], peakNow * 100, 100);
            need((servedNow == peakNow * 100L) == (peakNow <= 12), "a peak of " + peakNow + " machines' worth should survive a zone loss exactly when it is at most 12");
        }
        need(served(12, 1_300, 100) == 1_200 && 1_200 * 1_000 / 1_300 == 923 && 12 * 10_000 / 18 == 6_666, "at a peak of 13 the 18-machine fleet should serve 1,200 of 1,300 (92.3 percent) after a loss");

        System.out.println("OK B-static-stability checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
