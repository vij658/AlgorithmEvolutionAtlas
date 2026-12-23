// V1 · 2026-12-23 16:07 CST
import atlas.AnswerReinforcement;
import java.util.Random;

// Model: the expected reward sum_y p(y) r(y) differentiated by central differences, and the spread of
// the one-sample estimate r(y) (1[a = y] - p_a) worked out exactly by listing every y.
// 1. exactGradient equals central differences of the expected reward (h = 1e-4) within 1e-7: rewards
//    are under 3 in size, so the third derivative is under 3 * 6 and the truncation under 3e-8.
// 2. The page: chances 0.5, 0.3, 0.2 with rewards 0, 0, 1 give 0.2 and (-0.10, -0.06, 0.16), to 1e-12.
// 3. No bias: over 50 seeded cases, the mean of 20000 sampled estimates lies within six standard
//    deviations sqrt(Var / 20000) of the exact gradient, with Var listed exactly.
// 4. Equal rewards of 10: the exact gradient is 0 (within 1e-12), yet every batch of 8 draws moves the
//    second score by at least 10 * |2/8 - 0.3| = 0.5, since 8 * 0.3 is no whole number.
// 5. 200 batches of 8 at rate 0.5, draws from new Random(1): the third answer ends at about 0.99
//    (between 0.985 and 0.995), as the page says.
public class BkAnswerReinforcement {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-answer-reinforcement " + what);
            System.exit(1);
        }
        checks++;
    }

    static double expectedAt(double[] theta, double[] reward) {
        return AnswerReinforcement.expected(AnswerReinforcement.policy(theta), reward);
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int trial = 0; trial < 500; trial++) {
            int n = 2 + r.nextInt(5);
            double[] theta = new double[n];
            double[] reward = new double[n];
            for (int a = 0; a < n; a++) {
                theta[a] = 4 * r.nextDouble() - 2;
                reward[a] = 6 * r.nextDouble() - 3;
            }
            double[] g = AnswerReinforcement.exactGradient(theta, reward);
            double h = 1e-4;
            for (int a = 0; a < n; a++) {
                double keep = theta[a];
                theta[a] = keep + h;
                double up = expectedAt(theta, reward);
                theta[a] = keep - h;
                double down = expectedAt(theta, reward);
                theta[a] = keep;
                check(Math.abs(g[a] - (up - down) / (2 * h)) < 1e-7, "exact gradient against differences");
            }
        }

        double[] page = {Math.log(0.5), Math.log(0.3), Math.log(0.2)};
        double[] rewarded = {0, 0, 1};
        double[] pg = AnswerReinforcement.exactGradient(page, rewarded);
        check(Math.abs(expectedAt(page, rewarded) - 0.2) < 1e-12, "expected reward 0.2");
        check(Math.abs(pg[0] + 0.10) < 1e-12 && Math.abs(pg[1] + 0.06) < 1e-12 && Math.abs(pg[2] - 0.16) < 1e-12,
                "gradient (-0.10, -0.06, 0.16)");

        int samples = 20000;
        for (int trial = 0; trial < 50; trial++) {
            int n = 2 + r.nextInt(4);
            double[] theta = new double[n];
            double[] reward = new double[n];
            for (int a = 0; a < n; a++) {
                theta[a] = 2 * r.nextDouble() - 1;
                reward[a] = r.nextInt(5) - 1;
            }
            double[] u = new double[samples];
            for (int k = 0; k < samples; k++) {
                u[k] = r.nextDouble();
            }
            double[] est = AnswerReinforcement.sampledGradient(theta, reward, u);
            double[] exact = AnswerReinforcement.exactGradient(theta, reward);
            double[] p = AnswerReinforcement.policy(theta);
            for (int a = 0; a < n; a++) {
                double second = 0;
                for (int y = 0; y < n; y++) {
                    double x = reward[y] * ((a == y ? 1 : 0) - p[a]);
                    second += p[y] * x * x;
                }
                double sd = Math.sqrt(Math.max(0, second - exact[a] * exact[a]) / samples);
                check(Math.abs(est[a] - exact[a]) <= 6 * sd + 1e-12, "sampled estimate off by " + (est[a] - exact[a]));
            }
        }

        double[] flat = {10, 10, 10};
        double[] fg = AnswerReinforcement.exactGradient(page, flat);
        for (double one : fg) {
            check(Math.abs(one) < 1e-12, "equal rewards give no exact pull");
        }
        for (int trial = 0; trial < 2000; trial++) {
            double[] u = new double[8];
            for (int k = 0; k < 8; k++) {
                u[k] = r.nextDouble();
            }
            double[] sg = AnswerReinforcement.sampledGradient(page, flat, u);
            check(Math.abs(sg[1]) >= 0.5 - 1e-12, "a batch of equal rewards gave a pull under 0.5");
        }

        Random seed = new Random(1);
        double[][] batches = new double[200][8];
        for (double[] b : batches) {
            for (int k = 0; k < 8; k++) {
                b[k] = seed.nextDouble();
            }
        }
        double third = AnswerReinforcement.policy(AnswerReinforcement.answerReinforcement(page, rewarded, batches, 0.5))[2];
        check(third > 0.985 && third < 0.995, "third answer after 200 batches " + third);
        System.out.println("OK B-answer-reinforcement checks=" + checks);
        if (args.length > 0) {
            System.out.println("third answer after 200 batches: " + third);
        }
    }
}
