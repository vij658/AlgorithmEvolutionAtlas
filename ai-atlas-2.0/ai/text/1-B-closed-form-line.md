<!-- V2 · 2026-12-23 15:20 CST -->
# B-closed-form-line · Best line in closed form

Layer 1 · level 4 · keep or derive: DERIVE

## The pressure

Walking downhill creeps toward the best line, and from inside the walk it is hard to tell how far off you still are. For a line there is no need to walk: the best knobs can be written down.

## The block

**Picture.** The best line passes through the middle point: average x, average y. Its tilt says how much y moves with x, compared with how much x moves at all.

**Rule.**

- `w = Σ (x_i − x̄)(y_i − ȳ) / Σ (x_i − x̄)²`
- `b = ȳ − w x̄`

Here `x̄` and `ȳ` are the averages of the x values and the y values.

**Cost.** A few passes over the m points.

**Breaks when.** Every x is the same: the divisor is 0, and no slope is better than another.

**Unlocks.** B-least-squares.

## Logic, Fact and Story

**Logic** First hold w still. Each miss is `b − (y_i − w x_i)`, so b is a constant guessing the numbers `y_i − w x_i`. By B-best-constant the best b is their average: `b = ȳ − w x̄`. Put it back: each miss becomes `w (x_i − x̄) − (y_i − ȳ)`. Only w is left. At the bottom the slope is 0 (A-gradient), so `(2/m) Σ (x_i − x̄)(w (x_i − x̄) − (y_i − ȳ)) = 0`. Solve for w.

**Fact** none.

**Story** [label: documented] In 1805 Legendre had more equations than unknowns, as astronomers do, so no choice removed every error. He made the sum of squared errors as small as possible by writing one equation of minimum for each unknown, then solving them. [src: src-legendre-1805]

## In numbers

For the four points `x̄ = 2.5` and `ȳ = 4`. Then `w = 1.4` (DR-L1-023) and `b = 4 − 1.4 · 2.5 = 0.5` (DR-L1-024). The error of this line is 0.05 (DR-L1-025). No line does better, and the flat line scored 2.5.

## In code

Uses: `BestConstant`

```java
package atlas;

/** The best line through points, solved in one go. */
public class ClosedFormLine {
    /** {w, b}: the slope and shift with the smallest error. */
    public static double[] closedFormLine(
            double[] x, double[] y) {
        if (x.length != y.length) {
            throw new IllegalArgumentException("lengths differ");
        }
        double meanX = BestConstant.bestConstant(x);
        double meanY = BestConstant.bestConstant(y);
        double up = 0;
        double down = 0;
        boolean oneX = true;
        for (int i = 0; i < x.length; i++) {
            up += (x[i] - meanX) * (y[i] - meanY);
            down += (x[i] - meanX) * (x[i] - meanX);
            oneX &= x[i] == x[0];
        }
        if (oneX) {
            throw new IllegalArgumentException("only one x");
        }
        double w = up / down;
        return new double[] {w, meanY - w * meanX};
    }
}
```

## On the shelf

NumPy: `numpy.polynomial.Polynomial.fit(x, y, 1).convert()`, or `numpy.polyfit(x, y, 1)`.

## Referee

`BkClosedFormLine`: w and b against exact fractions within a derived rounding bound; the slopes of the score are flat there and every nearby line costs more, by exactly the average of its squared shift; the line passes through the averages; one x is refused; the worked numbers.
