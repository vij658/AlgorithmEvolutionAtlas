<!-- V4 · 2026-12-23 08:30 CST -->
# DS-015 · Metrics and alerting

## The ask

Collect numbers from every machine every few seconds, keep them, draw them, and wake a person when they go wrong. The figures are invented and each is worked out.

- 50,000 machines with 200 series each is 10 million series.
- One point every 10 s per series: 50,000 × 200 ÷ 10 = 1,000,000 points a second.
- A point of 16 bytes (time and value) is 16 MB a second, 1.38 TB a day raw.
- Keep 10-second points for 15 days (20.7 TB) and 1-minute points for a year.
- A graph of the last hour opens in a second; an alarm fires within two minutes of trouble.

proposed: points a second = 50000 × 200 ÷ 10 = 1000000.

## Version 1: one machine

Every machine sends its numbers to one server, which appends them to a file per series and draws graphs from the files. For a team with twenty servers it is enough. It breaks on writes: a million points a second, each to its own file, is far beyond one disk, and the server's own restart leaves a hole in every graph.

## Then, one pressure at a time

### Step 1 · Land points in a log first

**Pressure.** A million points a second arrive in bursts, and a slow store must not make agents drop data.
**Block.** B-append-only-log: agents send points in batches to an ingest log, which gives each batch a position and keeps it for a day. Writers to the store read the log at their own pace and record the position they reached.
**Cost.** A point is visible in graphs a few seconds after it is sent. A writer that crashes re-reads from its saved position, so a point can be written twice and the store must keep one value per series and time.
**Next.** One store cannot take a million writes a second.

### Step 2 · Split by series

**Pressure.** Suppose one store node takes 100,000 points a second planned at 70 percent: 1,000,000 ÷ 70,000 = 14.3, so 15 nodes.
**Block.** B-hash-partition: place each series on a node by a hash of its name and labels, so one series is always on one node in time order, and series spread evenly (D08).
**Cost.** A graph that sums one number over all 50,000 machines must ask every node. A new label that multiplies the series count lands everywhere at once.
**Next.** A year of 10-second points would be 504 TB; nobody looks at that grain after a few weeks.

### Step 3 · Roll up in windows

**Pressure.** One year at 10 s is 10,000,000 series × 8,640 points a day × 365 × 16 bytes = 504 TB, and a graph of a year would read 8,640 × 365 = 3.15 million points per series.
**Block.** B-time-window: as points arrive, a job adds them into tumbling windows of one minute per series, keeping minimum, maximum, sum and count. A window closes when the stream's watermark passes its end plus 30 s of lateness. A year of 1-minute rollups is 10,000,000 × 1,440 × 365 × 16 bytes = 84 TB for one value a window, and 4 × 84 = 336 TB for the four kept.
**Cost.** A point later than 30 s misses its window and must correct it separately. An average of averages is wrong, which is why sum and count are kept, not the mean. The saving is mostly in what a graph reads, 1,440 × 365 = 525,600 points a series for a year instead of 3.15 million, and less in bytes.
**Next.** Storage is now sized; the danger is the series count itself.

### Step 4 · Keep metrics as metrics

**Pressure.** A developer adds the customer id as a label on a request counter: with 1 million customers, each machine's one series becomes up to a million, so 50,000 machines could make up to 50 billion series, 5,000 times the 10 million the store was sized for.
**Block.** B-three-signals: a metric's size depends on the number of series and the rate of points, not on traffic; a per-request detail belongs in a log or a trace. The ingest refuses a new series once a service passes its agreed series budget and reports which label caused it.
**Cost.** Teams have to send per-customer questions to logs, which are slower to query.
**Next.** The numbers must now wake someone, but only when it matters.

### Step 5 · Page on what users feel

**Pressure.** 10 million series could each have a threshold, and an alarm on CPU at 90 percent pages people at 3 a.m. while every user is fine.
**Block.** B-alarm: alarm on the error ratio against the objective. With 99.9 percent over 30 days, an error ratio of 0.01 empties the budget in 30 × 0.001 ÷ 0.01 = 3 days; page when the burn would empty it before anyone would notice, open a ticket when it is slow.
**Cost.** Fewer alarms means a cause can go unnoticed until users feel it; that is deliberate, and causes stay on dashboards.
**Next.** The last pressure is the bill.

### Step 6 · Delete what nobody reads

**Pressure.** Kept forever, raw points add 504 TB a year, and most are never read twice.
**Block.** B-cost-levers: delete what nobody uses and move cold data to cheaper storage. Raw points live 15 days, 1-minute rollups a year in a colder class, and hourly rollups after that.
**Cost.** An investigation of last spring sees minutes, not seconds.
**Next.** Nothing more of our own: one Region, no per-customer billing from metrics, so no exact counting and no copies across Regions.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| a million points a second, buffered | B-append-only-log | Kinesis Data Streams |
| room for 10 million series | B-hash-partition | Timestream for InfluxDB, or a self-run store on EC2 |
| a year of history at a minute | B-time-window | a rollup job on Lambda or Managed Service for Apache Flink |
| no series explosion | B-three-signals | CloudWatch Logs for per-request detail |
| pages that mean something | B-alarm | CloudWatch alarms |
| a bill that does not grow forever | B-cost-levers | S3 lifecycle rules for old rollups |

When the store is down, points wait in the log for a day and fill the graphs when it returns; alarms are blind meanwhile, so the alarm path must watch the ingest itself. The weak spot is a label that explodes the series count.

## Alternatives not taken

- Have each machine keep its own numbers and poll it: no ingest, but a dead machine takes its history with it. It wins for a few hundred machines.
- Keep every raw point for a year: full detail, 504 TB. It wins when audits require it.
- Alarm on every resource threshold: catches causes early, and wakes people for nothing. It wins nowhere at night.

## The six lenses, one line each

- Operational excellence: the metrics system watches its own ingest age and series count.
- Security: agents write only their own machine's series; label values are checked for secrets.
- Reliability: the log buffers a day, so a store outage leaves no gap.
- Performance efficiency: graphs of long ranges read rollups, never raw points.
- Cost optimization: raw points for 15 days only; a series budget per service.
- Sustainability: points nobody has read in 90 days are candidates to stop collecting.

## Referee

D08Hashing checks that series spread evenly over nodes. Q01Units checks that rates and totals agree across seconds and days, as in 16 MB a second and 1.38 TB a day. The storage and node counts are proposed: sums.
