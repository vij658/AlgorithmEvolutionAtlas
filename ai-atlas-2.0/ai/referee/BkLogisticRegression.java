// V1 · 2026-12-23 15:47 CST
import atlas.LogisticRegression;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Referee for B-logistic-regression. Second models, written here from the formulas and not
 * through the class's needs: the plain sigmoid 1 / (1 + e^-z) and the softplus
 * max(t, 0) + ln(1 + e^-|t|) for the loss; slopes measured by nudging; and the best knobs found by
 * damped Newton steps on the same average loss.
 * Every bound was derived before the first run (u = 2^-53; exp, log and log1p within 1 ulp):
 *  1. the chance, whole-number knobs and features so the score is exact: within
 *     2u (|ln p| + 8) p + 6u p + 2^-1000 of the plain sigmoid (the softmax bound for two classes
 *     plus the plain form's exp, addition and division);
 *  2. the loss of one example: ln(1 + e^-z) for yes and ln(1 + e^z) for no, within
 *     u (22 + 3 |LSE| + 3 |L|) (the cross-entropy bound for two classes plus the softplus' own
 *     exp, log1p and addition);
 *  3. the slope of the average loss is the average of (p - y)(x, 1): against a central difference
 *     with h = 1e-5, within h^2 / 60 times the largest |feature|^3 (the loss's third derivative
 *     along one knob is at most 0.0962 |x|^3) plus the loss's rounding over h; the class's first
 *     step from zero with eta 1 is minus that average at zero, within 8 (m + 4) u (|x| + 1);
 *  4. the fit walks downhill: with eta = 1 / L, L = (1/4) the average of |x, 1|^2 (an upper bound
 *     on the loss's curvature), the average loss never rises from one step to the next, and after
 *     T steps it is within |k*|^2 / (2 eta T) of the Newton minimum (the rate of gradient descent
 *     on a convex function with that curvature), plus a rounding slack that grows with T;
 *     every distinct input carries both answers and the inputs span every direction, so the
 *     minimum is finite and is one point;
 *  5. a line cannot split XOR: on its four corners the best loss is ln 2 and the fit stays there;
 *  6. a perfect split never settles: on such data the weight keeps growing and the loss keeps
 *     falling as the steps double;
 *  7. the worked numbers: w = 2, b = -1, x = 1 give 0.7311, a loss of 0.3133 for yes, and a slope
 *     of -0.2689 on w.
 */
public class BkLogisticRegression {
    static final double U = 0x1p-53, FLOOR = 0x1p-1000;
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-logistic-regression " + why);
            System.exit(1);
        }
    }

    static double sig(double z) {
        return 1 / (1 + Math.exp(-z));
    }

    static double softplus(double t) {
        return Math.max(t, 0) + Math.log1p(Math.exp(-Math.abs(t)));
    }

    static double score(double[] k, double[] x) {
        double z = k[x.length];
        for (int j = 0; j < x.length; j++) z += k[j] * x[j];
        return z;
    }

    /** The average loss, by softplus. */
    static double avgLoss(double[] k, double[][] xs, boolean[] ys) {
        double s = 0;
        for (int i = 0; i < xs.length; i++) {
            double z = score(k, xs[i]);
            s += softplus(ys[i] ? -z : z);
        }
        return s / xs.length;
    }

    /** Damped Newton steps from zero: the knobs of the lowest average loss. */
    static double[] newton(double[][] xs, boolean[] ys) {
        int d = xs[0].length + 1, m = xs.length;
        double[] k = new double[d];
        for (int it = 0; it < 200; it++) {
            double[] g = new double[d];
            double[][] h = new double[d][d + 1];
            for (int i = 0; i < m; i++) {
                double[] z = new double[d];
                System.arraycopy(xs[i], 0, z, 0, d - 1);
                z[d - 1] = 1;
                double p = sig(score(k, xs[i])), e = p - (ys[i] ? 1 : 0);
                for (int a = 0; a < d; a++) {
                    g[a] += e * z[a] / m;
                    for (int b = 0; b < d; b++) h[a][b] += p * (1 - p) * z[a] * z[b] / m;
                }
            }
            for (int a = 0; a < d; a++) h[a][d] = g[a];
            for (int c = 0; c < d; c++) {                       // Gaussian elimination
                int piv = c;
                for (int a = c + 1; a < d; a++) if (Math.abs(h[a][c]) > Math.abs(h[piv][c])) piv = a;
                double[] tmp = h[c]; h[c] = h[piv]; h[piv] = tmp;
                for (int a = 0; a < d; a++) if (a != c) {
                    double f = h[a][c] / h[c][c];
                    for (int b = c; b <= d; b++) h[a][b] -= f * h[c][b];
                }
            }
            double[] step = new double[d];
            for (int a = 0; a < d; a++) step[a] = h[a][d] / h[a][a];
            double f0 = avgLoss(k, xs, ys), t = 1;
            double[] next = k;
            for (int half = 0; half < 60; half++, t /= 2) {
                next = k.clone();
                for (int a = 0; a < d; a++) next[a] -= t * step[a];
                if (avgLoss(next, xs, ys) <= f0) break;
            }
            k = next;
        }
        return k;
    }

    /** The determinant of the sum of (x, 1)(x, 1)^T over the points, in whole numbers (one or two features). */
    static long det(double[][] pts) {
        int d = pts[0].length + 1;
        long[][] a = new long[d][d];
        for (double[] x : pts) {
            long[] z = new long[d];
            for (int j = 0; j < d - 1; j++) z[j] = (long) x[j];
            z[d - 1] = 1;
            for (int i = 0; i < d; i++) for (int j = 0; j < d; j++) a[i][j] += z[i] * z[j];
        }
        if (d == 2) return a[0][0] * a[1][1] - a[0][1] * a[1][0];
        return a[0][0] * (a[1][1] * a[2][2] - a[1][2] * a[2][1]) - a[0][1] * (a[1][0] * a[2][2] - a[1][2] * a[2][0])
                + a[0][2] * (a[1][0] * a[2][1] - a[1][1] * a[2][0]);
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);

        // 1 and 2. the chance and the loss
        for (int i = 0; i < 20000; i++) {
            int n = 1 + r.nextInt(4);
            double[] w = new double[n], x = new double[n];
            double b = r.nextInt(41) - 20;
            for (int j = 0; j < n; j++) {
                w[j] = r.nextInt(41) - 20;
                x[j] = r.nextInt(41) - 20;
            }
            double z = b;
            for (int j = 0; j < n; j++) z += w[j] * x[j];
            double p = LogisticRegression.probability(w, b, x), want = sig(z);
            double lp = want > 0 ? -Math.log(want) : 1500;
            need(Math.abs(p - want) <= 2 * U * (lp + 8) * want + 6 * U * want + FLOOR, "the chance at score " + z + " is not the sigmoid");
            for (boolean yes : new boolean[] {true, false}) {
                double l = LogisticRegression.loss(w, b, x, yes), sp = softplus(yes ? -z : z);
                double lse = Math.max(z, 0) + Math.log1p(Math.exp(-Math.abs(z)));
                need(Math.abs(l - sp) <= U * (22 + 3 * Math.abs(lse) + 3 * Math.abs(sp)), "the loss at score " + z + " is not the softplus");
            }
        }

        // 3 to 4. data where every input carries both answers
        double worstGap = 0;
        for (int set = 0; set < 60; set++) {
            int n = 1 + r.nextInt(2);
            List<double[]> xl = new ArrayList<>();
            List<Boolean> yl = new ArrayList<>();
            int distinct = 3 + r.nextInt(6);
            double[] trueW = new double[n];
            for (int j = 0; j < n; j++) trueW[j] = r.nextGaussian();
            double[][] pts;
            do {                                   // inputs whose (x, 1) span every direction, so the minimum is one point
                pts = new double[distinct][n];
                for (int c = 0; c < distinct; c++) for (int j = 0; j < n; j++) pts[c][j] = r.nextInt(7) - 3;
            } while (det(pts) == 0);
            for (int c = 0; c < distinct; c++) {
                double[] x = pts[c];
                int many = 2 + r.nextInt(6);
                for (int t = 0; t < many; t++) {
                    xl.add(x);
                    yl.add(t == 0 ? Boolean.TRUE : t == 1 ? Boolean.FALSE : r.nextDouble() < sig(score(java.util.Arrays.copyOf(trueW, n + 1), x)));
                }
            }
            double[][] xs = xl.toArray(new double[0][]);
            boolean[] ys = new boolean[xs.length];
            for (int i = 0; i < ys.length; i++) ys[i] = yl.get(i);
            int m = xs.length;

            // 3. the slope, at random knobs
            double h = 1e-5, xmax = 1;
            for (double[] x : xs) for (double v : x) xmax = Math.max(xmax, Math.abs(v));
            for (int t = 0; t < 20; t++) {
                double[] k = new double[n + 1];
                for (int j = 0; j <= n; j++) k[j] = r.nextGaussian();
                double[] g = new double[n + 1];
                for (int i = 0; i < m; i++) {
                    double e = sig(score(k, xs[i])) - (ys[i] ? 1 : 0);
                    for (int j = 0; j < n; j++) g[j] += e * xs[i][j] / m;
                    g[n] += e / m;
                }
                for (int j = 0; j <= n; j++) {
                    double[] up = k.clone(), dn = k.clone();
                    up[j] += h;
                    dn[j] -= h;
                    double fd = (avgLoss(up, xs, ys) - avgLoss(dn, xs, ys)) / (up[j] - dn[j]);
                    double lossTol = U * (m + 8) * (avgLoss(k, xs, ys) + 2 * xmax * 4);
                    double b = h * h / 60 * Math.pow(xmax, 3) + 2 * lossTol / (2 * h) + 4 * U * (Math.abs(k[j]) + 1) / h;
                    need(Math.abs(fd - g[j]) <= b, "the slope formula does not match nudging");
                }
            }
            // the class's first step from zero, with eta 1, is minus the average of (p - y)(x, 1) at zero
            double[] first = LogisticRegression.logisticRegression(xs, ys, 1.0, 1), g0 = new double[n + 1];
            for (int i = 0; i < m; i++) {
                double e = 0.5 - (ys[i] ? 1 : 0);
                for (int j = 0; j < n; j++) g0[j] += e * xs[i][j] / m;
                g0[n] += e / m;
            }
            for (int j = 0; j <= n; j++)
                need(Math.abs(first[j] + g0[j]) <= 8 * (m + 4) * U * (xmax + 1), "the class's step is not the average of (p - y)(x, 1)");

            // 4. the fit walks downhill, at the proved rate
            double tr = 0;
            for (double[] x : xs) {
                tr += 1;
                for (double v : x) tr += v * v;
            }
            double lCurv = tr / m / 4, eta = 1 / lCurv;
            double prev = avgLoss(new double[n + 1], xs, ys);
            for (int steps = 1; steps <= 40; steps++) {
                double now = avgLoss(LogisticRegression.logisticRegression(xs, ys, eta, steps), xs, ys);
                need(now <= prev + 16 * U * (prev + 1), "the loss rose at step " + steps);
                prev = now;
            }
            double[] best = newton(xs, ys);
            double fStar = avgLoss(best, xs, ys), r2 = 0;
            for (double v : best) r2 += v * v;
            int big = 3000;
            double fT = avgLoss(LogisticRegression.logisticRegression(xs, ys, eta, big), xs, ys);
            double slack = 4.0 * big * eta * (m + n + 8) * U * (xmax + 1) * (Math.sqrt(r2) + 1) + 16 * U * (fStar + 1);
            double rate = r2 / (2 * eta * big);
            need(fT >= fStar - 16 * U * (fStar + 1), "the fit beats the Newton minimum: " + fT + " < " + fStar + " knobs " + java.util.Arrays.toString(best));
            need(fT - fStar <= rate + slack, "after " + big + " steps the fit is " + (fT - fStar) + " above the minimum, more than " + (rate + slack));
            worstGap = Math.max(worstGap, (fT - fStar) / (rate + slack));
        }

        // 5. XOR
        double[][] xor = {{0, 0}, {0, 1}, {1, 0}, {1, 1}};
        boolean[] xy = {false, true, true, false};
        double[] kx = LogisticRegression.logisticRegression(xor, xy, 1.0, 2000);
        double lx = avgLoss(kx, xor, xy);
        need(lx >= Math.log(2) - 16 * U && lx - Math.log(2) <= 1e-6, "XOR's best loss should be ln 2, got " + lx);

        // 6. a perfect split
        double[][] sep = {{-2}, {-1}, {1}, {2}};
        boolean[] sy = {false, false, true, true};
        double lastW = 0, lastL = Double.POSITIVE_INFINITY;
        for (int steps = 100; steps <= 6400; steps *= 2) {
            double[] k = LogisticRegression.logisticRegression(sep, sy, 1.0, steps);
            double l = avgLoss(k, sep, sy);
            need(k[0] > lastW && l < lastL, "on split data the weight should keep growing and the loss keep falling");
            lastW = k[0];
            lastL = l;
        }

        // 7. the worked numbers
        double[] w = {2}, x = {1};
        double p = LogisticRegression.probability(w, -1, x), l = LogisticRegression.loss(w, -1, x, true);
        need(Math.round(p * 1e4) == 7311 && Math.round(l * 1e4) == 3133, "should be 0.7311 and 0.3133");
        need(Math.abs(l + Math.log(p)) <= 16 * U, "the loss should be minus ln of the chance");
        double slope = (p - 1) * 1, hw = 1e-5;
        double fdw = (LogisticRegression.loss(new double[] {2 + hw}, -1, x, true) - LogisticRegression.loss(new double[] {2 - hw}, -1, x, true))
                / ((2 + hw) - (2 - hw));
        need(Math.abs(fdw - slope) <= hw * hw / 60 + 64 * U / hw && Math.round(slope * 1e4) == -2689, "the slope on w should be -0.2689");

        System.out.println("OK B-logistic-regression checks=" + checks);
        if (args.length > 0) System.out.println("worst fit gap as a share of its bound: " + worstGap + "; XOR " + lx + "; split w " + lastW);
    }
}
