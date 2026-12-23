<!-- V5 · 2026-12-23 08:41 CST -->
# DS-030 · Time-series database

## The ask

Store billions of timestamped measurements, such as the CPU of every server every ten seconds, and answer "show me this series over this time" quickly. The figures are invented and each is worked out.

- 1,000,000 series, one point every 10 seconds: 1,000,000 ÷ 10 = 100,000 points a second.
- A point is about 16 bytes (time and value): 100,000 × 16 × 86,400 = 138 GB a day, about 50 TB a year.
- The usual query is one series over the last hour, 360 points; a dashboard asks for 100 series over a day.
- A query answers in under a second; a year chart must not read 3,153,600 raw points.

DR-135 is the same sum: bytes a day = rate × bytes × 86,400 ÷ 10⁹ = 100,000 × 16 × 86,400 ÷ 10⁹ = 138 GB.

## Version 1: one machine

One relational table with three columns, series, time and value, and an index on series and time. A query for one hour of one series is an index range read. What breaks first is the write rate: 100,000 single-row inserts a second, each updating the index, is beyond one machine; right behind it, 50 TB a year is beyond one disk.

## Then, one pressure at a time

### Step 1 · Append, in batches

**Pressure.** 100,000 inserts a second, each a small random write into an index.
**Block.** B-append-only-log: points are appended to a log in arrival order, which is cheap, and a writer reads the log and stores each series in blocks of, say, ten minutes, 60 points at a time. The store now takes 100,000 ÷ 60 = 1,667 block writes a second.
**Cost.** A point is queryable only once its block is written; recent minutes must be read from the writer's memory or the log. And a writer that crashes resumes from its saved position, so it may write a block twice; blocks are keyed so a repeat overwrites itself.
**Next.** The blocks must be placed on many machines.

### Step 2 · Cut by time

**Pressure.** 50 TB a year does not fit one machine, and old data must be cheap to drop.
**Block.** B-range-partition: one partition per day. A query for the last hour reads one partition; dropping a day of old data drops one partition whole, without deleting rows one by one.
**Cost.** Every write of the day lands on the newest partition: one hot range taking all 1,667 block writes a second, while 364 others sit idle.
**Next.** Today's partition must be spread.

### Step 3 · Spread today by series

**Pressure.** The whole write load sits on today's single partition.
**Block.** B-hash-partition: inside each day the key is the day and a hash of the series mod 16 (the remainder after dividing by 16), so today's writes spread over 16 stores, about 104 block writes a second each, and one series' day is still in one place.
**Cost.** A dashboard of 100 series reads up to 16 stores in parallel and merges; its time is that of the slowest.
**Next.** Long ranges still read too many points.

### Step 4 · Keep summaries by window

**Pressure.** A one-year chart of one series is 365 × 86,400 ÷ 10 = 3,153,600 raw points, far more than a screen shows or a second allows.
**Block.** B-time-window: as each block is written, the writer also adds to one-minute and one-hour summaries per series (minimum, maximum, sum, count). A year chart reads 365 × 24 = 8,760 hourly summaries.
**Cost.** A point that arrives late, from a server whose clock or network lagged, must reopen a closed window or be dropped; the window keeps a lateness allowance of a few minutes.
**Next.** Most of the 50 TB a year is never read again.

### Step 5 · Pay less for old points

**Pressure.** Raw points cost the same to keep on day 300 as on day 1, and almost nobody reads them after two weeks.
**Block.** B-cost-levers: keep raw points 15 days on fast storage, about 15 × 138 GB = 2.1 TB; keep minute and hour summaries for two years; move older raw days to object storage, where a rare query reads them slowly. How far blocks compress depends on the data and is unverified here.
**Cost.** A question about a raw point from last spring takes minutes, not a second.
**Next.** Nothing more of our own: the ask needs no agreement between writers, since each series is written by one, and no second Region.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| 100,000 points a second | B-append-only-log | Amazon Kinesis Data Streams |
| days kept and dropped whole | B-range-partition | Timestream for InfluxDB, or tables per day |
| today's writes spread | B-hash-partition | partition keys on the series |
| year charts from summaries | B-time-window | rollup tables |
| old raw data cheap | B-cost-levers | Amazon S3 storage classes |

When one of the 16 stores for today fails, one sixteenth of the series lose recent points until it returns or is rebuilt from the log, which still holds them; summaries and older days are untouched.

## Alternatives not taken

- Partition by series only: one series' history on one store, but no cheap way to drop old days. It wins when every series is kept forever.
- Store only summaries, never raw points: small, but nobody can zoom into a spike. It wins for billing data where only totals matter.
- One wide row per series per day in a key-value store: simple reads, but a hot series fills one row. It wins at a few thousand series.

## The six lenses, one line each

- Operational excellence: alarm on the gap between the log's head and the writer's position.
- Security: only the agents' role may write; series names hold no secrets.
- Reliability: the log keeps the last 24 hours of points, about 138 GB, even after their blocks are written, so a lost writer loses nothing and a lost store of today is rebuilt from it.
- Performance efficiency: an hour query reads six ten-minute blocks from one partition; year charts read summaries.
- Cost optimization: 15 days on fast storage instead of 50 TB.
- Sustainability: delete raw data nobody has asked for after its retention.

## Referee

Q01Units checks rate × time sums like the 138 GB a day and the 3,153,600 points a year. D03Clocks checks that clocks on different machines disagree, which is why windows need a lateness allowance. The block and summary counts are proposed: sums.
