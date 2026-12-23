<!-- V1 · 2026-12-23 15:15 CST -->
# PR-P1-001 · Why a line needs a shift

## The ask

Take the layer's four points, (1, 2), (2, 3), (3, 5) and (4, 6). Fit them with a line held through zero, `y = w x`, with no shift. Find its best weight and compare its error with the best line that has a shift.

## The walk

- B-linear-model with b fixed at 0 leaves one knob, w.
- B-squared-error-gradient gives the slope of the error in w; at the best w that slope is zero.
- B-closed-form-line gives the line with both knobs, for comparison.

## The answer

With b = 0 the slope of the error in w is `(2/m) Σ (w x_i − y_i) x_i`. Set it to zero:

`w Σ x_i² = Σ x_i y_i`, so `w = Σ x_i y_i / Σ x_i²`

Written out: `(1·2 + 2·3 + 3·5 + 4·6) / (1 + 4 + 9 + 16) = 47 / 30`, about 1.567 (DR-P1-001). Its mean squared error is about 0.092 (DR-P1-002).

The best line with a shift has `w = 1.4` and `b = 0.5` (DR-L1-023, DR-L1-024) and error 0.05 (DR-L1-025). Dropping the shift nearly doubles the error. The line through zero has to tilt more steeply to reach the points, because it may not lift itself by 0.5.

The general lesson: a model without a shift assumes that zero input means zero output. Unless that is known to be true, keep the shift. It costs one number and lets the line pass through the point of the two averages, where the best line always runs (PR-P1-004).
