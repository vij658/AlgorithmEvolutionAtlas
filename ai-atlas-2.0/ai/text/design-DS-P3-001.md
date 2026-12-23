<!-- V1 · 2026-12-23 16:16 CST -->
# DS-P3-001 · A handwritten digit reader

## The ask

A form scanner cuts each handwritten digit into a 28 by 28 grid of grey levels, 784 numbers, and must say which of the ten digits it is. There are 50,000 labelled images to learn from, and more held back to choose settings and to report on. A straight line in 784 numbers is not enough: the same digit is written in many shapes, and the classes curve around each other. Design the network and its training from the blocks of layer 3, with the cost of every choice.

## The walk

The data flows through these blocks in this order.

1. B-train-val-test: split the labelled images once into training, validation and test before anything else is chosen.
2. B-mlp with B-activation-functions: 784 inputs, one hidden layer of 128 ReLU units, 10 outputs. B-softmax turns the outputs into ten chances and B-cross-entropy scores them.
3. B-initialisation: draw each weight evenly with variance 2 over the number of inputs, the gain that suits ReLU.
4. B-batch-norm on the hidden layer, so its inputs keep a steady scale while the first weights move.
5. B-dropout on the hidden layer during training, with p = 0.5.
6. B-backprop: one forward and one backward pass per image give every slope.
7. B-minibatch-sgd with batches of 64, and B-adam to scale each knob's step by its own recent slopes.
8. B-learning-rate-schedule: a short warm-up, then a cosine fall of the step.
9. B-gradient-clipping: cap the length of each batch's slope, so one strange batch cannot throw the knobs away.
10. B-early-stopping: score the validation images after each epoch and keep the best epoch.
11. B-hyperparameter-search: pick the peak step, the penalty and the dropout rate by random trials on a log scale, scored on validation only.

## The numbers

The network has 784 · 128 + 128 + 128 · 10 + 10 = 101,770 knobs (DR-A0-005). Batch normalisation adds a scale and a shift per hidden unit, 256 more (DR-P3-050). With Adam each knob carries two running averages, so the knobs and their averages take 3 · 101,770 · 8 = 2,442,480 bytes as 8-byte numbers (DR-P3-046): a few megabytes, nothing for any machine.

The first weights are drawn from ±√(3 · 2 / 784), about ±0.087 (DR-P3-047). That keeps the mean square of the hidden signal at the size of the input instead of halving it, the cure of PR-P3-002. A sound start shows in the first loss: with outputs near zero, softmax gives each class about a tenth, and the cross-entropy is ln 10, about 2.30 (DR-P3-051). A first loss far above that says the start is broken before any training.

One image costs 101,632 multiply-adds forward (DR-P3-002) and 102,912 back (DR-P3-003), so one epoch of 50,000 images costs about 10.2 billion multiply-adds (DR-P3-044), taken as 782 steps of 64 images (DR-P3-045). The backward pass costs about the same as the forward one, which is why training a network is a small multiple of running it (PR-P3-001).

Dropout keeps 64 of the 128 hidden units on in a pass, on average (DR-P3-048), and scales them by 2, so the full network used at test time is the average of the thinned ones (PR-P3-008). Batch normalisation is safe here because batches of 64 are large enough to estimate a mean and a variance (PR-P3-007); it needs running averages for single images at test time.

The search is the biggest bill. Fifty-nine random trials give a 95 percent chance that one lands among the best 5 percent of settings (DR-P3-030). At up to 20 epochs each that is 1180 epochs, about 1.2 × 10¹³ multiply-adds (DR-P3-049), about 59 times a final training run of 20 epochs. Early stopping cuts each trial at the turn of its validation loss (PR-P3-006), and a trial that is clearly losing after a few epochs can be dropped.

The schedule and the cap are cheap insurance. The schedule lets the walk travel with large steps and then settle below the floor a fixed step would leave (PR-P3-004); the cap bounds the damage of a mislabelled or corrupted batch (PR-P3-005).

## Alternatives not taken

- **A kernel machine on the raw pixels.** It would bend the boundary without learning features, but it needs a table of every pair of training images: 50,000² = 2.5 billion entries (DR-P3-052), too many to store and solve. Kernels suit many inputs and few rows; here there are many rows.
- **A full grid over the three settings.** Four values each is already 4³ = 64 trials (DR-P3-029), more than the 59 random ones, and it tries only four distinct values of the setting that matters most. Random trials on a log scale cover each setting better for the same budget.
- **Plain steps with one fixed step size.** The knobs of the first layer see slopes of very different size from the ones of the last, so one step suits neither (PR-P3-003), and a fixed step stalls at its noise floor.
- **A deeper stack of plain layers.** More layers without skips or careful scaling multiply one factor per layer, and the first layers stop learning (PR-P3-002). One hidden layer is enough for a first reader; depth waits for skip connections.

What breaks next: the network treats the 784 pixels as unrelated numbers. Shift a digit by two pixels and every input changes, so it must learn the same stroke at every position separately. Layer 4 opens with that waste.
