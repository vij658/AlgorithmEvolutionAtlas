<!-- V4 · 2026-12-23 14:39 CST -->
# DS-063 · Image thumbnail service

## The ask

Every uploaded image gets thumbnails in three sizes, and viewers anywhere in the world see them in under 100 ms. The figures are invented and each is worked out.

- 400 uploads a second at the peak, three sizes each: 400 × 3 = 1,200 resizes a second.
- A resize takes 0.2 s of one worker: 1,200 × 0.2 = 240 resizes in progress at once (Q03).
- An original of about 3 MB: 400 × 3 = 1,200 MB arriving each second at the peak.
- A viewer 10,000 km away pays at least 2 × 10,000 / 200 = 100 ms for one round trip in fibre (Q02), the whole budget.
- 200,000 thumbnail views a second at the peak.

proposed: resizes in progress = 400 × 3 × 0.2 = 240 (Q03).

## Version 1: one machine

One server takes the upload, resizes it three times while the user waits, writes four files to its disk and serves them. The first number to break is the 240 resizes in progress: one machine has a handful of cores, so uploads queue behind resizing and time out. The second is the 100 ms, which one machine in one place cannot meet for half the world.

## Then, one pressure at a time

### Step 1 · Keep the files off the machine

**Pressure.** 1,200 MB a second of originals (400 × 3 MB), and the thumbnails beside them, on one disk, which is one failure that loses every image.
**Block.** B-object-storage: put each original and each thumbnail as a whole object under a key, image id plus size, in a store that keeps copies for us.
**Cost.** No partial updates; a new thumbnail is a new whole object. Reads now cross the network.
**Next.** The upload is safe once stored, so the resize no longer has to happen while the user waits.

### Step 2 · Resize off the upload path

**Pressure.** 240 resizes in progress cannot run inside upload requests without making uploads as slow as the slowest resize.
**Block.** B-queue and B-worker-pool: the upload stores the original, adds one message, and answers. Workers take messages from the queue; 240 workers are busy at the peak, so a pool of 340 keeps each near 70 percent.
**Cost.** A thumbnail appears a moment after the upload, so the page shows a placeholder until it does.
**Next.** Other teams also want to know about each upload.

### Step 3 · One event, many listeners

**Pressure.** Moderation and search also need each upload, and adding each one to the upload code ties every team's failure to it.
**Block.** B-pub-sub: the upload publishes one event to a topic; each subscriber, the thumbnailer among them, has its own queue and falls behind on its own.
**Cost.** One more hop, and a slow subscriber's queue can grow without anyone noticing unless its age is watched.
**Next.** The peak is not steady, and a pool sized for it is idle most of the day.

### Step 4 · Grow the pool with the backlog

**Pressure.** 340 workers sized for the peak sit mostly idle at night, and a launch above the peak overflows them.
**Block.** B-autoscaling: track backlog per worker against a target, so a growing queue adds workers and an empty one removes them.
**Cost.** Workers take time to start, so the backlog grows during a sudden jump; the queue absorbs it, and the thumbnail is late, not lost.
**Next.** Workers die mid-job, and the queue hands the job to another.

### Step 5 · A repeated job is harmless

**Pressure.** The queue delivers at least once (F007), so a job can run twice after a worker dies or a lease runs out.
**Block.** B-idempotent-consumer: the output key is the image id plus the size, so a repeat writes the same bytes to the same key and nothing doubles.
**Cost.** The repeat still costs a resize; a job that also sends a notification must record that it did, or the user hears twice.
**Next.** Thumbnails exist; the viewer is still far away.

### Step 6 · Serve from near the viewer

**Pressure.** 200,000 views a second from everywhere, and the round trip alone eats 100 ms.
**Block.** B-edge-cache: a nearby location keeps each thumbnail for a long lifetime, since it never changes. At 95 percent hits, 200,000 × 0.05 = 10,000 a second reach the object store.
**Cost.** A deleted image lives on at the edge until removed there too. The first viewer in each place pays the full trip.
**Next.** Nothing more of our own: no ordering, agreement or second Region is asked for, so the managed store and the edge carry the rest.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| originals and thumbnails kept | B-object-storage | S3 |
| resize off the upload path | B-queue, B-worker-pool | SQS, workers on ECS or Lambda |
| several listeners per upload | B-pub-sub | SNS fanning out to SQS |
| pool follows the backlog | B-autoscaling | EC2 Auto Scaling or Lambda concurrency |
| repeats harmless | B-idempotent-consumer | object key from image id and size |
| fast anywhere | B-edge-cache | CloudFront |

If the workers fail entirely, uploads still succeed and the queue holds the work; viewers see placeholders for new images and every old thumbnail keeps loading from the edge and the store.

## Alternatives not taken

- Resize on first view at the edge: no stored thumbnails and no queue, but the first viewer of each size waits for the resize. It wins when most sizes are never viewed.
- Resize inside the upload request: simplest, but uploads wait 0.6 s for three sizes and a slow resize blocks them. It wins at a few uploads a second.

## The six lenses, one line each

- Operational excellence: alarm on the age of the oldest message, not on queue length alone (message age quickly shows consumers are behind, F113).
- Security: uploads go to a private store; viewers read only through the edge; workers can read originals and write thumbnails, nothing else.
- Reliability: a failed resize retries, and a message that fails every time goes aside for a person to look at.
- Performance efficiency: the edge answers 95 percent of views; the store sees 10,000 a second.
- Cost optimization: autoscaling pays for workers by the backlog; originals not viewed for a year can move to a colder storage class.
- Sustainability: make only the three sizes asked for, and resize each once.

## Referee

Q03Little checks on random traces that the number inside a system equals the arrival rate times the time spent, which gives the 240 resizes in progress. D07Idempotency simulates retries over a lossy channel and checks that a key recorded with the effect stops double application, which is the rule behind the output key. The hit rate and the pool margin are proposed: sums.
