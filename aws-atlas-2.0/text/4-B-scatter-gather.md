<!-- V8 · 2026-12-23 08:03 CST -->
# B-scatter-gather · Scatter and gather

Layer 4 · level 4 · lenses: perf · keep or derive: DERIVE

## The pressure

A search over 50 shards has no single store that can answer. The only way is to ask every shard and merge the answers. The time is then that of the slowest of 50. If each shard is slow one time in a hundred, 1 − 0.99 to the power 50 = 39.5 percent of searches are slow (Q07). And a surprise: adding shards does not raise the number of searches the cluster can take.

## The block

**Picture.** A call to every branch office for the day's figures. The head office cannot close the books until the last branch answers, and every branch is called every time.

**Rule.**
- send the query to all shards in parallel, take the best few from each, and merge
- set a deadline; if it passes, answer with what came and say that it is partial
- hedge: if a shard has not answered by its 95th percentile time, send the same query to a second copy and take whichever is first; this adds about 5 percent load
- the capacity of scatter queries is that of one shard: if a shard takes 2,000 queries a second, the cluster takes 2,000 however many shards there are, because every query hits every shard

**Cost.** Each query costs n requests, so 1,000 searches a second against 50 shards is 50,000 requests a second. The tail grows with n.

**Breaks when.** One shard is down or very slow and the answer is partial or late. Or the scatter is used for the hot path of the product, where one key-to-one-shard would have done; B-hash-partition and B-secondary-index exist to avoid it.

**Unlocks.** Nothing stands on it in the tree yet.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). A request that waits for n calls inherits the tail of all of them (Q07). Scatter trades capacity for completeness, because every shard is asked every time.

**Fact** (AWS, dated). F450: AWS Prescriptive Guidance describes scatter-gather: a request goes to several recipients in parallel, and an aggregator collects the replies and combines them or picks the best. Two modes: distribution, where a controller divides the request among known recipients and can hand a lagging one's work to another, and auction, where the request goes to a topic and recipients answer into a response queue. When every recipient must finish before the final step, the slowest sets the response time; a reply built after timeouts is partial and should say so.

**Story** `[label: documented]` `[src: src-tail-at-scale]`. In 2013 Jeff Dean and Luiz Barroso showed that rare slowness becomes common when a request waits for many servers: with servers slow one time in a hundred, 63 percent of requests that touch 100 of them take over a second (F310). They also described sending a second copy of a request to another replica after a wait, and taking whichever answer comes first (F311).

## On AWS

Pointers only: no AWS service stands for this block. Look up how the search or database service you use fans a query out, and what it offers for a time limit and for partial results.

## In numbers

DR-128: slow searches = 1 − 0.99 to the power 50 = 0.395. Requests a second = 1,000 × 50 = 50,000.

## Referee

BkScatterGather confirms 39.5 percent at 50 shards. With exponential call times, a hedge after the 95th percentile adds 5 percent load and cuts the searches slower than a call's 99th percentile from 39.5 to 9.5 percent; a deadline at that point gives a partial answer 39.5 percent of the time, one shard missing in 77 of 100 partial answers. Q07FanOut lists every slow and fast pattern of small fan-outs exactly and simulates fan-outs of 10 and 100 against the formula (Q07).
