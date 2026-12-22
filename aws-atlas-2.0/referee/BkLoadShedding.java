// V1 · 2026-12-22 07:44 CST
import java.util.*;

/**
 * Referee for B-load-shedding: a server does 100 requests a second; past the knee extra load lowers the useful work done;
 * the rule caps the work inside the system at a limit from Q03 (100 a second x 0.2 s = 20), refuses at once above it,
 * refuses what is too old to be answered in time, and the limit must follow the speed of the system. Checked here:
 *  1. the backlog, with 130 arrivals a second at one server of 100 a second (fixed steps, no randomness): after 10 s the queue
 *     holds 300, a new arrival waits 3.0 s, the queued requests wait 2.3 to 3.0 s each (0.3 t for one that arrived at t),
 *     and the first arrival that waits more than 1 s comes at 3.33 s;
 *  2. goodput, the answers that come back within 1 s (Poisson arrivals at 130 a second, fixed 10 ms service, first come
 *     first served, 100 s): with no limit about 433 requests (the arrivals of the first 3.3 s) are ever answered in time and
 *     none after the 8th second; with a limit of 20 every admitted request is answered within 0.2 s, goodput stays near
 *     100 a second and about 23 percent are refused; the number inside seen by arrivals matches rate x time (Little, Q03);
 *  3. with random service times (mean 10 ms) a limit of 20 gives a mean time of 0.17 s, not 0.2, and a tail: the share of
 *     answers over 0.3 s, the share refused and the mean time all match the closed form of a queue with room for 20;
 *  4. a limit that is too low refuses work the server could do: at 90 percent load the share refused by a limit of K inside is
 *     (1 - r) r^K / (1 - r^(K+1)), worked out first (30 percent for K = 2, 1.4 percent for K = 20);
 *  5. a limit that is too high protects nothing: above rate x deadline (100) the answers are late (fixed service times);
 *  6. refusing the old requests: refusing a request that has already waited as long as its caller will leaves about half
 *     of the answers late, refusing one that could not be answered in time keeps every answer in time;
 *  7. a limit that is fixed while the system slows: with the service time doubled to 20 ms, a limit of 20 lets an answer take
 *     0.4 s, twice the target; a limit of 10 keeps it at 0.2 s; a limit that follows measured latency finds 10 on its own.
 */
public class BkLoadShedding {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-load-shedding " + why);
            System.exit(1);
        }
    }

    static class Cfg {
        double rate, service, horizon, deadline = 1.0, tailAt = 0.3, target = 0.2;
        boolean exponential, adaptive;
        int limit;       // most requests allowed inside (waiting or in service), 0 = no limit; the starting limit when adaptive
        int dropMode;    // 0 none; 1 refuse a request that has already waited as long as the deadline; 2 refuse one that could not be answered in time

        static Cfg of(double rate, double service, boolean exponential, int limit, double horizon) {
            Cfg c = new Cfg();
            c.rate = rate; c.service = service; c.exponential = exponential; c.limit = limit; c.horizon = horizon;
            return c;
        }
    }

    static class Run {
        long arrivals, refused, served, timely, over;
        double sumTime, maxTime, sumSeen, lastTimelyDeparture, lateMax, lateLimitSum;
        long lateN;
        long[] timelyBySecond;
        double goodput(double horizon) { return timely / horizon; }
        double refusedShare() { return refused / (double) arrivals; }
        long timelyFrom(int second) { long s = 0; for (int i = second; i < timelyBySecond.length; i++) s += timelyBySecond[i]; return s; }
    }

    /** One server, first come first served; the answer to an admitted request is known when it is admitted. */
    static Run simulate(Random rnd, Cfg c) {
        Run r = new Run();
        r.timelyBySecond = new long[(int) Math.ceil(c.horizon) + 3];
        ArrayDeque<double[]> inside = new ArrayDeque<>();     // {leaves at, time in the system} of each admitted request still inside
        double lastDeparture = 0, t = 0, limit = c.limit;
        while (true) {
            t += -Math.log(1.0 - rnd.nextDouble()) / c.rate;
            if (t >= c.horizon) break;
            r.arrivals++;
            while (!inside.isEmpty() && inside.peekFirst()[0] <= t) {
                double[] gone = inside.pollFirst();
                if (c.adaptive) {                              // the limit follows the measured time in the system
                    if (gone[1] > c.target + 1e-9) limit = Math.max(1.0, limit * 0.95);
                    else limit += 1.0 / limit;
                }
            }
            r.sumSeen += inside.size();
            int cap = c.adaptive ? (int) Math.floor(limit) : c.limit;
            double s = c.exponential ? -Math.log(1.0 - rnd.nextDouble()) * c.service : c.service;
            double start = Math.max(t, lastDeparture);
            boolean refuse = cap > 0 && inside.size() >= cap;
            if (c.dropMode == 1 && start - t >= c.deadline) refuse = true;
            if (c.dropMode == 2 && start - t + s > c.deadline) refuse = true;
            if (refuse) { r.refused++; continue; }
            double departure = start + s;
            lastDeparture = departure;
            double inSystem = departure - t;
            inside.addLast(new double[]{departure, inSystem});
            r.served++;
            r.sumTime += inSystem;
            r.maxTime = Math.max(r.maxTime, inSystem);
            if (inSystem > c.tailAt) r.over++;
            if (inSystem <= c.deadline + 1e-9) {
                r.timely++;
                r.lastTimelyDeparture = Math.max(r.lastTimelyDeparture, departure);
                int sec = (int) departure;
                if (sec < r.timelyBySecond.length) r.timelyBySecond[sec]++;
            }
            if (t >= c.horizon - 30) { r.lateMax = Math.max(r.lateMax, inSystem); r.lateLimitSum += c.adaptive ? limit : c.limit; r.lateN++; }
        }
        return r;
    }

    /** Stationary distribution of the number inside a one-server queue with random service times and room for K. */
    static double[] mm1k(double rho, int K) {
        double[] pi = new double[K + 1];
        double sum = 0;
        for (int n = 0; n <= K; n++) { pi[n] = Math.pow(rho, n); sum += pi[n]; }
        for (int n = 0; n <= K; n++) pi[n] /= sum;
        return pi;
    }

    /** P(a Poisson count with mean m is at most n): the chance that n + 1 random service times of mean 1/rate take longer than m/rate. */
    static double poissonCdf(double m, int n) {
        double term = Math.exp(-m), sum = term;
        for (int j = 1; j <= n; j++) { term *= m / j; sum += term; }
        return sum;
    }

    static double byHand(double rho, int K) { return (1 - rho) * Math.pow(rho, K) / (1 - Math.pow(rho, K + 1)); }

    public static void main(String[] args) {
        // 1. the backlog
        final int arrivalsPerSecond = 130;
        final double serviceTime = 0.01;
        int n = arrivalsPerSecond * 10 + 1;                       // arrivals at 0, 1/130, ... up to and including 10 s
        double[] arrival = new double[n], departure = new double[n], wait = new double[n];
        double last = 0;
        for (int i = 0; i < n; i++) {
            arrival[i] = i / (double) arrivalsPerSecond;
            double start = Math.max(arrival[i], last);
            wait[i] = start - arrival[i];
            last = start + serviceTime;
            departure[i] = last;
        }
        int queued = 0, firstQueued = -1;
        double sumQueuedWait = 0, minQueuedWait = 1e9, maxQueuedWait = 0;
        for (int i = 0; i < n; i++) {
            if (arrival[i] <= 10.0 && departure[i] > 10.0 + 1e-9) {
                queued++;
                if (firstQueued < 0) firstQueued = i;
                sumQueuedWait += wait[i];
                minQueuedWait = Math.min(minQueuedWait, wait[i]);
                maxQueuedWait = Math.max(maxQueuedWait, wait[i]);
            }
        }
        need(Math.abs(queued - 300) <= 2, "after 10 s the queue should hold about 300 requests, but " + queued);
        need(Math.abs(wait[n - 1] - 3.0) <= 0.011, "a new arrival at 10 s should wait 3.0 s, but " + wait[n - 1]);
        need(Math.abs(maxQueuedWait - 3.0) <= 0.011 && Math.abs(minQueuedWait - 0.3 * arrival[firstQueued]) <= 0.011, "the queued requests should have waited 0.3 t each");
        need(minQueuedWait > 2.2 && minQueuedWait < 2.4, "the oldest queued request arrived about 2.3 s ago and waits about 2.3 s, but " + minQueuedWait);
        int firstLate = -1;
        for (int i = 0; i < n && firstLate < 0; i++) if (wait[i] > 1.0) firstLate = i;
        need(Math.abs(arrival[firstLate] - 1.0 / 0.3) <= 0.02, "the first arrival to wait more than 1 s should come at 3.33 s, but " + arrival[firstLate]);
        notes.append("130 a second into a server of 100: after 10 s " + queued + " queued, a new arrival waits " + String.format("%.2f", wait[n - 1]) + " s; the queued ones wait " + String.format("%.2f", minQueuedWait) + " to " + String.format("%.2f", maxQueuedWait) + " s (mean " + String.format("%.2f", sumQueuedWait / queued) + "); the first to wait over 1 s arrives at " + String.format("%.2f", arrival[firstLate]) + " s\n");

        // 2. goodput with and without a limit, fixed 10 ms service
        final double horizon = 100.0;
        Run open = simulate(new Random(1641L), Cfg.of(130, 0.01, false, 0, horizon));
        double bound = 130.0 / 0.3;                                // the arrivals of the first 3.33 s, each answered within 1 s; worked out first
        need(open.lastTimelyDeparture <= 8.0, "with no limit nothing should be answered in time after the 8th second, but " + open.lastTimelyDeparture);
        need(open.timelyFrom(8) == 0, "no timely answers from the 9th second on");
        need(open.timely >= 0.8 * bound && open.timely <= 1.15 * bound, "with no limit about " + (int) bound + " requests should ever be answered in time, but " + open.timely);
        need(open.served == open.arrivals, "with no limit every request is admitted");

        Run shed = simulate(new Random(1642L), Cfg.of(130, 0.01, false, 20, horizon));
        need(shed.maxTime <= 20 * 0.01 + 1e-9, "with a limit of 20 and 10 ms of service no answer should take more than 0.2 s, but " + shed.maxTime);
        need(shed.timely == shed.served, "every admitted request should be answered in time");
        double goodput = shed.goodput(horizon);
        need(goodput >= 97.0 && goodput <= 100.0 + 20 / horizon, "goodput should stay near 100 a second, but " + goodput);
        double refusedShare = shed.refusedShare();
        need(refusedShare >= 1 - 100.0 / 130 - 0.005 && refusedShare <= 0.245, "about 23 percent should be refused, but " + refusedShare);
        double throughput = shed.served / horizon, meanTime = shed.sumTime / shed.served;
        double meanInside = shed.sumSeen / shed.arrivals;          // random arrivals see the time average of the number inside (Poisson)
        need(Math.abs(meanInside - throughput * meanTime) <= 0.3, "Little's law: the number inside seen by arrivals (" + meanInside + ") should equal the rate (" + throughput + ") times the mean time (" + meanTime + ")");
        notes.append("limit 20, fixed 10 ms: " + shed.served + " of " + shed.arrivals + " admitted (" + String.format("%.1f", 100 * refusedShare) + " percent refused), goodput " + String.format("%.1f", goodput) + " a second, slowest answer " + String.format("%.3f", shed.maxTime) + " s, " + String.format("%.1f", meanInside) + " inside on average (Little: " + String.format("%.1f", throughput) + " a second x " + String.format("%.3f", meanTime) + " s); no limit: " + open.timely + " answers in time in all, the last leaving at " + String.format("%.1f", open.lastTimelyDeparture) + " s\n");

        // 3. random service times: a limit of 20 gives a mean time below 0.2 s and a tail
        double rho = 130.0 / 100.0;
        int K = 20;
        double[] pi = mm1k(rho, K);
        need(Math.abs(pi[K] - byHand(rho, K)) < 1e-12, "the two closed forms for the share refused should agree");
        double L = 0;
        for (int i = 0; i <= K; i++) L += i * pi[i];
        double admittedRate = 130 * (1 - pi[K]);
        double meanExpected = L / admittedRate;                    // Little: inside / admitted rate
        double tailExpected = 0;                                   // an admitted request that finds i inside needs i + 1 services; more than 0.3 s means at most i events in 0.3 s
        for (int i = 0; i < K; i++) tailExpected += pi[i] / (1 - pi[K]) * poissonCdf(100 * 0.3, i);
        need(Math.round(100 * pi[K]) == 23 && Math.round(1000 * meanExpected) == 168, "worked out: 23 percent refused and a mean time of 0.168 s");
        Run randomService = simulate(new Random(1643L), Cfg.of(130, 0.01, true, 20, 100_000.0));
        double shareRefused = randomService.refusedShare(), meanSeen = randomService.sumTime / randomService.served, tailSeen = randomService.over / (double) randomService.served;
        need(Math.abs(shareRefused - pi[K]) <= 6 * Math.sqrt(pi[K] * (1 - pi[K]) * 30 / randomService.arrivals), "random service: share refused " + shareRefused + " should be near " + pi[K]);
        need(Math.abs(meanSeen - meanExpected) <= 0.004, "random service: mean time " + meanSeen + " should be near " + meanExpected);
        need(Math.abs(tailSeen - tailExpected) <= 0.0015, "random service: share over 0.3 s " + tailSeen + " should be near " + tailExpected);
        need(meanSeen < 0.2 && randomService.maxTime > 0.3, "with random service times the mean time is under the 0.2 s target and the slowest are well over it");
        notes.append("limit 20, random service (mean 10 ms): " + String.format("%.2f", 100 * shareRefused) + " percent refused (closed form " + String.format("%.2f", 100 * pi[K]) + "), mean time " + String.format("%.4f", meanSeen) + " s (" + String.format("%.4f", meanExpected) + "), " + String.format("%.2f", 100 * tailSeen) + " percent of answers over 0.3 s (" + String.format("%.2f", 100 * tailExpected) + "), slowest " + String.format("%.2f", randomService.maxTime) + " s\n");

        // 4. a limit that is too low
        double rhoLow = 0.9;
        int[] limits = {2, 5, 10, 20, 40};
        StringBuilder line = new StringBuilder();
        for (int k : limits) {
            double expected = byHand(rhoLow, k);                    // worked out before the run
            double check = mm1k(rhoLow, k)[k];
            need(Math.abs(expected - check) < 1e-12, "the two closed forms should agree for K = " + k);
            Run run = simulate(new Random(1650L + k), Cfg.of(90, 0.01, true, k, 50_000.0));
            double share = run.refusedShare();
            double tol = 6 * Math.sqrt(expected * (1 - expected) * 30 / run.arrivals);   // binomial, widened 30 times for refusals that come in runs
            need(Math.abs(share - expected) <= tol, "limit " + k + ": share refused " + share + " should be near " + expected);
            line.append(" K=").append(k).append(": ").append(String.format("%.2f", 100 * share)).append(" (").append(String.format("%.2f", 100 * expected)).append(")");
        }
        need(Math.round(1000 * byHand(rhoLow, 2)) == 299 && Math.round(1000 * byHand(rhoLow, 20)) == 14, "a limit of 2 refuses 30 percent and a limit of 20 refuses 1.4 percent at 90 percent load");
        notes.append("share refused at 90 percent load, random service times, by limit (closed form):" + line + "\n");

        // 5. a limit that is too high: fixed 10 ms service, deadline 1 s, so the limit must not pass 100
        long[] lateTimely = new long[4];
        int[] highLimits = {90, 100, 120, 200};
        StringBuilder highLine = new StringBuilder();
        for (int i = 0; i < highLimits.length; i++) {
            Run run = simulate(new Random(1670L + i), Cfg.of(130, 0.01, false, highLimits[i], 100.0));
            lateTimely[i] = run.timelyFrom(10);
            highLine.append(" limit ").append(highLimits[i]).append(": ").append(run.timelyFrom(10)).append(" in time after 10 s of ").append(run.served).append(" admitted;");
            if (highLimits[i] <= 100) need(run.timely == run.served && run.goodput(100.0) >= 97.0, "limit " + highLimits[i] + " should keep every answer in time at about 100 a second");
        }
        need(lateTimely[3] <= 0.01 * 9000, "limit 200: nearly nothing in time after 10 s, but " + lateTimely[3]);
        need(lateTimely[2] <= 0.05 * 9000, "limit 120: under 5 percent in time after 10 s, but " + lateTimely[2]);
        need(lateTimely[0] > 8500 && lateTimely[1] > 8500, "limits 90 and 100 keep the answers in time after 10 s");
        notes.append("too high a limit (fixed 10 ms, 130 a second, 1 s deadline):" + highLine + "\n");

        // 6. refusing the old requests
        Cfg tooOld = Cfg.of(130, 0.01, false, 0, 100.0);
        tooOld.dropMode = 1;
        Run waitedAsLong = simulate(new Random(1680L), tooOld);
        Cfg couldNot = Cfg.of(130, 0.01, false, 0, 100.0);
        couldNot.dropMode = 2;
        Run notInTime = simulate(new Random(1681L), couldNot);
        need(notInTime.timely == notInTime.served && notInTime.maxTime <= 1.0 + 1e-9, "refusing what could not be answered in time keeps every answer in time");
        need(notInTime.goodput(100.0) >= 97.0, "and goodput stays near 100 a second, but " + notInTime.goodput(100.0));
        need(notInTime.refusedShare() >= 1 - 100.0 / 130 - 0.005 && notInTime.refusedShare() <= 0.245, "and about 23 percent are refused");
        need(waitedAsLong.goodput(100.0) <= 0.7 * notInTime.goodput(100.0), "refusing only what has waited as long as the deadline should leave a good share of the answers late, goodput " + waitedAsLong.goodput(100.0));
        need(waitedAsLong.served > notInTime.served * 0.9, "both rules admit about the same amount of work");
        notes.append("refusing the old (no limit, fixed 10 ms): if it has waited 1 s already: goodput " + String.format("%.1f", waitedAsLong.goodput(100.0)) + " a second of " + String.format("%.1f", waitedAsLong.served / 100.0) + " admitted; if it could not be answered in time: goodput " + String.format("%.1f", notInTime.goodput(100.0)) + " of " + String.format("%.1f", notInTime.served / 100.0) + " admitted\n");

        // 7. a limit that is fixed while the system slows: service 20 ms, so the capacity is 50 a second
        Run fixedLimit = simulate(new Random(1690L), Cfg.of(130, 0.02, false, 20, 100.0));
        Run followsCapacity = simulate(new Random(1691L), Cfg.of(130, 0.02, false, 10, 100.0));
        Cfg adapt = Cfg.of(130, 0.02, false, 20, 100.0);            // starts from the old limit
        adapt.adaptive = true;
        Run adaptive = simulate(new Random(1692L), adapt);
        need(fixedLimit.maxTime <= 20 * 0.02 + 1e-9 && fixedLimit.maxTime >= 0.95 * 20 * 0.02, "limit 20 at 20 ms of service should let an answer take up to 0.4 s, but " + fixedLimit.maxTime);
        need(followsCapacity.maxTime <= 10 * 0.02 + 1e-9 && followsCapacity.maxTime >= 0.95 * 10 * 0.02, "limit 10 at 20 ms of service should keep every answer within 0.2 s, but " + followsCapacity.maxTime);
        need(Math.abs(fixedLimit.goodput(100.0) - followsCapacity.goodput(100.0)) <= 2.0, "both limits should keep goodput near the capacity of 50 a second");
        double meanLimit = adaptive.lateLimitSum / adaptive.lateN;
        need(meanLimit >= 7 && meanLimit <= 12, "a limit that follows latency should settle near 10, but its mean over the last 30 s is " + meanLimit);
        need(adaptive.lateMax <= 0.30, "after settling no answer should take over 0.3 s, but " + adaptive.lateMax);
        need(adaptive.goodput(100.0) >= 47.0, "the limit that follows latency should keep goodput near 50 a second, but " + adaptive.goodput(100.0));
        notes.append("service doubled to 20 ms: limit 20 lets an answer take " + String.format("%.3f", fixedLimit.maxTime) + " s, limit 10 only " + String.format("%.3f", followsCapacity.maxTime) + " s; a limit that starts at 20 and follows latency settles near " + String.format("%.1f", meanLimit) + " (slowest answer in the last 30 s " + String.format("%.3f", adaptive.lateMax) + " s); goodput " + String.format("%.1f", fixedLimit.goodput(100.0)) + ", " + String.format("%.1f", followsCapacity.goodput(100.0)) + " and " + String.format("%.1f", adaptive.goodput(100.0)) + " a second\n");

        System.out.println("OK B-load-shedding checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
