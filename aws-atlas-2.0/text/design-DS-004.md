<!-- V4 · 2026-12-23 08:30 CST -->
# DS-004 · News feed

## The ask

Show each person the latest posts of the people they follow, newest first, when a few accounts have millions of followers. The figures are invented and each is worked out.

- 30 million people open the feed 10 times a day: 30,000,000 × 10 ÷ 86,400 = 3,472 views a second, 10,417 at three times the average (B-sizing).
- They post 0.1 times a day each: 30,000,000 × 0.1 ÷ 86,400 = 34.7 posts a second, 104 at the peak.
- An account has 200 followers on average; the largest has 10 million.
- A feed of 500 post ids at 8 bytes is 4 KB, so 30 million feeds are 120 GB.
- A feed opens in under 200 ms; a post appears in followers' feeds within a minute.

proposed: feed writes at the peak = 30000000 × 0.1 ÷ 86400 × 3 × 200 = 20833 a second.

## Version 1: one machine

One database holds posts and a table of who follows whom. A feed is a query: the latest posts of everyone I follow, sorted by time. For a club of a thousand people it is ideal. It breaks on reads: someone who follows 200 accounts (the average, since every follow is one follower of someone) makes 200 lookups per view, and at 10,417 views a second that is 10,417 × 200 = 2.1 million reads a second on one machine.

## Then, one pressure at a time

### Step 1 · Build the feed when the post is made

**Pressure.** 2.1 million reads a second at the peak, for a page that changes only when someone posts.
**Block.** B-fan-out-write: when a post is made, add its id to the feed list of each follower. A view then reads one list and the posts it names. B-cache-aside keeps the lists and the popular posts in memory.
**Cost.** The work moves to the write: 104 posts a second × 200 followers = 20,833 list writes a second. A deleted post must be removed from every list.
**Next.** The person posting should not wait for 200 writes.

### Step 2 · Let the post return at once

**Pressure.** A post that waits for every follower's list waits for 200 writes, and for the largest account for 10 million.
**Block.** B-queue: the post is stored, one message goes on a queue, and it returns. Workers take the message and write the lists. The feed is behind by the age of the oldest message, which is the number to watch.
**Cost.** A follower may see a post a few seconds late. A message can arrive twice, so adding an id to a list must be safe to repeat.
**Next.** One account still means 10 million writes.

### Step 3 · Treat the giants differently

**Pressure.** One post from the 10-million account is 10,000,000 list writes. Even a fan-out fleet that could write 100,000 list entries a second (assumed: nearly five times the 20,833 a second the ordinary load needs) spends 10,000,000 ÷ 100,000 = 100 s on that one post, and that breaks the one-minute promise for everyone queued behind it.
**Block.** B-fan-out-read for the few accounts above 100,000 followers: their posts are not pushed. At view time the feed merges the stored list with the latest posts of the giants the viewer follows.
**Cost.** A view now makes one list read plus one read per followed giant, a handful for most people. The rule "who is a giant" needs a list kept up to date.
**Next.** The lists outgrow one machine.

### Step 4 · Split the lists by follower

**Pressure.** 120 GB of lists and 20,833 writes a second. Suppose one node takes 10,000 writes a second planned at 70 percent: ceil(20,833 ÷ 7,000) = 3 nodes now, more as people join.
**Block.** B-hash-partition: place each feed list by a hash of the follower's id, so one view reads one node and the writes of one post spread over all of them.
**Cost.** "Every feed that contains post p" now spans all nodes, which makes deletes a fan-out of their own.
**Next.** Every view also reads the giants' posts.

### Step 5 · Spread the giants' reads

**Pressure.** If half of all viewers follow the same giant, its recent posts are read 10,417 × 0.5 = 5,208 times a second: one key on one node.
**Block.** B-read-replica with B-cache-aside: keep the giant's recent posts in k copies, say 10, each on its own node, and have each viewer read one copy at random (B-random-choice); the cache holds them in memory with a lifetime of a few seconds. These are copies of one value, not the sub-keys of a split key, which spreads a key that is written hot; this key is read hot and changes only when the giant posts.
**Cost.** A new post must reach all 10 copies, and a viewer may miss it for one lifetime.
**Next.** Nothing more of our own: the ask has no ranking, no ads and one Region, so no time windows, no scoring and no copies across Regions.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| a view is one read | B-fan-out-write, B-cache-aside | ElastiCache in front of DynamoDB |
| posting returns at once | B-queue | SQS with a fleet of workers |
| giants are merged at read time | B-fan-out-read | the same post table, read by author |
| lists outgrow one node | B-hash-partition | DynamoDB keyed by follower id |
| a giant's posts read everywhere | B-read-replica, B-cache-aside | several cached copies in ElastiCache |

When the fan-out workers fall behind, feeds go stale but still open, and the age of the oldest message shows how far behind. The weak spot is a new giant who has not yet been moved to the read side.

## Alternatives not taken

- Fan-out on read for everyone: no write storm, but 2.1 million reads a second. It wins when views are rare and following lists are short.
- Fan-out on write for everyone, giants included: one rule, but a single post can take minutes to deliver. It wins when no account has more than tens of thousands of followers.
- Rebuild each feed in a nightly batch: cheap, but a day late. It wins for a digest email.

## The six lenses, one line each

- Operational excellence: alarm on the age of the oldest fan-out message, not on the queue length.
- Security: a list holds only ids; each post is checked against its privacy setting when read.
- Reliability: if the queue workers stop, feeds go stale rather than empty.
- Performance efficiency: one list read plus a few giant reads per view.
- Cost optimization: cap feed lists at 500 ids, so storage stays at 120 GB however long people stay.
- Sustainability: inactive people's feeds need not be filled; build them on their next visit.

## Referee

Q07FanOut checks that a request waiting on n parallel calls is slow far more often than one call, which is why a view should not wait on 200 reads. Q03Little checks that the backlog equals the arrival rate times the wait, which gives the feed delay. D08Hashing checks that one hot key cannot be spread by hashing, which is why the giants get step 5. The node and copy counts are proposed: sums.
