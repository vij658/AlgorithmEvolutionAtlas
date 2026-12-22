<!-- V1 · 2026-12-21 20:05 CST -->
# B-fan-out-read · Fan-out on read

Layer 4 · level 4 · lenses: perf · keep or derive: KEEP

## The pressure

Pushing every post into every follower's mailbox breaks on large accounts: one post to 10,000,000 followers is 10,000,000 writes, about 100 seconds of work at 100,000 writes a second. For those accounts it is cheaper to store the post once and let readers come and get it.

## The block

**Picture.** Each author keeps a short list of their own newest posts. To build a feed, ask each followed author for their list and merge the lists by time, as when merging k sorted lists.

**Rule.**
- writes per post = 1
- calls per feed view = number of accounts followed
- chance a view is slow = 1 − (1 − p)^n for n calls each slow with probability p

**Cost.** Every read pays for the fan-out, and the slowest call sets the time. A cache of recent posts per author helps, but the merge still runs per view.

**Breaks when.** Readers follow many accounts. With 100 calls each slow 1 time in 100, about 63 percent of views are slow; with 300 calls, about 95 percent. That is why large systems mix the two blocks: pull only the few huge accounts, push the rest.

**Unlocks.** Problems LC-0355 and LC-0023 (merging sorted lists is the read step); design DS-004.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Waiting for n independent calls is slow when any one of them is slow, so the tail grows with n even when each call is usually fast.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. We have read no source on its history.

## On AWS

Pointers only: the block row names no service. The per-author lists are usually a cache split by author.

## In numbers

DR-010: 100 × (1 − 0.99^100) = 63.4 percent of 100-way reads are slow.

## Referee

none: cited until the R1 branch is folded. Its class Q07FanOut checks this formula by listing every pattern for small n and by simulation for n of 10 and 100.
