// V1 · 2026-12-23 15:34 CST
package atlas;

/** Watch the loss; on a jump or a non-number, return to the last save and leave that batch out. */
public class DivergenceRecovery {
    public static boolean diverged(double loss, double usual, double factor) {
        return Double.isNaN(loss) || Double.isInfinite(loss) || loss > factor * usual;
    }

    /** Trains over the batches from run.position and returns the positions left out. Losses must be positive. */
    public static java.util.Set<Integer> divergenceRecovery(RunCheckpointing.Run run,
            TrainingStep.Objective[] batches, double rate, double decay, double limit, int every, double factor) {
        java.util.Set<Integer> skipped = new java.util.TreeSet<>();
        byte[] saved = RunCheckpointing.runCheckpointing(run);
        double usual = Double.POSITIVE_INFINITY;
        double savedUsual = usual;
        RunCheckpointing.Run now = run;
        while (now.position < batches.length) {
            int at = now.position;
            if (!skipped.contains(at)) {
                double loss;
                try {
                    loss = GradientClipping.step(now.weights, batches[at], now.state, rate, decay, limit);
                } catch (ArithmeticException notFinite) {
                    loss = Double.NaN;
                }
                if (diverged(loss, usual, factor)) {
                    skipped.add(at);
                    now = RunCheckpointing.restore(saved);
                    usual = savedUsual;
                    continue;
                }
                usual = Double.isInfinite(usual) ? loss : 0.9 * usual + 0.1 * loss;
            }
            now.position = at + 1;
            if (now.position % every == 0) {
                saved = RunCheckpointing.runCheckpointing(now);
                savedUsual = usual;
            }
        }
        System.arraycopy(now.weights, 0, run.weights, 0, run.weights.length);
        run.state = now.state;
        run.position = now.position;
        return skipped;
    }
}
