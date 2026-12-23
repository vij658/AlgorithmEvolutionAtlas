// V1 · 2026-12-23 16:11 CST
import atlas.LayerNorm;
import java.util.Random;

/**
 * Referee for B-layer-norm. The second model works from exact whole-number sums over one
 * example's own features: with S = sum x and Q = sum (n x - S)^2, the scaled value is
 * (n x_j - S) / sqrt(Q / n) when eps = 0. Examples have n a power of two, so means and variances of
 * small whole numbers are exact in doubles. Every bound was derived before the first run.
 *  1. with gamma = 1, beta = 0 and eps = 0 the output equals the exact scaled value within 4 u |xhat|
 *     (one square root and one division, each rounded once);
 *  2. with random gamma and beta the output is gamma xhat + beta within 8 u |gamma xhat| + 2 u |y|
 *     (the 4 u of xhat carried by gamma, then one product and one sum);
 *  3. with eps = 0 the output does not change when the example is multiplied by 10 or shifted by a
 *     whole number, within 8 u |xhat| (both sides are within 4 u of the same exact value); with
 *     eps = 1 multiplying a small example by 10 does change it, so the check can fail;
 *  4. one example's output does not depend on any other example: a row gives the same output
 *     before and after other rows of a batch are normalised, exactly, and the same input always
 *     gives the same output (training and test do the same thing);
 *  5. an example of one feature with eps = 1e-5 gives exactly beta, whatever its value;
 *  6. the worked numbers for 2, 4, 6 with eps = 0: 6 becomes 1.224744871391589 and 2 becomes
 *     -1.224744871391589 within 1e-12, 4 becomes 0 within 1e-15, and 20, 40, 60 gives the same three
 *     within 1e-12.
 */
public class BkLayerNorm {
    static final double U = 0x1p-53;
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-layer-norm " + why);
            System.exit(1);
        }
    }

    static double[] ones(int n) {
        double[] o = new double[n];
        java.util.Arrays.fill(o, 1);
        return o;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        int[] sizes = {2, 4, 8, 16, 32};

        for (int trial = 0; trial < 40000; trial++) {
            int n = sizes[r.nextInt(sizes.length)];
            long[] x = new long[n];
            double[] xd = new double[n], x10 = new double[n], xs = new double[n];
            long shift = r.nextInt(201) - 100;
            for (int j = 0; j < n; j++) {
                x[j] = r.nextInt(17) - 8;
                xd[j] = x[j];
                x10[j] = 10 * x[j];
                xs[j] = x[j] + shift;
            }
            long sum = 0, q = 0;
            for (long v : x) sum += v;
            for (long v : x) q += (n * v - sum) * (n * v - sum);
            if (q == 0) continue;
            double[] zero = new double[n];

            // 1. the scaled values
            double[] y = LayerNorm.layerNorm(xd, ones(n), zero, 0);
            double[] exact = new double[n];
            for (int j = 0; j < n; j++) {
                exact[j] = (n * x[j] - sum) / Math.sqrt(q / (double) n);
                need(Math.abs(y[j] - exact[j]) <= 4 * U * Math.abs(exact[j]), "xhat is not the exact scaled value");
            }

            // 2. gamma and beta
            double[] g = new double[n], b = new double[n];
            for (int j = 0; j < n; j++) {
                g[j] = r.nextGaussian();
                b[j] = r.nextGaussian();
            }
            double[] yg = LayerNorm.layerNorm(xd, g, b, 0);
            for (int j = 0; j < n; j++) {
                double want = g[j] * exact[j] + b[j];
                need(Math.abs(yg[j] - want) <= 8 * U * Math.abs(g[j] * exact[j]) + 2 * U * Math.abs(want),
                        "the output is not gamma xhat + beta");
            }

            // 3. scale and shift do not matter with eps = 0
            double[] y10 = LayerNorm.layerNorm(x10, ones(n), zero, 0);
            double[] ys = LayerNorm.layerNorm(xs, ones(n), zero, 0);
            for (int j = 0; j < n; j++) {
                need(Math.abs(y10[j] - y[j]) <= 8 * U * Math.abs(exact[j]), "multiplying the example by 10 changed it");
                need(Math.abs(ys[j] - y[j]) <= 8 * U * Math.abs(exact[j]), "shifting the example changed it");
            }

            // 4. no other example matters
            double[] again = LayerNorm.layerNorm(xd, g, b, 0);
            for (int j = 0; j < n; j++) need(again[j] == yg[j], "the same example gave another output");
        }

        // 3, the failing case: eps = 1 on a small example
        double[] small = {0, 0.5, 1, 0.25};
        double[] a = LayerNorm.layerNorm(small, ones(4), new double[4], 1);
        double[] tenTimes = LayerNorm.layerNorm(new double[] {0, 5, 10, 2.5}, ones(4), new double[4], 1);
        need(Math.abs(a[2] - tenTimes[2]) > 0.1, "the scale check cannot fail");

        // 4. rows of a batch, alone or together
        for (int trial = 0; trial < 2000; trial++) {
            int n = 1 + r.nextInt(10), rows = 2 + r.nextInt(5);
            double[][] batch = new double[rows][n];
            for (double[] row : batch) for (int j = 0; j < n; j++) row[j] = r.nextGaussian();
            double[] g = new double[n], b = new double[n];
            for (int j = 0; j < n; j++) {
                g[j] = r.nextGaussian();
                b[j] = r.nextGaussian();
            }
            double[] alone = LayerNorm.layerNorm(batch[0].clone(), g, b, 1e-5);
            for (int k = 1; k < rows; k++) LayerNorm.layerNorm(batch[k], g, b, 1e-5);
            double[] after = LayerNorm.layerNorm(batch[0], g, b, 1e-5);
            for (int j = 0; j < n; j++) need(alone[j] == after[j], "an example's output depends on other examples");
        }

        // 5. one feature
        for (int trial = 0; trial < 1000; trial++) {
            double beta = r.nextGaussian();
            double[] out = LayerNorm.layerNorm(new double[] {r.nextGaussian() * 1e6}, new double[] {r.nextGaussian()},
                    new double[] {beta}, 1e-5);
            need(out[0] == beta, "one feature does not give beta");
        }

        // 6. the worked numbers
        double[] w = LayerNorm.layerNorm(new double[] {2, 4, 6}, ones(3), new double[3], 0);
        double[] w10 = LayerNorm.layerNorm(new double[] {20, 40, 60}, ones(3), new double[3], 0);
        need(Math.abs(w[2] - 1.224744871391589) <= 1e-12, "6 does not become 1.224744871391589");
        need(Math.abs(w[0] + 1.224744871391589) <= 1e-12, "2 does not become -1.224744871391589");
        need(Math.abs(w[1]) <= 1e-15, "4 does not become 0");
        for (int j = 0; j < 3; j++) need(Math.abs(w10[j] - w[j]) <= 1e-12, "20, 40, 60 does not give the same three");
        need(Math.abs(w[2] - 2 / Math.sqrt(8.0 / 3)) <= 1e-12, "6 does not become 2 / sqrt(8/3)");

        System.out.println("OK B-layer-norm checks=" + checks);
        if (args.length > 0) System.out.println("2, 4, 6 become " + java.util.Arrays.toString(w));
    }
}
