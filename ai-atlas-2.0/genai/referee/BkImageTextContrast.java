// V1 · 2026-12-23 15:58 CST
import atlas.ImageTextContrast;
import atlas.TransformerBlock;
import java.util.Random;

// Model: the similarity matrix S = I T^T / tau is formed here, and the loss is the mean of the row and the
// column cross-entropies written in log-sum-exp form; the picture vector is built here from its own patch cut,
// map, sine-cosine positions, mean and scaling (with no transformer blocks, so the result is known exactly).
// 1. imageTextContrast() equals the row-and-column model on random unit rows and temperatures.
// 2. If every vector is the same, the loss is ln N (N = 1 to 256; 5.545 at 256).
// 3. Two orthogonal pairs at tau = 0.1: 0.00005 matched, 10.00005 with the captions swapped.
// 4. A caption shared by two pairs keeps the loss at or above ln 2 / N; tau <= 0 is refused.
// 5. bestCaption() is the first caption of largest dot product; each picture finds its own caption when the
//    pairs are the same unit rows.
// 6. imageVector() has length 1 and equals the model's vector.
// Left out: training the two encoders, and how well a trained model sorts real pictures.
public class BkImageTextContrast {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-image-text-contrast " + what);
            System.exit(1);
        }
        checks++;
    }

    static double[] unit(Random r, int d) {
        double[] v = new double[d];
        double len = 0;
        while (len < 1e-3) {
            len = 0;
            for (int c = 0; c < d; c++) {
                v[c] = r.nextGaussian();
                len += v[c] * v[c];
            }
            len = Math.sqrt(len);
        }
        for (int c = 0; c < d; c++) {
            v[c] /= len;
        }
        return v;
    }

    static double model(double[][] im, double[][] tx, double tau) {
        int n = im.length;
        double[][] s = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                for (int c = 0; c < im[i].length; c++) {
                    s[i][j] += im[i][c] * tx[j][c];
                }
                s[i][j] /= tau;
            }
        }
        double rows = 0;
        double cols = 0;
        for (int i = 0; i < n; i++) {
            double topR = Double.NEGATIVE_INFINITY;
            double topC = Double.NEGATIVE_INFINITY;
            for (int j = 0; j < n; j++) {
                topR = Math.max(topR, s[i][j]);
                topC = Math.max(topC, s[j][i]);
            }
            double sumR = 0;
            double sumC = 0;
            for (int j = 0; j < n; j++) {
                sumR += Math.exp(s[i][j] - topR);
                sumC += Math.exp(s[j][i] - topC);
            }
            rows += topR + Math.log(sumR) - s[i][i];
            cols += topC + Math.log(sumC) - s[i][i];
        }
        return (rows / n + cols / n) / 2;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        // 1. Against the model. Terms are at most 2 / tau <= 200 in size; each log-sum-exp is good to a few
        // epsilons of that, so 1e-11 absolute covers both programs' rounding.
        for (int t = 0; t < 3000; t++) {
            int n = 1 + r.nextInt(8);
            int d = 1 + r.nextInt(5);
            double tau = 0.01 + r.nextDouble();
            double[][] im = new double[n][];
            double[][] tx = new double[n][];
            for (int i = 0; i < n; i++) {
                im[i] = unit(r, d);
                tx[i] = unit(r, d);
            }
            check(Math.abs(ImageTextContrast.imageTextContrast(im, tx, tau) - model(im, tx, tau)) <= 1e-11,
                    "loss against the model");
        }
        // 2. All the same: every share is 1 / N.
        double at256 = 0;
        for (int n = 1; n <= 256; n++) {
            double[][] same = new double[n][];
            for (int i = 0; i < n; i++) {
                same[i] = new double[] {0.6, 0.8};
            }
            double loss = ImageTextContrast.imageTextContrast(same, same, 0.07);
            check(Math.abs(loss - Math.log(n)) <= 1e-12 * (1 + Math.log(n)), "ln N at N = " + n);
            at256 = loss;
        }
        check(Math.round(at256 * 1000) == 5545, "5.545 at 256");
        // 3. The page's two pairs.
        double[][] a = {{1, 0}, {0, 1}};
        double[][] swapped = {{0, 1}, {1, 0}};
        double matched = ImageTextContrast.imageTextContrast(a, a, 0.1);
        double wrong = ImageTextContrast.imageTextContrast(a, swapped, 0.1);
        check(Math.abs(matched - Math.log1p(Math.exp(-10))) <= 1e-15, "matched is ln(1 + e^-10)");
        check(Math.abs(wrong - (10 + Math.log1p(Math.exp(-10)))) <= 1e-13, "swapped is 10 + ln(1 + e^-10)");
        check(Math.round(matched * 1e5) == 5 && Math.round(wrong * 1e5) == 1000005, "0.00005 and 10.00005");
        // 4. A shared caption: rows i and j give that caption equal shares, so each is at most 1/2.
        for (int t = 0; t < 2000; t++) {
            int n = 2 + r.nextInt(7);
            int d = 1 + r.nextInt(5);
            double[][] im = new double[n][];
            double[][] tx = new double[n][];
            for (int i = 0; i < n; i++) {
                im[i] = unit(r, d);
                tx[i] = unit(r, d);
            }
            int i = r.nextInt(n);
            int j = (i + 1 + r.nextInt(n - 1)) % n;
            tx[j] = tx[i].clone();
            double tau = 0.005 + r.nextDouble();
            check(ImageTextContrast.imageTextContrast(im, tx, tau) >= Math.log(2) / n - 1e-12, "shared caption");
        }
        for (double tau : new double[] {0, -0.5}) {
            boolean refused = false;
            try {
                ImageTextContrast.imageTextContrast(a, a, tau);
            } catch (IllegalArgumentException e) {
                refused = true;
            }
            check(refused, "temperature " + tau + " refused");
        }
        // 5. bestCaption.
        for (int t = 0; t < 3000; t++) {
            int n = 1 + r.nextInt(8);
            int d = 1 + r.nextInt(4);
            double[][] caps = new double[n][d];
            double[] img = new double[d];
            for (int c = 0; c < d; c++) {
                img[c] = r.nextInt(5) - 2;
            }
            for (double[] row : caps) {
                for (int c = 0; c < d; c++) {
                    row[c] = r.nextInt(5) - 2;
                }
            }
            int best = 0;
            long bestDot = Long.MIN_VALUE;
            for (int k = 0; k < n; k++) {
                long dot = 0;
                for (int c = 0; c < d; c++) {
                    dot += (long) img[c] * (long) caps[k][c];
                }
                if (dot > bestDot) {
                    bestDot = dot;
                    best = k;
                }
            }
            check(ImageTextContrast.bestCaption(img, caps) == best, "best caption");
        }
        for (int n = 1; n <= 6; n++) {
            double[][] rows = new double[n][];
            for (int i = 0; i < n; i++) {
                rows[i] = new double[n];
                rows[i][i] = 1;
            }
            for (int i = 0; i < n; i++) {
                check(ImageTextContrast.bestCaption(rows[i], rows) == i, "own caption");
            }
        }
        // 6. imageVector with no blocks: unit(mean over patches of W patch + b + position).
        for (int t = 0; t < 200; t++) {
            int p = 1 + r.nextInt(3);
            int hp = 1 + r.nextInt(3);
            int wp = 1 + r.nextInt(3);
            int ch = 1 + r.nextInt(3);
            int d = 2 * (1 + r.nextInt(3));
            double[][][] image = new double[hp * p][wp * p][ch];
            for (double[][] row : image) {
                for (double[] px : row) {
                    for (int c = 0; c < ch; c++) {
                        px[c] = r.nextGaussian();
                    }
                }
            }
            double[][] w = new double[d][p * p * ch];
            double[] b = new double[d];
            for (int k = 0; k < d; k++) {
                b[k] = r.nextGaussian();
                for (int c = 0; c < w[k].length; c++) {
                    w[k][c] = r.nextGaussian();
                }
            }
            double[] got = ImageTextContrast.imageVector(image, p, w, b, new TransformerBlock.Weights[0]);
            double[] mean = new double[d];
            int count = hp * wp;
            for (int py = 0; py < hp; py++) {
                for (int px = 0; px < wp; px++) {
                    int index = py * wp + px;
                    for (int k = 0; k < d; k++) {
                        double v = b[k];
                        for (int y = 0; y < p; y++) {
                            for (int x = 0; x < p; x++) {
                                for (int c = 0; c < ch; c++) {
                                    v += w[k][(y * p + x) * ch + c] * image[py * p + y][px * p + x][c];
                                }
                            }
                        }
                        double angle = index / Math.pow(10000.0, (double) (k - k % 2) / d);
                        v += k % 2 == 0 ? Math.sin(angle) : Math.cos(angle);
                        mean[k] += v / count;
                    }
                }
            }
            double len = 0;
            for (double v : mean) {
                len += v * v;
            }
            len = Math.sqrt(len);
            double norm = 0;
            double worst = 0;
            for (int k = 0; k < d; k++) {
                norm += got[k] * got[k];
                worst = Math.max(worst, Math.abs(got[k] - mean[k] / len));
            }
            // Sums of a few dozen products of size below 10, then a division by a length that is not tiny
            // for random data: 1e-9 is a safe bound for the two orders of summation.
            if (len > 1e-3) {
                check(Math.abs(norm - 1) <= 1e-12 && worst <= 1e-9, "picture vector");
            }
        }

        System.out.println("OK B-image-text-contrast checks=" + checks);
        if (args.length > 0) {
            System.out.println("ln256=" + at256 + " matched=" + matched + " swapped=" + wrong);
        }
    }
}
