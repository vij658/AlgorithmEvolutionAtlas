<!-- V1 · 2026-12-21 20:05 CST -->
# B-idempotent-consumer · Idempotent consumer

Layer 5 · level 2 · lenses: rel · keep or derive: KEEP

## The pressure

A standard SQS queue may deliver the same message more than once. For a log line that is harmless; for "charge this card" it charges twice. A queue cannot promise exactly once, because the reader can always crash between doing the work and saying it is done.

## The block

**Picture.** A clerk with a book of receipt numbers. Before acting on a slip, the clerk looks the number up: if it is there, the slip is thrown away; if not, the clerk acts and writes the number down in the same stroke.

**Rule.**
- effect and key are written in one step: both or neither
- a message whose key is already recorded is acknowledged and skipped
- keys kept = messages a second × retention seconds

**Cost.** A store of seen keys that grows with traffic and must outlive any duplicate. At 2,000 messages a second kept for 7 days that is about 1.2 billion keys, around 48 GB at 40 bytes each. Choosing the key needs care: a retry that the producer makes as a new message needs a key from the business, such as the order id, not the message id.

**Breaks when.** The key is written after the effect instead of with it: a crash between the two runs the effect again on redelivery. It also breaks when keys expire before duplicates stop coming.

**Unlocks.** B-saga; design DS-013.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Delivery at least once plus an effect that is the same when repeated behaves like delivery exactly once. Remove either half and duplicates leak through.

**Fact** (AWS, dated). Standard SQS queues promise at-least-once delivery and best-effort ordering, so consumers must handle duplicates; F007, as of 2026-12-19.

**Story** `[label: unknown]`. We have read no source on its history.

## On AWS

Pointers only: SQS (the queue that may repeat a message), Lambda (consumers that may run twice for one message).

## In numbers

proposed: rate=2000; days=7; bytes=40; rate*days*86400*bytes/1e9 = 48.4 GB of keys.

## Referee

none: cited until the R1 branch is folded. Its class D07Idempotency shows duplicates without a key, exactly once with one, and duplicates again when the key is written late.
