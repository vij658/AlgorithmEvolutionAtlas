// V1 · 2026-12-23 15:45 CST
import atlas.SupervisedTuning;
import atlas.TrainingStep;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

// Model: the loss written as -ln of a ratio of exponentials, its gradient by central differences,
// and a second Adam in the textbook form with the bias correction folded into the rate.
// 1. Every neighbouring pair of a row, in order.
// 2. Seeded scores and pairs: the same loss; gradient within 1e-8 (h = 1e-5 on a smooth loss
//    with third derivative below 1, and rounding of about 1e-10).
// 3. 100 steps by the second Adam: the same weights within 1e-9; pretrained copy unchanged.
// 4. Rows never seen stay exactly; each row still adds to 1, so the gain comes from the others.
// 5. The page numbers: 0.8, 0.1, ln 10, then 0.987 and 0.013, to the places printed.
// Left out: drift of other skills, which a table with one row per token cannot show.
public class BkSupervisedTuning {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-supervised-tuning " + what);
            System.exit(1);
        }
        checks++;
    }

    static double chance(double[] w, int v, int a, int b) {
        double sum = 0;
        for (int c = 0; c < v; c++) {
            sum += Math.exp(w[a * v + c] - w[a * v + b]);
        }
        return 1 / sum;
    }

    static double loss(double[] w, int v, List<int[]> pairs) {
        double sum = 0;
        for (int[] p : pairs) {
            sum -= Math.log(chance(w, v, p[0], p[1]));
        }
        return sum / pairs.size();
    }

    static double[] slope(double[] w, int v, List<int[]> pairs) {
        double[] g = new double[w.length];
        double[] x = w.clone();
        for (int i = 0; i < w.length; i++) {
            x[i] = w[i] + 1e-5;
            double up = loss(x, v, pairs);
            x[i] = w[i] - 1e-5;
            double down = loss(x, v, pairs);
            x[i] = w[i];
            g[i] = (up - down) / 2e-5;
        }
        return g;
    }

    /** Adam on the exact gradient: p - truth, shared over the pairs. */
    static double[] adam(double[] start, int v, List<int[]> pairs, int steps, double rate) {
        double[] w = start.clone();
        double[] m = new double[w.length];
        double[] s = new double[w.length];
        double p1 = 1;
        double p2 = 1;
        for (int k = 0; k < steps; k++) {
            double[] g = new double[w.length];
            for (int[] pair : pairs) {
                for (int b = 0; b < v; b++) {
                    g[pair[0] * v + b] += (chance(w, v, pair[0], b) - (b == pair[1] ? 1 : 0)) / pairs.size();
                }
            }
            p1 *= 0.9;
            p2 *= 0.999;
            for (int i = 0; i < w.length; i++) {
                m[i] += 0.1 * (g[i] - m[i]);
                s[i] += 0.001 * (g[i] * g[i] - s[i]);
                w[i] -= rate * (m[i] / (1 - p1)) / (Math.sqrt(s[i] / (1 - p2)) + 1e-8);
            }
        }
        return w;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int trial = 0; trial < 300; trial++) {
            int v = 2 + r.nextInt(4);
            List<Integer> ids = new ArrayList<>();
            for (int i = 1 + r.nextInt(7); i > 0; i--) {
                ids.add(r.nextInt(v));
            }
            ids.add(r.nextInt(v));
            List<int[]> pairs = SupervisedTuning.pairs(ids);
            check(pairs.size() == ids.size() - 1, "pair count");
            for (int i = 0; i < pairs.size(); i++) {
                check(pairs.get(i)[0] == ids.get(i) && pairs.get(i)[1] == ids.get(i + 1), "pair " + i);
            }
            double[] w = new double[v * v];
            for (int i = 0; i < w.length; i++) {
                w[i] = 4 * r.nextDouble() - 2;
            }
            TrainingStep.Objective o = SupervisedTuning.objective(pairs, v);
            double[] g = new double[w.length];
            check(Math.abs(o.lossAndGradient(w, g) - loss(w, v, pairs)) < 1e-12, "loss");
            double[] want = slope(w, v, pairs);
            for (int i = 0; i < w.length; i++) {
                check(Math.abs(g[i] - want[i]) < 1e-8, "gradient " + g[i] + " " + want[i]);
            }
            double[] before = w.clone();
            double[] got = SupervisedTuning.supervisedTuning(w, o, 20, 0.05);
            double[] mine = adam(before, v, pairs, 20, 0.05);
            check(Arrays.equals(w, before), "pretrained weights changed");
            for (int i = 0; i < w.length; i++) {
                check(Math.abs(got[i] - mine[i]) < 1e-9, "weights after tuning");
                boolean seen = false;
                for (int[] p : pairs) {
                    seen |= p[0] == i / v;
                }
                check(seen || got[i] == w[i], "unseen row moved");
            }
            for (int a = 0; a < v; a++) {
                double sum = 0;
                for (double p : SupervisedTuning.row(got, v, a)) {
                    sum += p;
                }
                check(Math.abs(sum - 1) < 1e-12, "row adds to 1");
            }
        }
        double[] pre = new double[9];
        pre[0] = Math.log(0.1);
        pre[1] = Math.log(0.8);
        pre[2] = Math.log(0.1);
        List<int[]> one = new ArrayList<>();
        one.add(new int[] {0, 2});
        TrainingStep.Objective o = SupervisedTuning.objective(one, 3);
        double[] p0 = SupervisedTuning.row(pre, 3, 0);
        check(Math.abs(p0[1] - 0.8) < 1e-12 && Math.abs(p0[2] - 0.1) < 1e-12, "start chances");
        check(Math.abs(o.lossAndGradient(pre, new double[9]) - Math.log(10)) < 1e-12, "ln 10");
        double[] w = SupervisedTuning.supervisedTuning(pre, o, 100, 0.1);
        double[] p1 = SupervisedTuning.row(w, 3, 0);
        double after = loss(w, 3, one);
        check(Math.abs(p1[2] - 0.987) < 5e-4, "answer chance " + p1[2]);
        check(Math.abs(after - 0.013) < 5e-4, "loss after " + after);
        check(p1[0] < p0[0] && p1[1] < p0[1], "gain taken from the others");
        check(Math.abs(p1[2] - chance(adam(pre, 3, one, 100, 0.1), 3, 0, 2)) < 1e-9, "second Adam");
        System.out.println("OK B-supervised-tuning checks=" + checks);
        if (args.length > 0) {
            System.out.println("after " + Arrays.toString(p1) + " loss " + after);
        }
    }
}
