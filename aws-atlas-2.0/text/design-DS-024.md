<!-- V2 · 2026-12-22 00:27 CST -->
# DS-024 · Two-Region active-active app

## The ask

Serve users from two Regions at once, each user from the nearer one, and keep serving when a whole Region is lost. The figures are invented and each is worked out.

- 20 million users doing 50 actions a day: 20,000,000 × 50 ÷ 86,400 = 11,574 a second, 34,722 at three times the average.
- One action in ten is a write: 3,472 writes a second at the peak.
- The Regions are 8,000 km apart, so a round trip between them is at least 8,000 ÷ 100 = 80 ms (Q02).
- After a Region loss: serving again within a few minutes, and at most 5 seconds of writes lost.

proposed: writes lost = peak writes × copy lag = 3472 × 1 = 3,472 at a 1-second lag (DR-116 is the same sum, rate × lag).

## Version 1: one machine

One server in one Region holds the program and the database. A user on the far side of the world pays at least 160 ms for every round trip at 16,000 km, and when that Region has a bad day the product is gone for everyone. Inside one Region the earlier layers fix the machine count and the zones; what no zone can fix is the Region itself.

## Then, one pressure at a time

### Step 1 · Two live Regions

**Pressure.** The ask names the loss of a whole Region, and a single Region is one failure for all 20 million users.
**Block.** B-multi-region: the same stack runs in both Regions, each a full copy within its zones, each taking reads and writes for its own users.
**Cost.** Twice the stacks to run, deploy and pay for, and two databases that must now agree.
**Next.** Users must be sent to one of the two.

### Step 2 · Send each user to a healthy Region

**Pressure.** A user should reach the nearer Region, and must stop reaching a Region that has failed.
**Block.** B-global-routing with B-health-check: route by measured latency; probe each Region every 10 seconds and drop it after 3 misses, 30 seconds. With a name lifetime of 60 seconds, users move within about 30 + 60 = 90 seconds.
**Cost.** A probe that only opens a port says healthy while the app is broken; the check must exercise a real read and write. And a check on a shared dependency can fail both Regions at once.
**Next.** Each Region now takes writes the other has not seen.

### Step 3 · Agree how much may be lost

**Pressure.** Waiting for the other Region on every write adds 80 ms to each of 3,472 writes a second; not waiting means writes in flight are lost with their Region.
**Block.** B-recovery-objectives: the copy between Regions runs without waiting, and the ask sets the recovery point at 5 seconds. At a usual lag of 1 second the loss is 3,472 writes; the alarm fires when the lag passes 5 seconds, 17,360 writes.
**Cost.** The loss is real and must be told to the business in writes, not in nines. Orders and payments may need the slow, waiting path for their own small share of writes.
**Next.** Two Regions writing the same item at once is now possible.

### Step 4 · Decide every conflict in advance

**Pressure.** A user on a train is routed to one Region, then the other, and edits the same profile in both inside the 1-second lag.
**Block.** B-conflict-resolution: profile fields keep the last writer by version; counters such as likes merge by adding each Region's own count, so two likes stay two; a cart keeps both versions and merges the items.
**Cost.** Last writer wins drops the other write without a trace, so it is used only where a lost edit is cheap. Each kind of data needs its own rule, chosen before launch.
**Next.** The survivor must cope alone.

### Step 5 · The survivor already holds the load

**Pressure.** When a Region is lost, the other takes 34,722 actions a second instead of about half; launching machines during the event depends on the services that may be failing.
**Block.** B-static-stability: each Region is sized for the whole peak. At 1,000 actions a second per machine planned at 70 percent, that is ceil(34,722 ÷ 700) = 50 machines in each Region, each Region about 35 percent busy at the peak while both are up (17,361 ÷ 50,000), and near the planned 70 percent after the other is lost. Failover uses only what already runs; nobody calls a create or change API during the outage (F006).
**Cost.** About twice the compute of one Region, paid every day for the rare day it is needed.
**Next.** Nothing more of our own: zones and caches are earlier layers already in each Region, and the ask needs no stronger agreement than Step 4.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| serve from two places at once | B-multi-region | two Regions, the same stack in each |
| nearest healthy Region | B-global-routing, B-health-check | Amazon Route 53, AWS Global Accelerator |
| at most 5 seconds lost | B-recovery-objectives | DynamoDB global tables, Aurora Global Database |
| writes from both sides | B-conflict-resolution | application merge rules |
| no scaling during the outage | B-static-stability | Auto Scaling minimums set to the full peak |

When a Region fails, its health checks fail within 30 seconds and users move within about 90; the survivor already runs 50 machines and takes the full peak. Writes made in the last second before the loss, about 3,472, are gone unless they took the waiting path.

## Alternatives not taken

- Active and standby: one Region takes all writes and the other only copies, so there are no conflicts, but failover is a promotion and takes minutes. It wins when data cannot merge, like account balances.
- Waiting for both Regions on every write: nothing lost, 80 ms more on every write. It wins for the small share of writes that are money.
- Three Regions: each sized for half the peak, 75 percent of the compute of two at full size. It wins at larger scale, where that saving pays for the third set of operations.

## The six lenses, one line each

- Operational excellence: deploy to one Region at a time and alarm on the copy lag.
- Security: the same roles and keys in both Regions, written once as code.
- Reliability: each Region sized for the whole peak and tested by moving real traffic.
- Performance efficiency: every user served from the nearer Region.
- Cost optimization: about double the compute; three Regions would lower the spare share.
- Sustainability: the spare Region still serves real users, so its machines are never idle.

## Referee

Q02Distance checks that no round trip beats the distance floor, which gives the 80 ms that every waiting write would pay. D06Partition checks that while two sides cannot talk, each must refuse or answer from a view that may be old; Steps 3 and 4 choose to answer. The machine count and the writes at risk are proposed: sums.
