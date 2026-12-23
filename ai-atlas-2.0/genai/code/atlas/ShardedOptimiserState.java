// V1 · 2026-12-23 15:34 CST
package atlas;

/** Each worker owns one slice of the weights and the optimiser averages for that slice only. */
public class ShardedOptimiserState {
    /** The first index of the slice of a worker; slice w ends where slice w + 1 starts. */
    public static int start(int length, int workers, int w) {
        return (int) ((long) length * w / workers);
    }

    public static TrainingStep.State[] states(int length, int workers) {
        TrainingStep.State[] out = new TrainingStep.State[workers];
        for (int w = 0; w < workers; w++) {
            out[w] = new TrainingStep.State(start(length, workers, w + 1) - start(length, workers, w));
        }
        return out;
    }

    /** Sum the gradients, let each owner update its slice, gather the slices again. */
    public static double shardedOptimiserState(double[] weights, TrainingStep.Objective[] shares, int[] tokens,
            TrainingStep.State[] owned, double rate, double decay) {
        double[] total = new double[weights.length];
        double loss = DataParallelTraining.gradient(weights, shares, tokens, total);
        for (int w = 0; w < owned.length; w++) {
            int from = start(weights.length, owned.length, w);
            int to = start(weights.length, owned.length, w + 1);
            double[] slice = java.util.Arrays.copyOfRange(weights, from, to);
            TrainingStep.update(slice, java.util.Arrays.copyOfRange(total, from, to), owned[w], rate, decay);
            System.arraycopy(slice, 0, weights, from, slice.length);
        }
        return loss;
    }

    /** Bytes of weights, gradients and averages per worker when all four are split over p workers. */
    public static long bytesPerWorker(long parameters, long workers, int bits) {
        return TrainingMemory.trainingMemory((parameters + workers - 1) / workers, 0, bits, bits);
    }
}
