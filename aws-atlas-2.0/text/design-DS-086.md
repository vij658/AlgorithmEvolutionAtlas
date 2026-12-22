<!-- V1 · 2026-12-21 21:47 CST -->
# DS-086 · Halving the cost of stored uploads

## The ask

A service keeps 3 PB of user uploads, and 90 percent are never read after 60 days. Cut the storage bill in half without losing a file or slowing recent reads. The figures and prices are invented and each is worked out.

- 3 PB = 3,000,000 GB; at 0.023 dollars per GB-month that is 3,000,000 × 0.023 = 69,000 dollars a month. Half is 34,500.
- The last 60 days hold 300 TB; at 300 / 60 = 5 TB of new uploads a day. The older 2,700 TB are read rarely: about 0.5 percent of them, 13.5 TB, in a month.
- At about 2 MB a file, 3 PB is 3,000,000,000,000,000 / 2,000,000 = 1.5 billion objects.
- Never lose a file; reads of the last 60 days stay as fast as now; an old file may take a little longer but must still come back.

DR-028 does the same kind of sum: terabytes × price per terabyte-month gives the monthly storage bill.

## Version 1: one machine

Every upload goes into one storage class and stays there forever. That is right for a small service: the bill is small and nothing needs managing. What breaks is the bill itself: it grows with every day of uploads, and 90 percent of it pays a premium for speed that nobody uses.

## Then, one pressure at a time

### Step 1 · Measure what is really read

**Pressure.** "90 percent never read" is a belief; moving 2,700 TB on a belief risks slowing the 10 percent that is.
**Block.** B-sizing: turn the access records into rates by age. Reads of files under 60 days old: most of the traffic. Reads of older files: 13.5 TB a month out of 2,700 TB, 0.5 percent. Both are now numbers, not hopes.
**Cost.** A month of access records must be kept and read first; one month may miss a yearly pattern, such as an anniversary feature.
**Next.** We know what is cold; now what costs money.

### Step 2 · See the bill line by line

**Pressure.** 69,000 dollars a month in one sum hides which line to cut.
**Block.** B-metered-bill: the bill is price × quantity over storage held, requests and bytes read out. Storage held is almost the whole bill here; requests and transfer are small beside it.
**Cost.** Nothing to build, but each lever must now be priced against all three lines, because cheaper storage usually charges more per request and per byte read.
**Next.** The biggest line is storage held, and most of it is cold.

### Step 3 · Move the cold data down

**Pressure.** 2,700 TB of cold data pays the hot price.
**Block.** B-cost-levers: saving = share cut × the line. Keep 300 TB hot at 0.023 (6,900) and move 2,700 TB to a cold class that still answers at once, at 0.004 (10,800): 17,700 dollars a month, a saving of 51,300, 74 percent. Reading the 13.5 TB a month back at 0.03 per GB adds 405.
**Cost.** Moving 1.35 billion old objects at 0.02 dollars per 1,000 costs 27,000 once, repaid in about half a month. Small files may be charged as if larger in some cold classes, so very small files stay hot or are bundled.
**Next.** That move is one-off; new uploads keep arriving at 5 TB a day.

### Step 4 · Let age do the moving

**Pressure.** 5 TB, about 2,500,000 files, turn 60 days old every day; a person cannot move them.
**Block.** B-delayed-work: each file's due time is its upload time plus 60 days, stored with the file; a rule finds what is due each day and moves it. The move repeats harmlessly if it runs twice.
**Cost.** A file read on day 61 pays the colder price for that read; if the old-read share grows, the rule must be revisited.
**Next.** Cheaper storage must not mean weaker storage.

### Step 5 · Keep every file safe

**Pressure.** 1.5 billion objects; a cheaper class that keeps one copy in one zone would put them all behind one place.
**Block.** B-object-storage: expected loss = objects × (1 − durability), and a zone-sized failure needs copies in other zones. Choose only classes that keep data across several zones; most storage classes keep data in at least three zones, while one class keeps it in a single zone (F002).
**Cost.** The single-zone class is cheaper and is ruled out; the saving stays at 74 percent, well over half.
**Next.** Nothing more is needed: the ask has no new traffic, so no fleet, cache or partition steps.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| know what is read, by age | B-sizing | S3 Storage Lens, S3 server access logs |
| see the bill by line | B-metered-bill | Cost Explorer |
| cold data on a cheaper class | B-cost-levers | S3 Glacier Instant Retrieval |
| move by age, every day | B-delayed-work | S3 Lifecycle rules |
| no file lost | B-object-storage | S3 storage classes across several zones (F002) |

The worst expected failure is a cold file that turns hot, as when an old album is shared widely. It still comes back at once, only each read costs more; if a pattern of such reads appears, the age rule moves from 60 days to 90.

## Alternatives not taken

- An automatic class that moves each object by its own reads: no rule to tune, a small monthly fee per object. It wins when the access pattern is unknown or changes often.
- A deep archive class with hours to read back: cheaper still, but old files would no longer come back at once. It wins when users accept a wait.
- Deleting old uploads: the largest saving, but it breaks the promise to users. It wins only where the terms allow expiry.

## The six lenses, one line each

- Operational excellence: one lifecycle rule in a reviewed file and a monthly look at the old-read share.
- Security: the move keeps encryption and permissions; no new copies are made elsewhere.
- Reliability: only classes with copies in several zones (F002).
- Performance efficiency: recent files are untouched; old ones answer at once.
- Cost optimization: 69,000 down to about 18,100 a month including reads, after a one-off 27,000.
- Sustainability: less spare speed is held; bundling tiny files cuts per-object overhead.

## Referee

Q01Units checks that a total counted three ways agrees, which is the sum behind 5 TB and 2.5 million files a day. No class checks the price sums; they are proposed: sums with invented prices.
