<!-- V2 · 2026-12-23 08:30 CST -->
# DS-021 · Log pipeline

## The ask

Gather logs from every server, keep them searchable for a month and cheaply for a year after that. The figures are invented and each is worked out.

- 5 TB of logs a day is 5,000,000,000,000 ÷ 86,400 = 57.9 MB a second.
- At 500 bytes a line that is 115,741 lines a second.
- A month searchable is 5 × 30 = 150 TB of lines, plus their index.
- A year is 5 × 365 = 1,825 TB raw, about 183 TB at a compression of ten to one.
- A search of the last hour answers in seconds; no line is lost when a server dies; a server must never stall because the pipeline is slow.

proposed: lines a second = 5000000000000 ÷ 86400 ÷ 500 = 115741.

## Version 1: one machine

Every server writes to its own files, and people log in to read them with search tools. For ten servers it is enough. It breaks twice: a search across 3,000 servers means 3,000 logins, and a server that dies takes its logs, the evidence of why it died, with it.

## Then, one pressure at a time

### Step 1 · Ship to a log

**Pressure.** Logs must leave the server within seconds, at 57.9 MB a second in all, and arrive in order per server.
**Block.** B-append-only-log: an agent on each server sends batches to an ingest log that gives each batch a position and keeps it for 2 days. Every later stage reads from the log at its own pace and saves its position.
**Cost.** A stage that crashes resumes from its saved position and may write a batch twice; the line's id keeps the duplicate out of search.
**Next.** The pipeline will sometimes be slower than the servers.

### Step 2 · Never stall the server

**Pressure.** The ingest log slows down for ten minutes. An agent that buffers without limit eats the server's memory; one that blocks stops the application.
**Block.** B-backpressure: each agent keeps a bounded buffer, 100 MB on disk, about 86 minutes of one server's share (5 TB ÷ 3,000 servers ÷ 86,400 = 19 KB a second); when it is full, the agent drops debug lines first and counts every line it drops, and reports the age of its oldest unsent line.
**Cost.** In a long outage some lines are lost, but on purpose, counted and of the lowest value. The application never waits on its own logging.
**Next.** Everything that arrives must be kept for a year.

### Step 3 · Keep everything as objects

**Pressure.** 1,825 TB a year will not sit on search machines, and most of it will never be read.
**Block.** B-object-storage: a writer reads the log and puts each server's lines for each five minutes as one compressed object, keyed by day, service and server. A year is about 183 TB at ten to one.
**Cost.** A line in object storage can only be found by fetching whole objects; that is fine for an investigation of last spring, too slow for the last hour.
**Next.** The last month must be searchable in seconds.

### Step 4 · Index the words

**Pressure.** "Every line with order 98213 in the last hour" would read the hour's 115,741 × 3,600 = 417 million lines one by one.
**Block.** B-inverted-index: for each word, keep the list of lines that contain it, cut by day, so a query reads a few lists and merges them. B-secondary-index: also file each line by service and level, so "errors from checkout" reads one small list.
**Cost.** The index costs about as much space as the lines again, and every line is written several times: once, plus once per index. The index lags the log by seconds.
**Next.** The volume itself must be governed.

### Step 5 · Log what logs are for

**Pressure.** One service starts logging every request at debug level and doubles the day's volume to 10 TB.
**Block.** B-three-signals: a log is one record per event and grows with traffic, so counts belong in metrics and the path of one request in a trace. Each service gets a daily volume budget; debug lines are sampled at one in a hundred unless a person turns them on for a while.
**Cost.** A rare event in the sampled lines may be missed; errors are never sampled.
**Next.** The month-old index is the largest part of the bill.

### Step 6 · Age the data out

**Pressure.** Kept searchable for a year, the index would hold 1,825 TB of lines plus their lists, on fast machines.
**Block.** B-cost-levers: delete what nobody uses and move cold data to cheaper storage. Index days older than 30 are dropped; their lines stay as compressed objects, moved after 30 days to a colder class and deleted after a year.
**Cost.** A search older than a month means fetching objects and scanning them, minutes instead of seconds.
**Next.** Nothing more of our own: one Region and no legal hold beyond a year, so no copies across Regions and no locked storage.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| lines leave the server in seconds | B-append-only-log | Kinesis Data Streams or Amazon Data Firehose |
| servers never stall | B-backpressure | the agent's bounded buffer |
| a year kept cheaply | B-object-storage, B-cost-levers | S3 with lifecycle rules |
| a month searchable in seconds | B-inverted-index, B-secondary-index | OpenSearch Service |
| volume kept in check | B-three-signals | CloudWatch metrics for counts |

When the search cluster fails, lines keep flowing into object storage, and the index is rebuilt from the log or the objects. The weak spot is a long ingest outage, which the agents' buffers survive only for a while.

## Alternatives not taken

- Index everything for a year: every search fast, at about twelve times the index. It wins when old searches are daily work.
- No index, scan objects for every search: cheapest, minutes per query. It wins for logs read only after incidents.
- Send logs straight from servers to the search cluster: one stage less, but a slow cluster backs up into every server. It wins below a few hundred servers.

## The six lenses, one line each

- Operational excellence: watch the age of the oldest unsent line on agents and the lines dropped per service.
- Security: scrub secrets and personal data in the agent; search access is granted per service.
- Reliability: object storage keeps every line even when search is down.
- Performance efficiency: recent searches read small lists, not raw lines.
- Cost optimization: index 30 days only; sample debug lines; compress everything.
- Sustainability: logs nobody has searched in a year are deleted, not kept by habit.

## Referee

Q01Units checks that a total counted per second and per day agrees, as in 57.9 MB a second and 5 TB a day. Q04Queue checks that a line near full load waits longer and longer, which is why the agents' buffer is bounded. The storage sums are proposed: sums.
