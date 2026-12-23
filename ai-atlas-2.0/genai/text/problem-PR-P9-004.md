<!-- V1 · 2026-12-23 16:02 CST -->
# PR-P9-004 · Twice the passes for a firmer request

## The ask

A denoiser makes a picture in 50 steps and is steered by a caption. To follow the caption more firmly it uses guidance at strength 4. For one number, the guess without the request is 0.2 and with it 0.5. What is the guided guess, what is the rule as a blend of the two, and what does guidance add in passes and in cross-attention scores for a code of 4096 cells and a caption of 20 words?

## The walk

B-text-conditioning lets each code cell attend to the words, so the guess depends on the caption. B-guidance-strength runs the denoiser twice per step, once with the caption and once with a blank one, and pushes away from the second guess.

## The answer

The guided guess is 0.2 + 4 × (0.5 − 0.2) = 1.4 (drill DR-P9-015). The same rule reads (1 − g) times the guess without plus g times the guess with, which gives 1.4 again (drill DR-P9-016). For g between 0 and 1 the weights are both positive and the result lies between the guesses. Above 1 the weight on the guess without the request turns negative, so the result leaves the interval: that is the push.

Each step needs both guesses, so 50 steps cost 100 passes (drill DR-P9-014). If the blank caption is padded to the same 20 positions, one head in one layer forms 8192000 cross-attention scores over the generation (drill DR-P9-017), twice the 4096000 of one pass each step (drill DR-L9b-005).

Two checks follow from the rule. At strength 0 the caption has no effect, and at strength 1 the result is the conditioned model as trained. If the model was never trained with the caption left out, the guess without it means nothing, and so does the push.
