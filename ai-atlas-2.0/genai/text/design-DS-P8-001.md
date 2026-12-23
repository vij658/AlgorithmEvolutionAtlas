<!-- V1 · 2026-12-23 16:34 CST -->
# DS-P8-001 · A weekly prompt release for a support assistant

## The ask

A support assistant answers about 20000 customer questions a day. It uses a model from a supplier, a retrieval index of help pages, and a prompt that the team changes about once a week. Each change must be judged before it ships, shipped only if it is not clearly worse, traced so that any answer can be tied to the release that gave it, and watched in use so that a fall is noticed within a day. The fixed set has 500 cases with expected results. All sizes are choices for this exercise.

## The walk

The data flow through these blocks, in order.

1. B-evaluation-set holds the 500 cases. They are fixed before a change is written, and no case is ever used to tune the prompt.
2. B-test-contamination compares every case with the help pages and the examples in the prompt, by runs of five words, and sets aside any case they already contain, so the score is not raised by answers the system can copy.
3. B-program-scoring decides every case that code can decide: an order number, a date, a refund amount, a yes or no. The rest, the cases about tone and helpfulness, go to the judge.
4. B-rater-agreement and B-model-judge come before the judge grades anything: people grade a sample, and the judge is used only if its kappa with them clears a floor of 0.6. B-judge-bias makes the judge compare the old and new answer in both orders, and a verdict that flips with the order counts as a tie.
5. B-paired-comparison-eval runs the old and the new release on the same cases and counts the cases that changed. B-score-uncertainty gives the width of each score.
6. B-red-teaming adds attacks found by the team each week, and B-prompt-injection supplies one kind of them: customer messages that carry instructions to the assistant. Every find becomes a must-pass case.
7. B-release-gate ships the change only if every must-pass case passes and the low end of the paired gain reaches minus the margin.
8. B-lineage-record fingerprints the model name, the index, the prompt and the cases of each release, and stores the release fingerprint with every answer.
9. B-quality-monitoring samples live requests by a hash of their id, scores them, and alarms when even the high end of the window's interval is below the floor.

## The numbers

Code decides 300 of the 500 cases, a share of 0.6 (drill DR-P8-028). The other 200 go to the judge in both orders, which is 400 judge calls each week (drill DR-P8-021). A judge whose kappa with people is 0.6154 clears the floor (drill DR-P8-010); one at 0.375 does not, although it agrees on 8 answers in 10 (drill DR-P8-009).

At a score near 80 percent a single score on 500 cases has a half width of 0.0351 (drill DR-P8-024), so two separate scores can only tell apart changes of about seven points. The paired view is sharper. A change that gains 20 cases and loses 8 has a gain of 0.024 (drill DR-P8-025) and a standard error of 0.0105 (drill DR-P8-026), so its low end is 0.0033 (drill DR-P8-027), above zero: it ships even at a margin of zero.

If 60 of the 500 cases had been in the help pages and were not set aside, the reported score could sit about four points above the fresh one, with the made-up rates of drill DR-P8-006.

After 300 tries of an attack with no failure, its failure rate could still be 0.0099 (drill DR-P8-016). And a filter that misses only one planted text in 100 lets at least one through in 100 tries with a chance of 0.634 (drill DR-L8b-008), which is why the assistant also gets narrow permissions: it can look up an order but cannot send money.

In use, one request in 50 is sampled, 400 a day (drill DR-P8-022), so a window of 200 fills in 12 hours (drill DR-P8-023). With a floor of 90 percent the alarm fires at 171 passes in 200 and not at 172 (drills DR-L8b-014 and DR-L8b-015).

Every release fingerprint is 256 bits, so two different releases share one with a chance below 4.3 × 10⁻⁶⁰ even after a billion releases (drill DR-P8-020).

## What can go wrong

The supplier can change the model behind the same name. The lineage record cannot see that, so the live watch and a weekly rerun of the fixed set on the unchanged release are what catch it. The judge can drift when the answers change style; measure its agreement with people again each quarter. A fixed set ages as customers ask new things; add a sample of real questions each month, graded by people, and keep the old cases so that the history of scores stays comparable. A must-pass list that grows without limit blocks every change; remove a case only with a written reason.

## Alternatives not taken

- Ship each change to a small share of live traffic and compare there. It sees real questions, but it shows a worse prompt to real customers before anyone knows, and it needs many days of traffic to reach the width the fixed set gives in an hour.
- Let people grade every case. It removes the judge's biases, but 200 cases a week by hand is slow and costly, and people disagree too, as B-rater-agreement shows.
- Compare the two separate scores instead of the paired cases. It is simpler, but on 500 cases it cannot see a gain of two or three points that the paired view can.
- Skip the gate for small prompt edits. Small edits are exactly the ones that pass without a look and break a case that used to work.
