// V1 · 2026-12-23 15:39 CST
package atlas;

import java.util.function.DoubleUnaryOperator;
import java.util.function.ToDoubleFunction;

/** E_p[f(X)] estimated with draws from another distribution q, each weighted by p(x) / q(x). */
public class ImportanceSampling {
    /** drawQ gives one draw from q; returns {estimate, standard error} of the mean of f(x) · p(x) / q(x). */
    public static double[] importanceSampling(DoubleUnaryOperator f, DoubleUnaryOperator p, DoubleUnaryOperator q,
                                              ToDoubleFunction<SeededRandomness> drawQ, long seed, int n) {
        return MonteCarloEstimate.monteCarloEstimate(r -> {
            double x = drawQ.applyAsDouble(r);
            return f.applyAsDouble(x) * p.applyAsDouble(x) / q.applyAsDouble(x);
        }, seed, n);
    }

    /** One draw from the exponential distribution with the given rate: invert its cumulative chance at a uniform u. */
    public static double exponential(SeededRandomness r, double rate) {
        return -Math.log(1 - r.nextDouble()) / rate;
    }

    /** P(X > cut) for X exponential with rate 1, drawn directly (rate 1) or from a wider q (rate qRate). */
    public static double[] tail(double cut, double qRate, long seed, int n) {
        return importanceSampling(x -> x > cut ? 1 : 0, x -> Math.exp(-x), x -> qRate * Math.exp(-qRate * x),
                r -> exponential(r, qRate), seed, n);
    }
}
