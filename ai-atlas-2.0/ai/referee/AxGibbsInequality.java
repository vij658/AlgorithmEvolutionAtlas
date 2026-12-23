// V1 · 2026-12-23 14:20 CST
import atlas.GibbsInequality;

/*
 * Model: every pair (p, q) of distributions on m = 2..4 outcomes whose chances are multiples of 1/6, zeros allowed
 * (7 + 28 + 84 = 119 distributions, 7^2 + 28^2 + 84^2 = 7889 ordered pairs), and on m = 2, 3 with multiples of 1/10.
 * Checked, for every pair:
 * 1. The class's gap is never below −TOL, and it is infinite exactly when some q(x) = 0 under a p(x) > 0.
 * 2. Zero only when equal: when p = q (equal counts, compared as whole numbers) the gap is within TOL of 0; when
 *    p differs from q the gap is at least 2·TV² − TOL, where TV = ½·Σ|p − q| >= 1/D (Pinsker's inequality, derived
 *    beforehand: with counts differing in at least two places TV is at least 1/D, so the gap is at least 2/D²).
 * 3. A second model: Σ p·(ln p − ln q), summed from the last term, agrees with the class within TOL.
 * 4. The class's inBits equals the gap divided by ln 2.
 * Tolerance: at most 4 terms, each at most ln(D) ≈ 2.3 in size, a few roundings each: TOL = 64 ulp(8).
 * 5. Broken variant: with q replaced by 2q (no longer a distribution: it totals 2) the same sum goes negative
 *    (for p = q it is −ln 2), so the rule needs q to be a distribution and the check can fail.
 */
public class AxGibbsInequality {
    static int checks = 0;
    static final double TOL = 64 * Math.ulp(8.0);
    static boolean brokenCaught = false;

    static void need(boolean ok, String what) {
        checks++;
        if (!ok) {
            System.out.println("FAIL A-gibbs-inequality " + what);
            System.exit(1);
        }
    }

    static void all(int left, int m, int[] cur, int at, java.util.List<int[]> out) {
        if (at == m - 1) { cur[at] = left; out.add(cur.clone()); return; }
        for (int v = 0; v <= left; v++) { cur[at] = v; all(left - v, m, cur, at + 1, out); }
    }

    public static void main(String[] args) {
        int[][] grids = {{6, 2}, {6, 3}, {6, 4}, {10, 2}, {10, 3}};
        double smallestPositive = Double.MAX_VALUE;
        for (int[] g : grids) {
            int D = g[0], m = g[1];
            java.util.List<int[]> ds = new java.util.ArrayList<>();
            all(D, m, new int[m], 0, ds);
            for (int[] a : ds)
                for (int[] b : ds) {
                    double[] p = new double[m], q = new double[m], q2 = new double[m];
                    boolean infinite = false, equal = true;
                    long l1 = 0;
                    for (int k = 0; k < m; k++) {
                        p[k] = (double) a[k] / D;
                        q[k] = (double) b[k] / D;
                        q2[k] = 2 * q[k];
                        if (a[k] > 0 && b[k] == 0) infinite = true;
                        if (a[k] != b[k]) equal = false;
                        l1 += Math.abs(a[k] - b[k]);
                    }
                    double kl = GibbsInequality.gibbsInequality(p, q);
                    need(infinite == Double.isInfinite(kl), "infinite exactly when q is 0 under p");
                    if (infinite) continue;
                    need(kl >= -TOL, "negative gap " + kl);
                    double second = 0;
                    for (int k = m - 1; k >= 0; k--) if (a[k] > 0) second += p[k] * (Math.log(p[k]) - Math.log(q[k]));
                    need(Math.abs(kl - second) <= TOL, "second model");
                    need(Math.abs(GibbsInequality.inBits(p, q) - kl / Math.log(2)) <= TOL, "inBits");
                    if (equal) need(Math.abs(kl) <= TOL, "p = q but the gap is " + kl);
                    else {
                        double tv = l1 / (2.0 * D);
                        need(tv >= 1.0 / D, "two different grid distributions are closer than 1/D");
                        need(kl >= 2 * tv * tv - TOL, "Pinsker fails: gap " + kl + " TV " + tv);
                        smallestPositive = Math.min(smallestPositive, kl);
                    }
                    if (GibbsInequality.gibbsInequality(p, q2) < -TOL) brokenCaught = true;
                }
        }
        need(brokenCaught, "the sum with an unnormalised q never went negative");
        System.out.println("OK A-gibbs-inequality checks=" + checks);
        if (args.length > 0) {
            double[] p = {0.5, 0.5}, q = {0.9, 0.1};
            System.out.println("smallest positive gap on the grids " + smallestPositive);
            System.out.println("p = (1/2, 1/2), q = (9/10, 1/10): " + GibbsInequality.gibbsInequality(p, q) + " nats, "
                    + GibbsInequality.inBits(p, q) + " bits; the other way round " + GibbsInequality.gibbsInequality(q, p) + " nats");
            System.out.println("p = q, q doubled: " + GibbsInequality.gibbsInequality(p, new double[] {1, 1}));
        }
    }
}
