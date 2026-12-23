<!-- V7 · 2026-12-23 05:29 CST -->
# B-conditional-write · Conditional write

Layer 2 · level 4 · lenses: rel · keep or derive: KEEP

## The pressure

A stateless fleet (B-stateless-fleet) has many machines, and any of them may serve the next booking. Two of them read seat 14C from the record store (B-record-store), both see it free, and both write "sold". The second write silently replaces the first, and two people hold one seat. A lock on one machine cannot help, because the two writers are on different machines.

## The block

**Picture.** A shop till that only opens if you say the amount that is in it now. Say the old amount after someone else has paid in, and the drawer stays shut; you count again and retry.

**Rule.**
- read the record and its version, then write "set seat 14C to sold only if its version is still 7"
- the store checks and writes in one step; a loser gets a clear refusal, not a silent overwrite
- the loser reads again and decides: retry, pick another seat, or tell the user (LC-0729)
- the store applies the winning writes one at a time in its own order, so every reader sees one history (D04)

**Cost.** Refused writes and the reads and retries that follow them. On a hot record most of the work is losing.

**Breaks when.** Contention is high. With 10 buyers a second on one seat and 0.05 s between read and write, the chance that someone else writes inside your window is 1 − e^(−10 × 0.05) = 39 percent. At that rate the record needs a queue or a reservation in front, not more retries. It also breaks when the condition checks the wrong thing, such as a flag instead of the version.

**Unlocks.** B-lease-fencing stands on it, which uses one to refuse a stale leader; so do B-interval-index and the problems LC-0729, LC-0731 and LC-2241.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Read, then write, is two steps, and anything can happen between them. Putting the check inside the write makes it one step that only the store can order.

**Fact** (AWS, dated). F702: DynamoDB PutItem, UpdateItem and DeleteItem accept a condition expression. The whole expression must be true against the most recent version of the item, or the write is refused with ConditionalCheckFailedException. Setting ReturnValuesOnConditionCheckFailure to ALL_OLD returns the item as it stands with that error; the default returns nothing. F700: S3 takes two conditional headers on PutObject, CompleteMultipartUpload and CopyObject. If-None-Match with the value * lets the write through only when no object has that key yet; If-Match with an ETag lets it through only when the current object still has that ETag. In a versioned bucket If-None-Match looks only at the current version, so a delete marker counts as no object.

**Story** `[label: documented]` `[src: src-ddb-version-control, src-s3-cond-write-2024]`. DynamoDB's guide names the failure this block exists for: without concurrency control, two writers can each read an item and write it back, and one update is lost; its answer is a version attribute plus a conditional write, so that the second writer's write fails and it retries (F493). S3 came to the same need late: in 2024 it added a check that no object exists under the key yet, so parallel clients can write without overwriting objects another client wrote, and need no agreement layer of their own (F494).

## On AWS

Pointers only: Amazon DynamoDB (a condition expression on a put or update, refused when the item has changed) and Amazon S3 (look up which conditional request headers it honours on a write).

## In numbers

proposed: chance of a clash = 100 × (1 − exp(−rate × window)), with rate = 10 writes a second and window = 0.05 s, gives 39.35 percent.

More drills: DR-057, DR-058.

## Referee

BkConditionalWrite tries every order of up to four writers: without a condition an update is lost whenever any two read-to-write windows overlap, and a lock on each machine changes nothing, while a version check ends every order at the right value. Ten writers arriving together need 55 attempts and 45 are refused. D04SameOrder checks the same-order rule.
