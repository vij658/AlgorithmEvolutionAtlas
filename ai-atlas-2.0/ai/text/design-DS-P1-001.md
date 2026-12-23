<!-- V1 · 2026-12-23 15:15 CST -->
# DS-P1-001 · A delivery-time estimator

## The ask

A small shop wants to promise each customer how many minutes a delivery will take, from the distance alone. It has five past trips, invented here as teaching data: 1, 2, 3, 4 and 5 km, which took 9, 12, 16, 18 and 21 minutes. Choose the model and the score, fit it, check that it beats the simplest answer, choose a safe step for when the shop later trains by walking downhill, and say what breaks when a new feed sends distances in metres.

## The walk

The data flows through seven blocks of layer 1, in this order.

1. **B-linear-model.** Minutes = w · km + b. The weight w is minutes per kilometre; the shift b is the fixed time to pick up and hand over, which a line through zero would wrongly force to 0 (PR-P1-001).
2. **B-mean-squared-error.** One number for how wrong a guess is over the five trips. Squaring punishes a big miss more than several small ones, which suits a promise: one long delay angers a customer more than many tiny ones.
3. **B-best-constant.** The baseline: promise every customer the average trip time, whatever the distance. Any model must beat this.
4. **B-closed-form-line.** For a line under squared error the best knobs can be written down from the averages (PR-P1-004). With five rows this is the whole training.
5. **B-curvature.** The bend of the error in each knob, which fixes the largest step that converges.
6. **B-gradient-descent** and **B-training-loop.** The shop plans to add more inputs later, such as time of day, and then there is no formula. The loop must give the same answer as the formula here before it is trusted there (PR-A0-004).

## The numbers

**The fit.** The average distance is 3 km and the average time 15.2 minutes. The formula gives 3 minutes per kilometre (DR-P1-015) and a fixed 6.2 minutes (DR-P1-016). Its mean squared error is 0.16 squared minutes (DR-P1-017): the misses are 0.2, 0.2, −0.8, 0.2 and 0.2 minutes, so the third trip ran a little longer than the line.

**Against the baseline.** Promising the average 15.2 minutes for every trip scores 18.16 squared minutes (DR-P1-018), the variance of the five times. The line's 0.16 is far below it, so distance explains nearly all of the spread.

**A promise.** For a 7 km trip the line predicts 27.2 minutes (DR-P1-020). That is beyond the longest trip seen, 5 km, so it rests on the straight pattern going on. A good promise adds a margin and is checked when longer trips arrive.

**A safe step.** The bends of the error are 22 in w, 2 in b and 6 across the two, so the largest step that converges is about 0.085 (DR-P1-019). The shop's loop should run below that, for example at half of it.

**Distances in metres.** Every distance a thousand times larger makes the bend in w a million times sharper, and the step limit falls to about 9e−8 (DR-P1-021). The loop that worked would stop at once with "error rose" (PR-P1-006). The fix is to convert the feed back to kilometres, or to rescale every input to a common spread, before training.

## Alternatives not taken

- **Promise the average time for everyone.** Simplest, but it scores 18.16 against the line's 0.16 (DR-P1-018, DR-P1-017): long trips would be promised far too little time and short ones far too much.
- **Score with absolute error.** It would let a single trip held up by a road closure pull the line less (PR-P1-005), and its best constant is the median. With five clean trips there is no such outlier, and squared error has a closed form, so it stays.
- **Only train by walking downhill.** It reaches the same line here (PR-A0-004) but needs a step size and many rounds, where the formula needs one pass over five rows. The walk is kept for the day the model gets more inputs.
- **A line through zero.** One knob fewer, but it claims that a delivery of 0 km takes 0 minutes, which is false for any shop that must pack and hand over.
