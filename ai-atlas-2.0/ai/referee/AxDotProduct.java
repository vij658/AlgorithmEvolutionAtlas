// V2 · 2026-12-23 14:28 CST
import atlas.DotProduct;

/**
 * Referee for A-dot-product. Second models built another way:
 *  1. x·y from squared lengths only, (|x+y|^2 - |x-y|^2) / 4 in longs, on every pair from {-3..3}^3;
 *  2. the gap (x·x)(y·y) - (x·y)^2 equals the sum of the squared 2x2 minors, so it is never
 *     negative, and it is zero exactly when y is a multiple of x (or x is zero);
 *  3. the bound through the class, |x·y| <= |x| |y| (1 + 8u): two square roots, one product and
 *     the test itself round a few times (u = 2^-53);
 *  4. turning x with a triangle a^2 + b^2 = c^2 gives y with y·y = c^2 x·x and x·y = a x·x, so
 *     cos = a / c exactly; the class's cosine is within 8u of it;
 *  5. angles measured by atan2 in the plane: x·y = |x| |y| cos(ty - tx) within 16 ulp(pi) |x| |y|
 *     (atan2 errs by at most 2 ulp of its result, cos by at most 1 ulp);
 *  6. whole lengths come out whole: (3,4) is 5, (1,2,2) is 3, (2,3,6) is 7; x = (3,4) against
 *     y = (4,3) gives x·y = 24 and cos = 0.96;
 *  7. broken versions must fail: a sum that drops the last entry, and a length that adds |x_i|;
 *  8. rounding pushes x·x / (|x| |x|) past 1 at x = (1,1,1), and cosine clips it;
 *  9. vectors of different lengths, and the angle with a zero vector, are refused;
 * 10. with entries near 2^26 every product and sum still fits in 53 bits, and x·y is exact.
 */
public class AxDotProduct {
    static final double U = 0x1p-53;
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL A-dot-product " + why);
            System.exit(1);
        }
    }

    static long dot(long[] x, long[] y) {
        long s = 0;
        for (int i = 0; i < x.length; i++) s += x[i] * y[i];
        return s;
    }

    static double[] real(long[] x) {
        double[] r = new double[x.length];
        for (int i = 0; i < x.length; i++) r[i] = x[i];
        return r;
    }

    /** Is y a multiple of x? Pick a place k with x_k != 0; then y = (y_k / x_k) x, cleared of fractions. */
    static boolean multipleOf(long[] y, long[] x) {
        for (int k = 0; k < x.length; k++) {
            if (x[k] != 0) {
                for (int i = 0; i < x.length; i++) {
                    if (y[i] * x[k] != y[k] * x[i]) return false;
                }
                return true;
            }
        }
        return true;                                  // x is all zeros
    }

    static double dropLast(double[] x, double[] y) {  // broken on purpose
        double s = 0;
        for (int i = 0; i < x.length - 1; i++) s += x[i] * y[i];
        return s;
    }

    static double sumOfSizes(double[] x) {            // broken on purpose: not a length
        double s = 0;
        for (double v : x) s += Math.abs(v);
        return s;
    }

    public static void main(String[] args) {
        int m = 343;                                  // 7^3 vectors with entries -3..3
        long[][] all = new long[m][3];
        for (int i = 0; i < m; i++) {
            all[i] = new long[] {i % 7 - 3, i / 7 % 7 - 3, i / 49 - 3};
        }
        long equal = 0, dropped = 0;
        for (long[] x : all) {
            for (long[] y : all) {
                long xy = dot(x, y), xx = dot(x, x), yy = dot(y, y);
                long plus = 0, minus = 0, minors = 0;
                for (int i = 0; i < 3; i++) {
                    plus += (x[i] + y[i]) * (x[i] + y[i]);
                    minus += (x[i] - y[i]) * (x[i] - y[i]);
                    for (int j = i + 1; j < 3; j++) {
                        long d = x[i] * y[j] - x[j] * y[i];
                        minors += d * d;
                    }
                }
                double[] rx = real(x), ry = real(y);
                double got = DotProduct.dotProduct(rx, ry);
                need(plus - minus == 4 * xy && got == xy, "the two models of x·y differ");
                need(xx * yy - xy * xy == minors, "the gap is not the sum of squared minors");
                boolean touching = xx * yy == xy * xy;
                need(touching == multipleOf(y, x), "equality does not mean multiple");
                if (touching) equal++;
                need(Math.abs(got) <= DotProduct.norm(rx) * DotProduct.norm(ry) * (1 + 8 * U),
                        "the bound fails through the class");
                if (dropLast(rx, ry) != got) dropped++;
            }
        }
        need(dropped > 0, "the broken sum passed the second model");

        long[][] triples = {{3, 4, 5}, {-3, 4, 5}, {5, 12, 13}, {8, -15, 17}, {0, 1, 1}, {-1, 0, 1}};
        for (long[] t : triples) {
            long a = t[0], b = t[1], c = t[2];
            need(a * a + b * b == c * c, "not a right triangle");
            for (long p = -9; p <= 9; p++) {
                for (long q = -9; q <= 9; q++) {
                    double[] x = {p, q};
                    double[] y = {a * p - b * q, b * p + a * q};
                    double xx = DotProduct.dotProduct(x, x);
                    need(DotProduct.dotProduct(y, y) == c * c * xx, "turning did not multiply the length");
                    need(DotProduct.dotProduct(x, y) == a * xx, "x·y is not a x·x");
                    if (p != 0 || q != 0) {
                        need(Math.abs(DotProduct.cosine(x, y) - (double) a / c) <= 8 * U, "cosine is not a/c");
                    }
                }
            }
        }

        double worst = 0;
        for (int p = -4; p <= 4; p++) {
            for (int q = -4; q <= 4; q++) {
                for (int r = -4; r <= 4; r++) {
                    for (int s = -4; s <= 4; s++) {
                        if ((p == 0 && q == 0) || (r == 0 && s == 0)) continue;
                        double[] x = {p, q}, y = {r, s};
                        double lengths = DotProduct.norm(x) * DotProduct.norm(y);
                        double turn = Math.atan2(s, r) - Math.atan2(q, p);
                        double miss = Math.abs(DotProduct.dotProduct(x, y) - lengths * Math.cos(turn));
                        need(miss <= 16 * Math.ulp(Math.PI) * lengths, "x·y is not |x||y| cos");
                        worst = Math.max(worst, miss / lengths);
                    }
                }
            }
        }

        need(DotProduct.norm(new double[] {3, 4}) == 5, "length of (3,4)");
        need(DotProduct.norm(new double[] {1, 2, 2}) == 3, "length of (1,2,2)");
        need(DotProduct.norm(new double[] {2, 3, 6}) == 7, "length of (2,3,6)");
        double[] a34 = {3, 4}, b43 = {4, 3};
        need(DotProduct.dotProduct(a34, b43) == 24, "(3,4)·(4,3)");
        need(DotProduct.norm(b43) == 5, "length of (4,3)");
        need(Math.abs(DotProduct.cosine(a34, b43) - 0.96) <= 8 * U, "cosine of (3,4), (4,3)");

        double[] one = {1, 0}, turned = {3, 4};       // the 3-4-5 turn of (1,0): 5 times as long
        need(DotProduct.norm(turned) == 5 * DotProduct.norm(one), "the true length keeps the rule");
        need(sumOfSizes(turned) != 5 * sumOfSizes(one), "the broken length keeps the rule");

        double[] ones = {1, 1, 1};
        double raw = DotProduct.dotProduct(ones, ones) / (DotProduct.norm(ones) * DotProduct.norm(ones));
        need(raw == Math.nextUp(1.0), "x·x / (|x||x|) did not round past 1");
        need(DotProduct.cosine(ones, ones) == 1.0, "cosine was not clipped");

        long big = (1L << 26) + 1;                    // big * big + 3 needs 53 bits
        need(DotProduct.dotProduct(new double[] {big, 3}, new double[] {big, 1}) == (double) (big * big + 3),
                "x·y is not exact for large whole entries");

        boolean refused = false;
        try {
            DotProduct.dotProduct(new double[2], new double[3]);
        } catch (IllegalArgumentException e) {
            refused = true;
        }
        need(refused, "different lengths were accepted");
        refused = false;
        try {
            DotProduct.cosine(new double[2], ones);
        } catch (IllegalArgumentException e) {
            refused = true;
        }
        need(refused, "the angle with a zero vector was accepted");

        notes.append("pairs where the bound is an equality: ").append(equal)
                .append("\npairs where the broken sum differs: ").append(dropped)
                .append("\nlargest atan2 gap / |x||y|: ").append(worst)
                .append("\nraw ratio at (1,1,1): ").append(raw);
        System.out.println("OK A-dot-product checks=" + checks);
        if (args.length > 0) System.out.println(notes);
    }
}
