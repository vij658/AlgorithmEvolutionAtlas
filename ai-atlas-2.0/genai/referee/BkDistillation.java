// V1 · 2026-12-23 15:45 CST
import atlas.Distillation;
import java.util.Arrays;
import java.util.Random;

// Model: probabilities as 1 over a sum of exponentials of differences, the loss written from
// them, and its slope by central differences (h = 1e-4; the third derivative is at most 2 for
// t >= 0.5 and the loss under 100, so the error is far under 1e-6).
// 1. Seeded scores and temperatures: the same loss and gradient.
// 2. Loss is 0 when scores differ by one constant, positive otherwise.
// 3. Without the factor t*t the slope falls about 100 times from t = 100 to 1000 (first-order
//    error under 3 in 100); with it, steady.
// 4. The page numbers: two teacher rows; a student trained at t = 2 reaches them; first
//    gradient entry -0.282, -0.309, -0.308, to the places printed.
// Left out: a wrong teacher and unlike vocabularies are not arithmetic.
public class BkDistillation {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-distillation " + what);
            System.exit(1);
        }
        checks++;
    }

    static double chance(double[] s, int i, double t) {
        double sum = 0;
        for (double other : s) {
            sum += Math.exp((other - s[i]) / t);
        }
        return 1 / sum;
    }

    static double loss(double[] teacher, double[] student, double t) {
        double kl = 0;
        for (int i = 0; i < teacher.length; i++) {
            double p = chance(teacher, i, t);
            kl += p * Math.log(p / chance(student, i, t));
        }
        return t * t * kl;
    }

    static double first(double[] teacher, double t) {
        double[] g = new double[teacher.length];
        Distillation.distillation(teacher, new double[teacher.length], t, g);
        return g[0];
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int trial = 0; trial < 2000; trial++) {
            int n = 2 + r.nextInt(5);
            double t = 0.5 + 5 * r.nextDouble();
            double[] teacher = new double[n];
            double[] student = new double[n];
            double[] shifted = new double[n];
            for (int i = 0; i < n; i++) {
                teacher[i] = 6 * r.nextDouble() - 3;
                student[i] = 6 * r.nextDouble() - 3;
                shifted[i] = teacher[i] + 1.5;
            }
            double[] g = new double[n];
            double got = Distillation.distillation(teacher, student, t, g);
            check(Math.abs(got - loss(teacher, student, t)) < 1e-9, "loss " + got);
            check(got > 0, "unlike distributions give a positive loss");
            for (int i = 0; i < n; i++) {
                double keep = student[i];
                student[i] = keep + 1e-4;
                double up = loss(teacher, student, t);
                student[i] = keep - 1e-4;
                double down = loss(teacher, student, t);
                student[i] = keep;
                check(Math.abs(g[i] - (up - down) / 2e-4) < 1e-6, "gradient " + g[i]);
                check(Math.abs(Distillation.soften(teacher, t)[i] - chance(teacher, i, t)) < 1e-12, "soften");
            }
            check(Math.abs(Distillation.distillation(teacher, shifted, t, g)) < 1e-9, "same distribution");
        }
        double[] teacher = {Math.log(8), Math.log(4), 0};
        double[][] want = {{0.615, 0.308, 0.077}, {0.485, 0.343, 0.172}};
        for (int t = 1; t <= 2; t++) {
            for (int i = 0; i < 3; i++) {
                check(Math.abs(Distillation.soften(teacher, t)[i] - want[t - 1][i]) < 5e-4, "page row " + t);
            }
        }
        double[] student = Distillation.train(teacher, new double[3], 2, 500, 0.05);
        for (int i = 0; i < 3; i++) {
            check(Math.abs(chance(student, i, 1) - want[0][i]) < 5e-4, "student " + chance(student, i, 1));
        }
        check(Math.abs(first(teacher, 1) + 0.282) < 5e-4, "slope at 1");
        check(Math.abs(first(teacher, 10) + 0.309) < 5e-4, "slope at 10");
        check(Math.abs(first(teacher, 100) + 0.308) < 5e-4, "slope at 100");
        double bare = (first(teacher, 100) / 1e4) / (first(teacher, 1000) / 1e6);
        check(bare > 97 && bare < 103, "without t*t the slope fades " + bare);
        check(Math.abs(first(teacher, 100) / first(teacher, 1000) - 1) < 0.03, "with t*t it is steady");
        System.out.println("OK B-distillation checks=" + checks);
        if (args.length > 0) {
            System.out.println(Arrays.toString(student) + " " + first(teacher, 1) + " " + first(teacher, 100));
        }
    }
}
