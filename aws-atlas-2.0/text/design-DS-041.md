<!-- V4 · 2026-12-23 08:41 CST -->
# DS-041 · Data lake

## The ask

Land raw data from every system as it comes, clean it into tables people can trust, and make questions over petabytes cheap to ask. The figures are invented and each is worked out.

- 2 PB stored today; 5 TB a day arrives, mostly app events of about 1 KB.
- 5 TB a day of 1 KB events is 5,000,000,000,000 ÷ 86,400 ÷ 1,000 = 57,870 events a second.
- A year adds 57,870 × 1,000 × 86,400 × 365 ÷ 10⁹ = 1,825,000 GB, about 1.8 PB.
- Analysts ask mostly about recent weeks, a few columns at a time; personal data must reach only those allowed to see it.

DR-134 is the same sum: stored in a year = rate × bytes × 86,400 × days ÷ 10⁹ = 57,870 × 1,000 × 86,400 × 365 ÷ 10⁹ = 1,825,000 GB.

## Version 1: one machine

One large database loads every source each night and answers every question. It works for a few terabytes. What breaks first is size: 2 PB growing 1.8 PB a year is far past one machine, and every question scans data that has nothing to do with it.

## Then, one pressure at a time

### Step 1 · Land everything as objects

**Pressure.** 2 PB, growing, kept for years, in many formats, and never to be lost.
**Block.** B-object-storage: every source writes its raw files to a raw area of an object store, whose standard class is designed for 99.999999999 percent durability across at least three zones (F002), and nothing changes them after they land. Storage and query are now separate, so either can grow alone.
**Cost.** An object store has no tables; something must say what each file holds.
**Next.** App events arrive one by one, not as files.

### Step 2 · Collect events in a log, write them in batches

**Pressure.** 57,870 events a second written as one object each would be 5 billion tiny objects a day, slow to list and slow to read.
**Block.** B-append-only-log: events are appended to a log and written out every few minutes as files of about 128 MB: 5,000,000,000,000 ÷ 128,000,000 = 39,063 files a day. Databases join the same log through their change streams (B-change-stream), so no source needs a nightly dump.
**Cost.** Events reach the lake minutes late, and the writer must not lose or double a batch when it restarts from its saved position.
**Next.** A question about yesterday must not read 2 PB.

### Step 3 · Folders by date

**Pressure.** Without a layout, every query reads everything.
**Block.** B-range-partition: files are kept in folders by source and day, so a question about one day reads one folder, 5 TB, instead of 2 PB: 400 times less.
**Cost.** A question by customer instead of by date still reads many days; a second layout, sorted by customer, costs a second copy.
**Next.** Even one day is 5 TB.

### Step 4 · Clean tables in columns, priced by bytes read

**Pressure.** A query that needs 3 of 50 columns reads all 50 in raw row files, and the bill follows the bytes read.
**Block.** B-metered-bill: the bill is price × quantity, and here the quantity is bytes scanned. A daily job turns raw files into clean tables stored by column, so the same query reads about 3 ÷ 50 = 6 percent: 0.3 TB of the day's 5 TB.
**Cost.** A second copy of the data, and a job that must run every day and be watched.
**Next.** Storage itself grows by 1.8 PB a year.

### Step 5 · Pay less for what is rarely read

**Pressure.** Raw files from three years ago cost as much to keep as yesterday's, and nobody reads them.
**Block.** B-cost-levers: lifecycle rules move raw files older than 90 days to colder storage classes and delete them when their retention ends; clean tables stay in the standard class. Of today's 2 PB, the last 90 days hold 90 × 5 TB = 450 TB, so about 1,550 TB, 78 percent, is old enough to move; the saving is that share of the bytes times the price drop between the classes, read from the current price tables.
**Cost.** A rare question about old raw data waits hours for a restore.
**Next.** The lake now holds everything, including what most people must not see.

### Step 6 · Each person sees what their job needs

**Pressure.** Raw files hold personal details; giving analysts the whole bucket gives them all of it.
**Block.** B-least-privilege: the raw area is readable only by the cleaning job's role; the clean tables drop or mask personal fields; analysts' roles read the clean tables, and every read is recorded (F503).
**Cost.** Requests for wider access must be reviewed, and the masks must be kept in step with new sources.
**Next.** Nothing more of our own: the ask needs no low-latency serving, no agreement between writers and no second Region.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| raw data kept safe | B-object-storage | Amazon S3 (F002) |
| events batched into files | B-append-only-log | Amazon Data Firehose |
| questions read only their days | B-range-partition | folders by date, AWS Glue Data Catalog |
| columns, billed by bytes read | B-metered-bill | Amazon Athena, AWS Glue jobs |
| old raw data cheaper | B-cost-levers | S3 lifecycle rules and storage classes |
| personal data seen by few | B-least-privilege | AWS Lake Formation, IAM, AWS CloudTrail |

When the daily cleaning job fails, the raw area keeps landing data and the clean tables are a day behind; the job reruns from the raw files, which never change.

## Alternatives not taken

- A data warehouse only: fast, tidy questions, but storage and compute grow together and raw data is not kept. It wins at a few terabytes of well-known tables.
- Raw files only, no clean tables: one copy, but every analyst cleans the same mess and every query reads every column. It wins for a lake of one team.
- Keep everything in the standard storage class: simple, and the storage line grows with every year kept. It wins when data is kept only months.

## The six lenses, one line each

- Operational excellence: alarm on late batches and on failed cleaning runs.
- Security: raw data readable by one role; personal fields masked; every read recorded.
- Reliability: raw files never change, so every clean table can be rebuilt.
- Performance efficiency: date folders and columns cut bytes read by 400 and then by about 17.
- Cost optimization: bytes scanned and storage classes are the two lines to watch.
- Sustainability: delete data at the end of its retention.

## Referee

Q01Units checks the rate and size sums, such as 57,870 events a second becoming 1.8 PB a year. No class checks the permission rules; they rest on F503. The batch, scan and file counts are proposed: sums.
