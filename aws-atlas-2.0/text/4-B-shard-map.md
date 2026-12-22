<!-- V1 · 2026-12-21 20:04 CST -->
# B-shard-map · Shard map and rebalancing

Layer 4 · level 5 · lenses: ops · keep or derive: KEEP

## The pressure

A ring says where a key should live once the tenth store joins: about a tenth of the data must move. With 9 stores holding 1 TB each, that is about 0.9 TB, and at 100 MB a second the copy takes 2.5 hours. The service cannot stop for 2.5 hours, so something must say who owns each key while the move is half done.

## The block

**Picture.** A table with a version number: span 0 to 99 lives on store 3, span 100 to 199 on store 7, and the table is at version 42. Clients keep a copy. A store that gets a request for a key it no longer owns answers "moved, ask again with the new version".

**Rule.** A move goes copy, catch up, freeze briefly, flip the map, then delete the old copy. The version number only goes up, and a store refuses any request that carries an older version than the one it knows.

**Cost.** A new moving part that must itself be reliable and agreed on. Moves cost network and disk while the store keeps serving, and the freeze adds a short pause for the keys being moved.

**Breaks when.** Writes into the moving span come faster than the copy: at 100 MB a second of copying and 120 MB a second of new writes there, the copy never catches up. It also breaks if the old owner keeps accepting writes after the flip, because those writes are lost.

**Unlocks.** Nothing on the table stands on it yet, and no problem is placed here.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). The catch-up is replay: the new copy applies the old copy's changes in the same order and so ends in the same state.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. We have not read a source on where versioned shard maps came from.

## On AWS

Pointers only: the block row names no service. Managed stores hide this work; you meet it when you build your own.

## In numbers

proposed: data_tb=0.9; rate_mb_s=100; data_tb*1000000/rate_mb_s/3600 = 2.5 hours.

## Referee

none: cited. No class tests a move yet; D04SameOrder covers the replay a catch-up relies on.
