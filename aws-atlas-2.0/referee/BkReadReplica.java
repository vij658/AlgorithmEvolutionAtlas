// V1 · 2026-12-22 12:13 CST
import java.util.*;

/**
 * Referee for B-read-replica: a database takes 10,000 reads and 500 writes a second, reads are 95 percent of the work; copies that follow
 * the primary share the reads; three replicas make four machines and 2,500 reads each; the primary takes all writes; a replica is behind
 * by its lag; promoting a replica that has not seen the last changes loses them, "a lag of 0.5 s at 500 writes a second is up to 250
 * writes"; a user who writes and reads back at once may meet a copy that has not got the write; a failover that promotes the most lagging
 * copy is the break.
 * Models. (1) Work: a read and a write are one unit of work each, so one machine at its limit does 10,500 units a second (10,000 / 10,500 =
 * 95.2 percent reads), and every replica applies every write. (2) Writes arrive as a Poisson stream of 500 a second; a write that the
 * primary has acknowledged and the replica has not yet applied is lost if the replica is promoted. (3) At the moment of a failure each
 * replica is behind by an independent exponential time with mean m = 0.5 s (the page's lag as an average; the lag of a queue that just
 * keeps up is of this shape). The count of lost writes is found by drawing the arrivals themselves, not from a formula.
 *
 * Worked out by hand before any run:
 *  1. Four machines do not carry four times the traffic. Each machine applies the 500 writes and takes a quarter of the reads: 500 + 2,500 =
 *     3,000 units against 10,500 for one machine doing it all, so the speed-up is 10,500 / 3,000 = 3.5, not 4. In general speedup(n) =
 *     10,500 / (500 + 10,000 / n): n = 4: 3.5; n = 20: 10.5 (the reads and the writes weigh the same there); no number of copies gets past
 *     10,500 / 500 = 21 (Q08's serial part is the
 *     writes, 500 / 10,500 = 4.8 percent). Read capacity at four machines with the writes still 500: (10,500 - 500) x 4 = 40,000 a second;
 *     the write capacity stays 10,500, for any number of copies.
 *  2. A fixed lag of 0.5 s: the writes acknowledged in the last 0.5 s are the Poisson points in that window: Poisson with mean 250 and
 *     standard deviation sqrt 250 = 15.81. So "up to 250" is the average, not a limit: P(N <= 250) = Phi(0.0316) + 0.0042 = 0.5168 (the
 *     second term is the skew of a Poisson), so more than 250 are lost in 0.483 of the failures (band 6 x sqrt(0.25 / 100,000) = 0.0095
 *     plus 0.002); the 99th percentile is 250 + 2.326 x 15.81 + 0.4 = 287, so 285 to 290; the largest of 100,000 failures is near 250 + 4.2 x
 *     15.81 = 316, so 308 to 330. The mean is within 6 x 15.81 / sqrt 100,000 = 0.30 of 250 (0.35 with the round-off), the standard
 *     deviation within 0.25 of 15.81.
 *  3. Which copy. Three copies, each behind by an independent exponential time of mean m = 0.5. The expected smallest of three is m / 3 =
 *     0.1667 s, the expected largest m (1 + 1/2 + 1/3) = 0.9167 s, a copy picked at random m = 0.5 s. Writes lost = 500 x the lag: 83.3 for
 *     the most advanced copy, 250 for a random one, 458.3 for the most lagging: 458.3 / 83.3 = 5.5. The count has the variance of its mean
 *     plus 500^2 times the variance of the lag: for the smallest 83.3 + 250,000 x (0.1667)^2 = 7,028 (sd 83.8), for a random copy 250 +
 *     250,000 x 0.25 = 62,750 (sd 250.5), for the largest 458.3 + 250,000 x 0.25 x (1 + 1/4 + 1/9) = 85,527 (sd 292.5); over 100,000
 *     failures the means are within 6 x sd / sqrt 100,000 = 1.6, 4.8 and 5.6 (plus 0.1 for the round-off).
 *  4. Reading your own write. A read d seconds after the write meets a copy that has not applied it with chance e^(-d / m): d = 0.1 s:
 *     0.8187; d = 0.5 s: 0.3679; d = 2 s: 0.0183. Fewer than 1 read in 100 is stale after d = m ln 100 = 2.303 s, fewer than 1 in 1,000
 *     after m ln 1,000 = 3.454 s: the time to keep a user on the primary. Over 200,000 draws a share p is within 6 sqrt(p (1 - p) /
 *     200,000) + 0.0003.
 */
public class BkReadReplica {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-read-replica " + why);
            System.exit(1);
        }
    }

    static boolean near(double got, double want, double within) { return Math.abs(got - want) <= within; }

    static double exp(Random r) { return -Math.log(1 - r.nextDouble()); }

    /** The speed-up of n machines when each applies all 500 writes and takes its share of 10,000 reads. */
    static double speedup(double n) { return 10_500.0 / (500 + 10_000.0 / n); }

    /** The writes that arrive (Poisson, rate a second) in the last lag seconds before a failure: drawn one by one. */
    static int inWindow(Random r, double rate, double lag) {
        int n = 0;
        double t = exp(r) / rate;
        while (t <= lag) {
            n++;
            t += exp(r) / rate;
        }
        return n;
    }

    public static void main(String[] args) {
        final double rate = 500, m = 0.5;

        // 1. the work: four machines, not four times
        need(near(speedup(1), 1.0, 1e-12) && near(speedup(4), 3.5, 1e-12) && near(speedup(20), 10.5, 1e-12) && near(10_500.0 / 500, 21, 1e-12),
                "speed-up should be 1 on one machine, 3.5 on four, 10.5 on 20 and never past 21, but " + speedup(4) + ", " + speedup(20));
        long maxReads = 0;
        for (long reads = 0; 500 + reads / 4.0 <= 10_500; reads++) maxReads = reads;
        need(maxReads == 40_000 && near(10_000.0 / 10_500, 0.952, 0.001), "four machines should take 40,000 reads a second beside 500 writes, but " + maxReads);
        boolean ceiling = true;
        for (int n = 2; n <= 1000; n++) if (speedup(n) >= 21.0 || speedup(n) <= speedup(n - 1)) ceiling = false;
        need(ceiling, "the speed-up should rise with the copies and stay under 21");
        notes.append(String.format("work: speed-up of 4 machines %.2f, of 20 machines %.2f, of 1,000 machines %.2f, limit %.1f; 4 machines take %,d reads a second beside 500 writes%n", speedup(4), speedup(20), speedup(1000), 10_500.0 / 500, maxReads));

        // 2. a fixed lag of 0.5 s: the loss is Poisson with mean 250, so "up to 250" is only the average
        final int F = 100_000;
        Random r = new Random(41);
        int[] lost = new int[F];
        double sum = 0, sumSq = 0;
        int over = 0;
        for (int i = 0; i < F; i++) {
            lost[i] = inWindow(r, rate, 0.5);
            sum += lost[i];
            sumSq += (double) lost[i] * lost[i];
            if (lost[i] > 250) over++;
        }
        double mean = sum / F, sd = Math.sqrt(sumSq / F - mean * mean);
        int[] sorted = lost.clone();
        Arrays.sort(sorted);
        int p99 = sorted[(int) (0.99 * F)], worst = sorted[F - 1];
        double shareOver = over / (double) F;
        need(near(mean, 250, 0.35) && near(sd, 15.81, 0.25), "fixed lag 0.5 s: mean 250 and spread 15.81 writes lost, but " + mean + " and " + sd);
        need(near(shareOver, 0.483, 0.0095 + 0.002), "fixed lag: more than 250 should be lost in 0.483 of the failures, but " + shareOver);
        need(p99 >= 285 && p99 <= 290 && worst >= 308 && worst <= 330, "fixed lag: 99th percentile about 287 and worst about 316, but " + p99 + " and " + worst);
        notes.append(String.format("fixed lag 0.5 s, %,d failures: mean %.2f, spread %.2f, more than 250 lost in %.4f of them, 99th percentile %d, worst %d%n", F, mean, sd, shareOver, p99, worst));

        // 3. which copy to promote: three copies, each behind by an exponential time of mean 0.5 s
        double best = 0, random = 0, worstCopy = 0;
        for (int i = 0; i < F; i++) {
            double a = m * exp(r), b = m * exp(r), c = m * exp(r);
            best += inWindow(r, rate, Math.min(a, Math.min(b, c)));
            random += inWindow(r, rate, a);
            worstCopy += inWindow(r, rate, Math.max(a, Math.max(b, c)));
        }
        best /= F;
        random /= F;
        worstCopy /= F;
        need(near(best, 83.33, 1.7), "the most advanced of three copies should lose 83.3 writes, but " + best);
        need(near(random, 250, 4.9), "a copy picked at random should lose 250 writes, but " + random);
        need(near(worstCopy, 458.33, 5.7), "the most lagging of three copies should lose 458.3 writes, but " + worstCopy);
        need(worstCopy / best > 5.3 && worstCopy / best < 5.7, "the worst choice should lose 5.5 times the best, but " + worstCopy / best);
        notes.append(String.format("promotion of one of three copies, %,d failures: most advanced loses %.1f, random %.1f, most lagging %.1f writes (%.2f times)%n", F, best, random, worstCopy, worstCopy / best));

        // 4. reading your own write
        final int D = 200_000;
        double[] lags = new double[D];
        for (int i = 0; i < D; i++) lags[i] = m * exp(r);
        double[] ds = {0.1, 0.5, 2.0, m * Math.log(100), m * Math.log(1000)};
        double[] want = {Math.exp(-0.1 / m), Math.exp(-0.5 / m), Math.exp(-2.0 / m), 0.01, 0.001};
        boolean staleOk = true;
        StringBuilder st = new StringBuilder();
        for (int j = 0; j < ds.length; j++) {
            int stale = 0;
            for (double l : lags) if (l > ds[j]) stale++;
            double p = stale / (double) D;
            if (!near(p, want[j], 6 * Math.sqrt(want[j] * (1 - want[j]) / D) + 0.0003)) staleOk = false;
            st.append(String.format(" d=%.3f s: %.4f (hand %.4f);", ds[j], p, want[j]));
        }
        need(staleOk, "a read d after the write should be stale with chance e^(-d/m), but" + st);
        need(near(m * Math.log(100), 2.303, 0.001) && near(m * Math.log(1000), 3.454, 0.001), "1 in 100 stale after 2.303 s and 1 in 1,000 after 3.454 s");
        notes.append("stale reads:").append(st).append(String.format("%n"));

        System.out.println("OK B-read-replica checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
