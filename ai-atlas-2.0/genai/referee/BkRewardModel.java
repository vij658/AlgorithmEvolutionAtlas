// V1 · 2026-12-23 16:06 CST
import atlas.RewardModel;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// Model: the loss as minus the mean log of e^s_c / (e^s_c + e^s_r), its gradient by central differences,
// and the best gap of a two-answer record found by Newton's method on the one-number problem.
// 1. Loss equals the exponential form within 1e-10 on seeded integer features (each term is good to a
//    few ulps of numbers under 40).
// 2. Gradient equals central differences with h = 1e-4 within 1e-7: the truncation is at most
//    h^2 / 6 times |third derivative|, which is at most 0.0963 times 6^3, about 3.5e-8; rounding adds
//    about 2 eps times 40 / h, near 1e-10.
// 3. Only gaps matter: adding one vector to the features of every answer changes loss and gradient by
//    under 1e-9.
// 4. A record of 3 to 1 between two answers: Newton gives ln 3; the class, 1000 steps at rate 0.05 from
//    zero, ends within 1e-6 of it with a gradient under 1e-6 (the drill's 1.0986).
// 5. One answer always chosen, one feature: the gap after 100, 1000 and 3000 steps rises each time and
//    the loss stays above zero (no finite best); 2.97 and 6.38 to two places, as the page says.
public class BkRewardModel {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-reward-model " + what);
            System.exit(1);
        }
        checks++;
    }

    static double exponentialLoss(double[][] f, List<int[]> pairs, double[] w) {
        double sum = 0;
        for (int[] pair : pairs) {
            double sc = 0;
            double sr = 0;
            for (int k = 0; k < w.length; k++) {
                sc += w[k] * f[pair[0]][k];
                sr += w[k] * f[pair[1]][k];
            }
            sum -= Math.log(Math.exp(sc) / (Math.exp(sc) + Math.exp(sr)));
        }
        return sum / pairs.size();
    }

    static double gap(double[][] f, List<int[]> pairs, int steps, double rate) {
        double[] w = RewardModel.rewardModel(f, pairs, steps, rate);
        return RewardModel.score(f[0], w) - RewardModel.score(f[1], w);
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int trial = 0; trial < 300; trial++) {
            int answers = 2 + r.nextInt(4);
            int width = 1 + r.nextInt(3);
            double[][] f = new double[answers][width];
            double[][] moved = new double[answers][width];
            double[] add = new double[width];
            for (int k = 0; k < width; k++) {
                add[k] = r.nextInt(7) - 3;
            }
            for (int a = 0; a < answers; a++) {
                for (int k = 0; k < width; k++) {
                    f[a][k] = r.nextInt(7) - 3;
                    moved[a][k] = f[a][k] + add[k];
                }
            }
            List<int[]> pairs = new ArrayList<>();
            for (int n = 1 + r.nextInt(6); n > 0; n--) {
                int c = r.nextInt(answers);
                pairs.add(new int[] {c, (c + 1 + r.nextInt(answers - 1)) % answers});
            }
            double[] w = new double[width];
            for (int k = 0; k < width; k++) {
                w[k] = 2 * r.nextDouble() - 1;
            }
            double[] g = new double[width];
            double loss = RewardModel.objective(f, pairs).lossAndGradient(w, g);
            check(Math.abs(loss - exponentialLoss(f, pairs, w)) < 1e-10, "loss against the exponential form");
            double h = 1e-4;
            for (int k = 0; k < width; k++) {
                double keep = w[k];
                w[k] = keep + h;
                double up = exponentialLoss(f, pairs, w);
                w[k] = keep - h;
                double down = exponentialLoss(f, pairs, w);
                w[k] = keep;
                check(Math.abs(g[k] - (up - down) / (2 * h)) < 1e-7, "gradient against differences");
            }
            double[] g2 = new double[width];
            double loss2 = RewardModel.objective(moved, pairs).lossAndGradient(w, g2);
            check(Math.abs(loss2 - loss) < 1e-9, "a shared shift changed the loss");
            for (int k = 0; k < width; k++) {
                check(Math.abs(g2[k] - g[k]) < 1e-9, "a shared shift changed the gradient");
            }
        }

        double[][] two = {{1, 0}, {0, 1}};
        List<int[]> record = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            record.add(new int[] {0, 1});
        }
        record.add(new int[] {1, 0});
        double x = 0;
        for (int it = 0; it < 50; it++) {
            double s = 1 / (1 + Math.exp(-x));
            double slope = -3 * (1 - s) + s;
            x -= slope / (4 * s * (1 - s));
        }
        check(Math.abs(x - Math.log(3)) < 1e-12, "Newton's best gap " + x);
        double[] w = RewardModel.rewardModel(two, record, 1000, 0.05);
        double fitted = w[0] - w[1];
        double[] g = new double[2];
        RewardModel.objective(two, record).lossAndGradient(w, g);
        check(Math.abs(fitted - x) < 1e-6, "fitted gap " + fitted);
        check(Math.abs(g[0]) < 1e-6 && Math.abs(g[1]) < 1e-6, "gradient at the fit");

        double[][] one = {{1}, {0}};
        List<int[]> always = new ArrayList<>();
        always.add(new int[] {0, 1});
        double g100 = gap(one, always, 100, 0.05);
        double g1000 = gap(one, always, 1000, 0.05);
        double g3000 = gap(one, always, 3000, 0.05);
        check(g100 < g1000 && g1000 < g3000, "the gap settled");
        double[] w3 = RewardModel.rewardModel(one, always, 3000, 0.05);
        check(RewardModel.objective(one, always).lossAndGradient(w3, new double[1]) > 0, "loss reached zero");
        check(Math.round(g100 * 100) == 297 && Math.round(g1000 * 100) == 638, "2.97 and 6.38");
        System.out.println("OK B-reward-model checks=" + checks);
        if (args.length > 0) {
            System.out.println("fitted " + fitted + " ln 3 " + Math.log(3) + "; always: " + g100 + " " + g1000 + " " + g3000);
        }
    }
}
