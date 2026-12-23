<!-- V3 · 2026-12-23 08:30 CST -->
# DS-006 · Notification service

## The ask

Send email, push and text messages to millions of people without sending any message twice. The figures are invented and each is worked out.

- 3 million notifications an hour on average is 3,000,000 ÷ 3,600 = 833 a second; a campaign brings ten times that, 8,333 a second, for ten minutes.
- At the campaign peak, 60 percent are email (5,000 a second), 35 percent push (2,917) and 5 percent text (417).
- Suppose the text provider takes 100 a second from us. The rest of the 417 must wait.
- A notification may be late by minutes, never sent twice, never silently dropped.

proposed: time to send a ten-minute campaign's texts = 417 × 600 ÷ 100 ≈ 2500 s, about 42 minutes.

## Version 1: one machine

One server takes a request, loops over the recipients and calls the email, push and text providers in turn. For a nightly report to a hundred staff it is fine. It breaks two ways: one slow provider makes every other message wait behind it, and a crash halfway through leaves no record of who was already sent to, so the rerun sends some messages twice.

## Then, one pressure at a time

### Step 1 · Accept now, send later

**Pressure.** A campaign of 8,333 a second arrives faster than any one sender can call providers, and the caller should not wait for delivery.
**Block.** B-queue: a request is stored as one message per recipient and accepted at once; a fleet of workers takes from the front. The age of the oldest message tells how late we are.
**Cost.** Delivery is now later than the request by the queue's age. A message can reach a worker twice (D02).
**Next.** Email, push and text are not equally fast.

### Step 2 · A line per channel

**Pressure.** Text can go at 100 a second and email at thousands. In one shared queue the texts hold the emails behind them.
**Block.** B-pub-sub: a notification is published once to a topic, and the topic puts a copy in a queue per channel, filtered by the channels each person accepts. Each channel's workers run at their own pace and fail on their own.
**Cost.** Three queues to watch instead of one. A person who wants both email and push gets two deliveries, which is meant.
**Next.** Each channel has a provider with its own limit.

### Step 3 · Keep under each provider's limit

**Pressure.** 417 texts a second against a limit of 100. Sending faster only earns refusals, and the refusals come back as more work.
**Block.** B-quota-throttle: a token bucket per provider at its agreed rate; a worker takes a token before each call and waits if none is left. The text backlog grows by 317 a second during the campaign and drains at 100 a second after it.
**Cost.** The campaign's 250,000 texts take about 42 minutes to leave. Urgent texts, such as sign-in codes, need their own bucket and queue so they are not stuck behind marketing.
**Next.** Some provider calls fail even under the limit.

### Step 4 · Retry without stampeding

**Pressure.** A provider has a bad minute and refuses 20 percent of calls. Instant retries from 50 workers add to its trouble.
**Block.** B-retry-jitter: retry only refusals that may pass, wait 100 ms, then 200, 400, up to 10 s, each wait chosen at random below that bound, and stop after five tries.
**Cost.** A message can take a minute longer if each of the five tries waits on a slow answer; the pauses between tries add at most 1.5 s (0.1 + 0.2 + 0.4 + 0.8). Retries must be at most a tenth of all calls, or they become the load.
**Next.** A retry is exactly how a message gets sent twice.

### Step 5 · Never twice

**Pressure.** A worker calls the provider, the provider sends, and the answer is lost; the worker retries and the person gets two texts.
**Block.** B-idempotent-consumer: each notification carries an id fixed at creation. Before calling, the worker records the id as "sending"; after success, as "sent"; a worker that finds "sent" skips. Where the provider accepts our id as a key, it drops the repeat itself. Ids are kept for a day: 72 million at 16 bytes is 1.2 GB.
**Cost.** With a provider that cannot drop repeats, a call that timed out leaves a true doubt: sending again risks a double, not sending risks a loss (D02). We choose to resend for sign-in codes and to skip for marketing.
**Next.** Some messages will never go.

### Step 6 · Put the hopeless aside

**Pressure.** An address that does not exist fails five times out of five and would be retried forever, holding a worker each time.
**Block.** B-dead-letter: after five tries the message moves to a second queue with the last error beside it; an alarm fires on its size and age, and someone fixes or discards it.
**Cost.** The dead-letter queue must be watched, or it is silent loss with a polite name.
**Next.** Nothing more of our own: one Region, no reply handling and no scheduling, so no timers and no copies across Regions.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| accept at once, send later | B-queue | SQS |
| one line per channel | B-pub-sub | SNS with a filter per subscription |
| stay under each provider's limit | B-quota-throttle | a token bucket in ElastiCache shared by the workers |
| survive a provider's bad minute | B-retry-jitter | worker code |
| never twice | B-idempotent-consumer | DynamoDB table of notification ids |
| nothing silently lost | B-dead-letter | an SQS dead-letter queue and a CloudWatch alarm |

When the text provider fails for an hour, texts pile up in their own queue while email and push carry on; afterwards the backlog drains at 100 a second. The weak spot is a timeout on a provider that cannot drop repeats.

## Alternatives not taken

- One queue for every channel: fewer parts, but the slowest provider sets everyone's pace. It wins with one channel.
- Send first, record after: simpler, but a crash between the two sends again. It wins when a duplicate costs nothing.
- A second provider per channel: survives a provider's outage, but two providers make "never twice" harder. It wins when delivery time matters more than duplicates.

## The six lenses, one line each

- Operational excellence: alarm on the age of each channel's oldest message and on the dead-letter count.
- Security: phone numbers and addresses encrypted at rest; workers may read them, the campaign tool may not.
- Reliability: one provider's failure stops one channel, not three.
- Performance efficiency: each channel runs as fast as its provider allows and no faster.
- Cost optimization: texts cost most; prefer push when the person allows it.
- Sustainability: drop notifications that are stale by the time they would send.

## Referee

D07Idempotency checks that a retried payment through a lossy channel is applied once only when the server recognises the repeat, which is the rule of step 5. D02Silence checks that a caller cannot tell a lost reply from a lost request, which is the doubt step 5 leaves open. The backlog and drain times are proposed: sums.
