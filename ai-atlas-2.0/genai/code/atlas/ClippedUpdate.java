// V1 · 2026-12-23 15:43 CST
package atlas;

/** Several passes over one batch of drawn answers: compare with a baseline and stop pushing far ratios. */
public class ClippedUpdate {
    /** min(ratio A, clip(ratio, 1 - eps, 1 + eps) A). */
    public static double surrogate(double ratio, double advantage, double eps) {
        double clipped = Math.max(1 - eps, Math.min(1 + eps, ratio));
        return Math.min(ratio * advantage, clipped * advantage);
    }

    /**
     * drawn[n] is an answer drawn from the old model; reward[a] its (already penalised) reward; baseline the
     * value expected before answering. theta starts at the old model's scores; the new scores are returned.
     */
    public static double[] clippedUpdate(double[] theta, int[] drawn, double[] reward, double baseline,
            double eps, double rate, int passes) {
        double[] old = AnswerReinforcement.policy(theta);
        double[] now = theta.clone();
        for (int s = 0; s < passes; s++) {
            double[] p = AnswerReinforcement.policy(now);
            double[] g = new double[p.length];
            for (int d : drawn) {
                double ratio = p[d] / old[d];
                double advantage = reward[d] - baseline;
                if (advantage > 0 ? ratio < 1 + eps : ratio > 1 - eps) {
                    for (int a = 0; a < p.length; a++) {
                        g[a] += ratio * advantage * ((a == d ? 1 : 0) - p[a]) / drawn.length;
                    }
                }
            }
            for (int a = 0; a < now.length; a++) {
                now[a] += rate * g[a];
            }
        }
        return now;
    }
}
