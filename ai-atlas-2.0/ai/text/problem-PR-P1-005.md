<!-- V1 · 2026-12-23 15:15 CST -->
# PR-P1-005 · One mistyped target drags the line

## The ask

In the layer's four points, (1, 2), (2, 3), (3, 5) and (4, 6), one target was typed as 16 instead of 6. What does the best line do? How do you spot the bad row, and what should change?

## The walk

- B-mean-squared-error squares each miss, so one large miss counts far more than several small ones.
- B-closed-form-line refits the line on the damaged data.
- B-best-constant gives the baseline and explains why the mean, and so the line, follows the outlier.

## The answer

**What happens to the score.** The old line y = x + 1 had error 0.5 on the clean points (DR-L1-012). With the typo the same line scores 30.5 (DR-L1-013), and the one bad point makes about 99 percent of that error (DR-L1-014): its miss of 11 squares to 121 of the 122 squared units.

**What happens to the line.** Refit by the formula. The average target rises from 4 to 6.5, the slope jumps from 1.4 to 4.4 (DR-P1-007) and the shift falls from 0.5 to −4.5 (DR-P1-008). At x = 1 the new line predicts about −0.1 (DR-P1-009), while the clean target there is 2. One bad row bent the line away from the three good ones, because the squared score would rather miss three points a little than one point a lot.

**How to spot it.** Look at the misses one by one, not only their average. A single miss far larger than the rest, carrying almost all of the error, is a row to check before it is a pattern to learn.

**What to change.** In order:

1. Fix or drop the row if the source shows it was a typo.
2. If such rows are real and cannot be checked, score with absolute error. Its best constant is the median, which one wild number cannot drag (DR-L1-017, DR-L1-018).
3. Never only report the average error. Report how much of it comes from the worst few rows.
