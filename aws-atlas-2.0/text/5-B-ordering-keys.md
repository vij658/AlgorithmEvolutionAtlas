<!-- V10 · 2026-12-23 08:03 CST -->
# B-ordering-keys · Ordering keys

Layer 5 · level 4 · lenses: rel · keep or derive: KEEP

## The pressure

An account sees two events: deposit 100, then withdraw 80. In the other order the withdrawal fails. Order matters within an account and does not matter between accounts. One lane for everything keeps a total order but is a serial point (Q08): if a lane takes 1,000 a second and 20,000 arrive, it is 20 times too slow. Many lanes without a rule scramble the order.

## The block

**Picture.** Checkout lanes assigned by customer. One customer's items always go down the same lane, in the order they were put on the belt, and different customers go through at the same time.

**Rule.**
- choose a key: the thing whose events must stay in order, such as an account or an order id
- lane = hash of the key, mod the number of lanes (D08); every message of one key goes to one lane
- one consumer reads a lane at a time, so the lane's order is the order handled
- there is no order across lanes, and none is needed if events on different keys do not affect each other (D04)
- 20,000 a second ÷ 1,000 per lane = 20 lanes if the load were even; keys fall unevenly, so with 1,000 keys (50 a lane on average, spread about 7) the busiest of 20 lanes gets about 1,270 a second and 27 lanes are needed

**Cost.** Parallelism is limited to the number of lanes. A hot key (D08) sits in one lane however many there are: a key with 10 percent of 20,000 is 2,000 a second, twice what a lane takes, and every other key in that lane (about 1 in 20) waits behind it. Changing the number of lanes moves most keys (DR-022 shows 90 percent) and the order is not kept during the move.

**Breaks when.** The key is the wrong one: ordered per user when the rule needs order per order. Or a failed message is retried while later ones of the same key go ahead, which reorders them. Hold the lane until it succeeds or is set aside; a lane held 5 s for one message in a thousand falls from 1,000 a second to 167, so 20,000 a second then needs 120 lanes.

**Unlocks.** Nothing stands on it in the tree yet.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Order is costly. Buy it only where it is needed, for one key at a time, and let everything else run in parallel.

**Fact** (AWS, dated). F007: standard SQS queues guarantee at-least-once delivery and best-effort ordering, so a message can arrive more than once or out of order; the guide says they suit applications that can handle that. Per-key order needs a queue or stream built to give it. F706: The SQS Developer Guide states that a FIFO queue scans the first 120,000 messages to find message groups it can serve, so a large backlog in one group keeps later messages of other groups waiting until it clears. An older article gave 20,000; the guide is the current figure.

**Story** `[label: documented]` `[src: src-kafka-2011]`. In Kafka, presented by LinkedIn in 2011, a topic is split into partitions and each partition is a log to which messages are appended and from which consumers read by offset (F520).

## On AWS

Pointers only: Amazon SQS FIFO queues (a group id as the key) and Amazon Kinesis Data Streams (a partition key). Look up the throughput limit of a group or a shard.

## In numbers

DR-022: hash-mod from 9 lanes to 10 moves 100 × 9 ÷ 10 = 90 percent of the keys. DR-142: lanes = 20,000 ÷ 1,000 = 20.

## Referee

BkOrderingKeys deals keys to lanes, holds a lane for poison messages and checks the 90 percent of DR-022. D04SameOrder replays one command log into three replicas and checks that they end in the same state (D04).
