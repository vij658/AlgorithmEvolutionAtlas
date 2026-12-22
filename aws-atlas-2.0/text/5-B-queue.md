<!-- V8 · 2026-12-22 07:57 CST -->
# B-queue · Queue

Layer 5 · level 1 · lenses: rel, perf · keep or derive: KEEP

## The pressure

For a minute 2,000 requests a second arrive and the workers can do 1,200. A direct call has nowhere to put the difference: the caller waits, times out, or fails. A line between them takes it up. The cost is hidden: the system looks fast to the sender while the work gets later and later.

## The block

**Picture.** A line at a ticket window. People arrive in bursts and are served at a steady pace; the line is what lets the window work at its own speed.

**Rule.**
- producers add to the back, consumers take from the front, and the line has a length
- the backlog changes by (arrivals − service) each second, and it drains only if service is the larger: time to drain = backlog ÷ (service − arrival) (Q01)
- a new message waits backlog ÷ service rate (Q03) and the oldest has waited backlog ÷ arrival rate; age is the number to watch, not length
- a message can be delayed, lost or repeated on its way (D02), so a consumer must expect to see one twice

**Cost.** The line adds waiting time and must itself be run or paid for. Worst of all it hides slowness: nothing fails while the backlog grows, until the messages are too old to matter.

**Breaks when.** Arrivals stay above service. Near full load the wait grows without bound (Q04), at 99 percent busy it is 100 times the service time, and the backlog never drains. It also breaks when work is stale by the time it is reached.

**Unlocks.** B-pub-sub, B-idempotent-consumer, B-dead-letter, B-backpressure, B-delayed-work, B-outbox and B-saga all stand on a queue.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). A queue turns a mismatch of rates in time into a length in space. It smooths bursts at the price of waiting, and it cannot fix a mismatch that lasts.

**Fact** (AWS, dated). F007: standard SQS queues guarantee at-least-once delivery and best-effort ordering, so consumers must handle duplicate and out-of-order messages. F113: Amazon teams alarm on the age of queued messages and on dead-letter queue volume, and a consumer heartbeats or stops before the SQS visibility timeout ends, because otherwise a second consumer can process the same message in parallel. F708: The SQS guide sets the two queue types side by side. A standard queue delivers at least once, so a message may now and then arrive twice, and keeps order only on a best-effort basis. A FIFO queue gives exactly-once processing and first-in-first-out delivery inside each message group. F707: The SQS FIFO quota page states no limit on the number of message groups and an unlimited backlog, but at most 120,000 in-flight messages (received and not yet deleted). At that limit SQS returns no error, though processing may suffer; AWS Support can raise it.

**Story** `[label: documented]` `[src: src-sqs-history]`. AWS's own history says Amazon SQS was first offered as a beta in late 2004 and reached production in 2006, with unlimited queues and items of up to 8 KB; customers came to use it as a buffer between the parts of an application (F526).

## On AWS

Pointers only: Amazon SQS. Look up the visibility timeout, the retention, and how standard and FIFO queues differ before relying on any of them.

## In numbers

proposed: backlog after the pressure's minute = (2000 − 1200) × 60 = 48000 messages.

DR-020 (a later case, workers now at 2,000 a second): a backlog of 3,600,000 drained against 1,200 arriving takes 3,600,000 ÷ (2,000 − 1,200) ÷ 60 = 75 minutes. DR-145: a new message waits 3,600,000 ÷ 2,000 = 1,800 s = 30 minutes.

## Referee

Q03Little checks the rule that ties backlog, rate and waiting time together. Q04Queue runs a one-server queue customer by customer against the formula, and also shows the counter-case of a fixed service time (Q04). D02Silence lists every world of a lossy call (request lost or slow, callee crashing, reply lost) and checks that a caller who hears nothing cannot tell them apart (D02).
