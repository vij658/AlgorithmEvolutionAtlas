<!-- V1 · 2026-12-23 15:45 CST -->
# PR-A0-006 · A detector for a rare event

## The ask

One card payment in 100 is fraud. A detector that always says no is right 99 times in 100. Say what to measure instead, compare it with a detector that flags 480 of 10,000 payments and catches 80 of the 100 frauds, and set the threshold from the costs when a missed fraud costs 50 times a false alarm.

## The walk

- B-evaluation-metrics counts the four outcomes (true and false positives, false and true negatives) and reads precision, recall and the false positive rate from them.
- B-decision-threshold turns a probability into a yes or a no: say yes when p is at least c_FP / (c_FP + c_FN).

## The answer

Out of 10,000 payments, 100 are fraud. Always saying no is right on the 9,900 honest ones, an accuracy of 0.99 (DR-P2-082), and finds none of the frauds: its recall is 0 (DR-P2-083). Its precision cannot be computed, since it never says yes. Accuracy hides the one thing the detector is for.

The second detector flags 480: 80 frauds and 400 honest payments. Its precision is 80/480, about 0.167 (DR-P2-084): one flag in six is fraud. Its recall is 0.8 (DR-P2-085). Its false positive rate is 400/9,900, about 0.040 (DR-P2-086). Its accuracy is (80 + 9,500)/10,000 = 0.958 (DR-P2-087): lower than always saying no, although it is far more useful. For a rare event, report precision and recall (or the rate of misses and false alarms), never accuracy alone.

The threshold comes from the costs, not from 0.5. With a false alarm costing 1 and a miss 50, flag every payment whose fraud probability is at least 1/51, about 0.0196 (DR-P2-088). That looks absurdly low and is right: at p = 0.03, saying no costs 0.03 · 50 = 1.5 on average (DR-P2-091), saying yes costs 0.97 · 1 = 0.97 (DR-P2-092).

Costs also settle the comparison. Always saying no costs 100 · 50 = 5,000 (DR-P2-089). The detector costs 20 misses and 400 false alarms, 20 · 50 + 400 · 1 = 1,400 (DR-P2-090). Measure on a held-out set with enough frauds in it: with 100 frauds, a recall of 0.8 is a count of 80, and its noise is that of a count of 100, not of 10,000.
