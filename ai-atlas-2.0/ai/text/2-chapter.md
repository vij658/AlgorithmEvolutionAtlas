<!-- V1 · 2026-12-23 15:28 CST -->
# Layer 2 · Many features and many examples

Layer 1 ended with a line that could walk downhill to its best fit: one number in, one number out. That is not enough. Real data brings many inputs and many examples at once. And a model that only memorises its examples looks perfect on them, whatever it does with the next one.

**Score honestly first.** B-train-val-test holds rows back, unseen by the fit. B-cross-validation rotates the held-out part when rows are few. B-evaluation-metrics counts the two kinds of error apart, which matters when the thing sought is rare. B-decision-threshold turns a probability into a decision, by the cost of each mistake.

**Take many numbers at once.** B-linear-layer makes one weighted sum for each output, written as one matrix and one shift. B-feature-scaling centres and rescales the columns, so that one step size can suit every knob. B-vectorised-batch stacks the examples, and the loop becomes one matrix product. B-minibatch-sgd steps on a random handful instead of waiting for all of them. B-least-squares solves for every knob together.

**Answer with classes.** B-log-sum-exp stops large scores from overflowing, and B-softmax turns scores into probabilities that add to one. B-kl-divergence prices a wrong belief. B-cross-entropy scores a classifier by its surprise at the truth. B-logistic-regression squashes a linear score into a probability and fits it by gradient. B-maximum-likelihood gives the reason behind such scores: choose the knobs that make the data most probable. B-gaussian gives measurement errors a bell shape, and under it that choice is least squares.

**Keep many knobs honest.** B-bias-variance splits the expected squared error into bias squared, variance and noise. B-overfitting-regularisation names the trap, a model copying noise, and three ways out: more data, less capacity, a penalty. B-weight-decay shrinks every weight a little at each step. B-l1-sparsity sets weights the data barely support to exactly zero. B-ridge-regression steadies least squares when features are nearly equal.

**What breaks next.** Every model fitted here rests on a weighted sum of its inputs, so the boundaries it draws are straight. No straight line splits XOR, or a ring from its middle. More linear layers do not help, because a stack of them is one linear layer again. Something has to bend. That is layer 3.
