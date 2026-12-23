// V1 · 2026-12-23 15:43 CST
package atlas;

import java.util.Arrays;
import java.util.List;
import java.util.function.IntToDoubleFunction;

/** Read query and passage as one sequence, give the pair one number, and sort a short list by it. */
public class Reranking {
    /** The block's mask lets a row see earlier rows only, so the score is read from the last row. */
    public static double score(double[][] table, List<int[]> merges, String query, String passage,
            TransformerBlock.Weights w, double[] head, double bias) {
        double[][] q = TokenEmbedding.tokenEmbedding(table, merges, query);
        double[][] p = TokenEmbedding.tokenEmbedding(table, merges, passage);
        if (p.length == 0) {
            throw new IllegalArgumentException("an empty passage cannot be scored");
        }
        double[][] joint = Arrays.copyOf(q, q.length + p.length);
        System.arraycopy(p, 0, joint, q.length, p.length);
        double[][] out = TransformerBlock.transformerBlock(joint, w);
        return PassageEmbedding.dot(head, out[out.length - 1]) + bias;
    }

    /** The k best of the short list; a tie keeps the order the first search gave. */
    public static int[] reranking(int[] shortlist, IntToDoubleFunction score, int k) {
        double[] s = new double[shortlist.length];
        Integer[] place = new Integer[shortlist.length];
        for (int i = 0; i < shortlist.length; i++) {
            s[i] = score.applyAsDouble(shortlist[i]);
            place[i] = i;
        }
        Arrays.sort(place, (a, b) -> Double.compare(s[b], s[a]));
        int[] ids = new int[Math.min(k, place.length)];
        for (int r = 0; r < ids.length; r++) {
            ids[r] = shortlist[place[r]];
        }
        return ids;
    }

    /** First stage: merged search for n ids. Second stage: the closer score on those n only. */
    public static int[] search(String[] passages, double[][] vectors, String query, double[] queryVector, int n,
            IntToDoubleFunction score, int k) {
        int[] shortlist = HybridRetrieval.hybridRetrieval(passages, vectors, query, queryVector, n, 60, n);
        return reranking(shortlist, score, k);
    }
}
