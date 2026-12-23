// V1 · 2026-12-23 15:25 CST
package atlas;

/** One strided convolution squeezes each k x k tile into m numbers; its mirror image rebuilds the tile. */
public class LatentAutoencoder {
    /** Tile (row, col) of an (h x w x c) picture as k*k*c numbers, rows first. */
    public static double[] tile(double[][][] image, int k, int row, int col) {
        int c = image[0][0].length;
        double[] out = new double[k * k * c];
        for (int i = 0; i < k; i++) {
            for (int j = 0; j < k; j++) {
                System.arraycopy(image[row * k + i][col * k + j], 0, out, (i * k + j) * c, c);
            }
        }
        return out;
    }

    /** enc is (m x k*k*c), the same weights at every tile; the code is (h/k x w/k x m). */
    public static double[][][] encode(double[][][] image, double[][] enc, int k) {
        double[][][] code = new double[image.length / k][image[0].length / k][];
        for (int r = 0; r < code.length; r++) {
            for (int s = 0; s < code[r].length; s++) {
                code[r][s] = times(enc, tile(image, k, r, s));
            }
        }
        return code;
    }

    /** dec is (k*k*c x m). */
    public static double[][][] decode(double[][][] code, double[][] dec, int k) {
        int c = dec.length / (k * k);
        double[][][] image = new double[code.length * k][code[0].length * k][c];
        for (int r = 0; r < code.length; r++) {
            for (int s = 0; s < code[r].length; s++) {
                double[] t = times(dec, code[r][s]);
                for (int i = 0; i < k; i++) {
                    for (int j = 0; j < k; j++) {
                        System.arraycopy(t, (i * k + j) * c, image[r * k + i][s * k + j], 0, c);
                    }
                }
            }
        }
        return image;
    }

    /** Sum of squared differences between the picture and its rebuilding. */
    public static double latentAutoencoder(double[][][] image, double[][] enc, double[][] dec, int k) {
        double[][][] back = decode(encode(image, enc, k), dec, k);
        double loss = 0;
        for (int i = 0; i < image.length; i++) {
            for (int j = 0; j < image[i].length; j++) {
                for (int c = 0; c < image[i][j].length; c++) {
                    loss += (back[i][j][c] - image[i][j][c]) * (back[i][j][c] - image[i][j][c]);
                }
            }
        }
        return loss;
    }

    /** One gradient step on enc and dec for that loss, in place. */
    public static void train(double[][][] image, double[][] enc, double[][] dec, int k, double rate) {
        double[][] gradEnc = new double[enc.length][enc[0].length];
        double[][] gradDec = new double[dec.length][dec[0].length];
        for (int r = 0; r < image.length / k; r++) {
            for (int s = 0; s < image[0].length / k; s++) {
                double[] p = tile(image, k, r, s);
                double[] z = times(enc, p);
                double[] miss = times(dec, z);
                for (int i = 0; i < p.length; i++) {
                    miss[i] -= p[i];
                    for (int m = 0; m < z.length; m++) {
                        gradDec[i][m] += 2 * miss[i] * z[m];
                    }
                }
                for (int m = 0; m < z.length; m++) {
                    double back = 0;
                    for (int i = 0; i < p.length; i++) {
                        back += dec[i][m] * miss[i];
                    }
                    for (int i = 0; i < p.length; i++) {
                        gradEnc[m][i] += 2 * back * p[i];
                    }
                }
            }
        }
        for (int a = 0; a < enc.length; a++) {
            for (int b = 0; b < enc[a].length; b++) {
                enc[a][b] -= rate * gradEnc[a][b];
            }
        }
        for (int a = 0; a < dec.length; a++) {
            for (int b = 0; b < dec[a].length; b++) {
                dec[a][b] -= rate * gradDec[a][b];
            }
        }
    }

    public static double[] times(double[][] w, double[] x) {
        double[] out = new double[w.length];
        for (int i = 0; i < w.length; i++) {
            for (int j = 0; j < x.length; j++) {
                out[i] += w[i][j] * x[j];
            }
        }
        return out;
    }
}
