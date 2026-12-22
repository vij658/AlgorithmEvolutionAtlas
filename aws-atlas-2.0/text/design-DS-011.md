<!-- V2 · 2026-12-22 03:54 CST -->
# DS-011 · Photo sharing

## The ask

Accept photo uploads, show them in followers' feeds, and keep them cheaply for years. The figures are invented and each is worked out.

- 5 million photos a day is 5,000,000 ÷ 86,400 = 58 uploads a second, 174 at three times the average (B-sizing).
- An original is 3 MB: 15 TB a day, 5,000,000 × 3 × 365 = 5,475 TB, about 5.5 PB a year.
- 500 million photo views a day: 5,787 a second, 17,361 at the peak.
- A person has 150 followers on average.
- No photo is ever lost; a feed opens in under a second; storage may not grow into the largest line of the bill.

proposed: storage per year = 5000000 × 3 × 365 ÷ 1000000 = 5475 TB.

## Version 1: one machine

One server receives the upload, saves the file to its disk and a row to its database, and serves the file to whoever asks. For a club of a hundred it is perfect. It breaks on storage first: 15 TB a day fills any disk within days, and one disk is one chance to lose every photo.

## Then, one pressure at a time

### Step 1 · Photos as objects, facts as records

**Pressure.** 5.5 PB a year, and a lost disk must not lose a photo.
**Block.** B-object-storage for the bytes: each photo is put once under a key made from a random id and never changed. B-record-store for the facts: one row per photo with its owner, time, caption and key. The phone uploads straight to object storage with a short-lived permission, so the bytes never pass through our servers.
**Cost.** Two writes that must agree: a row whose object never arrived, or an object with no row. Rows are written only after the upload is confirmed, and orphaned objects are swept daily.
**Next.** A 3 MB original is far too big for a feed.

### Step 2 · Make small copies in the background

**Pressure.** A feed of 20 photos at 3 MB each is 60 MB on a phone line. Each photo needs a thumbnail and a screen size, and making them takes about a second.
**Block.** B-queue: the upload adds one job to a queue; workers make two smaller versions, put them as objects, and mark the row ready. At 174 uploads a second and one second each, 174 workers are busy at the peak.
**Cost.** A photo appears in feeds a few seconds after upload. A job can run twice, so a worker overwrites the same keys and nothing doubles.
**Next.** 17,361 views a second now pull small copies.

### Step 3 · Serve copies from the edge

**Pressure.** 17,361 views a second at the peak, from every continent, against one object store far away.
**Block.** B-edge-cache: a photo never changes once written, so edge locations keep each version as long as it is popular. At 95 percent hits, 17,361 × 0.05 = 868 a second reach the store.
**Cost.** A deleted photo stays at the edge until its lifetime ends or it is removed from every location; deletes must ask for that removal.
**Next.** Showing the photos in feeds is the next load.

### Step 4 · Put new photos in followers' feeds

**Pressure.** Building a feed at view time means asking all 150 accounts a person follows, 150 lookups for each of thousands of feed views a second.
**Block.** B-fan-out-write: when a photo is ready, add its id to the feed list of each follower. 58 uploads a second × 150 followers = 8,681 list writes a second, 26,042 at the peak. A feed view is one list read.
**Cost.** An account with millions of followers makes millions of writes per photo; such accounts are merged in at view time instead (see DS-004).
**Next.** The photos keep piling up for years.

### Step 5 · Make old photos cheap

**Pressure.** Most views of a photo come in its first week, yet every year adds 5.5 PB. With invented prices of 0.02 dollars a GB-month for the standard class and 0.004 for an infrequent-access class, one year's originals cost 109,500 dollars a month standard or 21,900 cold.
**Block.** B-cost-levers: move cold data to cheaper storage. Originals older than 30 days move to a colder class by a lifecycle rule; the small copies that feeds show stay where reads are cheap.
**Cost.** Reading from a colder class may cost more, and its terms are unverified here; a viral old photo is carried by its small copies, which stay warm.
**Next.** Nothing more of our own: one Region and no search over photos, so no index and no copies across Regions.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| no photo lost, 5.5 PB a year | B-object-storage | S3 |
| who posted what | B-record-store | DynamoDB |
| small copies made after upload | B-queue | SQS with Lambda or a worker fleet |
| fast views worldwide | B-edge-cache | CloudFront |
| photos in followers' feeds | B-fan-out-write | DynamoDB feed lists |
| years of storage, cheaply | B-cost-levers | S3 lifecycle rules and an infrequent-access storage class |

When the resize workers stop, uploads still succeed and appear in feeds once the queue drains. The weak spot is the pair of writes in step 1, which the daily sweep keeps honest.

## Alternatives not taken

- Make every size at upload time while the person waits: simpler, but the upload takes seconds longer. It wins at a few uploads a minute.
- Make sizes on the first request: no unused thumbnails, but the first viewer waits. It wins when most photos are never seen.
- Keep everything in the standard class: no lifecycle rules, but the bill grows with every year kept. It wins below a few terabytes.
- Name each original by a hash of its bytes (B-content-dedup): the same photo sent twice is stored once, but every upload must be hashed first and one object then belongs to many rows. It wins when many people upload the same files.

## The six lenses, one line each

- Operational excellence: watch the age of the oldest resize job and the share of feed views served from the edge.
- Security: upload permissions last minutes and name one key; private photos get signed, short-lived addresses.
- Reliability: the store keeps the originals; every other copy can be rebuilt from them.
- Performance efficiency: phones get the size they show, never the original.
- Cost optimization: originals go cold after 30 days; small copies stay warm.
- Sustainability: store each original once and delete orphaned objects daily.

## Referee

Q03Little checks that the number busy equals the arrival rate times the time each takes, which gives the 174 resize workers. Q01Units checks that a total counted per second and per day agrees, as in 15 TB a day. The bill figures use invented prices and are proposed: sums.
