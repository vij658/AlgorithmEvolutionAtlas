// V1 · 2026-12-23 16:08 CST
import atlas.ActivationFunctions;
import atlas.Backprop;
import atlas.Initialisation;
import atlas.Mlp;
import java.util.Random;

/**
 * Referee for B-vanishing-gradient. The second model is a walk back written here from the Rule,
 * delta_(k-1) = slope(z_(k-1)) times W_k^T delta_k, run on the very network that vanishingGradient
 * builds (rebuilt from the same seed through the same calls), and exact scalings by powers of two.
 * Every bound was derived before the first run.
 *  1. vanishingGradient's length at every layer equals the length of this walk's delta within
 *     2 gamma(N) times the same length taken with absolute values, plus 4 u for the square root,
 *     N = 2 (depth + 1)(width + 4); the top length is 2 sqrt(width) within 32 u sqrt(width) (the
 *     target is the output plus or minus 1, each rounded once);
 *  2. scaling every weight by exactly 2 (gain 4 against gain 1) multiplies the output by exactly
 *     2^depth, leaves the ReLU on and off pattern unchanged, and, from the same top delta, multiplies
 *     delta at k layers below the top by exactly 2^k, entry by entry: each
 *     step back multiplies the length by a factor that grows with the weights;
 *  3. a chain of single sigmoid units with weight 1: the slope reaching the input is at most 0.25^d
 *     times the top one (within (2 d + 2) u), and the same chain with tanh breaks that bound, so the
 *     check can fail;
 *  4. chain(f, d) is f^d: 0.5^20, 0.25^10 = 9.5367431640625e-07 and 1.5^20 = 3486784401 / 1048576
 *     exactly (every partial product 3^k / 2^k is exact in doubles), which is 3325.256730079651;
 *     sqrt(1/2)^19 is 0.0013810679320049757 within 19 u relative;
 *  5. the page's measured numbers: 20 ReLU layers of width 256, gain 1, give a ratio from layer 1 to
 *     layer 20 between 0.001 and 0.002 for seeds 1 to 6; with gain 2 the ratio lies between 0.5 and
 *     2 (my reading of "near 1").
 */
public class BkVanishingGradient {
    static final double U = 0x1p-53;
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-vanishing-gradient " + why);
            System.exit(1);
        }
    }

    static double gamma(int n) {
        return n * U / (1 - n * U);
    }

    /** {delta per layer, |delta| per layer with absolute values}, for the given net, x and t. */
    static double[][][] walk(String kind, double[][][] w, double[][] b, double[] x, double[] t) {
        double[][] all = Mlp.forward(kind, w, b, x);
        int depth = w.length;
        double[][] delta = new double[depth][], abs = new double[depth][];
        double[] y = all[2 * depth - 1];
        delta[depth - 1] = new double[y.length];
        abs[depth - 1] = new double[y.length];
        for (int i = 0; i < y.length; i++) {
            delta[depth - 1][i] = 2 * (y[i] - t[i]);
            abs[depth - 1][i] = Math.abs(delta[depth - 1][i]);
        }
        for (int k = depth - 1; k > 0; k--) {
            double[] z = all[2 * k - 2];
            int n = w[k][0].length;
            delta[k - 1] = new double[n];
            abs[k - 1] = new double[n];
            for (int j = 0; j < n; j++) {
                double s = 0, a = 0;
                for (int i = 0; i < delta[k].length; i++) {
                    s += w[k][i][j] * delta[k][i];
                    a += Math.abs(w[k][i][j]) * abs[k][i];
                }
                double sl = ActivationFunctions.slope(kind, z[j]);
                delta[k - 1][j] = sl * s;
                abs[k - 1][j] = Math.abs(sl) * a;
            }
        }
        return new double[][][] {delta, abs};
    }

    static double length(double[] v) {
        double s = 0;
        for (double e : v) s += e * e;
        return Math.sqrt(s);
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);

        // 1. the measured lengths against the walk written here
        for (int trial = 0; trial < 300; trial++) {
            String kind = new String[] {"relu", "tanh", "sigmoid"}[trial % 3];
            int depth = 2 + r.nextInt(12), width = 1 + r.nextInt(40);
            double gain = 0.5 + 3.5 * r.nextDouble();
            long seed = r.nextLong();
            double[] norms = atlas.VanishingGradient.vanishingGradient(kind, depth, width, gain, seed);
            // the same network, the same input and the same target, by the same calls
            Random rr = new Random(seed);
            double[][][] w = Initialisation.network(rr, depth, width, gain);
            double[][] b = Initialisation.zeroShifts(depth, width);
            double[] x = new double[width];
            for (int j = 0; j < width; j++) x[j] = 2 * rr.nextDouble() - 1;
            double[] t = Mlp.mlp(kind, w, b, x);
            for (int i = 0; i < width; i++) t[i] += rr.nextBoolean() ? 1 : -1;
            double[][][] mine = walk(kind, w, b, x, t);
            double g = gamma(2 * (depth + 1) * (width + 4));
            need(norms.length == depth, "there is not one length per layer");
            for (int k = 0; k < depth; k++) {
                double want = length(mine[0][k]), a = length(mine[1][k]);
                need(Math.abs(norms[k] - want) <= 2 * g * a + 4 * U * want, "a layer's length is not the walk's");
            }
            need(Math.abs(norms[depth - 1] - 2 * Math.sqrt(width)) <= 8 * U * 2 * Math.sqrt(width) * 2,
                    "the top length is not 2 sqrt(width)");
        }

        // 2. weights times exactly 2: delta k layers down times exactly 2^k
        for (int trial = 0; trial < 300; trial++) {
            int depth = 2 + r.nextInt(10), width = 1 + r.nextInt(20);
            double[][][] w = Initialisation.network(r, depth, width, 1);
            double[][][] w2 = new double[depth][width][width];
            for (int k = 0; k < depth; k++) for (int i = 0; i < width; i++) for (int j = 0; j < width; j++)
                w2[k][i][j] = 2 * w[k][i][j];
            double[][] b = Initialisation.zeroShifts(depth, width);
            double[] x = new double[width];
            for (int j = 0; j < width; j++) x[j] = 2 * r.nextDouble() - 1;
            double[] y1 = Mlp.mlp("relu", w, b, x), y2 = Mlp.mlp("relu", w2, b, x);
            double[] sgn = new double[width];
            for (int i = 0; i < width; i++) sgn[i] = r.nextBoolean() ? 1 : -1;
            // the top delta is set to 2 s exactly, s = +-1, so both walks start from the same numbers
            double[][] d1 = scaledWalk(w, b, x, sgn), d2 = scaledWalk(w2, b, x, sgn);
            for (int k = 0; k < depth; k++) {
                double f = Math.pow(2, depth - 1 - k);
                for (int j = 0; j < width; j++)
                    need(d2[k][j] == f * d1[k][j], "doubling the weights does not scale delta by 2^k");
            }
            for (int i = 0; i < width; i++) need(y2[i] == Math.pow(2, depth) * y1[i], "doubling the weights does not scale the output by 2^depth");
        }

        // 3. single sigmoid units with weight 1
        boolean tanhBroke = false;
        for (int trial = 0; trial < 5000; trial++) {
            int d = 1 + r.nextInt(12);
            double[][][] w = new double[d + 1][1][1];
            double[][] b = new double[d + 1][1];
            for (int k = 0; k <= d; k++) {
                w[k][0][0] = 1;
                b[k][0] = r.nextGaussian();
            }
            double[] x = {r.nextGaussian()}, t = {r.nextGaussian()};
            Backprop.Slopes sg = Backprop.backprop("sigmoid", w, b, x, t);
            double top = sg.b[d][0];
            if (top != 0) need(Math.abs(sg.x[0]) <= Math.pow(0.25, d) * Math.abs(top) * (1 + (2 * d + 2) * U),
                    "a sigmoid chain did not shrink the slope by at least 4 per layer");
            Backprop.Slopes th = Backprop.backprop("tanh", w, b, x, t);
            if (Math.abs(th.x[0]) > Math.pow(0.25, d) * Math.abs(th.b[d][0]) * (1 + (2 * d + 2) * U)) tanhBroke = true;
        }
        need(tanhBroke, "the sigmoid bound cannot fail");

        // 4. chain
        need(atlas.VanishingGradient.chain(0.5, 20) == 1.0 / 1048576, "0.5^20 is wrong");
        need(atlas.VanishingGradient.chain(0.25, 10) == 9.5367431640625e-07, "0.25^10 is not 9.5367431640625e-07");
        double c15 = atlas.VanishingGradient.chain(1.5, 20);
        need(c15 == 3486784401.0 / 1048576, "1.5^20 is not 3486784401 / 1048576");
        need(Math.abs(c15 - 3325.256730079651) <= 1e-12 * c15, "1.5^20 is not 3325.256730079651");
        double c95 = atlas.VanishingGradient.chain(Math.sqrt(0.5), 19);
        need(Math.abs(c95 - 0.0013810679320049757) <= 20 * U * c95, "(1/2)^9.5 is not 0.0013810679320049757");

        // 5. the page's measured numbers
        double[] ratios = new double[12];
        for (long seed = 1; seed <= 6; seed++) {
            double[] n1 = atlas.VanishingGradient.vanishingGradient("relu", 20, 256, 1, seed);
            double[] n2 = atlas.VanishingGradient.vanishingGradient("relu", 20, 256, 2, seed);
            ratios[(int) seed - 1] = n1[0] / n1[19];
            ratios[(int) seed + 5] = n2[0] / n2[19];
            need(ratios[(int) seed - 1] >= 0.001 && ratios[(int) seed - 1] <= 0.002, "gain 1 is not between 0.001 and 0.002");
            need(ratios[(int) seed + 5] >= 0.5 && ratios[(int) seed + 5] <= 2, "gain 2 is not near 1");
        }

        System.out.println("OK B-vanishing-gradient checks=" + checks);
        if (args.length > 0) System.out.println("ratios for seeds 1 to 6, gain 1 then gain 2: " + java.util.Arrays.toString(ratios));
    }

    /** The walk on a ReLU net with the top delta set to 2 s exactly. */
    static double[][] scaledWalk(double[][][] w, double[][] b, double[] x, double[] s) {
        double[][] all = Mlp.forward("relu", w, b, x);
        int depth = w.length;
        double[][] delta = new double[depth][];
        delta[depth - 1] = new double[s.length];
        for (int i = 0; i < s.length; i++) delta[depth - 1][i] = 2 * s[i];
        for (int k = depth - 1; k > 0; k--) {
            double[] z = all[2 * k - 2];
            int n = w[k][0].length;
            delta[k - 1] = new double[n];
            for (int j = 0; j < n; j++) {
                double sum = 0;
                for (int i = 0; i < delta[k].length; i++) sum += w[k][i][j] * delta[k][i];
                delta[k - 1][j] = ActivationFunctions.slope("relu", z[j]) * sum;
            }
        }
        return delta;
    }
}
