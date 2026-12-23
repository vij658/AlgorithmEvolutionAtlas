// V1 · 2026-12-23 14:39 CST
import atlas.SoftLookup;
import java.math.BigInteger;
import java.util.Random;

// Model: weights are whole 64ths adding to 64 and values are whole numbers in [-50, 50], so every
// product and partial sum is a double with no rounding. Second model: whole numbers, result times 64.
// 1. The result equals the exact average. 2. It lies between the smallest and largest value.
// 3. All weight on one key returns its value. 4. Equal weights (n = 1, 2, 4, 8) return the mean.
// 5. Broken variant: weights adding to 2, unguarded, leave the range; the class refuses them and negatives.
public class AxSoftLookup {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL A-soft-lookup " + what);
            System.exit(1);
        }
        checks++;
    }

    static boolean refused(double[] w, double[] v) {
        try {
            SoftLookup.softLookup(w, v);
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }

    static double unguarded(double[] w, double[] v) {
        double out = 0;
        for (int i = 0; i < w.length; i++) {
            out += w[i] * v[i];
        }
        return out;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int trial = 0; trial < 3000; trial++) {
            int n = 1 + r.nextInt(8);
            int[] part = new int[n];
            for (int u = 0; u < 64; u++) {
                part[r.nextInt(n)]++;
            }
            double[] w = new double[n], v = new double[n];
            BigInteger exact = BigInteger.ZERO;
            double lo = 50, hi = -50;
            for (int i = 0; i < n; i++) {
                int x = r.nextInt(101) - 50;
                v[i] = x;
                w[i] = part[i] / 64.0;
                lo = Math.min(lo, x);
                hi = Math.max(hi, x);
                exact = exact.add(BigInteger.valueOf((long) part[i] * x));
            }
            double out = SoftLookup.softLookup(w, v);
            check(out * 64 == exact.doubleValue(), "not the exact average");
            check(out >= lo && out <= hi, "outside the range");
            int k = r.nextInt(n);
            double[] one = new double[n];
            one[k] = 1;
            check(SoftLookup.softLookup(one, v) == v[k], "one key");
            if ((n & (n - 1)) == 0) {
                double[] eq = new double[n];
                double sum = 0;
                for (int i = 0; i < n; i++) {
                    eq[i] = 1.0 / n;
                    sum += v[i];
                }
                check(SoftLookup.softLookup(eq, v) == sum / n, "mean");
            }
        }
        double[] v = {10, 20};
        for (int c = -50; c <= 50; c++) {
            if (c != 0) {
                double[] same = {c, c};
                check(unguarded(new double[] {1, 1}, same) != c, "weights adding to 2 should leave the range");
            }
        }
        check(unguarded(new double[] {-0.5, 1.5}, v) > 20, "a negative weight should pass the largest value");
        check(refused(new double[] {1, 1}, v), "sum 2 accepted");
        check(refused(new double[] {-0.5, 1.5}, v), "negative accepted");
        System.out.println("OK A-soft-lookup checks=" + checks);
        if (args.length > 0) {
            double[] key = {0.25, 0.25, 0.5};
            double[] val = {4, 8, 2};
            System.out.println(SoftLookup.softLookup(key, val));
            System.out.println(unguarded(new double[] {1, 1}, new double[] {10, 10}) + " "
                    + unguarded(new double[] {-0.5, 1.5}, new double[] {10, 20}));
        }
    }
}
