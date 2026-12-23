<!-- V4 · 2026-12-23 10:07 CST -->
# AR-06 · Precompute what readers want

## How we got here

A feed load asks every shard, so it is slow 1.99 percent of the time at two shards and 2.97 at three (Q07), against the 2 allowed. So build the feed at write time: when a note is written, copy it into the feed of each follower, kept on that follower's shard. A feed load reads one row on one shard again, slow 1 percent of the time. The price moves to the write: a post becomes about 200 inserts, and no author should wait for them.

## The design

The copy is made on write (**B-fan-out-write**), by workers behind a line. The program server stores the post, puts one message in the line and answers; workers take messages at their own pace, and more can be added unseen (**B-queue**). A standard SQS queue delivers at least once, in best-effort order (F007), so a message may come twice, late or out of order. Each part below answers one of those.

The notifier and the search index want the same post: the server publishes one event to a topic, and each subscriber has its own queue, so a slow one holds up no other (**B-pub-sub**; F444 describes an SNS topic feeding SQS queues). A repeat must do no harm, so each insert carries an id of post and follower, checked in the write that inserts it (**B-idempotent-consumer**, D07). A message that fails five times moves to a second queue that someone watches (**B-dead-letter**). The line is bounded, the age of its oldest message is watched, and a full line tells the producer at once (**B-backpressure**). A delete must not overtake its insert, so the lane is a hash of the follower's id and one worker reads each lane: order holds inside a lane, never across (**B-ordering-keys**).

Storing a post and then queueing it are two steps, and a crash between them loses the copies. So each committed change is also appended to a stream (**B-change-stream**; F617: DynamoDB's stream gives one item's records in order, each once, for 24 hours), and a log keeps them in order, each reader remembering its place, so a lost feed builder is rebuilt by replay (**B-append-only-log**). A post scheduled for tomorrow is stored with its due time and handed to the line when due (**B-delayed-work**).

One kind of author loses. A post by someone with a million followers is a million inserts. For these few the post is not copied; a reader's feed load adds their recent posts at read time, one more call for each such author followed (**B-fan-out-read**). The types are queue and workers, publish and subscribe, a log at the centre and a separate read model.

## The numbers

These figures are assumptions of the walk, not facts about AWS. A user's day is one post, 3 reactions and 96 reads: an insert costs a shard 1 ms, a reaction 4 ms, and one read in ten misses the cache at 1 ms.

- One user-day costs a shard (200 × 1 + 3 × 4 + 0.1 × 96 × 1) / 1,000 = 0.2216 core-seconds, 221.6 ms (DR-319).
- One shard (4 cores at 60 percent, peak 3 times the average) carries 4 × 0.6 × 86,400 / (3 × 0.2216) = 311,913.4, so 311,913 users (DR-320); the copying processor now limits it, before the rows fill the disk at 1,685,985.
- For ten million users, ceil(10,000,000 / 311,913) = ceil(32.06) = 33 shards (DR-321).
- Each machine fails once in 1,000 days, invented, so with 211 machines something fails every 1,000 / 211 = 4.74 days (DR-322).

Machines. Program servers still carry 69,120 users each, so 10,000,000 / 69,120 = 144.7 gives 145 (DR-338); 33 shards with a standby each add 66; 145 + 66 = 211 (DR-339), with no spare for a lost zone.

The famous author. 1,000,000 followers / 200 on average = 5,000 times the work of an average post (DR-340).

No breaking point is stated: this rung ends where failure, not load, is the trouble.

What if: 400 followers, not 200 (DR-372).

## What breaks next

D01 says that with enough parts something is always broken. At 211 machines a failure comes every 4.74 days, and a feed load or a worker calls several parts, so most failures are partial: one call slow or lost while the rest work. D07 reaches beyond the queue, since a caller that retries a silent call can do the work twice. AR-07 puts a deadline on every call, spreads retries, stops calling a sick part, walls off each pool and sheds work when overloaded.

## Alternatives and skips

- Build the feed at read time while it is cheap: up to 3,371,970 users, where AR-05 breaks, the tail stays within 2 percent and nothing is copied.
- Write the copies in the post's own request when the callee is fast and the answer is needed now; the author then waits for 200 inserts.
- Keep a table of current state when nobody needs the history, instead of a log.

## Referee

ArLadder checks 221.6 ms a user-day, finds 311,913 by search (311,914 does not fit), then 33 shards, 145 program servers, 211 machines, one failure every 4.74 days, and that the write side limits a shard before its disk. DR-338 to DR-340 are the same sums as drills.
