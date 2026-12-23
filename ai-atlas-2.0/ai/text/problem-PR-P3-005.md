<!-- V1 · 2026-12-23 16:14 CST -->
# PR-P3-005 · One mistyped row throws the knobs away

## The ask

Two hundred rows follow y = 3x + 1 with a little noise, for x between −1 and 1. One row was typed wrong: its x is 1 and its y is 1000 instead of about 4. Fit the slope and the shift by minibatch steps of four rows at step 0.1 for 500 steps. Show what one batch holding the bad row does to the knobs, how often such a batch comes, and what capping the length of the slope at 5 changes, over 100 runs.

## The walk

- B-minibatch-sgd draws the batches and takes the steps.
- B-gradient-clipping caps the length of each batch's slope at 5 and keeps its direction; its `clipped` method wraps any batch slope, so the walk itself is unchanged.

## The answer

Put the knobs on the true line, (3, 1). The bad row misses by 3 + 1 − 1000 = −996. Its share of a batch of four gives a slope of 2 · 996 / 4 in both knobs, since its x is 1, and a slope of length √2 · 498, about 704 (DR-P3-022). At step 0.1 that throws the knobs about 70 units away (DR-P3-023), from a line whose knobs are 3 and 1. The good rows then need many steps to drag them back.

Such a batch is not rare. The chance that four draws include one given row of 200 is about 2 percent (DR-P3-025), so in 500 steps it comes about ten times (DR-P3-026). The class counts the runs that end more than 1 away from (3, 1): about two thirds of them without the cap, because the last hit often came too late to be undone, and its worst run ends dozens of units away.

With the cap at 5, the longest jump is 0.1 · 5 = 0.5 (DR-P3-024), whatever the row says. Good batches near the answer have slopes far shorter than 5 and pass through untouched. The class finds no capped run ending more than 1 away, and the worst ends about half a unit off: the bad row still pulls, but only as hard as any other batch can.

The cap does not fix the data. It bounds what one batch can do, which is the guarantee a long training run needs: millions of batches, and one strange one should not undo a week of steps. The mistyped row should still be found and removed.

Keep in memory: clip the length, keep the direction.

```java
import atlas.*;

/** PR-P3-005: one mistyped row, with and without a cap on the slope. */
public class OneBadRow {
    public static void main(String[] args) {
        int n = 200;
        double[][] x = new double[n][1];
        double[] y = new double[n];
        SeededRandomness r = new SeededRandomness(5);
        for (int i = 0; i < n; i++) {
            x[i][0] = 2 * r.nextDouble() - 1;
            y[i] = 3 * x[i][0] + 1 + 0.1 * (2 * r.nextDouble() - 1);
        }
        x[0][0] = 1;
        y[0] = 1000; // the row someone typed wrong
        MinibatchSgd.BatchGradient plain = (k, xs, ys) -> {
            double[] g = new double[2];
            for (int i = 0; i < ys.length; i++) {
                double miss = k[0] * xs[i][0] + k[1] - ys[i];
                g[0] += 2 * miss * xs[i][0] / ys.length;
                g[1] += 2 * miss / ys.length;
            }
            return g;
        };
        MinibatchSgd.BatchGradient capped = GradientClipping.clipped(plain, 5);
        int runs = 100, farPlain = 0, farCapped = 0;
        double worstPlain = 0, worstCapped = 0;
        for (int s = 0; s < runs; s++) {
            double[] a = MinibatchSgd.minibatchSgd(plain, x, y, new double[2], 0.1, 4, 500, s);
            double[] b = MinibatchSgd.minibatchSgd(capped, x, y, new double[2], 0.1, 4, 500, s);
            double ea = Math.hypot(a[0] - 3, a[1] - 1);
            double eb = Math.hypot(b[0] - 3, b[1] - 1);
            worstPlain = Math.max(worstPlain, ea);
            worstCapped = Math.max(worstCapped, eb);
            farPlain += ea > 1 ? 1 : 0;
            farCapped += eb > 1 ? 1 : 0;
        }
        System.out.println("runs ending more than 1 from (3, 1): plain "
                + farPlain + ", capped " + farCapped + " of " + runs);
        System.out.println("worst end distance: plain " + worstPlain
                + ", capped " + worstCapped);
        // the bad row alone in a batch of four, with the knobs at (3, 1)
        double[] spike = {2 * 996.0 / 4, 2 * 996.0 / 4};
        System.out.println("a spike of length " + DotProduct.norm(spike)
                + " capped to " + DotProduct.norm(GradientClipping.gradientClipping(spike, 5)));
    }
}
```

Uses: `MinibatchSgd`, `GradientClipping`.
