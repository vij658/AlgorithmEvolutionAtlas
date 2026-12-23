// V1 · 2026-12-23 15:34 CST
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
