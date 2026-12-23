// V1 · 2026-12-23 14:58 CST
package atlas;

import java.util.List;

/** Embeddings of the last c tokens, one tanh layer, then a score per token and a softmax. */
public class NeuralLanguageModel {
    /** w1 is (h x c*d), b1 has h numbers, w2 is (V x h), b2 has V. Returns V probabilities. */
    public static double[] predict(double[][] context, double[][] w1, double[] b1, double[][] w2, double[] b2) {
        int d = context[0].length;
        double[] x = new double[context.length * d];
        for (int i = 0; i < context.length; i++) {
            System.arraycopy(context[i], 0, x, i * d, d);
        }
        double[] hidden = affine(w1, x, b1);
        for (int i = 0; i < hidden.length; i++) {
            hidden[i] = Math.tanh(hidden[i]);
        }
        return softmax(affine(w2, hidden, b2));
    }

    /** The mean next-token loss of a text; its first c tokens serve only as context. */
    public static double neuralLanguageModel(double[][] table, List<int[]> merges, String text, int c,
            double[][] w1, double[] b1, double[][] w2, double[] b2) {
        double[][] rows = TokenEmbedding.tokenEmbedding(table, merges, text);
        List<Integer> ids = SubwordEncoding.subwordEncoding(merges, text);
        double[][] q = new double[rows.length - c][];
        int[] target = new int[rows.length - c];
        for (int i = c; i < rows.length; i++) {
            q[i - c] = predict(java.util.Arrays.copyOfRange(rows, i - c, i), w1, b1, w2, b2);
            target[i - c] = ids.get(i);
        }
        return NextTokenLoss.nextTokenLoss(q, target);
    }

    private static double[] affine(double[][] w, double[] x, double[] b) {
        double[] y = b.clone();
        for (int i = 0; i < w.length; i++) {
            for (int j = 0; j < x.length; j++) {
                y[i] += w[i][j] * x[j];
            }
        }
        return y;
    }

    private static double[] softmax(double[] s) {
        double top = s[0];
        for (double v : s) {
            top = Math.max(top, v);
        }
        double[] p = new double[s.length];
        double sum = 0;
        for (int i = 0; i < s.length; i++) {
            p[i] = Math.exp(s[i] - top);
            sum += p[i];
        }
        for (int i = 0; i < s.length; i++) {
            p[i] /= sum;
        }
        return p;
    }
}
