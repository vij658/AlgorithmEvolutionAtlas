// V1 · 2026-12-23 16:05 CST
package atlas;

import java.util.Arrays;
import java.util.function.Function;

/** Does the model give a training text back when shown its beginning? */
public class MemorisedText {
    /** prefix is at least 1. model maps all tokens so far to next-token probabilities. */
    public static boolean memorisedText(Function<int[], double[]> model, int[] text, int prefix) {
        int[] start = Arrays.copyOf(text, prefix);
        return Arrays.equals(GreedyDecoding.generate(model, start, text.length - prefix), text);
    }

    /** The summed -ln p of the true tokens after the prefix. Below ln 2 the text must come back. */
    public static double suffixLoss(Function<int[], double[]> model, int[] text, int prefix) {
        double[][] q = new double[text.length - prefix][];
        int[] target = new int[q.length];
        for (int i = 0; i < q.length; i++) {
            q[i] = model.apply(Arrays.copyOf(text, prefix + i));
            target[i] = text[prefix + i];
        }
        return NextTokenLoss.nextTokenLoss(q, target) * q.length;
    }
}
