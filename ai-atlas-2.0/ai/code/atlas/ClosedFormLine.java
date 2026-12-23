// V1 · 2026-12-23 14:55 CST
package atlas;

/** The best line through points, solved in one go. */
public class ClosedFormLine {
    /** {w, b}: the slope and shift with the smallest error. */
    public static double[] closedFormLine(
            double[] x, double[] y) {
        if (x.length != y.length) {
            throw new IllegalArgumentException("lengths differ");
        }
        double meanX = BestConstant.bestConstant(x);
        double meanY = BestConstant.bestConstant(y);
        double up = 0;
        double down = 0;
        boolean oneX = true;
        for (int i = 0; i < x.length; i++) {
            up += (x[i] - meanX) * (y[i] - meanY);
            down += (x[i] - meanX) * (x[i] - meanX);
            oneX &= x[i] == x[0];
        }
        if (oneX) {
            throw new IllegalArgumentException("only one x");
        }
        double w = up / down;
        return new double[] {w, meanY - w * meanX};
    }
}
