// V1 · 2026-12-23 15:25 CST
package atlas;

/** Cut a picture into squares, flatten each and map it to a token-sized vector. */
public class ImagePatches {
    /** image is (h x w x c) with h and w multiples of p; row i of the result is patch i, p*p*c long. */
    public static double[][] patches(double[][][] image, int p) {
        int h = image.length;
        int w = image[0].length;
        int c = image[0][0].length;
        if (h % p != 0 || w % p != 0) {
            throw new IllegalArgumentException("sides must be multiples of the patch side");
        }
        double[][] out = new double[h / p * (w / p)][p * p * c];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                System.arraycopy(image[y][x], 0, out[y / p * (w / p) + x / p], (y % p * p + x % p) * c, c);
            }
        }
        return out;
    }

    /** The reverse of patches, for a picture that is rows x cols patches. */
    public static double[][][] join(double[][] patches, int rows, int cols, int p) {
        int c = patches[0].length / (p * p);
        double[][][] image = new double[rows * p][cols * p][c];
        for (int y = 0; y < rows * p; y++) {
            for (int x = 0; x < cols * p; x++) {
                System.arraycopy(patches[y / p * cols + x / p], (y % p * p + x % p) * c, image[y][x], 0, c);
            }
        }
        return image;
    }

    /** y = w x + b on every row; w is (d x in). */
    public static double[][] linear(double[][] x, double[][] w, double[] b) {
        double[][] out = new double[x.length][w.length];
        for (int i = 0; i < x.length; i++) {
            for (int r = 0; r < w.length; r++) {
                out[i][r] = b[r];
                for (int j = 0; j < w[r].length; j++) {
                    out[i][r] += w[r][j] * x[i][j];
                }
            }
        }
        return out;
    }

    /** (n x d), ready to be treated like the vectors of n tokens. */
    public static double[][] imagePatches(double[][][] image, int p, double[][] w, double[] b) {
        return linear(patches(image, p), w, b);
    }
}
