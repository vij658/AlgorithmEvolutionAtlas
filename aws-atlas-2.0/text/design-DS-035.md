<!-- V5 · 2026-12-23 08:41 CST -->
# DS-035 · Distributed counter

## The ask

Count events, such as plays of a song, that arrive at a hundred thousand a second, and show the running total within about a second. The figures are invented and each is worked out.

- 100,000 events a second at the peak: 100,000 × 86,400 = 8.64 billion a day.
- One record in the store takes about 1,000 writes a second, planned at 70 percent: 700.
- An event is about 100 bytes: 100,000 × 100 = 10 MB a second.
- The shown total may lag by a second; no event may be counted twice or lost after it is accepted.

DR-126 is the same sum: sub-counters = ceil(rate ÷ (per key × target)) = ceil(100,000 ÷ (1,000 × 0.7)) = 143.

## Version 1: one machine

One record holds the total, and each event adds one to it. It works at a few hundred events a second. What breaks first is that single record: 100,000 additions a second against one that takes about 700. The whole count is serial work on one key (Q08), so no number of servers in front helps.

## Then, one pressure at a time

### Step 1 · Size it before choosing

**Pressure.** It is not yet clear how far past one record the load is, or what a second of lag means in events.
**Block.** B-sizing: 100,000 a second against 700 per record is 143 times too much; a second of lag is 100,000 events; 10 MB a second of raw events is small in bytes, so the problem is the count of writes, not their size.
**Cost.** The figures are guesses until measured; the design must leave room for three times more.
**Next.** Split the single record.

### Step 2 · Split the counter

**Pressure.** One record takes 700 additions a second and is asked for 100,000.
**Block.** B-hot-key-split: 143 sub-counters, count#0 to count#142, each in its own place; an event adds to one chosen at random, and the total is the sum of all 143.
**Cost.** Reading the total now costs 143 reads, and the store still bills 100,000 writes a second.
**Next.** Most of those writes are adding one.

### Step 3 · Add up before writing

**Pressure.** 100,000 tiny writes a second when the total changes only once a second for the reader.
**Block.** B-write-policy, write-behind, with B-running-aggregate: each of 20 ingest servers (an invented fleet, 100,000 ÷ 20 = 5,000 events a second each) keeps a running sum of its own events in memory and writes it once a second, 20 writes a second instead of 100,000, and the split is no longer needed for load.
**Cost.** Anything not yet written is lost with its server: up to 100,000 ÷ 20 = 5,000 events per crash, which breaks "no event lost".
**Next.** Keep the events safe without writing each one to the counter.

### Step 4 · Log first, count from the log

**Pressure.** Events summed in memory die with the server.
**Block.** B-append-only-log with B-hash-partition: every accepted event is appended to a log split by a hash of the event id into shards; at an invented 1 MB a second per shard planned at 70 percent, ceil(10 ÷ 0.7) = 15 shards. One counting worker reads each shard, sums a second's events, and writes "shard 7: total 81,224,903 up to position 5,512,004" in one write.
**Cost.** A crashed worker restarts from its last written position and recounts the gap; because the write sets a total at a position rather than adding, the recount gives the same number, never a double (D07).
**Next.** "Within a second" needs a rule for late events.

### Step 5 · Count by second, close each second with care

**Pressure.** Events from phones arrive up to a few seconds late; a total that waits for all of them is never within a second.
**Block.** B-time-window: per-second tumbling windows, shown at once as provisional and closed two seconds later; events later than that are added to a correction total.
**Cost.** The number on the screen can rise slightly after it is shown, and a phone with a wrong clock lands its event in the wrong second (D03).
**Next.** Nothing more of our own: the 15 shards are summed by one small reader, the total needs no agreement between copies beyond the log's own, and the ask names no second Region.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| know the load | B-sizing | the sums above |
| one key past its limit | B-hot-key-split, then B-write-policy | 143 sub-counters at first; then each ingest server writes its own sum once a second and the split is no longer needed |
| fewer writes | B-write-policy | sums in each worker's memory |
| nothing lost, nothing doubled | B-append-only-log, B-hash-partition | Amazon Kinesis Data Streams |
| a total within a second | B-time-window | windows in the counting workers |

When a counting worker fails, its shard waits until another worker takes it over from the saved position; the shown total stalls for that shard's share, one fifteenth, and then catches up without a double.

## Alternatives not taken

- Keep the 143 sub-counters and write every event: no log, a large write bill. It wins at a few thousand events a second.
- An estimate instead of a count, sampling one event in a hundred: cheap, but the total is approximate. It wins for view counts no one audits.
- A count once an hour from stored events: exact and simple, an hour late. It wins for billing.

## The six lenses, one line each

- Operational excellence: alarm on how far each worker trails its shard.
- Security: only the ingest role writes events; totals are read-only to the rest.
- Reliability: the log holds every accepted event until it is counted.
- Performance efficiency: 15 writes a second for the totals instead of 100,000.
- Cost optimization: batching cuts the write bill by orders of magnitude.
- Sustainability: drop raw events after the log's retention once totals are final.

## Referee

Q08SpeedUp checks that serial work caps the gain from more workers, which is why one counter record fails at any fleet size. D07Idempotency checks that a repeat has one effect only when it sets rather than adds, the rule of Step 4. The shard and sub-counter counts are proposed: sums.
