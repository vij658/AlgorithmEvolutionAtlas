// V1 · 2026-12-23 14:37 CST
// Model: points made from a known a and k; the fit must return them. Bounds derived before the run, with
// e = ulp(1): y is within 2e, ln y (at most 9.01) within 12e, ln x (at most ln 32) within 4e; with
// ln x2 - ln x1 at least ln 4 and |k| at most 2, k is within 40e and a within 47e relative. Allowed: 64e.
// 1. 20000 random power laws: k and a are recovered. 2. Exact case (2,12), (8,192) gives a=3, k=2.
// 3. Broken variant y = a*x^k + c (c > 0): at x3 = x2*x2/x1 the line through two points is y2*y2/y1, and
//    y1*y3 - y2^2 = a*c*x1^k*(r^k - 1)^2 > 0. In the ranges drawn the shortfall is over 0.5 percent.
// 4. Bad input (same x, or a value not positive) is refused.
import atlas.PowerLawLine;
import java.util.Random;

public class AxPowerLawLine {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL A-power-law-line " + what);
            System.exit(1);
        }
        checks++;
    }

    static double in(Random r, double lo, double hi) {
        return lo + (hi - lo) * r.nextDouble();
    }

    public static void main(String[] args) {
        double tol = 64 * Math.ulp(1.0);
        Random r = new Random(12345L);
        for (int t = 0; t < 20000; t++) {
            double a = in(r, 0.5, 8), k = in(r, -2, 2), x1 = in(r, 1, 2), x2 = x1 * in(r, 4, 16);
            double[] f = PowerLawLine.powerLawLine(x1, a * Math.pow(x1, k), x2, a * Math.pow(x2, k));
            check(Math.abs(f[1] - k) <= tol, "k not recovered");
            check(Math.abs(f[0] - a) <= tol * a, "a not recovered");
        }
        double[] e = PowerLawLine.powerLawLine(2, 12, 8, 192);
        check(Math.abs(e[1] - 2) <= tol && Math.abs(e[0] - 3) <= tol * 3, "exact case");
        for (int t = 0; t < 2000; t++) {
            double a = in(r, 1, 8), c = in(r, 1, 8), k = in(r, 0.5, 2), x1 = in(r, 1, 2), q = in(r, 4, 16);
            double x2 = x1 * q, x3 = x2 * q;
            double[] f = PowerLawLine.powerLawLine(x1, a * Math.pow(x1, k) + c, x2, a * Math.pow(x2, k) + c);
            double truth = a * Math.pow(x3, k) + c;
            check(truth - f[0] * Math.pow(x3, f[1]) > 0.005 * truth, "shifted curve was not caught");
        }
        double[] s = PowerLawLine.powerLawLine(1, 2, 2, 3);
        double at4 = s[0] * Math.pow(4, s[1]);
        check(Math.abs(at4 - 4.5) <= 1e-12, "y = x + 1 should be predicted as 4.5 at x = 4, truth 5");
        double[][] bad = {{2, 1, 2, 3}, {0, 1, 2, 3}, {1, -1, 2, 3}};
        for (double[] b : bad) {
            boolean refused = false;
            try {
                PowerLawLine.powerLawLine(b[0], b[1], b[2], b[3]);
            } catch (IllegalArgumentException x) {
                refused = true;
            }
            check(refused, "bad input accepted");
        }
        System.out.println("OK A-power-law-line checks=" + checks);
        if (args.length > 0) {
            System.out.println("exact a=" + e[0] + " k=" + e[1] + "; shifted: a=" + s[0] + " k=" + s[1] + " at4=" + at4);
        }
    }
}
