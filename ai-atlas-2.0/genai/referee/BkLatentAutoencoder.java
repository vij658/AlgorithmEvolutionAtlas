// V1 · 2026-12-23 15:47 CST
import atlas.LatentAutoencoder;
import java.util.Random;

// Model: the strided convolution and its mirror written as plain index loops over pixels (no tiles),
// the loss summed directly, and the gradient of the train step against central differences.
// 1. encode and decode equal the pixel loops, for random sizes (to 1e-12), and the cost h*w*c*m equals tiles * k*k*c * m.
// 2. The loss equals the direct sum of squared differences.
// 3. The train step with rate 1 moves each weight by the gradient; central differences agree.
//    The loss is quadratic in any one weight, so the difference has no truncation error; rounding in a sum of
//    at most 200 terms is below 200 * 10 * 2.2e-16 * L, divided by h = 1e-3 that is under 5e-10 * L: tolerance 1e-8 * (1 + L).
// 4. A broken gradient (half of it) is caught by the same comparison.
// 5. With m = k*k*c nothing is squeezed and the identity code rebuilds every picture exactly ("Breaks when").
// 6. Page: tile (1, 2, 3, 6) rebuilt from its average has error 14; 512 x 512 x 3 into 64 x 64 x 4 is 48 times fewer;
//    2000 steps on that tile from the average start bring the error below 1e-6. The page names no rate:
//    this class uses 0.002, a fifth of 2 / (|p|^2 |d|^2) = 0.01 at the start, chosen before the run.
public class BkLatentAutoencoder {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-latent-autoencoder " + what);
            System.exit(1);
        }
        checks++;
    }

    static double[][][] picture(Random r, int h, int w, int c) {
        double[][][] x = new double[h][w][c];
        for (double[][] a : x) {
            for (double[] b : a) {
                for (int i = 0; i < c; i++) {
                    b[i] = r.nextGaussian();
                }
            }
        }
        return x;
    }

    static double[][] matrix(Random r, int rows, int cols) {
        double[][] m = new double[rows][cols];
        for (double[] row : m) {
            for (int j = 0; j < cols; j++) {
                row[j] = r.nextGaussian() * 0.3;
            }
        }
        return m;
    }

    static double[][] copy(double[][] m) {
        double[][] out = new double[m.length][];
        for (int i = 0; i < m.length; i++) {
            out[i] = m[i].clone();
        }
        return out;
    }

    static double loss(double[][][] x, double[][] enc, double[][] dec, int k) {
        int h = x.length, w = x[0].length, c = x[0][0].length, m = enc.length;
        double sum = 0;
        for (int y = 0; y < h; y++) {
            for (int z = 0; z < w; z++) {
                for (int ch = 0; ch < c; ch++) {
                    double back = 0;
                    int r = y / k, s = z / k, i = y % k, j = z % k;
                    for (int q = 0; q < m; q++) {
                        double code = 0;
                        for (int a = 0; a < k; a++) {
                            for (int b = 0; b < k; b++) {
                                for (int e = 0; e < c; e++) {
                                    code += enc[q][(a * k + b) * c + e] * x[r * k + a][s * k + b][e];
                                }
                            }
                        }
                        back += dec[(i * k + j) * c + ch][q] * code;
                    }
                    sum += (back - x[y][z][ch]) * (back - x[y][z][ch]);
                }
            }
        }
        return sum;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int trial = 0; trial < 60; trial++) {
            int k = 1 + r.nextInt(3), c = 1 + r.nextInt(3), m = 1 + r.nextInt(4);
            int rows = 1 + r.nextInt(3), cols = 1 + r.nextInt(3), h = rows * k, w = cols * k;
            double[][][] x = picture(r, h, w, c);
            double[][] enc = matrix(r, m, k * k * c), dec = matrix(r, k * k * c, m);
            // 1. pixel loops
            double[][][] code = LatentAutoencoder.encode(x, enc, k);
            check(code.length == rows && code[0].length == cols && code[0][0].length == m, "code shape");
            for (int a = 0; a < rows; a++) {
                for (int b = 0; b < cols; b++) {
                    for (int q = 0; q < m; q++) {
                        double want = 0;
                        for (int y = a * k; y < a * k + k; y++) {
                            for (int z = b * k; z < b * k + k; z++) {
                                for (int e = 0; e < c; e++) {
                                    want += enc[q][((y - a * k) * k + (z - b * k)) * c + e] * x[y][z][e];
                                }
                            }
                        }
                        check(Math.abs(code[a][b][q] - want) <= 1e-12, "encode is the strided convolution");
                    }
                }
            }
            double[][][] back = LatentAutoencoder.decode(code, dec, k);
            check(back.length == h && back[0].length == w && back[0][0].length == c, "rebuilt shape");
            for (int y = 0; y < h; y++) {
                for (int z = 0; z < w; z++) {
                    for (int e = 0; e < c; e++) {
                        double want = 0;
                        for (int q = 0; q < m; q++) {
                            want += dec[((y % k) * k + z % k) * c + e][q] * code[y / k][z / k][q];
                        }
                        check(Math.abs(back[y][z][e] - want) <= 1e-12, "decode is the mirror");
                    }
                }
            }
            check(rows * cols * (k * k * c) * m == h * w * c * m, "cost h*w*c*m");
            // 2. loss
            double l = LatentAutoencoder.latentAutoencoder(x, enc, dec, k);
            check(Math.abs(l - loss(x, enc, dec, k)) <= 1e-10 * (1 + l), "loss is the direct sum");
            // 3 and 4. gradient
            double[][] e2 = copy(enc), d2 = copy(dec);
            LatentAutoencoder.train(x, e2, d2, k, 1.0);
            double tol = 1e-8 * (1 + l), hStep = 1e-3;
            boolean halfCaught = false;
            for (int pass = 0; pass < 2; pass++) {
                double[][] wts = pass == 0 ? enc : dec, moved = pass == 0 ? e2 : d2;
                for (int a = 0; a < wts.length; a++) {
                    for (int b = 0; b < wts[a].length; b++) {
                        double keepW = wts[a][b];
                        wts[a][b] = keepW + hStep;
                        double up = loss(x, enc, dec, k);
                        wts[a][b] = keepW - hStep;
                        double down = loss(x, enc, dec, k);
                        wts[a][b] = keepW;
                        double fd = (up - down) / (2 * hStep), grad = keepW - moved[a][b];
                        check(Math.abs(fd - grad) <= tol, "gradient against central differences");
                        halfCaught |= Math.abs(fd - grad / 2) > tol;
                    }
                }
            }
            check(halfCaught, "a half gradient is caught");
        }
        // 5. nothing squeezed: the identity code copies
        for (int trial = 0; trial < 20; trial++) {
            int k = 1 + r.nextInt(3), c = 1 + r.nextInt(3), n = k * k * c;
            double[][][] x = picture(r, 2 * k, 3 * k, c);
            double[][] eye = new double[n][n];
            for (int i = 0; i < n; i++) {
                eye[i][i] = 1;
            }
            check(LatentAutoencoder.latentAutoencoder(x, eye, eye, k) <= 1e-24 * n * 6, "m = k*k*c copies exactly");
        }
        // 6. page
        double[][][] tile = {{{1}, {2}}, {{3}, {6}}};
        double[][] enc = {{0.25, 0.25, 0.25, 0.25}}, dec = {{1}, {1}, {1}, {1}};
        check(LatentAutoencoder.latentAutoencoder(tile, enc, dec, 2) == 14, "average guess error 14");
        for (int step = 0; step < 2000; step++) {
            LatentAutoencoder.train(tile, enc, dec, 2, 0.002);
        }
        double fitted = LatentAutoencoder.latentAutoencoder(tile, enc, dec, 2);
        check(fitted < 1e-6, "2000 steps bring the error below 1e-6");
        check(512 * 512 * 3 == 48 * (64 * 64 * 4), "48 times fewer numbers");
        System.out.println("OK B-latent-autoencoder checks=" + checks);
        if (args.length > 0) {
            System.out.println("error after 2000 steps at rate 0.002: " + fitted);
        }
    }
}
