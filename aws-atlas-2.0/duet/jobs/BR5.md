<!-- V2 · 2026-12-22 18:38 CST -->
# Job BR5: block referees for layer 5, first half (6 blocks)

**CLOSED on Tue 2026-12-22 at 18:39: the lead is writing these referees itself. Never start this seat.** The card stays as the lead's own spec.

ALLOW: referee/Bk*.java referee/INDEX-blocks.csv text/5-B-append-only-log.md text/5-B-backpressure.md text/5-B-change-stream.md text/5-B-dead-letter.md text/5-B-delayed-work.md text/5-B-dependency-order.md

## Why

Four blocks have a referee (eviction and lifetime, consistent hashing, idempotent consumer, circuit breaker); the other 86 have none. A referee is a Java program that plays the block's Rule against a model built another way, so that a wrong Rule or a wrong number fails a check. Layer 5 is time: logs, queues and streams. This job writes the first six; BR6 writes the other six. `BkIdempotentConsumer` is already there: read it first, because several of these blocks assume a consumer that can see a message twice.

Do not start before the refill on Tue 2026-12-22 at 13:00 CST (see `LEAD-ORDERS.md`).

## Read first

1. `duet/BLOCK-REFEREES.md`: how to write one, the same for every BR seat. Follow it exactly.
2. The four worked examples it names, in `referee/`.
3. For each block below, its page `text/5-B-<name>.md`: the Rule lines and "In numbers" are what the class must test. A number marked (page) below is quoted from the page; if it differs from the page, the page wins, and you say so in `/tmp/unsure.txt`.

## Do

One class per block, in this order. The "model" and the "must show" columns are a starting point: you may build a better model, but every number on the page must come out of it, and each class needs a broken variant or a second model so that a check can fail. BR6 runs at the same time and adds its own rows to `referee/INDEX-blocks.csv`: add only yours.

| block | class | model to build | what the program must show |
|---|---|---|---|
| B-append-only-log | `BkAppendOnlyLog` | A log with positions, readers that remember a position, a retention limit; a crash at every step of a reader | Every entry keeps its position for ever; a reader that crashes at any point and resumes from its remembered position sees no gap and no repeat (exhaustive over crash points of a short run, then seeded); a replay from an earlier position gives the same entries; the bytes kept a day = rate × bytes × 86,400 (the page's 86.4 GB: read its inputs); a reader behind the retention limit gets an explicit error, never silence |
| B-backpressure | `BkBackpressure` | A bounded queue between a fast producer and a slow consumer, in ticks | The time to fill = capacity ÷ (in − out): 60 s for the page's 3,000 and 50 (read the exact inputs); with a bound and a push-back signal the queue never exceeds the bound and the producer settles at the consumer's rate; without the bound the depth grows without limit (the broken variant); the age of the oldest item = depth ÷ drain rate (Little) |
| B-change-stream | `BkChangeStream` | A table, an ordered stream of its changes with sequence numbers, and a consumer that keeps a copy | Replaying the stream from empty rebuilds the table exactly; "apply only if the sequence is newer than the one stored" makes seeded shuffles and repeats of the stream still converge to the same copy; the variant without that check diverges (the broken variant) |
| B-dead-letter | `BkDeadLetter` | A queue consumer with a retry limit N and a dead-letter queue; poison messages and transient failures | A poison message is tried exactly N times and then parked; delivered + parked = sent, always (nothing is lost); good messages are not parked when failures are transient, below a failure rate you derive; the page's attempts a day (2,880 against 5: read what they are) come out of N × the poison rate; with no limit a poison message blocks the queue for ever (the broken variant) |
| B-delayed-work | `BkDelayedWork` | A timer wheel and a min-heap of due times, in ticks | Items fire at or after their due time, in due-time order (compare with a sort); an item never fires twice; items spread evenly over a span arrive at the page's rate (1,667 a second: read its inputs); items that share one due time fire in one burst (peak = all of them), and spreading the due times by random jitter keeps the peak under a bound you derive |
| B-dependency-order | `BkDependencyOrder` | A task graph; Kahn's order; cycle detection; the longest path | Every edge goes forward in the order produced; over all 4,096 directed graphs on 4 nodes, Kahn finds an order exactly when brute force over all 24 permutations finds one; a cycle is reported, never looped on; the time to finish = the longest path of durations, and a chain of tasks takes the sum (the page's 20 minutes: read its inputs) |

## Index

Add one row per class to `referee/INDEX-blocks.csv`: `block-id,class,,`. Then run `python3 -I tools/awsatlas.py referee`: it compiles every class, runs the ones listed and writes `checks` and `status` back. Never type those two columns. Never touch `referee/INDEX.csv`.

## Do not

Do not change a Rule, a number, a Fact or a Story on a page: only its Referee part (see `duet/BLOCK-REFEREES.md`). If the program shows a page is wrong, or a block cannot be decided by code, say so in `/tmp/unsure.txt` as that file describes.

## Done when

Every block above has a passing class or a line in `/tmp/unsure.txt` that says why not; `python3 -I tools/awsatlas.py check` prints `CHECK PASSED`. Push a checkpoint after every three classes (`finish BR5`, then `start BR5` again). Write `/tmp/unsure.txt` and run `finish BR5`.
