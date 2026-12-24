// V1 · 2026-12-23 16:00 CST
import atlas.TransformerBlock;
import atlas.VideoPatches;
import java.util.Arrays;
import java.util.Random;

// Model: the cut written here number by number from its index formula; the denoiser's guess written again with
// its own map, sine-cosine step mark and positions, unmasked attention block, feed-forward block and way back.
// 1. patches(): n = (F/pt)(H/p)(W/p) boxes of pt p p c numbers, every number where the formula puts it; a frame
//    count that is not a multiple of pt, or a side that is not a multiple of p, is refused.
// 2. join(patches()) gives back every number in place.
// 3. videoPatches() equals the model's guess, with no blocks and with two blocks.
// 4. Every box looks at every other: a change in the last frame moves the guess in the first frame.
// 5. Page numbers: 16 frames of 256 x 256, p = 16, pt = 2 give 2048 boxes, 4194304 pairs and, factored,
//    2048 x (256 + 8) = 540672.
// Left out: a trained denoiser, and whether the frames flicker.
public class BkVideoPatches {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-video-patches " + what);
            System.exit(1);
        }
        checks++;
    }

    static double[][] lin(double[][] x, double[][] w) {
        double[][] out = new double[x.length][w.length];
        for (int i = 0; i < x.length; i++) {
            for (int r = 0; r < w.length; r++) {
                for (int c = 0; c < x[i].length; c++) {
                    out[i][r] += x[i][c] * w[r][c];
                }
            }
        }
        return out;
    }

    static double[][] plus(double[][] a, double[][] b) {
        double[][] out = new double[a.length][a[0].length];
        for (int i = 0; i < a.length; i++) {
            for (int c = 0; c < a[i].length; c++) {
                out[i][c] = a[i][c] + b[i][c];
            }
        }
        return out;
    }

    static double[][] norm(double[][] x, double[] g, double[] s) {
        double[][] out = new double[x.length][x[0].length];
        for (int i = 0; i < x.length; i++) {
            double mean = Arrays.stream(x[i]).average().getAsDouble();
            double var = 0;
            for (double v : x[i]) {
                var += (v - mean) * (v - mean);
            }
            var /= x[i].length;
            for (int c = 0; c < x[i].length; c++) {
                out[i][c] = g[c] * (x[i][c] - mean) / Math.sqrt(var + 1e-5) + s[c];
            }
        }
        return out;
    }

    static double[] softmax(double[] s) {
        double top = Arrays.stream(s).max().getAsDouble();
        double[] e = new double[s.length];
        double sum = 0;
        for (int j = 0; j < s.length; j++) {
            e[j] = Math.exp(s[j] - top);
            sum += e[j];
        }
        for (int j = 0; j < s.length; j++) {
            e[j] /= sum;
        }
        return e;
    }

    static double[][] unmasked(double[][] x, TransformerBlock.Weights w) {
        double[][] n = norm(x, w.g1, w.s1);
        int heads = w.wq.length;
        int dv = w.wv[0].length;
        double[][] joined = new double[x.length][heads * dv];
        for (int h = 0; h < heads; h++) {
            double[][] q = lin(n, w.wq[h]);
            double[][] k = lin(n, w.wk[h]);
            double[][] v = lin(n, w.wv[h]);
            for (int i = 0; i < x.length; i++) {
                double[] s = new double[x.length];
                for (int j = 0; j < x.length; j++) {
                    for (int c = 0; c < q[i].length; c++) {
                        s[j] += q[i][c] * k[j][c];
                    }
                    s[j] /= Math.sqrt(q[i].length);
                }
                double[] a = softmax(s);
                for (int j = 0; j < x.length; j++) {
                    for (int c = 0; c < dv; c++) {
                        joined[i][h * dv + c] += a[j] * v[j][c];
                    }
                }
            }
        }
        double[][] y = plus(x, lin(joined, w.wo));
        double[][] hid = lin(norm(y, w.g2, w.s2), w.w1);
        for (double[] row : hid) {
            for (int c = 0; c < row.length; c++) {
                row[c] = Math.max(0, row[c] + w.b1[c]);
            }
        }
        double[][] out = lin(hid, w.w2);
        for (double[] row : out) {
            for (int c = 0; c < row.length; c++) {
                row[c] += w.b2[c];
            }
        }
        return plus(y, out);
    }

    static double[][] mat(Random r, int a, int b, double scale) {
        double[][] m = new double[a][b];
        for (double[] row : m) {
            for (int c = 0; c < b; c++) {
                row[c] = scale * r.nextGaussian();
            }
        }
        return m;
    }

    static double[] vec(Random r, int a, double base, double scale) {
        double[] v = new double[a];
        for (int c = 0; c < a; c++) {
            v[c] = base + scale * r.nextGaussian();
        }
        return v;
    }

    static TransformerBlock.Weights weights(Random r, int d) {
        TransformerBlock.Weights w = new TransformerBlock.Weights();
        w.wq = new double[][][] {mat(r, 2, d, 0.7), mat(r, 2, d, 0.7)};
        w.wk = new double[][][] {mat(r, 2, d, 0.7), mat(r, 2, d, 0.7)};
        w.wv = new double[][][] {mat(r, 2, d, 0.7), mat(r, 2, d, 0.7)};
        w.wo = mat(r, d, 4, 0.5);
        w.g1 = vec(r, d, 1, 0.2);
        w.s1 = vec(r, d, 0, 0.2);
        w.g2 = vec(r, d, 1, 0.2);
        w.s2 = vec(r, d, 0, 0.2);
        w.w1 = mat(r, 6, d, 0.5);
        w.b1 = vec(r, 6, 0, 0.2);
        w.w2 = mat(r, d, 6, 0.5);
        w.b2 = vec(r, d, 0, 0.2);
        return w;
    }

    static double[][][][] clip(Random r, int f, int h, int w, int c) {
        double[][][][] v = new double[f][h][w][c];
        for (double[][][] frame : v) {
            for (double[][] row : frame) {
                for (double[] px : row) {
                    for (int k = 0; k < c; k++) {
                        px[k] = r.nextGaussian();
                    }
                }
            }
        }
        return v;
    }

    static double mark(int pos, int k, int d) {
        double angle = pos / Math.pow(10000.0, (double) (k - k % 2) / d);
        return k % 2 == 0 ? Math.sin(angle) : Math.cos(angle);
    }

    static double[][][][] guess(double[][][][] v, int t, int pt, int p, double[][] into, double[] ib,
            TransformerBlock.Weights[] blocks, double[][] back, double[] bb) {
        int f = v.length;
        int h = v[0].length;
        int w = v[0][0].length;
        int c = v[0][0][0].length;
        int rows = h / p;
        int cols = w / p;
        int n = f / pt * rows * cols;
        int size = pt * p * p * c;
        double[][] boxes = new double[n][size];
        for (int a = 0; a < f; a++) {
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    for (int k = 0; k < c; k++) {
                        boxes[a / pt * rows * cols + y / p * cols + x / p][(a % pt) * p * p * c
                                + (y % p * p + x % p) * c + k] = v[a][y][x][k];
                    }
                }
            }
        }
        int d = into.length;
        double[][] x = new double[n][d];
        for (int i = 0; i < n; i++) {
            for (int k = 0; k < d; k++) {
                double s = ib[k];
                for (int j = 0; j < size; j++) {
                    s += into[k][j] * boxes[i][j];
                }
                x[i][k] = s + mark(t, k, d) + mark(i, k, d);
            }
        }
        for (TransformerBlock.Weights wt : blocks) {
            x = unmasked(x, wt);
        }
        double[][][][] out = new double[f][h][w][c];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < size; j++) {
                double s = bb[j];
                for (int k = 0; k < d; k++) {
                    s += back[j][k] * x[i][k];
                }
                int a = i / (rows * cols) * pt + j / (p * p * c);
                int cell = i % (rows * cols);
                int inner = j % (p * p * c);
                out[a][cell / cols * p + inner / c / p][cell % cols * p + inner / c % p][inner % c] = s;
            }
        }
        return out;
    }

    static double gap(double[][][][] a, double[][][][] b) {
        double worst = 0;
        for (int i = 0; i < a.length; i++) {
            for (int y = 0; y < a[i].length; y++) {
                for (int x = 0; x < a[i][y].length; x++) {
                    for (int k = 0; k < a[i][y][x].length; k++) {
                        worst = Math.max(worst, Math.abs(a[i][y][x][k] - b[i][y][x][k]));
                    }
                }
            }
        }
        return worst;
    }

    static double[][][][] copy(double[][][][] v) {
        double[][][][] out = new double[v.length][v[0].length][v[0][0].length][];
        for (int a = 0; a < v.length; a++) {
            for (int y = 0; y < v[0].length; y++) {
                for (int x = 0; x < v[0][0].length; x++) {
                    out[a][y][x] = v[a][y][x].clone();
                }
            }
        }
        return out;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        // 1 and 2. The cut and the join.
        for (int t = 0; t < 300; t++) {
            int pt = 1 + r.nextInt(3);
            int p = 1 + r.nextInt(3);
            int f = pt * (1 + r.nextInt(3));
            int rows = 1 + r.nextInt(3);
            int cols = 1 + r.nextInt(3);
            int c = 1 + r.nextInt(2);
            double[][][][] v = clip(r, f, rows * p, cols * p, c);
            double[][] boxes = VideoPatches.patches(v, pt, p);
            check(boxes.length == f / pt * rows * cols && boxes[0].length == pt * p * p * c, "box count and size");
            for (int a = 0; a < f; a++) {
                for (int y = 0; y < rows * p; y++) {
                    for (int x = 0; x < cols * p; x++) {
                        for (int k = 0; k < c; k++) {
                            check(boxes[a / pt * rows * cols + y / p * cols + x / p][(a % pt) * p * p * c
                                    + (y % p * p + x % p) * c + k] == v[a][y][x][k], "number in place");
                        }
                    }
                }
            }
            check(gap(VideoPatches.join(boxes, pt, rows, cols, p), v) == 0, "join gives back the clip");
        }
        boolean refused = false;
        try {
            VideoPatches.patches(clip(r, 3, 4, 4, 1), 2, 2);
        } catch (IllegalArgumentException e) {
            refused = true;
        }
        check(refused, "frames not a multiple of pt");
        refused = false;
        try {
            VideoPatches.patches(clip(r, 2, 5, 4, 1), 2, 2);
        } catch (IllegalArgumentException e) {
            refused = true;
        }
        check(refused, "side not a multiple of p");
        // 3 and 4. The guess. Values below about 10 through two layer norms: 1e-9 (as in BkTextToSpeech).
        for (int t = 0; t < 40; t++) {
            int pt = 1 + r.nextInt(2);
            int p = 1 + r.nextInt(2);
            int f = pt * (1 + r.nextInt(2));
            int rows = 1 + r.nextInt(2);
            int cols = 1 + r.nextInt(2);
            int c = 1;
            int d = 4;
            int size = pt * p * p * c;
            double[][][][] v = clip(r, f, rows * p, cols * p, c);
            double[][] into = mat(r, d, size, 0.6);
            double[] ib = vec(r, d, 0, 0.3);
            double[][] back = mat(r, size, d, 0.6);
            double[] bb = vec(r, size, 0, 0.3);
            int step = r.nextInt(1000);
            TransformerBlock.Weights[] none = new TransformerBlock.Weights[0];
            TransformerBlock.Weights[] two = {weights(r, d), weights(r, d)};
            check(gap(VideoPatches.videoPatches(v, step, pt, p, into, ib, none, back, bb),
                    guess(v, step, pt, p, into, ib, none, back, bb)) <= 1e-9, "guess with no blocks");
            double[][][][] got = VideoPatches.videoPatches(v, step, pt, p, into, ib, two, back, bb);
            check(gap(got, guess(v, step, pt, p, into, ib, two, back, bb)) <= 1e-9, "guess with two blocks");
            if (f / pt >= 2) {
                double[][][][] moved = copy(v);
                moved[f - 1][0][0][0] += 2.0;
                double[][][][] after = VideoPatches.videoPatches(moved, step, pt, p, into, ib, two, back, bb);
                double first = 0;
                for (int y = 0; y < rows * p; y++) {
                    for (int x = 0; x < cols * p; x++) {
                        first = Math.max(first, Math.abs(after[0][y][x][0] - got[0][y][x][0]));
                    }
                }
                check(first > 1e-9, "the first frame sees the last");
            }
        }
        // 5. Page numbers, the box count from a real cut.
        double[][] big = VideoPatches.patches(new double[16][256][256][1], 2, 16);
        long n = big.length;
        long space = 0;
        for (int at = 0; at + 16 <= 256; at += 16) {
            space++;
        }
        space *= space;
        long time = 16 / 2;
        check(n == 2048 && n * n == 4194304L && space == 256 && n * (space + time) == 540672L, "page numbers");

        System.out.println("OK B-video-patches checks=" + checks);
        if (args.length > 0) {
            System.out.println("boxes=" + n + " pairs=" + n * n + " factored=" + n * (space + time));
        }
    }
}
