// V1 · 2026-12-23 15:43 CST
package atlas;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.DoubleSupplier;
import java.util.function.Function;

/** Number the best passages, write them into the input before the question, and let the model write. */
public class RetrievalAugmentedGeneration {
    /** Cut every document into passages of at most size tokens and turn each back into text. */
    public static String[] passages(List<int[]> merges, String[] documents, int size, int overlap, int window) {
        List<String> out = new ArrayList<>();
        for (String doc : documents) {
            for (List<Integer> piece : Chunking.chunking(merges, doc, size, overlap, window)) {
                out.add(SubwordEncoding.decode(merges, piece));
            }
        }
        return out.toArray(new String[0]);
    }

    /** "[1] text" for the first id, "[2] text" for the second, and so on. */
    public static String numbered(String[] passages, int[] ids) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < ids.length; i++) {
            out.append('[').append(i + 1).append("] ").append(passages[ids[i]]).append('\n');
        }
        return out.toString();
    }

    /** How many of the ranked passages fit, best first, in a prompt of max ids. */
    public static int fits(List<int[]> merges, String instruction, String[] passages, int[] ranked,
            String question, int max) {
        int used = 0;
        while (used < ranked.length) {
            try {
                prompt(merges, instruction, passages, Arrays.copyOf(ranked, used + 1), question, max);
            } catch (IllegalArgumentException full) {
                break;
            }
            used++;
        }
        return used;
    }

    /** Passages and question are one flat string in the user turn. */
    public static List<Integer> prompt(List<int[]> merges, String instruction, String[] passages, int[] ids,
            String question, int max) {
        String turn = FlatInput.flatInput(s -> s, numbered(passages, ids), "Question: " + question);
        return Prompting.prompt(merges, instruction, new String[0][], turn, max);
    }

    public static List<Integer> retrievalAugmentedGeneration(List<int[]> merges, String instruction,
            String[] passages, int[] ranked, String question, int max,
            Function<List<Integer>, double[]> next, double temperature, DoubleSupplier uniform, int limit) {
        int used = fits(merges, instruction, passages, ranked, question, max);
        List<Integer> ids = prompt(merges, instruction, passages, Arrays.copyOf(ranked, used), question, max);
        return Prompting.prompting(merges, ids, next, temperature, uniform, limit);
    }
}
