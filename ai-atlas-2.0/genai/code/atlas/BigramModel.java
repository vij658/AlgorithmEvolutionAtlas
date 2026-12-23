// V1 · 2026-12-23 14:58 CST
package atlas;

import java.util.List;

/** Next-token shares counted from pairs: row = the token before, column = the token after. */
public class BigramModel {
    /** c[before[i]][next[i]] counts the pairs; rows is the number of contexts, v the vocabulary size. */
    public static long[][] count(int[] before, int[] next, int rows, int v) {
        long[][] c = new long[rows][v];
        for (int i = 0; i < next.length; i++) {
            c[before[i]][next[i]]++;
        }
        return c;
    }

    /** Each count over its row total. A row that was never seen stays all zero. */
    public static double[] shares(long[] row) {
        long total = 0;
        for (long x : row) {
            total += x;
        }
        double[] p = new double[row.length];
        for (int j = 0; j < row.length && total > 0; j++) {
            p[j] = (double) row[j] / total;
        }
        return p;
    }

    /** p[a][b] is the share of b among the tokens that followed a; id vocab.length means unknown. */
    public static double[][] bigramModel(String[] vocab, String text) {
        List<Integer> ids = CharacterTokens.characterTokens(vocab, text);
        int n = Math.max(ids.size() - 1, 0);
        int[] before = new int[n];
        int[] next = new int[n];
        for (int i = 0; i < n; i++) {
            before[i] = ids.get(i);
            next[i] = ids.get(i + 1);
        }
        long[][] c = count(before, next, vocab.length + 1, vocab.length + 1);
        double[][] p = new double[c.length][];
        for (int a = 0; a < c.length; a++) {
            p[a] = shares(c[a]);
        }
        return p;
    }
}
