<!-- V2 · 2026-12-23 15:55 CST -->
# B-audio-codec-tokens · Sound as discrete tokens

Layer 9 · level 2 · keep or derive: DERIVE

## The pressure

A language model chooses each next item from a fixed list of ids. Sound is a stream of real numbers, thousands each second, with no such list.

## The block

**Picture.** Cut the sound into short chunks and squeeze each to a small vector. Keep a book of typical vectors and write down only the row number that fits best. A second book names what the first one missed. To play, add the named rows and rebuild.

**Rule.** `z = E(chunk)`; for book b = 1..B: `id_b = argmin_e ‖r − C_b[e]‖²`, `r ← r − C_b[id_b]`, starting at r = z. Sound back: `D(Σ_b C_b[id_b])`. C_b is (size × m), E is (m × hop), D is (hop × m).

**Cost.** per chunk m·hop multiply-adds to encode, B·size·m to search the books and hop·m to decode; B·log2(size) bits are stored per chunk.

**Breaks when.** the sound is unlike what the books were learned on, so the nearest row is far away; test the rebuilding loss on held-out sound.

**Unlocks.** B-text-to-speech.

## Logic, Fact and Story

**Logic** B-latent-autoencoder already squeezes and rebuilds; here one linear map over each chunk of the wave is the strided convolution. A code of real numbers is still no id, so force it onto a finite list: nearest row. One list of useful size is coarse, so quantise the remainder again. A book is learned by moving each row to the mean of the vectors that chose it. The rebuilding is judged on the spectrogram of B-audio-spectrogram, since a small shift in time changes the wave a lot and the sound very little. Joint training of E, D and the books needs a way to pass gradients through the argmin, which this class does not include.

**Fact** F-S2-044: EnCodec is an encoder and decoder with a quantised code in the middle, trained end to end, that turns sound into discrete codes in real time, as of 2026-12-23.

**Story** [label: documented] The 2022 EnCodec paper built such a codec to compress audio, and speech models then borrowed its codes as their vocabulary [src: src-defossez-2022, src-wang-valle-2023].

## In numbers

Suppose 24000 samples a second, chunks of 320 and 8 books of 1024 rows, 10 bits each: 75 chunks and 6000 bits a second (drill DR-L9b-004), against 384000 bits for raw 16-bit samples. In the program, two books name the chunk (5, 3) as ids 1 and 1 and rebuild it exactly.

## In code

Uses: `LatentAutoencoder`, `AudioSpectrogram`

```java
package atlas;

/** Squeeze each chunk of sound to a short vector, then name it by the nearest rows of code books. */
public class AudioCodecTokens {
    /** The row of the code book closest to z. */
    public static int nearest(double[][] book, double[] z) {
        int best = 0;
        double bestDistance = Double.POSITIVE_INFINITY;
        for (int e = 0; e < book.length; e++) {
            double distance = 0;
            for (int c = 0; c < z.length; c++) {
                distance += (book[e][c] - z[c]) * (book[e][c] - z[c]);
            }
            if (distance < bestDistance) {
                best = e;
                bestDistance = distance;
            }
        }
        return best;
    }

    /** enc is (m x hop). ids[f][b] is the row of book b for chunk f; each book names what the last left over. */
    public static int[][] audioCodecTokens(double[] wave, int hop, double[][] enc, double[][][] books) {
        int[][] ids = new int[wave.length / hop][books.length];
        for (int f = 0; f < ids.length; f++) {
            double[] chunk = java.util.Arrays.copyOfRange(wave, f * hop, (f + 1) * hop);
            double[] left = LatentAutoencoder.times(enc, chunk);
            for (int b = 0; b < books.length; b++) {
                ids[f][b] = nearest(books[b], left);
                for (int c = 0; c < left.length; c++) {
                    left[c] -= books[b][ids[f][b]][c];
                }
            }
        }
        return ids;
    }

    /** dec is (hop x m): add the chosen rows and rebuild the chunk from the sum. */
    public static double[] decode(int[][] ids, double[][] dec, double[][][] books) {
        double[] wave = new double[ids.length * dec.length];
        for (int f = 0; f < ids.length; f++) {
            double[] z = new double[dec[0].length];
            for (int b = 0; b < books.length; b++) {
                for (int c = 0; c < z.length; c++) {
                    z[c] += books[b][ids[f][b]][c];
                }
            }
            System.arraycopy(LatentAutoencoder.times(dec, z), 0, wave, f * dec.length, dec.length);
        }
        return wave;
    }

    /** Learn a code book: move each row to the mean of the vectors that chose it. An unused row stays. */
    public static void learn(double[][] book, double[][] z) {
        double[][] sum = new double[book.length][book[0].length];
        int[] count = new int[book.length];
        for (double[] v : z) {
            int e = nearest(book, v);
            count[e]++;
            for (int c = 0; c < v.length; c++) {
                sum[e][c] += v[c];
            }
        }
        for (int e = 0; e < book.length; e++) {
            for (int c = 0; count[e] > 0 && c < book[e].length; c++) {
                book[e][c] = sum[e][c] / count[e];
            }
        }
    }

    /** Mean squared gap between the two spectrograms: what is heard, more than the exact wave. */
    public static double loss(double[] wave, double[] back, int n, int hop) {
        double[][] a = AudioSpectrogram.audioSpectrogram(wave, n, hop);
        double[][] b = AudioSpectrogram.audioSpectrogram(back, n, hop);
        double sum = 0;
        for (int f = 0; f < a.length; f++) {
            for (int k = 0; k < a[f].length; k++) {
                sum += (a[f][k] - b[f][k]) * (a[f][k] - b[f][k]);
            }
        }
        return sum / (a.length * a[0].length);
    }
}
```

## On the shelf

`torch.cdist` against a code book, then an argmin.

## Referee

`BkAudioCodecTokens`: the codec written again with whole numbers, so every distance is exact; nearest rows, residual ids, chunk counts and decoding agree; a further book never leaves more; learning never raises the total error, where a sum-not-mean variant does; a quarter-period shift barely moves the loss; 75 chunks, 10 bits, (5, 3) rebuilt.
