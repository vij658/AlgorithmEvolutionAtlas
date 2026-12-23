<!-- V1 · 2026-12-23 15:15 CST -->
# PR-P1-006 · Training blew up after a change of units

## The ask

A training loop fits a line to distances and times. It worked with distances in kilometres. A new data feed logs distances in metres, and with the same step the loop now stops at once with "error rose". Nothing else changed. Explain why, and fix it.

## The walk

- B-curvature: how sharply the error bends in each knob sets the largest safe step.
- B-gradient-descent: each step multiplies the distance to the best knobs by `|1 − η c|`, so a step above 2/c runs away (PR-P1-003).
- B-training-loop: the loop that stops when the error rises.

## The answer

For a line under squared error the bend in w is `2 · (average of x²)`. On the layer's four points that is 15 (DR-P1-010). Write every x a thousand times larger and x² grows a million times, so the bend becomes 15,000,000 (DR-P1-011).

The step limit for both knobs together is set by the sharpest bend. On the original points it is about 0.12 (DR-L1-033). With x a thousand times larger it falls to about 1.3e−7 (DR-P1-012), close to 2 divided by the new bend. The limit shrank almost a millionfold, so a step that was safe before overshoots at once and the error rises.

Two fixes, best first:

1. **Put the inputs back on a common scale.** Convert to kilometres, or subtract the average and divide by the spread. Then one step size works again.
2. **Shrink the step.** It works for this one input, but when inputs differ in scale the step must suit the sharpest one, and the flat directions then crawl. The knob in the gentle direction, here the shift, then moves by almost nothing per step.

Keep: rescaling an input by k rescales the bend by k², and the step limit by 1/k². Check the units of every input before blaming the step.
