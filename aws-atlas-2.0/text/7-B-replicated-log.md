<!-- V7 · 2026-12-23 08:03 CST -->
# B-replicated-log · Replicated log by consensus

Layer 7 · level 2 · lenses: rel · keep or derive: KEEP

## The pressure

Three copies of one database must stay equal. Two clients write at the same moment: one sets x to 1, the other sets x to 2. If the copies see the writes in different orders they end with different values (D04). Copying a write is easy. Getting every copy to agree on one order, with machines that fail and a network that goes silent, is the hard part.

## The block

**Picture.** The minute book of a committee. The chair reads out the next entry; once a majority has written it down it is final. Anyone who reads the book from page one gets the same history.

**Rule.**
- the leader (B-leader-election) puts each command at the next position of its log and sends it to the followers
- an entry is committed when a majority of the copies have stored it; only then is the client told and the command applied
- a new leader may be chosen only if it holds every committed entry; two majorities share a member (D05), so in any election at least one voter holds each committed entry and refuses any candidate whose log is behind its own
- with 5 copies a commit needs 3: the leader and its two fastest followers

**Cost.** Every write waits for a round trip to a majority and a disk write on each, and the leader is the one path all writes go through. Extra copies buy tolerance of failure and cost storage and bandwidth.

**Breaks when.** A majority is out of reach. With 5 copies and 3 lost, nothing can commit; the group stops taking writes instead of risking two histories (D06). It also breaks when the leader is slow but not dead, because followers keep calling elections and nothing commits in between.

**Unlocks.** Nothing stands on it in the tree yet.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Agreeing on the order is agreeing on the state (D04). A replicated log swaps the hard question, what is the value, for a plainer one, what is the next entry, and answers it by counting votes.

**Fact** (AWS, dated). F317: DynamoDB splits a table into partitions by key range and replicates each across Availability Zones, with Multi-Paxos electing a leader. Only the leader takes writes and strongly consistent reads, and a write is acknowledged once a quorum of replicas has stored its log record.

**Story** `[label: documented]` `[src: src-lamport-1978, src-paxos-simple, src-raft-2014]`. Lamport (1978) described how, if every copy applies the same commands in the same order, the copies stay in step (F304). Paxos runs one agreement per command slot to give every server that order (F306); Raft keeps the order in a log whose entries are committed once a majority holds them (F308).

## On AWS

Pointers only: managed databases keep their copies in step for you. Read how the one you use replicates its log, and whether a write returns before or after a majority holds it.

## In numbers

DR-069: with 5 copies the commit time is the reply of the second-fastest follower; followers answering in 2, 3, 4 and 40 ms commit at 3 ms, and the 40 ms copy does not slow it.

More drills: DR-070.

## Referee

BkReplicatedLog runs five copies through 40,000 seeded runs of elections, appends and partial copies: every elected leader holds every committed entry, and voters that skip the check on the candidate's log elect leaders that lose committed entries. The commit time is the reply of the second-fastest follower. D05Quorum checks the overlap that keeps committed entries alive across a change of leader. D04SameOrder replays one command log into three replicas built differently, one of them crashing and replaying from a snapshot, and checks that they end in the same state (D04).
