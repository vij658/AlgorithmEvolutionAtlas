// V1 · 2026-12-23 15:16 CST
package atlas;

/** Multiply-adds of the matrix products of one forward pass of the decoder model over n tokens. */
public class ForwardOperationCount {
    /** Masked attention: a pair (i, j) with j <= i costs d to score and d to average, over all heads. */
    public static long forwardOperationCount(long n, long vocabulary, long d, long layers, long dff) {
        long maps = n * (4 * d * d);
        long pairs = n * (n + 1) / 2;
        long attention = 2 * pairs * d;
        long feedForward = n * (2 * d * dff);
        long head = n * vocabulary * d;
        return layers * (maps + attention + feedForward) + head;
    }

    /** Weights that sit in a matrix, the tied table once: close to all of them. */
    public static long matrixWeights(long vocabulary, long d, long layers, long dff) {
        return ParameterCount.parameterCount(vocabulary, d, layers, dff) - layers * (dff + 5 * d) - 2 * d;
    }
}
