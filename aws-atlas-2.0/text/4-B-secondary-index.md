<!-- V1 · 2026-12-21 20:05 CST -->
# B-secondary-index · Secondary index

Layer 4 · level 4 · lenses: perf · keep or derive: KEEP

## The pressure

Orders are split by customer id over 18 stores, which makes "my orders" one call. But "every order still waiting to ship" has no home: it means asking all 18 stores and reading most of each. The base partitioning answers one question well and every other question badly.

## The block

**Picture.** The same orders filed twice: once in the customer drawers, and once more as small cards in status drawers that point back to the orders.

**Rule.**
- writes per change = 1 + number of indexes
- a global index is split by the new attribute: one read, but it is updated after the base write
- a local index lives beside each base split: always in step, but a query must visit every split

**Cost.** Every index multiplies the writes and the storage. A global index answers from a copy that is applied later, so a read just after a write may not see it.

**Breaks when.** The index key has few values. If orders are indexed by status and half of 12,000 writes a second are "pending", the index split for "pending" gets 6,000 writes a second against a store rated at 1,000. A low-cardinality attribute makes a hot key on purpose.

**Unlocks.** Nothing on the table stands on it yet, and no problem is placed here.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). An index is a second state machine fed the same changes. If it applies them in the same order it ends equal to the base; until it has applied them all, it is behind.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. Indexes are far older than the cloud, but we have read no source on their history, so we claim none.

## On AWS

Pointers only: DynamoDB (look up its global and local secondary indexes and how fresh a read from each one is).

## In numbers

proposed: writes=12000; indexes=2; writes*(1+indexes) = 36,000 writes a second reach the stores.

## Referee

none: cited until the R1 branch is folded. Its class D04SameOrder shows that copies fed the same sequence end equal, the property an index relies on.
