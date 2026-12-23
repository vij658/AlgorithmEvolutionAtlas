<!-- V4 · 2026-12-23 08:52 CST -->
# DS-064 · Clickstream collection

## The ask

Collect click events from 5 million browsers and publish hourly counts per page within 10 minutes after each hour ends. The figures are invented and each is worked out.

- 80,000 events a second at the peak; in a peak hour that is 80,000 × 3,600 = 288,000,000 events.
- An event of about 500 bytes: 80,000 × 500 = 40 MB a second arriving.
- An average of 30,000 a second over a day: 30,000 × 86,400 = 2,592,000,000 events, 1.3 TB a day (B-sizing).
- A click may be lost now and then, but a count must not double; the counts are ready by minute 10 of the next hour.

proposed: events in a peak hour = 80000 × 3600 = 288000000 (Q01).

## Version 1: one machine

One web server receives the clicks and adds one to a counter per page in its memory, writing the totals out on the hour. It breaks first on the 80,000 a second: one machine cannot parse that many requests, and when it restarts mid-hour that hour's counts are gone.

## Then, one pressure at a time

### Step 1 · Many collectors

**Pressure.** 80,000 events a second is more than one machine parses; if one collector takes 5,000 a second, 80,000 / 5,000 = 16 are needed, 23 at 70 percent busy.
**Block.** B-stateless-fleet: collectors only check an event and pass it on, keep nothing, and sit behind a balancer, so any one can take any click.
**Cost.** Twenty-three machines to run; a collector that dies drops only the events in its hands.
**Next.** The counting cannot live in the collectors any more.

### Step 2 · Write every click to a log

**Pressure.** A counter in memory dies with its machine, losing up to an hour of 288,000,000 events.
**Block.** B-append-only-log: collectors append each event; counters read the log in order and keep their position, so after a crash a counter resumes from where it was and nothing is lost.
**Cost.** A counter that crashes between counting and saving its position counts some events twice, so the position and the counts are saved together.
**Next.** One log takes every event, and its single writer point is now the limit.

### Step 3 · Split the log

**Pressure.** 40 MB a second on one log; if one partition takes 5,000 events a second, 16 would run every partition at its limit at the peak, so the log is planned at 70 percent: 80,000 / 3,500 = 23. The home page alone, with a fifth of all clicks, is 16,000 a second.
**Block.** B-hash-partition: spread events by a hash of the browser id, not the page, so the home page spreads over every partition. Each partition's counter keeps a running partial count per page (B-running-aggregate), and a last small step adds the 23 partials together.
**Cost.** A count per page now has 23 parts to add. Changing the number of partitions moves browsers between them mid-hour.
**Next.** The counts are per hour, and an event can reach the log after its hour ends.

### Step 4 · Close each hour on event time

**Pressure.** Clicks from a slow phone arrive minutes late; counting by arrival time puts them in the wrong hour.
**Block.** B-time-window: tumbling one-hour windows keyed by the time in the event; a watermark closes an hour 5 minutes after it ends, and the partials are summed and published by minute 10.
**Cost.** Events later than 5 minutes miss the published count. They are counted into a small correction that is published with the next hour.
**Next.** Someone will ask to recount a day with a new rule.

### Step 5 · Keep the raw events cheaply

**Pressure.** 1.3 TB a day kept in the log is costly, and a recount needs months of clicks.
**Block.** B-object-storage: every few minutes the log's events are written as large files to an object store, by day and hour, and the log keeps only a few days.
**Cost.** A recount reads files, not the live log, and takes hours; small files would make it slow, so the files are written large.
**Next.** Nothing more of our own: no ordering per user, no second Region and no agreement between stores is asked for.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| 80,000 events a second taken in | B-stateless-fleet | EC2 Auto Scaling behind Application Load Balancer |
| no event lost to a crash | B-append-only-log | Kinesis Data Streams |
| hot pages spread | B-hash-partition | partition key from the browser id |
| hourly counts by event time | B-time-window | Managed Service for Apache Flink |
| months of raw clicks | B-object-storage | S3 via Data Firehose |

When a counter fails, another takes its partitions and replays from the last saved position; the hour's count is a few minutes later, not wrong.

## Alternatives not taken

- Count in the browser and send totals: far fewer events, but a closed tab loses its counts and totals cannot be checked. It wins when only rough counts matter.
- Partition by page: no partial counts to add, but the home page alone overloads one partition. It wins when traffic is spread evenly over pages.
- Batch every hour from the raw files: simple, but a peak hour is 288,000,000 × 500 bytes = 144 GB, which is 720 s, 12 minutes, for one reader at an invented 200 MB a second, so every hour needs a fleet of readers started and finished inside the ten minutes. It wins when counts can wait a day.

## The six lenses, one line each

- Operational excellence: alarm when the newest published hour is more than 10 minutes late, which is what users feel.
- Security: events carry no personal data beyond a random browser id; the raw files are encrypted and readable only by the analytics role.
- Reliability: the log keeps several days, so a broken counter is fixed and replayed without loss.
- Performance efficiency: hashing by browser keeps every partition near 3,500 a second, 70 percent of its limit, so no partition runs hot.
- Cost optimization: raw clicks live in large files in object storage, and old ones move to a colder class.
- Sustainability: collectors scale down at night, when traffic is a fraction of the peak.

## Referee

D08Hashing checks that a million distinct keys spread evenly over buckets while a skewed mix of requests does not, which is why the partition key is the browser and not the page. Q01Units counts a seeded log of events by second, by hour and by size times count and checks that the three agree, which is the arithmetic of the hourly totals. The partition count is proposed: sums.
