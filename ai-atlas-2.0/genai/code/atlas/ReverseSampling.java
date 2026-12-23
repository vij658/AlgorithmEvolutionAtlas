// V1 · 2026-12-23 15:25 CST
package atlas;

/** Walk back from pure noise: guess the noise, estimate the clean vector, re-noise it a little less. */
public class ReverseSampling {
    /** From step t to an earlier step s, with no fresh randomness. */
    public static double[] step(double[] x, int t, int s, double[] keep, double[] noise) {
        double[] clean = ForwardNoising.mix(x, 1 / Math.sqrt(keep[t]), noise,
                -Math.sqrt(1 - keep[t]) / Math.sqrt(keep[t]));
        return ForwardNoising.forwardNoising(clean, keep[s], noise);
    }

    /** start is standard normal; steps falls from the noisiest step to 0, for example {1000, 750, ..., 0}. */
    public static double[] reverseSampling(double[] start, int[] steps, double[] keep,
            DenoisingObjective.Model model) {
        double[] x = start;
        for (int i = 0; i + 1 < steps.length; i++) {
            x = step(x, steps[i], steps[i + 1], keep, model.guess(x, steps[i]));
        }
        return x;
    }

    /** count jumps of nearly equal size from step last down to 0. */
    public static int[] spaced(int last, int count) {
        int[] steps = new int[count + 1];
        for (int i = 0; i <= count; i++) {
            steps[i] = (int) Math.round((double) last * (count - i) / count);
        }
        return steps;
    }
}
