// V1 · 2026-12-23 15:43 CST
package atlas;

/** A task of many steps succeeds only if every step does. */
public class MultiStepSuccess {
    /** p[i] is the chance that step i is right given that all steps before it were. */
    public static double multiStepSuccess(double[] p) {
        double all = 1;
        for (double step : p) {
            all *= step;
        }
        return all;
    }

    /** Up to tries independent attempts at one step, with a check that never errs. */
    public static double withRetries(double p, int tries) {
        return 1 - Math.pow(1 - p, tries);
    }

    /** What each of n equal steps must reach for the whole task to reach target. */
    public static double neededPerStep(double target, int n) {
        return Math.pow(target, 1.0 / n);
    }
}
