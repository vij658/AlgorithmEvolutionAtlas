<!-- V9 · 2026-12-23 05:01 CST -->
# B-idempotent-consumer · Idempotent consumer

Layer 5 · level 2 · lenses: rel · keep or derive: KEEP

## The pressure

A queue delivers at least once (F007), so now and then the same message arrives twice. A consumer that charges a card for each message charges twice. With one repeat in a thousand at 2,000 messages a second that is 2 double charges a second, 172,800 a day. The repeat cannot be prevented; its effect can.

## The block

**Picture.** A light switch marked "on" against one that toggles. Pressing "on" twice leaves the light on. Or a receipt book: the clerk looks for the receipt number before stamping.

**Rule.**
- every message carries an id that stays the same across redeliveries
- before acting, look for the id; record it in the same atomic write as the effect, so a crash cannot leave one without the other
- or choose operations that repeat harmlessly: set the balance to a value, not add ten to it
- keep the ids at least as long as the queue can still redeliver; 2,000 a second for one day is 172.8 million ids, about 2.8 GB at 16 bytes each

**Cost.** A lookup and a write per message, and storage for the ids over the window. Expire them by time instead of keeping them for ever.

**Breaks when.** The id check and the effect are separate steps and a crash falls between them: the effect is done twice, or never. Or the id changes on retry, so the check never matches. Or the window is shorter than the redelivery time.

**Unlocks.** B-saga: each step and each undo must be safe to repeat.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Delivery at least once plus an operation that has the same effect when repeated behaves as if delivery were exactly once (D07). The guarantee lives in the consumer, not in the wire.

**Fact** (AWS, dated). F007: standard SQS queues guarantee at-least-once delivery and best-effort ordering, so messages may repeat or reorder. F104: Many AWS APIs accept a caller-supplied request identifier (ClientToken in EC2). A repeat with the same identifier gets a reply with the same meaning as the first success, and the AWS SDK and CLI create an identifier when the caller gives none and reuse it on retries. F105: When a known request identifier arrives with different parameters, the service returns a validation error. It stores the original parameters with the identifier, records the identifier and the change atomically, and keeps the record only for a limited time. F705: SQS FIFO drops a message as a duplicate when it arrives with the same deduplication ID within the 5-minute deduplication interval. The sender can set the ID, or turn on content-based deduplication so SQS hashes the body to make it. SQS keeps tracking the ID even after the message is received and deleted.

**Story** `[label: documented]` `[src: bl-13, src-sqs-standard]`. AWS's article on idempotent APIs imagines a singleton workload whose launch gets no reply, perhaps from a network timeout: whether it is running is unclear, a blind retry might start a second one, and finding out first is costly and still uncertain (F488). A queue puts the same doubt on the receiving end: a standard SQS queue promises delivery at least once, so a message may arrive twice (F007). The cure the article gives is to record an identifier with the work, so that a repeat with the same identifier changes nothing more (F104, F105).

## On AWS

Pointers only: Amazon SQS (message ids, and deduplication on FIFO queues) and AWS Lambda (a function can run more than once for one message). Look up the deduplication window and the retry behaviour of each.

## In numbers

DR-140: duplicate charges a day = 2,000 × 0.001 × 86,400 = 172,800. DR-141: ids to keep = 2,000 × 86,400 = 172,800,000, × 16 bytes = 2.8 GB.

## Referee

BkIdempotentConsumer runs five handlers through crashes and late copies; only an id stored with the effect in one write, or a set-a-value operation, comes out exact. D07Idempotency checks the axiom beneath it with retried payments over a lossy channel (D07).
