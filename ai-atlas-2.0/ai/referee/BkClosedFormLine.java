// V1 · 2026-12-23 15:19 CST
import atlas.BestConstant;
import atlas.ClosedFormLine;
import atlas.Gradient;
import atlas.MeanSquaredError;
import java.util.Random;
import java.util.function.ToDoubleFunction;

/**
 * Referee for B-closed-form-line. The second model is exact rational arithmetic: with S sums over
 * whole-number points, w = (m Sxy - Sx Sy) / (m Sxx - Sx^2) and b = (Sy - w Sx) / m.
 * Every bound was derived before the first run, from the data's largest size M:
 *  1. each deviation x_i - mean is within (m + 3) u M of the true one, so the two sums are within
 *     E = 8 m (m + 3) u M^2, w within (E + |w| E) / (D - E) + 5u |w| (D the exact divisor), and
 *     b within the error of the means plus |x mean| times that of w, plus 2u (|y mean| + |w x mean|);
 *  2. it is the bottom: the measured slopes of the score at (w, b) (A-gradient, h = 2^-4, no formula
 *     error on a parabola) are within 64 m u M^3 of 0, plus 4 M (M dw + db) for the errors dw, db
 *     that item 1 allows in w and b; and moving to (w + dw, b + db) raises the score
 *     by mean((dw x + db)^2) within 1e-9 relative, never lowers it beyond rounding;
 *  3. the line passes through the point of the two averages;
 *  4. breaks: when every x is the same the class refuses;
 *  5. the worked numbers: w = 1.4, b = 0.5, error 0.05 against 2.5 for the flat line.
 * Left out: the cost line ("a few passes"), which is not a count.
 */
public class BkClosedFormLine {
    static final double U = 0x1p-53;
    static long checks = 0;

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-closed-form-line " + why);
            System.exit(1);
        }
    }

    static double score(double w, double b, double[] x, double[] y) {
        double[][] xs = new double[x.length][1];
        for (int i = 0; i < x.length; i++) xs[i][0] = x[i];
        return MeanSquaredError.meanSquaredError(new double[] {w}, b, xs, y);
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int trial = 0; trial < 5000; trial++) {
            int m = 2 + r.nextInt(39);
            double[] x = new double[m], y = new double[m];
            long sx = 0, sy = 0, sxx = 0, sxy = 0, top = 1;
            for (int i = 0; i < m; i++) {
                long a = r.nextInt(41) - 20, c = r.nextInt(41) - 20;
                x[i] = a;
                y[i] = c;
                sx += a;
                sy += c;
                sxx += a * a;
                sxy += a * c;
                top = Math.max(top, Math.max(Math.abs(a), Math.abs(c)));
            }
            long den = m * sxx - sx * sx;
            if (den == 0) {
                boolean refused = false;
                try {
                    ClosedFormLine.closedFormLine(x, y);
                } catch (IllegalArgumentException e) {
                    refused = true;
                }
                need(refused, "every x the same was not refused");
                continue;
            }
            double M = top, wTrue = (double) (m * sxy - sx * sy) / den, bTrue = (sy - wTrue * sx) / m;
            double D = (double) den / m, E = 8.0 * m * (m + 3) * U * M * M;
            double wTol = (E + Math.abs(wTrue) * E) / (D - E) + U * Math.abs(wTrue) + 4 * U * Math.abs(wTrue);
            double meanErr = (m + 2) * U * M;
            double bTol = meanErr + Math.abs((double) sx / m) * wTol + Math.abs(wTrue) * meanErr
                    + 2 * U * (M + Math.abs(wTrue) * M) + 2 * U * Math.abs(bTrue);
            double[] line = ClosedFormLine.closedFormLine(x, y);
            need(Math.abs(line[0] - wTrue) <= wTol, "w is not the exact ratio");
            need(Math.abs(line[1] - bTrue) <= bTol, "b is not y mean - w x mean");

            // 3. through the point of the averages
            double mx = BestConstant.bestConstant(x), my = BestConstant.bestConstant(y);
            need(Math.abs(line[0] * mx + line[1] - my) <= bTol + wTol * M + 4 * U * M, "the line misses the averages");

            // 2. the bottom
            final double[] fx = x, fy = y;
            ToDoubleFunction<double[]> f = k -> score(k[0], k[1], fx, fy);
            double[] g = Gradient.gradient(f, line, 0x1p-4);
            double slopeTol = 64.0 * m * U * M * M * M + 4 * (wTol * M + bTol) * M;
            need(Math.abs(g[0]) <= slopeTol && Math.abs(g[1]) <= slopeTol, "the slopes at the line are not 0");
            double base = score(line[0], line[1], x, y);
            for (int k = 0; k < 5; k++) {
                double dw = (r.nextInt(17) - 8) / 16.0, db = (r.nextInt(17) - 8) / 4.0;
                double rise = 0;
                for (int i = 0; i < m; i++) rise += (dw * x[i] + db) * (dw * x[i] + db);
                rise /= m;
                double moved = score(line[0] + dw, line[1] + db, x, y);
                double slack = 1e-9 * (base + rise + 1) + 2 * (Math.abs(g[0] * dw) + Math.abs(g[1] * db));
                need(Math.abs(moved - base - rise) <= slack, "moving off the line does not cost mean((dw x + db)^2)");
                need(moved >= base - slack, "a nearby line scored better");
            }
        }

        // 5. the worked numbers
        double[] x4 = {1, 2, 3, 4}, y4 = {2, 3, 5, 6};
        double[] line = ClosedFormLine.closedFormLine(x4, y4);
        need(Math.abs(line[0] - 1.4) <= 4 * U * 1.4 && Math.abs(line[1] - 0.5) <= 16 * U * 4,
                "w = 1.4 and b = 0.5");
        double best = score(line[0], line[1], x4, y4);
        need(Math.abs(best - 0.05) <= 1e-12 && BestConstant.errorOfConstant(4, y4) == 2.5 && best < 2.5,
                "the best line scores 0.05 against 2.5");
        boolean refused = false;
        try {
            ClosedFormLine.closedFormLine(new double[] {3, 3, 3}, new double[] {1, 2, 3});
        } catch (IllegalArgumentException e) {
            refused = true;
        }
        need(refused, "one x was accepted");

        System.out.println("OK B-closed-form-line checks=" + checks);
        if (args.length > 0) System.out.println("w = " + line[0] + ", b = " + line[1] + ", L = " + best);
    }
}
