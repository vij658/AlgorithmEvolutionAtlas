// V1 · 2026-12-23 16:06 CST
import atlas.Curvature;
import atlas.Momentum;
import java.math.BigDecimal;
import java.util.Random;

/**
 * Referee for B-momentum. The second models: the heavy-ball form w' = w - eta g + mu (w - w_prev)
 * in exact decimals on dyadic inputs; the 2 by 2 map of one direction, whose growth factors are
 * the roots of r^2 - (1 + mu - eta c) r + mu = 0, solved here; the plain step's |1 - eta c| over
 * every curvature. Every bound was derived before the first run.
 *  1. momentum(): v' = mu v + g and w' = w - eta v' match the heavy-ball form exactly over 8 steps
 *     of small whole slopes with eta = 1/8 and mu in {0, 1/4, 1/2, 3/4} (every value dyadic, at
 *     most 45 bits);
 *  2. a steady slope: v settles at g / (1 - mu) within (8 / (1 - mu)) u relative; mu = 0.9 gives
 *     10.000000000000002 (within 1e-12, the drill's tolerance); average() of a steady slope from 0 is
 *     (1 - beta^t) g exactly for beta in {1/2, 3/4};
 *  3. the best plain step: eta = 2 / (m + M) shrinks every curvature in [m, M] by at most
 *     (k - 1) / (k + 1), equal to it at both ends (within 8 u); no other eta does better;
 *  4. the best momentum: with bestSettings both ends have a double root of size sqrt(mu) and every
 *     curvature between shrinks by sqrt(mu) (within 1e-6, the error of a double root's square
 *     root); sqrt(mu) equals bestRates (within 8 u); for 20000 random (eta, mu) the worst
 *     curvature shrinks by at least that rate (within 1e-9); the numbers 0.980, 0.818, 691, 69;
 *  5. stepsToReach on (x^2 + 100 y^2) / 2 from (1, 1) to 1e-6: the plain step takes
 *     ceil(ln(1e-6 / sqrt 2) / ln(99 / 101)) = 709 steps (plus or minus 1), momentum fewer than a
 *     quarter of that;
 *  6. the Breaks-when: the larger root exceeds 1 exactly when eta c > 2 (1 + mu) (tested 1 percent
 *     on each side), and 5000 steps of momentum() on that parabola grow the knob past 1 above the
 *     line and shrink it below 1 under it.
 */
public class BkMomentum {
    static final double U = 0x1p-53;
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-momentum " + why);
            System.exit(1);
        }
    }

    /** The larger size of the two growth factors of one direction. */
    static double radius(double x, double mu) {
        double b = 1 + mu - x, disc = b * b - 4 * mu;
        if (disc < 0) return Math.sqrt(mu);
        double s = Math.sqrt(disc);
        return Math.max(Math.abs((b + s) / 2), Math.abs((b - s) / 2));
    }

    static double worst(double m, double mM, double eta, double mu) {
        return Math.max(radius(eta * m, mu), radius(eta * mM, mu));
    }

    public static void main(String[] args) {
        boolean show = args.length > 0;
        Random r = new Random(12345L);

        // 1. the two forms, exactly
        double[] mus = {0, 0.25, 0.5, 0.75};
        for (int trial = 0; trial < 4000; trial++) {
            double mu = mus[trial % 4], eta = 0.125;
            double[] w = {r.nextInt(9) - 4}, v = {0};
            BigDecimal bw = new BigDecimal(w[0]), prev = bw, bEta = new BigDecimal(eta), bMu = new BigDecimal(mu);
            for (int t = 0; t < 8; t++) {
                double g = r.nextInt(17) - 8;
                double[][] wv = Momentum.momentum(w, v, new double[] {g}, eta, mu);
                BigDecimal next = bw.subtract(bEta.multiply(new BigDecimal(g))).add(bMu.multiply(bw.subtract(prev)));
                need(new BigDecimal(wv[0][0]).compareTo(next) == 0, "the step is not w - eta g + mu (w - w_prev)");
                need(wv[1][0] == mu * v[0] + g, "the velocity is not mu v + g");
                prev = bw;
                bw = next;
                w = wv[0];
                v = wv[1];
            }
        }

        // 2. a steady slope
        for (double mu : new double[] {0, 0.3, 0.5, 0.9, 0.99}) {
            int t = (int) Math.ceil(Math.log(1e-17) / Math.log(Math.max(mu, 1e-3)));
            double[] w = {0}, v = {0};
            for (int s = 0; s < t; s++) {
                double[][] wv = Momentum.momentum(w, v, new double[] {3}, 0.01, mu);
                w = wv[0];
                v = wv[1];
            }
            double want = 3 / (1 - mu);
            need(Math.abs(v[0] - want) <= 8 / (1 - mu) * U * want, "a steady slope's velocity is not g / (1 - mu)");
        }
        double[] w9 = {0}, v9 = {0};
        for (int s = 0; s < 400; s++) {
            double[][] wv = Momentum.momentum(w9, v9, new double[] {1}, 0.01, 0.9);
            w9 = wv[0];
            v9 = wv[1];
        }
        need(Math.abs(v9[0] - 10.000000000000002) <= 1e-12, "mu = 0.9 does not give a step 10 times longer");
        for (double beta : new double[] {0.5, 0.75}) {
            double[] avg = {0};
            double keep = 1;
            for (int t = 1; t <= 20; t++) {
                avg = Momentum.average(avg, new double[] {8}, beta);
                keep *= beta;
                need(avg[0] == (1 - keep) * 8, "the running average of a steady slope is not (1 - beta^t) g");
            }
        }

        // 3. the best plain step
        for (int trial = 0; trial < 2000; trial++) {
            double m = Math.pow(10, -2 + 2 * r.nextDouble()), mM = m * (1 + 999 * r.nextDouble());
            double k = mM / m, rate = Momentum.bestRates(m, mM)[0], eta = 2 / (m + mM);
            need(Math.abs(rate - (k - 1) / (k + 1)) <= 8 * U, "the plain rate is not (k - 1) / (k + 1)");
            need(Math.abs(Momentum.plainShrink(m, eta) - rate) <= 8 * U
                    && Math.abs(Momentum.plainShrink(mM, eta) - rate) <= 8 * U, "the best plain step does not hit the rate at both ends");
            for (int i = 0; i <= 50; i++) {
                double c = m + (mM - m) * i / 50;
                need(Momentum.plainShrink(c, eta) <= rate + 8 * U, "a curvature inside shrinks slower than the rate");
                need(Momentum.plainShrink(c, eta) == Math.abs(1 - eta * c), "plainShrink is not |1 - eta c|");
            }
            double other = eta * (0.5 + r.nextDouble());
            need(Math.max(Curvature.shrink(m, other), Curvature.shrink(mM, other)) >= rate - 8 * U, "another plain step beat the best one");
        }

        // 4. the best momentum
        for (int trial = 0; trial < 2000; trial++) {
            double m = Math.pow(10, -2 + 2 * r.nextDouble()), mM = m * (1 + 999 * r.nextDouble());
            double[] st = Momentum.bestSettings(m, mM);
            double eta = st[0], mu = st[1];
            double rate = Momentum.bestRates(m, mM)[1];
            need(Math.abs(Math.sqrt(mu) - rate) <= 8 * U, "sqrt(mu) of the best settings is not the momentum rate");
            for (int i = 0; i <= 50; i++) {
                double c = m + (mM - m) * i / 50;
                need(Math.abs(radius(eta * c, mu) - rate) <= 1e-6, "a curvature does not shrink by sqrt(mu)");
            }
            for (int j = 0; j < 10; j++) {
                double e2 = eta * Math.exp(r.nextGaussian()), m2 = Math.min(0.999, Math.max(0, mu + 0.3 * r.nextGaussian()));
                need(worst(m, mM, e2, m2) >= rate - 1e-9, "other momentum settings beat the best ones");
            }
        }
        double[] rates = Momentum.bestRates(1, 100);
        need(Math.abs(rates[0] - 0.9801980198019802) <= 1e-12, "the plain rate for k = 100 is not 0.980");
        need(Math.abs(rates[1] - 0.8181818181818182) <= 1e-12, "the momentum rate for k = 100 is not 0.818");
        double plainSteps = Math.log(1e-6) / Math.log(rates[0]), ballSteps = Math.log(1e-6) / Math.log(rates[1]);
        need(Math.abs(plainSteps - 690.7525014332282) <= 1e-9 && Math.abs(ballSteps - 68.84667702051216) <= 1e-9,
                "the step counts by the rate are not 691 and 69");

        // 5. stepsToReach
        java.util.function.ToDoubleFunction<double[]> f = p -> (p[0] * p[0] + 100 * p[1] * p[1]) / 2;
        double[] st = Momentum.bestSettings(1, 100);
        int plain = Momentum.stepsToReach(f, new double[] {1, 1}, new double[] {0, 0}, 2.0 / 101, 0, 1e-6, 100000, 1e-4);
        int ball = Momentum.stepsToReach(f, new double[] {1, 1}, new double[] {0, 0}, st[0], st[1], 1e-6, 100000, 1e-4);
        int want = (int) Math.ceil(Math.log(1e-6 / Math.sqrt(2)) / Math.log(99.0 / 101));
        need(Math.abs(plain - want) <= 1, "the plain step does not take " + want + " steps");
        need(ball > 0 && ball * 4 < plain, "momentum is not more than four times faster");

        // 6. the Breaks-when
        int grew = 0, shrank = 0;
        for (int trial = 0; trial < 4000; trial++) {
            double mu = trial % 5 == 0 ? 0 : 0.999 * r.nextDouble();
            boolean above = trial % 2 == 0;
            double x = 2 * (1 + mu) * (above ? 1.01 : 0.99);
            need((radius(x, mu) > 1) == above, "growth does not start at eta c = 2 (1 + mu)");
            double c = 1, eta = x;
            double[] w = {1}, v = {0};
            for (int s = 0; s < 5000; s++) {
                double[][] wv = Momentum.momentum(w, v, new double[] {c * w[0]}, eta, mu);
                w = wv[0];
                v = wv[1];
                if (Math.abs(w[0]) > 1e10) break;
            }
            if (above) {
                need(Math.abs(w[0]) > 1, "above the line the knob did not grow");
                grew++;
            } else {
                need(Math.abs(w[0]) < 1, "below the line the knob did not shrink");
                shrank++;
            }
        }

        System.out.println("OK B-momentum checks=" + checks);
        if (show) {
            System.out.println("rates k = 100: plain " + rates[0] + ", momentum " + rates[1] + "; steps by rate "
                    + plainSteps + ", " + ballSteps);
            System.out.println("stepsToReach 1e-6: plain " + plain + " (expected " + want + "), momentum " + ball);
            System.out.println("mu 0.9 velocity under slope 1: " + v9[0]);
            System.out.println("breaks-when runs: grew " + grew + ", shrank " + shrank);
        }
    }
}
