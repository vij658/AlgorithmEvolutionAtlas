<!-- V1 · 2026-12-23 16:23 CST -->
# B-online-learning-regret · Online learning and regret

Layer 8 · level 4 · keep or derive: KEEP

## The pressure

Every rate so far assumes one fixed loss. When examples arrive one at a time and the next one may be picked to hurt you, there is no fixed best point to converge to, and "error after k steps" means nothing.

## The block

**Picture.** A forecaster who must say a number each morning before the weather is known. Afterwards she compares her total miss with the best single number she could have said every day, knowing the whole season.

**Rule.**

- each round t: play `x_t`, then see a convex loss `ℓ_t`
- regret after T rounds: `Σ ℓ_t(x_t) − min over fixed x of Σ ℓ_t(x)`
- online projected gradient (B-projected-gradient) with step `η_t = D/(G√t)`: regret ≤ `(3/2) G D √T`, where D is the width of the allowed set and G the largest slope
- so regret per round falls like `1/√T`: on average the learner does as well as the best fixed choice

**Cost.** One slope and one projection per round; no memory of the past beyond `x_t`.

**Breaks when.** The losses are not convex, or their slopes are unbounded (G infinite), or the step does not shrink; then regret can grow in proportion to T.

**Unlocks.** B-multiplicative-weights.

## Logic, Fact and Story

**Logic** Let x* be the best fixed point. Convexity gives `ℓ_t(x_t) − ℓ_t(x*) ≤ g_t·(x_t − x*)`. Projection does not increase distance, so `‖x_{t+1} − x*‖² ≤ ‖x_t − x*‖² − 2η_t g_t·(x_t − x*) + η_t² G²`. Solve for `g_t·(x_t − x*)`, add over t, and the distance terms telescope to at most `D²/(2η_T)`, while the rest is at most `(G²/2) Σ η_t`. With `η_t = D/(G√t)` and `Σ 1/√t ≤ 2√T` this is `(1/2 + 1) G D √T`.

**Fact** F-S2-045 (as of 2026-12-23): Zinkevich's 2003 report set out online convex programming, where a learner picks a point before each convex cost is shown, and proved that projected gradient steps keep regret growing like the square root of time.

**Story** [label: documented] In 2003 Zinkevich framed learning as a repeated game against an unknown, even hostile, sequence of convex costs, and showed that the humble projected gradient step already keeps regret to the square root of time. [src: src-online-convex-2003]

## In numbers

With losses `(x − z_t)²` on [0, 1], `G = 2` and `D = 1`: the guarantee for 100 rounds is 30 (DR-L8-017). After 10000 rounds it is 0.03 per round (DR-L8-018). On targets that switch between 0 and 1 the program's regret stays well under both.

## In code

`onlineLearningRegret` plays the rounds and returns the learner's total, the best fixed total and their difference.

Uses: `ProjectedGradient`

```java
package atlas;

/** Play one point, then see the loss: compare the total with
 *  the best single point chosen in hindsight. */
public class OnlineLearningRegret {
    /** Online projected gradient on [lo, hi] against the losses
     *  (x - z[t])², one per round, with step eta0/sqrt(t+1).
     *  Returns {learner's total loss, best fixed total, regret}. */
    public static double[] onlineLearningRegret(
            double[] z, double lo, double hi, double eta0) {
        double[] x = {lo};
        double total = 0;
        double sum = 0;
        for (int t = 0; t < z.length; t++) {
            double d = x[0] - z[t];
            total += d * d;
            sum += z[t];
            double[] g = {2 * d};
            double eta = eta0 / Math.sqrt(t + 1);
            x = ProjectedGradient.box(
                    new double[] {x[0] - eta * g[0]},
                    new double[] {lo}, new double[] {hi});
        }
        double best = ProjectedGradient.box(
                new double[] {sum / z.length},
                new double[] {lo}, new double[] {hi})[0];
        double bestTotal = 0;
        for (double v : z) {
            bestTotal += (best - v) * (best - v);
        }
        return new double[] {total, bestTotal, total - bestTotal};
    }

    /** The guarantee for step D/(G·sqrt(t)): regret ≤
     *  (3/2)·G·D·sqrt(T), with D the width of the allowed set
     *  and G the largest slope. */
    public static double bound(double g, double d, int rounds) {
        return 1.5 * g * d * Math.sqrt(rounds);
    }

    /** A hard sequence for a learner that chases the last
     *  round: targets at the two ends in turn. */
    public static double[] alternating(int rounds, double lo, double hi) {
        double[] z = new double[rounds];
        for (int t = 0; t < rounds; t++) {
            z[t] = t % 2 == 0 ? hi : lo;
        }
        return z;
    }
}
```

## On the shelf

No NumPy or PyTorch name; a training loop over a stream with a shrinking learning rate is the same algorithm, and regret is how such streams are judged.

## Referee

none: cited
