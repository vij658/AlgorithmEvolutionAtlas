<!-- V3 · 2026-12-22 03:54 CST -->
# DS-071 · Daily usage roll-up for invoices

## The ask

Sum each customer's metered usage from 10 billion events a day into invoices that are exact even when an event arrives twice or a day late. The figures are invented and each is worked out.

- 10,000,000,000 events a day is 10,000,000,000 / 86,400 = 115,741 a second on average (B-sizing).
- 200 bytes an event: 10,000,000,000 × 200 = 2 TB a day.
- Half a percent arrive twice: 0.005 × 10,000,000,000 = 50,000,000 duplicates a day.
- Some arrive up to a day late; the invoice may not be off by a single event.

proposed: events a second = 10000000000 / 86400 = 115741; duplicates a day = 0.005 × 10000000000 = 50000000.

## Version 1: one machine

One service receives each event and adds its quantity to the customer's running total for the month. 115,741 additions a second on one counter table is past one machine, and the totals are wrong in two ways at once: every duplicate is counted twice, and a late event from the 31st lands in the next month.

## Then, one pressure at a time

### Step 1 · Keep every event as it came

**Pressure.** An invoice must be checkable later, and a running total cannot be checked or corrected.
**Block.** B-append-only-log: every event is appended and never changed; totals are computed from the log, so any total can be computed again.
**Cost.** 2 TB a day to keep for as long as an invoice can be disputed.
**Next.** The log holds 50 million duplicates a day.

### Step 2 · A name for every event

**Pressure.** A metering client that got no answer sends the event again; the log cannot tell the two copies apart.
**Block.** B-unique-ids: each event is named where it is made, by the metering host's id and a counter that only rises, with no coordinator.
**Cost.** A host that restarts must not reuse a counter, so it saves the counter or takes a new host id.
**Next.** The summing must use the name.

### Step 3 · Count each name once

**Pressure.** 50,000,000 duplicates a day would overcharge by half a percent.
**Block.** B-idempotent-consumer and B-running-aggregate: the summer keeps a running total per customer, records each event name in the same write as the quantity it adds, and skips a name it has seen.
**Cost.** The set of names seen must cover the late window, two days of 10 billion names, which is why it lives with the partitions in Step 4.
**Next.** One summer for 115,741 events a second is too few.

### Step 4 · Split by customer

**Pressure.** One machine cannot sum 115,741 events a second or hold two days of names.
**Block.** B-hash-partition: events go to partitions by a hash of the customer id, so each customer's events, totals and seen names live in one partition.
**Cost.** One very large customer loads one partition; split it by sub-account if it grows to dominate one.
**Next.** The totals must land in the right day.

### Step 5 · Days by event time, closed late

**Pressure.** An event from 23:59 on the last day of the month arrives on the 1st and is billed in the wrong month.
**Block.** B-time-window: daily windows by the time in the event, kept open for 1 day and 6 hours after the day ends; only then is the day's total final.
**Cost.** Invoices go out 30 hours after the month ends, when the last day closes. An event later than the window goes to a written adjustment on the next invoice, never silently.
**Next.** Final daily quantities become money.

### Step 6 · Quantities into an invoice

**Pressure.** A month of final daily totals per customer must become one bill that matches the price list.
**Block.** B-metered-bill: the bill is the sum, over every metered item, of price times quantity, using the final daily totals and the price in force on each day.
**Cost.** A price change mid-month needs both prices kept with dates; the invoice lists the days so a customer can check it.
**Next.** Nothing more of our own: no low-latency reads, no second Region and no agreement across stores are asked for.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| every event kept and replayable | B-append-only-log | Kinesis Data Streams, with copies in S3 |
| events named at the source | B-unique-ids | id from host and counter |
| duplicates ignored | B-idempotent-consumer | seen names kept with each partition |
| customers spread | B-hash-partition | partition key the customer id |
| days by event time, closed late | B-time-window | Managed Service for Apache Flink |
| totals into money | B-metered-bill | invoice job reading final days |

If a summing partition fails, its totals and seen names are rebuilt by replaying its last two days of log, and because names are checked, the replay adds nothing twice.

## Alternatives not taken

- Batch the whole month from raw files once it ends: simple and exact, but customers see no daily usage. It wins when usage is shown only on the invoice.
- Accept duplicates and refund the measured duplicate rate: cheap, but an average refund is wrong for every single customer. It wins for free tiers.

## The six lenses, one line each

- Operational excellence: compare each day's final total with a recount from the raw files for a sample of customers.
- Security: the invoice job reads totals only; raw events with usage detail are readable by billing staff alone.
- Reliability: totals can always be rebuilt from the log, so a lost partition costs time, never money.
- Performance efficiency: each partition sums its own customers with no cross-partition step.
- Cost optimization: two days of names, not forever; raw events move to a colder class after the dispute window.
- Sustainability: sum once per day, not once per invoice view.

## Referee

D07Idempotency simulates paid requests over a lossy channel and checks that with a key recorded with the effect the balance equals the sum of distinct payments, which is the rule behind exact totals. D03Clocks checks that wall clocks on different machines can misorder events, which is why the day comes from the event and late ones are named, not guessed. The duplicate share is proposed: sums.
