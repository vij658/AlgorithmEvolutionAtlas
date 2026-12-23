<!-- V8 · 2026-12-23 08:08 CST -->
# B-fan-out-write · Fan-out on write

Layer 4 · level 4 · lenses: perf · keep or derive: KEEP

## The pressure

A timeline shows the latest posts of the 200 accounts a user follows. Built at read time, each view asks 200 places and waits for the slowest; if one call in a hundred is slow, 1 − 0.99 to the power 200 = 86.6 percent of views contain a slow call (Q07). The alternative is to do the work once, when the post is written, and leave reading trivial.

## The block

**Picture.** A newspaper printed once and delivered to each subscriber's door. Reading is instant; the labour is in the delivery round.

**Rule.**
- when a post is made, append its id to the list of every follower, a list kept in a store cut by follower (B-hash-partition) and cached (B-cache-aside)
- a read fetches the one list and the posts it names: one lookup, not 200
- the work moves to the write: 10,000 posts a second × 200 followers on average = 2,000,000 list writes a second
- the other way, with the same traffic, is B-fan-out-read; choose by comparing posts × followers with reads × accounts followed: here 2,000,000 list writes a second against 20,000,000 lookups a second (100,000 views of 200 accounts), so writing is cheaper

**Cost.** Write amplification, equal to the number of followers, and the storage of all the lists. A user who never returns still gets a list written.

**Breaks when.** An account has a very large following: 10,000,000 followers means 10,000,000 writes for one post, which at 100,000 a second takes 100 s to deliver. The usual cure is a hybrid: fan out on write for ordinary accounts, and for the few huge ones merge their posts in at read time. Deleting a post also means finding it in every list.

**Unlocks.** Nothing stands on it in the tree yet.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). The work of answering a question can be done early or late. Doing it early costs once per write and per follower; doing it late costs once per read. The cheaper side is the one that happens less often.

**Fact** (AWS, dated). F444: When an Amazon SQS queue is subscribed to an Amazon SNS topic, each message published to the topic makes SNS send a message to the queue, as a JSON document holding the published subject and message plus metadata. The guide says SNS pushes time-critical events to applications so they need not poll, and SQS decouples sender and receiver so they need not be available at the same time, with messages kept in the queue for later processing.

**Story** `[label: documented]` `[src: src-feeding-frenzy-2010]`. In 2010 Yahoo researchers asked how to build a page of the recent events from everyone a user follows. The plain answer, push, writes each event into every reader's stored feed as it happens, so reads are fast; it wastes work when readers never look, and one user already had over 4.6 million followers (F473).

## On AWS

Pointers only: no AWS service stands for this block. A key-value store partitioned by follower and an in-memory cache are the usual parts; look up what each offers for appending to a list.

## In numbers

DR-124: list writes a second = 10,000 × 200 = 2,000,000. DR-125: delivery of one post from an account with 10,000,000 followers at 100,000 writes a second = 100 s.

## Referee

Q07FanOut lists every slow and fast pattern of small fan-outs exactly and simulates fan-outs of 10 and 100 against the formula (Q07). BkFanOutWrite copies 40,000 posts into follower lists (8,000,000 writes) and gets the same feeds as BkFanOutRead; a post to ten million followers takes 100 seconds and holds an ordinary post back 99 seconds; a hybrid gives the same feeds with no post over 999 writes; a delete finds the post in 200 lists.
