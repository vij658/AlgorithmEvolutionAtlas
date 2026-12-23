<!-- V1 · 2026-12-23 15:46 CST -->
# DS-A0-001 · A spam filter

## The ask

Sort incoming email into the inbox or the spam folder. There are 100,000 labelled past emails, a vocabulary of 20,000 words, and a typical email holds about 200 distinct words. Losing a real email to the spam folder is judged 20 times as bad as letting one spam through. Choose the model, the loss, the splits, the metrics and the threshold.

## The walk

The data flow through these blocks, in order:

1. B-train-val-test: split the 100,000 emails once, by seed, 80, 10 and 10. Remove exact copies first, and split by sender if one sender sent many, so that no near copy stands on both sides.
2. B-linear-layer: each email becomes a column of 20,000 word counts, and one row of weights plus a shift gives its spam score z.
3. B-logistic-regression: the chance of spam is the sigmoid of z, the two-class B-softmax.
4. B-cross-entropy: the loss is the surprise at the true label, −ln of the chance given to it.
5. B-minibatch-sgd: the weights walk downhill on batches of emails, never on all 80,000 at once.
6. B-l1-sparsity: an absolute-value penalty sets the weights of words that tell nothing to exactly zero, which also shrinks the model.
7. B-evaluation-metrics: on the validation set, count the two kinds of error apart.
8. B-decision-threshold: turn the chance into a decision by the costs.

## The numbers

- The model has one weight per word and one shift: 20,001 knobs (DR-P2-093).
- The test set holds 10,000 emails (DR-P2-094). An error rate near 0.02 measured on it has a standard error of about 0.0014 (DR-P2-095), small enough to tell 0.02 from 0.025 apart.
- Before training, every weight is 0, every email gets the chance one half, and the loss is ln 2, about 0.693 nats per email (DR-P2-099). Training is worth something only when the validation loss falls well below that.
- With batches of 256, one pass over the 80,000 training emails is 313 steps (DR-P2-100).
- An email touches only its own words: 200 multiply-adds instead of 20,000 (DR-P2-101), a hundred times less work (DR-P2-102), if the counts are stored as a list of the words present rather than a full column.
- Threshold: a false alarm (a real email filed as spam) costs 20, a miss (spam in the inbox) costs 1. File as spam only when the chance of spam is at least 20/21, about 0.952 (DR-P2-096). Even at 0.9 the filter should let the email through: filing it costs 0.1 · 20 = 2 on average (DR-P2-097), letting it through costs 0.9 · 1 = 0.9 (DR-P2-098).
- The same costs say which metric to watch: precision of the spam folder (how many filed emails really are spam) matters far more here than recall.

## Alternatives not taken

- A hand-written list of bad words. Cheap and readable, but spammers change their words faster than the list changes, and the list has no notion of a probability to set a threshold on.
- Counting how often each word appears in spam and in real mail and multiplying the ratios, the naive Bayes way of layer 5. Faster to fit and good on small data, but it treats the words as independent and tends to give extreme chances, so its threshold needs care. Logistic regression fits the weights jointly.
- A threshold of 0.5. It treats the two mistakes as equal, which the costs say they are not: it would file many real emails as spam.
- Accuracy as the only score. With few real emails at risk near the threshold, accuracy can rise while the costly mistakes rise too (PR-A0-006 shows the trap).
