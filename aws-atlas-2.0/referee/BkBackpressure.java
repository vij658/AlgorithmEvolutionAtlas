// V1 · 2026-12-22 07:55 CST
import java.util.*;

/**
 * Referee for B-backpressure: producers send 150 a second and the consumers do 100; the line grows by 50 a second; after an
 * hour it holds 180,000 messages; a bound makes "full" a visible event. One first come first served line, consumers that are
 * never idle while the line is not empty. Checked here:
 *  1. the pressure, in fixed steps (no randomness), at 10, 20, 30, 40, 50 and 60 minutes: the line holds 50 t messages; a
 *     message arriving now would wait 50 t / 100 s (1,800 s after an hour); the OLDEST message in the line has waited only
 *     t x 50 / 150 (1,200 s after an hour: the consumers have taken 360,000 of the 540,000, and message 360,000 arrived at
 *     2,400 s); so the age of the oldest is the wait of a new message times service rate / arrival rate (2 / 3) at every moment;
 *  2. the same with random arrivals (Poisson) and random service times (mean 10 ms), within 6 sigma;
 *  3. a bound of B messages fills in B / 50 s (300: 6 s, 3,000: 60 s, 30,000: 10 minutes, 1,000,000: 20,000 s), when it fills
 *     the oldest has waited B / 150 s and a new message would wait B / 100 s (3,000: 20 s and 30 s; 1,000,000: 6,667 s and
 *     10,000 s);
 *  4. a run of an hour with random times and a bound of 3,000: a third of the arrivals are refused after the first minute, no
 *     admitted message takes much over 30 s, the line never holds more than the bound; without a bound the mean wait is a
 *     quarter of an hour (T / 4) and the last arrival waits 1,800 s.
 */
public class BkBackpressure {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-backpressure " + why);
            System.exit(1);
        }
    }

    static final double A = 150.0, C = 100.0;                 // arrivals and service a second

    /** How many entries of the increasing array are at most t. */
    static int countAtMost(double[] v, int n, double t) {
        int lo = 0, hi = n;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (v[mid] <= t) lo = mid + 1; else hi = mid;
        }
        return lo;
    }

    /** A first come first served line: message j arrives at arrival[j] and takes service[j]. */
    static class Line {
        final int n;
        final double[] arrival, finish;

        Line(double[] arrival, double[] service, int n) {
            this.n = n;
            this.arrival = arrival;
            this.finish = new double[n];
            double last = 0;
            for (int j = 0; j < n; j++) {
                last = Math.max(arrival[j], last) + service[j];
                finish[j] = last;
            }
        }

        int arrived(double t) { return countAtMost(arrival, n, t); }
        int served(double t) { return countAtMost(finish, n, t); }
        int queued(double t) { return arrived(t) - served(t); }
        /** How long the oldest message still in the line has been in it at time t. */
        double ageOfOldest(double t) { int s = served(t); return s < arrived(t) ? t - arrival[s] : 0; }
        /** How long a message that arrives at time t waits before it starts: until everything already in the line is done. */
        double waitOfNew(double t) { int a = arrived(t); return a == 0 ? 0 : Math.max(finish[a - 1] - t, 0); }
    }

    /** Poisson arrivals and exponential service times; the line is one first come first served queue with room for 'bound' (0 = no bound). */
    static double[] bounded(long seed, int bound, double horizon) {
        Random rnd = new Random(seed);
        ArrayDeque<Double> finishes = new ArrayDeque<>();
        double t = 0, last = 0, sumTime = 0, maxLine = 0, firstRefusal = -1, lastTime = 0;
        long arrivals = 0, refused = 0, admitted = 0;
        while (true) {
            t += -Math.log(1.0 - rnd.nextDouble()) / A;
            if (t >= horizon) break;
            arrivals++;
            while (!finishes.isEmpty() && finishes.peekFirst() <= t) finishes.pollFirst();
            if (bound > 0 && finishes.size() >= bound) {
                refused++;
                if (firstRefusal < 0) firstRefusal = t;
                continue;
            }
            double s = -Math.log(1.0 - rnd.nextDouble()) / C;
            last = Math.max(t, last) + s;
            finishes.addLast(last);
            admitted++;
            sumTime += last - t;
            lastTime = last - t;
            maxLine = Math.max(maxLine, finishes.size());
        }
        return new double[]{refused / (double) arrivals, sumTime / admitted, maxLine, firstRefusal, lastTime};
    }

    public static void main(String[] args) {
        // 1. the pressure, in fixed steps
        int n = (int) (A * 3600) + 1;                             // the messages that arrive in the first hour, the one at time 0 included
        double[] arr = new double[n], svc = new double[n];
        for (int j = 0; j < n; j++) { arr[j] = j / A; svc[j] = 1.0 / C; }
        Line fixed = new Line(arr, svc, n);
        StringBuilder table = new StringBuilder();
        for (double t : new double[]{600, 1200, 1800, 2400, 3000, 3600}) {
            int queued = fixed.queued(t);
            double age = fixed.ageOfOldest(t), wait = fixed.waitOfNew(t);
            need(Math.abs(queued - (A - C) * t) <= 2, "after " + t + " s the line should hold " + (A - C) * t + " messages, but " + queued);
            need(Math.abs(wait - (A - C) * t / C) <= 0.02, "after " + t + " s a new message should wait " + (A - C) * t / C + " s, but " + wait);
            need(Math.abs(age - t * (A - C) / A) <= 0.02, "after " + t + " s the oldest should have waited " + t * (A - C) / A + " s, but " + age);
            need(Math.abs(age / wait - C / A) <= 1e-3, "the age of the oldest should be " + C / A + " of the wait of a new message, but " + age / wait);
            table.append(String.format(" %.0f s: %d queued, new waits %.1f, oldest %.1f;", t, queued, wait, age));
        }
        int hourQueued = fixed.queued(3600);
        double hourAge = fixed.ageOfOldest(3600), hourWait = fixed.waitOfNew(3600);
        need(Math.abs(hourQueued - 180_000) <= 2 && Math.abs(hourWait - 1800) <= 0.02 && Math.abs(hourAge - 1200) <= 0.02, "after an hour: 180,000 queued, a new message waits 1,800 s, the oldest has waited 1,200 s");
        need(Math.abs(hourAge - 180_000.0 / C) > 500, "the oldest message has NOT waited 180,000 / 100 = 1,800 s after an hour");
        notes.append("fixed steps, 150 a second against 100:" + table + "\n");

        // 2. random arrivals and service times
        Random rnd = new Random(1551L);
        int cap = (int) (A * 3600 * 1.05) + 1000;
        double[] arr2 = new double[cap], svc2 = new double[cap];
        int m = 0;
        double clock = 0;
        while (true) {
            clock += -Math.log(1.0 - rnd.nextDouble()) / A;
            if (clock > 3600) break;
            arr2[m] = clock;
            svc2[m] = -Math.log(1.0 - rnd.nextDouble()) / C;
            m++;
        }
        Line random = new Line(arr2, svc2, m);
        int q = random.queued(3600);
        double ageR = random.ageOfOldest(3600), waitR = random.waitOfNew(3600);
        double sigma = Math.sqrt((A + C) * 3600);                 // the line is arrivals minus completions, both Poisson counts
        need(Math.abs(q - 180_000) <= 6 * sigma, "random: the line after an hour should be near 180,000, but " + q);
        need(Math.abs(waitR - 1800) <= 60, "random: a new message should wait near 1,800 s, but " + waitR);
        need(Math.abs(ageR - 1200) <= 40, "random: the oldest should have waited near 1,200 s, but " + ageR);
        need(Math.abs(ageR / waitR - C / A) <= 0.05, "random: the age of the oldest should be about 2/3 of the wait of a new message, but " + ageR / waitR);
        notes.append(String.format("random times, one hour: %d queued, a new message waits %.0f s, the oldest has waited %.0f s (ratio %.3f)\n", q, waitR, ageR, ageR / waitR));

        // 3. a bound: when it fills and what the wait is then
        StringBuilder bt = new StringBuilder();
        for (long B : new long[]{300, 3000, 30000, 1_000_000}) {
            double fillExpected = B / (A - C);                    // worked out first
            long i = 0;
            double t = 0;
            while (true) {
                t = i / A;
                long queue = i + 1 - (long) Math.floor(C * t + 1e-9);
                if (queue >= B) break;
                i++;
            }
            double age = t - Math.floor(C * t + 1e-9) / A;
            double wait = (i + 1) / C - t;                        // the last message in the line is message i; it ends at (i + 1) / C
            need(Math.abs(t - fillExpected) <= 0.05, "a bound of " + B + " should fill in " + fillExpected + " s, but " + t);
            need(Math.abs(age - B / A) <= 0.05, "when " + B + " fills the oldest should have waited " + B / A + " s, but " + age);
            need(Math.abs(wait - B / C) <= 0.05, "when " + B + " fills a new message should wait " + B / C + " s, but " + wait);
            bt.append(String.format(" %d: fills in %.1f s, oldest %.1f s, new waits %.1f s;", B, t, age, wait));
        }
        need(1_000_000 / (A - C) == 20_000.0 && 1_000_000 / C == 10_000.0, "1,000,000 messages: 20,000 s to fill and 10,000 s of waiting when full");
        notes.append("a bound fills in B / 50 s:" + bt + "\n");

        // 4. an hour with random times, with and without a bound of 3,000
        double[] withBound = bounded(1552L, 3000, 3600);
        double[] without = bounded(1553L, 0, 3600);
        double fillAt = 3000 / (A - C);
        double expectedRefused = (A - C) * (3600 - fillAt) / (A * 3600);   // a third of the arrivals after the first minute
        need(Math.abs(withBound[0] - expectedRefused) <= 0.01, "with a bound a third of the arrivals after the first minute are refused: " + withBound[0] + " should be near " + expectedRefused);
        need(withBound[2] <= 3000, "the line never holds more than the bound, but " + withBound[2]);
        need(Math.abs(withBound[3] - fillAt) <= 15, "the first refusal should come near " + fillAt + " s, but " + withBound[3]);
        need(withBound[1] >= 28.5 && withBound[1] <= 31.0, "with a bound of 3,000 the mean time in the line should be near 30 s, but " + withBound[1]);
        need(withBound[4] >= 28 && withBound[4] <= 33, "with a bound of 3,000 the last message should take near 30 s, but " + withBound[4]);
        need(Math.abs(without[1] - 900) <= 60, "without a bound the mean time should be near a quarter of an hour (900 s), but " + without[1]);
        need(Math.abs(without[4] - 1800) <= 60, "without a bound the last message should take near 1,800 s, but " + without[4]);
        need(without[0] == 0 && without[1] > 20 * withBound[1], "without a bound nothing is refused and the wait is more than twenty times longer");
        notes.append(String.format("random times, one hour, bound 3,000: %.2f%% refused (expected %.2f%%), first refusal at %.1f s, mean time %.1f s, last %.1f s, line at most %.0f; no bound: mean time %.0f s, last %.0f s\n",
                100 * withBound[0], 100 * expectedRefused, withBound[3], withBound[1], withBound[4], withBound[2], without[1], without[4]));

        System.out.println("OK B-backpressure checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
