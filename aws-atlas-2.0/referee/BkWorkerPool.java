// V1 · 2026-12-22 08:39 CST
import java.util.*;

/**
 * Referee for B-worker-pool: requests arrive at 2,000 a second and each holds a worker 0.2 s, so Little's law gives
 * 2,000 x 0.2 = 400 workers busy on average. The page calls 400 the workers needed. With random arrivals the pool must hold more
 * than the average, or the line in front grows without limit. Model: Poisson arrivals, exponential holding times (mean 0.2 s),
 * c workers, one first-in-first-out line (an M/M/c queue). The offered load is a = 2,000 x 0.2 = 400.
 * Exact chance that a request has to wait: Erlang C, from the Erlang B recursion B(k) = a B(k-1) / (k + a B(k-1)) and
 * C = c B(c) / (c - a (1 - B(c))); at c = a it is 1.
 * Worked out first, with the square-root rule (Halfin and Whitt): with beta = (c - a) / sqrt(a), C is about 1 / (1 + beta Phi(beta) / phi(beta)):
 *  - c = 420, beta = 1: Phi / phi = 0.8413 / 0.2420 = 3.48, C = 0.223;
 *  - c = 440, beta = 2: 0.9772 / 0.05399 = 18.1, C = 1 / 37.2 = 0.027;
 *  - c = 445, beta = 2.25: 0.9878 / 0.03174 = 31.1, C = 1 / 71 = 0.014;
 *  - c = 460, beta = 3: 0.99865 / 0.004432 = 225, C = 1 / 676 = 0.0015.
 *  - for C = 1 percent, beta is about 2.38, so c = a + 2.38 sqrt(a): a = 400 needs about 448 (12 percent more), a = 40 about 55
 *    (38 percent), a = 4,000 about 4,150 (3.8 percent).
 * The mean wait in the line is C / (c mu - lambda): at c = 420, 0.223 / 100 = 2.2 ms; at c = 440, 0.027 / 200 = 0.14 ms.
 * At c = 400 the line is a random walk held at 0, with variance rate lambda + c mu = 4,000 a second, so after 100 s about
 * 0.8 x sqrt(400,000) = 500 requests wait and the mean wait is about 0.25 s, more than the 0.2 s service.
 * One server at 90 percent busy: mean wait rho / (mu - lambda) = 0.9 / (5 x 0.1) x ... = 1.8 s with 0.2 s service.
 */
public class BkWorkerPool {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-worker-pool " + why);
            System.exit(1);
        }
    }

    static double erlangC(double a, int c) {
        double b = 1;
        for (int k = 1; k <= c; k++) b = a * b / (k + a * b);
        return c * b / (c - a * (1 - b));
    }

    /** {share of requests that waited, mean wait over all, mean wait of requests in the second half} */
    static double[] simulate(int c, double lambda, double mu, double seconds, double warm, long seed) {
        Random rnd = new Random(seed);
        PriorityQueue<Double> free = new PriorityQueue<>(2 * c);
        for (int i = 0; i < c; i++) free.add(0.0);
        double t = 0, sumWait = 0, lateSum = 0;
        long n = 0, waited = 0, lateN = 0;
        while (true) {
            t += -Math.log(1 - rnd.nextDouble()) / lambda;
            if (t >= seconds) break;
            double f = free.poll();
            double start = Math.max(t, f);
            double w = start - t;
            free.add(start + (-Math.log(1 - rnd.nextDouble()) / mu));
            if (t >= warm) { n++; if (w > 0) waited++; sumWait += w; }
            if (t >= seconds / 2) { lateN++; lateSum += w; }
        }
        return new double[]{waited / (double) n, sumWait / n, lateSum / lateN};
    }

    static int smallestFor(double a, double target) {
        int c = (int) Math.floor(a) + 1;
        while (erlangC(a, c) > target) c++;
        return c;
    }

    public static void main(String[] args) {
        final double a = 2000 * 0.2, mu = 5.0, lambda = 2000.0;
        need(Math.abs(a - 400) < 1e-9, "Little's law: 2,000 x 0.2 = 400 busy on average");

        // exact chances against the square-root rule worked out by hand
        double c420 = erlangC(a, 420), c440 = erlangC(a, 440), c445 = erlangC(a, 445), c460 = erlangC(a, 460);
        need(Math.abs(erlangC(a, 400) - 1.0) < 1e-9, "with exactly 400 workers every request waits in the long run, but " + erlangC(a, 400));
        need(c420 > 0.17 && c420 < 0.28, "420 workers: about 0.22 of requests wait, but " + c420);
        need(c440 > 0.020 && c440 < 0.034, "440 workers: about 0.027 of requests wait, but " + c440);
        need(c445 > 0.010 && c445 < 0.019, "445 workers: about 0.014 of requests wait, but " + c445);
        need(c460 > 0.0010 && c460 < 0.0021, "460 workers: about 0.0015 of requests wait, but " + c460);
        notes.append(String.format("exact chance a request waits, a = 400: c=420 %.4f, c=440 %.4f, c=445 %.4f, c=460 %.5f%n", c420, c440, c445, c460));

        // the workers that keep the wait to 1 request in 100, and the margin as a share
        int n40 = smallestFor(40, 0.01), n400 = smallestFor(400, 0.01), n4000 = smallestFor(4000, 0.01);
        need(n400 >= 444 && n400 <= 452, "400 busy: about 448 workers for 1 request in 100 waiting, but " + n400);
        need(n40 >= 52 && n40 <= 59, "40 busy: about 55 workers for 1 request in 100 waiting, but " + n40);
        need(n4000 >= 4138 && n4000 <= 4162, "4,000 busy: about 4,150 workers for 1 request in 100 waiting, but " + n4000);
        need((n40 - 40) / 40.0 > 0.30 && (n400 - 400) / 400.0 > 0.09 && (n400 - 400) / 400.0 < 0.15 && (n4000 - 4000) / 4000.0 < 0.045,
                "the margin shrinks as 1 / sqrt(load): " + n40 + ", " + n400 + ", " + n4000);
        notes.append(String.format("workers for 1 request in 100 waiting: busy 40 -> %d (%.0f%% more), 400 -> %d (%.1f%%), 4,000 -> %d (%.1f%%)%n",
                n40, 100.0 * (n40 - 40) / 40, n400, 100.0 * (n400 - 400) / 400, n4000, 100.0 * (n4000 - 4000) / 4000));

        // mean wait in the line, formula against hand figures
        double wq420 = c420 / (420 * mu - lambda), wq440 = c440 / (440 * mu - lambda), wq445 = c445 / (445 * mu - lambda);
        need(wq420 > 0.0015 && wq420 < 0.0035, "420 workers: the mean wait should be about 2.2 ms, but " + wq420);
        need(wq440 > 0.00008 && wq440 < 0.0002, "440 workers: the mean wait should be about 0.14 ms, but " + wq440);
        need(wq445 < 0.0005, "445 workers (90 percent busy): the mean wait should be about 0.06 ms, but " + wq445);
        double oneServer = 0.9 / (mu * (1 - 0.9));   // rho / (mu - lambda) for one server at 90 percent busy
        need(Math.abs(oneServer - 1.8) < 1e-9, "one server at 90 percent busy: the mean wait is 1.8 s with a 0.2 s service");
        notes.append(String.format("mean wait in the line: c=420 %.2f ms, c=440 %.3f ms, c=445 (90%% busy) %.3f ms; one server at 90%% busy %.1f s%n", wq420 * 1e3, wq440 * 1e3, wq445 * 1e3, oneServer));

        // a seeded run against the exact chance
        double seconds = 600, warm = 30;
        double effective = (seconds - warm) / 0.2;      // one correlation time is about one service time
        int[] sizes = {420, 440, 460};
        double[] exact = {c420, c440, c460};
        for (int i = 0; i < sizes.length; i++) {
            double[] r = simulate(sizes[i], lambda, mu, seconds, warm, 1000L + sizes[i]);
            double sd = Math.sqrt(exact[i] * (1 - exact[i]) / effective);
            need(Math.abs(r[0] - exact[i]) <= 6 * sd + 0.001, sizes[i] + " workers: the share that waited should be " + exact[i] + ", but " + r[0]);
            notes.append(String.format("run, %d workers: %.4f of requests waited (exact %.4f), mean wait %.3f ms%n", sizes[i], r[0], exact[i], r[1] * 1e3));
        }
        // exactly 400 workers: the line has no steady size. Its length is about |N(0, 4,000 t)|, mean 50.5 sqrt(t),
        // so the mean wait over t = 100..200 s is about 50.5 x 12.2 / 2,000 = 0.31 s; 20 paths, standard error about 0.04 s
        double sum = 0;
        int paths = 20;
        for (int p = 0; p < paths; p++) sum += simulate(400, lambda, mu, 200, 20, 4000L + p)[2];
        double flatMean = sum / paths;
        double[] roomy = simulate(440, lambda, mu, 200, 20, 4404L);
        need(flatMean > 0.15 && flatMean < 0.5, "400 workers: the mean wait in the second half of 200 s should be about 0.31 s, but " + flatMean);
        need(roomy[2] < 0.002, "440 workers: the mean wait should stay under 2 ms, but " + roomy[2]);
        notes.append(String.format("400 workers, 200 s, mean of %d runs: wait in the second half %.3f s; 440 workers %.5f s%n", paths, flatMean, roomy[2]));

        System.out.println("OK B-worker-pool checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
