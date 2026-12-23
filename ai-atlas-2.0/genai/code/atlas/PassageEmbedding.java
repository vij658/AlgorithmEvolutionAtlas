// V1 · 2026-12-23 15:25 CST
package atlas;

import java.util.List;

/** One vector for a text: run the transformer block, average the rows, scale to length 1. */
public class PassageEmbedding {
    public static double[] passageEmbedding(double[][] table, List<int[]> merges, String text,
            TransformerBlock.Weights w) {
        double[][] x = TokenEmbedding.tokenEmbedding(table, merges, text);
        if (x.length == 0) {
            throw new IllegalArgumentException("an empty text has no vector");
        }
        return pool(TransformerBlock.transformerBlock(x, w));
    }

    /** The mean of the rows, divided by its length. */
    public static double[] pool(double[][] rows) {
        double[] mean = new double[rows[0].length];
        for (double[] row : rows) {
            for (int c = 0; c < mean.length; c++) {
                mean[c] += row[c] / rows.length;
            }
        }
        return unit(mean);
    }

    public static double[] unit(double[] v) {
        double length = Math.sqrt(dot(v, v));
        if (length == 0) {
            throw new IllegalArgumentException("a zero vector has no direction");
        }
        double[] out = new double[v.length];
        for (int c = 0; c < v.length; c++) {
            out[c] = v[c] / length;
        }
        return out;
    }

    /** For two vectors of length 1 this is the cosine of the angle between them. */
    public static double dot(double[] a, double[] b) {
        if (a.length != b.length) {
            throw new IllegalArgumentException("vectors differ in length");
        }
        double sum = 0;
        for (int c = 0; c < a.length; c++) {
            sum += a[c] * b[c];
        }
        return sum;
    }
}
