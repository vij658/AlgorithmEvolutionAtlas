// V2 · 2026-12-23 15:53 CST
import atlas.FeedForwardBlock;
import java.util.Random;

// Model: the Rule in whole numbers, one output entry at a time, with max(0,t) as (t+|t|)/2.
// 1. Integer weights and inputs: outputs equal exactly.  2. A row alone gives the same row: no position sees another.
// 3. Without the maximum it is one affine map; with it, it is not.  4. Cost and weight counts; 2097152 and 1048576.
// 5. The page toy with its weights.
public class BkFeedForwardBlock {
    static int checks = 0;
    static final double EPS = Math.ulp(1.0);

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-feed-forward-block " + what);
            System.exit(1);
        }
        checks++;
    }

    static double[][] mat(Random r, int n, int m, double scale) {
        double[][] a = new double[n][m];
        for (double[] row : a) {
            for (int j = 0; j < m; j++) {
                row[j] = scale * (2 * r.nextDouble() - 1);
            }
        }
        return a;
    }

    static double[][] ints(Random r, int n, int m) {
        double[][] a = new double[n][m];
        for (double[] row : a) {
            for (int j = 0; j < m; j++) {
                row[j] = r.nextInt(7) - 3;
            }
        }
        return a;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int t = 0; t < 400; t++) {
            int n = 1 + r.nextInt(5), d = 1 + r.nextInt(5), f = 1 + r.nextInt(7);
            double[][] x = ints(r, n, d), w1 = ints(r, f, d), w2 = ints(r, d, f);
            double[] b1 = ints(r, 1, f)[0], b2 = ints(r, 1, d)[0];
            double[][] y = FeedForwardBlock.feedForwardBlock(x, w1, b1, w2, b2);
            long work = 0;
            for (int i = 0; i < n; i++) {
                for (int a = 0; a < d; a++) {
                    long out = (long) b2[a];
                    for (int h = 0; h < f; h++) {
                        long u = (long) b1[h];
                        for (int c = 0; c < d; c++) {
                            u += (long) w1[h][c] * (long) x[i][c];
                        }
                        out += (long) w2[a][h] * ((u + Math.abs(u)) / 2);
                    }
                    check(y[i][a] == out, "model");
                }
                work += (long) f * d + (long) d * f;
                double[][] alone = FeedForwardBlock.feedForwardBlock(new double[][] {x[i]}, w1, b1, w2, b2);
                check(java.util.Arrays.equals(alone[0], y[i]), "a position alone");
            }
            check(work == 2L * n * d * f, "multiply-adds");
            long held = (long) w1.length * w1[0].length + (long) w2.length * w2[0].length + b1.length + b2.length;
            check(held == 2L * d * f + f + d, "weights");
        }
        double[][] up = {{1}, {-1}};
        double[][] down = {{1, 1}};
        double[] zero2 = {0, 0}, zero1 = {0};
        double[][] y = FeedForwardBlock.feedForwardBlock(new double[][] {{1}, {0}, {-1}}, up, zero2, down, zero1);
        check(y[0][0] == 1 && y[1][0] == 0 && y[2][0] == 1, "absolute value, which no affine map is");
        // A shift so large that the maximum never acts: the block is then W2 W1 x + W2 b1.
        double[] high = {10, 10};
        for (int x = -5; x <= 5; x++) {
            double got = FeedForwardBlock.feedForwardBlock(new double[][] {{x}}, up, high, down, zero1)[0][0];
            check(got == 20, "two maps collapse to one");
        }
        double[][] toy = FeedForwardBlock.feedForwardBlock(new double[][] {{2, -1}, {-1, -1}},
                new double[][] {{1, 0}, {0, 1}, {-1, 0}}, new double[3],
                new double[][] {{1, 0, 2}, {0, 1, 2}}, new double[2]);
        check(toy[0][0] == 2 && toy[0][1] == 0 && toy[1][0] == 2 && toy[1][1] == 2, "page toy");
        check(2L * 512 * 2048 == 2097152L && 4L * 512 * 512 == 1048576L && 2097152L == 2 * 1048576L, "page numbers");
        System.out.println("OK B-feed-forward-block checks=" + checks);
    }
}
