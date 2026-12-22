<!-- V1 · 2026-12-21 21:52 CST -->
# DS-094 · Cheapest archive that still restores

## The ask

A company must keep 200 TB of records for 10 years and reads them about twice a year. It needs the lowest cost that still returns any record within 12 hours. The figures and prices are invented and each is worked out.

- 200 TB = 200,000 GB, held for 120 months: 200,000 × 120 = 24,000,000 GB-months to pay for (B-sizing).
- About 100,000,000 records of 2 MB each: 200,000,000,000,000 / 2,000,000 = 100,000,000.
- Two reads a year, each of a few records or a few GB; any record back within 12 hours.
- No record may be lost or altered in 10 years.

DR-028 does the same kind of sum: terabytes × price per terabyte-month gives the monthly bill.

## Version 1: one machine

A file server with large disks holds the records and a tape copy goes off-site. For a few terabytes it is cheap and simple. What breaks over ten years is not speed but the machine itself: disks fail, the server ages out twice, and a restore from tape that nobody has tried is a hope, not a plan.

## Then, one pressure at a time

### Step 1 · Price the whole life, not a month

**Pressure.** 24,000,000 GB-months; at a hot price of 0.023 per GB-month that is 4,600 dollars a month and 552,000 over ten years.
**Block.** B-metered-bill: bill = price × quantity over storage held, requests and bytes read. Here storage held is nearly everything; two small reads a year barely register.
**Cost.** Nothing to build, but the cheapest storage line usually brings dearer reads and minimum storage periods, which must be priced too.
**Next.** The one big line is storage held.

### Step 2 · The coldest class that meets 12 hours

**Pressure.** 4,600 a month to keep data read twice a year.
**Block.** B-cost-levers: saving = share cut × the line. A deep archive class at an invented 0.001 per GB-month costs 200 a month, 24,000 over ten years, 96 percent less. Reading a few GB twice a year adds pennies.
**Cost.** Reads take hours instead of milliseconds, and the class's documented retrieval time must be checked against 12 hours before relying on it (M08); unknown is not zero.
**Next.** A cold class can charge for each object as well as each byte.

### Step 3 · Bundle the records

**Pressure.** 100,000,000 small objects; each put, and any extra charge per object in a cold class, is multiplied by a hundred million.
**Block.** B-object-storage: put whole objects, never edit them; bundle records into 1 GB archives, 200,000 bundles of about 500 records each, and keep a small index of record → bundle and position in a hot class: 100,000,000 × 50 bytes = 5 GB, about 0.12 dollars a month.
**Cost.** One record now means fetching its whole bundle, 1 GB instead of 2 MB; the index becomes critical and gets its own copies.
**Next.** Twelve hours is a promise that must be planned, not hoped.

### Step 4 · Write the 12 hours down

**Pressure.** "Within 12 hours" covers finding the record, the class's retrieval wait, the download and the hand-over; any of them can eat the margin.
**Block.** B-recovery-objectives: the recovery time objective is 12 hours for one record; the recovery point objective is one day, since new records are added nightly. The chain is listed and timed: index lookup, retrieval wait, then 1 GB at 100 MB a second = 10 s.
**Cost.** A class whose retrieval time is close to 12 hours leaves no margin; pick one documented well under it, or pay for a faster retrieval option on the two days a year it is needed.
**Next.** A target is only real once a restore has met it.

### Step 5 · A second copy, and restores that are tried

**Pressure.** Ten years is long enough for an account to be compromised or a wrong delete to run; one copy in one place is one decision away from gone.
**Block.** B-backup-restore: keep a second copy in another Region and account, locked against deletion for the ten years; the two real reads a year double as timed restore drills, recorded against the 12-hour target.
**Cost.** The second copy doubles storage to 400 a month, still about 48,000 over ten years against 552,000; a locked copy cannot be deleted early even if the law changes.
**Next.** Nothing more: no traffic to scale, no live copies or routing are asked for.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| price the ten years | B-metered-bill | AWS Pricing Calculator |
| coldest class that meets the target | B-cost-levers | S3 Glacier Deep Archive |
| bundles and a small index | B-object-storage | S3, with the index in S3 Standard |
| a timed 12-hour target | B-recovery-objectives | S3 restore requests |
| a locked second copy, tested | B-backup-restore | S3 Replication to another Region, S3 Object Lock |

If the home Region is lost, the second copy still holds every bundle; the index is kept in both Regions, so a record is found and restored from the copy within the same 12-hour target. Most storage classes keep data across at least three zones (F002), so a zone loss alone loses nothing.

## Alternatives not taken

- Keep everything in a hot class: reads in milliseconds, 552,000 dollars over ten years. It wins when reads are daily.
- Tape kept by the company: can be cheap per terabyte, but the drives, the staff and the untested restores are the company's own. It wins with an existing tape operation.
- One copy only: half the cost, one mistake from loss. It wins only for data the company could lose.

## The six lenses, one line each

- Operational excellence: the twice-yearly reads are timed drills, written down against 12 hours.
- Security: both copies locked against deletion and encrypted; the restore role is narrow.
- Reliability: two Regions, two accounts, several zones each.
- Performance efficiency: 1 GB bundles keep per-object overhead small; the index finds a record at once.
- Cost optimization: about 48,000 dollars over ten years with two copies, against 552,000 hot.
- Sustainability: data rests in the coldest class; nothing runs between reads.

## Referee

Q01Units checks that a total counted three ways agrees, which is the GB-month sum. The price and time sums are proposed: sums with invented prices.
