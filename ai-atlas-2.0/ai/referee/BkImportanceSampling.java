// V1 · 2026-12-23 16:19 CST
import atlas.ImportanceSampling;
import atlas.SeededRandomness;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.util.Random;
import java.util.function.ToDoubleFunction;

/**
 * Referee for B-importance-sampling. Second models: (a) exact fractions on small finite spaces,
 * where E_p[f], the weighted values f p / q and their variance under q are summed exactly over
 * every outcome, and the draws are rebuilt from the JDK's own java.util.Random with the same seed;
 * (b) the exponential tail worked by hand: P(X > 10) = e^-10 and, drawing from rate 0.1, the
 * weighted value has second moment 10 e^-19 / 1.9. Bounds derived before the first run, u = 2^-53:
 *  1. identity, 300 random spaces of k = 2 to 8 outcomes with chances in 1/64ths and whole f in
 *     [-9, 9]: the estimate equals the exact mean of the same draws' f p / q within
 *     1.01 (n + 2) u (sum of |f p / q|) / n (each value one rounded division, a sum of n terms);
 *  2. unbiased: E_q[f p / q] = E_p[f] exactly over every outcome, and 1500 seeded estimates of 40
 *     draws average within six standard deviations sqrt(Var_q / (40 * 1500)) of E_p[f];
 *  3. the spread of those estimates is Var_q / 40 within six deviations (from the exact fourth
 *     central moment of the weighted value);
 *  4. the best q, proportional to f p for f >= 0, makes every weighted value E_p[f]: each estimate
 *     is within 4 u E_p[f] of it and the error reported is at most 4 sqrt(n) u E_p[f];
 *  5. Breaks when: a q that is 1/1024 on an outcome where f p is large has an exact variance of
 *     the weighted value more than 100 times that of plain sampling; and a q that is 0 where f p
 *     is not converges to the sum over q > 0 only: 1500 estimates average within six deviations of
 *     that biased value and more than six deviations from E_p[f];
 *  6. the exponential draw: on 200000 JDK uniforms, the share of -ln(1 - u) / 0.1 above 10 is within
 *     six deviations of e^-1;
 *  7. the tail through rate 0.1: 200 seeds of 10000 draws, each estimate within six standard
 *     deviations sqrt((10 e^-19 / 1.9 - e^-20) / 10000) of e^-10, and their average within six
 *     deviations over sqrt(200);
 *  8. the worked numbers: e^-10 = 0.0000454, (1 - e^-10)^10000 = 0.635, the weight 0.000204 at 12;
 *     with seed 1 plain draws hold exactly one value above 10 (JDK uniforms) and the class reports
 *     0.0001; through rate 0.1 it reports 0.0000468 with error 0.0000017.
 */
public class BkImportanceSampling {
    static final double U = 0x1p-53;
    static final MathContext MC = new MathContext(40);
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-importance-sampling " + why);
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
        static Frac of(long a, long b) { return new Frac(BigInteger.valueOf(a), BigInteger.valueOf(b)); }
        static final Frac ZERO = of(0, 1);
        Frac add(Frac o) { return new Frac(n.multiply(o.d).add(o.n.multiply(d)), d.multiply(o.d)); }
        Frac sub(Frac o) { return new Frac(n.multiply(o.d).subtract(o.n.multiply(d)), d.multiply(o.d)); }
        Frac mul(Frac o) { return new Frac(n.multiply(o.n), d.multiply(o.d)); }
        Frac div(Frac o) { return new Frac(n.multiply(o.d), d.multiply(o.n)); }
        Frac abs() { return new Frac(n.abs(), d); }
        int cmp(Frac o) { return sub(o).n.signum(); }
        double value() { return new BigDecimal(n).divide(new BigDecimal(d), MC).doubleValue(); }
    }

    /** A finite space: chances p and q in 1/64ths, values f. */
    static final class Space {
        long[] p, q, f;
        int k;
        Frac w(int x) { return Frac.of(f[x] * p[x], q[x]); }           // f p / q (the 64ths cancel)
        Frac meanP() {
            Frac s = Frac.ZERO;
            for (int x = 0; x < k; x++) s = s.add(Frac.of(f[x] * p[x], 64));
            return s;
        }
        /** E_q of (w - mean)^power over outcomes with q > 0. */
        Frac moment(Frac mean, int power) {
            Frac s = Frac.ZERO;
            for (int x = 0; x < k; x++) {
                if (q[x] == 0) continue;
                Frac c = w(x).sub(mean), t = Frac.of(q[x], 64);
                for (int i = 0; i < power; i++) t = t.mul(c);
                s = s.add(t);
            }
            return s;
        }
        Frac meanQ() {
            Frac s = Frac.ZERO;
            for (int x = 0; x < k; x++) if (q[x] > 0) s = s.add(w(x).mul(Frac.of(q[x], 64)));
            return s;
        }
        /** The outcome a uniform u picks under q: walk the running total, exact in 64ths. */
        int pick(double u) {
            long run = 0;
            for (int x = 0; x < k - 1; x++) {
                run += q[x];
                if (u * 64 < run) return x;
            }
            return k - 1;
        }
        double[] estimate(long seed, int n) {
            return ImportanceSampling.importanceSampling(
                    x -> f[(int) x], x -> p[(int) x] / 64.0, x -> q[(int) x] / 64.0,
                    (ToDoubleFunction<SeededRandomness>) r -> pick(r.nextDouble()), seed, n);
        }
    }

    static long[] row(Random r, int k, int min) {
        long[] c = new long[k];
        for (int i = 0; i < k; i++) c[i] = min;
        for (int s = 0; s < 64 - k * min; s++) c[r.nextInt(k)]++;
        return c;
    }

    static double[] meanVar(double[] x) {
        double m = 0;
        for (double v : x) m += v;
        m /= x.length;
        double s = 0;
        for (double v : x) s += (v - m) * (v - m);
        return new double[] {m, s / (x.length - 1)};
    }

    /** Checks 2 and 3 for one space; returns the average of the estimates. */
    static double sampleChecks(Space sp, Random seeds, Frac target, String what, boolean expectTruth) {
        int n = 40, runs = 1500;
        double[] e = new double[runs];
        for (int i = 0; i < runs; i++) e[i] = sp.estimate(seeds.nextLong(), n)[0];
        double[] mv = meanVar(e);
        double var = sp.moment(target, 2).value(), mu4 = sp.moment(target, 4).value();
        double sdMean = Math.sqrt(var / ((double) n * runs));
        need(Math.abs(mv[0] - target.value()) <= 6 * sdMean + 1e-300, what + ": average " + mv[0] + " against " + target.value());
        double vm = var / n, m4 = (mu4 + 3 * (n - 1) * var * var) / Math.pow(n, 3);
        double sdV = Math.sqrt((m4 - vm * vm * (runs - 3.0) / (runs - 1.0)) / runs);
        need(Math.abs(mv[1] - vm) <= 6 * sdV + 1e-300, what + ": spread " + mv[1] + " against " + vm);
        return mv[0];
    }

    public static void main(String[] args) {
        boolean show = args.length > 0;
        Random r = new Random(12345L);
        Random seeds = new Random(54321L);

        // 1: identity on the same draws
        for (int trial = 0; trial < 300; trial++) {
            Space sp = new Space();
            sp.k = 2 + r.nextInt(7);
            sp.p = row(r, sp.k, 0);
            sp.q = row(r, sp.k, 1);
            sp.f = new long[sp.k];
            for (int x = 0; x < sp.k; x++) sp.f[x] = -9 + r.nextInt(19);
            int n = 1 + r.nextInt(500);
            long seed = r.nextLong();
            double got = sp.estimate(seed, n)[0];
            Random model = new Random(seed);
            Frac sum = Frac.ZERO, abs = Frac.ZERO;
            for (int i = 0; i < n; i++) {
                Frac w = sp.w(sp.pick(model.nextDouble()));
                sum = sum.add(w);
                abs = abs.add(w.abs());
            }
            double ex = sum.div(Frac.of(n, 1)).value();
            double bound = 1.01 * (n + 2) * U * abs.value() / n;
            need(Math.abs(got - ex) <= bound, "identity, k = " + sp.k + ", n = " + n + ": " + got + " against " + ex);
        }

        // 2 and 3: unbiased, with the spread Var_q / n, on 6 spaces
        for (int trial = 0; trial < 6; trial++) {
            Space sp = new Space();
            sp.k = 3 + r.nextInt(4);
            sp.p = row(r, sp.k, 1);
            sp.q = row(r, sp.k, 2);
            sp.f = new long[sp.k];
            for (int x = 0; x < sp.k; x++) sp.f[x] = -9 + r.nextInt(19);
            Frac truth = sp.meanP();
            need(sp.meanQ().cmp(truth) == 0, "E_q[f p / q] is not E_p[f] in the exact model");
            sampleChecks(sp, seeds, truth, "space " + trial, true);
        }

        // 4: the best q makes every weighted value the same
        Space best = new Space();
        best.k = 4;
        best.f = new long[] {1, 2, 4, 4};
        best.p = new long[] {32, 16, 8, 8};       // f p = 32 each: total 128, so q = 16 each
        best.q = new long[] {0, 0, 0, 0};
        long tot = 0;
        for (int x = 0; x < 4; x++) tot += best.f[x] * best.p[x];
        for (int x = 0; x < 4; x++) need((best.f[x] * best.p[x] * 64) % tot == 0, "the best q is not in 64ths");
        for (int x = 0; x < 4; x++) best.q[x] = best.f[x] * best.p[x] * 64 / tot;
        double ep = best.meanP().value();
        for (int s = 0; s < 50; s++) {
            int n = 10 + 37 * s;
            double[] g = best.estimate(seeds.nextLong(), n);
            need(Math.abs(g[0] - ep) <= 4 * U * ep, "the best q: estimate " + g[0] + " is not " + ep);
            need(g[1] <= 4 * Math.sqrt(n) * U * ep, "the best q: error " + g[1] + " is not near 0");
        }

        // 5: q near 0 where f p is large: the variance explodes
        Space plain = new Space(), thin = new Space();
        plain.k = thin.k = 2;
        plain.f = thin.f = new long[] {0, 1};
        plain.p = thin.p = new long[] {32, 32};
        plain.q = new long[] {32, 32};
        Frac half = Frac.of(1, 2);
        Frac varPlain = plain.moment(half, 2);
        // a q of 1/1024 is not in 64ths: worked exactly here. Var = (1/2)^2 / (1/1024) - 1/4.
        Frac varThin = Frac.of(1, 4).div(Frac.of(1, 1024)).sub(Frac.of(1, 4));
        need(varThin.cmp(varPlain.mul(Frac.of(100, 1))) > 0, "a thin q does not blow up the variance");
        // q = 0 where f p is not: the estimate converges to the wrong value
        Space blind = new Space();
        blind.k = 3;
        blind.f = new long[] {1, 2, 5};
        blind.p = new long[] {16, 32, 16};
        blind.q = new long[] {32, 32, 0};
        Frac truth = blind.meanP(), biased = blind.meanQ();
        need(biased.cmp(truth) != 0, "the blind q is not biased in the model");
        double avg = sampleChecks(blind, seeds, biased, "a q of 0 where f p is not", false);
        double var = blind.moment(biased, 2).value();
        need(Math.abs(avg - truth.value()) > 6 * Math.sqrt(var / (40.0 * 1500)), "a blind q came out unbiased");

        // 6: the exponential draw
        Random ju = new Random(777L);
        SeededRandomness sr = new SeededRandomness(777L);
        int over = 0, m = 200000;
        for (int i = 0; i < m; i++) {
            double x = ImportanceSampling.exponential(sr, 0.1);
            double model = -Math.log(1 - ju.nextDouble()) / 0.1;
            need(x == model, "the exponential draw is not -ln(1 - u) / rate");
            if (x > 10) over++;
        }
        double pe = Math.exp(-1);
        need(Math.abs((double) over / m - pe) <= 6 * Math.sqrt(pe * (1 - pe) / m), "exponential draws: share above 10 is " + (double) over / m);

        // 7: the tail through rate 0.1
        double t10 = Math.exp(-10);
        double v = 10 * Math.exp(-19) / 1.9 - Math.exp(-20);
        double sd = Math.sqrt(v / 10000);
        double sum = 0;
        for (int s = 0; s < 200; s++) {
            double e = ImportanceSampling.tail(10, 0.1, seeds.nextLong(), 10000)[0];
            need(Math.abs(e - t10) <= 6 * sd, "tail estimate " + e + " is more than six deviations from " + t10);
            sum += e;
        }
        need(Math.abs(sum / 200 - t10) <= 6 * sd / Math.sqrt(200), "the tail estimates average " + sum / 200);

        // 8: the worked numbers
        need(String.format("%.7f", t10).equals("0.0000454"), "e^-10 is not 0.0000454");
        need(String.format("%.3f", Math.pow(1 - t10, 10000)).equals("0.635"), "no hit chance is not 0.635");
        need(String.format("%.6f", Math.exp(-12) / (0.1 * Math.exp(-1.2))).equals("0.000204"), "the weight at 12 is not 0.000204");
        Random one = new Random(1);
        int hits = 0;
        for (int i = 0; i < 10000; i++) if (-Math.log(1 - one.nextDouble()) > 10) hits++;
        need(hits == 1, "seed 1: " + hits + " plain values above 10, not one");
        double[] plainTail = ImportanceSampling.tail(10, 1, 1, 10000);
        need(String.format("%.4f", plainTail[0]).equals("0.0001"), "seed 1 plain: not 0.0001");
        double[] wide = ImportanceSampling.tail(10, 0.1, 1, 10000);
        need(String.format("%.7f", wide[0]).equals("0.0000468"), "seed 1 through rate 0.1: not 0.0000468");
        need(String.format("%.7f", wide[1]).equals("0.0000017"), "seed 1 through rate 0.1: error not 0.0000017");

        System.out.println("OK B-importance-sampling checks=" + checks);
        if (show) {
            System.out.println("tail sd per run " + sd + ", average of 200 " + sum / 200 + " (truth " + t10 + ")");
            System.out.println("seed 1: plain " + plainTail[0] + " (" + hits + " hit), wide " + wide[0] + " +- " + wide[1]);
            System.out.println("blind q: average " + avg + ", biased " + biased.value() + ", truth " + truth.value());
            System.out.println("variance plain " + varPlain.value() + ", thin " + varThin.value());
        }
    }
}
