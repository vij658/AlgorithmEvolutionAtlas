<!-- V6 · 2026-12-23 08:03 CST -->
# B-running-aggregate · Running aggregate

Layer 5 · level 3 · lenses: perf · keep or derive: KEEP

## The pressure

Web analytics (DS-036) counts page views per page per minute from billions of events a day. Answering "how many views did this page get?" by reading the day's events again each time means rereading billions of rows for one number. A distributed counter (DS-035) must report a total within a second while 100,000 events a second arrive.

## The block

**Picture.** A turnstile with a clicker. Nobody keeps a list of everyone who passed; each person adds one, and the number is always ready to read.

**Rule.**
- keep a small state per key and update it as each event arrives: a count adds 1, a sum adds the value, a mean is sum / count
- for a window, keep one sum per time bucket (B-time-window), add the new bucket and drop the oldest; a moving average (LC-0346) is this
- per-pair totals, such as journey times between two stations (LC-1396), are one sum and one count per pair
- write the state to the record store (B-record-store) now and then, so a restart resumes instead of rereading
- a median cannot be kept this small: LC-0295 needs two heaps that hold every value

**Cost.** The state must survive a crash, so it is checkpointed. An event delivered twice is counted twice unless the counter remembers what it has applied. An event that arrives after its window closed must be dropped or used to correct a published number.

**Breaks when.** The answer is not built from parts: a median, a high percentile or a distinct count needs all the values, or an approximation. It also breaks on one hot key. If one record takes 1,000 updates a second (a given here, not a measured limit), a single counter cannot take 100,000; split it into 100 sub-counters (as in B-hot-key-split) and add them up on read.

**Unlocks.** Nothing stands on it in the tree yet. It is kept because LC-0295, LC-0346, LC-1396, DS-035 and DS-036 need it.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). If an answer can be updated from the previous answer and one new event, the events need not be kept. Count, sum, minimum and maximum can; median and percentiles cannot.

**Fact** (AWS, dated). Amazon logs first and computes aggregate metrics from the logs later, and it watches high percentiles of latency, not just averages, F203, as of 2026-12-21. In plain words: a running total cannot give a high percentile, which needs the values, so the logs are kept and the aggregates recomputed from them.

**Story** `[label: documented]` `[src: src-chan-variance]`. Chan, Golub and LeVeque studied how to compute a variance: the textbook one-pass formula subtracts two large, nearly equal sums and can lose most of its digits, while updating formulas adjust a running mean instead (F618). Two batches kept as count, mean and sum of squared deviations can be merged with a correction term (F619).

## On AWS

Pointers only: Amazon Kinesis Data Streams (the events, split by key), Amazon Managed Service for Apache Flink (keeps the per-key state and its checkpoints) and Amazon CloudWatch metrics (sums and percentiles per period).

## In numbers

proposed: sub-counters = ceil(rate / per_key), with rate = 100,000 updates a second and per_key = 1,000, gives 100.

More drills: DR-089, DR-090.

## Referee

BkRunningAggregate checks kept counts, sums and extremes against a recount, a restart from a saved state with its offset (an offset saved apart from the state loses or doubles events), the mean of two windows (10.89108911 from the sum and the count, not 55 from averaging the two means), that a median needs every value, 100 sub-counters for a hot key, and a textbook variance losing its digits against the updating form.
