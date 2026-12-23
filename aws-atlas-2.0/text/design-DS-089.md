<!-- V3 · 2026-12-23 09:05 CST -->
# DS-089 · Retrieval step before a language model

## The ask

Answer staff questions from 2 million internal documents by first finding the 10 most relevant passages and then asking a language model. New documents must be findable within an hour. The figures are invented and each is worked out.

- 2,000,000 documents of about 20 passages each: 40,000,000 passages.
- Each passage keeps a vector of 768 numbers of 4 bytes: 40,000,000 × 768 × 4 = 122.9 GB, plus the word index.
- 1,000 staff asking 20 questions each in an 8-hour day: 20,000 / 28,800 = 0.69 a second, about 2 at three times that (B-sizing). Load is small; size, freshness and access are the pressures.
- A Monday upload of 2,000 documents brings 40,000 passages at once; at 50 ms of work each that is 40,000 × 0.05 = 2,000 worker-seconds.
- Nobody may receive a passage from a document they cannot open.

proposed: index size in GB = 2000000 × 20 × 768 × 4 / 1000000000 = 122.88 (Q01).

## Version 1: one machine

One machine holds every passage in memory and compares the question with each of them, keeping the best ten. For a few thousand documents it answers in a blink. What breaks first is the work per question, 40,000,000 comparisons, and soon after the memory: 123 GB does not fit in a modest machine.

## Then, one pressure at a time

### Step 1 · Index instead of scan

**Pressure.** 40,000,000 passages compared for every question.
**Block.** B-secondary-index and B-inverted-index: build a second arrangement of the same passages by what they contain, a list of passages for each word and vector neighbourhoods, so a question looks up a few thousand candidates instead of reading all 40 million.
**Cost.** Every new passage is now a write to the store and to the index, and the index lags the store, so a document added a minute ago may not be found yet.
**Next.** The index returns thousands of candidates; the model wants ten.

### Step 2 · Keep only the best ten

**Pressure.** About 10,000 candidates per question, each with a score; sorting them all is waste when only ten matter.
**Block.** B-ranked-index: keep a heap of the best ten seen so far; each candidate costs about log₂ 10, under 4 steps, so 10,000 candidates take about 40,000 small steps.
**Cost.** Scores from words and from vectors are on different scales and must be blended; a poor blend shows the wrong ten.
**Next.** The index no longer fits on one machine.

### Step 3 · Split the index, ask every part

**Pressure.** 123 GB of vectors against machines with about 40 GB of memory to spare: ⌈123 ÷ 40⌉ = 4 shards at the least.
**Block.** B-scatter-gather: send each question to all 4 shards in parallel, take the best ten from each, and merge 40 into 10. Set a deadline; if one shard is slow past its 95th percentile, ask its copy as well.
**Cost.** Every question touches every shard: if each is slow 5 percent of the time, 1 − 0.95⁴ = 18.5 percent of questions wait on a slow one (Q07). At 2 questions a second this is fine for staff; at thousands a second, one question in five waiting on a slow shard would be a steady stream of slow answers.
**Next.** Search works; new documents must get in within the hour.

### Step 4 · A line for new documents

**Pressure.** 40,000 passages arrive at once on a Monday, 2,000 worker-seconds of splitting and scoring, and the hour starts now.
**Block.** B-queue and B-worker-pool: each new or changed document is a message; workers take them at their own pace. Workers needed to finish in an hour = 2,000 ÷ 3,600 = 0.56, so two workers drain it in about 17 minutes with one to spare.
**Cost.** A queue repeats a message now and then, so writing a passage twice must leave one copy (keyed by document and passage number). Watch the age of the oldest message, not the length.
**Next.** Finding is fast and fresh; it must also be allowed.

### Step 5 · Only what the asker may open

**Pressure.** Some of the 2,000,000 documents are restricted, such as pay reviews; handing a forbidden passage to the model leaks it in the answer.
**Block.** B-identity-permission: each passage carries the groups allowed to open its document; every search names the asker, and each shard filters by those groups before ranking, so the ten are the best ten the asker may see.
**Cost.** Permission changes must reach the index fast too, inside the same hour; filtering after ranking would sometimes leave fewer than ten.
**Next.** Nothing more: two questions a second need no autoscaling, and the ask names no second Region.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| find candidates without a scan | B-secondary-index | OpenSearch Service |
| keep the best ten | B-ranked-index | OpenSearch Service |
| 123 GB over several machines | B-scatter-gather | OpenSearch Service shards |
| new documents within the hour | B-queue, B-worker-pool | SQS, Lambda |
| only what the asker may open | B-identity-permission | IAM Identity Center groups |

When one shard fails, its copy answers; if both copies of one shard are gone, the answer is built from three shards and marked partial, so staff are told that some documents could not be searched.

## Alternatives not taken

- Send whole documents to the model with no retrieval: no index to run, but 2,000,000 documents cannot fit in any prompt. It wins for a few dozen documents.
- Word search only: simpler and exact, but misses passages that say the same thing in other words. It wins when staff search by codes and names.
- Rebuild the whole index nightly: simple, but new documents wait up to a day. It wins when the hour does not matter.

## The six lenses, one line each

- Operational excellence: alarm on the age of the oldest new-document message and on the share of partial answers.
- Security: per-passage groups filtered inside each shard; the asker's identity on every search.
- Reliability: each shard has a copy; a missing shard gives a marked partial answer, not a wrong one.
- Performance efficiency: a few thousand candidates per question, a heap of ten, four shards in parallel.
- Cost optimization: two small workers for new documents, scaled up only on big uploads.
- Sustainability: passages of deleted documents are removed from the index the same hour.

## Referee

Q07FanOut checks that a request waiting on n parallel calls is slow with chance 1 − (1 − p)ⁿ, which gives the 18.5 percent. The index size and worker sums are proposed: sums.
