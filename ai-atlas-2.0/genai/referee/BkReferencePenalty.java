// V1 · 2026-12-23 16:08 CST
import atlas.ReferencePenalty;
import java.util.Random;

// Model: KL written as sum p ln p - sum p ln q, and a search of the whole simplex of three answers on a
// grid of step 0.01, against which the closed-form best must win.
// 1. kl equals the second form within 1e-12, is 0 against itself, is never negative, and is infinite
//    when p has weight where q has none.
// 2. The mean under p of referencePenalty equals objective within 1e-12 (the penalty folds into the
//    reward).
// 3. best beats 20000 seeded distributions and every grid point (within 1e-12), its penalised reward
//    is the same for every answer (within 1e-9), and at beta = 1 the grid's best point is within 0.02 of
//    it in every chance.
// 4. The page: p0 = (0.7, 0.2, 0.1), rewards (0, 0, 2): the third chance is 0.12 at beta = 10, 0.451
//    at beta = 1 and 0.9996 at beta = 0.2, to the places printed.
// 5. Gradient ascent in the class (1000 steps at rate 0.5) ends within 1e-9 of the closed form at
//    beta = 1; beta = 1e6 stays within 1e-5 of p0.
public class BkReferencePenalty {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-reference-penalty " + what);
            System.exit(1);
        }
        checks++;
    }

    static double[] simplex(Random r, int n) {
        double[] p = new double[n];
        double sum = 0;
        for (int a = 0; a < n; a++) {
            p[a] = -Math.log(1 - r.nextDouble());
            sum += p[a];
        }
        for (int a = 0; a < n; a++) {
            p[a] /= sum;
        }
        return p;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int trial = 0; trial < 5000; trial++) {
            int n = 2 + r.nextInt(5);
            double[] p = simplex(r, n);
            double[] q = simplex(r, n);
            double a = 0;
            double b = 0;
            for (int k = 0; k < n; k++) {
                a += p[k] * Math.log(p[k]);
                b += p[k] * Math.log(q[k]);
            }
            double kl = ReferencePenalty.kl(p, q);
            check(Math.abs(kl - (a - b)) < 1e-12, "kl against the second form");
            check(kl >= -1e-15, "kl below zero");
            check(Math.abs(ReferencePenalty.kl(p, p)) < 1e-15, "kl of a distribution with itself");
            double[] reward = new double[n];
            for (int k = 0; k < n; k++) {
                reward[k] = 4 * r.nextDouble() - 2;
            }
            double beta = 0.1 + 3 * r.nextDouble();
            double[] adjusted = ReferencePenalty.referencePenalty(reward, p, q, beta);
            double mean = 0;
            for (int k = 0; k < n; k++) {
                mean += p[k] * adjusted[k];
            }
            check(Math.abs(mean - ReferencePenalty.objective(p, q, reward, beta)) < 1e-12, "penalty folds into the reward");
        }
        check(ReferencePenalty.kl(new double[] {0.5, 0.5}, new double[] {1, 0}) == Double.POSITIVE_INFINITY,
                "weight where the start has none");

        for (int trial = 0; trial < 20; trial++) {
            int n = 2 + r.nextInt(4);
            double[] start = simplex(r, n);
            double[] reward = new double[n];
            for (int k = 0; k < n; k++) {
                reward[k] = 4 * r.nextDouble() - 2;
            }
            double beta = 0.2 + 2 * r.nextDouble();
            double[] best = ReferencePenalty.best(start, reward, beta);
            double top = ReferencePenalty.objective(best, start, reward, beta);
            for (int k = 0; k < 1000; k++) {
                check(ReferencePenalty.objective(simplex(r, n), start, reward, beta) <= top + 1e-12, "a distribution beat best");
            }
            double[] level = ReferencePenalty.referencePenalty(reward, best, start, beta);
            for (int k = 1; k < n; k++) {
                check(Math.abs(level[k] - level[0]) < 1e-9, "penalised reward not level at the best");
            }
        }

        double[] p0 = {0.7, 0.2, 0.1};
        double[] reward = {0, 0, 2};
        double[] best1 = ReferencePenalty.best(p0, reward, 1);
        double top = ReferencePenalty.objective(best1, p0, reward, 1);
        double gridTop = Double.NEGATIVE_INFINITY;
        double[] gridBest = null;
        for (int i = 1; i < 100; i++) {
            for (int j = 1; i + j < 100; j++) {
                double[] p = {i / 100.0, j / 100.0, (100 - i - j) / 100.0};
                double v = ReferencePenalty.objective(p, p0, reward, 1);
                check(v <= top + 1e-12, "a grid point beat best");
                if (v > gridTop) {
                    gridTop = v;
                    gridBest = p;
                }
            }
        }
        for (int k = 0; k < 3; k++) {
            check(Math.abs(gridBest[k] - best1[k]) <= 0.02, "grid best far from the closed form");
        }
        double at10 = ReferencePenalty.best(p0, reward, 10)[2];
        double at02 = ReferencePenalty.best(p0, reward, 0.2)[2];
        check(Math.round(at10 * 100) == 12, "0.12 at beta 10");
        check(Math.round(best1[2] * 1000) == 451, "0.451 at beta 1");
        check(Math.round(at02 * 10000) == 9996, "0.9996 at beta 0.2");

        double[] trained = ReferencePenalty.train(p0, reward, 1, 1000, 0.5);
        for (int k = 0; k < 3; k++) {
            check(Math.abs(trained[k] - best1[k]) < 1e-9, "training did not reach the closed form");
        }
        double[] stiff = ReferencePenalty.best(p0, reward, 1e6);
        for (int k = 0; k < 3; k++) {
            check(Math.abs(stiff[k] - p0[k]) < 1e-5, "large beta left the start");
        }
        System.out.println("OK B-reference-penalty checks=" + checks);
        if (args.length > 0) {
            System.out.println("third chance: beta 10 " + at10 + ", beta 1 " + best1[2] + ", beta 0.2 " + at02
                    + "; grid best third " + gridBest[2]);
        }
    }
}
