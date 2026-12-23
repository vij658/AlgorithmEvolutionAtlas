<!-- V6 · 2026-12-23 04:43 CST -->
# B-sizing · Back-of-envelope sizing

Layer 1 · level 1 · lenses: cost, perf · keep or derive: KEEP

## The pressure

A new app has ten million users and each does twenty things a day. Before anyone draws a box, someone has to say whether that is a thousand requests a second or a million, because a design for one is wrong for the other: too small, it falls over; too big, it burns money. The number has to come first, and it has to come from arithmetic, not from a feeling.

## The block

**Picture.** A day is 86,400 seconds. Spread the day's total over them like water over a floor: that is the average. The busiest minute is the same water poured into a much smaller bucket.

**Rule.**
- average rate = users × actions ÷ 86,400
- peak rate = average rate × peak factor
- requests in flight = rate × seconds each one takes
- stored per year = events a day × bytes each × 365

**Cost.** The multiplication is exact; the inputs are guesses. Round to one digit, write every input down, and expect to be wrong by a factor of two. That is still enough to tell one machine from a hundred.

**Breaks when.** The peak factor comes from a quiet day. Take 10,000,000 × 20 ÷ 86,400 = 2,314.8 requests a second on average. A launch day at 10 times that is 23,148. If one machine serves 500, the plan needs ⌈23,148 ÷ 500⌉ = 47 machines, not the 5 that the average suggests.

**Unlocks.** B-capacity-planning and B-cost-levers stand on it, and every design on layers 2 to 8 starts from its four numbers: rate, peak, in flight, stored.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Rates, totals and times turn into each other by multiplying and dividing. At 2,314.8 requests a second with each taking 0.2 s, 2,314.8 × 0.2 = 463 requests are inside the system at once, in whatever order they arrive.

**Fact** (AWS, dated). F719: In DynamoDB provisioned mode the bill is per hour for the capacity set, used or not. One read capacity unit covers one strongly consistent read, or two eventually consistent reads, per second of an item up to 4 KB; one write capacity unit covers one write per second of an item up to 1 KB. Item sizes are rounded up to the next unit.

**Story** `[label: documented]` `[src: src-bentley-1984]`. A classic statement of the habit is a 1984 Programming Pearls column, 'The Back of the Envelope', by Jon Bentley. He tells how Bob Martin asked him, in a conversation on software engineering, how much water leaves the Mississippi in a day; Bentley answered from a guessed width, depth and speed, and a footnote sets his answer beside an almanac figure. Martin, the column says, then used quick arithmetic to show that a proposed mail system could work only if a minute had 120 seconds (F880). Its advice is this block's rule: do the sums early, check them twice, and keep a safety factor (F881).

## On AWS

Pointers only: CloudWatch (where real request counts and percentiles are read), the AWS Pricing Calculator (turns quantities into a bill; read the prices there, not here), Service Quotas (the limits a design must stay under).

## In numbers

DR-001: 10,000,000 users × 20 actions ÷ 86,400 s = 2,314.81 requests a second; the checker recomputes it.

## Referee

Q03Little tests Little's law, the rule behind the in-flight count above. Q01Units counts one seeded event log three ways (per-second buckets, per-hour buckets, size times count) and checks that the totals agree exactly (Q01). Q02Distance sends packets over fibre links in an event simulation and checks that no round trip beats the distance floor (Q02). BkSizing recomputes the page's numbers (47 machines against 5), then plays a seeded day whose busiest second beats the average by over six deviations, requests in flight counted two ways, a year of storage tallied by day (averaging its two columns separately gives 2.6 times too much), and capacity units rounded up.
