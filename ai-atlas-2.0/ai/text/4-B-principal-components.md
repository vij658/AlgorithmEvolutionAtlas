<!-- V1 · 2026-12-23 16:20 CST -->
# B-principal-components · Principal component analysis

Layer 4 · level 7 · keep or derive: DERIVE

## The pressure

Data with hundreds of columns is slow to search, hard to plot and easy to overfit. But the columns move together: height and arm span, the pixels of a smooth patch. B-low-rank-factorisation shows a table can be nearly rebuilt from few numbers; the question here is which few directions of the data carry its spread.

## The block

**Picture.** A cloud of points shaped like a cigar. Slide a stick through its middle along its length: that is the first component, and most of the spread lies along it. The second is the widest direction left at right angles to the first, and so on.

**Rule.** Centre the columns of X: (m × d). The first direction is the unit v that maximises the variance `‖Xv‖² / m`; it is the top right singular direction of the centred X, and that variance is `σ₁² / m`. Later directions do the same on what is left after removing the earlier ones.

**Cost.** Centring: m·d. Each direction by the power method: forming XᵀX once costs m·d² multiply-adds, then d² per round. Memory: d² for XᵀX.

**Breaks when.** Columns are in different units: the column with the largest numbers wins whatever it means, so scale first with B-feature-scaling. The spread lies on a curve, not a flat piece: straight directions need many components. A program can compare the directions found with and without scaling.

**Unlocks.** B-autoencoder.

## Logic, Fact and Story

**Logic** The variance of the data along a unit v is the mean of the squared projections, `(1/m) Σ (x_i·v)² = ‖Xv‖²/m`, and by B-low-rank-factorisation the largest value of `‖Xv‖` over unit v is σ₁, reached at the top right direction. Rebuilding each centred row from its r projections is a flat map of rank r, so its mean squared error is at least the variance left in the other directions, and the top r directions reach it. Hence the total variance splits into kept plus missed, with no remainder.

**Fact** none.

**Story** [label: independent] An encyclopedia entry says that in 1933 Hotelling, in the Journal of Educational Psychology, introduced principal components: uncorrelated combinations of the measured variables, each carrying less variation than the one before, found from the roots of the covariance matrix, and that he offered a power method to compute them (F-S1-105). [src: src-eom-hotelling]

## In numbers

Five points `t·(1, 2) + s·(2, −1)` with t = −2, −1, 0, 1, 2 and s = 0.1, −0.1, 0, −0.1, 0.1 give the rows (−1.8, −4.1), (−1.2, −1.9), (0, 0), (0.8, 2.1), (2.2, 3.9). The class finds the first direction (0.4472, 0.8944), which is (1, 2)/√5, with variance 10, and the second with variance 0.04. The first keeps `10 / 10.04 = 0.996` of the spread (DR-L4b-013). Scaled to unit columns first, the first direction turns into (0.7071, 0.7071).

## In code

Uses: `FeatureScaling`, `LowRankFactorisation`

```java
package atlas;

/** Keep the few directions along which the data varies most. */
public class PrincipalComponents {
    /** The rows of x minus the mean of each column. */
    public static double[][] centred(double[][] x) {
        double[] mean = FeatureScaling.fit(x)[0];
        double[][] c = new double[x.length][];
        for (int i = 0; i < x.length; i++) {
            c[i] = new double[x[i].length];
            for (int j = 0; j < x[i].length; j++) {
                c[i][j] = x[i][j] - mean[j];
            }
        }
        return c;
    }

    /** The first r principal directions of x, one unit row each,
     *  and in row r the variance along each (σ² / number of rows).
     *  Each direction is the top right direction of the centred
     *  data after the earlier directions are taken out. */
    public static double[][] principalComponents(double[][] x, int r,
            int rounds) {
        double[][] c = centred(x);
        int m = c.length, d = c[0].length;
        double[][] out = new double[r + 1][];
        out[r] = new double[r];
        for (int k = 0; k < r; k++) {
            double[] top = LowRankFactorisation.topDirection(c, rounds);
            double[] v = java.util.Arrays.copyOfRange(top, 1, d + 1);
            out[k] = v;
            out[r][k] = top[0] * top[0] / m;
            for (double[] row : c) {           // take this direction out
                double along = 0;
                for (int j = 0; j < d; j++) {
                    along += row[j] * v[j];
                }
                for (int j = 0; j < d; j++) {
                    row[j] -= along * v[j];
                }
            }
        }
        return out;
    }

    /** The variance of all columns together: Σ of squared
     *  entries of the centred data over the number of rows. */
    public static double totalVariance(double[][] x) {
        double[][] c = centred(x);
        double sum = 0;
        for (double[] row : c) {
            for (double v : row) {
                sum += v * v;
            }
        }
        return sum / c.length;
    }

    /** What r directions miss: total variance minus the kept
     *  variance. It is the mean squared error per row of the best
     *  rebuilding of x from r numbers by a flat map. */
    public static double droppedVariance(double[][] x, int r, int rounds) {
        double[] kept = principalComponents(x, r, rounds)[r];
        double sum = 0;
        for (double v : kept) {
            sum += v;
        }
        return totalVariance(x) - sum;
    }

    /** The same directions on standardised columns, for features
     *  measured in different units. */
    public static double[][] onScaledFeatures(double[][] x, int r, int rounds) {
        return principalComponents(FeatureScaling.featureScaling(x, FeatureScaling.fit(x)), r, rounds);
    }
}
```

## On the shelf

`torch.pca_lowrank` in PyTorch; in NumPy, `numpy.linalg.svd` of the centred data.

## Referee

none: cited
