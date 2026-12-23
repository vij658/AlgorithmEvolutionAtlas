// V1 · 2026-12-23 14:16 CST
import atlas.FloatPrecision;

import java.math.BigDecimal;
import java.util.Random;

/*
 * Referee for A-float-precision. The second model is exact arithmetic: new BigDecimal(double) holds the
 * stored value of a double exactly, so the true sum or product of two doubles is known exactly and every
 * comparison below is exact (no tolerance anywhere).
 * Checked:
 *  1. For 20000 seeded pairs, a + b and a * b are the double nearest to the exact result; on a tie the one
 *     whose last bit is 0 (round to nearest, ties to even).
 *  2. A broken model, rounding toward zero, disagrees with Java on some of those pairs (the check can fail).
 *  3. The grid: ulp(1) is exactly 2^-52, and 2^53 + 1 is stored as 2^53 (53 bits of precision).
 *  4. 1e16 + 1 is stored as 1e16 (the 1 falls between grid points and the tie goes to the even one).
 *  5. Order matters: (0.1 + 0.2) + 0.3 and 0.1 + (0.2 + 0.3) differ in their bits; of 20000 seeded triples
 *     some differ (associativity fails), and summing 1e16, ten ones and -1e16 gives 0 left to right but 10
 *     smallest first, while the exact sum is 10.
 *  6. Overflow and underflow: MAX_VALUE * 2 is +infinity, -MAX_VALUE * 2 is -infinity, MIN_VALUE / 2 is 0.
 */
public class AxFloatPrecision {
    static int checks = 0;
    static boolean show = false;

    static void ok(boolean cond, String what) {
        checks++;
        if (!cond) {
            System.out.println("FAIL A-float-precision " + what);
            System.exit(1);
        }
    }

    static BigDecimal bd(double x) {
        return new BigDecimal(x);
    }

    /** true when s is the nearest double to exact, ties to the even last bit. */
    static boolean nearest(BigDecimal exact, double s) {
        if (Double.isInfinite(s) || Double.isNaN(s)) {
            return false;
        }
        BigDecimal here = bd(s).subtract(exact).abs();
        BigDecimal up = bd(Math.nextUp(s)).subtract(exact).abs();
        BigDecimal down = bd(Math.nextDown(s)).subtract(exact).abs();
        int cu = here.compareTo(up), cd = here.compareTo(down);
        if (cu > 0 || cd > 0) {
            return false;
        }
        if (cu == 0 || cd == 0) {
            return (Double.doubleToLongBits(s) & 1L) == 0L;
        }
        return true;
    }

    /** The broken model: the double next to exact on the side of zero. */
    static double towardZero(BigDecimal exact, double nearestGuess) {
        double s = nearestGuess;
        if (bd(s).abs().compareTo(exact.abs()) > 0) {
            s = s > 0 ? Math.nextDown(s) : Math.nextUp(s);
        }
        return s;
    }

    static double draw(Random r) {
        return (r.nextDouble() * 2 - 1) * Math.scalb(1.0, r.nextInt(120) - 60);
    }

    public static void main(String[] args) {
        show = args.length > 0 && args[0].equals("show");
        Random r = new Random(12345L);

        // 1 and 2
        int truncDiffers = 0;
        for (int i = 0; i < 20000; i++) {
            double a = draw(r), b = draw(r);
            BigDecimal sum = bd(a).add(bd(b)), prod = bd(a).multiply(bd(b));
            ok(nearest(sum, a + b), "a + b is not the nearest double for a=" + a + " b=" + b);
            ok(nearest(prod, a * b), "a * b is not the nearest double for a=" + a + " b=" + b);
            if (Double.doubleToLongBits(towardZero(prod, a * b)) != Double.doubleToLongBits(a * b)) {
                truncDiffers++;
            }
        }
        ok(truncDiffers > 0, "rounding toward zero never differed, so check 1 could not fail");

        // 3
        ok(FloatPrecision.floatPrecision(1.0) == Math.scalb(1.0, -52), "ulp(1) is not 2^-52");
        long two53 = 1L << 53;
        ok((double) (two53 + 1) == (double) two53, "2^53 + 1 was stored exactly");
        ok((double) (two53 - 1) != (double) two53, "2^53 - 1 was not stored exactly");
        ok(FloatPrecision.floatPrecision(1e16) == 2.0, "ulp(1e16) is not 2");

        // 4
        ok(1e16 + 1.0 == 1e16, "1e16 + 1 did not round back to 1e16");

        // 5
        double[] o = FloatPrecision.bothOrders(0.1, 0.2, 0.3);
        ok(Double.doubleToLongBits(o[0]) != Double.doubleToLongBits(o[1]), "(0.1+0.2)+0.3 equals 0.1+(0.2+0.3)");
        int differ = 0;
        Random r2 = new Random(777L);
        for (int i = 0; i < 20000; i++) {
            double[] t = FloatPrecision.bothOrders(r2.nextDouble(), r2.nextDouble(), r2.nextDouble());
            if (Double.doubleToLongBits(t[0]) != Double.doubleToLongBits(t[1])) {
                differ++;
            }
        }
        ok(differ > 0, "no triple showed the order of addition mattering");
        double[] xs = new double[12];
        xs[0] = 1e16;
        for (int i = 1; i <= 10; i++) {
            xs[i] = 1.0;
        }
        xs[11] = -1e16;
        BigDecimal exact = BigDecimal.ZERO;
        for (double x : xs) {
            exact = exact.add(bd(x));
        }
        double left = FloatPrecision.sumInOrder(xs), small = FloatPrecision.sumSmallFirst(xs);
        ok(left == 0.0, "left-to-right sum is not 0");
        ok(small == 10.0, "smallest-first sum is not 10");
        ok(exact.compareTo(BigDecimal.TEN) == 0, "the exact sum is not 10");

        // 6
        ok(Double.MAX_VALUE * 2 == Double.POSITIVE_INFINITY, "MAX_VALUE * 2 is not +infinity");
        ok(-Double.MAX_VALUE * 2 == Double.NEGATIVE_INFINITY, "-MAX_VALUE * 2 is not -infinity");
        ok(Double.MIN_VALUE / 2 == 0.0, "MIN_VALUE / 2 is not 0");

        System.out.println("OK A-float-precision checks=" + checks);
        if (show) {
            System.out.println("ulp(1) = " + FloatPrecision.floatPrecision(1.0));
            System.out.println("ulp(1e16) = " + FloatPrecision.floatPrecision(1e16));
            System.out.println("(0.1+0.2)+0.3 = " + o[0] + "   0.1+(0.2+0.3) = " + o[1]);
            System.out.println("0.1+0.2 = " + (0.1 + 0.2));
            System.out.println("exact stored 0.1 = " + bd(0.1));
            System.out.println("triples where order mattered: " + differ + " of 20000");
            System.out.println("pairs where rounding toward zero differs (products): " + truncDiffers + " of 20000");
            System.out.println("sum left to right = " + left + ", smallest first = " + small + ", exact = " + exact);
            System.out.println("MAX_VALUE = " + Double.MAX_VALUE + ", MAX_VALUE*2 = " + (Double.MAX_VALUE * 2));
            System.out.println("MIN_VALUE = " + Double.MIN_VALUE + ", MIN_VALUE/2 = " + (Double.MIN_VALUE / 2));
        }
    }
}
