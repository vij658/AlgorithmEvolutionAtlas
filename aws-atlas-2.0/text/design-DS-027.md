<!-- V3 · 2026-12-22 03:51 CST -->
# DS-027 · Cluster leader election

## The ask

A small cluster of job schedulers needs exactly one coordinator that hands out the work, and a new one quickly when it fails. The figures are invented and each is worked out.

- Five machines over three zones, placed 2, 2 and 1.
- The coordinator hands out 500 jobs a second; a gap with no coordinator delays them all.
- A failed coordinator should be replaced within 10 seconds.
- Two coordinators at once would hand the same job to two machines, which must never act on it twice.

DR-156: failures tolerated = voters − (floor(voters ÷ 2) + 1) = 5 − 3 = 2.

## Version 1: one machine

One fixed machine is named coordinator in a settings file. It works until that machine dies; then nothing hands out jobs until a person edits the file and restarts the cluster, which takes far longer than 10 seconds, and 500 jobs a second pile up.

## Then, one pressure at a time

### Step 1 · Notice that the coordinator is gone

**Pressure.** Nobody knows the coordinator has died; 500 jobs a second wait.
**Block.** B-health-check: the coordinator sends a sign of life to the others every second; a machine that misses three in a row treats it as gone, so detection takes 3 × 1 = 3 seconds.
**Cost.** A coordinator that is merely slow, or cut off by the network, looks exactly like a dead one (D02).
**Next.** Several machines now notice at once and must agree on one successor.

### Step 2 · A majority picks the successor

**Pressure.** Two machines that each decide they should lead would hand out the same jobs.
**Block.** B-leader-election: a machine that misses the signs starts a new numbered term and asks for votes; each machine votes once per term, and three of five votes are needed. Two majorities of five always share a voter (D05), so one term has one leader. With 2, 2 and 1 over three zones, losing any zone leaves at least three.
**Cost.** When the cluster splits two against three, the side of two waits and does nothing (D06); that is the price of never having two.
**Next.** If every follower times out at the same moment, they split the vote.

### Step 3 · Spread the timeouts

**Pressure.** Four followers stand together, each votes for itself, nobody reaches three, and the round repeats.
**Block.** B-timeout: each follower waits a random time between 3 and 6 seconds before standing, so one usually asks first and wins before the others wake (F307). The time left on each wait is checked on the machine's own clock, never on the time of day.
**Cost.** Detection is now 3 to 6 seconds instead of exactly 3.
**Next.** The old coordinator may still be running.

### Step 4 · The old coordinator's writes are refused

**Pressure.** The old coordinator froze for 8 seconds, was replaced, and wakes still handing out jobs: two coordinators, which no election can prevent (F401).
**Block.** B-lease-fencing: leadership is a lease of 5 seconds that the leader must renew, and it stops acting as soon as its own clock says the lease may have passed (F402). The term number is a fencing token: every job assignment carries it, and the job table refuses an assignment with a term lower than one it has seen.
**Cost.** The new leader must wait out the old lease before acting. The lease ends 5 seconds after the last renewal the followers heard, which is also where their 3 to 6 seconds of detection start, so the two waits run side by side: the new leader acts after the longer of them, 5 to 6 seconds, plus the vote, taken here as 1 second: 6 to 7 seconds. Counted from the moment of detection the waits would add up to 8 to 11 seconds, and the upper end would miss the 10-second target.
**Next.** The new coordinator must know what the old one already handed out.

### Step 5 · The decisions survive the leader

**Pressure.** The old coordinator assigned job 812 just before it died; a successor that does not know assigns it again.
**Block.** B-replicated-log: every assignment is a log entry committed once three of five have stored it, and a machine may win an election only if its log holds every committed entry (F308). The successor starts from exactly where the old one stopped.
**Cost.** Each assignment waits for two followers, a round trip inside the Region, about a millisecond; at 500 a second the leader sends batches.
**Next.** Nothing more of our own: five machines are enough, so no splits, and the ask has no second Region.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| notice a dead coordinator | B-health-check | heartbeats between the five, CloudWatch alarm on gaps |
| exactly one per term | B-leader-election | five EC2 instances over three zones |
| no split votes | B-timeout | random election timeouts in the program |
| a woken old leader is harmless | B-lease-fencing | DynamoDB condition expression on the term |
| successor knows the past | B-replicated-log | the log kept by the five, or a managed store (F317) |

When the coordinator's zone is lost, the other three or four machines notice within 3 to 6 seconds, elect a successor that holds every committed assignment, and it starts after the old lease has run out: about 6 to 7 seconds in all.

## Alternatives not taken

- A lease row in a managed store that everyone tries to claim with a conditional write: no election code of our own, and the store does the agreeing. It wins for most teams, which is why the table points there.
- Three machines instead of five: cheaper, tolerates one failure. It wins when a single zone loss is the worst case.
- The bully method, highest id wins: simple, but safe only if networks never split and machines never pause (F528). It wins nowhere in a cloud.

## The six lenses, one line each

- Operational excellence: alarm on elections per hour; many mean the timeouts are too tight.
- Security: only cluster members may vote or write the job table.
- Reliability: a majority of five, spread 2, 2 and 1, survives any zone.
- Performance efficiency: assignments batched, one round trip per batch.
- Cost optimization: five small machines; the managed-store variant needs none.
- Sustainability: followers do useful work as schedulers, not only standing by.

## Referee

D05Quorum checks that any two majorities of the same group share a member, which gives one leader per term. D02Silence checks that silence cannot tell a dead machine from a slow one, which is why Step 4 needs the lease and the token. The timings are proposed: sums.
