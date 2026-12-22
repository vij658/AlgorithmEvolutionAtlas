<!-- V6 · 2026-12-22 08:14 CST -->
# B-stampede-guard · Stampede guard

Layer 3 · level 4 · lenses: rel, perf · keep or derive: KEEP

## The pressure

A hot entry is read 5,000 times a second and takes 200 ms to rebuild. It expires. While one caller rebuilds it, 5,000 × 0.2 = 1,000 more arrive, find nothing, and all start the same costly rebuild (Q03). The store slows under the sudden load (Q04), the rebuilds take longer, more callers pile in, and a small expiry becomes an outage. Take a store that shares its speed equally among running rebuilds and can run 200 at full speed: the first rebuild ends after 2.2 s, not 0.2, by when about 11,000 callers have started one, and the store stays busy with the copies for 11 s in all. At 100 it ends after 164 s; only a store that can run 1,001 keeps to 0.2 s.

## The block

**Picture.** A crowd at a closed door in the morning. If everyone pushes at once nothing opens. If one person fetches the key and the others wait a moment, the door opens for all.

**Rule.**
- single flight: on a miss the first caller takes a short-lived marker and rebuilds; the others wait briefly or are given the old value
- serve stale while refreshing: keep the old value a little past its time, hand it out, and let one request renew it
- refresh early: when an entry is near the end of its life, one request renews it in the background before it expires
- spread the expiry times by a random amount, and remember "not found" for a short while so that a missing key does not reach the store every time

**Cost.** More logic, and the 1,000 waiting callers wait 0.1 s on average and 0.2 s at most. The marker itself must expire, in case the one holding it dies.

**Breaks when.** The marker never expires because its holder crashed, so the entry is never rebuilt. A marker that is too short lets a second caller rebuild (rebuild times random with mean 0.2 s, exponential: 0.5 s is outlasted by 8 percent, 2 s by 1 in 22,000); one that is too long blocks the entry that long after a crash. Or the old value is kept past the point where anyone should trust it. Or every entry was created at the same moment and they all fall due together.

**Unlocks.** Nothing stands on it in the tree yet.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Many callers asking the same expensive question are one question, not many. Make the system answer it once. The tail after an expiry is a product of rate and rebuild time (Q03), so shorten either.

**Fact** (AWS, dated). F021: Queues should be bounded or served newest first so the system does not spend work on requests whose clients have already given up. A cache that goes cold can overload what sits behind it, so warm it first or limit concurrency.

**Story** `[label: documented]` `[src: src-xfetch-2015]`. In 2015 Vattani, Chierichetti and Lowenstein, one of them at Goodreads, part of Amazon, described the stampede: a popular cached item expires, many requests rebuild it at once, and the store behind the cache is overloaded (F510). Their fix, XFetch, lets each request rebuild a little early, with a chance that rises as expiry nears (F511).

## On AWS

Pointers only: Amazon ElastiCache gives the store for the marker and the values. Look up its atomic set-if-absent operation and how entries expire.

## In numbers

DR-119: callers that miss during a rebuild = rate × rebuild time = 5,000 × 0.2 = 1,000, reduced to 1 rebuild with a guard.

proposed: the first rebuild ends at (k × e^((1,001 − k) ÷ k) − 1) ÷ 5,000 s, 2.2 s at k = 200.

## Referee

Q03Little checks the rate times time rule behind the count of callers in the rebuild window. BkStampedeGuard runs the storm one rebuild at a time against the formula, for stores that run 2,000 down to 100 at full speed, then single flight and the marker's time to live.
