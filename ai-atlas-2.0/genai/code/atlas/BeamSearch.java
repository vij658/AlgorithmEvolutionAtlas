// V1 · 2026-12-23 14:58 CST
package atlas;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;

/** Keeps the best few partial texts, scored by the sum of ln p, and extends all of them each step. */
public class BeamSearch {
    /** model maps all tokens so far to next-token probabilities. Returns the best of the final width texts. */
    public static int[] beamSearch(Function<int[], double[]> model, int[] prompt, int steps, int width) {
        if (width < 1) {
            throw new IllegalArgumentException("width must be at least 1");
        }
        List<int[]> beam = new ArrayList<>();
        List<Double> score = new ArrayList<>();
        beam.add(prompt.clone());
        score.add(0.0);
        for (int s = 0; s < steps; s++) {
            List<int[]> all = new ArrayList<>();
            List<Double> sums = new ArrayList<>();
            for (int b = 0; b < beam.size(); b++) {
                double[] p = model.apply(beam.get(b));
                for (int t = 0; t < p.length; t++) {
                    int[] longer = Arrays.copyOf(beam.get(b), beam.get(b).length + 1);
                    longer[longer.length - 1] = t;
                    all.add(longer);
                    sums.add(score.get(b) + Math.log(p[t]));
                }
            }
            Integer[] order = new Integer[all.size()];
            for (int i = 0; i < order.length; i++) {
                order[i] = i;
            }
            Arrays.sort(order, (a, b) -> Double.compare(sums.get(b), sums.get(a)));
            beam = new ArrayList<>();
            score = new ArrayList<>();
            for (int r = 0; r < Math.min(width, order.length); r++) {
                beam.add(all.get(order[r]));
                score.add(sums.get(order[r]));
            }
        }
        return beam.get(0);
    }
}
