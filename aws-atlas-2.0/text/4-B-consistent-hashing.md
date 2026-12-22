<!-- V1 · 2026-12-21 20:04 CST -->
# B-consistent-hashing · Consistent hashing

Layer 4 · level 4 · lenses: perf, rel · keep or derive: KEEP

## The pressure

Hash mod n has a cruel edge: growing from 9 stores to 10 moves 90 percent of all keys. Every cache goes cold at once and every store copies data while it serves. Adding capacity should move about a tenth of the data, not nine tenths.

## The block

**Picture.** A clock face. Each store is hashed to a few points on the rim; each key is hashed to a point and belongs to the first store point met going clockwise. A new store takes over a few arcs from its neighbours and nothing else moves.

**Rule.**
- owner(key) = first store point clockwise from hash(key)
- adding one store to n moves about 1 ÷ (n + 1) of the keys
- giving each store v points instead of one evens out the arcs

**Cost.** A lookup needs the sorted list of points, which every client must hold and keep current. Some arcs are long: with one point per store, the busiest store carries far more than its share.

**Breaks when.** Each store has one point. Simulating 10 stores with one point each, the largest share came out about 2.9 times the mean; with 100 points each it fell to about 1.16 times. If a design assumes an even tenth, a single point per store breaks it.

**Unlocks.** B-shard-map.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Only keys whose nearest point changed can move, and a new store changes the nearest point for only the arcs it lands in.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. A research paper is often named as the origin, but we have not read it, so we claim nothing yet.

## On AWS

Pointers only: the block row names no service. Look for it in client libraries and in routing code you write yourself.

## In numbers

DR-022: 100 × 9 ÷ 10 = 90 percent of keys move under hash mod n; a ring with ten stores moves about 10 percent.

## Referee

none: cited until the R1 branch is folded. Its class D08Hashing tests the spreading the ring relies on; no class yet tests the ring itself.
