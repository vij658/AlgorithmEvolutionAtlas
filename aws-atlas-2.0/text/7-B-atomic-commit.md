<!-- V5 · 2026-12-21 23:22 CST -->
# B-atomic-commit · Atomic commit across stores

Layer 7 · level 4 · lenses: rel · keep or derive: KEEP

## The pressure

Move 100 from an account in one store to an account in another. Either both change or neither does. Each store can commit alone, but a crash between the two leaves 100 gone or 100 made up. Silence is ambiguous (D02): when the second store does not answer, the first cannot tell whether it committed.

## The block

**Picture.** A wedding. The officiant asks each side "do you?" first, and only when both have said yes does she announce it. After a yes you cannot walk away; you wait for her word.

**Rule.**
- phase one: the coordinator asks every store whether it can commit; each store writes "prepared" to disk, keeps its locks, and answers yes or no
- phase two: if every answer is yes, the coordinator writes the decision "commit" to disk and tells all; any no, or silence, gives "abort"
- the decision exists the moment the coordinator writes it; no store may change its mind after saying yes
- a coordinator that dies between the phases leaves every store that said yes waiting, in doubt, with its locks held

**Cost.** Two round trips and two disk writes per transaction, and locks held across both. At 1,000 transactions a second with 5 ms between prepare and decision, 5 are in the window at any moment, and a coordinator crash strands all of them.

**Breaks when.** The coordinator is lost for longer than the stores can hold locks: the stores block rather than guess, so one machine can stall many (D06 chosen as consistency). It also breaks when a store has no prepare step, such as a plain web API that only commits at once.

**Unlocks.** Nothing stands on it in the tree yet; B-saga is the way around it when a lock across all the stores is too dear.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Because silence cannot say what the others did (D02), a store that has said yes can no longer decide alone. The prepared state is that promise, and it is why commit across machines costs locks and a coordinator that must itself survive.

**Fact** (AWS, dated). F440: DynamoDB's TransactWriteItems groups up to 100 write actions on up to 100 distinct items, in one or more tables of one account and Region, into a single all-or-nothing request of at most 4 MB. No two actions may target the same item. A client token makes a repeat idempotent for 10 minutes after the request finishes. Each item costs two underlying writes, prepare and commit, even if the transaction is cancelled. The page rates single-item operations and transactions as serializable against each other.

**Story** `[label: documented]` `[src: src-gray-lamport-2004]`. When one transaction touches several machines, either all must commit or none. Gray and Lamport describe the classic answer, Two-Phase Commit: a coordinator asks everyone to prepare, then tells them to commit, and they cite Jim Gray's 1978 notes for it (F480). Its known flaw is that if the coordinator fails after everyone has prepared, the rest cannot tell the outcome and wait; they proposed Paxos Commit to avoid that wait (F481).

## On AWS

Pointers only: Amazon DynamoDB transactions (several items written all together or not at all). Look up the limits on items and size, and what a transaction promises across Regions.

## In numbers

DR-153: transactions in doubt = rate × window = 1,000 × 0.005 = 5, by the same rule as Q03.

## Referee

Q03Little checks the rate times time rule behind the count of transactions in the window. D02Silence lists every world of a lossy call (request lost or slow, callee crashing, reply lost) and checks that a caller who hears nothing cannot tell them apart (D02). D04SameOrder replays one command log into three replicas built differently, one of them crashing and replaying from a snapshot, and checks that they end in the same state (D04).
