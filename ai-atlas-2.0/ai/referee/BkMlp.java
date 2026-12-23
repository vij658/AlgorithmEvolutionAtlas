// V1 · 2026-12-23 16:02 CST
import atlas.Mlp;
import java.util.Random;

/**
 * Referee for B-mlp. The second model is the same network in exact whole numbers: every sum a long,
 * every bend max(0, s) on the long, the last layer left straight; and the knob and multiply-add
 * counts taken from the arrays and from a counting loop, not from a formula. Every bound was
 * derived before the first run.
 *  1. random relu networks of 1 to 4 layers on whole numbers: every layer's sums and outputs from
 *     forward equal the exact model (all partial sums stay far under 2^53), the last layer is not
 *     bent, and mlp returns the last output;
 *  2. with the "linear" kind the network equals the exact product of its layers;
 *  3. parameters and multiplyAdds equal the counts taken from the arrays and a counting loop;
 *  4. one bent unit cannot do XOR: for every unit with whole-number knobs in [-4, 4] and each of
 *     relu, sigmoid and tanh, and every read-out in [-4, 4], the sums obey
 *     s(0,1) + s(1,0) = s(0,0) + s(1,1) exactly, and the two corners that should be high are not
 *     both above the two that should be low; the two-hinge network passes that test, so the
 *     check can fail;
 *  5. the worked numbers: the XOR network gives 0, 1, 1, 0 and has 9 knobs; 784 to 100 to 10 has
 *     79510 knobs and costs 79400 multiply-adds.
 */
public class BkMlp {
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-mlp " + why);
            System.exit(1);
        }
    }

    static double[][][] toD(long[][][] w) {
        double[][][] o = new double[w.length][][];
        for (int k = 0; k < w.length; k++) {
            o[k] = new double[w[k].length][];
            for (int i = 0; i < w[k].length; i++) {
                o[k][i] = new double[w[k][i].length];
                for (int j = 0; j < w[k][i].length; j++) o[k][i][j] = w[k][i][j];
            }
        }
        return o;
    }

    static double[][] toD(long[][] b) {
        double[][] o = new double[b.length][];
        for (int k = 0; k < b.length; k++) {
            o[k] = new double[b[k].length];
            for (int i = 0; i < b[k].length; i++) o[k][i] = b[k][i];
        }
        return o;
    }

    static boolean separates(double h00, double h01, double h10, double h11) {
        return Math.min(h01, h10) > Math.max(h00, h11);
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);

        for (int trial = 0; trial < 20000; trial++) {
            int layers = 1 + r.nextInt(4);
            long[] widths = new long[layers + 1];
            for (int k = 0; k <= layers; k++) widths[k] = 1 + r.nextInt(5);
            long[][][] w = new long[layers][][];
            long[][] b = new long[layers][];
            for (int k = 0; k < layers; k++) {
                w[k] = new long[(int) widths[k + 1]][(int) widths[k]];
                b[k] = new long[(int) widths[k + 1]];
                for (int i = 0; i < widths[k + 1]; i++) {
                    b[k][i] = r.nextInt(7) - 3;
                    for (int j = 0; j < widths[k]; j++) w[k][i][j] = r.nextInt(7) - 3;
                }
            }
            long[] x = new long[(int) widths[0]];
            double[] xd = new double[x.length];
            for (int j = 0; j < x.length; j++) {
                x[j] = r.nextInt(7) - 3;
                xd[j] = x[j];
            }
            double[][][] wd = toD(w);
            double[][] bd = toD(b);

            // 1 and 2. exact relu and linear networks
            for (String kind : new String[] {"relu", "linear"}) {
                double[][] all = Mlp.forward(kind, wd, bd, xd);
                need(all.length == 2 * layers, "forward does not keep a sum and an output per layer");
                long[] h = x;
                for (int k = 0; k < layers; k++) {
                    long[] z = new long[(int) widths[k + 1]], hn = new long[z.length];
                    for (int i = 0; i < z.length; i++) {
                        long s = b[k][i];
                        for (int j = 0; j < h.length; j++) s += w[k][i][j] * h[j];
                        z[i] = s;
                        boolean last = k == layers - 1;
                        hn[i] = last || kind.equals("linear") ? s : Math.max(0, s);
                    }
                    for (int i = 0; i < z.length; i++) {
                        need(all[2 * k][i] == z[i], "a layer's sums are not the exact sums");
                        need(all[2 * k + 1][i] == hn[i], "a layer's outputs are not the exact outputs");
                    }
                    h = hn;
                }
                double[] y = Mlp.mlp(kind, wd, bd, xd);
                for (int i = 0; i < y.length; i++) need(y[i] == h[i], "mlp is not the last output");
            }

            // 3. counts from the arrays and a counting loop
            long knobs = 0, madds = 0;
            for (int k = 0; k < layers; k++) {
                knobs += b[k].length;
                for (long[] row : w[k]) {
                    knobs += row.length;
                    for (int j = 0; j < row.length; j++) madds++;
                }
            }
            need(Mlp.parameters(widths) == knobs, "the knob count is not the count of the arrays");
            need(Mlp.multiplyAdds(widths) == madds, "the multiply-adds are not the counted ones");
        }

        // 4. one bent unit cannot do XOR; two hinges can
        long units = 0;
        for (String kind : new String[] {"relu", "sigmoid", "tanh"}) {
            for (int a = -4; a <= 4; a++) for (int bb = -4; bb <= 4; bb++) for (int c = -4; c <= 4; c++) {
                long s00 = c, s01 = bb + c, s10 = a + c, s11 = a + bb + c;
                need(s01 + s10 == s00 + s11, "the sums of one unit do not obey the corner identity");
                for (int v = -4; v <= 4; v++) for (int d = -4; d <= 4; d++) {
                    double[][][] w = {{{a, bb}}, {{v}}};
                    double[][] b = {{c}, {d}};
                    double h00 = Mlp.mlp(kind, w, b, new double[] {0, 0})[0];
                    double h01 = Mlp.mlp(kind, w, b, new double[] {0, 1})[0];
                    double h10 = Mlp.mlp(kind, w, b, new double[] {1, 0})[0];
                    double h11 = Mlp.mlp(kind, w, b, new double[] {1, 1})[0];
                    need(!separates(h00, h01, h10, h11), "one bent unit separated XOR");
                    units++;
                }
            }
        }
        double[][][] xw = {{{1, 1}, {1, 1}}, {{1, -2}}};
        double[][] xb = {{0, -1}, {0}};
        double[] want = {0, 1, 1, 0};
        double[][] corners = {{0, 0}, {0, 1}, {1, 0}, {1, 1}};
        double[] got = new double[4];
        for (int i = 0; i < 4; i++) {
            got[i] = Mlp.mlp("relu", xw, xb, corners[i])[0];
            need(got[i] == want[i], "the XOR network does not give 0, 1, 1, 0");
        }
        need(separates(got[0], got[1], got[2], got[3]), "the separation check cannot pass, so cannot fail");

        // 5. the worked counts
        need(Mlp.parameters(new long[] {2, 2, 1}) == 9, "the XOR network does not have 9 knobs");
        long[] big = {784, 100, 10};
        need(Mlp.parameters(big) == 784L * 100 + 100 + 100L * 10 + 10 && Mlp.parameters(big) == 79510,
                "784 to 100 to 10 does not have 79510 knobs");
        need(Mlp.multiplyAdds(big) == 784L * 100 + 100L * 10 && Mlp.multiplyAdds(big) == 79400,
                "784 to 100 to 10 does not cost 79400 multiply-adds");

        System.out.println("OK B-mlp checks=" + checks);
        if (args.length > 0) System.out.println("single-unit networks tried " + units);
    }
}
