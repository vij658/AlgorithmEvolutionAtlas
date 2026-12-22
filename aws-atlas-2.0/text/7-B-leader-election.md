<!-- V8 · 2026-12-22 06:58 CST -->
# B-leader-election · Leader election

Layer 7 · level 1 · lenses: rel · keep or derive: KEEP

## The pressure

Some jobs must be done by exactly one machine: handing out work, writing a shared counter, running the nightly clean-up. Two machines doing it at once would hand out the same work twice, so one is chosen. A machine cannot decide alone that the leader is gone, because silence is ambiguous (D02): the leader may be dead, slow, or cut off from this machine only. And when the network splits (D06), each side may choose a leader of its own.

## The block

**Picture.** A committee choosing a chair. Whoever holds more than half the votes in a round is chair for that round. Two people cannot both hold more than half of the same room.

**Rule.**
- with n voters a candidate needs a majority: n ÷ 2 rounded down, plus 1, so 3 of 5, 2 of 3, 4 of 7
- each voter votes once per round (a term), so two majorities of one group always share a voter (D05) and two leaders cannot be chosen in the same term
- the leader sends a sign of life every so often; a follower that hears nothing for a timeout starts a new term and asks for votes
- when the group splits, only the side that still holds a majority goes on; the smaller side waits (D06)

**Cost.** While an election runs there is no leader and work waits: at least one timeout of silence (10 s, say) plus a round of votes. A short timeout starts needless elections on a slow network; a long one leaves the system leaderless for longer.

**Breaks when.** The group has an even size. Four voters split 2 and 2: neither side reaches 3 and nobody leads. Four also tolerate only one failure, the same as three, so the fourth voter costs money and buys nothing. The other break is the old leader, only slow, waking up and still believing it leads; B-lease-fencing handles that.

**Unlocks.** B-lease-fencing and B-replicated-log.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Voting by majority turns "at most one leader per term" from a hope into a counting fact: it follows from the overlap of D05, so it needs no clock and no trust in the network.

**Fact** (AWS, dated). F401: The Builders' Library article on leader election says a system cannot guarantee exactly one leader: during failures there can be none or two. A system that needs at most one leader must depose the outgoing leader before a new one is elected. F404: The same article lists the costs of a single leader as a single point of failure, a single point of scaling, a single point of trust with a high blast radius, and harder partial deployments. It says Amazon considers other options first, such as idempotent APIs, optimistic locking and Step Functions.

**Story** `[label: documented]` `[src: src-raft-2014, src-paxos-simple]`. Paxos makes progress only with one distinguished proposer, and electing one needs timeouts or randomness (F306). Raft built the election into the protocol: numbered terms, at most one leader in each, and randomised timeouts that make split votes rare (F307).

## On AWS

Pointers only: you rarely write an election yourself. A managed database picks its own primary; for a job of your own, a lease kept in a DynamoDB item and changed with a conditional write is one small way to do it (B-lease-fencing).

## In numbers

DR-156: failures tolerated = voters − majority: 5 − 3 = 2 for five voters, 4 − 3 = 1 for four, 3 − 2 = 1 for three. DR-157: six voters have a majority of 4 and tolerate 6 − 4 = 2, no more than five.

## Referee

BkLeaderElection tries every vote of up to seven voters: never two leaders in a term, often none, two if a voter forgets its vote; failures tolerated: voters minus majority. D05Quorum checks that two majorities share a member, D02Silence that a lost request and a slow reply look alike, D06Partition that a split forces a choice between consistency and availability.
