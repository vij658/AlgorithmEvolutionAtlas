<!-- V7 · 2026-12-23 05:29 CST -->
# B-game-day · Game day

Layer 8 · level 7 · lenses: ops, rel · keep or derive: KEEP

## The pressure

Layer 6 ended on a recovery ladder with a target: back in 30 minutes. A plan like that is a prediction, and nobody has run it. Each step in it was written by a person who believed it would take a few minutes. When the real failure comes, the first time the steps are tried is the first time they fail.

## The block

**Picture.** A fire drill. Everyone knows the plan on paper; the drill is where you find that the door sticks and nobody has the key.

**Rule.**
- write the plan before the run: a hypothesis (losing one zone keeps errors under 1 percent and recovery within 30 minutes), a blast radius, an abort condition, and who watches which signal
- run it: inject the failure and time every step
- measured recovery = detect + decide + restore + verify = 5 + 10 + 25 + 7 = 47 minutes, against a target of 30: a gap of 17 minutes that no document showed
- fix the biggest step, then run it again, because the system will have changed

**Cost.** People's time, and a real risk to real users. The risk is managed by starting in a test environment, then a small share of production, always with an abort condition that anyone present may call.

**Breaks when.** The test is too gentle (one instance of fifty is killed, nothing changes, nothing is learned), too wild (no abort condition, so the exercise becomes an outage), or never repeated, so that last year's result describes a system that no longer exists.

**Unlocks.** Nothing stands on it in the tree yet; it is the last block of the layers and the one that tests all the rest.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). A claim about how a system fails is a prediction, and a prediction is tested by an experiment. The only evidence that a recovery works is a recovery that worked, with times written down.

**Fact** (AWS, dated). F451: AWS Fault Injection Service runs fault injection experiments on AWS workloads, on the principles of chaos engineering, to show how an application responds. An experiment template is the blueprint and holds actions, targets and stop conditions. A stop condition is a CloudWatch alarm threshold: if it triggers during a run, the service stops the experiment. The service acts on real resources, so the guide strongly recommends planning and trying in pre-production before production.

**Story** `[label: documented]` `[src: src-robbins-2012]`. Amazon created GameDay in the early 2000s, a 2012 discussion says; Jesse Robbins, who worked there in 2003 and 2004, shaped it on firefighter training: power a facility off without warning, let the systems fail, and train and drill regularly (F471). The first exercises showed monitoring that failed together with the facility and monitoring or management systems, crucial to recovery, that had been switched off. By 2012 Google had run its own version for about six years (F472).

## On AWS

Pointers only: AWS Fault Injection Service (planned experiments that cause failures on purpose), CloudWatch (the signals watched during the run), and the Reliability pillar of the Well-Architected Framework for the questions to ask beforehand.

## In numbers

DR-165: measured recovery = 5 + 10 + 25 + 7 = 47 minutes; gap = 47 − 30 = 17 minutes.

## Referee

BkGameDay rejects a plan that lacks a hypothesis, a blast radius, an abort condition or an owner for each signal, adds the drill's steps (47 minutes against 30) and shows that fixing the biggest step saves exactly its share. Killing one instance of fifty teaches nothing unless the system runs nearly full, and an abort rule caps the harm of a failed run.
