<!-- V1 · 2026-12-21 20:05 CST -->
# B-dead-letter · Dead-letter queue

Layer 5 · level 2 · lenses: ops, rel · keep or derive: KEEP

## The pressure

One message with a broken field fails every time a worker reads it. The queue hands it back, a worker fails again, and it goes on forever, taking a worker each time; in a lane that keeps order, everything behind it waits. A worker cannot tell from the failure alone whether the message is bad or something it called is down.

## The block

**Picture.** A side tray next to the line. A slip that has been tried and failed k times is moved to the tray, an alarm rings, and the line moves on. After a fix, someone replays the tray.

**Rule.**
- after k failed receives, move the message to the dead-letter queue
- an alarm on any message in the dead-letter queue
- replay only after the cause is understood

**Cost.** Someone must watch and empty it. Messages moved aside lose their place, so anything that needed them in order is now out of order.

**Breaks when.** The failure is not the message's fault. If a downstream service is down for 10 minutes and each message is retried every 30 seconds for 5 tries, every message that arrived in the first 7.5 minutes lands in the dead-letter queue: about 450,000 at 1,000 messages a second, all of them fine. The tray then holds the whole outage.

**Unlocks.** Nothing on the table stands on it yet, and no problem is placed here.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). A failed receive is silence about the cause. Counting failures turns repeated silence into a decision, but the count cannot tell a bad message from a bad neighbour.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. Postal services had dead-letter offices long before computers; we have read no source to tell that here.

## On AWS

Pointers only: SQS (a redrive policy names the side queue and the number of tries).

## In numbers

proposed: rate=1000; outage_s=600; retry_s=30; tries=5; rate*(outage_s - retry_s*tries) = 450,000 good messages moved aside.

## Referee

none: cited until the R1 branch is folded. Its class D02Silence lists every world of a lossy call and shows that silence is seen whether or not the work was done.
