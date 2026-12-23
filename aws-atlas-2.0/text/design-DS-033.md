<!-- V3 · 2026-12-23 05:39 CST -->
# DS-033 · Collaborative editing

## The ask

Let several people type into one document at the same time, see each other's changes within a fraction of a second, and always end up with the same text. The figures are invented and each is worked out.

- 50,000 documents open at the peak, 4 editors each, each editor sending 3 small changes a second: 50,000 × 4 × 3 = 600,000 changes a second.
- A change is about 100 bytes: 600,000 × 100 = 60 MB a second.
- Others should see a change within 200 ms.
- No typed character is ever lost, and every editor ends with the same text, even after a train tunnel.

proposed: changes a second = documents × editors × changes each = 50000 × 4 × 3 = 600,000.

## Version 1: one machine

One server holds each document; an editor saves the whole text every few seconds and the last save wins. It works for one person. What breaks first is not load but correctness: two people save within the same seconds and one person's paragraph disappears without a trace.

## Then, one pressure at a time

### Step 1 · Send changes that merge

**Pressure.** Two editors type at the same spot in the same second; keeping the last whole save loses the other's work.
**Block.** B-conflict-resolution: editors send small changes, "insert x after character id 7f.12", not whole texts. Each character carries a unique id made of the editor's id and a counter, so two inserts at the same spot are ordered by a fixed rule on their ids and both are kept. Changes made this way give the same text whatever order they arrive in (F534, F535).
**Cost.** Every character carries an id, which makes the document's working form several times larger than its text, and deleted characters leave markers until cleaned up.
**Next.** Changes now need a single place to meet.

### Step 2 · One lane per document

**Pressure.** Changes for one document handled by different servers in different orders make undo, cursors and saved versions disagree, even when the text converges.
**Block.** B-ordering-keys: every change for a document carries its id as the key, and one server owns each document's lane; it gives each change the next sequence number.
**Cost.** One document's changes all pass through one server, a limit of one machine per document, which is fine at tens of editors.
**Next.** An editor who drops off must catch up.

### Step 3 · Keep the changes as a log

**Pressure.** An editor in a tunnel misses 40 seconds of others' changes; resending the whole document to every reconnecting editor is costly for long documents.
**Block.** B-append-only-log: the document is its last snapshot plus the log of changes since; a returning editor says "I have up to 4,812" and receives the rest. A snapshot is cut every 1,000 changes, and the log before it can be dropped.
**Cost.** The log must survive the server, so it is written to a replicated store before a change is acknowledged, which adds a few milliseconds.
**Next.** Every editor must hear every change quickly.

### Step 4 · Send each change to the others

**Pressure.** Four editors polling for changes every second miss the 200 ms target and waste requests.
**Block.** B-pub-sub: each document has a topic; the lane server publishes each sequenced change, and each editor's open connection is a subscriber. A slow editor's buffer is bounded; past it, the editor is told to catch up from the log.
**Cost.** Thousands of open connections per server, and a reconnect storm when a server restarts.
**Next.** 600,000 changes a second do not fit one server.

### Step 5 · Spread documents over servers

**Pressure.** 600,000 changes a second and 200,000 open connections against servers that take about 30,000 changes a second each. Each change is also pushed to the 3 other editors, 600,000 × 3 = 1,800,000 pushes a second; say a push costs a fifth of taking in a change (invented), so a change costs 1 + 3 × 0.2 = 1.6 units and the load is 600,000 × 1.6 = 960,000 units a second.
**Block.** B-hash-partition: a document is placed on a lane server by a hash of its id; the rule plans a server at 70 percent of its limit, 0.7 × 30,000 = 21,000 units a second, so 960,000 / 21,000 = 45.7 rounds up to 46 servers. Each takes 50,000 / 46 = 1,087 documents, 600,000 / 46 = 13,043 changes and 1,800,000 / 46 = 39,130 pushes a second, and 200,000 / 46 = 4,348 open connections.
**Cost.** One very busy document still lives on one server; a server's loss moves its 1,087 documents, whose editors reconnect and catch up from the log, and the other 45 servers then take 960,000 / 45 = 21,333 units a second each, 71 percent of the limit.
**Next.** Nothing more of our own: the changes merge by construction, so no agreement protocol is needed, and the ask names no second Region.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| concurrent edits never lost | B-conflict-resolution | merge rules in the editor library |
| one order per document | B-ordering-keys | a lane server per document |
| catch up after a gap | B-append-only-log | DynamoDB for the log, Amazon S3 for snapshots |
| changes pushed in 200 ms | B-pub-sub | API Gateway WebSocket APIs |
| 600,000 changes a second | B-hash-partition | partition key on document id |

When a lane server fails, its documents move to others; their editors reconnect, fetch the changes they missed from the log and carry on. Nothing typed is lost, because a change counts only once it is in the replicated log, and the editor resends any change not yet acknowledged.

## Alternatives not taken

- Lock a paragraph while someone types in it: simple and no merging, but people wait for each other. It wins for forms with a few separate fields.
- A central server that rewrites each change against the others it has seen: smaller changes, but a hard algorithm that needs the server for every step. It wins where documents are huge and characters carry no ids.
- Whole-document saves with "keep both" on conflict: nothing lost, but a person must merge. It wins for files edited a few times a day.

## The six lenses, one line each

- Operational excellence: alarm on the time from a change to its delivery at the 99th percentile.
- Security: only people the document is shared with may join its topic.
- Reliability: the replicated log and snapshots mean a lost server loses nothing.
- Performance efficiency: small changes, pushed, never whole documents.
- Cost optimization: snapshots let old logs be dropped.
- Sustainability: idle documents close their topics and hold no server.

## Referee

D04SameOrder checks that copies applying the same operations in the same order end equal, and that operations that commute need no order, which is what Step 1 builds. D03Clocks checks that machine clocks cannot order events, which is why the ids use counters, not times. The rates are proposed: sums.
