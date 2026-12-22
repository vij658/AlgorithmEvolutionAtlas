<!-- V1 · 2026-12-21 21:53 CST -->
# DS-078 · Two primaries after a network split

## The ask

A network fault splits a pair of database nodes and both sides accept writes for 4 minutes. Design it so only one side can write, and no accepted write is silently lost. The figures are invented and each is worked out.

- 300 writes a second, split evenly between the two sides for 240 seconds: 300 / 2 × 240 = 36,000 writes on each side, 72,000 in two histories.
- After the split heals, one side's 36,000 writes are overwritten or must be merged by hand.
- The new rule: at most one side writes, and a write the client was told succeeded survives any single node loss.

proposed: writes on each side of the old split = 300 / 2 × 240 = 36000 (Q01).

## Version 1: one machine

Two nodes, a primary and a standby, each watching the other. When the standby heard nothing for a few seconds it promoted itself; the old primary, alive but cut off, kept writing too. Two nodes cannot tell a dead peer from a silent one, and with two voters there is no majority to break the tie.

## Then, one pressure at a time

### Step 1 · Silence is not death

**Pressure.** After 5 seconds of silence the standby promoted itself, and the primary, which had only lost the link, kept going.
**Block.** B-timeout: a timeout says only that no answer came in time, never that the peer stopped; a node may not act on a timeout alone.
**Cost.** Something else must decide who leads, or the pair stalls whenever the link drops.
**Next.** The decider must be able to break a tie.

### Step 2 · Three voters, one majority

**Pressure.** Two voters split one and one; neither side can win, and each that acts alone causes the split brain.
**Block.** B-leader-election: three voters, the third a small witness in a third zone; a leader needs 2 of 3, and two majorities of three always share a voter, so two leaders cannot win the same term.
**Cost.** A third machine, and during the split the side with one voter cannot write: its clients get errors for those 4 minutes.
**Next.** The old leader may not yet know it lost.

### Step 3 · A lease that ends, and a token that rises

**Pressure.** The old primary, paused or cut off, may still believe it leads and send writes after a new leader is chosen.
**Block.** B-lease-fencing: a leader holds a lease of 10 seconds by its own clock and stops at 8, leaving room for drift; each lease carries a token one higher than the last, and storage refuses a write with an older token.
**Cost.** After a leader is lost, writes wait up to a lease length before the next one may act. Storage must check tokens.
**Next.** A new leader must hold every write the old one acknowledged.

### Step 4 · Acknowledge only what a majority holds

**Pressure.** A write acknowledged by the old primary alone, just before it was cut off, is missing on the new leader and lost silently.
**Block.** B-replicated-log: an entry is committed, and the client told, only when 2 of 3 copies have stored it; a new leader must have every committed entry before it is elected.
**Cost.** Each write waits for one other copy, a round trip within the Region.
**Next.** Reads must not show a stale value from the losing side.

### Step 5 · Reads that meet the latest write

**Pressure.** A client reading from the cut-off node sees a value that the majority side has already changed.
**Block.** B-quorum-store: with n = 3 and w = 2, a read that asks r = 2 copies, or asks the leader under a valid lease, always meets the newest committed write, since 2 + 2 is more than 3.
**Cost.** Strong reads cost a second copy or a trip to the leader; reads that may lag can still use one copy.
**Next.** Clients must find the leader quickly.

### Step 6 · Clients find the one leader

**Pressure.** Clients still pointed at the old primary get refusals and retry blindly.
**Block.** B-health-check: the write endpoint's check passes only on the node holding a valid lease, so the balancer sends writes there; a non-leader answers with the name of the leader.
**Cost.** A few seconds of refusals after each change of leader.
**Next.** Nothing more of our own: one Region with three zones is enough for the ask.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| no action on silence alone | B-timeout | client and node timeouts |
| one leader by majority | B-leader-election | three nodes over three zones |
| an old leader fenced | B-lease-fencing | lease and token in the storage layer |
| no acknowledged write lost | B-replicated-log | Aurora or a consensus-based store |
| reads meet the latest write | B-quorum-store | consistent reads |
| clients reach the leader | B-health-check | Network Load Balancer health checks |

When the network splits again, the side with two voters keeps writing; the lone node refuses writes, its lease runs out, and no acknowledged write is lost (F401 warns that even so there can briefly be no leader).

## Alternatives not taken

- Both sides write and merge later: available during the split, but money cannot be merged. It wins for data like counters and carts (F422).
- A person decides each failover: no split brain, but minutes of no writes at any hour. It wins for systems that rarely fail.

## The six lenses, one line each

- Operational excellence: alarm on leader changes and on writes refused for an old token.
- Security: only database nodes may vote; the witness holds no data.
- Reliability: one node or one zone can be lost without losing an acknowledged write.
- Performance efficiency: each write waits for one extra copy, a small price inside a Region.
- Cost optimization: the witness can be a small machine.
- Sustainability: three nodes, not four; a fourth voter adds cost without tolerating more failures.

## Referee

D05Quorum checks for every n up to 7 that read and write sets meet exactly when r + w is more than n, and that two majorities always meet, which is the rule behind both the election and the reads. D06Partition checks that during a partition no policy is both fresh and available on both sides, which is why the lone node refuses. The split sums are proposed: sums.
