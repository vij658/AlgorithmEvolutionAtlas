<!-- V1 · 2026-12-23 15:42 CST -->
# Layer 5 · Uncertainty

Layer 4 built models that find structure: shared filters, learned vectors, memory along a sequence. Each still answers with one best guess. Ask a weather model about tomorrow and it names one temperature, with no margin around it. It also has nowhere to put a value it never saw, or the way one variable leans on another. This layer makes the answer a distribution, and then learns to compute with distributions.

**Write the dependence down.** B-bayesian-network draws who depends on whom, so a joint table of two to the n numbers shrinks to small local tables. B-variable-elimination answers questions about it by pushing sums inside products. B-markov-chain is the simplest dependence in time: only the present decides the next step, and the long run settles.

**Update a belief.** B-bayes-update weighs data against what was believed before. B-conjugate-update does it by adding counts, B-naive-bayes by treating features as independent given the class, and B-maximum-a-posteriori shows that a penalty on weights is a prior.

**See through hidden states.** B-hidden-markov-model tracks a hidden state from noisy signals, one step at a time, at a cost of k² per signal instead of one term per path. B-state-filtering does the same for a number that drifts: predict, then correct, with a Gaussian belief.

**Name the hidden labels.** B-mixture-model explains data by several groups with an unseen label. B-expectation-maximisation fits it by guessing the labels softly and refitting. B-variational-bound fits a simple stand-in when the true posterior is out of reach, and B-variational-autoencoder makes that a model that can generate.

**When no formula exists, sample.** B-monte-carlo-estimate averages random draws, with an error that falls like one over root n. B-importance-sampling reaches rare events by drawing them on purpose and weighting them down. B-markov-chain-monte-carlo draws from a distribution known only up to a constant, by walking a chain whose long run is that distribution. B-discrete-sampling turns chances into one answer, with a temperature for how bold to be.

**What breaks next.** All of this describes the world; none of it acts on it. Knowing how likely the road is to be icy does not say whether to drive. Once our choices change what happens next, and the reward for a choice comes many steps later, a distribution over states is not enough. We need to decide. That is layer 6.
