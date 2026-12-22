<!-- V3 · 2026-12-21 22:24 CST -->
# B-versioned-store · Versions read at a point in time

Layer 3 · level 3 · lenses: rel · keep or derive: KEEP

## The pressure

A record store (B-record-store) keeps the latest value of each key and throws the old one away. Then someone asks what the price was at 09:00 yesterday, or a bad deploy writes garbage at 14:02 and you need everything as it stood at 14:01. The old values are gone, and no amount of reading brings them back.

## The block

**Picture.** A ledger where nothing is erased. Each change is a new line with its number; to see the book as of line 500, read every key's last line at or before 500.

**Rule.**
- a write never replaces: it appends (key, version, value), with versions that only rise for that key
- a read "as of v" finds the largest version ≤ v by binary search over the key's versions (LC-0981): ⌈log₂ 50⌉ = 6 steps for 50 versions
- take versions from one counter or a snapshot number (LC-1146), not from machine clocks, which disagree (D03)
- copies that apply the same versions in the same order hold the same history (D04)

**Cost.** Storage grows with every write: 1,000,000 keys × 50 versions × 1 KB = 50 GB. A retention rule must say when old versions may go.

**Breaks when.** Versions come from wall clocks on several machines: a write stamped 10:00:01 by a fast clock hides a later write stamped 10:00:00 by a slow one. It also breaks when retention deletes the very version that a recovery needs.

**Unlocks.** Nothing stands on it in the tree yet; LC-0981 and LC-1146 stand on it.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Keeping history turns "what is it" into "what was it at v". The price is storage and a number that orders the versions honestly.

**Fact** (AWS, dated). The Dynamo paper describes keeping more than one version of a value, with vector clocks recording which version descends from which, and the client reconciling conflicting versions on read, F302, as of 2026-12-21.

**Story** `[label: documented]` `[src: src-multiversion-buckley]`. Buckley and Silberschatz describe the multiversion idea: an update writes a new version instead of overwriting the old one, so a transaction can read a suitable older version. They trace its use to a 1973 Honeywell file system and name several who developed it formally, among them Reed's 1978 MIT thesis (F514). A read may still wait until the version it needs has been inserted. We have not read an older origin.

## On AWS

Pointers only: Amazon S3 Versioning (keeps each version of an object) and DynamoDB point-in-time recovery (restores a table as it stood at an earlier moment; look up how far back it reaches).

## In numbers

proposed: storage = keys × versions × kb ÷ 1,000,000, with 1,000,000 keys, 50 versions and 1 KB each, gives 50 GB.

## Referee

D03Clocks runs processes whose clocks are offset and drift and checks that cause and effect is found from message order, not clock readings; that is why versions come from a counter here.
