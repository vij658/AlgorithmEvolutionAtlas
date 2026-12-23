// V1 · 2026-12-23 16:09 CST
import atlas.AnswerReinforcement;
import atlas.ClippedUpdate;
import java.util.Arrays;
import java.util.Random;

// Model: the mean clipped objective (1/N) sum_d surrogate(p(d) / p_old(d), A_d, eps) differentiated by
// central differences in the scores, and the expected gradient with a baseline listed over every answer.
// 1. surrogate on a grid of ratios, advantages and eps equals A min(r, 1 + eps) for A > 0 and
//    A max(r, 1 - eps) for A < 0, exactly (multiplying by A keeps or flips order in floating point).
// 2. A baseline V changes no expected gradient: sum_y p(y) (r(y) - V) (1[a = y] - p_a) equals the plain
//    one within 1e-12, for 2000 seeded cases.
// 3. Each pass is rate times the gradient of the mean clipped objective, within rate * 1e-8, checked at
//    passes 0 to 30 of seeded cases whenever no ratio is within 1e-3 of a band edge (h = 1e-5; the
//    truncation is near 4e-10, the rounding near 2e-10).
// 4. The page: three equal answers, the first drawn, A = 1, eps = 0.2, rate 0.1: after 10 passes its
//    chance is 0.405 and the ratio 1.216 (three places); 100 passes give exactly the same scores; the
//    last pass that moved began under 1.2 and ended over it; with no clip 100 passes give 0.97.
// 5. The clip does not bound one step: at rate 10 one pass takes the ratio past 1.7.
public class BkClippedUpdate {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-clipped-update " + what);
            System.exit(1);
        }
        checks++;
    }

    static double objective(double[] theta, double[] old, int[] drawn, double[] reward, double baseline, double eps) {
        double[] p = AnswerReinforcement.policy(theta);
        double sum = 0;
        for (int d : drawn) {
            sum += ClippedUpdate.surrogate(p[d] / old[d], reward[d] - baseline, eps);
        }
        return sum / drawn.length;
    }

    public static void main(String[] args) {
        double[] advantages = {-2, -1, -0.5, 0.5, 1, 2};
        double[] epsilons = {0.1, 0.2, 0.3};
        for (int i = 0; i <= 300; i++) {
            double ratio = i / 100.0;
            for (double a : advantages) {
                for (double eps : epsilons) {
                    double want = a > 0 ? a * Math.min(ratio, 1 + eps) : a * Math.max(ratio, 1 - eps);
                    check(ClippedUpdate.surrogate(ratio, a, eps) == want, "surrogate at " + ratio + " " + a + " " + eps);
                }
            }
        }

        Random r = new Random(12345L);
        for (int trial = 0; trial < 2000; trial++) {
            int n = 2 + r.nextInt(5);
            double[] theta = new double[n];
            double[] reward = new double[n];
            for (int a = 0; a < n; a++) {
                theta[a] = 2 * r.nextDouble() - 1;
                reward[a] = 4 * r.nextDouble() - 2;
            }
            double v = 4 * r.nextDouble() - 2;
            double[] p = AnswerReinforcement.policy(theta);
            double[] plain = AnswerReinforcement.exactGradient(theta, reward);
            for (int a = 0; a < n; a++) {
                double g = 0;
                for (int y = 0; y < n; y++) {
                    g += p[y] * (reward[y] - v) * ((a == y ? 1 : 0) - p[a]);
                }
                check(Math.abs(g - plain[a]) < 1e-12, "a baseline changed the expected gradient");
            }
        }

        int compared = 0;
        for (int trial = 0; trial < 200; trial++) {
            int n = 3 + r.nextInt(3);
            double[] theta = new double[n];
            double[] reward = new double[n];
            for (int a = 0; a < n; a++) {
                theta[a] = 2 * r.nextDouble() - 1;
                reward[a] = 4 * r.nextDouble() - 2;
            }
            double[] old = AnswerReinforcement.policy(theta);
            int[] drawn = new int[4 + r.nextInt(5)];
            for (int k = 0; k < drawn.length; k++) {
                double u = r.nextDouble();
                double sum = 0;
                drawn[k] = n - 1;
                for (int a = 0; a < n; a++) {
                    sum += old[a];
                    if (u < sum) {
                        drawn[k] = a;
                        break;
                    }
                }
            }
            double baseline = AnswerReinforcement.expected(old, reward);
            double eps = 0.1 + 0.2 * r.nextDouble();
            double rate = 0.1;
            for (int s = 0; s <= 30; s += 3) {
                double[] at = ClippedUpdate.clippedUpdate(theta, drawn, reward, baseline, eps, rate, s);
                double[] next = ClippedUpdate.clippedUpdate(theta, drawn, reward, baseline, eps, rate, s + 1);
                double[] p = AnswerReinforcement.policy(at);
                boolean edge = false;
                for (int d : drawn) {
                    double ratio = p[d] / old[d];
                    edge |= Math.abs(ratio - (1 + eps)) < 1e-3 || Math.abs(ratio - (1 - eps)) < 1e-3;
                }
                if (edge) {
                    continue;
                }
                double h = 1e-5;
                for (int a = 0; a < n; a++) {
                    double keep = at[a];
                    at[a] = keep + h;
                    double up = objective(at, old, drawn, reward, baseline, eps);
                    at[a] = keep - h;
                    double down = objective(at, old, drawn, reward, baseline, eps);
                    at[a] = keep;
                    double step = next[a] - at[a];
                    check(Math.abs(step - rate * (up - down) / (2 * h)) < rate * 1e-8, "a pass is not the clipped gradient");
                }
                compared++;
            }
        }
        check(compared > 1000, "too few passes compared: " + compared);

        double[] zero = new double[3];
        int[] first = {0};
        double[] one = {1, 0, 0};
        double[] ten = ClippedUpdate.clippedUpdate(zero, first, one, 0, 0.2, 0.1, 10);
        double[] hundred = ClippedUpdate.clippedUpdate(zero, first, one, 0, 0.2, 0.1, 100);
        double chance = AnswerReinforcement.policy(ten)[0];
        double ratio = chance / (1.0 / 3);
        check(Math.round(chance * 1000) == 405 && Math.round(ratio * 1000) == 1216, "0.405 and 1.216");
        check(Arrays.equals(ten, hundred), "passes after the edge still moved");
        int last = 0;
        for (int s = 1; s <= 10; s++) {
            if (!Arrays.equals(ClippedUpdate.clippedUpdate(zero, first, one, 0, 0.2, 0.1, s),
                    ClippedUpdate.clippedUpdate(zero, first, one, 0, 0.2, 0.1, s - 1))) {
                last = s;
            }
        }
        double before = AnswerReinforcement.policy(ClippedUpdate.clippedUpdate(zero, first, one, 0, 0.2, 0.1, last - 1))[0] * 3;
        check(last > 0 && before < 1.2 && ratio > 1.2, "the last pass did not overshoot the edge");
        double free = AnswerReinforcement.policy(ClippedUpdate.clippedUpdate(zero, first, one, 0, 1e9, 0.1, 100))[0];
        check(Math.round(free * 100) == 97, "0.97 with no clip");
        double jump = AnswerReinforcement.policy(ClippedUpdate.clippedUpdate(zero, first, one, 0, 0.2, 10, 1))[0] * 3;
        check(jump > 1.7, "one large pass stayed near the band");
        System.out.println("OK B-clipped-update checks=" + checks);
        if (args.length > 0) {
            System.out.println("chance " + chance + " ratio " + ratio + " last moving pass " + last + " (began at " + before
                    + ") no clip " + free + " one pass at rate 10 " + jump);
        }
    }
}
