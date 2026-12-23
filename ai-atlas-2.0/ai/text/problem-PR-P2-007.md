<!-- V1 · 2026-12-23 15:44 CST -->
# PR-P2-007 · A test score that was too good

## The ask

A team has 1000 labelled rows, splits off 200 as the test set and reports an error rate of 0.12. Later they find that 200 of the 1000 rows were duplicates, and 40 of the test rows are copies of training rows. The model's error on truly new rows is 0.15. Explain the 0.12, say why nobody noticed, and set up an honest measurement.

## The walk

- B-train-val-test: test rows must shape no choice and must not appear among the training rows; its `leaked` method counts held-out rows that equal a training row.
- B-cross-validation: when the honest test set becomes small, rotate the held-out part so that every row is scored once.

## The answer

A flexible model nearly reproduces the rows it trained on; take it that the 40 copied test rows are never missed. The other 160 err at 0.15. The score is then 160 · 0.15 / 200 = 0.12 (DR-P2-049): the leak made the model look a fifth better than it is.

Nobody noticed because the gap is small next to the noise of the score. On 200 rows an error rate of 0.15 has a standard error of about 0.025 (DR-P2-050), and the gap of 0.03 is about 1.2 standard errors (DR-P2-051). A second test set of the same size could differ that much by chance. A leak is rarely found by the size of the score; it is found by looking for it.

The cure, in order:

1. Remove the duplicates before any split, so that no row can stand on both sides. If several rows come from one customer or one day, split by customer or day, not by row.
2. Run the leak check on every split: held-out rows that equal a training row should count 0.
3. Choose settings on a validation set, and read the test set once, at the end. Picking the best of many settings by their test scores leaks in another way: the winner is partly the luckiest.

After step 1, 800 distinct rows are left, and an 80, 10, 10 split leaves 80 test rows (DR-P2-052). The honest score is now noisier: a standard error of about 0.04 on an error of 0.15 (DR-P2-053). To get the noise down without losing rows to the test set, use 5-fold cross-validation on the 800 rows for the choices: each model trains on 640 rows (DR-P2-054) and every row is scored once by a model that never saw it. Its copy-free score is the number to report, with its error bar.
