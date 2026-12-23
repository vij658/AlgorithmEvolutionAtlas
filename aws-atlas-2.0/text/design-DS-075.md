<!-- V5 · 2026-12-23 14:39 CST -->
# DS-075 · Poisoned message in a queue

## The ask

One malformed message crashes every consumer that reads it, and the queue hands it out again each time. Each crash takes that consumer's whole batch down with it and the restart takes minutes, so the fleet falls behind and 10,000 good messages a minute pile up. Recover, then prevent a repeat. The figures are invented and each is worked out.

- 10,000 a minute is 10,000 / 60 = 166.7 messages a second arriving.
- Nothing gets through for 30 minutes: 10,000 × 30 = 300,000 messages waiting.
- Healthy consumers handle 500 a second, so the backlog drains in 300,000 / (500 − 166.7) = 900 seconds, 15 minutes (B-queue).
- No good message may be lost, and none may be applied twice.

proposed: drain time = 300000 / (500 − 10000 / 60) = 900 seconds (Q01).

## Version 1: one machine

This is the version that failed: consumers take a message, crash on the bad one, and the queue gives it to the next consumer after its timeout. The queue is doing its job, delivering again what was never acknowledged; the trouble is that nothing ever stops the bad message, so it wins every time.

## Then, one pressure at a time

### Step 1 · Set the bad message aside

**Pressure.** 300,000 good messages wait while the fleet keeps crashing on one that will never succeed.
**Block.** B-dead-letter: count the deliveries of each message, and after 5 move it to a second queue with the reason kept beside it.
**Cost.** A good message can also land there during an outage; the tray must be read and redriven.
**Next.** The backlog drains in 15 minutes, but the consumers should never have crashed.

### Step 2 · Read before you act

**Pressure.** A consumer that crashes on bad input loses every message it held at once, and restarts take minutes.
**Block.** B-serialization-framing: every message carries a format version and is checked against its written layout before any work; one that does not parse goes straight to the dead-letter queue with the parse error.
**Cost.** A check on every message, and a format change must ship with a new version number that consumers already understand.
**Next.** Some failures are not the message's fault.

### Step 3 · Retry only what may pass

**Pressure.** A consumer that also retries a timeout from a busy database hammers it, while a bad message is retried for nothing.
**Block.** B-retry-jitter: retry only errors that may pass, with waits that double and a random part; a message that is wrong is never retried.
**Cost.** The consumer must sort errors into two kinds, and an unknown error counts as a retry, up to the 5 deliveries.
**Next.** After the fix, the set-aside messages go back.

### Step 4 · Redrive without doubling

**Pressure.** A message that crashed a consumer may have done half its work before the crash, so replaying it could do that half twice.
**Block.** B-idempotent-consumer: each message carries an id that stays the same across deliveries, recorded in the same write as the effect, so a replay finds the id and skips what was done.
**Cost.** A store of ids seen, kept for longer than a message can sit in the dead-letter queue.
**Next.** Someone has to know the tray is filling.

### Step 5 · Watch the tray

**Pressure.** A dead-letter queue nobody watches loses data quietly.
**Block.** B-alarm: page on the age of the oldest message in the main queue, which quickly shows that consumers are behind (F113), and on any message in the dead-letter queue (F113).
**Cost.** A page for every bad message, until the producer is fixed; group pages by reason.
**Next.** Nothing more of our own: the ask has no ordering, agreement or Region failure in it.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| the backlog drains | B-queue | SQS |
| bad messages set aside | B-dead-letter | SQS dead-letter queue with a redrive policy |
| input checked before work | B-serialization-framing | a schema with a version per message |
| only passing errors retried | B-retry-jitter | the consumer's retry policy |
| replays harmless | B-idempotent-consumer | ids kept in DynamoDB with a conditional write |
| the tray watched | B-alarm | CloudWatch alarms on queue age and size |

Next time a malformed message arrives, it fails its check, goes straight to the tray with its reason, and pages a person; the other 166.7 a second never notice.

## Alternatives not taken

- Delete the bad message by hand: fastest today, but the next one blocks the queue again and the record is lost. It wins only as the first minute of an incident.
- A FIFO queue per producer: keeps order, but a bad message there blocks its whole group until removed. It wins when order matters more than flow.

## The six lenses, one line each

- Operational excellence: a written redrive procedure, and every dead letter carries its reason.
- Security: the dead-letter queue may hold sensitive data, so it is encrypted and readable by the owning team only.
- Reliability: a poison message now costs one message, not the queue.
- Performance efficiency: consumers stop crashing, so they keep their batches and warm connections.
- Cost optimization: the tray keeps messages for a set time, long enough to fix and redrive.
- Sustainability: no compute is spent retrying a message that can never succeed.

## Referee

Q01Units checks that an amount divided by a rate gives the time, which gives the 15-minute drain. D07Idempotency checks over a lossy channel that a key recorded with the effect stops double application, which makes the redrive safe. D02Silence checks that silence cannot tell a crashed consumer from a slow one, which is why the queue redelivers at all. The delivery limit of 5 is proposed: sums.
