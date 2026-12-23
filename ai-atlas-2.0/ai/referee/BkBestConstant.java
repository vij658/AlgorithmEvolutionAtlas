// V1 · 2026-12-23 15:16 CST
import atlas.BestConstant;
import java.util.Random;

/**
 * Referee for B-best-constant. The second model is exact rational arithmetic in long: with S the
 * sum and Q the sum of squares of m whole-number targets, m^2 (Var(y) + (c - mu)^2) is
 * m Q - S^2 + (m c - S)^2. Every bound was derived before the first run.
 *  1. bestConstant is the mean: exact for m a power of two, else within (m + 2) 2^-53 max|y|;
 *  2. for m in {1, 2, 4, 8, 16} and dyadic c = k/4, errorOfConstant(c) equals
 *     Var(y) + (c - mu)^2 exactly (every term is dyadic and small, so nothing rounds);
 *  3. so the mean is best: no c on a grid of quarters scores below it, and every other c scores more;
 *  4. breaks for absolute error: on 1, 1, 1, 9 the mean 3 costs 3 and the median 1 costs 2, and over
 *     a grid of quarters from 0 to 10 the smallest absolute error sits at 1, not at the mean;
 *  5. the worked numbers: 2, 3, 5, 6 have mean 4, answering 4 scores 2.5, answering 5 scores 3.5;
 *  6. no examples are refused.
 * Left out: the count of additions, which cannot be seen from outside the class.
 */
public class BkBestConstant {
    static final double U = 0x1p-53;
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-best-constant " + why);
            System.exit(1);
        }
    }

    static double absError(double c, double[] y) {
        double s = 0;
        for (double v : y) s += Math.abs(c - v);
        return s / y.length;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);

        // 1. the mean
        for (int trial = 0; trial < 5000; trial++) {
            int m = 1 + r.nextInt(50);
            double[] y = new double[m];
            long s = 0, top = 0;
            for (int i = 0; i < m; i++) {
                long v = r.nextInt(2001) - 1000;
                y[i] = v;
                s += v;
                top = Math.max(top, Math.abs(v));
            }
            double mu = BestConstant.bestConstant(y), exact = (double) s / m;
            need(Math.abs(mu - exact) <= (m + 2) * U * top, "the best constant is not the mean");
            if (Integer.bitCount(m) == 1) need(mu == exact, "the mean is not exact for m a power of two");
        }

        // 2 and 3. the identity, and the mean is best
        for (int m : new int[] {1, 2, 4, 8, 16}) {
            for (int trial = 0; trial < 200; trial++) {
                double[] y = new double[m];
                long s = 0, q = 0;
                for (int i = 0; i < m; i++) {
                    long v = r.nextInt(41) - 20;
                    y[i] = v;
                    s += v;
                    q += v * v;
                }
                double mu = BestConstant.bestConstant(y), atMu = BestConstant.errorOfConstant(mu, y);
                need(atMu == (double) (m * q - s * s) / ((long) m * m), "the error at the mean is not Var(y)");
                for (int k = -100; k <= 100; k++) {
                    double c = k / 4.0;
                    // m^2 * 16 * (Var + (c - mu)^2) = 16 (m Q - S^2) + (m k - 4 S)^2
                    long scaled = 16 * (m * q - s * s) + (m * k - 4 * s) * (m * k - 4 * s);
                    double want = (double) scaled / (16L * m * m);
                    double got = BestConstant.errorOfConstant(c, y);
                    need(got == want, "L(c) is not Var(y) + (c - mu)^2");
                    need(got >= atMu && (got > atMu || c == mu), "a constant beat the mean");
                }
            }
        }

        // 4. absolute error wants the median
        double[] skew = {1, 1, 1, 9};
        need(BestConstant.bestConstant(skew) == 3, "the mean of 1, 1, 1, 9 is 3");
        need(absError(3, skew) == 3 && absError(1, skew) == 2, "absolute errors 3 at the mean, 2 at the median");
        double bestC = Double.NaN, best = Double.POSITIVE_INFINITY;
        for (int k = 0; k <= 40; k++) {
            double c = k / 4.0, e = absError(c, skew);
            if (e < best) {
                best = e;
                bestC = c;
            }
        }
        need(bestC == 1 && best == 2, "the smallest absolute error is not at the median");

        // 5. the worked numbers
        double[] y4 = {2, 3, 5, 6};
        need(BestConstant.bestConstant(y4) == 4, "2, 3, 5, 6 have mean 4");
        need(BestConstant.errorOfConstant(4, y4) == 2.5, "answering 4 scores 2.5");
        need(BestConstant.errorOfConstant(5, y4) == 3.5 && 3.5 == 2.5 + 1, "answering 5 scores 3.5");

        // 6. refusal
        boolean refused = false;
        try {
            BestConstant.bestConstant(new double[0]);
        } catch (IllegalArgumentException e) {
            refused = true;
        }
        need(refused, "no examples were accepted");

        System.out.println("OK B-best-constant checks=" + checks);
    }
}
