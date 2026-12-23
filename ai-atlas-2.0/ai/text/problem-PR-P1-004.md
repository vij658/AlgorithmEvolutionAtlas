<!-- V1 · 2026-12-23 15:15 CST -->
# PR-P1-004 · The best line runs through the averages

## The ask

Set both slopes of the squared error of a line to zero. Show that the best shift puts the line through the point (x̄, ȳ), the average x and the average y, and that the misses of the best line then average to zero.

## The walk

- B-squared-error-gradient gives the two slopes of `L(w, b) = (1/m) Σ (w x_i + b − y_i)²`.
- B-best-constant: with w held still, b is a constant guessing the numbers `y_i − w x_i`.
- B-closed-form-line is where the two equations lead.

## The answer

The slope in b is `(2/m) Σ (w x_i + b − y_i)`. Set it to zero and divide by 2:

`(1/m) Σ (w x_i + b − y_i) = 0`, which is `w x̄ + b − ȳ = 0`, so `b = ȳ − w x̄`.

Read it two ways. First, the average miss is zero: this is what the equation says before it is rearranged. Second, at x = x̄ the line predicts `w x̄ + ȳ − w x̄ = ȳ`, so it runs through the point of the two averages, whatever w is.

Put this b into the slope in w, `(2/m) Σ (w x_i + b − y_i) x_i = 0`. Each miss becomes `w (x_i − x̄) − (y_i − ȳ)`, and solving gives the closed-form slope `w = Σ (x_i − x̄)(y_i − ȳ) / Σ (x_i − x̄)²`.

On the layer's four points the averages are 2.5 and 4, the slope comes out 1.4 (DR-L1-023) and the shift 0.5 (DR-L1-024). The misses of that line average to zero up to rounding (DR-P1-006).

Keep the picture, not the algebra: the best line pivots on the middle point, and its tilt compares how x and y move together with how much x moves at all.
