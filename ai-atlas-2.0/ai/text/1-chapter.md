<!-- V1 · 2026-12-23 14:58 CST -->
# Layer 1 · One number to predict

Below this layer lie the axioms: laws that hold on their own. On their own they do not tell you a number you have not seen. You can only guess it, and a guess cannot get better.

One small case runs through the layer: four points, x = 1, 2, 3, 4, with targets 2, 3, 5, 6.

**Give the guess something to turn.** B-linear-model is a line with two knobs, its tilt and its height.

**Learn to walk downhill.** The slope says which way to go. B-curvature says how far is safe. B-gradient-descent takes the step, looks again, and takes another. B-finite-differences measures a slope by nudging, to test one you worked out by hand.

**Say what downhill means.** B-mean-squared-error turns all the misses into one number. B-best-constant gives the score to beat: always answer the mean. B-squared-error-gradient says which way to turn each knob.

**Join the pieces.** B-training-loop predicts, scores, differentiates, steps and stops. B-closed-form-line solves for the best line in one go, so you can check the loop.

On the four points the error starts at 18.5 with both knobs at 0 (DR-L1-026). Always answering the mean scores 2.5 (DR-L1-015). One step of size 0.05 reaches about 0.55 (DR-L1-029). No line can go below 0.05 (DR-L1-025).

**What breaks next.** We have one number in, and a handful of points. Real data brings many inputs and many examples at once. And a model that only memorises its examples looks perfect, yet can fail on a new one. That is layer 2.
