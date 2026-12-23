// V1 · 2026-12-23 14:19 CST
package atlas;

import java.util.PriorityQueue;

/** Entropy in bits, and a Huffman code whose average length sits between H and H + 1. */
public class Entropy {
    /** H(p) = −Σ p(x)·log2 p(x), with 0·log 0 taken as 0. */
    public static double entropy(double[] p) {
        double h = 0;
        for (double x : p) if (x > 0) h -= x * Math.log(x) / Math.log(2);
        return h;
    }

    /** Code lengths of a Huffman code: merge the two least likely groups until one is left. */
    public static int[] huffmanLengths(double[] p) {
        int m = p.length;
        int[] len = new int[m];
        if (m == 1) { len[0] = 1; return len; }
        PriorityQueue<double[]> q = new PriorityQueue<>((a, b) -> Double.compare(a[0], b[0]));
        int[] group = new int[m];
        for (int k = 0; k < m; k++) { group[k] = k; q.add(new double[] {p[k], k}); }
        int next = m;
        while (q.size() > 1) {
            double[] a = q.poll(), b = q.poll();
            for (int k = 0; k < m; k++)
                if (group[k] == (int) a[1] || group[k] == (int) b[1]) { len[k]++; group[k] = next; }
            q.add(new double[] {a[0] + b[0], next++});
        }
        return len;
    }

    /** The average length Σ p(x)·len(x) of a code, in bits per symbol. */
    public static double averageLength(double[] p, int[] len) {
        double s = 0;
        for (int k = 0; k < p.length; k++) s += p[k] * len[k];
        return s;
    }
}
