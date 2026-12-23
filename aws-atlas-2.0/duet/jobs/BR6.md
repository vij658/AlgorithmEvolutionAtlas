<!-- V2 · 2026-12-22 18:38 CST -->
# Job BR6: block referees for layer 5, second half (6 blocks)

**CLOSED on Tue 2026-12-22 at 18:39: the lead is writing these referees itself. Never start this seat.** The card stays as the lead's own spec.

ALLOW: referee/Bk*.java referee/INDEX-blocks.csv text/5-B-ordering-keys.md text/5-B-outbox.md text/5-B-pub-sub.md text/5-B-queue.md text/5-B-running-aggregate.md text/5-B-time-window.md

## Why

Four blocks have a referee (eviction and lifetime, consistent hashing, idempotent consumer, circuit breaker); the other 86 have none. A referee is a Java program that plays the block's Rule against a model built another way, so that a wrong Rule or a wrong number fails a check. Layer 5 is time: logs, queues and streams. This job writes the second six; BR5 writes the first six. `BkIdempotentConsumer` and `BkConsistentHashing` are already there: read them first, because the outbox and the ordering keys lean on the same ideas.

Do not start before the refill on Tue 2026-12-22 at 13:00 CST (see `LEAD-ORDERS.md`).

## Read first

1. `duet/BLOCK-REFEREES.md`: how to write one, the same for every BR seat. Follow it exactly.
2. The four worked examples it names, in `referee/`.
3. For each block below, its page `text/5-B-<name>.md`: the Rule lines and "In numbers" are what the class must test. A number marked (page) below is quoted from the page; if it differs from the page, the page wins, and you say so in `/tmp/unsure.txt`.

## Do

One class per block, in this order. The "model" and the "must show" columns are a starting point: you may build a better model, but every number on the page must come out of it, and each class needs a broken variant or a second model so that a check can fail. BR5 runs at the same time and adds its own rows to `referee/INDEX-blocks.csv`: add only yours.

| block | class | model to build | what the program must show |
|---|---|---|---|
| B-ordering-keys | `BkOrderingKeys` | Messages with keys, hash-mod lanes, one consumer per lane; seeded streams | Events of one key are processed in the order they were sent; events of different keys may interleave; the same key always goes to the same lane; going from 9 to 10 lanes moves 90 percent of the keys (page), and while a key moves its events can arrive out of order unless the old lane is drained first (the broken variant) |
| B-outbox | `BkOutbox` | A service that changes a record and publishes a message about it; a crash at every step | The dual write (change, then publish) loses the message or publishes without the change at some crash point: enumerate every crash point; the outbox (the message row written in the same atomic step as the change, a relay that publishes and then marks it sent) always leaves the record and the messages in agreement; the relay may publish twice (crash between publish and mark), so the count of distinct effects equals the count of changes once the consumer is idempotent |
| B-pub-sub | `BkPubSub` | A topic, subscribers that each keep their own position | Every subscriber sees every message in order; a slow subscriber does not slow another (independent positions); a late subscriber sees messages from its start position on; the page's 0.999⁴ = 0.996 (read what it is for) as a closed form against a seeded simulation within mean ± 6 standard deviations |
| B-queue | `BkQueue` | A queue with workers, a visibility timeout and a delete after success; seeded arrivals | Backlog = (arrival − service) × time = (2,000 − 1,200) × 60 = 48,000 (page) and the drain time = backlog ÷ (service − arrival), by a tick run; a message taken and not deleted reappears after the timeout (at least once); a worker crash redelivers; waiting + in flight + done = sent, always |
| B-running-aggregate | `BkRunningAggregate` | Counters, sums and means updated per event, against a recompute from all events; sub-counters | The incremental result equals the full recompute after every event of seeded streams; with a limit of per_key writes a second on one counter, ⌈rate ÷ per_key⌉ sub-counters are needed (the page's 100: read its inputs) and the reader's sum of the parts equals the total; say in the comment which aggregates cannot be kept incrementally (for example a median or a minimum with deletes) |
| B-time-window | `BkTimeWindow` | Tumbling, sliding and session windows; event time against arrival time; a watermark | Each event falls in exactly one tumbling window and in size ÷ slide sliding windows (6 for the page's example); the result per window equals a brute-force scan on shuffled data when the watermark allows the lateness; an event later than the watermark is dropped or sent to an explicit late path; total memberships = events × windows per event |

## Index

Add one row per class to `referee/INDEX-blocks.csv`: `block-id,class,,`. Then run `python3 -I tools/awsatlas.py referee`: it compiles every class, runs the ones listed and writes `checks` and `status` back. Never type those two columns. Never touch `referee/INDEX.csv`.

## Do not

Do not change a Rule, a number, a Fact or a Story on a page: only its Referee part (see `duet/BLOCK-REFEREES.md`). If the program shows a page is wrong, or a block cannot be decided by code, say so in `/tmp/unsure.txt` as that file describes.

## Done when

Every block above has a passing class or a line in `/tmp/unsure.txt` that says why not; `python3 -I tools/awsatlas.py check` prints `CHECK PASSED`. Push a checkpoint after every three classes (`finish BR6`, then `start BR6` again). Write `/tmp/unsure.txt` and run `finish BR6`.
