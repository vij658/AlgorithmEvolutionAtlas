<!-- V1 · 2026-12-23 15:15 CST -->
# PR-P1-003 · The largest safe step on a bowl

## The ask

On a bowl `f(x) = (c/2)(x − x*)²` with curvature c > 0, gradient descent with step η moves x to `x − η f′(x)`. Show how the distance to the bottom changes in one step, and find which steps converge, which step is fastest, and which never settles.

## The walk

- B-curvature: the second derivative of this bowl is c everywhere.
- B-gradient-descent: one step is `x_new = x − η f′(x)`, and here `f′(x) = c (x − x*)`.

## The answer

Subtract the bottom from both sides of the step:

`x_new − x* = (x − x*) − η c (x − x*) = (1 − η c)(x − x*)`

So every step multiplies the distance to the bottom by the same number, `|1 − η c|`. After n steps the distance is `|1 − η c|ⁿ` times the start. Three cases follow.

- `0 < η < 2/c`: the factor is below 1 and the walk converges. On the layer's bowl `f(x) = 4 (x − 3)²`, with curvature 8, a step of 0.1 keeps 0.2 of the distance (DR-L1-003), and ten steps from 3 away leave about 3e−7 (DR-L1-010).
- `η = 1/c`: the factor is 0, so one step lands on the bottom. With η = 0.125 from x = 0 the step lands exactly on 3 (DR-P1-004).
- `η = 2/c`: the factor is exactly 1 (DR-P1-005). The walk jumps from one side of the bowl to the other, the same distance each time, forever. Here that limit is 0.25 (DR-A0-003).
- `η > 2/c`: the factor is above 1. A step of 0.3 multiplies the distance by 1.4 each time (DR-L1-004), so ten steps from 3 away end about 87 away (DR-L1-011).

Keep: the limit is 2 over the curvature, and the fastest step is 1 over it. With many knobs the sharpest curvature sets the limit for all of them (PR-P1-006).
