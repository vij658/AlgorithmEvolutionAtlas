// V1 · 2026-12-23 15:26 CST
package atlas;

/** The step size of update t: a straight climb, then half a cosine down to a floor. */
public class WarmupAndDecay {
    /** t counts from 0. Needs 0 < warmup < total. */
    public static double warmupAndDecay(int t, double peak, int warmup, int total, double floor) {
        if (warmup < 1 || total <= warmup || t < 0) {
            throw new IllegalArgumentException("need t >= 0 and 0 < warmup < total");
        }
        if (t < warmup) {
            return peak * (t + 1) / warmup;
        }
        double done = Math.min(1.0, (double) (t - warmup) / (total - warmup));
        return floor + (peak - floor) * (1 + Math.cos(Math.PI * done)) / 2;
    }

    /** One training step at the size the schedule gives; the optimiser state knows how many were taken. */
    public static double step(double[] weights, TrainingStep.Objective objective, TrainingStep.State state,
            double peak, int warmup, int total, double floor, double decay) {
        double rate = warmupAndDecay(state.steps, peak, warmup, total, floor);
        return TrainingStep.trainingStep(weights, objective, state, rate, decay);
    }
}
