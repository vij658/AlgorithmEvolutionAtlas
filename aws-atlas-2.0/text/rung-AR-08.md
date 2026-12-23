<!-- V5 · 2026-12-23 14:49 CST -->
# AR-08 · Agree

## How we got here

A shard's primary is a machine that fails once in 1,000 days (DR-322, invented), so a leader changes somewhere every 1,000 / 33 = 30.3 days. A timeout never says whether the old leader is dead or only slow (D02), and if two leaders both take writes there are two histories. So the question "who leads?" must have one answer even when machines and the network misbehave.

## The design

A pair cannot vote, since a majority of two is two, so each shard becomes three copies, one in each zone. They elect a leader by majority, each copy voting once in a term, a numbered round of the vote, so two majorities share a voter and two leaders cannot win the same term (**B-leader-election**, D05). A leader that only paused wakes up still believing it leads, so leadership is a lease, a right that runs out unless renewed, with a token that rises with each new lease, and the store refuses any write that carries an older token (**B-lease-fencing**; F401 says no system can promise exactly one leader, so the old one must be deposed first). The leader numbers every command, a command counts as done when a majority has stored it, and a new leader may come only from a copy that holds every committed one (**B-replicated-log**; F317: a DynamoDB partition elects its leader with Multi-Paxos and acknowledges a write once a quorum has stored its log record). The shard map and the record of who leads are small and critical, and live in such a group. Where any copy must accept writes, the leaderless way is a quorum: three copies, a write waits for 2 and a read asks 2, and 2 + 2 > 3 means a read meets the latest write (**B-quorum-store**).

Some operations span stores. A user's handle must be unique, and it is kept in the user's row and in an index cut by handle, on two shards. Two phases make both change or neither, at the price of locks held while the coordinator may die (**B-atomic-commit**; F440 gives DynamoDB's all-or-nothing request). The other way runs the steps one by one and undoes the earlier ones if a later step fails, every step and undo safe to repeat (**B-saga**). To publish an event exactly when the data changed, write it beside the data in one local transaction and let a relay send it, at least once (**B-outbox**; F442). The types are the quorum store without a leader and the consensus-replicated log.

## The numbers

These figures are assumptions of the walk, not facts about AWS. A shard's primary fails once in 1,000 days, invented.

- 33 shards give a failover every 1,000 / 33 = 30.3 days (DR-324).

Majorities. A majority of n is floor(n / 2) + 1: 2 of 3 and 3 of 5, so three voters survive one failure and five survive two. Two majorities of one group share a voter (DR-379: 2 + 2 − 3 = 1; DR-344: 3 + 3 − 5 = 1). A pair needs 2 and survives none; four voters need 3, survive one as three do, and can split 2 and 2.

The third copy. 145 program servers + 33 × 3 database copies = 244 machines (DR-345) before the small coordination group; at one failure in 1,000 days each, something fails every 1,000 / 244 = 4.10 days (DR-346), against 4.74 at AR-06.

A failover costs at least one lease, 10 s here: 10 s of the 3,153.6 s a year that 99.99 percent allows, 0.3 percent (DR-347); a lease of 30 s uses 0.95 percent (DR-378). The lasting price is that every write waits for a round trip to a majority.

No breaking point is stated: this rung adds safety, and its cost is not a user count.

## What breaks next

D06 says that when two parts cannot talk, one side must refuse or answer stale. Lose two of a shard's three copies and no majority is left, so its writes stop: that is the price of one history. The next trouble is change, not failure: all 33 shards run one release and share one set of pools, so one bad release, one poison request or one noisy customer reaches everyone at once. AR-09 cuts the system into cells.

## Alternatives and skips

- A single node with backups, when the state is small and a short outage is fine.
- A leader and one order for all writes, instead of a leaderless quorum, when that order is worth the lost availability.
- Avoid the spanning operation: choose keys so that what changes together lives together, in one item or one shard.

## Referee

ArLadder checks the failover figure, 1,000 / 33 = 30.30 days. It lists every pair of groups to show that two majorities of 2 of 3 or 3 of 5 voters share a voter and one voter fewer does not, and that a write to 2 and a read from 2 of 3 copies meet; it re-adds 244 machines, 4.10 days and the lease share of 0.317 percent. All seven blocks have a block referee of their own; the sums of DR-344 to DR-347 and DR-379 are drills that the check recomputes.
