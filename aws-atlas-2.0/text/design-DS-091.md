<!-- V3 · 2026-12-23 09:05 CST -->
# DS-091 · Nightly retraining with a safety gate

## The ask

Retrain a ranking model each night on the last 30 days of data, compare it with the current model, and roll it out only if it is better, all before 6 a.m. The figures are invented and each is worked out.

- 200,000,000 events a day × 30 days = 6,000,000,000 rows; at 500 bytes each, 3 TB to read every night.
- Yesterday's data is complete at 00:30; the new model must be serving by 06:00, so 5.5 hours, 330 minutes, in all.
- Training takes 960 worker-minutes, and about 5 percent of it cannot be split (loading and the final merge).
- A worse model must never reach users; a failed night must leave yesterday's model serving.

DR-011 does the speed-up sum: 1 / (0.05 + 0.95 / 20) = 10.3 for 20 workers; here 8 and 16 workers give 5.9 and 9.1.

## Version 1: one machine

A script on one machine runs at midnight: read the data, train, copy the model over the old file, restart the server. For a small model it is fine. What breaks first is time: 960 minutes of training on one machine is 16 hours, three times the window. And the old model is overwritten, so a bad night has nothing to go back to.

## Then, one pressure at a time

### Step 1 · Start when the data is ready

**Pressure.** A clock start at midnight runs on yesterday's half-landed data, and on the night the clocks change, 02:30 either never happens or happens twice.
**Block.** B-delayed-work: the run is stored as data with a due time in universal time, and it starts only when the marker for yesterday's complete data exists; the scheduler hands it to a queue and the run is safe to start twice.
**Cost.** A late data marker eats into the window; the last start that still finishes by 06:00 is 01:45, the 75 minutes of spare after 00:30 (the 255-minute chain is worked out in Step 4), so with no data by then the run is skipped and yesterday's model stays.
**Next.** A run is many steps, each needing others.

### Step 2 · Steps in the order of their needs

**Pressure.** Extract (40 minutes), features (60), training, evaluation (20) and a canary (30, a small trial on live traffic, Step 6) must run in order, and a check of data quality can run beside the features.
**Block.** B-dependency-order: each step counts its unfinished needs and starts at zero; the run takes as long as its longest chain, and a plan with a cycle is refused before anything starts. With one worker, 40 + 60 + 960 + 20 + 30 = 1,110 minutes.
**Cost.** A step that fails halfway must stop everything after it, and a rerun must not double what was done.
**Next.** Steps need somewhere to leave their results that survives a crash.

### Step 3 · Every input and output as an object

**Pressure.** 3 TB of input and a model file each night, and a crash in step four must not lose steps one to three.
**Block.** B-object-storage: each step writes its whole output as a new object under a name that includes the night, and the next step reads it; nothing is edited in place, so a rerun of a step starts from the stored output of the one before.
**Cost.** 30 days of nightly features add up; keep a week and delete the rest.
**Next.** Training is still 960 minutes.

### Step 4 · Train on a pool

**Pressure.** 960 minutes against about 180 left after the other steps.
**Block.** B-worker-pool: with 5 percent serial work, 8 workers give 1 / (0.05 + 0.95 / 8) = 5.9 times, 162 minutes, and the chain becomes 312 of 330 minutes, too tight; 16 workers give 9.1 times, 105 minutes, and the chain is 255 minutes, leaving 75 to spare (Q08).
**Cost.** Doubling 8 to 16 workers buys only 57 minutes, because the serial part caps the gain; past 20 workers the return is small.
**Next.** A model now arrives on time; is it better?

### Step 5 · Every model a version

**Pressure.** Comparing "new" with "current" means nothing if either can be overwritten, or if nobody knows which 30 days trained which model.
**Block.** B-versioned-store: each model is appended with a rising version from one counter, together with the version of the data that trained it; the current model is a pointer to a version. Both models are scored on the same held-out day, the newest of the 30, which neither model has trained on: the new model trains on the other 29, and the current one was trained a night earlier.
**Cost.** A held-out day that is unusual, such as a holiday, can make a worse model look better; the gate also checks a second, ordinary day.
**Next.** A better score offline is not proof online.

### Step 6 · Roll out in steps, roll back on a signal

**Pressure.** A model that fails 10 percent of rankings costs 10 percent of all traffic if switched on at once.
**Block.** B-safe-deploy: the gate passes only a model that beats the current one by a set margin; it then serves 5 percent of traffic for 30 minutes, which limits damage to 0.05 × 0.1 = 0.5 percent of requests, then all. A bad signal moves the pointer back by itself.
**Cost.** The canary eats 30 minutes of the window, and a slow-burning problem may not show in 30 minutes.
**Next.** Nothing more: the ask needs no second Region or live copies; the serving fleet is outside this design.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| start when data is complete | B-delayed-work | EventBridge Scheduler |
| steps in order, longest chain | B-dependency-order | Step Functions |
| inputs and outputs survive | B-object-storage | S3 |
| training within the window | B-worker-pool | SageMaker training jobs |
| every model a version | B-versioned-store | SageMaker Model Registry |
| roll out only if better | B-safe-deploy | SageMaker endpoint traffic shifting |

If a step fails at 04:00, the pointer still names yesterday's model, users see no change, and the night is reported; the worst case is a model one day stale.

## Alternatives not taken

- Retrain weekly: fewer runs and less spend, but rankings lag a week behind tastes. It wins when tastes change slowly.
- Train only on yesterday and update the model: far less data each night, but harder to compare and to roll back. It wins when the window is minutes.
- Deploy every night with no gate: simpler, but one bad night reaches everyone. It never wins for a ranking users see.

## The six lenses, one line each

- Operational excellence: one dashboard per night; alarm at 01:45 with no data and at 05:30 with no model.
- Security: the training role reads the data and writes models, nothing else.
- Reliability: yesterday's model keeps serving whenever any step fails.
- Performance efficiency: 16 workers is where extra workers stop paying.
- Cost optimization: training workers run about 105 minutes a night on spot capacity (spare machines sold cheaper that can be taken back, so progress is saved often).
- Sustainability: keep a week of features, not thirty days of copies.

## Referee

Q08SpeedUp checks that serial work caps speed-up at one over the serial share, which gives 5.9 and 9.1. The window and canary sums are proposed: sums.
