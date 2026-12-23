// V1 · 2026-12-23 15:34 CST
package atlas;

/** Loss = floor + a N^-alpha + b D^-beta with cost kappa*N*D = budget: the best N and D in closed form. */
public class ComputeBudget {
    /** Returns {N, D}. */
    public static double[] computeBudget(double budget, double kappa, double a, double alpha, double b, double beta) {
        if (!(budget > 0 && kappa > 0 && a > 0 && alpha > 0 && b > 0 && beta > 0)) {
            throw new IllegalArgumentException("need positive numbers");
        }
        double n = Math.pow(alpha * a / (beta * b) * Math.pow(budget / kappa, beta), 1 / (alpha + beta));
        return new double[] {n, budget / (kappa * n)};
    }

    /** The loss above the floor. */
    public static double excess(double n, double d, double a, double alpha, double b, double beta) {
        return a * Math.pow(n, -alpha) + b * Math.pow(d, -beta);
    }

    /**
     * Multiply-adds per training token and per weight: the forward count over one context,
     * times `passes` (the forward pass is 1; the backward pass adds its own share).
     */
    public static double kappa(long context, long vocabulary, long d, long layers, long dff, double passes) {
        return passes * ForwardOperationCount.forwardOperationCount(context, vocabulary, d, layers, dff)
                / context / ParameterCount.parameterCount(vocabulary, d, layers, dff);
    }
}
