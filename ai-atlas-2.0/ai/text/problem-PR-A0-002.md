<!-- V1 · 2026-12-23 15:15 CST -->
# PR-A0-002 · The mean minimises squared error

## The ask

Among all constants c, which one gives the smallest mean squared error over a list of numbers y_1 to y_m? Show that it is their mean ȳ, and that the error it leaves is their variance.

## The walk

The answer "always say c" is a model with no inputs: B-mean-squared-error scores it as `L(c) = (1/m) Σ (c − y_i)²`. B-best-constant names the result. One trick does all the work: write each miss as the gap to the mean plus a fixed amount.

## The answer

Write `c − y_i = (c − ȳ) + (ȳ − y_i)` and square it:

`(c − y_i)² = (c − ȳ)² + 2 (c − ȳ)(ȳ − y_i) + (ȳ − y_i)²`

Average over the m numbers. The middle term is `2 (c − ȳ) · (1/m) Σ (ȳ − y_i)`, and the misses from the mean sum to zero, so it vanishes. What is left:

`L(c) = (c − ȳ)² + (1/m) Σ (y_i − ȳ)² = (c − ȳ)² + Var(y)`

The second part does not depend on c. The first is a square, so it is never below zero, and it is zero only at `c = ȳ`. So the mean is the best constant, and the error it leaves is the variance.

Check it on the layer's targets 2, 3, 5 and 6, whose mean is 4. Always answering 4 scores 2.5 (DR-L1-015). Always answering 5 scores 3.5 (DR-L1-016): the variance 2.5 plus `(5 − 4)² = 1`, exactly as the formula says.

The answer depends on the score. Under absolute error the best constant is the median instead. For the numbers 1, 1, 1 and 9 the median 1 scores 2 (DR-L1-017) and the mean 3 scores 3 (DR-L1-018).

Keep: under squared error the best constant is the mean, and its error is the variance. Every model in this atlas is first compared with this number.
