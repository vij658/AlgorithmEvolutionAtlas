<!-- V1 · 2026-12-21 20:04 CST -->
# B-range-partition · Partition by range

Layer 4 · level 3 · lenses: perf · keep or derive: KEEP

## The pressure

With 18 stores split by hash, the question "all orders from last Tuesday" has no home: Tuesday's orders sit on all 18 stores, so one query becomes 18 calls. When reads come in ranges, scattering neighbours is the wrong kind of even.

## The block

**Picture.** An encyclopaedia on a shelf: volume one holds A to C, volume two D to F. A word goes in the volume whose span covers it, so neighbouring words share a volume.

**Rule.**
- store holding key k = the store whose span [low, high) contains k
- a range query [a, b) touches only the stores whose spans overlap it

**Cost.** The split points have to be chosen and moved as data grows, which needs a map of spans (B-shard-map does that work for hash rings too). Spans fill unevenly, so some stores grow faster than others.

**Breaks when.** Keys rise with time. If the key is a timestamp, every new write falls into the last span. At 12,000 writes a second and 1,000 per store, the last store is asked for 12 times what it can take while the other 17 sit idle. The fix is a key that leads with something spread out (a customer id) and ends with the time.

**Unlocks.** Nothing on the table stands on it yet, and no problem is placed here.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Sorting keeps order and loses spread; hashing keeps spread and loses order. A partition scheme picks one, and the read pattern decides which.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. We have not read a source on the first range-split stores, so we claim no origin.

## On AWS

Pointers only: the block row names no service. Look for sort keys inside a partition in DynamoDB as the nearest thing.

## In numbers

proposed: writes=12000; per_store=1000; writes/per_store = 12 times what the newest span can take when the key is a timestamp.

## Referee

none: cited. No class tests range splits yet; D08Hashing covers the opposite trade, spread without order.
