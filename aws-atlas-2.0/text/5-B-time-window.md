<!-- V1 · 2026-12-21 20:06 CST -->
# B-time-window · Counting in time windows

Layer 5 · level 2 · lenses: perf · keep or derive: KEEP

## The pressure

"How many hits in the last five minutes?" At 10,000 events a second, keeping every event and counting on each question means walking 3,000,000 events per question. The answer only needs counts, not the events themselves.

## The block

**Picture.** A row of 300 jars, one for each second of the last five minutes. Each event drops a bean in the jar for its second; the oldest jar is emptied as a new one starts. The answer is the beans in all jars.

**Rule.**
- fixed windows: count per window of length w
- sliding window: the sum of the last few small buckets, kept as a ring
- memory = number of buckets, not number of events
- a window closes after an allowed lateness; later events are dropped or sent aside

**Cost.** Bucket size sets the precision: one-second jars answer "the last five minutes" to within a second. Choosing between event time and arrival time is a real decision, and event time needs a rule for late arrivals.

**Breaks when.** Events arrive later than the allowed lateness. A phone offline for 10 minutes sends its events after a window that allowed 2 minutes has closed, so they miss their window. Clocks on devices also differ, so an event can claim a second it did not happen in.

**Unlocks.** Problems LC-0933 and LC-0362.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). A count over a span is the sum of counts over its parts, so the parts can be summed as they fill. Timestamps from local clocks can be wrong, so event time is a claim by the sender.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. We have read no source on its history.

## On AWS

Pointers only: Kinesis Data Streams (the ordered stream that windowed counts are usually read from).

## In numbers

proposed: rate=10000; seconds=300; rate*seconds = 3,000,000 events against 300 buckets.

## Referee

Q03Little tests a rate-and-time identity on traces. The R1 branch adds Q01Units, which checks totals by second and by hour, the arithmetic buckets rely on.
