<!-- V10 · 2026-12-23 14:39 CST -->
# B-fan-out-read · Fan-out on read

Layer 4 · level 4 · lenses: perf · keep or derive: DERIVE

## The pressure

The opposite choice: store each post once under its author, and build a reader's timeline when they ask for it. A post costs one write, whoever follows. But each view asks the stores of every account the user follows, 200 of them, and the view takes as long as the slowest. At 100,000 views a second that is 20,000,000 lookups a second, and 86.6 percent of views meet a slow call if one in a hundred is slow (Q07).

## The block

**Picture.** A reader going round the shops each morning to collect that day's papers, instead of having them delivered. Nothing is wasted on those who do not read, but each reader walks.

**Rule.**
- store posts by author (B-hash-partition), newest first
- on a read, ask the store of each followed account for its recent posts, in parallel, and merge by time or rank to the top 50
- put a deadline on the whole: show what has arrived when it passes, and say that it is partial
- cache the merged result for a short time (B-cache-aside), because the same view is often asked again

**Cost.** Read latency is that of the slowest of 200 calls, and read load is 200 times the views. In return writes are cheap, there is no storm when a huge account posts, and the view is always fresh.

**Breaks when.** The user follows thousands of accounts, so each view makes thousands of calls. Or most reads land on a few big accounts: these are hot keys (D08), and a cache in front (B-cache-aside) or more copies of them (B-read-replica) takes the load.

**Unlocks.** Nothing stands on it in the tree yet.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Doing the work late is right when writes are many and each is read by few. It turns a cost per write into a cost per read, and the tail of the slowest call (Q07) becomes the main thing to manage.

**Fact** (AWS, dated). F467: DynamoDB BatchGetItem fetches items by primary key from one or more tables, up to 100 items and 16 MB in one call, and may fetch them in parallel to cut response time. It returns them in no particular order. If a size, throughput or per-partition limit is hit it returns a partial result, with UnprocessedKeys to retry from. Reads are eventually consistent unless ConsistentRead is set.

**Story** `[label: documented]` `[src: src-feeding-frenzy-2010]`. The same 2010 Yahoo paper names the other plain answer, pull: fetch the followed users' events when the reader opens the page. It wastes less on readers who never come but does more work at each view, so the authors decided for each producer and reader pair, weighing how often the reader looks against how often the producer posts: many looks per event favour storing ahead, few favour fetching at read time (F473).

## On AWS

Pointers only: no AWS service stands for this block. F467 is one case, a DynamoDB batch read; look up how the store you use does parallel reads and what it offers to bound the time of a call.

## In numbers

DR-122: lookups a second = views × accounts followed = 100,000 × 200 = 20,000,000. DR-123: chance of a slow call in a view = 1 − 0.99 to the power 200 = 86.6 percent.

## Referee

Q07FanOut lists every slow and fast pattern of small fan-outs exactly and simulates fan-outs of 10 and 100 against the formula (Q07). BkFanOutRead merges the lists of the accounts followed into 2,000 feeds, each equal to a plain scan of all posts; a read costs one call per account followed (20,000,000 calls for 100,000 views), 86.60203251 percent of views meet a slow call, and on a skewed graph one account takes ten times the mean load.
