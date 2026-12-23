<!-- V3 · 2026-12-23 08:52 CST -->
# DS-061 · Breaking-news alert to every phone

## The ask

A news app sends one breaking-news alert to 50,000,000 phones. Every phone that is awake should have it within two minutes, phones in their owner's quiet hours should get it in the morning instead, and no phone may ever get the same alert twice. The figures are invented and each is worked out.

- 30 percent of phones are in quiet hours at any moment, so 50,000,000 × 0.7 = 35,000,000 alerts must go now.
- 35,000,000 in 120 s is 291,667 sends a second; each send to the phone makers' push service takes about 20 ms.
- The push service allows this app 500,000 sends a second (an invented limit), shared by everything the app sends.
- About 1 send in 100 fails with a "busy" answer and may succeed if tried again.

DR-005 is the same kind of sum as step 2: requests in flight = rate × seconds each.

## Version 1: one machine

One server reads the list of phones and sends to each in turn. At perhaps 1,000 sends a second, 50,000,000 / 1,000 = 50,000 s, almost 14 hours. What breaks first is time: the news is old before most phones hear it, and if the server restarts half-way, it starts again from the top and half the phones get it twice.

## Then, one pressure at a time

### Step 1 · One publish, many small batches

**Pressure.** One loop over 50,000,000 phones cannot be shared out or resumed.
**Block.** B-pub-sub: the editor publishes the alert once, and the sending system is one of its subscribers. B-queue: a splitter turns it into batch messages of 1,000 phones each, 35,000 for the awake phones, put on a queue that any number of senders can take from; the other 15,000 batches wait for Step 6.
**Cost.** A queue delivers at least once (F007), so a batch can be handed out twice.
**Next.** The batches are ready; enough senders must take them.

### Step 2 · Enough senders for two minutes

**Pressure.** 291,667 sends a second at 20 ms each.
**Block.** B-worker-pool: senders in flight = rate × time = 291,667 × 0.02 = 5,833 at once, spread over many machines, each taking batches from the queue.
**Cost.** At least 5,833 senders for two minutes, idle the rest of the day; they must be started ahead or run on a service that starts quickly.
**Next.** Those senders share the push service's limit with everything else the app sends.

### Step 3 · Stay inside the push service's limit

**Pressure.** The limit of 500,000 a second is shared with everyday notifications; if both run at once and exceed it, sends are refused and retried, adding load.
**Block.** B-quota-throttle: a token bucket in front of the senders holds breaking news to 400,000 a second and leaves the rest for everything else; a sender without a token waits instead of sending.
**Cost.** At 400,000 a second the 35,000,000 go in 35,000,000 / 400,000 = 88 s, inside the two minutes, but the margin is not large. Filling the bucket takes 400,000 × 0.02 = 8,000 senders in flight, so the pool of step 2 grows from 5,833 to 8,000; 5,833 alone would use the whole 120 s. A second big alert at once would queue behind the first.
**Next.** A batch handed out twice would send 1,000 alerts twice.

### Step 4 · Never send one alert twice

**Pressure.** A sender crashes after 600 of its 1,000; the queue hands the batch to another sender, which starts again.
**Block.** B-idempotent-consumer: before each send, write "sent" for (alert, phone) only if no such mark exists; a second sender meets the mark and skips. 50,000,000 marks × 16 bytes = 800 MB, kept for a day.
**Cost.** The push service cannot share a transaction with the mark, so a crash between mark and send loses that one alert rather than repeating it: the ask prefers a rare miss to a repeat.
**Next.** Some sends fail for reasons that pass.

### Step 5 · Retry the busy answers, gently

**Pressure.** 1 send in 100 is refused: 35,000,000 × 0.01 = 350,000 retries; sent back at once, they arrive in the same second as the rest and are refused again.
**Block.** B-retry-jitter: retry only "busy", never a bad address; wait 100, 200, then 400 ms, chosen at random up to that bound; stop after three tries; and cap retries at 10 percent of sends, 40,000 a second.
**Cost.** A phone whose sends keep failing gets the alert a second or two late, or, after three tries, not at all.
**Next.** The 15,000,000 sleeping phones are still waiting.

### Step 6 · Morning delivery for quiet hours

**Pressure.** 15,000,000 phones in quiet hours; if all get their alert at 7:00 in their own zone, each zone's wake-up is a new spike, such as 3,000,000 in one second.
**Block.** B-delayed-work: each sleeping phone's alert is stored with a due time, its owner's 7:00 written in universal time, and handed to the queue when due; each zone's wake-ups are spread over 10 minutes, 3,000,000 / 600 = 5,000 a second. An alert more than 12 hours old by morning is dropped.
**Cost.** Stored alerts for 15,000,000 phones, and a scheduler that may fire twice, which the step 4 mark already makes harmless.
**Next.** Nothing more: no splits or agreement beyond the per-phone mark are needed.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| one publish, split into batches | B-pub-sub, B-queue | SNS, SQS |
| 8,000 sends in flight | B-worker-pool | Lambda or ECS consumers of the queue |
| inside the push service's limit | B-quota-throttle | the senders' shared token bucket |
| never twice | B-idempotent-consumer | DynamoDB conditional writes, with item expiry after a day |
| busy answers retried with jitter | B-retry-jitter | the AWS SDK retry settings, or the senders' own code |
| morning delivery for quiet hours | B-delayed-work | EventBridge Scheduler |

If half the senders fail, the queue hands their batches to the others and marks stop any repeat; at 4,000 in flight, 200,000 sends a second, the alert reaches everyone awake in about 35,000,000 / 200,000 = 175 s, three minutes instead of 88 seconds.

## Alternatives not taken

- Let the push service fan out to a topic that phones subscribe to: one call, but no quiet hours or per-phone control. It wins for alerts that ignore quiet hours.
- Accept rare duplicates and skip the marks: 800 MB and a write per send saved, but the ask forbids it. It wins for low-stakes promotions.
- Send in time-zone order: quiet hours for free, but those awake far away wait. It wins for daily digests, not breaking news.

## The six lenses, one line each

- Operational excellence: watch sends a second, queue age, refusals and marks written.
- Security: only editors may publish; the phone list is never sent out of the app's own systems.
- Reliability: at-least-once batches plus a per-phone mark give at most one alert per phone.
- Performance efficiency: 88 s to reach 35,000,000 phones at 400,000 a second, with 8,000 senders in flight.
- Cost optimization: senders exist for two minutes per alert.
- Sustainability: drop morning alerts that are already stale.

## Referee

D07Idempotency checks that retries through a lossy channel are safe only when the effect is recorded so a repeat does nothing, which is the per-phone mark. Q03Little checks that the number inside equals rate times time, which gives the 5,833 senders and the 8,000 at the bucket's rate. The send, retry and wake-up rates are proposed: sums.
