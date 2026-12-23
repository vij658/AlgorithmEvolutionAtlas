// V1 · 2026-12-23 15:26 CST
package atlas;

/** A prompt is read in one pass; an answer costs one pass for each new token. */
public class PrefillAndDecode {
    /** One pass over the whole prompt; returns the distribution of the first new token. */
    public static double[] prefill(int[] prompt, double[][] table, TransformerBlock.Weights[] blocks,
            double[] gain, double[] shift) {
        double[][] p = DecoderLanguageModel.decoderLanguageModel(prompt, table, blocks, gain, shift);
        return p[p.length - 1];
    }

    /** Greedy writing: token t + 1 cannot start before token t is chosen. */
    public static int[] prefillAndDecode(int[] prompt, int newTokens, double[][] table, TransformerBlock.Weights[] blocks,
            double[] gain, double[] shift) {
        int[] ids = java.util.Arrays.copyOf(prompt, prompt.length + newTokens);
        for (int n = prompt.length; n < ids.length; n++) {
            double[] p = prefill(java.util.Arrays.copyOf(ids, n), table, blocks, gain, shift);
            for (int t = 1; t < p.length; t++) {
                if (p[t] > p[ids[n]]) {
                    ids[n] = t;
                }
            }
        }
        return java.util.Arrays.copyOfRange(ids, prompt.length, ids.length);
    }

    /** Least seconds for a pass over n new tokens: 2 operations per weight per token, weights read once. */
    public static double passFloor(long n, long parameters, int bytesPerWeight, double rate, double bandwidth) {
        return TrafficFloor.trafficFloor(2.0 * parameters * n, (double) parameters * bytesPerWeight, rate, bandwidth);
    }

    /** The number of tokens in one pass at which arithmetic and reading take equally long. */
    public static double balanceTokens(int bytesPerWeight, double rate, double bandwidth) {
        return bytesPerWeight * rate / (2 * bandwidth);
    }
}
