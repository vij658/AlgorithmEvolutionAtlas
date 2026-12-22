// V1 · 2026-12-22 17:50 CST
import java.util.*;

/*
 * Referee for B-multi-region: a copy of the data in a second Region that lags, what is lost when the home Region is lost, what it costs
 * to wait for the copy, and what happens when both Regions take writes.
 * Model: time in whole milliseconds. The home Region takes a write and acknowledges it at once; the copy reaches the second Region some
 * time later; the home Region is lost at a chosen millisecond T. A write is lost when it was acknowledged at or before T and its copy
 * arrives after T. Not run: the recovery ladder (a block of layer 6), the control plane (F006), whether a standby was ever exercised and
 * how fast people really move: none of these is code-decidable. Conflict handling is BkConflictResolution, routing is BkGlobalRouting.
 * Bounds worked out before the first run (the run only confirms them):
 *  a. Steady traffic: a write every 2 ms (500 a second), every copy arriving exactly 1,000 ms later. The writes that can be lost at T
 *     are those at T - 999 to T: exactly 500 of them at every T from 1,000 to 9,999 (rate x lag = 500 x 1 s, DR-159). The second Region
 *     holds exactly the writes up to T - 1,000, floor((T - 1,000) / 2) + 1 of them: the ledger as it stood 1 s before, a prefix.
 *  b. Bursts: a write every millisecond for 1,000 ms, then nothing for 1,000 ms (500 a second on average, 1,000 at the peak), copies
 *     arriving 1,000 ms later. At phase phi of the 2,000 ms cycle the loss is phi + 1 for phi = 0 to 999 and 1,999 - phi for phi = 1,000
 *     to 1,999: from 0 (at the end of the quiet half) to 1,000 (at the end of the burst), and over one cycle 500,500 + 499,500 =
 *     1,000,000, so exactly 500 on average: the average rate x the lag (Little's law), while the worst case is the peak rate x the lag.
 *  c. A copy that takes a random time: writes every 2 ms, each copy taking a whole number of ms drawn uniformly from 500 to 1,500
 *     (mean 1,000 ms). The write u ms before T is lost with chance P(D > u): 1 for u = 0, 2, ..., 498 (250 writes) and (1,500 - u) / 1,001
 *     for u = 500, 502, ..., 1,498, whose numerators are 1,000, 998, ..., 2. Mean loss = 250 + 250,500 / 1,001 = 500.2498; variance
 *     = 250,500 / 1,001 - 4 x 41,791,750 / 1,002,001 = 83.4166 (a sum of Bernoulli variances), sd 9.133. 500 loss times 2,000 ms apart
 *     use disjoint sets of writes: each count lies within 6 sd = 54.8 of the mean and their average within 6 x 9.133 / sqrt(500) = 2.45.
 *  d. Waiting for the other Region: the round trip is 2 x 16,000 km / 200,000 km a second = 0.16 s = 160 ms (DR-114); the copy reaches
 *     the other Region 80 ms after the write and the acknowledgement 160 ms after it. Writes every 2 ms: at every T from 1,000 to 9,999
 *     0 acknowledged writes are lost; 80 writes are waiting for their acknowledgement (rate x round trip = 500 x 0.16); of them 40 are
 *     already in the second Region and unacknowledged (a client that retries needs an idempotent write, B-idempotent-consumer) and 40
 *     are in the home Region only. The same 80 ms copy without the wait loses 40 acknowledged writes (500 x 0.08).
 *  e. Both Regions take writes: 1,000 items, each Region writes each item as a Poisson process of 0.01 a second, the copy lag is 1 s.
 *     A conflict is a pair of writes to one item, taken in different Regions less than 1 s apart. Over 10,000 s the expected number is
 *     1,000 x 0.01 x 0.01 x (2 x 1 x 10,000 - 1) = 1,999.9 (0.2 a second); the variance is about the mean x (1 + 2 x 0.01 x 1 + 2 x 0.01 x 1)
 *     = 1.04 x the mean (edge effects only lower it), sd 45.6, so the seeded count lies within 6 sd = 273.6 of 1,999.9. If every item takes
 *     all its writes in one home Region the same writes give exactly 0 conflicts.
 * Left out: the bill for copied data (M06) and the doubling of operations.
 */
public class BkMultiRegion {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-multi-region " + why);
            System.exit(1);
        }
    }

    /** Writes acknowledged at or before T whose copy arrives after T. */
    static int lost(int[] ackAt, int[] copyAt, int t) {
        int n = 0;
        for (int i = 0; i < ackAt.length; i++) if (ackAt[i] <= t && copyAt[i] > t) n++;
        return n;
    }

    /** Writes that have arrived by T and are not yet acknowledged. */
    static int waiting(int[] writeAt, int[] ackAt, int t) {
        int n = 0;
        for (int i = 0; i < writeAt.length; i++) if (writeAt[i] <= t && ackAt[i] > t) n++;
        return n;
    }

    /** Writes whose copy has arrived by T but whose acknowledgement has not. */
    static int copiedNotAcked(int[] ackAt, int[] copyAt, int t) {
        int n = 0;
        for (int i = 0; i < ackAt.length; i++) if (copyAt[i] <= t && ackAt[i] > t) n++;
        return n;
    }

    /** True when no write that reached the second Region comes after one that did not (among the writes taken by T). */
    static boolean survivorsArePrefix(int[] writeAt, int[] copyAt, int t) {
        boolean gap = false;
        for (int i = 0; i < writeAt.length && writeAt[i] <= t; i++) {
            if (copyAt[i] > t) gap = true;
            else if (gap) return false;
        }
        return true;
    }

    /** Pairs of writes to one item taken in different Regions less than lag seconds apart; t is sorted ascending. */
    static long conflicts(double[] t, int[] region, int n, double lag) {
        long pairs = 0;
        int lo = 0;
        int[] inWindow = new int[2];
        for (int i = 0; i < n; i++) {
            while (lo < i && t[lo] <= t[i] - lag) { inWindow[region[lo]]--; lo++; }
            pairs += inWindow[1 - region[i]];
            inWindow[region[i]]++;
        }
        return pairs;
    }

    /** Merges two sorted lists of write times into one sorted list, tagging each write with the Region (0 or 1) that took it. */
    static int merge(double[] a, int na, double[] b, int nb, double[] t, int[] region) {
        int i = 0, j = 0, n = 0;
        while (i < na || j < nb) {
            if (j >= nb || (i < na && a[i] <= b[j])) { t[n] = a[i++]; region[n++] = 0; }
            else { t[n] = b[j++]; region[n++] = 1; }
        }
        return n;
    }

    static int poisson(SplittableRandom rnd, double rate, double horizon, double[] out) {
        int n = 0;
        double t = 0;
        while (true) {
            t += -Math.log(1.0 - rnd.nextDouble()) / rate;
            if (t > horizon) return n;
            out[n++] = t;
        }
    }

    public static void main(String[] args) {
        // a. steady traffic
        int stepMs = 2, lagMs = 1_000, steadyN = 5_000;
        int ratePerSecond = 1_000 / stepMs;
        int[] w = new int[steadyN], copy = new int[steadyN];
        for (int i = 0; i < steadyN; i++) { w[i] = stepMs * i; copy[i] = w[i] + lagMs; }
        int lo = Integer.MAX_VALUE, hi = 0;
        long sum = 0;
        for (int t = 1_000; t <= 9_999; t++) {
            int l = lost(w, copy, t);
            need(l == 500, "steady traffic, loss time " + t + ": 500 writes should be lost, but " + l);
            int kept = 0;
            for (int i = 0; i < steadyN; i++) if (copy[i] <= t) kept++;
            need(kept == (t - 1_000) / 2 + 1, "steady traffic, loss time " + t + ": the second Region should hold " + ((t - 1_000) / 2 + 1) + " writes, but " + kept);
            need(survivorsArePrefix(w, copy, t), "steady traffic, loss time " + t + ": the second Region should hold a prefix of the writes");
            lo = Math.min(lo, l);
            hi = Math.max(hi, l);
            sum += l;
        }
        need(lo == hi && sum == 500L * 9_000, "steady traffic: the loss should be exactly 500 whenever it happens");
        need(lo == ratePerSecond * lagMs / 1_000, "writes lost should be rate x lag = " + ratePerSecond + " x 1 (DR-159), but " + lo);
        notes.append("steady " + ratePerSecond + " a second, lag 1 s: " + lo + " to " + hi + " writes lost at every loss time; the second Region holds the ledger as of 1 s before\n");

        // b. bursts
        int[] bw = new int[4_000];
        int bn = 0;
        for (int t = 0; t < 8_000; t++) if (t % 2_000 < 1_000) bw[bn++] = t;
        need(bn == 4_000, "four cycles of 1,000 writes");
        int[] bcopy = new int[bn];
        for (int i = 0; i < bn; i++) bcopy[i] = bw[i] + 1_000;
        int bmin = Integer.MAX_VALUE, bmax = 0;
        long bsum = 0;
        for (int t = 2_000; t < 8_000; t++) {
            int phi = t % 2_000;
            int expected = phi < 1_000 ? phi + 1 : 1_999 - phi;
            int l = lost(bw, bcopy, t);
            need(l == expected, "burst traffic, loss time " + t + " (phase " + phi + "): " + expected + " writes should be lost, but " + l);
            if (t >= 4_000 && t < 6_000) { bmin = Math.min(bmin, l); bmax = Math.max(bmax, l); bsum += l; }
        }
        need(bmin == 0 && bmax == 1_000 && bsum == 1_000_000L, "over one cycle the loss should range from 0 to 1,000 with a total of 1,000,000, but " + bmin + ", " + bmax + ", " + bsum);
        need(bsum / 2_000 == 500 && bmax == 1_000_000 / 1_000, "the average loss should be the average rate x lag = 500 and the worst the peak rate x lag = 1,000");
        notes.append("bursts (average 500 a second, peak 1,000, lag 1 s): loss " + bmin + " to " + bmax + ", mean " + bsum / 2_000.0 + "\n");

        // c. a copy that takes a random time
        double mean = 250 + 250_500.0 / 1_001;
        double variance = 250_500.0 / 1_001 - 4 * 41_791_750.0 / 1_002_001.0;
        double sd = Math.sqrt(variance);
        need(Math.abs(mean - 500.2498) < 1e-4 && Math.abs(variance - 83.4166) < 1e-3 && Math.abs(sd - 9.133) < 1e-3, "the derived mean 500.2498, variance 83.4166 and sd 9.133 should come out, but " + mean + ", " + variance + ", " + sd);
        double directMean = 0, directVar = 0;
        for (int j = 0; j < 750; j++) {                        // the write 2j ms before the loss time
            int u = 2 * j;
            double p = u < 500 ? 1.0 : (1_500 - u) / 1_001.0;
            directMean += p;
            directVar += p * (1 - p);
        }
        need(Math.abs(directMean - mean) < 1e-9 && Math.abs(directVar - variance) < 1e-9, "summing the chances write by write should give the same mean and variance");
        SplittableRandom rnd = new SplittableRandom(20261222L);
        int windows = 500;
        double total = 0;
        int cmin = Integer.MAX_VALUE, cmax = 0;
        for (int m = 0; m < windows; m++) {
            int t = 2_000 * m + 1_500;
            int[] ww = new int[750], cc = new int[750];
            for (int j = 0; j < 750; j++) {
                ww[j] = t - 2 * j;
                cc[j] = ww[j] + 500 + rnd.nextInt(1_001);
            }
            int l = lost(ww, cc, t);
            need(Math.abs(l - mean) <= 6 * sd, "window " + m + ": " + l + " lost should be within " + 6 * sd + " of " + mean);
            total += l;
            cmin = Math.min(cmin, l);
            cmax = Math.max(cmax, l);
        }
        double avg = total / windows;
        need(Math.abs(avg - mean) <= 6 * sd / Math.sqrt(windows), "the average of " + windows + " loss counts, " + avg + ", should be within " + 6 * sd / Math.sqrt(windows) + " of " + mean);
        notes.append("copies taking 0.5 to 1.5 s: loss mean " + String.format(Locale.ROOT, "%.4f", mean) + ", sd " + String.format(Locale.ROOT, "%.3f", sd) + "; " + windows + " seeded loss times averaged " + String.format(Locale.ROOT, "%.2f", avg) + " (range " + cmin + " to " + cmax + ")\n");

        // d. waiting for the other Region
        need(2 * 16_000 * 1_000 / 200_000 == 160, "the round trip over 16,000 km should be 160 ms (DR-114)");
        int[] ack = new int[steadyN], copyArrives = new int[steadyN];
        for (int i = 0; i < steadyN; i++) { ack[i] = w[i] + 160; copyArrives[i] = w[i] + 80; }
        for (int t = 1_000; t <= 9_999; t++) {
            need(lost(ack, copyArrives, t) == 0, "waiting for the copy, loss time " + t + ": no acknowledged write should be lost");
            need(waiting(w, ack, t) == 80, "waiting for the copy, loss time " + t + ": 80 writes should be waiting for their acknowledgement");
            need(copiedNotAcked(ack, copyArrives, t) == 40, "waiting for the copy, loss time " + t + ": 40 writes should be copied but not acknowledged");
            need(lost(w, copyArrives, t) == 40, "the same copy without the wait, loss time " + t + ": 40 acknowledged writes should be lost");
        }
        notes.append("waiting for the other Region: +160 ms on every write, 0 acknowledged writes lost, 80 writes waiting at any moment (40 already copied, 40 at home only); without the wait the 80 ms copy loses 40\n");

        // e. both Regions take writes
        int items = 1_000;
        double rate = 0.01, horizon = 10_000, lag = 1;
        double expectedPairs = items * rate * rate * (2 * lag * horizon - lag * lag);
        double sdPairs = Math.sqrt(expectedPairs * (1 + 2 * rate * lag + 2 * rate * lag));
        need(Math.abs(expectedPairs - 1_999.9) < 1e-6 && Math.abs(sdPairs - 45.6) < 0.05 && Math.abs(expectedPairs / horizon - 0.2) < 1e-4, "the derived expectation 1,999.9 (0.2 a second) and sd 45.6 should come out, but " + expectedPairs + ", " + sdPairs);
        double[] ta = new double[4_000], tb = new double[4_000], tm = new double[8_000];
        int[] region = new int[8_000];
        long pairs = 0, homePairs = 0, writesA = 0, writesB = 0;
        for (int it = 0; it < items; it++) {
            int na = poisson(rnd, rate, horizon, ta), nb = poisson(rnd, rate, horizon, tb);
            writesA += na;
            writesB += nb;
            int n = merge(ta, na, tb, nb, tm, region);
            need(n == na + nb, "the merged list should hold every write");
            pairs += conflicts(tm, region, n, lag);
            Arrays.fill(region, 0, n, it % 2);               // the same writes, all taken in the item's home Region
            homePairs += conflicts(tm, region, n, lag);
        }
        double perRegion = items * rate * horizon;
        need(Math.abs(pairs - expectedPairs) <= 6 * sdPairs, "conflicting pairs: " + pairs + " should be within " + 6 * sdPairs + " of " + expectedPairs);
        need(pairs > 0, "with both Regions taking writes a conflicting pair should appear");
        need(homePairs == 0, "with a home Region for each item there should be no conflicting pair, but " + homePairs);
        need(Math.abs(writesA - perRegion) <= 6 * Math.sqrt(perRegion) && Math.abs(writesB - perRegion) <= 6 * Math.sqrt(perRegion), "each Region should have taken about 100,000 writes");
        notes.append("both Regions writing 1,000 items: " + pairs + " conflicting pairs in 10,000 s (expected " + String.format(Locale.ROOT, "%.1f", expectedPairs) + ", sd " + String.format(Locale.ROOT, "%.1f", sdPairs) + "); with a home Region for each item: " + homePairs + "\n");

        System.out.println("OK B-multi-region checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
