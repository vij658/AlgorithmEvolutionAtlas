<!-- V1 · 2026-12-21 20:02 CST -->
# B-dns · Names to addresses

Layer 2 · level 2 · lenses: perf, rel · keep or derive: KEEP

## The pressure

Callers need one stable thing to dial, but the balancer's addresses change, and on a bad day the whole site may need to move. If 6,944 requests a second are dialled straight to an address, moving means telling every caller. A name that can point somewhere new breaks that tie.

## The block

**Picture.** A phone book that callers keep a copy of for a while. To move house you change the entry; each caller sees the new address when their copy expires and they look it up again.

**Rule.**
- a change reaches a caller at most one time-to-live after it is made, if the caller honours the time-to-live
- requests still sent to the old address ≈ rate × seconds until copies expire

**Cost.** Every first lookup adds a round trip. A short time-to-live means faster moves and more lookups; a long one means fewer lookups and slower moves.

**Breaks when.** A client or resolver keeps an answer longer than it was told to. With a 300-second time-to-live and 6,944 requests a second, up to about 2.08 million requests can still go to the old address during a move, and more if some caches ignore the expiry. Test it by moving a name in a drill and counting traffic at the old place.

**Unlocks.** B-edge-cache and B-global-routing.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Distance costs time, so answers are cached near the caller; any cache trades freshness for speed. A name is a level of indirection, and its cache sets how fast a change takes effect.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. We have not read a documented origin, so we do not claim one.

## On AWS

Pointers only: Route 53 (answers names, can return different answers by health, place or weight).

## In numbers

proposed: stale = rate*ttl with rate=6944.444, ttl=300 gives about 2,083,333 requests that may still reach the old address.

## Referee

none: cited
