// V1 · 2026-12-23 14:58 CST
package atlas;

import java.util.Arrays;
import java.util.function.Function;

/** Writes by taking the likeliest next token every time. */
public class GreedyDecoding {
    /** The index of the largest probability; the lowest index wins a tie. */
    public static int greedyDecoding(double[] p) {
        int best = 0;
        for (int i = 1; i < p.length; i++) {
            if (p[i] > p[best]) {
                best = i;
            }
        }
        return best;
    }

    /** model maps all tokens so far to next-token probabilities. Returns the prompt plus steps tokens. */
    public static int[] generate(Function<int[], double[]> model, int[] prompt, int steps) {
        int[] seq = prompt.clone();
        for (int s = 0; s < steps; s++) {
            int next = greedyDecoding(model.apply(seq));
            seq = Arrays.copyOf(seq, seq.length + 1);
            seq[seq.length - 1] = next;
        }
        return seq;
    }
}
