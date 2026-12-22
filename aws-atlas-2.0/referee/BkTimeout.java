// V1 · 2026-12-22 08:19 CST
import java.util.*;

/**
 * Referee for B-timeout. Checked here:
 *  1. a pool of c workers, 2,000 calls a second at random, each call using a worker for 50 ms on average (exponential): the workers busy
 *     at a time average 2,000 x 0.05 = 100 whatever c is, as long as the pool keeps up (Little's law). When the other side stops
 *     answering, every call in flight and every new call hangs, so the pool is stuck when all c workers hang: the busy ones at once,
 *     the idle ones as calls arrive, after (c - 100) / 2,000 s on average (worked out first): 0.05 s for 200 workers, 0.025 s for
 *     150, 0.01 s for 120. A pool of exactly 100 is the load itself: it is full already, so the time to stuck is about nothing and
 *     a queue builds without a failure at all.
 *  2. a dependency that answers in 20 ms on average, one call at a time, with random arrivals and random service (M/M/1): the time
 *     a call takes is exponential with rate 50 - arrivals, so a limit of 0.3 s times out exp(-(50 - arrivals) x 0.3) of the calls
 *     (worked out first): 0.055 percent at half busy, 5.0 percent at 80 percent busy, 22 percent at 90 percent, 47 percent at 95
 *     percent; at half busy 99.5 percent of calls take under 0.21 s. A seeded run of four million calls at each load agrees.
 */
public class BkTimeout {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-timeout " + why);
            System.exit(1);
        }
    }

    static double expo(Random rnd, double rate) { return -Math.log(1.0 - rnd.nextDouble()) / rate; }

    static final double RATE = 2000.0;       // calls a second
    static final double SERVICE = 0.05;      // seconds a call uses a worker, on average

    /** Busy workers and waiting calls, sampled once a second from 'warm' for 'span' seconds. */
    static int[][] poolSamples(int c, long seed, double warm, double span) {
        Random rnd = new Random(seed);
        PriorityQueue<Double> done = new PriorityQueue<>();
        long queued = 0;
        double nextArr = expo(rnd, RATE), nextSample = warm;
        int n = (int) span;
        int[][] out = new int[2][n];
        int taken = 0;
        while (taken < n) {
            double nextDone = done.isEmpty() ? Double.POSITIVE_INFINITY : done.peek();
            if (nextArr <= nextDone && nextArr <= nextSample) {
                double t = nextArr;
                nextArr = t + expo(rnd, RATE);
                if (done.size() < c) done.add(t + expo(rnd, 1.0 / SERVICE)); else queued++;
            } else if (nextDone <= nextSample) {
                double t = done.poll();
                if (queued > 0) { queued--; done.add(t + expo(rnd, 1.0 / SERVICE)); }
            } else {
                out[0][taken] = done.size();
                out[1][taken] = (int) Math.min(queued, Integer.MAX_VALUE);
                taken++;
                nextSample += 1.0;
            }
        }
        return out;
    }

    /** Share of calls that take longer than 'limit' in a one-server queue (batch means: {share, standard error of the share}). */
    static double[] lateShare(double arrivals, double mu, double limit, long seed, int batches, int perBatch) {
        Random rnd = new Random(seed);
        double w = 0, prevService = 0;
        double[] share = new double[batches];
        for (int b = 0; b < batches; b++) {
            int late = 0;
            for (int i = 0; i < perBatch; i++) {
                double a = expo(rnd, arrivals);
                w = Math.max(0.0, w + prevService - a);       // waiting time of this call
                double s = expo(rnd, mu);
                if (w + s > limit) late++;
                prevService = s;
            }
            share[b] = late / (double) perBatch;
        }
        double mean = 0;
        for (double x : share) mean += x;
        mean /= batches;
        double var = 0;
        for (double x : share) var += (x - mean) * (x - mean);
        var /= (batches - 1);
        return new double[]{mean, Math.sqrt(var / batches)};
    }

    public static void main(String[] args) {
        // 1. the pool
        StringBuilder pool = new StringBuilder();
        int[] sizes = {200, 150, 120, 100};
        double[] stuckExpected = {0.05, 0.025, 0.01};
        for (int i = 0; i < sizes.length; i++) {
            int c = sizes[i];
            int[][] s = poolSamples(c, 1000L + c, 10.0, 590.0);
            double busyMean = 0, stuckMean = 0, waitingNow = 0;
            int full = 0;
            for (int k = 0; k < s[0].length; k++) {
                busyMean += s[0][k];
                stuckMean += (c - s[0][k]) / RATE;           // busy ones hang at once; each idle worker takes one call: mean gap 1 / 2,000 s
                waitingNow += s[1][k];
                if (s[0][k] == c) full++;
            }
            busyMean /= s[0].length;
            stuckMean /= s[0].length;
            waitingNow /= s[0].length;
            if (c > 100) {
                need(Math.abs(busyMean - 100.0) <= 3.0, "pool of " + c + ": the workers busy at a time should average 100 (rate x time), but " + busyMean);
                need(Math.abs(stuckMean - (c - 100) / RATE) <= 0.0015, "pool of " + c + ": the mean time to stuck should be " + (c - 100) / RATE + " s, but " + stuckMean);
                need(Math.abs(stuckMean - stuckExpected[i]) <= 0.0015, "worked out: " + stuckExpected[i] + " s for a pool of " + c);
            } else {
                need(stuckMean < 0.005, "pool of 100: it is full already, so the time to stuck should be far under the page's 0.05 s, but " + stuckMean);
                need(busyMean > 90.0, "pool of 100: nearly all workers busy, but " + busyMean);
            }
            pool.append(String.format(" pool %d: busy %.1f, time to stuck %.4f s, pool full in %d of %d samples, %.0f calls waiting on average;", c, busyMean, stuckMean, full, s[0].length, waitingNow));
        }
        notes.append("2,000 calls a second, 50 ms each: sampled once a second for 590 s after 10 s:" + pool + "\n");

        // 2. the limit and the load
        double mu = 50.0, limit = 0.3;
        double[] loads = {0.5, 0.8, 0.9, 0.95};
        double[] expected = {0.000553, 0.0498, 0.2231, 0.4724};
        StringBuilder late = new StringBuilder();
        for (int i = 0; i < loads.length; i++) {
            double arrivals = loads[i] * mu;
            double closed = Math.exp(-(mu - arrivals) * limit);
            need(Math.abs(closed - expected[i]) <= 0.0001 + 0.002 * expected[i], "worked out: " + expected[i] + " at " + loads[i] + ", formula " + closed);
            double[] r = lateShare(arrivals, mu, limit, 5150L + i, 20, 200_000);
            need(Math.abs(r[0] - closed) <= 6 * r[1] + 1e-6, "load " + loads[i] + ": the share timing out should be " + closed + ", but " + r[0] + " (standard error " + r[1] + ")");
            late.append(String.format(" %.0f%% busy: %.4f (formula %.4f);", loads[i] * 100, r[0], closed));
        }
        need(Math.abs((1 - Math.exp(-(mu - 0.5 * mu) * 0.21)) - 0.995) < 0.001, "worked out: at half busy 99.5 percent of calls take under 0.21 s");
        need(Math.exp(-(mu - 0.9 * mu) * limit) > 400 * Math.exp(-(mu - 0.5 * mu) * limit), "a limit that times out well under 1 in 1,000 at half busy times out over a fifth at 90 percent busy");
        notes.append("share of calls over a limit of 0.3 s, a dependency that takes 20 ms on average, by how busy it is:" + late + "\n");

        System.out.println("OK B-timeout checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
