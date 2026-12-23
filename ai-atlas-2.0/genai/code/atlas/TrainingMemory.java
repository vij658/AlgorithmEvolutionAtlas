// V1 · 2026-12-23 15:34 CST
package atlas;

/** Numbers one training step must hold: weights, gradients, two optimiser averages, saved activations. */
public class TrainingMemory {
    /** Saved per block and sequence of n tokens: 8 tables of n x d, h tables of n x n, one of n x dff. */
    public static long activationNumbers(long n, long d, long heads, long layers, long dff) {
        return layers * (8 * n * d + heads * n * n + n * dff);
    }

    /** The optimiser's own numbers, counted from its arrays: two per weight. */
    public static long optimiserNumbers(TrainingStep.State state) {
        return (long) state.m.length + state.v.length;
    }

    /** Bytes for P weights (weights, gradients, two averages) and the saved activations. */
    public static long trainingMemory(long parameters, long activations, int weightBits, int activationBits) {
        return Math.addExact(BytesFromBits.bytesFromBits(Math.multiplyExact(4L, parameters), weightBits),
                BytesFromBits.bytesFromBits(activations, activationBits));
    }
}
