<!-- V2 · 2026-12-22 03:54 CST -->
# DS-065 · Sliding-window fraud score

## The ask

Score each card payment for fraud from that card's spending over the last 10 minutes and the last 24 hours, answering within 50 ms. The figures are invented and each is worked out.

- 3,000 payments a second; in 10 minutes that is 3,000 × 600 = 1,800,000 payments to remember.
- In a day, 3,000 × 86,400 = 259,200,000 payments, from about 20 million distinct cards.
- Per card, ten one-minute buckets for the short window and twenty-four one-hour buckets for the long: 20,000,000 × 34 = 680,000,000 counters, about 10.9 GB at 16 bytes each.
- A score within 50 ms; a payment the score never saw is a hole a fraudster can use.

proposed: counters held = 20000000 × (10 + 24) = 680000000; bytes = 680000000 × 16 = 10.9 GB.

## Version 1: one machine

One server receives each payment, adds it to a table of payments, and scores it by summing that card's rows from the last 10 minutes and 24 hours. At 259 million rows a day the 24-hour sum scans thousands of rows for a busy card, and the 50 ms is gone; the table also grows without end.

## Then, one pressure at a time

### Step 1 · Record each payment once, in order

**Pressure.** 3,000 payments a second must feed the counters and the audit trail, and losing one leaves a gap in a card's history.
**Block.** B-append-only-log: every payment is appended to a log; the counters read it in order and keep their position, so a restart resumes without loss.
**Cost.** The counters lag the log by a moment, so a score reads totals that may miss the last second of payments.
**Next.** Two payments of one card on two readers could be added in different orders.

### Step 2 · One lane per card

**Pressure.** A burst of ten payments on one card in one second, read by different readers, can be counted out of order or twice.
**Block.** B-ordering-keys: the card number is the key; every payment of one card goes to one lane, read by one reader at a time, so each card's counters change in order.
**Cost.** A card with a sudden flood of payments, the very case of fraud, loads one lane; the lane is fast enough for one card at a time.
**Next.** The counters themselves, 10.9 GB, do not fit one machine with room to grow.

### Step 3 · Spread the counters

**Pressure.** 680,000,000 counters and 3,000 updates a second on one machine leave no headroom and one failure.
**Block.** B-hash-partition: counter state is spread by a hash of the card, the same hash as the lanes, so the reader of a lane owns that lane's cards.
**Cost.** A lookup must go to the right partition; moving partitions means moving state.
**Next.** Summing ten minutes on every payment is still too slow.

### Step 4 · Buckets, not rows

**Pressure.** A sum over the last 24 hours of rows costs one read per payment the card made.
**Block.** B-time-window and B-running-aggregate: keep sliding windows as buckets, ten one-minute and twenty-four one-hour; a payment adds to the current buckets, and a score adds 10 plus 24 numbers.
**Cost.** The window edge is as coarse as a bucket: the 24-hour total may include up to an hour extra.
**Next.** Most cards pay once and are never seen again that day.

### Step 5 · Forget idle cards

**Pressure.** Without an end, counters for every card ever seen pile up past 680 million.
**Block.** B-eviction-ttl: each card's counters carry a lifetime of 24 hours from the last payment; an expired card simply has no history, which is the truth.
**Cost.** A card idle for 25 hours starts again from zero, so the long window cannot catch a pattern slower than a day.
**Next.** The score must still answer in time when a partition is slow.

### Step 6 · A deadline on the score

**Pressure.** A slow partition makes the score late, and the payment cannot wait past 50 ms.
**Block.** B-timeout: the score call gets 40 ms, chosen from the slow end of normal; past it the payment is decided by a simple rule, such as approving below a small amount.
**Cost.** A decision without history; a fraudster who can make the store slow can use the rule. Count timeouts and alarm when they rise.
**Next.** Nothing more of our own: no agreement across Regions or between stores is asked for.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| every payment recorded in order | B-append-only-log, B-ordering-keys | Kinesis Data Streams, partition key the card |
| counters spread | B-hash-partition | ElastiCache cluster |
| 10-minute and 24-hour sums | B-time-window | per-card buckets in the cache |
| idle cards forgotten | B-eviction-ttl | key expiry in ElastiCache |
| answer within 50 ms | B-timeout | client timeout in the scoring service |

If a counter partition is lost, its cards score from the rule until it is rebuilt by replaying the last 24 hours of the log for those cards.

## Alternatives not taken

- Query the payments table for each score: exact windows, but the scan grows with the card's activity and breaks the 50 ms. It wins at a few payments a second.
- A single counter per card, reset each day: tiny, but it cannot see the last 10 minutes. It wins when only daily limits matter.

## The six lenses, one line each

- Operational excellence: alarm on how far the counters lag the log, and on the share of decisions made by the fallback rule.
- Security: card numbers are replaced by tokens before they enter the log; only the scoring role reads counters.
- Reliability: counters can always be rebuilt from 24 hours of the log, so a lost partition costs time, not truth.
- Performance efficiency: a score adds 34 numbers from memory instead of scanning rows.
- Cost optimization: expiry keeps the memory to active cards; the log keeps a day plus margin, not forever.
- Sustainability: the work per payment is fixed at 34 additions, whatever the card's history.

## Referee

D04SameOrder runs replicas of a small ledger in every order of six operations and checks that the same order gives the same state while different orders can differ, which is why each card has one lane. D02Silence lists every world of a lost or slow request and checks that silence cannot tell them apart, which is why the score needs a deadline and a rule for after it. The counter memory is proposed: sums.
