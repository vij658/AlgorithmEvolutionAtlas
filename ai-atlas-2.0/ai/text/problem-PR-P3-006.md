<!-- V1 · 2026-12-23 16:14 CST -->
# PR-P3-006 · When to stop, and how big a step

## The ask

Sixty points follow sin(3x) plus noise, for x between −1 and 1. Lift each x to its powers up to 12 and fit a line in those twelve features by minibatch steps of five rows, 50 steps an epoch, for up to 300 epochs. Hold out 20 rows for validation and 20 for test. Stop when the validation loss has not improved for 10 epochs. Then choose the step size by 12 random trials between 0.001 and 0.5 on a log scale, each scored by its best validation loss.

## The walk

- B-feature-maps lifts each x to x, x², ..., x¹², so a line in those features is a curve in x.
- B-train-val-test splits the rows once: train for the steps, validation for every choice, test kept for one final score.
- B-early-stopping watches the validation loss after each epoch and stops after 10 epochs with no new best, keeping the best.
- B-hyperparameter-search draws step sizes at random on a log scale and keeps the one with the lowest validation loss.

## The answer

With step 0.1 the class finds the best validation loss at epoch 18 and no better one in the next 10, so training stops at epoch 18 + 10 = 28 (DR-P3-027). That leaves about 91 percent of the 300-epoch budget unspent (DR-P3-028). It is not only cheaper: the class prints the validation loss after all 300 epochs, and it is worse than at epoch 18. Twelve powers of x on 20 training rows can chase the noise, and given time the steps do.

The step size cannot be learned by the slope, so it is searched. A grid of 4 values for each of 3 such knobs would need 4³ = 64 trials (DR-P3-029), and the count grows as a power of the knobs. Random trials grow with the target instead: 59 trials give a 95 percent chance of at least one landing in the best 5 percent of settings, however many knobs there are (DR-P3-030). Here one knob and 12 trials give about a 72 percent chance at the best tenth (DR-P3-031). The log scale matters because steps of 0.001 and 0.01 differ as much in effect as 0.01 and 0.1.

Every choice here, the epoch and the step, was made on the validation rows. That is why the test rows must stay out: the validation loss of the winner is now slightly too hopeful, since it was the best of 12 tries. Only a score on rows that chose nothing says how the fit will do on new points.

Keep in memory: stop at the turn of the validation loss; search on a log scale; score the winner once on test.

```java
import atlas.*;

/** PR-P3-006: stop at the turn of the validation loss, and pick the
 *  step size by random search on the validation rows. */
public class WhenToStopAndHowFast {
    static final int N = 60, DEGREE = 12, PATIENCE = 10, BUDGET = 300;
    static double[][] phi = new double[N][];
    static double[] y = new double[N];
    static int[][] split = TrainValTest.trainValTest(N, 20, 20, 3);

    static double[][] rowsOf(int[] idx) {
        double[][] out = new double[idx.length][];
        for (int i = 0; i < idx.length; i++) {
            out[i] = phi[idx[i]];
        }
        return out;
    }

    static double[] targetsOf(int[] idx) {
        double[] out = new double[idx.length];
        for (int i = 0; i < idx.length; i++) {
            out[i] = y[idx[i]];
        }
        return out;
    }

    /** Mean squared miss of a line in the lifted features; knobs end with the shift. */
    static double loss(double[] k, double[][] xs, double[] ys) {
        double sum = 0;
        for (int i = 0; i < ys.length; i++) {
            double p = k[k.length - 1];
            for (int j = 0; j < xs[i].length; j++) {
                p += k[j] * xs[i][j];
            }
            sum += (p - ys[i]) * (p - ys[i]) / ys.length;
        }
        return sum;
    }

    static MinibatchSgd.BatchGradient slope = (k, xs, ys) -> {
        double[] g = new double[k.length];
        for (int i = 0; i < ys.length; i++) {
            double p = k[k.length - 1];
            for (int j = 0; j < xs[i].length; j++) {
                p += k[j] * xs[i][j];
            }
            double miss = 2 * (p - ys[i]) / ys.length;
            for (int j = 0; j < xs[i].length; j++) {
                g[j] += miss * xs[i][j];
            }
            g[k.length - 1] += miss;
        }
        return g;
    };

    /** The validation loss after each epoch of 50 minibatch steps. */
    static double[] curve(double eta) {
        double[][] xt = rowsOf(split[0]), xv = rowsOf(split[1]);
        double[] yt = targetsOf(split[0]), yv = targetsOf(split[1]);
        double[] knobs = new double[DEGREE + 1];
        double[] val = new double[BUDGET];
        for (int e = 0; e < BUDGET; e++) {
            knobs = MinibatchSgd.minibatchSgd(slope, xt, yt, knobs, eta, 5, 50, e);
            val[e] = loss(knobs, xv, yv);
        }
        return val;
    }

    public static void main(String[] args) {
        SeededRandomness r = new SeededRandomness(9);
        for (int i = 0; i < N; i++) {
            double x = 2 * r.nextDouble() - 1;
            phi[i] = FeatureMaps.featureMaps(new double[] {x}, DEGREE);
            y[i] = Math.sin(3 * x) + 0.3 * (2 * r.nextDouble() - 1);
        }
        double[] val = curve(0.1);
        int[] stop = EarlyStopping.earlyStopping(val, PATIENCE);
        System.out.printf("step 0.1: best epoch %d, stopped at %d of %d; "
                + "validation %.4f at best, %.4f at epoch %d%n", stop[1], stop[0],
                BUDGET, val[stop[1] - 1], val[BUDGET - 1], BUDGET);
        HyperparameterSearch.Score score = s -> {
            double[] v = curve(s[0]);
            return v[EarlyStopping.earlyStopping(v, PATIENCE)[1] - 1];
        };
        double[] best = HyperparameterSearch.hyperparameterSearch(score,
                new double[] {0.001}, new double[] {0.5}, new boolean[] {true}, 12, 4);
        System.out.printf("random search, 12 trials on a log scale: step %.4f, "
                + "validation %.4f%n", best[0], best[1]);
        System.out.println("a grid of 4 values for each of 3 knobs: "
                + HyperparameterSearch.gridTrials(4, 3) + " trials");
    }
}
```

Uses: `TrainValTest`, `FeatureMaps`, `MinibatchSgd`, `EarlyStopping`, `HyperparameterSearch`.
