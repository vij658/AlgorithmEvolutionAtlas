// V1 · 2026-12-23 14:13 CST
package atlas;

/** A-float-precision: a double is a rounded real number, so every operation rounds. */
public class FloatPrecision {

    /** The gap from x to the next larger double: how coarse the grid is at x. */
    public static double floatPrecision(double x) {
        return Math.ulp(x);
    }

    /** The same three numbers added in the two possible orders. */
    public static double[] bothOrders(double a, double b, double c) {
        return new double[] { (a + b) + c, a + (b + c) };
    }

    /** Add left to right, one rounding after each step. */
    public static double sumInOrder(double[] xs) {
        double s = 0.0;
        for (double x : xs) {
            s += x;
        }
        return s;
    }

    /** Add the smallest magnitudes first: a different order, often a different answer. */
    public static double sumSmallFirst(double[] xs) {
        double[] c = xs.clone();
        java.util.Arrays.sort(c);
        double[] byMagnitude = new double[c.length];
        int k = 0;
        // sorted: negatives on the left, so walk them leftward and the rest rightward, smaller first
        int split = 0;
        while (split < c.length && c[split] < 0) {
            split++;
        }
        int neg = split - 1, pos = split;
        while (neg >= 0 || pos < c.length) {
            if (pos >= c.length || (neg >= 0 && -c[neg] <= c[pos])) {
                byMagnitude[k++] = c[neg--];
            } else {
                byMagnitude[k++] = c[pos++];
            }
        }
        return sumInOrder(byMagnitude);
    }
}
