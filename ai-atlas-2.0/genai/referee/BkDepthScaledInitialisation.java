// V2 · 2026-12-23 15:44 CST
import atlas.DepthScaledInitialisation;
import atlas.TransformerBlock;
import java.util.Random;

// Model: independent branches of +1 or -1, so the variance of the sum is found by trying every sign.
// 1. Only wo, w2, b2 change, each by 1/sqrt(2L).  2. Each branch of a real block shrinks by that factor.
// 3. Variance: a + N b, scaled a + b; aligned branches do not.  4. Page numbers.
// 5. The page's seeded run of 12 blocks: 0.98, 23.52, 2.08.
public class BkDepthScaledInitialisation {
    static int checks = 0;
    static final double EPS = Math.ulp(1.0);

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-depth-scaled-initialisation " + what);
            System.exit(1);
        }
        checks++;
    }

    static double[][] mat(Random r, int n, int m) {
        double[][] a = new double[n][m];
        for (double[] row : a) {
            for (int j = 0; j < m; j++) {
                row[j] = 2 * r.nextDouble() - 1;
            }
        }
        return a;
    }

    static double[] vec(Random r, int n) {
        return mat(r, 1, n)[0];
    }

    static TransformerBlock.Weights block(long seed, int d) {
        Random r = new Random(seed);
        TransformerBlock.Weights w = new TransformerBlock.Weights();
        w.wq = new double[][][] {mat(r, d, d)};
        w.wk = new double[][][] {mat(r, d, d)};
        w.wv = new double[][][] {mat(r, d, d)};
        w.wo = mat(r, d, d);
        w.g1 = vec(r, d);
        w.s1 = vec(r, d);
        w.g2 = vec(r, d);
        w.s2 = vec(r, d);
        w.w1 = mat(r, 2 * d, d);
        w.b1 = vec(r, 2 * d);
        w.w2 = mat(r, d, 2 * d);
        w.b2 = vec(r, d);
        return w;
    }

    static boolean scaled(double[][] a, double[][] b, double s) {
        for (int i = 0; i < a.length; i++) {
            for (int j = 0; j < a[i].length; j++) {
                if (Math.abs(a[i][j] - s * b[i][j]) > 8 * EPS * Math.abs(b[i][j])) {
                    return false;
                }
            }
        }
        return true;
    }

    static double[][] normal(Random r, int n, int m, double s) {
        double[][] a = new double[n][m];
        for (double[] row : a) {
            for (int j = 0; j < m; j++) {
                row[j] = r.nextGaussian() * s;
            }
        }
        return a;
    }

    static double meanSquare(double[][] x) {
        double sum = 0;
        for (double[] row : x) {
            for (double v : row) {
                sum += v * v;
            }
        }
        return sum / (x.length * x[0].length);
    }

    /** Seed 3; per block wq, wk, wv per head, then wo, w1, w2; then the 16 x 32 input. Gains 1, rest 0. */
    static void pageRun(boolean show) {
        int layers = 12, d = 32, heads = 4;
        for (boolean shrink : new boolean[] {false, true}) {
            Random r = new Random(3);
            TransformerBlock.Weights[] blocks = new TransformerBlock.Weights[layers];
            for (int l = 0; l < layers; l++) {
                TransformerBlock.Weights w = new TransformerBlock.Weights();
                w.wq = new double[heads][][];
                w.wk = new double[heads][][];
                w.wv = new double[heads][][];
                for (int k = 0; k < heads; k++) {
                    w.wq[k] = normal(r, d / heads, d, 0.17);
                    w.wk[k] = normal(r, d / heads, d, 0.17);
                    w.wv[k] = normal(r, d / heads, d, 0.17);
                }
                w.wo = normal(r, d, d, 0.17);
                w.w1 = normal(r, 4 * d, d, 0.17);
                w.w2 = normal(r, d, 4 * d, 0.17);
                w.g1 = new double[d];
                w.g2 = new double[d];
                java.util.Arrays.fill(w.g1, 1);
                java.util.Arrays.fill(w.g2, 1);
                w.s1 = new double[d];
                w.s2 = new double[d];
                w.b1 = new double[4 * d];
                w.b2 = new double[d];
                blocks[l] = w;
            }
            if (shrink) {
                DepthScaledInitialisation.depthScaledInitialisation(blocks);
            }
            double[][] x = normal(r, 16, d, 1);
            double start = meanSquare(x);
            for (TransformerBlock.Weights w : blocks) {
                x = TransformerBlock.transformerBlock(x, w);
            }
            double end = meanSquare(x);
            check(Math.abs(start - 0.98) <= 0.005, "page 0.98");
            check(Math.abs(end - (shrink ? 2.08 : 23.52)) <= 0.005, "page 23.52 or 2.08");
            if (show) {
                System.out.println("page run scaled=" + shrink + " " + start + " -> " + end);
            }
        }
    }

    public static void main(String[] args) {
        int d = 6;
        for (int layers = 1; layers <= 12; layers++) {
            double s = 1 / Math.sqrt(layers + layers);
            TransformerBlock.Weights[] blocks = new TransformerBlock.Weights[layers];
            for (int l = 0; l < layers; l++) {
                blocks[l] = block(12345L + l, d);
            }
            DepthScaledInitialisation.depthScaledInitialisation(blocks);
            for (int l = 0; l < layers; l++) {
                TransformerBlock.Weights a = blocks[l], b = block(12345L + l, d);
                check(scaled(a.wo, b.wo, s) && scaled(a.w2, b.w2, s) && scaled(new double[][] {a.b2}, new double[][] {b.b2}, s), "output maps");
                check(scaled(a.w1, b.w1, 1) && scaled(a.wq[0], b.wq[0], 1) && scaled(a.wk[0], b.wk[0], 1)
                        && scaled(a.wv[0], b.wv[0], 1) && scaled(new double[][] {a.b1}, new double[][] {b.b1}, 1), "the rest untouched");
                double[][] x = mat(new Random(999L + l), 3, d);
                for (boolean attention : new boolean[] {true, false}) {
                    double[][] small = attention ? TransformerBlock.attend(x, a) : TransformerBlock.feed(x, a);
                    double[][] big = attention ? TransformerBlock.attend(x, b) : TransformerBlock.feed(x, b);
                    for (int i = 0; i < x.length; i++) {
                        for (int c = 0; c < d; c++) {
                            check(Math.abs((small[i][c] - x[i][c]) - s * (big[i][c] - x[i][c])) <= 1e-12, "the branch shrinks");
                        }
                    }
                }
            }
        }
        for (int n = 2; n <= 16; n += 2) {
            for (double s : new double[] {1, DepthScaledInitialisation.scale(n)}) {
                double apart = 0, aligned = 0;
                for (int bits = 0; bits < 1 << (n + 1); bits++) {
                    double sum = (bits & 1) * 2 - 1, same = sum;
                    for (int k = 1; k <= n; k++) {
                        sum += s * (((bits >> k) & 1) * 2 - 1);
                        same += s * (((bits >> 1) & 1) * 2 - 1);
                    }
                    apart += sum * sum / (1 << (n + 1));
                    aligned += same * same / (1 << (n + 1));
                }
                double want = DepthScaledInitialisation.sumVariance(1, 1, n, s);
                check(Math.abs(apart - want) <= 1e-9, "independent branches add");
                check(n < 2 || Math.abs(aligned - (1 + n * n * s * s)) <= 1e-9 && aligned > want + 0.5, "aligned branches do not");
                check(s == 1 || Math.abs(apart - 2) <= 1e-9, "scaled: a + b at any depth");
            }
        }
        check(Math.abs(DepthScaledInitialisation.scale(24) - 0.2041) <= 5e-5, "page 0.2041");
        check(DepthScaledInitialisation.sumVariance(1, 1, 24, 1) == 25, "page 25");
        check(Math.abs(DepthScaledInitialisation.sumVariance(1, 1, 24, DepthScaledInitialisation.scale(24)) - 2) <= 1e-12, "page 2");
        pageRun(args.length > 0);
        System.out.println("OK B-depth-scaled-initialisation checks=" + checks);
    }
}
