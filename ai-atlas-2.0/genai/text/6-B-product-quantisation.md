<!-- V2 · 2026-12-23 15:36 CST -->
# B-product-quantisation · Short codes for vectors

Layer 6 · level 11 · keep or derive: DERIVE

## The pressure

The index finds fast, but it still holds every vector in full. A million vectors of 768 numbers at 32 bits take about 3 billion bytes, and a larger library no longer fits.

## The block

**Picture.** Cut every vector into equal parts. For each part keep a small book of typical pieces. Store only the page number of the closest piece, part by part.

**Rule.** `code(x)[m] = the sample in book m nearest part m of x; q · x ≈ Σ m table[m][code[m]]` with `table[m][j] = q(part m) · book[m][j]`, M parts and K samples in each book.

**Cost.** a vector takes ⌈M·log2(K)/8⌉ bytes (A-bytes-from-bits), plus K·d numbers for all books once; a query builds M·K entries, then M look-ups and additions per vector.

**Breaks when.** two vectors that must be told apart get the same code: their scores are then equal whatever the query.

**Unlocks.** none yet.

## Logic, Fact and Story

**Logic** One book for whole vectors would need an enormous number of samples to be accurate. With M separate books of K samples each, the parts combine into K^M possible vectors while only M·K samples are stored; this is the product in the name. A dot product is a sum over parts, so each part can be looked up. The books are learned by k-means on each part (B-cluster-probe-index). The answer is approximate; the usual repair is to rescore a short list with full vectors.

**Fact** as of 2026-12-23, F-S2-060: Faiss describes the method as splitting a vector into M pieces, each matched to its own small k-means codebook.

**Story** [label: documented] The Faiss paper credits product quantisation to Jégou and others in 2010 [src: src-douze-2024].

## In numbers

d = 768 at 32 bits, 96 parts of 8 bits: each vector shrinks from 3072 bytes to 96, 32 times smaller, before the books (drill DR-L6a-008). In a tiny run, (1, 0, 0, 1) and (0.9, 0.1, 0, 1) get one code, so a query equal to the first scores both 1.95, where the true scores are 2 and 1.9.

## In code

Uses: `ClusterProbeIndex`, `PassageEmbedding`, `BytesFromBits`

```java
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
```

## On the shelf

No NumPy or PyTorch name.

## Referee

`referee/BkProductQuantisation.java` finds each nearest sample and each score again from the rebuilt vector, checks code bytes against packed bits, equal scores for equal codes, K to the M combinations from M·K samples, 3072 to 96 bytes, and the run scoring 1.95 against true 2 and 1.9.
