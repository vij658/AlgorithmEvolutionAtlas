// V1 · 2026-12-23 15:33 CST
import atlas.ContrastiveTraining;
import java.util.Random;

// Model: the loss from its definition with no shift by the largest score; central differences.
// 1. Loss equals the model within 64 eps (1 + 1/tau + ln B).
// 2. Gradient against central differences, h = 1e-5: a third cumulant of values within 1/tau is at
//    most 8/tau^3, so tolerance h^2 8 / (6 tau^3) + 64 eps (1 + 1/tau + ln B) / h.
// 3. All scores equal gives ln B. 4. Gradient without the -p(i) term fails check 2.
// 5. Small tau: hardest wrong over next is exp(gap / tau). 6. Page: 2.127, then 2.096 after 0.01.
public class BkContrastiveTraining {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-contrastive-training " + what);
            System.exit(1);
        }
        checks++;
    }

    static double loss(double[][] q, double[][] p, double tau) {
        double total = 0;
        for (int i = 0; i < q.length; i++) {
            double sum = 0, own = 0;
            for (int j = 0; j < p.length; j++) {
                double s = 0;
                for (int c = 0; c < q[i].length; c++) {
                    s += q[i][c] * p[j][c];
                }
                sum += Math.exp(s / tau);
                own = i == j ? Math.exp(s / tau) : own;
            }
            total -= Math.log(own / sum);
        }
        return total / q.length;
    }

    static double[][] units(Random r, int n, int d) {
        double[][] a = new double[n][d];
        for (double[] row : a) {
            double len = 0;
            for (int c = 0; c < d; c++) {
                row[c] = r.nextGaussian();
                len += row[c] * row[c];
            }
            for (int c = 0; c < d; c++) {
                row[c] /= Math.sqrt(len);
            }
        }
        return a;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        int caught = 0, trials = 300;
        double h = 1e-5;
        for (int t = 0; t < trials; t++) {
            int b = 2 + r.nextInt(4), d = 2 + r.nextInt(4);
            double tau = 0.1 + r.nextDouble();
            double[][] q = units(r, b, d), p = units(r, b, d);
            double round = 64 * Math.ulp(1.0) * (1 + 1 / tau + Math.log(b));
            double tol = h * h * 8 / (6 * tau * tau * tau) + round / h;
            check(Math.abs(ContrastiveTraining.contrastiveTraining(q, p, tau) - loss(q, p, tau)) <= round, "loss");
            double[][] g = ContrastiveTraining.queryGradient(q, p, tau);
            boolean broken = false;
            for (int i = 0; i < b; i++) {
                for (int c = 0; c < d; c++) {
                    double keep = q[i][c];
                    q[i][c] = keep + h;
                    double up = loss(q, p, tau);
                    q[i][c] = keep - h;
                    double down = loss(q, p, tau);
                    q[i][c] = keep;
                    double numeric = (up - down) / (2 * h);
                    check(Math.abs(g[i][c] - numeric) <= tol, "gradient");
                    broken |= Math.abs(g[i][c] + p[i][c] / (b * tau) - numeric) > tol;
                }
            }
            caught += broken ? 1 : 0;
            double[][] same = new double[b][];
            for (int j = 0; j < b; j++) {
                same[j] = p[0];
            }
            check(Math.abs(ContrastiveTraining.contrastiveTraining(q, same, tau) - Math.log(b)) <= round, "ln B");
        }
        check(caught == trials, "the gradient without the pull term must fail");
        double[][] one = {{1, 0}, {1, 0}, {1, 0}};
        double[][] others = {{0, 1}, {0.9, 0.1}, {0.5, 0.5}};
        double[] w = ContrastiveTraining.shares(one, others, 0.01)[0];
        check(Math.abs(Math.log(w[1] / w[2]) - (0.9 - 0.5) / 0.01) <= 1e-9, "hardest dominates");
        check(w[1] / (w[0] + w[1] + w[2]) > 0.999999, "nearly all the share");
        double[][] q = {{1, 0}, {0, 1}}, p = {{0.6, 0.8}, {0.8, 0.6}};
        double before = ContrastiveTraining.contrastiveTraining(q, p, 0.1);
        double[][] g = ContrastiveTraining.queryGradient(q, p, 0.1);
        for (int i = 0; i < 2; i++) {
            for (int c = 0; c < 2; c++) {
                q[i][c] -= 0.01 * g[i][c];
            }
        }
        double after = loss(q, p, 0.1);
        check(Math.abs(before - 2.127) <= 5e-4, "page loss");
        check(Math.abs(after - 2.096) <= 5e-4, "page loss after a step");
        System.out.println("OK B-contrastive-training checks=" + checks);
        if (args.length > 0) {
            System.out.println(before + " " + after);
        }
    }
}
