<!-- V9 · 2026-12-23 08:07 CST -->
# B-lease-fencing · Lease and fencing token

Layer 7 · level 5 · lenses: rel · keep or derive: KEEP

## The pressure

The leader is chosen, then stops for 15 seconds: a long pause in its runtime, a stuck disk, a cable that heals. The others hear nothing and choose a new leader. The old leader wakes with no feeling that time has passed, because it has no shared clock to ask (D03), and carries on writing as the leader. Now two leaders write to the same store.

## The block

**Picture.** A numbered pass at a gate. The gate remembers the highest number it has seen and turns back any lower one, however sure its holder is that the pass is good.

**Rule.**
- a lease is the right to lead for a limited time T unless renewed; the holder stops acting when its own clock says T has passed, with a margin for drift
- each new lease comes with a token that rises by one: 41, then 42
- every write carries the token and is a conditional write (B-conditional-write): the store keeps the highest token it has seen and refuses any lower one
- a leader waking after a 15 s pause on a 10 s lease still holds token 41; the store has seen 42, so every write it tries is refused

**Cost.** One more number on every write, and a store that compares it. The lease length trades speed for calm: failover takes about one lease, 10 s here; a shorter lease means a faster takeover and more false ones.

**Breaks when.** The store cannot check tokens, as with a plain file share or an outside service you do not control. The lease alone is then a hint: the holder can check it, pause, and write after it has run out. The other break is a token that can repeat or go backwards, such as one made from a clock (D03).

**Unlocks.** Nothing stands on it in the tree yet; any design with a single writer needs it.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Time cannot stop a stale leader, because the stale leader cannot see the time that passed. An ordered number can: the store sees it, and the leader cannot argue with it.

**Fact** (AWS, dated). F400: The Builders' Library article on leader election says leases in Amazon's leader election depend only on elapsed time measured on the holder's own clock, not on wall-clock time synchronised between machines. It adds that Amazon avoids depending on time for ordering events in distributed systems. F402: The Builders' Library article on leader election tells a leader to check how much lease time remains often, especially before an operation with side effects, and to avoid renewing the lease from a background heartbeat thread. It notes that slow networks, timeouts, retries and garbage-collection pauses can expire a lease earlier than the code expects. F403: The Builders' Library article on leader election says idempotent systems can often tolerate two leaders at the same time with minimal loss of efficiency. It adds that a system might rely on an underlying database so that two leaders holding a lease do not interfere with each other.

**Story** `[label: documented]` `[src: src-leases-1989, src-chubby-burrows]`. Gray and Cheriton proposed leases in 1989 to keep file caches consistent despite crashes (F529). Chubby's sequencer carries the lock's generation number, so servers reject a late request from an old holder (F532).

## On AWS

Pointers only: a conditional write to a DynamoDB item can keep the token and accept a new one only if it is higher. Whatever store you use, find out whether it can refuse a write on a condition.

## In numbers

DR-158: seconds past its lease when a paused leader wakes = pause − lease = 15 − 10 = 5 s; with tokens the writes it then sends are refused: 0 accepted.

## Referee

BkLeaseFencing tries every pause: with tokens the old leader's write never lands after the new leader's; tokens made from a clock fail when clocks differ by more than the gap between grants. D03Clocks checks that raw timestamps misorder events.
