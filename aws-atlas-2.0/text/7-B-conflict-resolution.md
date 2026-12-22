<!-- V1 · 2026-12-21 20:22 CST -->
# B-conflict-resolution · Conflict resolution

Layer 7 · level 1 · lenses: rel · keep or derive: DERIVE

## The pressure

Two Regions both accept writes to one item, a profile's display name or a counter. While they cannot yet see each other (D06, availability chosen) each takes its own write. When the copies meet they differ. Timestamps look like the way to pick, but clocks disagree (D03), so the order they give is a guess. Someone must decide, by rule, what the item holds.

## The block

**Picture.** Two people edit the same paper copy while apart. When they meet they can keep the later one, merge both, or keep both and ask.

**Rule.**
- last writer wins: keep the write with the higher timestamp. Simple, but if two writes are 50 ms apart and the clocks differ by 100 ms, the earlier write can win, and the other is dropped without a trace
- merge: when the data allows, define a combine that gives the same result in any order (add to a set, add to a counter). Operations that commute need no order (D04)
- keep both: store the two versions and let the application or a person choose
- a counter changed by read, add one, write back loses an update under last writer wins: two Regions both read 10, both write 11, and the item says 11 where 12 was meant

**Cost.** Last writer wins costs nothing and loses data silently. Merging needs data types built for it. Keeping both pushes the work to the application and to users.

**Breaks when.** The rule is chosen without asking what a lost write costs. A like count that loses one in a hundred is fine; an account balance that does is not.

**Unlocks.** Nothing stands on it in the tree yet; B-multi-region takes it up when both Regions accept writes.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). If the operations commute, the order does not matter and no conflict exists. If they do not, some information is dropped by any rule, and the design chooses which.

**Fact** (AWS, dated). none yet. Look up the rule the service uses; do not assume it.

**Story** `[label: unknown]`. We have not read a documented origin for this, so we do not claim one.

## On AWS

Pointers only: Amazon DynamoDB global tables accept writes in several Regions; the documentation names how they settle two writes to one item. Read it before you rely on writes in two Regions to the same item.

## In numbers

proposed: with the other Region writing the item at 0.1 a second and a copy lag of 1 s, a write meets a conflicting one with probability 1 − e to the power −0.1 = 9.5 percent.

## Referee

none: cited. The page rests on D03, D04 and D06, which have no checker class yet.
