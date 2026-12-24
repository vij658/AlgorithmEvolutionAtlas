<!-- V1 · 2026-12-23 16:02 CST -->
# PR-P9-003 · Why a straight path needs one step

## The ask

The data are a single value, 3, and the noise drawn is 1. Move from noise to data along the straight line of flow matching with the best velocity. Then let the data be minus 2 and plus 2, equally often, start at 0.5, and sample with one, two and four equal steps. How many steps does each case need?

## The walk

B-flow-matching draws a line from each noise to its data point, learns the velocity along it, and samples by small Euler steps of that velocity. Its class also gives the best velocity when the data are a few known points.

## The answer

```java
import atlas.*;

public class StraightLines {
    public static void main(String[] args) {
        FlowMatching.Velocity one = FlowMatching.bestForPoints(new double[][] {{3}});
        System.out.println(one.at(new double[] {1}, 0)[0]);
        System.out.println(FlowMatching.sample(new double[] {1}, 1, one)[0]);
        FlowMatching.Velocity two = FlowMatching.bestForPoints(new double[][] {{-2}, {2}});
        for (int steps : new int[] {1, 2, 4}) {
            System.out.println(steps + " " + FlowMatching.sample(new double[] {0.5}, steps, two)[0]);
        }
    }
}
```

With one data point the velocity is 2 everywhere on the line (drill DR-P9-011). It never changes, so one Euler step of size 1 lands on 3 exactly (drill DR-P9-012).

With two data points the start says nothing yet about which point it will reach. The best velocity at time 0 points at their mean, so one step lands on 0 (drill DR-P9-013), a value that is not data at all. Two steps print 1.5232. Four print 2.0: by the second half of the path the point has chosen a side and the line is straight again.

So the step count follows how much the paths bend, and the bending comes from many noises sharing the same region. One data point gives a straight path; real data give curved ones. Fewer steps need straighter paths, which is the aim of training on lines.
