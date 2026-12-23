// V1 · 2026-12-23 15:34 CST
package atlas;

/** Each worker takes a share of the batch; the gradients are averaged by token count; all make one update. */
public class DataParallelTraining {
    /** Fills total with the token-weighted mean of the workers' gradients and returns the mean loss. */
    public static double gradient(double[] weights, TrainingStep.Objective[] shares, int[] tokens, double[] total) {
        long n = 0;
        for (int count : tokens) {
            n += count;
        }
        if (n == 0 || shares.length != tokens.length) {
            throw new IllegalArgumentException("need one token count per worker, and at least one token");
        }
        java.util.Arrays.fill(total, 0);
        double loss = 0;
        for (int w = 0; w < shares.length; w++) {
            double[] own = new double[weights.length];
            double share = (double) tokens[w] / n;
            loss += share * shares[w].lossAndGradient(weights, own);
            for (int i = 0; i < total.length; i++) {
                total[i] += share * own[i];
            }
        }
        return loss;
    }

    public static double dataParallelTraining(double[] weights, TrainingStep.Objective[] shares, int[] tokens,
            TrainingStep.State state, double rate, double decay) {
        double[] total = new double[weights.length];
        double loss = gradient(weights, shares, tokens, total);
        TrainingStep.update(weights, total, state, rate, decay);
        return loss;
    }

    /** Best speed-up of p workers when a fraction of the step cannot be shared. */
    public static double speedUp(double serial, long workers) {
        return SlowestPart.slowestPart(serial, workers);
    }

    /** Numbers each worker sends to sum P gradients by parts: reduce and scatter, then gather. */
    public static double sentPerWorker(long parameters, long workers) {
        return 2.0 * parameters * (workers - 1) / workers;
    }
}
