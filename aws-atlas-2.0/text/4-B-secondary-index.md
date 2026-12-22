<!-- V3 · 2026-12-21 21:12 CST -->
# B-secondary-index · Secondary index

Layer 4 · level 4 · lenses: perf · keep or derive: DERIVE

## The pressure

Orders are spread over stores by order id. Now someone asks for all the orders of customer 77. That attribute is not the key, so the question has to be put to every store. A second copy of the data, cut by customer instead of by order, answers it from one place. But two copies in two places must be kept in step (D04).

## The block

**Picture.** The card catalogue of a library: the books stand on the shelves in one order, and the catalogue lists them again by author. A new book is on the shelf before its card is filed.

**Rule.**
- an index is a second partitioning of the same records by another attribute, with its own stores
- it is usually updated from the base data's change feed, after the base write, so it lags: a read through it can miss a write that has already been acknowledged
- every write now costs 1 + k writes for k indexes: with 3 indexes, 12,000 inserts a second become 48,000 writes a second
- reading the base by key remains the way to see your own latest write

**Cost.** Storage for each index, write amplification, and the lag. The index must also be cut so that its own key is spread; otherwise it makes a hot partition of its own.

**Breaks when.** The index key is skewed, such as a status in which 90 percent of rows are open: one index partition takes 90 percent of the traffic (D08). Or a program writes and reads straight back through the index and does not find what it wrote.

**Unlocks.** Nothing stands on it in the tree yet.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). A copy that is updated later is a copy that can be behind (D04). Each index is a promise about how far behind it may be, and a design must say how far it can bear.

**Fact** (AWS, dated). F008: strongly consistent reads, which return the latest data and cost twice an eventually consistent read, are not available on global secondary indexes or on streams.

**Story** `[label: unknown]`. We have not read a documented origin for this, so we do not claim one.

## On AWS

Pointers only: Amazon DynamoDB (global secondary indexes, which have their own partitioning, and local ones, which share the table's partition key). Look up how each is updated and what a read from it can return.

## In numbers

DR-129: writes a second = inserts × (1 + k) = 12,000 × (1 + 3) = 48,000.

## Referee

D04SameOrder replays one command log into three replicas built differently, one of them crashing and replaying from a snapshot, and checks that they end in the same state (D04).
