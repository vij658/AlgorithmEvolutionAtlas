<!-- V2 · 2026-12-22 00:27 CST -->
# DS-016 · Message queue service

## The ask

Build a queue that survives the loss of machines and lets many workers share its work, each message handled by one worker at a time. The figures are invented and each is worked out.

- 5 million messages a minute is 5,000,000 ÷ 60 = 83,333 a second.
- At 1 KB each that is 83 MB a second coming in.
- Messages are kept up to 4 days: 83,333 × 1 KB × 4 × 86,400 = 28.8 TB, and 86.4 TB with three copies.
- An accepted message is never lost, survives the loss of a zone, and is not handed to two workers at once.

proposed: stored bytes = 83333 × 1000 × 4 × 86400 × 3 ÷ 10^12 = 86.4 TB.

## Version 1: one machine

One server keeps a list in memory and on disk: producers add to the back, workers take from the front and say when they are done. For a team's nightly jobs it is fine. It breaks on safety first: one disk and one machine, so its loss loses every accepted message, and 83,333 a second is more than one machine writes safely.

## Then, one pressure at a time

### Step 1 · Each queue as a log

**Pressure.** Messages must survive a restart, and writing each one in its own place on disk is slow.
**Block.** B-append-only-log: each message is appended at the next position of a log on disk, and never changed. B-queue: workers take from the front, and the age of the oldest unhandled message is the number we report.
**Cost.** "Done" cannot erase a message in the middle of a log; the log keeps a record of what is done and drops whole old segments once everything in them is done or 4 days old.
**Next.** One log on one machine is still one failure.

### Step 2 · Three copies by agreement

**Pressure.** The machine holding a log dies, and with it every message not yet handled.
**Block.** B-replicated-log: each log has a leader and two followers; the leader appends a message, sends it to the followers, and tells the producer "accepted" only when a majority, two of three, have stored it. A new leader is chosen only among copies that hold every accepted message.
**Cost.** Accepting a message now waits for one follower's write. If two of three copies are lost, that log stops accepting rather than risk two histories (D06).
**Next.** Three copies in one zone die together.

### Step 3 · Copies in three zones

**Pressure.** The ask names the loss of a zone, and three copies in one building share its power.
**Block.** B-multi-az-service: the three copies of every log sit in three zones, and so do the front-end servers that producers and workers talk to; a health check stops traffic to a zone that fails.
**Cost.** Each accepted message crosses zones, adding about a millisecond. Each zone must have room for half as much again when another fails: the two that remain carry 3 ÷ 2 = 1.5 times their load, so each zone runs at no more than 67 percent.
**Next.** 83,333 messages a second need more than one log.

### Step 4 · Many logs per queue

**Pressure.** Suppose one log takes 7,000 appends a second at 70 percent of its capacity: 83,333 ÷ 7,000 = 11.9, so 12 logs for one busy queue.
**Block.** B-hash-partition: a queue is cut into partitions, each a replicated log; a message goes to a partition by a hash of its id, so load spreads evenly, and partitions spread over the fleet.
**Cost.** There is no order across partitions; a user who needs order per key must ask for it by key. A queue that grows must add partitions while running.
**Next.** Workers must share the messages without doubling up.

### Step 5 · Hand out, hide, take back

**Pressure.** A worker takes a message and dies. If the message is gone, it is lost; if it stays visible, a second worker takes it at once.
**Block.** B-timeout: a message handed to a worker is hidden for 30 s. The worker deletes it when done; if 30 s pass first, the message becomes visible again for another worker.
**Cost.** A slow worker that takes 40 s will see its message handed to someone else at 30 s: the work is done twice. Workers that need longer must extend the hiding time while they work.
**Next.** Twice will happen, so workers must cope.

### Step 6 · Duplicates and poison

**Pressure.** Redelivery after a timeout means some messages are handled twice, and a message that crashes its worker comes back again and again.
**Block.** B-idempotent-consumer: every message carries an id; workers record it with their effect so a repeat changes nothing. B-dead-letter: after 5 deliveries, a message moves to a second queue with its last error, and an alarm watches that queue.
**Cost.** Workers must be written with ids in mind; the service cannot make their effects safe for them.
**Next.** Nothing more of our own: one Region and no strict global order, so no copies across Regions and no single sequencer.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| messages kept in order on disk | B-append-only-log, B-queue | EC2 with EBS volumes |
| no accepted message lost | B-replicated-log | three copies per partition |
| survive a zone | B-multi-az-service | three Availability Zones |
| 83,333 a second | B-hash-partition | partitions spread over the broker fleet |
| a dead worker's message returns | B-timeout | broker code |
| repeats and poison | B-idempotent-consumer, B-dead-letter | worker code and a dead-letter queue |

When a zone fails, every partition still has two of three copies, a majority, so it keeps accepting messages; leaders in the lost zone are replaced within seconds. The weak spot is a second loss before the third copies are rebuilt.

## Alternatives not taken

- Use a managed queue such as SQS: none of this to run. It wins almost always; build only when a feature you need is missing.
- Copy without agreement, the leader answering before followers store: faster, but a leader's loss loses its newest messages. It wins for metrics that may drop a few points.
- One partition per queue: total order, but one log's rate. It wins for queues under a few thousand a second.

## The six lenses, one line each

- Operational excellence: report the age of the oldest message per queue and the dead-letter count.
- Security: producers and workers are named per queue; messages are encrypted at rest.
- Reliability: a majority of three copies across three zones before "accepted".
- Performance efficiency: appends only, so disks write in long sequential runs.
- Cost optimization: drop whole segments once handled; 4 days is the longest we keep.
- Sustainability: workers pull at their own pace, so nobody keeps idle capacity waiting on pushes.

## Referee

D05Quorum checks that every two majorities of copies share a member, which is why a new leader always holds every accepted message. D06Partition checks that during a split a store must choose between answering and staying consistent, which is why a log without a majority stops. The partition count and storage are proposed: sums.
