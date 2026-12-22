// V1 · 2026-12-22 11:55 CST
import java.util.*;

/**
 * Referee for B-scatter-gather: a query goes to every shard and waits for all of them. The page says: if each shard is slow one time in a
 * hundred, 50 shards make 1 - 0.99^50 = 39.5 percent of searches slow; a hedge (after a shard's 95th percentile time send the same
 * call to a second copy and take the first answer) adds about 5 percent load; a deadline gives a partial answer.
 * Models. (1) Two states: each call is slow with chance 1/100, the page's own picture. (2) Time: a call takes an exponential time with
 * mean 1 (the unit is the mean), shards independent. A call that is not answered after the hedge time h gets a second copy, and the
 * call takes min(first, h + second). The query takes the slowest of its shards. For the exponential, the quantile for the share q
 * that is slower is ln(1/q): the 95th percentile is ln 20 = 2.9957, the 99th ln 100 = 4.6052, the 99.9th ln 1000 = 6.9078.
 *
 * Worked out by hand before any run:
 *  1. Slow share of a fan-out of n with chance 1/100 each: 1 - 0.99^n. n = 1: 0.0100; n = 10: 1 - 0.904382 = 0.0956; n = 50:
 *     ln 0.99 = -0.0100503, times 50 = -0.502517, e^ = 0.605006, so 0.3950; n = 100: 1 - 0.366032 = 0.6340 (the 63 percent of the
 *     story). It grows with n. 1,000 searches a second at 50 shards are 50,000 calls a second.
 *  2. A call is hedged only if it is slower than h: the share is e^-h. So hedging at the 95th percentile adds 0.05 (5 percent), at the
 *     median (h = ln 2) 0.50, at the 99th percentile 0.01. For t >= h the hedged call is slower than t only if both copies are:
 *     e^-t x e^-(t - h) = e^h e^-2t. At t = ln 100 (the single call's 99th percentile, 0.01 slower):
 *       hedge at the median: 2 / 10,000 = 0.0002; at the 95th percentile: 20 / 10,000 = 0.0020; at the 99th: it is where it starts, 0.01.
 *     At t = ln 1000 the hedge at the 99th gives 100 / 1,000,000 = 0.0001 against 0.001. In a fan-out of 50 the share of queries slower
 *     than ln 100 becomes 1 - (1 - p)^50 for the call's p: no hedge 0.3950; median 1 - 0.9998^50 = 0.00995; 95th percentile
 *     1 - 0.998^50 = 1 - e^-0.100100 = 0.0953. So a 5 percent load buys a fourfold cut (0.395 to 0.095) of the slow searches.
 *  3. A deadline at the call's 99th percentile (a call misses it with chance 0.01): the answer is partial with chance 0.3950; the mean
 *     number of shards missing is 50 x 0.01 = 0.5 a query, and 0.5 / 0.3950 = 1.266 when the answer is partial; exactly one is missing
 *     in 50 x 0.01 x 0.99^49 / 0.3950 = 0.5 x 0.611117 / 0.394994 = 0.774 of the partial answers. A deadline at the 99.9th percentile:
 *     partial 1 - 0.999^50 = 1 - e^-0.050025 = 0.0488.
 * Bands: a share p over N independent trials is within 6 sqrt(p (1 - p) / N) of the figure (plus 0.00005 for the round-off of the hand
 * figure); the mean missing given partial has standard deviation 0.533 over about 39,500 partial answers, so it is within 0.0161. The
 * ratio 0.3950 / 0.0953 = 4.15 of two simulated shares has relative error sqrt(0.0038^2 + 0.0097^2) = 0.0105 (one standard deviation),
 * so it lies within 4.15 x (1 +- 0.063), that is 3.88 to 4.41.
 */
public class BkScatterGather {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-scatter-gather " + why);
            System.exit(1);
        }
    }

    static double exp(Random r) { return -Math.log(1 - r.nextDouble()); }

    static double band(double p, long n) { return 6 * Math.sqrt(p * (1 - p) / n) + 0.00005; }

    /** The share of fan-outs of n shards in which at least one shard is slow, each slow with chance q. */
    static double slowShare(int n, double q, int queries, long seed) {
        Random r = new Random(seed);
        int slow = 0;
        for (int i = 0; i < queries; i++) {
            boolean any = false;
            for (int j = 0; j < n; j++) if (r.nextDouble() < q) any = true;
            if (any) slow++;
        }
        return slow / (double) queries;
    }

    /**
     * Fan-outs of n shards with a hedge after h (use infinity for none). Returns {share of calls slower than the threshold,
     * share of queries slower than it, share of calls that were hedged}.
     */
    static double[] fanOut(int n, double h, double threshold, int queries, long seed) {
        Random r = new Random(seed);
        long calls = 0, callsSlow = 0, hedged = 0, querySlow = 0;
        for (int i = 0; i < queries; i++) {
            double worst = 0;
            for (int j = 0; j < n; j++) {
                double x = exp(r), t = x;
                if (x > h) { hedged++; t = Math.min(x, h + exp(r)); }
                calls++;
                if (t > threshold) callsSlow++;
                worst = Math.max(worst, t);
            }
            if (worst > threshold) querySlow++;
        }
        return new double[]{callsSlow / (double) calls, querySlow / (double) queries, hedged / (double) calls};
    }

    /** A deadline d: returns {share partial, mean missing a query, mean missing given partial, share of partial answers missing exactly one}. */
    static double[] deadline(int n, double d, int queries, long seed) {
        Random r = new Random(seed);
        long partial = 0, missing = 0, one = 0;
        for (int i = 0; i < queries; i++) {
            int miss = 0;
            for (int j = 0; j < n; j++) if (exp(r) > d) miss++;
            missing += miss;
            if (miss > 0) partial++;
            if (miss == 1) one++;
        }
        return new double[]{partial / (double) queries, missing / (double) queries, missing / (double) partial, one / (double) partial};
    }

    public static void main(String[] args) {
        final double t95 = Math.log(20), t99 = Math.log(100), t999 = Math.log(1000), median = Math.log(2);
        final double inf = Double.POSITIVE_INFINITY;

        // 1. the slow share of a fan-out, the page's numbers
        int[] ns = {1, 10, 50, 100};
        double[] hand = {0.0100, 0.0956, 0.3950, 0.6340};
        boolean slowOk = true;
        double[] got = new double[ns.length];
        for (int i = 0; i < ns.length; i++) {
            got[i] = slowShare(ns[i], 0.01, 200000, 100L + i);
            if (Math.abs(got[i] - hand[i]) > band(hand[i], 200000)) slowOk = false;
        }
        need(slowOk, "the slow share for n = 1, 10, 50, 100 should be 0.0100, 0.0956, 0.3950, 0.6340, but " + Arrays.toString(got));
        need(got[0] < got[1] && got[1] < got[2] && got[2] < got[3], "the slow share must grow with the fan-out: " + Arrays.toString(got));
        need(1000 * 50 == 50000, "1,000 searches a second over 50 shards are 50,000 calls a second");
        notes.append(String.format("slow share, each shard slow 1 in 100: n=1 %.4f, n=10 %.4f, n=50 %.4f, n=100 %.4f%n", got[0], got[1], got[2], got[3]));

        // 2. hedging after a wait
        final int Q = 100000, N = 50;
        double[] none = fanOut(N, inf, t99, Q, 201), med = fanOut(N, median, t99, Q, 202), p95 = fanOut(N, t95, t99, Q, 203), p99 = fanOut(N, t99, t999, Q, 204);
        long calls = (long) Q * N;
        need(none[2] == 0, "with no hedge no call is hedged");
        need(Math.abs(p95[2] - 0.05) <= band(0.05, calls), "a hedge after the 95th percentile adds 0.05 of calls, but " + p95[2]);
        need(Math.abs(med[2] - 0.50) <= band(0.50, calls), "a hedge after the median adds 0.50 of calls, but " + med[2]);
        need(Math.abs(p99[2] - 0.01) <= band(0.01, calls), "a hedge after the 99th percentile adds 0.01 of calls, but " + p99[2]);
        need(Math.abs(none[0] - 0.01) <= band(0.01, calls), "without a hedge 0.01 of calls pass the 99th percentile, but " + none[0]);
        need(Math.abs(med[0] - 0.0002) <= band(0.0002, calls), "hedge at the median: 0.0002 of calls pass the 99th percentile, but " + med[0]);
        need(Math.abs(p95[0] - 0.0020) <= band(0.0020, calls), "hedge at the 95th: 0.0020 of calls pass the 99th percentile, but " + p95[0]);
        need(Math.abs(p99[0] - 0.0001) <= band(0.0001, calls), "hedge at the 99th: 0.0001 of calls pass the 99.9th percentile, but " + p99[0]);
        need(Math.abs(none[1] - 0.3950) <= band(0.3950, Q), "no hedge, 50 shards: 0.3950 of queries pass the 99th percentile, but " + none[1]);
        need(Math.abs(p95[1] - 0.0953) <= band(0.0953, Q), "hedge at the 95th, 50 shards: 0.0953 of queries pass the 99th percentile, but " + p95[1]);
        need(Math.abs(med[1] - 0.00995) <= band(0.00995, Q), "hedge at the median, 50 shards: 0.00995 of queries pass the 99th percentile, but " + med[1]);
        need(none[1] / p95[1] > 3.88 && none[1] / p95[1] < 4.41, "a 5 percent load should cut the slow searches about fourfold, but " + none[1] / p95[1]);
        notes.append(String.format("hedge, 50 shards, slow = past the single call's 99th percentile: none %.4f of queries (%.4f of calls), 95th percentile %.4f (%.4f; +%.3f load), median %.5f (+%.3f load)%n",
                none[1], none[0], p95[1], p95[0], p95[2], med[1], med[2]));
        notes.append(String.format("hedge after the 99th percentile: +%.4f load; calls past the 99.9th percentile %.5f against 0.001%n", p99[2], p99[0]));

        // 3. a deadline and the partial answer
        double[] d99 = deadline(N, t99, Q, 301), d999 = deadline(N, t999, Q, 302);
        long partial99 = Math.round(d99[0] * Q);
        need(Math.abs(d99[0] - 0.3950) <= band(0.3950, Q), "deadline at the 99th: 0.3950 of answers partial, but " + d99[0]);
        need(Math.abs(d99[1] - 0.5) <= 0.0133, "deadline at the 99th: 0.5 shards missing a query on average, but " + d99[1]);
        need(Math.abs(d99[2] - 1.266) <= 0.0161, "deadline at the 99th: 1.266 shards missing when partial, but " + d99[2]);
        need(Math.abs(d99[3] - 0.774) <= band(0.774, partial99), "deadline at the 99th: 0.774 of the partial answers miss exactly one shard, but " + d99[3]);
        need(Math.abs(d999[0] - 0.0488) <= band(0.0488, Q), "deadline at the 99.9th: 0.0488 of answers partial, but " + d999[0]);
        notes.append(String.format("deadline at the 99th percentile, 50 shards: %.4f partial, %.3f shards missing a query, %.3f when partial, %.3f of the partial miss exactly one; at the 99.9th %.4f partial%n",
                d99[0], d99[1], d99[2], d99[3], d999[0]));

        System.out.println("OK B-scatter-gather checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
