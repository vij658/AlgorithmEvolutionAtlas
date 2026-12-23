<!-- V5 · 2026-12-23 08:41 CST -->
# DS-040 · Event-driven backend

## The ask

When a user uploads a photo, make thumbnails, tag it and notify followers; run code only when uploads arrive, absorb bursts, and make retries safe. The figures are invented and each is worked out.

- Usually 50 uploads a second; a celebrity event brings 5,000 a second for 2 minutes.
- Handling one upload takes about 2 seconds of work.
- At the burst, 5,000 × 2 = 10,000 handlers would be busy at once; the default is 1,000 concurrent Lambda executions per Region, as read on 2026-12-21 (F016).
- Every upload is handled once in effect, and no upload is silently dropped.

DR-020 is the same sum: minutes to drain = backlog ÷ (drain − arrive) ÷ 60 = 540,000 ÷ (500 − 50) ÷ 60 = 20.

## Version 1: one machine

The upload server does everything inside the request: resize, tag, notify, then answer. It works at a few uploads a second. What breaks first is the burst: 5,000 uploads a second at 2 seconds each is 10,000 requests in progress (Q03), and users wait while their photo is processed.

## Then, one pressure at a time

### Step 1 · Answer now, work later

**Pressure.** 10,000 handlers needed at once against a limit of 1,000, and users waiting 2 seconds for work they do not need to watch.
**Block.** B-queue: the upload server stores the photo and puts one message on a queue, then answers. 1,000 handlers at 2 seconds each take 500 a second; during the 2-minute burst the backlog grows by (5,000 − 500) × 120 = 540,000, and it drains afterwards at 500 − 50 = 450 a second, in 20 minutes.
**Cost.** A thumbnail can be 20 minutes late after a burst; the age of the oldest message is the number to watch.
**Next.** Three different jobs share one queue.

### Step 2 · One event, three subscribers

**Pressure.** A slow notifier holds up thumbnails, and adding a fourth job means changing the upload server.
**Block.** B-pub-sub: the upload publishes one event to a topic; thumbnails, tags and notifications each have their own queue fed by it and fail or lag on their own.
**Cost.** Three queues to watch, and no order between the three jobs; notifications must not assume the thumbnail exists yet.
**Next.** Twenty minutes behind is too slow.

### Step 3 · Grow the handlers with the backlog

**Pressure.** 20 minutes of delay after each burst; the 1,000 default is shared by every function in the account and Region.
**Block.** B-autoscaling: handlers scale with the queue's backlog, up to a ceiling; raising the concurrency limit to 3,000 (a request, granted or not) makes 1,500 a second. The backlog then reaches (5,000 − 1,500) × 120 = 420,000 and drains in 420,000 ÷ (1,500 − 50) = 290 seconds. Each queue's share is capped so one job cannot starve the others.
**Cost.** Thousands of handlers at once can overload what they call, such as the tagging service and the database.
**Next.** Downstream services will say "slow down".

### Step 4 · Back off when a dependency is busy

**Pressure.** The tagging service throttles at the burst; handlers that retry at once keep it throttled.
**Block.** B-retry-jitter: a failed message returns to its queue after a wait that doubles with each try, up to a cap, chosen at random below it, so retries spread out instead of arriving together.
**Cost.** Each retry is a second delivery of the same message, which the next step must make harmless.
**Next.** Messages arrive more than once.

### Step 5 · Doing it twice does nothing

**Pressure.** The queue delivers at least once (F007); a retried notification would tell followers twice.
**Block.** B-idempotent-consumer: thumbnails are written under names made from the photo id and size, so a repeat overwrites the same file; notifications record the event id in the same write that queues the notice, and skip an id already recorded.
**Cost.** Ids are kept for as long as the queue can redeliver.
**Next.** Some messages will never succeed.

### Step 6 · Set aside what keeps failing

**Pressure.** A corrupt photo fails every time; retried forever, it wastes handlers and hides real errors.
**Block.** B-dead-letter: after 5 tries a message moves to a second queue with the reason kept; an alarm watches its size, and its age is read as an early warning (F113), and someone fixes the cause and sends it back.
**Cost.** A dead-letter queue nobody watches is silent loss with a polite name.
**Next.** Nothing more of our own: each upload is independent, so no ordering or agreement is needed, and the ask names no second Region.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| answer at once, work later | B-queue | Amazon SQS |
| one upload, three jobs | B-pub-sub | Amazon SNS or Amazon EventBridge |
| handlers grow with the burst | B-autoscaling | AWS Lambda with an SQS trigger (F016) |
| polite to busy dependencies | B-retry-jitter | visibility timeout with backoff |
| repeats harmless | B-idempotent-consumer | names from ids, a table of handled ids |
| failures set aside and seen | B-dead-letter | SQS dead-letter queues, CloudWatch alarms |

When the tagging service fails for ten minutes, tag messages wait and retry while thumbnails and notifications carry on; after five tries a tag message is set aside, and is replayed once tagging returns.

## Alternatives not taken

- A fixed fleet at the same 3,000 ceiling: no scaling, but at the usual 50 uploads a second only 50 × 2 = 100 handlers are busy and 2,900 sit idle. It wins when bursts are constant.
- Process inside the request: simplest, but users wait and bursts fail. It wins when the work takes milliseconds.
- One queue for all three jobs: fewer parts, but one slow job holds up the rest. It wins for a single job.

## The six lenses, one line each

- Operational excellence: alarm on the oldest message age per queue and on dead-letter volume.
- Security: each handler's role may touch only its own bucket, queue and table.
- Reliability: messages wait in queues instead of failing, and repeats are harmless.
- Performance efficiency: handlers exist only while there is work.
- Cost optimization: pay per handler second, not for idle machines.
- Sustainability: nothing runs between bursts.

## Referee

Q04Queue checks that waits grow without bound when arrivals pass service, which is the backlog of Step 1. D07Idempotency checks that at-least-once delivery plus an idempotent operation gives one effect, the guard of Step 5. The backlog and drain sums are proposed: sums.
