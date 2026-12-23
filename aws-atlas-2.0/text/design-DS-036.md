<!-- V4 · 2026-12-23 08:41 CST -->
# DS-036 · Web analytics

## The ask

From a firehose of click events, count the page views of every page for every minute, and keep the raw events for questions nobody has asked yet. The figures are invented and each is worked out.

- 5 billion events a day: 5,000,000,000 ÷ 86,400 = 57,870 a second, 173,611 at three times the average.
- An event is about 500 bytes: 5,000,000,000 × 500 = 2.5 TB a day.
- About 200,000 pages are viewed in a typical minute: 200,000 × 1,440 = 288 million counts a day, about 20 bytes each, 5.8 GB.
- A minute's counts should be ready within five minutes; browsers send events late and with their own clocks.

DR-146 is the same sum: memory for open windows = keys × windows × bytes ÷ 10⁶ = 200,000 × 6 × 50 ÷ 10⁶ = 60 MB.

## Version 1: one machine

One database takes each event as a row, and a report runs "count by page and minute" when someone asks. It works for a blog. What breaks first is the insert rate: 173,611 rows a second at the peak; right behind it, 2.5 TB a day makes every report a scan of terabytes.

## Then, one pressure at a time

### Step 1 · Size the firehose

**Pressure.** Choosing parts without the numbers leads to a design too small for the peak or far too dear for the average.
**Block.** B-sizing: 57,870 events a second on average, 173,611 at the peak, 2.5 TB a day in, 5.8 GB a day of counts out. The output is about 430 times smaller than the input, so the work is to reduce early.
**Cost.** The peak factor of three is a guess; a launch day can bring more.
**Next.** Events must be caught before they are counted.

### Step 2 · Catch every event in a log

**Pressure.** 173,611 events a second must be accepted fast, from browsers that will not wait.
**Block.** B-append-only-log: collectors append each event to a log kept for seven days, 2.5 × 7 = 17.5 TB, and return at once. Counters read the log at their own pace and keep their position.
**Cost.** A counter that crashes resumes from its saved position and may count some events twice unless the count and the position are written together.
**Next.** One counter cannot read 173,611 events a second.

### Step 3 · Split by page

**Pressure.** The log and its counters must share the work so that each page's events meet in one place.
**Block.** B-hash-partition: the log is split into shards by a hash of the page address, so all events of one page land on one shard and one counter (D08). At an invented 1 MB a second per shard, planned at 70 percent, the peak of 173,611 × 500 bytes = 86.8 MB a second needs ceil(86.8 ÷ 0.7) = 124 shards.
**Cost.** The home page may carry a tenth of all traffic, 17,361 events and 8.7 MB a second, about twelve times what one shard takes (0.7 MB); hashing cannot spread it, so collectors pre-count it for a second before sending, which keeps its shard within bounds.
**Next.** A count per minute needs a rule for when a minute is over.

### Step 4 · Count by minute, close each minute late

**Pressure.** Events for 12:00 keep arriving at 12:03 from slow phones, and some carry a browser clock an hour out.
**Block.** B-time-window and B-running-aggregate: one-minute windows per page, each holding a running count, by the event's own time, closed when the watermark passes the minute's end plus a five-minute allowance. With six windows open per page (the current minute and five waiting out the allowance) and an assumed 50 bytes for each open count, which holds its key as well as the 20-byte count, the open counts take 200,000 × 6 × 50 bytes = 60 MB of memory. Events later than the allowance go to a nightly correction.
**Cost.** A minute's count is final only after five minutes, and an event with a wild clock lands in the wrong minute (D03); the collector stamps its own receive time beside it, so the worst can be caught.
**Next.** Someone will ask a question the counts cannot answer.

### Step 5 · Keep the raw events, cheaply

**Pressure.** Next quarter someone asks for views by country, a count nobody kept; the log has only seven days.
**Block.** B-object-storage: every hour, the raw events are written from the log as compressed files, one folder per hour, where a query engine can scan them later.
**Cost.** 2.5 TB a day before compression, and queries over months read many files; the lifetime of raw events must be chosen and enforced.
**Next.** Nothing more of our own: the counts merge by addition and need no agreement between copies, and the ask names no second Region.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| sized from the numbers | B-sizing | the sums above |
| every event caught | B-append-only-log | Amazon Kinesis Data Streams |
| one page meets one counter | B-hash-partition | partition key on the page address |
| counts per page per minute | B-time-window | Amazon Managed Service for Apache Flink |
| raw events kept for later | B-object-storage | Amazon S3, queried with Amazon Athena |

When a counter fails, its shard waits in the log; a replacement resumes from the saved position and the affected pages' minutes come out a little late, not wrong.

## Alternatives not taken

- Write every event to files and count once an hour: simple and exact, but an hour late. It wins when nobody needs the minute view.
- Count in the browser and send totals: few events, but totals from millions of browsers cannot be trusted or deduplicated. It wins nowhere for audited numbers.
- Sample one event in ten: a tenth of the cost, but small pages vanish. It wins for trends on big pages only.

## The six lenses, one line each

- Operational excellence: alarm on how far counters trail the log and on events past the allowance.
- Security: strip personal details at the collector; raw files readable only by the analytics role.
- Reliability: the log keeps seven days, so a lost counter loses nothing.
- Performance efficiency: reduce 2.5 TB to 5.8 GB before anything is stored for reporting.
- Cost optimization: raw events go to cheap storage, compressed, with a set lifetime.
- Sustainability: delete raw events after their lifetime.

## Referee

D03Clocks checks that clocks on different machines disagree, which is why windows use a watermark and a lateness allowance. Q01Units checks the rate and size sums of Step 1. The window memory is a proposed: sum.
