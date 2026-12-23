<!-- V1 · 2026-12-23 15:25 CST -->
# PR-A0-003 · Why attention scores are divided

## The ask

A query and a key each have d entries. All entries are independent, with mean zero and variance one. What is the variance of their dot product, and what follows for the softmax?

## The walk

B-scaled-dot-product takes the dot product of a query with each key, divides it, and turns the row of results into weights with a softmax. The question is what to divide by.

## The answer

The dot product is a sum of d terms `q_c · k_c`.

1. One term has mean `E[q_c] · E[k_c] = 0`, because the two are independent.
2. Its variance is `E[q_c² · k_c²] = E[q_c²] · E[k_c²] = 1 · 1 = 1`.
3. The d terms are independent of one another, so their variances add. The sum has variance d and standard deviation √d.

So the raw score spreads more as vectors get longer. At d = 64 the standard deviation is 8 (drill DR-P2-001). Dividing by √d brings the variance back to 1 at every width.

Why it matters: take two scores that differ by 8, one typical spread at this width. Unscaled, the softmax gives the larger one about 0.99966 of the weight (drill DR-L2a-002), so the average is nearly a single pick and small changes to the scores barely move it. Divided by 8, the gap is 1 and the larger one gets about 0.731 (drill DR-L2a-003), which still leaves the other a say.

The result rests on the assumption in the ask. Trained queries and keys need not have independent unit entries. The division then sets a sensible starting scale and is not a guarantee about every later step.
