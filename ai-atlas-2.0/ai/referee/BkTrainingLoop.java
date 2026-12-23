// V1 · 2026-12-23 15:20 CST
import atlas.GradientDescent;
import atlas.SquaredErrorGradient;
import java.util.Random;

/**
 * Referee for B-training-loop. The second model is the same loop written out by hand: its own
 * predictions, its own score and slopes from the formulas, its own step; and the closed-form
 * curvature of this score, whose largest value sets the step limit. Every bound was derived first.
 *  1. random small data (m <= 8, |values| <= 5, eta <= 0.01): after k <= 50 rounds the class and the
 *     hand loop agree within 1e-11 (each round adds at most about 1.5e-14 of rounding; the steps
 *     never stretch an error, as eta is under the limit);
 *  2. with eta under 2 / (sharpest bend), the error never rises from one round to the next;
 *  3. the four points: rounds 0, 1 and 2 give (0, 0, 18.5), (1.175, 0.4, 0.552...) and
 *     (1.36875, 0.46625, 0.0637...), within 16u of each value; run to flat slopes it settles on
 *     the best line (1.4, 0.5) within 1e-9;
 *  4. the step limit: the score's second derivatives are 15, 5 and 2, so the sharpest bend is
 *     (17 + sqrt 269) / 2 and the limit about 0.12; at 0.13 the first step lifts the error from
 *     18.5 to about 25 and the class stops with an error; at 0.119 it runs 3000 rounds without one,
 *     and at 0.121 it stops with an error;
 *  5. the other two stops: no rounds leaves every knob at 0, and slopes already flat stop at once.
 * Left out: the count of multiply-adds, which cannot be seen from outside the class.
 */
public class BkTrainingLoop {
    static final double U = 0x1p-53;
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-training-loop " + why);
            System.exit(1);
        }
    }

    static double score(double[] k, double[][] x, double[] y) {
        int n = k.length - 1;
        double s = 0;
        for (int i = 0; i < y.length; i++) {
            double e = k[n] - y[i];
            for (int j = 0; j < n; j++) e += k[j] * x[i][j];
            s += e * e;
        }
        return s / y.length;
    }

    static double[] handRound(double[] k, double[][] x, double[] y, double eta) {
        int n = k.length - 1, m = y.length;
        double[] g = new double[n + 1];
        for (int i = 0; i < m; i++) {
            double e = k[n] - y[i];
            for (int j = 0; j < n; j++) e += k[j] * x[i][j];
            for (int j = 0; j < n; j++) g[j] += e * x[i][j];
            g[n] += e;
        }
        double[] next = new double[n + 1];
        for (int j = 0; j <= n; j++) next[j] = k[j] - eta * (2.0 / m) * g[j];
        return next;
    }

    static boolean stopsWithError(double[][] x, double[] y, double eta, int rounds) {
        try {
            atlas.TrainingLoop.trainingLoop(x, y, eta, rounds, 0);
            return false;
        } catch (ArithmeticException e) {
            return true;
        }
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);

        // 1 and 2. against the hand loop; the error never rises under the limit
        for (int trial = 0; trial < 400; trial++) {
            int m = 1 + r.nextInt(8), n = 1 + r.nextInt(3);
            double[][] x = new double[m][n];
            double[] y = new double[m];
            for (int i = 0; i < m; i++) {
                for (int j = 0; j < n; j++) x[i][j] = r.nextInt(11) - 5;
                y[i] = r.nextInt(11) - 5;
            }
            // the largest bend of the score is at most 2 (sum of squares of a row of [x 1]) <= 2 * 76
            double eta = 0.01;
            double[] hand = new double[n + 1];
            double last = score(hand, x, y);
            for (int k = 1; k <= 50; k++) {
                hand = handRound(hand, x, y, eta);
                double now = score(hand, x, y);
                need(now <= last * (1 + 1e-12) + 1e-12, "the error rose under the step limit");
                last = now;
                if (k % 10 == 0 || k <= 3) {
                    double[] got = atlas.TrainingLoop.trainingLoop(x, y, eta, k, 0);
                    for (int j = 0; j <= n; j++) {
                        need(Math.abs(got[j] - hand[j]) <= 1e-11, "the loop and the hand loop differ");
                    }
                }
            }
        }

        // 3. the four points
        double[][] x4 = {{1}, {2}, {3}, {4}};
        double[] y4 = {2, 3, 5, 6};
        double[] k0 = atlas.TrainingLoop.trainingLoop(x4, y4, 0.05, 0, 0);
        double[] k1 = atlas.TrainingLoop.trainingLoop(x4, y4, 0.05, 1, 0);
        double[] k2 = atlas.TrainingLoop.trainingLoop(x4, y4, 0.05, 2, 0);
        need(k0[0] == 0 && k0[1] == 0 && score(k0, x4, y4) == 18.5, "start: 0, 0, 18.5");
        need(Math.abs(k1[0] - 1.175) <= 16 * U * 1.175 && Math.abs(k1[1] - 0.4) <= 16 * U,
                "round 1: 1.175 and 0.4");
        need(Math.abs(score(k1, x4, y4) - 0.5521875) <= 1e-12 && Math.round(score(k1, x4, y4) * 1000) == 552,
                "round 1 scores 0.552");
        need(Math.abs(k2[0] - 1.36875) <= 32 * U * 1.36875 && Math.abs(k2[1] - 0.46625) <= 32 * U,
                "round 2: 1.36875 and 0.46625");
        need(Math.abs(score(k2, x4, y4) - 0.06373671875) <= 1e-12 && Math.round(score(k2, x4, y4) * 1000) == 64,
                "round 2 scores 0.064");
        double[] settled = atlas.TrainingLoop.trainingLoop(x4, y4, 0.05, 100000, 1e-12);
        need(Math.abs(settled[0] - 1.4) <= 1e-9 && Math.abs(settled[1] - 0.5) <= 1e-9, "it does not settle on 1.4, 0.5");
        need(Math.abs(score(settled, x4, y4) - 0.05) <= 1e-12, "it does not settle at error 0.05");

        // 4. the step limit
        double bend = (17 + Math.sqrt(269)) / 2, limit = 2 / bend;
        need(Math.abs(limit - 0.11975610662865495) <= 1e-12 && Math.round(limit * 100) == 12, "the limit is about 0.12");
        double[] g0 = SquaredErrorGradient.squaredErrorGradient(new double[] {0}, 0, x4, y4);
        double[] over = GradientDescent.step(new double[] {0, 0}, g0, 0.13);
        need(Math.abs(over[0] - 3.055) <= 8 * U * 4 && Math.abs(over[1] - 1.04) <= 8 * U * 2, "one step of 0.13");
        double lifted = score(over, x4, y4);
        need(Math.abs(lifted - 25.3527875) <= 1e-9 && Math.round(lifted) == 25 && lifted > 18.5, "0.13 lifts 18.5 to about 25");
        need(stopsWithError(x4, y4, 0.13, 5), "at 0.13 the class did not stop with an error");
        need(!stopsWithError(x4, y4, 0.119, 3000), "at 0.119 the class stopped");
        need(stopsWithError(x4, y4, 0.121, 3000), "at 0.121 the class did not stop with an error");

        // 5. the other stops
        double[] none = atlas.TrainingLoop.trainingLoop(x4, y4, 0.05, 0, 0);
        need(none[0] == 0 && none[1] == 0, "no rounds moved the knobs");
        double[] flat = atlas.TrainingLoop.trainingLoop(x4, y4, 0.05, 100, 1e9);
        need(flat[0] == 0 && flat[1] == 0, "flat slopes did not stop at once");

        System.out.println("OK B-training-loop checks=" + checks);
        if (args.length > 0) System.out.println("limit " + limit + ", lifted " + lifted + ", settled " + settled[0] + " " + settled[1]);
    }
}
