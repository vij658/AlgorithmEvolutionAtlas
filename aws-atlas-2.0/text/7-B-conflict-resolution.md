<!-- V1 · 2026-12-21 20:07 CST -->
# B-conflict-resolution · Conflict resolution

Layer 7 · level 1 · lenses: rel · keep or derive: KEEP

## The pressure

To stay fast in every Region, a service lets each Region accept writes and copies them to the others later. Copying takes time, so the same item can be changed in two Regions before either hears of the other. Something must decide what the item holds afterwards.

## The block

**Picture.** Two people edit the same paper copy of a shopping list in two cities and post it to each other. When the letters cross, someone has to merge them.

**Rule.**
- last writer wins: keep the write with the latest timestamp, lose the other
- merge: design the data so concurrent changes combine (sets that only add, counters per Region)
- or route every write for one item to one home Region, so no conflict can arise

**Cost.** Last writer wins silently drops work; merging limits what the data can be; a home Region gives back the latency the design wanted to save.

**Breaks when.** Timestamps come from clocks. If two Regions' clocks differ by 50 ms and two writes land 20 ms apart, the earlier write can carry the later stamp and win.

**Unlocks.** B-multi-region.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). No shared clock can order the writes (D03); different orders give different states unless the operations commute (D04); and while Regions cannot talk, each must accept stale views or refuse writes (D06).

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. We have not read a documented origin.

## On AWS

Pointers only: DynamoDB global tables (multi-Region tables that settle conflicting writes by a documented rule), Aurora Global Database (one Region writes, others read).

## In numbers

proposed: skew_ms = 50, gap_ms = 20; skew_ms − gap_ms = 30 ms by which the wrong write can appear newer.

## Referee

none: cited. No class in referee/ tests D03 or D04 yet.
