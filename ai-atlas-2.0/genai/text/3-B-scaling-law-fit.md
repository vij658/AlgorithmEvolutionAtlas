<!-- V2 · 2026-12-23 15:44 CST -->
# B-scaling-law-fit · Fitting loss against size

Layer 3 · level 11 · keep or derive: KEEP

## The pressure

Training a large model once to see how good it is costs too much to repeat. Small runs are affordable, but a list of their losses says nothing about the large one until a curve joins them.

## The block

**Picture.** Plot the excess loss of small runs on paper with logarithmic axes. The points fall near a straight line. Extend the line with a ruler, and trust it less the farther it goes.

**Rule.** `L(N) = E + a·N^k`, so `ln(L − E) = ln a + k·ln N`: L the measured loss, N the size, E the floor that no size removes, a > 0 and k < 0 fitted by least squares on the logs.

**Cost.** one pass over the measured points for a given floor; the cost that matters is the small runs.

**Breaks when.** the floor is wrong (the line bends and the prediction is off); the runs differ in more than size; a held-out larger run misses the prediction; or N is far outside the measured range.

**Unlocks.** B-compute-budget.

## Logic, Fact and Story

**Logic** A power law becomes a straight line under logarithms (A-power-law-line), and least squares gives its slope and intercept. With two points the line is exact and the class calls PowerLawLine. The loss is the one of B-pretraining-objective, on held-out text. Nothing here proves that loss follows a power law: that is an observation to check on each family of runs.

**Fact** F-S1-110: Kaplan and others fitted power laws that relate the loss to model size, amount of data and compute, as of 2026-12-23.

**Story** [label: documented] Kaplan and others reported in 2020 that such lines held across wide ranges of size [src: src-kaplan-2020].

## In numbers

Four sizes from 1000000 to 64000000 are generated from 1.5 + 200·N^(−0.4). With the right floor the fit returns k = −0.4 and predicts 1.5502377286301916 at 10^9 (drill DR-L3b-011). With the floor taken as 0 it returns k of about −0.079 and predicts about 1.299, below the true floor.

## In code

Uses: `PowerLawLine`

```java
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
```

## On the shelf

`numpy.polyfit` on the logarithms.

## Referee

`BkScalingLawFit` (identity): the fit against a slope over all pairs of points and against moved answers; exact data returns, the right floor predicts 1.5502377286301916, floor 0 gives the stated miss.
