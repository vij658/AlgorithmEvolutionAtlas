<!-- V8 · 2026-12-23 08:03 CST -->
# B-consistent-hashing · Consistent hashing

Layer 4 · level 4 · lenses: perf, rel · keep or derive: KEEP

## The pressure

With hash mod n, going from 9 stores to 10 changes the home of 90 percent of the keys (DR-022). If each store holds its keys' data, that means moving 9 TB out of 10 TB just to add a machine, while serving. A scheme where adding a store moves only the share that store should own, about a tenth, would turn a crisis into a routine.

## The block

**Picture.** A circular running track with checkpoints. Each runner belongs to the next checkpoint ahead of them. A new checkpoint takes only the runners between it and the one before.

**Rule.**
- hash both keys and stores onto a ring of positions; a key belongs to the first store clockwise from it
- adding the tenth store takes only the keys between it and its neighbour: about 1 ÷ 10, so 1 TB moves instead of 9 TB; removing one hands its keys to the next store along
- place each store at many points (virtual nodes), say 100, so that load evens out: with one point each, the largest share at 10 stores is about 2.9 times the average (by simulation); with 100 points the spread falls to roughly 1 ÷ √100 = 10 percent
- a store with twice the capacity gets twice the points

**Cost.** A lookup needs the sorted list of points, and every client must hold the same ring. The ring is data that has to be shared and changed carefully (B-shard-map).

**Breaks when.** Clients hold different versions of the ring and send a key to the old owner. Or a hot key lands on one store (D08), which no placement can fix.

**Unlocks.** B-shard-map.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Make the answer to "where does this key live" depend on a small neighbourhood instead of on the whole count n. A change to the membership then disturbs only a neighbourhood.

**Fact** (AWS, dated). F300: Dynamo places keys and nodes on a consistent-hashing ring; a key belongs to the first node clockwise from it, so a node joining or leaving affects only its neighbours. Each machine takes several virtual positions on the ring so load spreads evenly.

**Story** `[label: documented]` `[src: src-karger-1997]`. The 1997 paper began with hot spots on the web: a suddenly popular site is swamped. Its answer spreads items over caches roughly evenly and, when the set of caches changes, moves only a small share of the items instead of nearly all of them (F420, F309).

## On AWS

Pointers only: no AWS service stands for this block. Look up how the store you use decides where a key goes when machines join or leave.

## In numbers

DR-022: from 9 to 10 stores hash-mod moves 100 × 9 ÷ 10 = 90 percent of the keys. DR-121: the ring moves 100 ÷ 10 = 10 percent, 1 TB of 10 TB.

More drills: DR-097.

## Referee

BkConsistentHashing places 100,000 keys on a ring and plays the rule. When a store joins, keys move only to it and none moves between old stores: about 1 key in n + 1 moves, where placing by key mod n moves most of them. When a store leaves, only its own keys move, spread over the others. With one point each, the largest of 10 shares comes out near 2.9 times the average; with 100 points each the spread of the shares is near 10 percent; a store with twice the points takes about twice the share. D08Hashing sends a million keys to buckets with two hash functions, evenly and with a skewed mix, and checks that hashing spreads keys but not one hot key (D08).
