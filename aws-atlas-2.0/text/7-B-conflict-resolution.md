<!-- V8 · 2026-12-22 07:35 CST -->
# B-conflict-resolution · Conflict resolution

Layer 7 · level 1 · lenses: rel · keep or derive: DERIVE

## The pressure

Two Regions both accept writes to one item, a display name or a counter. While they cannot yet see each other (D06, availability chosen) each takes its own write, and when the copies meet they differ. Timestamps look like the way to pick, but clocks disagree (D03). Someone must decide, by rule, what the item holds.

## The block

**Picture.** Two people edit the same paper copy while apart. When they meet they can keep the later one, merge both, or keep both and ask.

**Rule.**
- last writer wins: keep the write with the higher timestamp. Simple, but with writes 50 ms apart and clocks 100 ms off, the earlier write can win, and the other is dropped without a trace
- merge: when the data allows, define a combine that gives the same result in any order (D04) and when a copy arrives twice (add to a set; for a counter, keep one count per Region and take the larger of each)
- keep both: store the two versions and let the application or a person choose
- a counter changed by read, add one, write back loses updates under last writer wins: two Regions both read 10 and write 11, so the item says 11, not 12

**Cost.** Last writer wins costs nothing and loses data silently. Merging needs data types built for it. Keeping both pushes the work to the application and to users.

**Breaks when.** The rule is chosen without asking what a lost write costs. A like count that loses one in a hundred is fine; an account balance that does is not.

**Unlocks.** Nothing stands on it in the tree yet; B-multi-region takes it up when both Regions accept writes.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). If the operations commute, the order does not matter and no conflict exists. If they do not, some information is dropped by any rule, and the design chooses which.

**Fact** (AWS, dated). F441: DynamoDB global tables in the default multi-Region eventual-consistency mode replicate writes between Regions asynchronously and settle concurrent updates to an item by last writer wins. The strong-consistency mode copies each item change to at least one other Region before it answers a write as successful, and offers strongly consistent reads across Regions, at the price of cross-Region latency.

**Story** `[label: documented]` `[src: src-dynamo-2007, src-crdt-shapiro]`. The Dynamo paper reasoned that a shopping cart must accept updates even while servers fail, so it let writes succeed anywhere and merged divergent versions when they were read, using vector clocks to see which versions descend from which (F302, F422). Shapiro, Preguica, Baquero and Zawirski later argued that settling concurrent updates by ad hoc rules is fragile, citing anomalies in the Amazon shopping cart, and aimed for strong eventual consistency: replicas that have received the same updates end in equal state, with no rollback and no consensus (F534). Their convergence test is that states only move upward and a merge takes the least upper bound, or that concurrent operations commute (F535).

## On AWS

Pointers only: Amazon DynamoDB global tables accept writes in several Regions; F441 names how they settle two writes to one item.

## In numbers

DR-154: with the other Region writing at 0.1 a second and a copy lag of 1 s, 1 − e to the power −0.1 = 9.5 percent of writes are made while its latest write is still on the way; 1 − e to the power −0.2 = 18.1 percent are concurrent with one, in either order (a proposed drill).

## Referee

BkConflictResolution tries every pair of clock offsets up to 100 ms: writes 50 ms apart go to the earlier one in 28 percent of pairs, never when the clocks are within 50 ms. Set adds and counter adds commute in every order, assignments do not. Adding one per delivery is right in 24 of 1,824 delivery sequences with repeats; one count per Region, merged by the larger, in all. A seeded run gives the windows of DR-154.
