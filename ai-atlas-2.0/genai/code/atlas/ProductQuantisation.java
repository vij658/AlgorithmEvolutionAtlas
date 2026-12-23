// V1 · 2026-12-23 15:25 CST
package atlas;

import java.util.Arrays;

/** Cut each vector into equal parts and keep, for each part, only the number of the closest sample. */
public class ProductQuantisation {
    /** books[m][j] is sample j of part m, learned by k-means on that part of the vectors. */
    public static double[][][] train(double[][] v, int parts, int samples, int rounds) {
        if (parts < 1 || v[0].length % parts != 0) {
            throw new IllegalArgumentException("the parts must divide the length");
        }
        double[][][] books = new double[parts][][];
        for (int m = 0; m < parts; m++) {
            double[][] piece = new double[v.length][];
            for (int i = 0; i < v.length; i++) {
                piece[i] = part(v[i], m, parts);
            }
            books[m] = ClusterProbeIndex.train(piece, samples, rounds);
        }
        return books;
    }

    public static double[] part(double[] x, int m, int parts) {
        int len = x.length / parts;
        return Arrays.copyOfRange(x, m * len, (m + 1) * len);
    }

    public static int[] productQuantisation(double[][][] books, double[] x) {
        int[] code = new int[books.length];
        for (int m = 0; m < books.length; m++) {
            code[m] = ClusterProbeIndex.nearest(books[m], part(x, m, books.length));
        }
        return code;
    }

    /** One table per query: the dot product of each query part with each sample of that part. */
    public static double[][] table(double[][][] books, double[] query) {
        double[][] t = new double[books.length][];
        for (int m = 0; m < books.length; m++) {
            double[] q = part(query, m, books.length);
            t[m] = new double[books[m].length];
            for (int j = 0; j < t[m].length; j++) {
                t[m][j] = PassageEmbedding.dot(q, books[m][j]);
            }
        }
        return t;
    }

    /** The score of a coded vector: one table look-up for each part. */
    public static double score(double[][] table, int[] code) {
        double sum = 0;
        for (int m = 0; m < code.length; m++) {
            sum += table[m][code[m]];
        }
        return sum;
    }

    /** Bytes of the codes alone, each vector packed into whole bytes. */
    public static long codeBytes(long vectors, int parts, int bitsPerPart) {
        return Math.multiplyExact(vectors, BytesFromBits.bytesFromBits(parts, bitsPerPart));
    }
}
