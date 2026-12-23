<!-- V1 · 2026-12-23 16:18 CST -->
# B-k-means · k-means clustering

Layer 4 · level 3 · keep or derive: DERIVE

## The pressure

Everything so far learned from labels. Often there are none: a million customers, a million image patches, and only the suspicion that they fall into groups. B-nearest-neighbour can say which stored point is closest, but nobody has stored the centres of the groups.

## The block

**Picture.** Drop k flags at random among the points. Every point walks to its nearest flag. Then each flag moves to the middle of the crowd standing at it. Repeat until no flag moves.

**Rule.** Minimise `J = Σ over points i of ‖x_i − c_g(i)‖²`, for n points of d numbers and k centres c_1 … c_k. Alternate: assign `g(i) = argmin over j of ‖x_i − c_j‖²`, then move `c_j = mean of the points with g(i) = j`.

**Cost.** One round: n·k distances of d numbers each, about n·k·d multiply-adds, plus n·d to take the means. Memory: k·d for the centres and n labels.

**Breaks when.** The start is unlucky: the loop stops in a poor arrangement that is not the best, so a program can run several seeds and compare J. Groups that are long and thin, or of very different sizes, are cut wrongly, because the rule only knows round distances. And k must be chosen beforehand.

**Unlocks.** B-mixture-model.

## Logic, Fact and Story

**Logic** Neither step can raise J. The assign step gives each point its closest centre, so each term can only shrink. The move step: for one group, `Σ ‖x_i − c‖²` as a function of c has its slope `−2 Σ (x_i − c)`, which is zero at `c = mean of x_i`; by A-expectation-linear the mean is the expectation of the points under equal weights, and the sum is a bowl, so that is its lowest point. J never rises and there are finitely many ways to assign n points, so the loop stops; it may stop at a local best, not the global one.

**Fact** none.

**Story** [label: documented] Lloyd's Bell Labs draft, logged in July 1957 and printed in 1982, chose the levels of a quantiser by alternating two steps: put each level at the centre of mass of its interval, then put each boundary midway between neighbouring levels, and neither step raises the noise (F-S1-103). That is this loop in one dimension. [src: src-lloyd-1982]

## In numbers

Points (0, 0), (0, 1), (1, 0), (9, 9), (9, 10), (10, 9) with k = 2 end at centres (1/3, 1/3) and (28/3, 28/3), and `J = 2 × (2/9 + 5/9 + 5/9) = 2.6667` (DR-L4b-008). Seed 2 starts with both flags in one group: J after the first round is 234.25, after the second 2.6667, and it never rises.

## In code

Uses: `NearestNeighbour`, `ExpectationLinear`, `SeededRandomness`

```java
package atlas;

/** Find k groups without labels: assign, move, repeat. */
public class KMeans {
    /** The k centres after `rounds` rounds, started from k
     *  distinct points picked by the seed. Each round puts every
     *  point with its closest centre, then moves each centre to
     *  the mean of its points. cost[r] is the total squared
     *  distance after round r (pass an array of `rounds`). */
    public static double[][] kMeans(double[][] x, int k, int rounds,
            long seed, double[] cost) {
        int n = x.length, d = x[0].length;
        if (k < 1 || k > n) {
            throw new IllegalArgumentException("need 1 <= k <= n");
        }
        SeededRandomness r = new SeededRandomness(seed);
        double[][] c = new double[k][];
        boolean[] used = new boolean[n];
        for (int j = 0; j < k; j++) {
            int i;
            do {
                i = (int) (r.nextDouble() * n);
            } while (used[i]);
            used[i] = true;
            c[j] = x[i].clone();
        }
        int[] group = new int[n];
        for (int round = 0; round < rounds; round++) {
            for (int i = 0; i < n; i++) {
                group[i] = NearestNeighbour.nearestByDistance(c, x[i]);
            }
            for (int j = 0; j < k; j++) {
                int count = 0;
                for (int i = 0; i < n; i++) {
                    count += group[i] == j ? 1 : 0;
                }
                if (count == 0) {
                    continue;                // an empty group keeps its centre
                }
                double[][] chance = new double[1][n];
                for (int i = 0; i < n; i++) {
                    chance[0][i] = group[i] == j ? 1.0 / count : 0;
                }
                for (int a = 0; a < d; a++) {
                    double[][] value = new double[1][n];
                    for (int i = 0; i < n; i++) {
                        value[0][i] = x[i][a];
                    }
                    c[j][a] = ExpectationLinear.mean(chance, value);
                }
            }
            if (cost != null) {
                cost[round] = totalCost(x, c);
            }
        }
        return c;
    }

    /** Σ over points of the squared distance to the closest centre. */
    public static double totalCost(double[][] x, double[][] c) {
        double sum = 0;
        for (double[] p : x) {
            sum += NearestNeighbour.squaredDistance(p, c[NearestNeighbour.nearestByDistance(c, p)]);
        }
        return sum;
    }
}
```

## On the shelf

PyTorch has no k-means function: write it with `torch.cdist` for the distances, `argmin` for the groups and a mean per group. NumPy has none either.

## Referee

none: cited
