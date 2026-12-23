<!-- V2 · 2026-12-23 08:30 CST -->
# DS-009 · Video streaming

## The ask

Let millions of people watch the same recorded videos smoothly, on a fast home line or a weak phone signal. The figures are invented and each is worked out.

- 2 million people watch at once at 5 Mbit/s on average: 2,000,000 × 5 Mbit/s = 10 Tbit/s leaving us at the peak (B-sizing).
- 100,000 videos of one hour, each encoded at five quality levels that add up to 12 Mbit/s: 3,600 × 12 Mbit ÷ 8 = 5.4 GB a video, 540 TB in all.
- 1,000 new hours are uploaded a day.
- 20 million viewing hours a day at 5 Mbit/s is 2.25 GB an hour, so 45 PB leave us every day.
- Playback must start within 2 s and never stall on a steady line.

proposed: data out per day = 20000000 × 5 × 3600 ÷ 8 ÷ 1000000 = 45000 TB, against 540 TB stored.

## Version 1: one machine

One server keeps each video as one file and sends it to whoever asks. For a training library watched by a team it works. It breaks on the network: 10 Tbit/s is thousands of times what one machine can send, and a single file at one quality stalls on any line slower than its rate.

## Then, one pressure at a time

### Step 1 · Chunks in object storage

**Pressure.** 540 TB will not fit on a server, and one big file at one quality stalls a phone.
**Block.** B-object-storage: each quality level is cut into 4-second chunks, 3,600 ÷ 4 = 900 per level per hour, and each chunk is an object with a key made of video, level and number. A small index file lists them. The player fetches chunks one by one and picks the level that its measured speed can keep up with.
**Cost.** Millions of small objects instead of thousands of files. A 4-second chunk at 5 Mbit/s is 2.5 MB, so the player must hold a few chunks ahead to ride out a slow moment. The start is quick because the player begins on the lowest level: with an invented 1 Mbit/s, the first chunk is 4 × 1 ÷ 8 = 0.5 MB, which a 5 Mbit/s line fetches in 0.8 s, inside the 2 s start, and then the player climbs.
**Next.** Every viewer still pulls from the one origin.

### Step 2 · Copies near the viewers

**Pressure.** 10 Tbit/s at the origin, and a viewer 8,000 km away pays about 80 ms per chunk request (Q02).
**Block.** B-edge-cache: chunks never change once written, so edge locations keep them as long as they like; a new version gets a new key and nothing needs removing. At 95 percent hits the origin sends 10 × 0.05 = 0.5 Tbit/s.
**Cost.** A video nobody has watched in a region always misses there, so the first viewer of a rare film waits longer. Popular releases should be pushed to the edge before the launch hour.
**Next.** Someone has to make the five quality levels.

### Step 3 · Encode in the background

**Pressure.** 1,000 uploaded hours a day, five levels each, and suppose encoding takes 2 machine-hours per level per video hour: 1,000 × 5 × 2 = 10,000 machine-hours a day.
**Block.** B-queue and B-worker-pool: an upload puts one job per level on a queue; encoder workers take jobs, write chunks to object storage, and mark the job done. 10,000 machine-hours a day is 10,000 ÷ 24 = 417 encoders running all day.
**Cost.** A video appears minutes to hours after upload, depending on the queue's age. A worker that dies mid-job leaves partial chunks, so a level is published only when its index file is written last.
**Next.** The design works; the question now is what it costs.

### Step 4 · Find the biggest line of the bill

**Pressure.** Every part above is cheap compared with one line nobody drew. With invented prices, 540 TB stored at 0.02 dollars a GB-month is 10,800 dollars a month, while 45 PB out a day at 0.02 dollars a GB is 900,000 dollars a day.
**Block.** B-metered-bill: bill = the sum of price × quantity over every metered thing, and the quantity that dominates is data out. So the edge hit rate, the default quality and the bytes per chunk are the cost decisions, not the number of encoders.
**Cost.** Lowering the default quality saves money and loses some viewers; that trade is the business's, not the engineer's.
**Next.** Nothing more of our own: the ask has recorded videos only, no live events and no per-viewer rights, so no low-delay path and no licence servers.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| 540 TB of chunks at five levels | B-object-storage | S3 |
| 10 Tbit/s near the viewers | B-edge-cache | CloudFront |
| 1,000 hours a day encoded | B-queue, B-worker-pool | SQS and an EC2 or AWS Elemental MediaConvert fleet |
| the bill under control | B-metered-bill | AWS Cost Explorer |

When the origin is slow for an hour, viewers of popular videos notice nothing because the edge holds their chunks; rare videos stall. The weak spot is a launch of a new series, which misses everywhere at once unless the chunks are placed at the edge first.

## Alternatives not taken

- One file per quality with byte ranges: fewer objects, but the edge caches big files poorly. It wins for a small library.
- Encode on the first request: no idle encoders, but the first viewer waits minutes. It wins when most uploads are never watched.
- Serve straight from object storage without an edge: fewer parts, but the origin carries 10 Tbit/s and the out-data line. It wins for an internal library.

## The six lenses, one line each

- Operational excellence: watch stalls per viewing hour and start time, not server load.
- Security: signed, short-lived chunk addresses so the library cannot be copied by link.
- Reliability: the edge keeps playing while the origin recovers.
- Performance efficiency: the player picks the level its line can carry.
- Cost optimization: data out dominates; the edge hit rate and default quality are the levers.
- Sustainability: keep the top levels only for videos that are actually watched at them.

## Referee

Q02Distance checks that distance sets a floor under delay, which is why the edge step exists. Q03Little checks the encoder count as rate times time. The bill uses invented prices and, with the encoder count, is a proposed: sum.
