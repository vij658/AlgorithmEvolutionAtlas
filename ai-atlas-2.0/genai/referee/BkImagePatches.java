// V1 · 2026-12-23 15:53 CST
import atlas.ImagePatches;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// Model: each patch cut out by walking its own square (rows of the square, then columns, then colours) into a list,
// patches taken left to right, then top to bottom; the map written as a strided convolution over the picture.
// 1. patches equals the walked squares exactly, for random sizes; join undoes it exactly.
// 2. imagePatches equals b + the strided convolution with stride and width p (to 1e-12 relative), which is the
//    shelf's claim about Conv2d.
// 3. Sides that are not multiples of p are refused.
// 4. Cost: n p^2 c d = h w c d multiply-adds and d p^2 c + d weights, the same for every picture size.
// 5. Page: 224 x 224 x 3 with p = 16 gives 196 patches of 768 numbers and 38416 pairs; 50176 pixels give
//    2517630976 pairs (over two billion), 65536 times more; halving p gives 4 times the patches and 16 times the pairs.
public class BkImagePatches {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-image-patches " + what);
            System.exit(1);
        }
        checks++;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int trial = 0; trial < 300; trial++) {
            int p = 1 + r.nextInt(4), c = 1 + r.nextInt(3), rows = 1 + r.nextInt(4), cols = 1 + r.nextInt(4), d = 1 + r.nextInt(5);
            int h = rows * p, w = cols * p;
            double[][][] x = new double[h][w][c];
            for (double[][] a : x) {
                for (double[] b : a) {
                    for (int i = 0; i < c; i++) {
                        b[i] = r.nextGaussian();
                    }
                }
            }
            double[][] got = ImagePatches.patches(x, p);
            check(got.length == rows * cols, "patch count");
            for (int a = 0; a < rows; a++) {
                for (int b = 0; b < cols; b++) {
                    List<Double> walk = new ArrayList<>();
                    for (int i = 0; i < p; i++) {
                        for (int j = 0; j < p; j++) {
                            for (int e = 0; e < c; e++) {
                                walk.add(x[a * p + i][b * p + j][e]);
                            }
                        }
                    }
                    double[] row = got[a * cols + b];
                    check(row.length == walk.size(), "patch length p*p*c");
                    for (int i = 0; i < row.length; i++) {
                        check(row[i] == walk.get(i), "patch is its square, left to right then top to bottom");
                    }
                }
            }
            double[][][] back = ImagePatches.join(got, rows, cols, p);
            for (int y = 0; y < h; y++) {
                for (int z = 0; z < w; z++) {
                    for (int e = 0; e < c; e++) {
                        check(back[y][z][e] == x[y][z][e], "join undoes patches");
                    }
                }
            }
            double[][] wt = new double[d][p * p * c];
            double[] bias = new double[d];
            for (int q = 0; q < d; q++) {
                bias[q] = r.nextGaussian();
                for (int j = 0; j < p * p * c; j++) {
                    wt[q][j] = r.nextGaussian();
                }
            }
            double[][] out = ImagePatches.imagePatches(x, p, wt, bias);
            for (int a = 0; a < rows; a++) {
                for (int b = 0; b < cols; b++) {
                    for (int q = 0; q < d; q++) {
                        double conv = bias[q];
                        for (int i = 0; i < p; i++) {
                            for (int j = 0; j < p; j++) {
                                for (int e = 0; e < c; e++) {
                                    conv += wt[q][(i * p + j) * c + e] * x[a * p + i][b * p + j][e];
                                }
                            }
                        }
                        check(Math.abs(out[a * cols + b][q] - conv) <= 1e-12 * (1 + Math.abs(conv)) * p * p * c, "map is a strided convolution");
                    }
                }
            }
            check((long) rows * cols * (p * p * c) * d == (long) h * w * c * d, "cost h*w*c*d");
            check(wt.length * wt[0].length + bias.length == d * p * p * c + d, "weights independent of size");
            if (p > 1) {
                boolean refused = false;
                try {
                    ImagePatches.patches(new double[h + 1][w][c], p);
                } catch (IllegalArgumentException no) {
                    refused = true;
                }
                check(refused, "bad sides refused");
            }
        }
        boolean refused = false;
        try {
            ImagePatches.patches(new double[10][16][3], 4);
        } catch (IllegalArgumentException no) {
            refused = true;
        }
        check(refused, "10 is not a multiple of 4");
        double[][] page = ImagePatches.patches(new double[224][224][3], 16);
        check(page.length == 196 && page[0].length == 768, "196 patches of 768 numbers");
        long pairs = (long) page.length * page.length, pixels = 224L * 224, pixelPairs = pixels * pixels;
        check(pairs == 38416 && pixels == 50176 && pixelPairs == 2517630976L && pixelPairs > 2000000000L, "pair counts");
        check(pixelPairs == 65536L * pairs, "65536 times fewer");
        double[][] half = ImagePatches.patches(new double[224][224][3], 8);
        check(half.length == 4 * page.length && (long) half.length * half.length == 16 * pairs, "halving p");
        System.out.println("OK B-image-patches checks=" + checks);
        if (args.length > 0) {
            System.out.println(page.length + " patches of " + page[0].length + ", " + pairs + " pairs against " + pixelPairs);
        }
    }
}
