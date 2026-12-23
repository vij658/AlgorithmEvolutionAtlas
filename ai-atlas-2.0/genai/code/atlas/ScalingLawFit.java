// V1 · 2026-12-23 15:34 CST
package atlas;

/** Fit loss = floor + a * size^k by a straight line through the logarithms; k comes out negative. */
public class ScalingLawFit {
    /** Returns {a, k} by least squares on ln(loss - floor) against ln(size), for a given floor. */
    public static double[] scalingLawFit(double[] size, double[] loss, double floor) {
        if (size.length != loss.length || size.length < 2) {
            throw new IllegalArgumentException("need at least two (size, loss) pairs");
        }
        if (size.length == 2) {
            return PowerLawLine.powerLawLine(size[0], loss[0] - floor, size[1], loss[1] - floor);
        }
        double mx = 0;
        double my = 0;
        for (int i = 0; i < size.length; i++) {
            if (!(size[i] > 0 && loss[i] > floor)) {
                throw new IllegalArgumentException("need positive sizes and losses above the floor");
            }
            mx += Math.log(size[i]) / size.length;
            my += Math.log(loss[i] - floor) / size.length;
        }
        double xx = 0;
        double xy = 0;
        for (int i = 0; i < size.length; i++) {
            double x = Math.log(size[i]) - mx;
            xx += x * x;
            xy += x * (Math.log(loss[i] - floor) - my);
        }
        if (xx == 0) {
            throw new IllegalArgumentException("need two different sizes");
        }
        double k = xy / xx;
        return new double[] {Math.exp(my - k * mx), k};
    }

    public static double predict(double[] fit, double floor, double size) {
        return floor + fit[0] * Math.pow(size, fit[1]);
    }
}
