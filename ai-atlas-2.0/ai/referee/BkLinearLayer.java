// V1 · 2026-12-23 15:38 CST
import atlas.LinearLayer;
import atlas.MatmulCost;
import java.util.Random;

/**
 * Referee for B-linear-layer. The second model is the same layer in exact whole numbers: each
 * output a long sum of weight times input plus its shift. Every bound was derived before the
 * first run.
 *  1. whole-number W, b, x: y = W x + b equals the long sums exactly (every partial sum is an
 *     integer under 2^53, so no rounding happens);
 *  2. row i of W with b_i is a linear model of its own: oneModelPerOutput gives the same y, exactly
 *     in whole numbers and within 2 (n + 1) u times the sum of |terms| for random reals;
 *  3. the knobs are m n + m (counted from the arrays) and one input costs m n multiply-adds
 *     (counted by the direct triple loop of A-matmul-cost);
 *  4. a matrix cannot move zero: x = 0 gives exactly b, and with b = 0 exactly 0;
 *  5. two layers are one: W2 (W1 x + b1) + b2 equals (W2 W1) x + (W2 b1 + b2), exactly in
 *     whole numbers;
 *  6. XOR is out of reach: for every layer the values at (0,0) and (1,1) add to the same as at
 *     (0,1) and (1,0) (exact in whole numbers), while XOR needs 0 against 2; a bent map (a cut at
 *     zero after the layer) breaks that identity, so the check can fail;
 *  7. the worked numbers: outputs 3 and 10, 8 knobs, 7850 knobs and 7840 multiply-adds for 784 to 10;
 *  8. a shift count that differs from the rows of W is refused.
 */
public class BkLinearLayer {
    static final double U = 0x1p-53;
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-linear-layer " + why);
            System.exit(1);
        }
    }

    static long[] exact(long[][] w, long[] b, long[] x) {
        long[] y = new long[w.length];
        for (int i = 0; i < w.length; i++) {
            long s = b[i];
            for (int j = 0; j < x.length; j++) s += w[i][j] * x[j];
            y[i] = s;
        }
        return y;
    }

    static double[] d(long[] v) {
        double[] o = new double[v.length];
        for (int i = 0; i < v.length; i++) o[i] = v[i];
        return o;
    }

    static double[][] d(long[][] v) {
        double[][] o = new double[v.length][];
        for (int i = 0; i < v.length; i++) o[i] = d(v[i]);
        return o;
    }

    static long[][] randomMatrix(Random r, int m, int n) {
        long[][] w = new long[m][n];
        for (long[] row : w) for (int j = 0; j < n; j++) row[j] = r.nextInt(41) - 20;
        return w;
    }

    static long[] randomVector(Random r, int n) {
        long[] v = new long[n];
        for (int j = 0; j < n; j++) v[j] = r.nextInt(41) - 20;
        return v;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);

        for (int trial = 0; trial < 20000; trial++) {
            int m = 1 + r.nextInt(8), n = 1 + r.nextInt(8), k = 1 + r.nextInt(8);
            long[][] w = randomMatrix(r, m, n);
            long[] b = randomVector(r, m), x = randomVector(r, n);
            double[][] wd = d(w);
            double[] bd = d(b), xd = d(x);

            // 1 and 2. exact sums, and one model per output
            double[] y = LinearLayer.linearLayer(wd, bd, xd);
            long[] ex = exact(w, b, x);
            need(y.length == m, "the output does not have m numbers");
            for (int i = 0; i < m; i++) need(y[i] == ex[i], "y = W x + b is not the exact sum");
            double[] per = LinearLayer.oneModelPerOutput(wd, bd, xd);
            for (int i = 0; i < m; i++) need(per[i] == ex[i], "a row with its shift is not a linear model");

            double[][] wr = new double[m][n];
            double[] br = new double[m], xr = new double[n];
            for (int i = 0; i < m; i++) {
                br[i] = r.nextGaussian();
                for (int j = 0; j < n; j++) wr[i][j] = r.nextGaussian();
            }
            for (int j = 0; j < n; j++) xr[j] = r.nextGaussian();
            double[] a = LinearLayer.linearLayer(wr, br, xr), c = LinearLayer.oneModelPerOutput(wr, br, xr);
            for (int i = 0; i < m; i++) {
                double mag = Math.abs(br[i]);
                for (int j = 0; j < n; j++) mag += Math.abs(wr[i][j] * xr[j]);
                need(Math.abs(a[i] - c[i]) <= 2 * (n + 1) * U * mag, "the two forms of the layer disagree");
            }

            // 3. knobs and multiply-adds
            need(LinearLayer.parameters(m, n) == (long) wd.length * wd[0].length + bd.length, "the knob count is wrong");
            long[] count = {0};
            double[][] col = new double[n][1];
            for (int j = 0; j < n; j++) col[j][0] = xd[j];
            MatmulCost.multiply(wd, col, count);
            need(LinearLayer.multiplyAdds(m, n) == count[0] && count[0] == (long) m * n, "the cost is not m n");

            // 4. zero in, the shift out
            double[] zero = LinearLayer.linearLayer(wd, bd, new double[n]);
            double[] none = LinearLayer.linearLayer(wd, new double[m], new double[n]);
            for (int i = 0; i < m; i++) need(zero[i] == bd[i] && none[i] == 0, "the matrix moved zero");

            // 5. two layers are one
            long[][] w2 = randomMatrix(r, k, m);
            long[] b2 = randomVector(r, k);
            long[][] w21 = new long[k][n];
            long[] b21 = new long[k];
            for (int i = 0; i < k; i++) {
                b21[i] = b2[i];
                for (int l = 0; l < m; l++) {
                    b21[i] += w2[i][l] * b[l];
                    for (int j = 0; j < n; j++) w21[i][j] += w2[i][l] * w[l][j];
                }
            }
            double[] twice = LinearLayer.linearLayer(d(w2), d(b2), y);
            double[] once = LinearLayer.linearLayer(d(w21), d(b21), xd);
            for (int i = 0; i < k; i++) need(twice[i] == once[i], "two layers are not one layer");

            // 6. the midpoint identity on the four XOR corners
            long[][] w1 = randomMatrix(r, 1, 2);
            long[] b1 = randomVector(r, 1);
            double[][] w1d = d(w1);
            double[] b1d = d(b1);
            double f00 = LinearLayer.linearLayer(w1d, b1d, new double[] {0, 0})[0];
            double f11 = LinearLayer.linearLayer(w1d, b1d, new double[] {1, 1})[0];
            double f01 = LinearLayer.linearLayer(w1d, b1d, new double[] {0, 1})[0];
            double f10 = LinearLayer.linearLayer(w1d, b1d, new double[] {1, 0})[0];
            need(f00 + f11 == f01 + f10, "the ends do not average to the midpoint");
        }
        double cut00 = Math.max(0, 1 * 0 + 1 * 0 - 1), cut11 = Math.max(0, 1 + 1 - 1);
        double cut01 = Math.max(0, 0 + 1 - 1), cut10 = Math.max(0, 1 + 0 - 1);
        need(cut00 + cut11 != cut01 + cut10, "the midpoint check cannot fail");

        // 7. the worked numbers
        double[] worked = LinearLayer.linearLayer(new double[][] {{2, -1, 0}, {1, 1, 1}},
                new double[] {1, -2}, new double[] {3, 4, 5});
        need(worked[0] == 3 && worked[1] == 10, "the worked outputs are not 3 and 10");
        need(LinearLayer.parameters(2, 3) == 8, "the worked layer does not have 8 knobs");
        need(LinearLayer.parameters(10, 784) == 7850, "784 to 10 does not have 7850 knobs");
        long[] count = {0};
        MatmulCost.multiply(new double[10][784], new double[784][1], count);
        need(LinearLayer.multiplyAdds(10, 784) == 7840 && count[0] == 7840, "784 to 10 does not cost 7840");

        // 8. refusal
        boolean refused = false;
        try {
            LinearLayer.linearLayer(new double[2][3], new double[3], new double[3]);
        } catch (IllegalArgumentException e) {
            refused = true;
        }
        need(refused, "a shift count unlike the rows of W was accepted");

        System.out.println("OK B-linear-layer checks=" + checks);
        if (args.length > 0) System.out.println("worked y = (" + worked[0] + ", " + worked[1] + ")");
    }
}
