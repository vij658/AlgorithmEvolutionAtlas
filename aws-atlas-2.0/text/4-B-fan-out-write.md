<!-- V1 · 2026-12-21 20:05 CST -->
# B-fan-out-write · Fan-out on write

Layer 4 · level 4 · lenses: perf · keep or derive: KEEP

## The pressure

A news feed built at read time asks every account the reader follows for its latest posts. Following 300 accounts, with each call slow 1 time in 100, makes about 95 percent of page loads wait for at least one slow call. Feeds are read far more often than posts are written, so the cost is in the wrong place.

## The block

**Picture.** Each reader has a mailbox. When someone posts, a worker drops the post id into the mailbox of every follower. Reading the feed is opening one mailbox.

**Rule.**
- writes per post = number of followers
- reads per feed view = 1
- delivery time for one post ≈ followers ÷ mailbox writes per second

**Cost.** Writes multiply by the follower count, and so does storage: one post sits in millions of mailboxes. Followers who never read still get delivered to.

**Breaks when.** One account has a huge following. A post to 10,000,000 followers at 100,000 mailbox writes a second takes 100 seconds to reach everyone, and a few such posts in a minute swamp the writers. The usual answer mixes this block with B-fan-out-read: push for most accounts, pull for the largest.

**Unlocks.** Problem LC-0355; design DS-004.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Fan-out multiplies the tail. Moving the fan-out from the read to the write turns many waits the reader feels into work the reader never sees.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. We have read no source on which feed first did this.

## On AWS

Pointers only: the block row names no service. The mailboxes are usually a cache or a key-value table split by reader.

## In numbers

proposed: followers=10000000; rate=100000; followers/rate = 100 seconds to deliver one post.

## Referee

none: cited until the R1 branch is folded. Its class Q07FanOut checks 1 − (1 − p)^n, the read-side tail this block avoids.
