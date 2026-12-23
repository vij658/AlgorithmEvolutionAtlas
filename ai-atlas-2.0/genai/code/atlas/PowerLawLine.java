// V1 · 2026-12-23 14:37 CST
package atlas;

public class PowerLawLine {
    /** Returns {a, k} of y = a*x^k through two points with positive coordinates and different x. */
    public static double[] powerLawLine(double x1, double y1, double x2, double y2) {
        if (!(x1 > 0 && y1 > 0 && x2 > 0 && y2 > 0) || x1 == x2) {
            throw new IllegalArgumentException("need positive points at different x");
        }
        double k = (Math.log(y2) - Math.log(y1)) / (Math.log(x2) - Math.log(x1));
        double a = Math.exp(Math.log(y1) - k * Math.log(x1));
        return new double[] {a, k};
    }
}
