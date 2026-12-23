// V1 · 2026-12-23 15:36 CST
import atlas.QuantisationCalibration;
import java.util.Random;

// Model: each sample is sent to whichever of the marks -top..top (times limit / top) is nearest, found by trying
// every mark; a sample past the end gets the end mark. 1. error() equals the model's mean squared error.
// 2. The chosen limit has the least model error, the first one on a tie. 3. Page: 999 even values and one 8:
// step over 1, three marks, 0.1232, then 0.0507, 0.0462, 0.0428, 0.0461 for 1, 1.5, 2, 4; the pick is 2.
// 4. Live values outside the sampled range are clipped and cost more.
public class BkQuantisationCalibration {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-quantisation-calibration " + what);
            System.exit(1);
        }
        checks++;
    }


    static double nearest(double x, double limit, int top) {
        double best = 0;
        for (int m = -top; m <= top; m++) {
            double mark = m * (limit / top);
            if (Math.abs(x - mark) < Math.abs(x - best)) {
                best = mark;
            }
        }
        return best;
    }

    static double model(double[] x, double limit, int bits) {
        double sum = 0;
        for (double v : x) {
            double e = v - nearest(v, limit, (1 << (bits - 1)) - 1);
            sum += e * e;
        }
        return sum / x.length;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int trial = 0; trial < 3000; trial++) {
            int bits = 2 + r.nextInt(6);
            double[] x = new double[1 + r.nextInt(30)];
            for (int i = 0; i < x.length; i++) {
                x[i] = r.nextGaussian() * (r.nextInt(10) == 0 ? 8 : 1);
            }
            double[] limits = new double[1 + r.nextInt(8)];
            for (int i = 0; i < limits.length; i++) {
                limits[i] = 0.25 * (1 + r.nextInt(40));
            }
            double least = Double.POSITIVE_INFINITY, pick = 0;
            for (double limit : limits) {
                double e = model(x, limit, bits);
                check(Math.abs(QuantisationCalibration.error(x, limit, bits) - e) <= 1e-12 * (1 + e), "error");
                if (e < least) {
                    least = e;
                    pick = limit;
                }
            }
            double got = QuantisationCalibration.quantisationCalibration(x, limits, bits);
            check(Math.abs(model(x, got, bits) - least) <= 1e-12 * (1 + least) && (got == pick
                    || Math.abs(model(x, got, bits) - model(x, pick, bits)) <= 1e-12), "pick");
        }
        check(QuantisationCalibration.quantisationCalibration(new double[] {0}, new double[] {3, 2}, 4) == 3, "tie");
        double[] page = new double[1000];
        for (int i = 0; i < 999; i++) {
            page[i] = -1 + i / 499.0;
        }
        page[999] = 8;
        java.util.Set<Double> marks = new java.util.HashSet<>();
        for (int i = 0; i < 999; i++) {
            marks.add(nearest(page[i], 8, 7) + 0.0);
        }
        check(8.0 / 7 > 1 && marks.size() == 3, "three marks " + marks);
        double[] limits = {8, 1, 1.5, 2, 4};
        long[] shown = {1232, 507, 462, 428, 461};
        String seen = "";
        for (int i = 0; i < limits.length; i++) {
            double e = QuantisationCalibration.error(page, limits[i], 4);
            seen += " " + e;
            check(Math.round(e * 10000) == shown[i], "page error at " + limits[i] + " is " + e);
        }
        check(QuantisationCalibration.quantisationCalibration(page, limits, 4) == 2, "page pick");
        double[] live = page.clone();
        for (int i = 0; i < live.length; i++) {
            live[i] *= 4;
        }
        check(QuantisationCalibration.error(live, 2, 4) > QuantisationCalibration.error(live, 8, 4), "drift");
        System.out.println("OK B-quantisation-calibration checks=" + checks);
        if (args.length > 0) {
            System.out.println(seen);
        }
    }
}
