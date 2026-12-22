<!-- V1 · 2026-12-21 20:32 CST -->
# B-consistent-hashing · Consistent hashing

Layer 4 · level 4 · lenses: perf, rel · keep or derive: KEEP

## The pressure

With hash mod n, going from 9 stores to 10 changes the home of 90 percent of the keys (DR-022). If each store holds its keys' data, that means moving 9 TB out of 10 TB just to add a machine, while serving. A scheme where adding a store moves only the share that store should own, about a tenth, would turn a crisis into a routine.

## The block

**Picture.** A circular running track with checkpoints. Each runner belongs to the next checkpoint ahead of them. A new checkpoint takes only the runners between it and the one before.

**Rule.**
- hash both keys and stores onto a ring of positions; a key belongs to the first store clockwise from it
- adding the tenth store takes only the keys between it and its neighbour: about 1 ÷ 10, so 1 TB moves instead of 9 TB; removing one hands its keys to the next store along
- place each store at many points (virtual nodes), say 100, so that load evens out: with one point each, the largest share at 10 stores is about 2.9 times the average; with 100 points the spread falls to roughly 1 ÷ √100 = 10 percent
- a store with twice the capacity gets twice the points

**Cost.** A lookup needs the sorted list of points, and every client must hold the same ring. The ring is data that has to be shared and changed carefully (B-shard-map).

**Breaks when.** Clients hold different versions of the ring and send a key to the old owner. Or a hot key lands on one store (D08), which no placement can fix.

**Unlocks.** B-shard-map.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Make the answer to "where does this key live" depend on a small neighbourhood instead of on the whole count n. A change to the membership then disturbs only a neighbourhood.

**Fact** (AWS, dated). none yet.

**Story** `[label: folklore]`. The ring was described in a 1997 paper by Karger and others about spreading load over web caches, and it is the idea behind many stores that followed. We have not read it here.

## On AWS

Pointers only: the block row names no AWS service. Look up how the store you use decides where a key goes when machines join or leave.

## In numbers

DR-022: from 9 to 10 stores hash-mod moves 100 × 9 ÷ 10 = 90 percent of the keys. proposed: the ring moves 100 ÷ 10 = 10 percent, 1 TB of 10 TB.

## Referee

none: cited. The page rests on D08, which has no checker class yet.
