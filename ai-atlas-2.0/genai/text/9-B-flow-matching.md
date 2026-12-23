<!-- V2 · 2026-12-23 15:50 CST -->
# B-flow-matching · Learning the direction to move

Layer 9 · level 3 · keep or derive: DERIVE

## The pressure

The path from static back to a picture under the noising schedule bends, and a bent path followed with a few straight steps goes astray. So sampling takes many model calls.

## The block

**Picture.** Draw a straight line from a noise point to a data point and walk it at constant speed. Teach the model the speed and direction at every point on such lines. To generate, start at noise and follow the arrows.

**Rule.** `x_t = (1 − t)·noise + t·data` for t in [0, 1], `L = mean of (1/n)·‖(data − noise) − v(x_t, t)‖²`, and sampling is `x ← x + v(x, t)/S` for S steps from t = 0. Note the direction: here t = 0 is noise, the opposite of the step numbers in B-forward-noising.

**Cost.** training costs one model pass forward and back per pair; sampling costs S passes.

**Breaks when.** t reaches 1 inside a formula that divides by 1 − t; or the lines from many noises to many data points cross, so the best velocity is an average and the path bends again, and few steps miss.

**Unlocks.** none yet.

## Logic, Fact and Story

**Logic** Differentiate the line in t: dx/dt = data − noise. That is the target. Squared error makes the best v the average of data − noise over all lines through this point, as in B-denoising-objective. With one data point d the average is (d − x)/(1 − t), and Euler steps land exactly on d for any S, since the last step has length equal to the time left. With several points the average swings as the walk goes on. The noising paths of B-forward-noising are another choice of line, with square-root weights.

**Fact** F-S2-050: flow matching trains a continuous flow by regressing onto the velocity of a fixed path, without simulating the flow, as of 2026-12-23.

**Story** [label: documented] Lipman and co-authors proposed this in 2022 as a way to train continuous flows, with diffusion paths as one special case [src: src-lipman-2022].

## In numbers

Data are −2 and +2, equally often, and the start is 0.5. In one step the program lands on 0, the mean of the data: the velocity at t = 0 is −0.5 (drill DR-L9a-006). In two steps it reaches 1.5232, and in four, ten or a hundred it prints 2.0.

## In code

Uses: `ForwardNoising`, `DenoisingObjective`

```java
package atlas;

/** Draw a straight line from noise (time 0) to data (time 1) and learn the velocity along it. */
public class FlowMatching {
    /** Any network that takes a point and a time in [0, 1] and returns a velocity. */
    public interface Velocity {
        double[] at(double[] x, double time);
    }

    /** The loss of one training pair; the target data - noise is the velocity of the line. */
    public static double flowMatching(double[] data, double[] noise, double time, Velocity model) {
        double[] point = ForwardNoising.mix(noise, 1 - time, data, time);
        double[] target = ForwardNoising.mix(data, 1, noise, -1);
        return DenoisingObjective.squaredError(model.at(point, time), target);
    }

    /** Euler steps of equal size from noise at time 0 to a sample at time 1. */
    public static double[] sample(double[] noise, int steps, Velocity model) {
        double[] x = noise;
        for (int i = 0; i < steps; i++) {
            x = ForwardNoising.mix(x, 1, model.at(x, (double) i / steps), 1.0 / steps);
        }
        return x;
    }

    /** The best velocity when the data are a few equally likely points and the noise is standard normal. */
    public static Velocity bestForPoints(double[][] points) {
        return (x, time) -> {
            double[] score = new double[points.length];
            double top = Double.NEGATIVE_INFINITY;
            for (int p = 0; p < points.length; p++) {
                for (int i = 0; i < x.length; i++) {
                    double e = (x[i] - time * points[p][i]) / (1 - time);
                    score[p] -= e * e / 2;
                }
                top = Math.max(top, score[p]);
            }
            double sum = 0;
            double[] mean = new double[x.length];
            for (int p = 0; p < points.length; p++) {
                double weight = Math.exp(score[p] - top);
                sum += weight;
                for (int i = 0; i < x.length; i++) {
                    mean[i] += weight * points[p][i];
                }
            }
            double[] v = new double[x.length];
            for (int i = 0; i < x.length; i++) {
                v[i] = (mean[i] / sum - x[i]) / (1 - time);
            }
            return v;
        };
    }
}
```

## On the shelf

`torch.lerp` forms the point on the line between noise and data.

## Referee

`referee/BkFlowMatching.java` writes the line and its slope by hand, rebuilds the best velocity from plain normal densities, and on 200000 seeded pairs finds it beats the same velocity shifted by 0.3. One data point is reached in any step count; time 1 has no finite velocity; for data at -2 and +2 it computes -0.5, 0, 1.5232 and then 2.
