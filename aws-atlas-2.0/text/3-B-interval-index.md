<!-- V5 · 2026-12-22 22:14 CST -->
# B-interval-index · Interval index

Layer 3 · level 5 · lenses: rel, perf · keep or derive: KEEP

## The pressure

A hotel system (DS-034) holds room 412 from the 3rd to the 6th. A new request asks for the 5th to the 8th. A lookup in the ranked index (B-ranked-index) for a booking starting on the 5th finds none, so the room looks free; yet both stays include the night of the 5th. With 100,000 bookings, scanning them all for every request is far too slow, and two requests checking at once can both pass.

## The block

**Picture.** A shelf of bookings ordered by their first night. To test a new stay you look only at its two neighbours on the shelf.

**Rule.**
- keep the ranges of one room as half-open intervals [start, end), ordered by start
- a new range [s, e) overlaps nothing if the neighbour before it ends at or before s and the neighbour after it starts at or after e; finding the two neighbours takes about log2(n) steps
- the test and the insert must be one step, so write them as a conditional write (B-conditional-write) on a version kept for the room: "add [s, e) only if the room is still at version 7"
- LC-0729 is exactly this test; LC-0253 counts how many ranges overlap at once

**Cost.** One version per room means every booking of that room is ordered through one record, so a popular room is a hot key. The alternative, one record per room-night, needs 30 conditional writes for a 30-night stay, and all of them must succeed or be undone.

**Breaks when.** Overlap is allowed up to a count, as with 40 rooms of one type: the two-neighbour test no longer holds, and you must count the ranges that cover each night (LC-0253). It also breaks when ends are closed instead of half-open: a stay that ends on the 6th then clashes with one that starts on the 6th.

**Unlocks.** Nothing stands on it in the tree yet. It is kept because DS-019, DS-034, LC-0253 and LC-0729 need it.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). If the ranges already held never overlap, they are also ordered by their ends, so only the two nearest ranges can clash with a new one. Order turns a search over all bookings into a look at two.

**Fact** (AWS, dated). F468: A DynamoDB Query names one partition key value and may add one condition on the sort key: equal, less, greater, between, or begins-with. The items of a partition are stored sorted by sort key, and the result comes back in that order, ascending by default or descending when ScanIndexForward is false. Limit caps the items evaluated, not necessarily the items returned. A filter expression cannot test key attributes.

**Story** `[label: documented]` `[src: src-ri-tree-2000]`. At VLDB in 2000 Kriegel, Poetke and Seidl noted that temporal, engineering and spatial databases all keep intervals, and that R-trees can do poorly on long, overlapping ones; they credit the interval tree to Edelsbrunner in 1980 (F608). Their version keeps two composite indexes in a plain table and answers an overlap with one query (F609).

## On AWS

Pointers only: Amazon DynamoDB (a sort key on the start time to find neighbours, and a transaction or a condition expression to make the check and the write one step). F468 says what a sort-key query can do. Using it to find the nearest earlier start (a condition on the key, a downward read, a limit of one) is this page's own reading of that fact, not an AWS recipe.

## In numbers

proposed: steps to find the neighbours = ceil(log2(bookings)), with bookings = 100,000, gives 17, against 100,000 for a scan.

More drills: DR-083, DR-084.

## Referee

BkIntervalIndex checks the two-neighbour test against a scan on every set of disjoint stays over 12 days and on 100,000 bookings, within 17 probes. A lookup by start day misses clashes; two requests reading together both pass without the version check. With a count above one the test never double-books but refuses stays that fit. D04SameOrder checks write order.
