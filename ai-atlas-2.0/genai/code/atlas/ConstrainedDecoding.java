// V1 · 2026-12-23 15:26 CST
package atlas;

/** A small machine says which tokens may come next; the others get probability 0 before the draw. */
public class ConstrainedDecoding {
    /** next[state][token] is the state after the token, or -1 where the token would break the format. */
    public static double[] mask(double[] p, int[] allowedRow) {
        double[] q = new double[p.length];
        double sum = 0;
        for (int t = 0; t < p.length; t++) {
            q[t] = allowedRow[t] >= 0 ? p[t] : 0;
            sum += q[t];
        }
        if (!(sum > 0)) {
            throw new IllegalStateException("no allowed token has any probability");
        }
        for (int t = 0; t < p.length; t++) {
            q[t] /= sum;
        }
        return q;
    }

    /** Writes until state end is reached; u holds one uniform number per token. */
    public static int[] constrainedDecoding(int[] prompt, int[][] next, int end, double temperature, double[] u,
            double[][] table, TransformerBlock.Weights[] blocks, double[] gain, double[] shift) {
        int[] ids = prompt.clone();
        int state = 0;
        for (int i = 0; state != end; i++) {
            if (i == u.length) {
                throw new IllegalStateException("out of length before the format was complete");
            }
            double[][] p = DecoderLanguageModel.decoderLanguageModel(ids, table, blocks, gain, shift);
            double[] q = mask(p[p.length - 1], next[state]);
            int token = TemperatureSampling.temperatureSampling(q, temperature, u[i]);
            ids = java.util.Arrays.copyOf(ids, ids.length + 1);
            ids[ids.length - 1] = token;
            state = next[state][token];
        }
        return java.util.Arrays.copyOfRange(ids, prompt.length, ids.length);
    }
}
