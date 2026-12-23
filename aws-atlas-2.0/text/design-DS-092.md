<!-- V3 · 2026-12-23 09:05 CST -->
# DS-092 · Shadow testing a new model

## The ask

Send a copy of live traffic, 2,000 requests a second, to a new model without affecting users, and compare its answers with the current model for one week. The figures are invented and each is worked out.

- One week is 7 × 86,400 = 604,800 s, so 2,000 × 604,800 = 1,209,600,000 request copies (B-sizing).
- Each kept pair (the request and both answers) is about 2 KB: 1,209,600,000 × 2,000 bytes = 2.4 TB for the week.
- The new model takes about 40 ms, so 2,000 × 0.04 = 80 shadow calls are in flight at once (Q03).
- Users must see no change in speed or errors, even if the new model is slow, broken or down.

proposed: shadow calls in flight = 2000 × 0.04 = 80 (Q03; DR-005 is the same sum, rate × seconds).

## Version 1: one machine

The live server calls the current model, then calls the new one, and logs both answers before replying. For a test with ten users it is simple. What breaks first is the promise to users: every request now waits for the new model too, so its 40 ms, its errors and its outages all become the users' problem.

## Then, one pressure at a time

### Step 1 · Copy after answering, never wait

**Pressure.** 2,000 requests a second must reach the new model, and each user reply must not wait even 40 ms for it.
**Block.** B-pub-sub: after the live server has answered, it publishes the request and its answer to a topic and is done; the shadow service subscribes with its own queue and works at its own pace.
**Cost.** Publishing still costs the live server a little work; if the topic is slow, the copy is dropped rather than the reply delayed, so the sample can have gaps.
**Next.** The shadow runs apart in time, but may still share machines or stores with the live path.

### Step 2 · Walls that hold underneath

**Pressure.** The shadow model reads the same feature store as the live model: 2,000 extra reads a second on a shared store could slow live reads.
**Block.** B-bulkhead: the shadow model runs on its own machines with its own pool, and it reads features through its own limited capacity, a separate cache in front of the shared store, so that when it is full only shadow calls fail.
**Cost.** A separate cache costs money for a one-week test, and anything still shared underneath, such as one connection limit, is a hole in the wall that must be found.
**Next.** Shadow calls can still hang.

### Step 3 · Short limits on shadow calls

**Pressure.** If the new model stalls for 5 s, 2,000 × 5 = 10,000 shadow workers would be tied up, and retries would add more load to shared parts.
**Block.** B-timeout: each shadow call has a 200 ms limit, tying up at most 2,000 × 0.2 = 400 workers; a call that times out is recorded as "no answer" and never retried.
**Cost.** "No answer" counts against the new model even when the cause was the test set-up; such cases are marked and counted apart.
**Next.** Answers flow; they must be kept for comparison.

### Step 4 · Keep every pair

**Pressure.** 2.4 TB of pairs in a week, 345.6 GB a day, which must survive a failed machine and be read by several people at once.
**Block.** B-object-storage: pairs are gathered into one file a minute, 7 × 24 × 60 = 10,080 files for the week, each put once as a whole object, with the request id in every row.
**Cost.** Requests can hold personal data, so the files are encrypted, access is narrow and they are deleted when the week's report is done.
**Next.** Files exist; someone must read what they say.

### Step 5 · Compare with signals, not by eye

**Pressure.** 1.2 billion pairs cannot be read; a disagreement rate of 3 percent could be harmless or a disaster.
**Block.** B-three-signals: metrics give the agreement rate, the shadow's 99th percentile and its error share every minute; the request id ties each disagreement to its log lines and its trace, so a sample of disagreements can be read and sorted by kind.
**Cost.** Metrics answer "how often" but not "which answer is right"; a person still judges samples of disagreements.
**Next.** A good week in shadow is not a good week with users.

### Step 6 · From shadow to a small share

**Pressure.** Shadow traffic never shows how users react to new answers; switching all 2,000 a second at once risks every user.
**Block.** B-safe-deploy: after the week, the new model serves 1 percent of users first; a bug that fails 10 percent of requests then costs 0.01 × 0.1 = 0.1 percent of traffic, and a bad signal rolls back by itself.
**Cost.** The rollout adds days; the live and new models must both read the same feature shapes.
**Next.** Nothing more: the test needs no partitioning or second Region, so those steps are skipped.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| copy without slowing users | B-pub-sub | SNS with an SQS queue, or Kinesis Data Streams |
| the shadow cannot hurt the live path | B-bulkhead | a separate SageMaker endpoint |
| shadow calls cannot pile up | B-timeout | limits set in the shadow service |
| keep 2.4 TB of pairs | B-object-storage | S3 |
| compare by the numbers | B-three-signals | CloudWatch metrics, Logs Insights, X-Ray |
| move to real users safely | B-safe-deploy | SageMaker endpoint traffic shifting |

If the new model fails entirely, shadow calls time out at 200 ms on their own machines, the queue grows and copies are dropped; users see nothing, and the week's report shows a gap.

## Alternatives not taken

- A/B test from day one: measures real reactions, but a bad model reaches real users. It wins when the new model has already been shadowed.
- Replay last week's logged requests offline: no risk to live traffic at all, but features from last week may no longer match. It wins when inputs do not depend on time.
- Call both models inline: simple, but users pay for the new model's speed. It never wins here.

## The six lenses, one line each

- Operational excellence: alarm on the age of the shadow queue and on drops of copies.
- Security: pair files encrypted, read by the test team only, deleted after the report.
- Reliability: users never wait on the shadow; drops are counted, not hidden.
- Performance efficiency: 80 shadow calls in flight on a pool sized for them.
- Cost optimization: the shadow fleet runs one week and stops; pairs are sampled if 2.4 TB is more than the comparison needs.
- Sustainability: delete the pairs and the fleet when the week ends.

## Referee

Q03Little checks that the number in flight equals rate times time, which gives the 80 shadow calls and the 400-worker bound. The storage and rollout sums are proposed: sums.
