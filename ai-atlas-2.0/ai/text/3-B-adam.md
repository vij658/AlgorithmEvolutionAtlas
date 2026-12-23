<!-- V2 · 2026-12-23 16:10 CST -->
# B-adam · The Adam optimiser

Layer 3 · level 6 · keep or derive: KEEP

## The pressure

Momentum still uses one η for every knob. When one knob's slope is about 1000 and another's about 0.001, a step small enough for the first barely moves the second, a millionfold apart. The layers of a deep network and its rare features differ in just this way.

## The block

**Picture.** Each knob gets its own gearbox. It remembers how hard it is usually pushed and divides by that, so every knob moves at a similar pace, while a running average keeps the direction steady.

**Rule.** For step t (from 1), with m and s starting at 0, for each knob:

- `m ← β1 m + (1 − β1) g`: the running average of the slope
- `s ← β2 s + (1 − β2) g²`: the running average of the squared slope
- `m̂ = m / (1 − β1^t)`, `ŝ = s / (1 − β2^t)`: undo the pull toward 0
- `w ← w − η m̂ / (√ŝ + ε)`

KEEP: the four lines and the reason for each.

**Cost.** Two more vectors as long as the knobs; a square root and a division per knob per step.

**Breaks when.** A penalty `λ w` added to the slope is divided by `√ŝ` too, so knobs with large slopes are barely held back; a program can compare the pull on two such knobs. Also the step does not shrink by itself as the slope shrinks, because each slope is divided by its own size, so the step still needs a schedule.

**Unlocks.** none yet in this tree.

## Logic, Fact and Story

**Logic** With m starting at 0 and a steady slope g, after t steps `m = (1 − β1)(1 + β1 + … + β1^(t−1)) g = (1 − β1^t) g`, so dividing by `1 − β1^t` gives back g exactly; the same holds for s. Multiply every slope of one knob by k > 0: m̂ grows by k and √ŝ by k, so the step does not change, ε aside. On the first step `m̂ = g` and `ŝ = g²`, so the step is `η g / (|g| + ε)`: about η long, in the direction of the slope's sign. The m line is the running average of B-momentum.

**Fact** F-S1-091 (as of 2026-12-23): Kingma and Ba described Adam as built on adaptive estimates of lower-order moments of the gradient and unchanged by a diagonal rescaling of the gradients. F-A0-015 (as of 2026-12-23): Loshchilov and Hutter report that an L2 term equals weight decay for plain gradient descent but not for Adam.

**Story** [label: documented] Diederik Kingma and Jimmy Ba first posted Adam in December 2014 and presented it at ICLR 2015, aiming it at large, noisy and sparse problems. [src: src-adam-2014]

## In numbers

From 0 with a steady slope and β1 = 0.9, the average after 10 steps is only 0.651 of the slope (DR-L3c-015); dividing by `1 − 0.9^10` restores all of it. With η = 0.01 and ε = 0.00000001, the first step of a knob with slope 1000 is 0.0099999999999 (DR-L3c-016) and of a knob with slope 0.001 is 0.0099999 (DR-L3c-017): the same size, though plain SGD would have stepped 10 and 0.00001.

## In code

`adam` is one step; `firstStep` shows the size of the very first move.

Uses: `Momentum`

```java
package atlas;

/** Momentum per knob, divided by each knob's own recent size. */
public class Adam {
    /** Step t (from 1) of Adam. m and s are the running averages
     *  of g and of g squared. Returns {new w, new m, new s}. */
    public static double[][] adam(
            double[] w, double[] m, double[] s, double[] g, int t,
            double eta, double b1, double b2, double eps) {
        double[] g2 = new double[g.length];
        for (int i = 0; i < g.length; i++) {
            g2[i] = g[i] * g[i];
        }
        double[] nm = Momentum.average(m, g, b1);
        double[] ns = Momentum.average(s, g2, b2);
        double c1 = 1 - Math.pow(b1, t);
        double c2 = 1 - Math.pow(b2, t);
        double[] nw = w.clone();
        for (int i = 0; i < w.length; i++) {
            double mHat = nm[i] / c1;
            double sHat = ns[i] / c2;
            nw[i] -= eta * mHat / (Math.sqrt(sHat) + eps);
        }
        return new double[][] {nw, nm, ns};
    }

    /** The first step from m = s = 0: eta·g/(|g| + eps) per knob,
     *  about eta in size whatever the size of g. */
    public static double[] firstStep(double[] g, double eta,
            double b1, double b2, double eps) {
        double[] z = new double[g.length];
        double[][] r = adam(z, z, z, g, 1, eta, b1, b2, eps);
        double[] step = new double[g.length];
        for (int i = 0; i < g.length; i++) {
            step[i] = -r[0][i];
        }
        return step;
    }
}
```

## On the shelf

PyTorch: `torch.optim.Adam`; with the decay of the knobs kept apart from the slope, `torch.optim.AdamW`.

## Referee

`BkAdam`: the four lines against a 34-digit decimal model; the bias correction restoring a steady slope; slopes scaled by powers of 2 leaving every step unchanged; 0.651 and both first steps; an L2 term pulling a knob with large slopes about 100000 times less.
