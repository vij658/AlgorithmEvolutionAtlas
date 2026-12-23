<!-- V2 · 2026-12-23 16:03 CST -->
# B-gradient-clipping · Gradient clipping

Layer 3 · level 5 · keep or derive: DERIVE

## The pressure

Minibatch SGD trusts that the slope of a batch is roughly right. A batch with one wild row, or a spot where the loss rises like a cliff, gives a slope hundreds of times longer than usual. One step of η times that slope throws the knobs far away, where the loss is huge and the next slope is wilder still.

## The block

**Picture.** A dog on a leash may pull in any direction it likes, but never further than the leash. Clipping is the leash: the direction of the slope is kept, its length is capped.

**Rule.** `if ‖g‖ > c then g ← g · c / ‖g‖`

- `‖g‖ = √(g·g)`: one length over all the knobs together (A-dot-product)
- c: the cap, a hyperparameter
- the step `η g` is then never longer than `η c`

**Cost.** One dot product of n entries to get the length, and n multiplications when the slope is clipped.

**Breaks when.** The cap is below the usual slope length, so nearly every step is clipped and the model takes fixed-length steps; a program can count the share of clipped steps. Or the slope holds an infinity or a NaN, which no rescaling repairs.

**Unlocks.** none yet in this tree.

## Logic, Fact and Story

**Logic** Multiplying a vector by a positive number k keeps its direction and multiplies its length by k, so `k = c / ‖g‖` gives length exactly c. The clipped step still goes downhill: its dot product with g is `(c / ‖g‖) ‖g‖² > 0`. The price is bias: when large slopes are cut, the average clipped slope is no longer the true slope of minibatch SGD. Capping each entry on its own would also bound the step, but it turns the direction; capping the total length does not.

**Fact** none.

**Story** [label: documented] In November 2012 Pascanu, Mikolov and Bengio analysed why recurrent networks so often had slopes that vanished or exploded. For the explosions they proposed rescaling the gradient whenever its norm passes a threshold. [src: src-clipping-2012]

## In numbers

The slope (30, 40) has length 50 (DR-L3c-005), ten times a cap of 5. Clipping multiplies it by 5/50: the first entry becomes 3 (DR-L3c-006), the second 4, and the direction is unchanged.

## In code

`clipped` wraps any batch slope, so the clipped version goes straight into `MinibatchSgd.minibatchSgd`.

Uses: `DotProduct`, `MinibatchSgd`

```java
package atlas;

/** Cap the length of the gradient; keep its direction. */
public class GradientClipping {
    /** g unchanged if its length is at most maxNorm; otherwise
     *  g shrunk to length maxNorm, pointing the same way. */
    public static double[] gradientClipping(
            double[] g, double maxNorm) {
        double n = DotProduct.norm(g);
        double[] out = g.clone();
        if (n > maxNorm) {
            double k = maxNorm / n;
            for (int i = 0; i < out.length; i++) {
                out[i] *= k;
            }
        }
        return out;
    }

    /** The same batch slope, clipped: hand it to minibatch SGD
     *  in place of the plain one. */
    public static MinibatchSgd.BatchGradient clipped(
            MinibatchSgd.BatchGradient slope, double maxNorm) {
        return (knobs, x, y) ->
                gradientClipping(slope.at(knobs, x, y), maxNorm);
    }
}
```

## On the shelf

PyTorch: `torch.nn.utils.clip_grad_norm_(parameters, max_norm)`, one length over all the parameters together, changing the slopes in place.

## Referee

`BkGradientClipping`: each clipped entry against a 34-digit decimal model of g · c / ‖g‖; short slopes returned bit for bit; signs kept and still downhill; (30, 40) to (3, 4); a per-entry cap turns the direction, the length cap does not; no SGD step longer than η c; the share clipped matches theory; infinities stay unrepaired.
