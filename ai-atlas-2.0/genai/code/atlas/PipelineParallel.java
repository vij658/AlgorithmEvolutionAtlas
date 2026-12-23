// V1 · 2026-12-23 15:34 CST
package atlas;

/** Consecutive layers form stages; small slices of the batch flow through them one behind another. */
public class PipelineParallel {
    /** Time until the last of m slices leaves the last stage, for one direction. */
    public static double pipelineParallel(double[] stageTime, int m) {
        double[] free = new double[stageTime.length];
        for (int slice = 0; slice < m; slice++) {
            double ready = 0;
            for (int s = 0; s < stageTime.length; s++) {
                ready = Math.max(ready, free[s]) + stageTime[s];
                free[s] = ready;
            }
        }
        return free[stageTime.length - 1];
    }

    /** The smallest possible cost of the slowest stage when layers are cut into at most s runs. */
    public static double bestCut(double[] layerCost, int s) {
        double[] best = new double[layerCost.length + 1];
        java.util.Arrays.fill(best, Double.POSITIVE_INFINITY);
        best[0] = 0;
        for (int stage = 0; stage < s; stage++) {
            for (int end = layerCost.length; end > 0; end--) {
                double run = 0;
                for (int from = end - 1; from >= 0; from--) {
                    run += layerCost[from];
                    best[end] = Math.min(best[end], Math.max(best[from], run));
                }
            }
        }
        return best[layerCost.length];
    }

    /** Bytes of one stage: its own weights and optimiser numbers, and the activations it keeps. */
    public static long stageBytes(long stageParameters, long stageActivations, int bits) {
        return TrainingMemory.trainingMemory(stageParameters, stageActivations, bits, bits);
    }
}
