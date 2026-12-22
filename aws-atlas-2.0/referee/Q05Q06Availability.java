// V1 · 2026-12-21 18:17 CST
/**
 * Referee for Q05 (series multiplies availability) and Q06 (parallel copies multiply unavailability).
 * Exhaustive: every up and down pattern of a small system, each pattern weighted by its probability.
 * It also shows why the word independent carries the claim: a shared cause caps the availability of any number of copies.
 */
public class Q05Q06Availability {
    static final double EPS = 1e-12;
    static long checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL Q05,Q06 " + what);
            System.exit(1);
        }
        checks++;
    }

    public static void main(String[] args) {
        double[][] cases = {
            {0.9}, {0.9, 0.9}, {0.99, 0.9, 0.5}, {0.999, 0.999, 0.999}, {0.5, 0.5, 0.5, 0.5},
            {0.95, 0.9, 0.85, 0.8, 0.75}, {0.99, 0.98, 0.97, 0.96, 0.95, 0.94}
        };
        for (double[] a : cases) {
            int n = a.length;
            double total = 0, allUp = 0, anyUp = 0;
            for (int s = 0; s < (1 << n); s++) {                 // bit i set means part i is up
                double p = 1;
                for (int i = 0; i < n; i++) p *= ((s >> i & 1) == 1) ? a[i] : 1 - a[i];
                total += p;
                if (s == (1 << n) - 1) allUp += p;
                if (s != 0) anyUp += p;
            }
            double product = 1, downProduct = 1, worst = 1, best = 0;
            for (double x : a) { product *= x; downProduct *= 1 - x; worst = Math.min(worst, x); best = Math.max(best, x); }
            check(Math.abs(total - 1) < EPS, "patterns do not add to 1");
            check(Math.abs(allUp - product) < EPS, "series is not the product");
            check(Math.abs(anyUp - (1 - downProduct)) < EPS, "parallel is not one minus the product of downtimes");
            check(allUp <= worst + EPS, "series beat its worst part");
            check(anyUp >= best - EPS, "parallel lost to its best part");
        }
        // two copies that share one cause (a power line, a deploy) which takes both down with probability c
        for (double c : new double[] {0.001, 0.01, 0.05}) {
            for (double x : new double[] {0.9, 0.99, 0.999}) {
                double independent = 1 - (1 - x) * (1 - x);
                double correlated = (1 - c) * independent;
                check(correlated < independent, "a shared cause did not hurt");
                check(correlated <= 1 - c + EPS, "correlated copies beat the shared cause");
            }
        }
        System.out.println("OK Q05,Q06 checks=" + checks);
    }
}
