<!-- V1 · 2026-12-21 20:34 CST -->
# B-stampede-guard · Stampede guard

Layer 3 · level 4 · lenses: rel, perf · keep or derive: KEEP

## The pressure

A hot entry is read 5,000 times a second and takes 200 ms to rebuild. It expires. While one caller rebuilds it, 5,000 × 0.2 = 1,000 more arrive, find nothing, and all start the same costly rebuild (Q03). The store slows under the sudden load (Q04), the rebuilds take longer, more callers pile in, and a small expiry becomes an outage.

## The block

**Picture.** A crowd at a closed door in the morning. If everyone pushes at once nothing opens. If one person fetches the key and the others wait a moment, the door opens for all.

**Rule.**
- single flight: on a miss the first caller takes a short-lived marker and rebuilds; the others wait briefly or are given the old value
- serve stale while refreshing: keep the old value a little past its time, hand it out, and let one request renew it
- refresh early: when an entry is near the end of its life, one request renews it in the background before it expires
- spread the expiry times by a random amount, and remember "not found" for a short while so that a missing key does not reach the store every time

**Cost.** More logic, and a waiting caller may add up to the rebuild time. The marker itself must expire, in case the one holding it dies.

**Breaks when.** The marker never expires because its holder crashed, so the entry is never rebuilt. Or the old value is kept past the point where anyone should trust it. Or every entry was created at the same moment and they all fall due together.

**Unlocks.** Nothing stands on it in the tree yet.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Many callers asking the same expensive question are one question, not many. Make the system answer it once. The tail after an expiry is a product of rate and rebuild time (Q03), so shorten either.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. We have not read a documented origin for this, so we do not claim one.

## On AWS

Pointers only: Amazon ElastiCache gives the store for the marker and the values. Look up its atomic set-if-absent operation and how entries expire.

## In numbers

proposed: callers that miss during a rebuild = rate × rebuild time = 5,000 × 0.2 = 1,000, reduced to 1 rebuild with a guard.

## Referee

Q03Little checks the rate times time rule behind the count of callers in the rebuild window.
