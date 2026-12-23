// V1 · 2026-12-23 16:27 CST
import atlas.StateFiltering;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.util.Random;

/**
 * Referee for B-state-filtering. Second models: (a) exact fractions in the precision form of the
 * update, 1/v = 1/v- + 1/r and m = v (m-/v- + z/r), which the page derives by completing the square
 * (inputs in sixteenths, so the doubles are exact); (b) Bayes rule done on a grid: the prior bell
 * times the measurement's bell, summed by the trapezoid rule with Math.exp, for the posterior mean,
 * variance and the chance of z; (c) seeded simulation of the drifting value and its measurements
 * (Box-Muller on the JDK's java.util.Random). Bounds derived before the first run, u = 2^-53:
 *  1. one correct, 3000 random cases: k within 2u k, the variance within (2u k / (1 - k) + 3u) v,
 *     the mean within 4u |k (z - m)| + u |m'| of the exact precision form; predict adds q with one
 *     rounding;
 *  2. the new variance is below both v- and r (exactly in the model, within 4u in the class);
 *  3. runs of 1 to 20 steps: the mean, the variance and -ln p(zs) within error bounds carried step
 *     by step: an earlier error shrinks by 1 - k in the mean and (1 - k)^2 in the variance, a
 *     variance error moves the mean by |z - m| r / (v + r)^2 times itself, and each step adds the
 *     rounding of check 1; each -ln p term adds its own rounding (6u + 4u |ln| + 5u z^2 / 2) and
 *     the carried errors through its slopes;
 *  4. on a grid of step sigma / 10 over 12 posterior deviations: the grid's posterior mean and
 *     variance and its chance of z agree with the class within 1e-12 relative (the rounding of
 *     at most 2000 terms, 2000 * 4u; the trapezoid aliasing below e^-1900; the mass beyond 12
 *     deviations below 1e-30);
 *  5. calibrated: 20000 seeded runs of 30 steps (q = 0.04, r = 0.25): (x - m)^2 / v averages 1
 *     within six deviations sqrt(2 / 20000), and (x - m) / sqrt v averages 0 within
 *     6 sqrt(1 / 20000); a broken filter that takes r four times too small fails the first;
 *  6. the settled variance: P = (q + sqrt(q^2 + 4qr)) / 2 solves P^2 - qP - qr = 0 within 8u P^2,
 *     and 200 predict and correct steps from v0 = 1 reach it within |P1 - P| c^199 + 4u P / (1 - c),
 *     c = (r / (P + r))^2, the largest slope of the update above P;
 *  7. the worked numbers: gain 0.8, mean 11.6, variance 0.8, settled 0.0552.
 * Left out: the Breaks-when of non-Gaussian noise and of nonlinear motion.
 */
public class BkStateFiltering {
    static final double U = 0x1p-53;
    static final MathContext MC = new MathContext(40);
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-state-filtering " + why);
            System.exit(1);
        }
    }

    static final class Frac {
        final BigInteger n, d;
        Frac(BigInteger n, BigInteger d) {
            if (d.signum() < 0) { n = n.negate(); d = d.negate(); }
            BigInteger g = n.gcd(d);
            if (g.signum() == 0) g = BigInteger.ONE;
            this.n = n.divide(g);
            this.d = d.divide(g);
        }
        static Frac of(double x) { return of(new BigDecimal(x)); }
        static Frac of(BigDecimal x) {
            BigInteger un = x.unscaledValue();
            return x.scale() >= 0 ? new Frac(un, BigInteger.TEN.pow(x.scale())) : new Frac(un.multiply(BigInteger.TEN.pow(-x.scale())), BigInteger.ONE);
        }
        static final Frac ONE = new Frac(BigInteger.ONE, BigInteger.ONE);
        Frac add(Frac o) { return new Frac(n.multiply(o.d).add(o.n.multiply(d)), d.multiply(o.d)); }
        Frac sub(Frac o) { return new Frac(n.multiply(o.d).subtract(o.n.multiply(d)), d.multiply(o.d)); }
        Frac mul(Frac o) { return new Frac(n.multiply(o.n), d.multiply(o.d)); }
        Frac div(Frac o) { return new Frac(n.multiply(o.d), d.multiply(o.n)); }
        Frac inv() { return new Frac(d, n); }
        int cmp(Frac o) { return sub(o).n.signum(); }
        double value() { return new BigDecimal(n).divide(new BigDecimal(d), MC).doubleValue(); }
    }

    /** The precision form: {mean, variance} after measuring z with variance r. */
    static Frac[] precision(Frac m, Frac v, Frac z, Frac r) {
        Frac vNew = v.inv().add(r.inv()).inv();
        Frac mNew = vNew.mul(m.div(v).add(z.div(r)));
        return new Frac[] {mNew, vNew};
    }

    static double sixteenths(Random r, int lo, int hi) {
        return (lo + r.nextInt(hi - lo + 1)) / 16.0;
    }

    static double gauss(Random g) {
        double a = g.nextDouble(), b = g.nextDouble();
        return Math.sqrt(-2 * Math.log(1 - a)) * Math.cos(2 * Math.PI * b);
    }

    /** The calibration statistics of a filter: mean of (x - m)^2 / v and of (x - m) / sqrt v. */
    static double[] calibrate(long seed, int runs, int steps, double q, double r, double rUsed) {
        Random g = new Random(seed);
        double s2 = 0, s1 = 0;
        for (int i = 0; i < runs; i++) {
            double x = 3 * gauss(g);                    // start: mean 0, variance 9
            double[] b = {0, 9};
            for (int t = 0; t < steps; t++) {
                if (t > 0) {
                    x += Math.sqrt(q) * gauss(g);
                    b = StateFiltering.predict(b, q);
                }
                double z = x + Math.sqrt(r) * gauss(g);
                b = StateFiltering.correct(b, z, rUsed);
            }
            double e = x - b[0];
            s2 += e * e / b[1] / runs;
            s1 += e / Math.sqrt(b[1]) / runs;
        }
        return new double[] {s2, s1};
    }

    public static void main(String[] args) {
        boolean show = args.length > 0;
        Random r = new Random(12345L);

        // 1 and 2: one correct against the precision form
        for (int trial = 0; trial < 3000; trial++) {
            double m = sixteenths(r, -1600, 1600), v = sixteenths(r, 1, 1600), z = sixteenths(r, -1600, 1600), rr = sixteenths(r, 1, 1600);
            double[] got = StateFiltering.correct(new double[] {m, v}, z, rr);
            Frac[] ex = precision(Frac.of(m), Frac.of(v), Frac.of(z), Frac.of(rr));
            double k = v / (v + rr);
            double kE = Frac.of(v).div(Frac.of(v).add(Frac.of(rr))).value();
            need(Math.abs(k - kE) <= 2 * U * kE, "the gain");
            double ve = ex[1].value(), me = ex[0].value();
            need(Math.abs(got[1] - ve) <= (2 * U * kE / (1 - kE) + 3 * U) * ve, "variance after correct: " + got[1] + " against " + ve);
            need(Math.abs(got[0] - me) <= 4 * U * Math.abs(kE * (z - m)) + U * Math.abs(me) + 2 * U * Math.abs(m), "mean after correct: " + got[0] + " against " + me);
            need(ex[1].cmp(Frac.of(v)) < 0 && ex[1].cmp(Frac.of(rr)) < 0, "the model's new variance is not below both");
            need(got[1] <= Math.min(v, rr) * (1 + 4 * U), "the class's new variance is not below both");
            double qq = sixteenths(r, 0, 160);
            double[] pr = StateFiltering.predict(new double[] {m, v}, qq);
            need(pr[0] == m && Math.abs(pr[1] - (v + qq)) <= U * (v + qq), "predict");
        }

        // 3: runs, with errors carried step by step
        for (int trial = 0; trial < 300; trial++) {
            int steps = 1 + r.nextInt(20);
            double q = sixteenths(r, 0, 32), rr = sixteenths(r, 1, 64);
            double[] zs = new double[steps];
            for (int t = 0; t < steps; t++) zs[t] = sixteenths(r, -400, 400);
            double m0 = sixteenths(r, -160, 160), v0 = sixteenths(r, 1, 160);
            double[] got = StateFiltering.stateFiltering(new double[] {m0, v0}, zs, q, rr);
            Frac m = Frac.of(m0), v = Frac.of(v0), qf = Frac.of(q), rf = Frac.of(rr);
            double bm = 0, bv = 0, nll = 0, bn = 0;
            for (int t = 0; t < steps; t++) {
                if (t > 0) {
                    v = v.add(qf);
                    bv += U * v.value();
                }
                double mm = m.value(), vv = v.value(), s = vv + rr, z = zs[t];
                double zz = (z - mm) / Math.sqrt(s), lnNorm = Math.abs(Math.log(Math.sqrt(s) * Math.sqrt(2 * Math.PI)));
                nll += zz * zz / 2 + 0.5 * Math.log(2 * Math.PI * s);
                bn += 1.01 * (5 * U * zz * zz / 2 + 4 * U * lnNorm + 6 * U) + 2 * U * (zz * zz / 2 + lnNorm)
                        + Math.abs(z - mm) / s * bm + (zz * zz / 2 + 0.5) / s * (bv + U * s);
                Frac[] nx = precision(m, v, Frac.of(z), rf);
                double k = vv / s;
                double carryM = (1 - k) * bm + Math.abs(z - mm) * rr / (s * s) * bv;
                double carryV = (1 - k) * (1 - k) * bv;
                m = nx[0];
                v = nx[1];
                bm = carryM + 4 * U * Math.abs(k * (z - mm)) + U * Math.abs(m.value()) + 2 * U * Math.abs(mm);
                bv = carryV + (2 * U * k / (1 - k) + 3 * U) * v.value();
            }
            String what = steps + " steps, q = " + q + ", r = " + rr;
            need(Math.abs(got[0] - m.value()) <= bm, what + ": mean " + got[0] + " against " + m.value());
            need(Math.abs(got[1] - v.value()) <= bv, what + ": variance " + got[1] + " against " + v.value());
            need(Math.abs(got[2] - nll) <= bn + steps * 4 * U * Math.abs(nll), what + ": -ln p " + got[2] + " against " + nll);
        }

        // 4: Bayes on a grid
        for (int trial = 0; trial < 30; trial++) {
            double m = -5 + 10 * r.nextDouble(), v = 0.1 + 4 * r.nextDouble(), z = m + (-3 + 6 * r.nextDouble()) * Math.sqrt(v), rr = 0.1 + 4 * r.nextDouble();
            double[] got = StateFiltering.correct(new double[] {m, v}, z, rr);
            double sd = Math.sqrt(got[1]), h = sd / 10;
            int n = 120;
            double w = 0, wx = 0, wxx = 0;
            for (int i = -n; i <= n; i++) {
                double x = got[0] + i * h;
                double f = Math.exp(-(x - m) * (x - m) / (2 * v) - (x - z) * (x - z) / (2 * rr));
                w += f;
                wx += f * x;
                wxx += f * (x - got[0]) * (x - got[0]);
            }
            double gm = wx / w, gv = wxx / w;
            // chance of z: the integral of the two bells, normalised
            double pz = w * h / (2 * Math.PI * Math.sqrt(v * rr));
            double nll = StateFiltering.stateFiltering(new double[] {m, v}, new double[] {z}, 0, rr)[2];
            need(Math.abs(gm - got[0]) <= 1e-12 * (Math.abs(got[0]) + sd), "grid mean " + gm + " against " + got[0]);
            need(Math.abs(gv - got[1]) <= 1e-12 * got[1], "grid variance " + gv + " against " + got[1]);
            need(Math.abs(-Math.log(pz) - nll) <= 1e-12 * (1 + Math.abs(nll)), "grid -ln p(z) " + -Math.log(pz) + " against " + nll);
        }

        // 5: calibration by simulation
        double[] cal = calibrate(777L, 20000, 30, 0.04, 0.25, 0.25);
        need(Math.abs(cal[0] - 1) <= 6 * Math.sqrt(2.0 / 20000), "(x - m)^2 / v averages " + cal[0]);
        need(Math.abs(cal[1]) <= 6 * Math.sqrt(1.0 / 20000), "(x - m) / sqrt v averages " + cal[1]);
        double[] bad = calibrate(778L, 20000, 30, 0.04, 0.25, 0.25 / 4);
        need(Math.abs(bad[0] - 1) > 6 * Math.sqrt(2.0 / 20000), "an overconfident filter passed the calibration check");

        // 6: the settled variance
        double q = 0.01, rr = 0.25;
        double p = (q + Math.sqrt(q * q + 4 * q * rr)) / 2;
        need(Math.abs(p * p - q * p - q * rr) <= 8 * U * p * p, "P does not solve P^2 - qP - qr = 0");
        double[] b = {0, 1};
        double p1 = 0;
        for (int t = 0; t < 200; t++) {
            if (t > 0) b = StateFiltering.predict(b, q);
            if (t == 1) p1 = b[1];
            b = StateFiltering.correct(b, 0, rr);
        }
        double[] last = StateFiltering.predict(b, q);
        double c = Math.pow(rr / (p + rr), 2);
        need(Math.abs(last[1] - p) <= Math.abs(p1 - p) * Math.pow(c, 199) + 4 * U * p / (1 - c), "200 steps give " + last[1] + ", not " + p);

        // 7: the worked numbers
        double[] w1 = StateFiltering.correct(new double[] {10, 4}, 12, 1);
        need(Math.abs(w1[0] - 11.6) <= 4 * U * 12 && Math.abs(w1[1] - 0.8) <= 4 * U, "mean 10, variance 4, measured 12 with 1: not 11.6 and 0.8");
        Frac[] w1e = precision(Frac.of(10.0), Frac.of(4.0), Frac.of(12.0), Frac.of(1.0));
        need(w1e[0].cmp(Frac.of(new BigDecimal("11.6"))) == 0 && w1e[1].cmp(Frac.of(new BigDecimal("0.8"))) == 0, "the precision form does not give 11.6 and 0.8");
        need(Math.abs((w1[0] - 10) / (12 - 10) - 0.8) <= 8 * U && Math.abs(1 - w1[1] / 4 - 0.8) <= 8 * U, "the class's gain is not 0.8");
        need(String.format("%.4f", p).equals("0.0552"), "the settled variance is not 0.0552");
        need(String.format("%.4f", last[1]).equals("0.0552"), "200 steps do not reach 0.0552");

        System.out.println("OK B-state-filtering checks=" + checks);
        if (show) {
            System.out.println("calibration " + cal[0] + ", " + cal[1] + "; overconfident " + bad[0]);
            System.out.println("settled " + p + ", after 200 steps " + last[1]);
        }
    }
}
