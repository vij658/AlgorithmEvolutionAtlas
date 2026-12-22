<!-- V1 · 2026-12-21 20:06 CST -->
# B-leader-election · Leader election

Layer 7 · level 1 · lenses: rel · keep or derive: KEEP

## The pressure

Layer 6 keeps copies alive through failure, and that creates a new problem: two copies that both think they are in charge. If a network split leaves 2 of 5 nodes on one side and 3 on the other, and each side picks a leader, two leaders accept different writes to the same data.

## The block

**Picture.** A vote where a candidate needs more than half of all members, counting the ones who did not answer. Two halves of a split room cannot both reach a majority.

**Rule.**
- a leader needs votes from a majority: more than n ÷ 2 of n members
- n members survive f failures when n ≥ 2f + 1
- each vote belongs to a numbered term; a node votes at most once per term

**Cost.** Elections take time during which no one leads, and an even number of members buys nothing: 4 members survive 1 failure, the same as 3.

**Breaks when.** Detection is too eager. A timeout of 150 ms on a link whose round trip sometimes reaches 200 ms starts elections on a healthy leader, and the group spends its time voting.

**Unlocks.** B-lease-fencing, B-replicated-log.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Any two majorities of one group share a member (D05), so two leaders cannot be elected in the same term. During a split one side must refuse to act (D06), and silence never proves the old leader is dead (D02).

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. We have not read the papers behind this block yet; the reading job S6 holds them.

## On AWS

Pointers only: DynamoDB (conditional writes can hold a lock item with a version), managed databases such as RDS and Aurora (they choose their own primary), ZooKeeper or etcd run on EC2.

## In numbers

proposed: n = 5; floor((n − 1) ÷ 2) = 2 failures survived.

## Referee

D05Quorum tests that two majorities of one group always overlap.
