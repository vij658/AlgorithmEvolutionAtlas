<!-- V1 · 2026-12-23 15:44 CST -->
# PR-P2-008 · A line or a curve? Ask the held-out points

## The ask

On the four points (1, 2), (2, 3), (3, 5), (4, 6), compare three models by leave-one-out error: a constant, a line, and a curve with the columns x and x². Each point in turn is held out, the model is fitted to the other three, and its squared miss on the held-out point is averaged. Which model wins, and what does the training error say?

## The walk

- B-cross-validation with four folds of one point each: leave-one-out.
- B-least-squares fits the line or the curve to the three training points.
- B-overfitting-regularisation: the capacity, here the number of columns, is chosen by held-out error, not by training error.

## The answer

The constant, the mean of the other three, has a leave-one-out error of about 4.44 (DR-L2a-004).

The line fitted to three points misses the held-out one by a squared 0.111, 0.184, 0.184 and 0.111 for the points 1 to 4 (DR-P2-055 to DR-P2-058). Their mean is about 0.147 (DR-P2-059).

The curve through any three of the points passes through them exactly, so its training error on those three is 0. Carried to the fourth it misses by a squared 4, 0.444, 0.444 and 4 (DR-P2-061, DR-P2-062, DR-P2-063, DR-L2a-049). The end points are the worst, because the curve must extrapolate there. The mean is about 2.22 (DR-P2-064), fifteen times the line's.

The line wins. The training error would not have said so: fitted to all four points, the best curve has a quadratic part of exactly 0 (DR-P2-060), so its training error is the line's 0.05 (DR-L1-025). The extra column buys nothing on the rows it saw, and costs a lot on a row it did not. Adding a column can never raise the training error; only the held-out error can show the cost.

Leave-one-out uses every point for testing and three of four for training, which suits tiny data. With many rows, 5 or 10 folds give nearly the same answer for a fraction of the fits.

The class prints the two leave-one-out errors and, with all four points as training rows twice over, the training error of both models.

```java
import atlas.*;
import java.util.Arrays;

/** PR-P2-008: a line or a curve? Ask the held-out points. */
public class DegreeByLeaveOneOut {
    public static void main(String[] args) {
        double[][] x = {{1, 1}, {2, 4}, {3, 9}, {4, 16}};
        double[] y = {2, 3, 5, 6};
        for (int k = 1; k <= 2; k++) {
            final int cols = k;
            double loo = CrossValidation.crossValidation(4, 4, 1,
                    (train, held) -> {
                        double[][] xt = new double[train.length][];
                        double[] yt = new double[train.length];
                        for (int i = 0; i < train.length; i++) {
                            xt[i] = Arrays.copyOf(x[train[i]], cols);
                            yt[i] = y[train[i]];
                        }
                        double[] t = LeastSquares.leastSquares(xt, yt);
                        double[][] xh = {Arrays.copyOf(x[held[0]], cols)};
                        return MeanSquaredError.meanSquaredError(
                                Arrays.copyOf(t, cols), t[cols], xh,
                                new double[] {y[held[0]]});
                    });
            System.out.println(cols + " column(s): leave-one-out " + loo);
        }
        int[] all = {0, 1, 2, 3};
        double[][] e = OverfittingRegularisation.errors(x, y, all, all);
        System.out.println("training errors " + Arrays.deepToString(e));
    }
}
```

Uses: `CrossValidation`, `LeastSquares`, `MeanSquaredError`, `OverfittingRegularisation`.
