<!-- V5 · 2026-12-23 09:05 CST -->
# DS-088 · Feature store kept fresh

## The ask

Give live models features such as a user's purchases in the last hour within 10 milliseconds, and give training the exact value each feature had at every past moment. The figures are invented and each is worked out.

- 100,000,000 users with 2 purchase or view events a day: 200,000,000 / 86,400 = 2,315 events a second, 6,944 at three times the average (B-sizing).
- Models ask for one user's 50 features 20,000 times a second at the peak.
- Live values: 100,000,000 × 50 × 8 bytes = 40 GB. History of every change at 500 bytes: 200,000,000 × 500 = 100 GB a day, 36.5 TB a year.
- Reads in 10 ms at the 99th percentile; training must never see a value from after the moment it trains on.

DR-002 does the peak sum: users × actions ÷ 86,400 × peak factor.

## Version 1: one machine

One database holds a row per user with the features, and a nightly job recomputes them from the orders table. For ten users it is fine. Two things break at once: a feature computed last night cannot say "purchases in the last hour", and the row is overwritten each night, so training cannot know what the model saw last Tuesday at 14:05.

## Then, one pressure at a time

### Step 1 · Every event into a log

**Pressure.** 6,944 events a second must reach both the live values and the history, and a nightly job sees them a day late.
**Block.** B-append-only-log: every event gets the next position and is never changed; the live updater and the history writer each read it at their own pace and resume from their last position after a crash.
**Cost.** A reader that saves its position before acting can lose events and one that saves after can repeat them, so updates are written to be safe to repeat. Order holds within a lane only, so events are laned by user.
**Next.** The log holds events; models need counts over the last hour.

### Step 2 · Windows that cost one update

**Pressure.** A sliding hour moved every minute puts each event in 60 windows: 6,944 × 60 ≈ 416,667 updates a second.
**Block.** B-time-window and B-running-aggregate: keep one-minute tumbling buckets per user, each a small running state, one update per event, 6,944 a second; "last hour" is the sum of the latest 60 buckets, added up at read time. A watermark closes a bucket, and an event later than the allowance is corrected in a separate step.
**Cost.** Each read adds 60 small numbers, and a phone with a wrong clock files its event in the wrong minute (D03); use the time the event reached the log where the two disagree.
**Next.** The buckets for 100 million users must be stored and read fast.

### Step 3 · Live values split by user

**Pressure.** 20,000 reads and 6,944 writes a second on one machine, and 40 GB that grows with every new feature.
**Block.** B-record-store and B-hash-partition: one record per user, found by key in one step, placed by a hash of the user id; at 3,000 operations a second per store, planned at 70 percent, that is ⌈26,944 ÷ 2,100⌉ = 13 stores.
**Cost.** A question across users, such as "top buyers this hour", now spans all stores; a very active user is one key on one store.
**Next.** A read must land under 10 ms even when a store is busy.

### Step 4 · A cache for slow features

**Pressure.** Of 50 features, about 45 change at most daily (country, 30-day spend), yet each read fetches them again; a busy store's slow end threatens the 10 ms.
**Block.** B-cache-aside: slow features are read from a cache in front of the store with a 5-minute lifetime; at 90 percent hits, 1 ms for a hit and 5 ms for a miss, the mean is 0.9 × 1 + 0.1 × 5 = 1.4 ms. The last-hour buckets bypass the cache.
**Cost.** A slow feature can be up to 5 minutes old; the model must be trained with the same staleness, or it learns from fresher values than it will see live.
**Next.** Live is solved; training needs the past.

### Step 5 · Every value as of any moment

**Pressure.** Training joins 1 billion past rows with the feature values as they stood at each row's moment; an overwritten store cannot answer, and a join that peeks forward leaks the future into the model.
**Block.** B-versioned-store: every change is appended as (user, feature, version, value) with versions taken from log positions, not machine clocks; the log keeps the arrival time of each position, so a moment maps to a position, and an "as of" read finds the largest version not after that position by binary search, ⌈log₂ 525,600⌉ = 20 steps for a year of minute values.
**Cost.** 36.5 TB a year of history to keep and scan; retention must not drop the versions a retraining needs.
**Next.** Nothing more for this ask: one Region, no cross-user agreement and no money, so no copies across Regions or consensus steps.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| every event, in order per user | B-append-only-log | Kinesis Data Streams |
| last-hour counts at one update each | B-time-window | Managed Service for Apache Flink |
| live values by user | B-record-store, B-hash-partition | DynamoDB |
| slow features under 10 ms | B-cache-aside | ElastiCache |
| values as of any past moment | B-versioned-store | S3 with Athena, or SageMaker Feature Store offline store |

If one store fails, its share of users reads from its copies after a short pause; the last-hour counts can be rebuilt by replaying the log from the last hour, because the log, not the store, is the record.

## Alternatives not taken

- Compute features at request time from the orders table: always fresh, but 20,000 queries a second over raw orders cannot fit in 10 ms. It wins for a few hundred requests a second.
- Sliding windows updated per event: simpler reads, but 416,667 updates a second. It wins with a few hundred events a second.
- Daily snapshots for training: easy, but a model trained on midnight values is served minute values. It wins when every feature changes at most daily.

## The six lenses, one line each

- Operational excellence: alarm on log reader lag and on the age of the newest bucket.
- Security: features are keyed by user id, with no names; training reads a copy with no direct identifiers.
- Reliability: the log can rebuild the live values; stores keep copies in several zones.
- Performance efficiency: one update per event, one key per read, a cache for slow features.
- Cost optimization: history goes to object storage, not to the live store.
- Sustainability: features no model uses are dropped from both stores.

## Referee

D04SameOrder checks that copies applying the same operations in the same order end equal, which is why versions come from log positions. D03Clocks checks that machine clocks cannot order events. The bucket and store sums are proposed: sums.
