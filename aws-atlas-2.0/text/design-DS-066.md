<!-- V4 · 2026-12-23 08:52 CST -->
# DS-066 · Late-arriving phone events

## The ask

Phones send usage events whenever they find a signal, some of them three days late. Daily reports must be useful the next morning and exactly right once the late data is in. The figures are invented and each is worked out.

- 50 million phones, 200 events each a day: 50,000,000 × 200 = 10,000,000,000 events a day, 115,741 a second on average (B-sizing).
- About 400 bytes an event: 10,000,000,000 × 400 = 4 TB a day.
- By 8 a.m. the next day 98 percent of a day's events have arrived; the last 2 percent, 0.02 × 10,000,000,000 = 200,000,000 events, trickle in over three days.
- A phone that lost its connection resends, so an event can arrive twice.

proposed: events still missing at the morning report = 0.02 × 50000000 × 200 = 200000000.

## Version 1: one machine

One server receives events, adds each to a table, and at 8 a.m. sums yesterday by the time the event arrived. It breaks on the rate first, 115,741 a second, and on the meaning next: an event made on Monday that arrives on Wednesday is counted as Wednesday's, so no daily report is ever right.

## Then, one pressure at a time

### Step 1 · Write everything down in arrival order

**Pressure.** 115,741 events a second must be kept before any counting, and a crash in a counter must not lose them.
**Block.** B-append-only-log: receivers append each event to a log; readers keep their position and resume after a crash. Arrival order is all the log promises.
**Cost.** The log holds events in the order they came, not the order they happened; every later step must sort that out.
**Next.** Resent events now sit in the log twice.

### Step 2 · Give each event a name

**Pressure.** A phone that never got an answer sends the same 50 events again; counted twice, the report is wrong forever.
**Block.** B-unique-ids: the phone makes its device id once, from 122 random bits, the block's second way, so no machine numbers are handed out and no coordinator is asked, and it names each event by that id and a counter that only rises. The chance that two of 50,000,000 phones share an id is about 50,000,000 × 49,999,999 / 2, divided by 2 to the power 122: roughly 2 in 10 to the power 22. B-idempotent-consumer: the counter skips a name it has already counted.
**Cost.** Random bits give no order, which costs nothing here because Step 3 orders by the event's own time. The set of names seen must be kept for at least three days, the longest delay: 10,000,000,000 × 3 = 30,000,000,000 names, at 20 bytes each (16 for the device id, 4 for the counter) 600 GB, so it is kept per day and per partition, and a day's names are dropped when that day is three days old.
**Next.** The count must go into the day the event happened.

### Step 3 · Count by the time on the phone

**Pressure.** 200,000,000 events of yesterday arrive after the morning report; counted by arrival, they land in the wrong day.
**Block.** B-time-window: daily windows keyed by the event's own time. At 8 a.m. the window for yesterday is published as provisional with the share of data it is believed to hold.
**Cost.** A phone clock can be wrong by hours (D03). Events stamped in the future or earlier than three days are put in a separate bucket and reported, never silently moved.
**Next.** The late 2 percent must still reach the right day after the report is out.

### Step 4 · File raw events by event day

**Pressure.** A recount of Monday on Thursday needs every Monday event, including those that arrived on Tuesday and Wednesday.
**Block.** B-object-storage: every few minutes the log's events are written as large files into a folder for their event day, so a late Monday event lands in Monday's folder.
**Cost.** A day's folder keeps growing for three days, so it is never finished until the last recount.
**Next.** Someone must decide when each day is recounted.

### Step 5 · Recount on a timetable

**Pressure.** Without a schedule a day stays provisional forever, or is recounted every hour at great cost.
**Block.** B-delayed-work: when a day closes, store three due times as data: recount at one day, at two days and at three days and six hours after it ends. The last recount is marked final.
**Cost.** Three full recounts of 4 TB each per day; the jobs must be safe to run twice, because a scheduler can fire twice, and due times use one fixed zone so a clock change does not skip one.
**Next.** Nothing more of our own: the ask needs no low-latency answer per phone, no agreement and no second Region.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| 115,741 events a second kept | B-append-only-log | Kinesis Data Streams |
| resent events counted once | B-unique-ids, B-idempotent-consumer | event id from the phone |
| days counted by event time | B-time-window | Managed Service for Apache Flink |
| raw events filed by event day | B-object-storage | S3 |
| recounts at one, two and three days | B-delayed-work | EventBridge Scheduler |

If the counting stops for a day, the raw files are complete in object storage and the scheduled recounts rebuild every report from them.

## Alternatives not taken

- Wait three days before any report: always right, but useless the next morning. It wins for billing, where only the final number counts.
- Count by arrival time: simple and final at once, but every day is wrong by the late share. It wins when events never arrive late.

## The six lenses, one line each

- Operational excellence: show on every report whether it is provisional or final, and alarm when a recount is missed.
- Security: the phone id is replaced by a random token before events reach the analytics folders.
- Reliability: the raw files can rebuild any day, so a bad count is corrected by the next recount.
- Performance efficiency: recounts read one day's folder, not the whole history.
- Cost optimization: three recounts a day is a choice; dropping the second one cuts a third of the recount work.
- Sustainability: phones batch events and send when they have a signal, so radios wake less often.

## Referee

D07Idempotency simulates retries over a lossy channel and checks that a key recorded with the effect stops double counting, which is the rule behind the event names. D03Clocks runs processes with drifting clocks and checks that wall clocks can put a cause after its effect, which is why phone times are checked before they place an event. The late share is proposed: sums.
