<!-- V1 · 2026-12-21 20:06 CST -->
# B-delayed-work · Scheduled and delayed work

Layer 5 · level 2 · lenses: ops · keep or derive: KEEP

## The pressure

Send a reminder 24 hours after each sign-up. A process that sleeps on a million timers loses them all when its machine is replaced, and nobody notices until the reminders stop. The waiting has to live somewhere more durable than one machine's memory.

## The block

**Picture.** A diary. Each job is written on the page of its due time. A clerk turns the pages and hands every job that is due to the work queue.

**Rule.**
- store each job with its due time in a durable place
- a scheduler moves due jobs onto a queue
- a job runs no earlier than its due time, and late by at most the scheduler's step
- the trigger can fire twice, so the job must be safe to repeat

**Cost.** Precision costs work: checking every second costs more than checking every minute. Clocks differ between machines, so "due" is approximate.

**Breaks when.** Everything is due at once. A million reminders set for midnight, handled at 1,600 a second, finish 625 seconds after midnight; a nightly batch of that size needs its times spread on purpose. It also breaks when the job is not safe to repeat and the trigger fires twice.

**Unlocks.** Nothing on the table stands on it yet, and no problem is placed here.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). "At 9 o'clock" is read from some clock, and clocks drift apart. A scheduler can promise "not before", and an upper bound on lateness, but not an exact instant.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. We have read no source on its history.

## On AWS

Pointers only: EventBridge Scheduler (one-time and repeating schedules), SQS (a delay on a message before it can be received).

## In numbers

proposed: jobs=1000000; rate=1600; jobs/rate = 625 seconds before the last midnight job runs.

## Referee

none: cited until the R1 branch is folded. Its class D03Clocks shows that local clocks can put two events in the wrong order.
