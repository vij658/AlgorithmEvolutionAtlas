<!-- V7 · 2026-12-23 08:03 CST -->
# B-time-window · Time windows

Layer 5 · level 2 · lenses: perf · keep or derive: DERIVE

## The pressure

Count the orders per minute. By whose clock? The time an event happened is stamped by a device, the time it arrives is stamped by us, and they differ, because phones go offline and networks reorder (D03). A window by arrival time puts a late event in the wrong minute. A window by event time must decide how long to wait for stragglers.

## The block

**Picture.** Closing the books for the month. After a set date late invoices go to next month's adjustment, because otherwise the books never close.

**Rule.**
- tumbling windows: fixed and not overlapping, 60 s each
- sliding windows: overlapping, 60 s long every 10 s, so each event falls in 60 ÷ 10 = 6 windows and costs six updates; 1,000 events a second is 6,000 updates a second
- watermark: the stream's best guess of how far event time has got; a window closes when the watermark passes its end plus the lateness allowance
- an event later than the allowance is dropped or corrected in a separate step

**Cost.** Waiting for stragglers delays every answer by the allowance: 5 minutes of allowance means results 5 minutes late. A short allowance drops more events. Windows also need memory: 1,000,000 keys × 6 windows × 100 bytes is 600 MB with no allowance, 3,600 MB with five minutes.

**Breaks when.** The event time itself is wrong, as with a phone whose clock is an hour out (D03). Or the watermark is read as a promise; it is a guess, and a later straggler always can come.

**Unlocks.** Nothing stands on it in the tree yet.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). You cannot know that you have seen every event up to a time. Windows trade lateness of the answer against completeness of it, and the allowance is the dial.

**Fact** (AWS, dated). F454: A CloudWatch alarm builds each data point over a period and examines the latest N data points; it enters ALARM when at least M of them breach the threshold, not necessarily in a row, which makes an M-out-of-N alarm. For periods of a minute or longer it is evaluated every minute over a sliding window. Its states are OK, ALARM and INSUFFICIENT_DATA, the last when data is missing or too thin. High-resolution alarms can use periods of 10, 20 or 30 seconds and are evaluated every 10 seconds.

**Story** `[label: documented]` `[src: src-flink-windows-2015]`. A December 2015 post on the Apache Flink site explains that a sensor stream never ends, so no final sum exists, and a rolling sum hides change over time. Windows cut it into finite groups: tumbling ones that do not overlap, sliding ones that do, and ones of a fixed count (F620).

## On AWS

Pointers only: Amazon Kinesis Data Streams carries the events; the windowing is done by the processing service you choose. Look up how that service treats late events.

## In numbers

DR-146: window memory = keys × windows per event × bytes = 1,000,000 × 6 × 100 = 600 MB. Updates = 1,000 × 6 = 6,000 a second.

## Referee

Q01Units counts one seeded event log three ways (per-second buckets, per-hour buckets, size times count) and checks that the totals agree exactly (Q01). D03Clocks runs four processes with drifting clocks and checks that logical and vector clocks respect cause and effect, found from messages and not from clocks, while raw timestamps misorder events (D03). BkTimeWindow counts the windows an event falls in (1 tumbling, 6 sliding: 6,000 updates a second at 1,000 events), the memory for a million keys (600 MB with no allowance, 3,600 MB with five minutes), the stragglers a short allowance drops, the delay equal to the allowance, and an hour-ahead clock, which makes the watermark drop later events.
