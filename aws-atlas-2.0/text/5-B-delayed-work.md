<!-- V5 · 2026-12-22 00:14 CST -->
# B-delayed-work · Delayed and scheduled work

Layer 5 · level 2 · lenses: ops · keep or derive: DERIVE

## The pressure

Close an unpaid order after 30 minutes. Send a reminder in a day. Run the report at 02:00 every night. A machine that sleeps and remembers must never be lost, and at scale machines are lost every day (D01). A process holding a million pending timers in memory loses all of them at its next restart.

## The block

**Picture.** A dated envelope in a filing cabinet, against a clerk who promises to remember. The cabinet is checked every morning, and the promise dies with the clerk.

**Rule.**
- store the work and its due time as data, in a place that survives a restart
- a scheduler finds what is due and hands each item to a queue (B-queue); a worker does it
- the consumer must cope with doing it twice and with doing it late, because two schedulers can both think it is due (D03)
- spread the load: 1,000,000 timers all due at 02:00:00 against workers that take 2,000 a second would need 500 s; spread over 10 minutes they come at 1,667 a second, and fit

**Cost.** Precision. A timer fires about on time, after the scheduler's scan interval plus the wait in the queue. And durable storage for everything pending.

**Breaks when.** Everything is due at the same instant, as at midnight. Or the clock is the local one: on the night the clocks go forward 02:30 never happens, and on the night they go back 01:30 happens twice. Store due times in a universal time and convert only to show them.

**Unlocks.** Nothing stands on it in the tree yet.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Turn a wait into data. The due time is a row; no thread sleeps while it waits, so nothing is lost when a machine is.

**Fact** (AWS, dated). F103: Amazon adds jitter to backoff and to periodic timers and delayed work, and prefers a fixed per-host jitter value to a fresh random one so that overload repeats in a pattern that can be diagnosed.

**Story** `[label: documented]` `[src: src-sqs-delay-blog-2011]`. SQS gained delay queues and message timers, so that a message stays hidden for a set time after it is posted, the same delay for a whole queue or its own delay for each message; the announcement's own example spaces four messages one minute apart (F994).

## On AWS

Pointers only: Amazon EventBridge Scheduler (run a target at a time, or on a schedule) and Amazon SQS (a message can be made to appear later). Look up the delay and the accuracy each one allows.

## In numbers

Drain time at once = 1,000,000 ÷ 2,000 = 500 s. DR-139: spread over 10 minutes = 1,000,000 ÷ 600 = 1,667 a second.

## Referee

D03Clocks runs four processes with drifting clocks and checks that logical and vector clocks respect cause and effect, found from messages and not from clocks, while raw timestamps misorder events (D03).
