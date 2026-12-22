// V1 · 2026-12-21 18:45 CST
import java.util.Random;

/**
 * Referee for Q04, queues explode near full load.
 * Model: one first-come first-served server fed by seeded random arrivals, run customer by customer with the waiting-time
 * recursion (each wait is the previous wait plus its service minus the gap to the next arrival, never below zero).
 */
public class Q04Queue {
    static long checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL Q04 " + what);
            System.exit(1);
        }
        checks++;
    }

    static double exp(Random rnd, double rate) {
        return -Math.log(1 - rnd.nextDouble()) / rate;
    }

    /** Mean time in system over n customers after a warm-up; exponential gaps at rate lambda, service exponential or fixed. */
    static double meanTimeInSystem(Random rnd, double lambda, double mu, boolean fixedService, long n) {
        double wait = 0, total = 0;
        long warm = n / 20;
        for (long i = 0; i < warm + n; i++) {
            double service = fixedService ? 1 / mu : exp(rnd, mu);
            if (i >= warm) total += wait + service;
            wait = Math.max(0, wait + service - exp(rnd, lambda));
        }
        return total / n;
    }

    public static void main(String[] args) {
        Random rnd = new Random(20261221L);
        double mu = 1.0;
        double[] loads = {0.5, 0.8, 0.9};
        long[] runs = {4_000_000L, 8_000_000L, 20_000_000L};
        double previous = 0;
        for (int j = 0; j < loads.length; j++) {
            double lambda = loads[j] * mu;
            double sim = meanTimeInSystem(rnd, lambda, mu, false, runs[j]);
            double formula = 1 / (mu - lambda);
            check(Math.abs(sim - formula) <= 0.05 * formula, "utilisation " + loads[j] + " simulated " + sim + " vs formula " + formula);
            check(sim > previous, "time in system did not grow with load");
            previous = sim;
        }

        // utilisation 1.1: the backlog keeps growing. Average the wait over five equal windows; each must be larger than the last.
        double lambda = 1.1 * mu, wait = 0;
        long window = 400_000L;
        double last = -1;
        for (int w = 0; w < 5; w++) {
            double sum = 0;
            for (long i = 0; i < window; i++) {
                sum += wait;
                wait = Math.max(0, wait + exp(rnd, mu) - exp(rnd, lambda));
            }
            double mean = sum / window;
            check(mean > last, "overloaded wait did not grow in window " + w + ": " + mean);
            last = mean;
        }
        double drift = (1 / mu - 1 / lambda) * 5 * window;   // expected growth of the wait over the whole run
        check(wait > 0.8 * drift, "overloaded wait " + wait + " is far below the drift " + drift);
        check(wait > 1000 * (1 / (mu - 0.9 * mu)), "overloaded wait is not far beyond the stable cases");

        // counter-case: the formula needs random service times too. With a fixed service time at load 0.8 the mean is 3, not 5.
        double fixed = meanTimeInSystem(rnd, 0.8, mu, true, 8_000_000L);
        check(Math.abs(fixed - 3.0) <= 0.05 * 3.0, "fixed service at 0.8 simulated " + fixed + " instead of about 3");
        check(fixed < 0.8 * (1 / (mu - 0.8)), "fixed service matched the random-service formula");
        System.out.println("OK Q04 checks=" + checks);
    }
}
