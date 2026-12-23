// V1 · 2026-12-23 15:45 CST
import atlas.ComputeBudget;
import java.util.Random;

// Model: golden-section search over ln N of the loss with D = C/(kappa N), with no use of the closed form.
// 1. The same N and D.  2. N grows like C^(beta/(alpha+beta)).  3. Page numbers.
// kappa: only its factor `passes`; the counts inside belong to B-forward-operation-count.
// Left out: that real fitted terms add this way.
public class BkComputeBudget {
    static int checks = 0;
    static final double EPS = Math.ulp(1.0);

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-compute-budget " + what);
            System.exit(1);
        }
        checks++;
    }

    static double search(double budget, double kappa, double a, double alpha, double b, double beta) {
        double lo = 0, hi = Math.log(budget / kappa), golden = (Math.sqrt(5) - 1) / 2;
        for (int i = 0; i < 200; i++) {
            double x = hi - golden * (hi - lo), y = lo + golden * (hi - lo);
            double fx = a * Math.exp(-alpha * x) + b * Math.pow(budget / kappa * Math.exp(-x), -beta);
            double fy = a * Math.exp(-alpha * y) + b * Math.pow(budget / kappa * Math.exp(-y), -beta);
            if (fx < fy) {
                hi = y;
            } else {
                lo = x;
            }
        }
        return Math.exp((lo + hi) / 2);
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int t = 0; t < 2000; t++) {
            double budget = Math.pow(10, 12 + 8 * r.nextDouble()), kappa = 2 + 10 * r.nextDouble();
            double a = 1 + 100 * r.nextDouble(), b = 1 + 100 * r.nextDouble();
            double alpha = 0.2 + 0.6 * r.nextDouble(), beta = 0.2 + 0.6 * r.nextDouble();
            double[] got = ComputeBudget.computeBudget(budget, kappa, a, alpha, b, beta);
            double n = search(budget, kappa, a, alpha, b, beta);
            // the curvature in ln N is at least 0.04 of the value, so rounding hides N only within about 1e-6
            check(Math.abs(got[0] / n - 1) <= 2e-6, "N against the search");
            check(Math.abs(kappa * got[0] * got[1] / budget - 1) <= 1e-12, "the budget is spent");
            double more = ComputeBudget.computeBudget(16 * budget, kappa, a, alpha, b, beta)[0];
            check(Math.abs(more / got[0] / Math.pow(16, beta / (alpha + beta)) - 1) <= 1e-9, "growth with the budget");
        }
        double[] best = ComputeBudget.computeBudget(6e18, 6, 100, 0.5, 100, 0.5);
        check(Math.abs(best[0] / 1e9 - 1) <= 1e-9 && Math.abs(best[1] / 1e9 - 1) <= 1e-9, "page N and D");
        check(Math.abs(search(6e18, 6, 100, 0.5, 100, 0.5) / 1e9 - 1) <= 2e-6, "page N by search");
        check(Math.abs(ComputeBudget.excess(1e9, 1e9, 100, 0.5, 100, 0.5) - 0.00632) <= 5e-6, "page 0.00632");
        check(Math.abs(ComputeBudget.excess(1e10, 1e8, 100, 0.5, 100, 0.5) - 0.011) <= 1e-12, "page 0.011");
        double[] four = ComputeBudget.computeBudget(24e18, 6, 100, 0.5, 100, 0.5);
        check(Math.abs(four[0] / best[0] - 2) <= 1e-9 && Math.abs(four[1] / best[1] - 2) <= 1e-9, "page: both double");
        double one = ComputeBudget.kappa(1024, 32000, 512, 8, 2048, 1);
        check(one > 0 && Math.abs(ComputeBudget.kappa(1024, 32000, 512, 8, 2048, 3) / one - 3) <= 1e-12, "passes");
        if (args.length > 0) {
            System.out.println("N " + best[0] + " D " + best[1] + " kappa forward " + one);
        }
        System.out.println("OK B-compute-budget checks=" + checks);
    }
}
