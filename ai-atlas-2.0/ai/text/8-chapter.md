<!-- V2 · 2026-12-23 16:27 CST -->
# Layer 8 · Optimisation in depth

By now every model trains by stepping downhill, but the steps were guessed. A learning rate that worked yesterday diverges today, a narrow valley makes training crawl, and nothing said how many steps are enough. Meanwhile real answers have limits: weights that must stay in a range, shares that must add to one, budgets. Plain descent ignores them. This layer replaces the guesses with guarantees.

**When is downhill enough?** B-convex-function names the bowls with no dents, where a zero slope is the best point. Every guarantee below rests on it.

**Limits.** B-lagrange-multipliers gives an equality a price and solves both together. B-projected-gradient steps and then puts the point back into the allowed set. B-duality turns the prices into a second problem whose value is a floor under the first, with the KKT conditions for limits that may be slack. B-linear-programming is the straight-line case, best at a corner, where the floor and the ceiling meet, and B-frank-wolfe uses such corners to stay inside the set with no projection at all.

**How fast?** B-smoothness-convergence turns bounds on the curvature into a step size and a step count, and B-coordinate-descent spends them one knob at a time. B-condition-number shows that only their ratio matters, and how badly a large one hurts. Two answers follow: B-accelerated-gradient looks ahead and needs steps in proportion to √κ instead of κ, and B-newton-step uses the bend itself and makes κ vanish, at the price of a curvature matrix.

**One example at a time.** B-stochastic-approximation says how fast noisy steps must shrink. B-online-learning-regret drops the fixed loss altogether and compares with the best fixed choice in hindsight, even against a hostile sequence. B-multiplicative-weights does the same for a panel of experts, with a softmax over their losses.

**What breaks next.** All of this assumes the inputs are numbers that sit close when they mean similar things. Text is not like that: it is a long sequence of symbols with few repeats, and counting words misses meaning and phrases never seen before. Layer 9 turns language into numbers.
