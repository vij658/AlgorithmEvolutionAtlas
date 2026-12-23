<!-- V1 · 2026-12-23 16:10 CST -->
# PR-P3-003 · One narrow valley, three ways down

## The ask

The loss is the bowl f(w) = (w₁² + 100 w₂²) / 2, so its curvature is 1 along w₁ and 100 along w₂, a valley a hundred times steeper across than along. Start at (1, 1). Count the steps until the knobs are within one millionth of the bottom, first with the best single plain step, then with momentum at its best settings, then with Adam at step 0.1. Explain each count.

## The walk

- B-momentum: a velocity that keeps a fading sum of the slopes. Its `bestSettings` gives the step and the fade for curvatures between m and M, and `stepsToReach` runs the walk (mu = 0 is the plain step).
- B-adam: the same velocity, divided knob by knob by the recent size of that knob's slope.

## The answer

The plain step must keep the steep direction from running away, and the best compromise is 2 / (1 + 100), about 0.0198 (DR-P3-011). Along w₁ that step shrinks the distance by only 99/101 per step. The distance starts at √2, so reaching one millionth takes about ln(10⁻⁶/√2) / ln(99/101), roughly 708 steps (DR-P3-012); the class counts 709. The steep direction is solved in a few steps; the shallow one sets the bill.

Momentum at its best uses a step of 4 / (√100 + √1)², about 0.033 (DR-P3-013), and keeps a fraction 0.669 of its velocity each step (DR-P3-014). The shrink per step becomes (√100 − 1)/(√100 + 1) = 9/11 instead of 99/101, because the square root of the curvature ratio, not the ratio itself, now sets it. By that rate alone the walk needs about 71 steps (DR-P3-015). The class counts 95: at the best settings the two extreme directions sit right on the edge between oscillating and creeping, and on that edge the distance shrinks like t · (9/11)ᵗ, not (9/11)ᵗ, which costs a couple of dozen more steps. Still seven times fewer than the plain step.

Adam knows nothing about the curvatures. Its first step is 0.1 on both knobs even though their slopes are 1 and 100 (DR-P3-016): dividing by the slope's own size takes the size out. The class counts 189 steps. That sits between the two others, which is the honest lesson: on a bowl whose curvatures you know, momentum tuned to them wins; Adam's merit is that it gets close without being told, on losses where no one can compute the curvatures.

Keep in memory: the plain step pays the curvature ratio, momentum pays its square root, Adam pays for not knowing.

```java
import atlas.*;

/** PR-P3-003: one narrow valley, four ways down. */
public class NarrowValley {
    static double f(double[] w) {
        return (w[0] * w[0] + 100 * w[1] * w[1]) / 2;
    }

    static double[] slope(double[] w) {
        return new double[] {w[0], 100 * w[1]};
    }

    /** Adam steps from (1, 1) until within tol of the bottom. */
    static int adamSteps(double eta, int most, double tol) {
        double[] w = {1, 1}, m = new double[2], s = new double[2];
        for (int t = 1; t <= most; t++) {
            if (Math.hypot(w[0], w[1]) <= tol) {
                return t - 1;
            }
            double[][] r = Adam.adam(w, m, s, slope(w), t, eta, 0.9, 0.999, 1e-8);
            w = r[0];
            m = r[1];
            s = r[2];
        }
        return -1;
    }

    public static void main(String[] args) {
        double[] start = {1, 1}, bottom = {0, 0};
        double tol = 1e-6;
        double plainEta = 2.0 / (1 + 100);
        double[] best = Momentum.bestSettings(1, 100);
        System.out.println("plain eta " + plainEta + ": "
                + Momentum.stepsToReach(NarrowValley::f, start, bottom,
                        plainEta, 0, tol, 5000, 1e-5) + " steps");
        System.out.println("momentum eta " + best[0] + ", mu " + best[1] + ": "
                + Momentum.stepsToReach(NarrowValley::f, start, bottom,
                        best[0], best[1], tol, 5000, 1e-5) + " steps");
        double[] first = Adam.firstStep(slope(start), 0.1, 0.9, 0.999, 1e-8);
        System.out.println("Adam first step " + first[0] + ", " + first[1]);
        System.out.println("Adam eta 0.1: " + adamSteps(0.1, 5000, tol) + " steps");
    }
}
```

Uses: `Momentum`, `Adam`.
