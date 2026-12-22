<!-- V1 · 2026-12-21 20:22 CST -->
# B-lease-fencing · Lease and fencing token

Layer 7 · level 2 · lenses: rel · keep or derive: KEEP

## The pressure

The leader is chosen, then stops for 15 seconds: a long pause in its runtime, a stuck disk, a cable that heals. The others hear nothing and choose a new leader. The old leader wakes with no feeling that time has passed, because it has no shared clock to ask (D03), and carries on writing as the leader. Now two leaders write to the same store.

## The block

**Picture.** A numbered pass at a gate. The gate remembers the highest number it has seen and turns back any lower one, however sure its holder is that the pass is good.

**Rule.**
- a lease is the right to lead for a limited time T unless renewed; the holder stops acting when its own clock says T has passed, with a margin for drift
- each new lease comes with a token that rises by one: 41, then 42
- every write carries the token; the store keeps the highest token it has seen and refuses any lower one
- a leader waking after a 15 s pause on a 10 s lease still holds token 41; the store has seen 42, so every write it tries is refused

**Cost.** One more number on every write, and a store that compares it. The lease length trades speed for calm: failover takes about one lease, 10 s here; a shorter lease means a faster takeover and more false ones.

**Breaks when.** The store cannot check tokens, as with a plain file share or an outside service you do not control. The lease alone is then a hint, because the holder may be wrong about how much of it is left. The other break is a token that can repeat or go backwards, such as one made from a clock (D03).

**Unlocks.** Nothing stands on it in the tree yet; any design with a single writer needs it.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Time cannot stop a stale leader, because the stale leader cannot see the time that passed. An ordered number can: the store sees it, and the leader cannot argue with it.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. We have not read a documented origin for this, so we do not claim one.

## On AWS

Pointers only: a conditional write to a DynamoDB item can keep the token and accept a new one only if it is higher. Whatever store you use, find out whether it can refuse a write on a condition.

## In numbers

proposed: time a stale leader could act alone = pause − lease = 15 − 10 = 5 s; with tokens the writes it gets accepted in that time are 0.

## Referee

none: cited. The page rests on D03, which has no checker class yet.
