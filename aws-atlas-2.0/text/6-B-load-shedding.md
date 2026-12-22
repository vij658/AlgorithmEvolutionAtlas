<!-- V1 · 2026-12-21 20:26 CST -->
# B-load-shedding · Load shedding

Layer 6 · level 3 · lenses: rel · keep or derive: KEEP

## The pressure

A server can do 100 requests a second. As the arrivals approach that, the wait grows without bound (Q04): the mean time in the system is 1 ÷ (service rate − arrival rate), 0.1 s at 90 a second, 1 s at 99. Now 130 a second arrive. The backlog grows by 30 each second; after 10 s, 300 requests are waiting 3 s each. If clients give up after 1 s, every answer arrives too late and the useful work done is nothing.

## The block

**Picture.** A restaurant host who says "full, come back later" to the twentieth party, so that the tables already seated are served on time instead of all tables being served late.

**Rule.**
- cap the work inside the system at a limit found from Q03: 100 a second × 0.2 s target = 20 requests at a time
- when the limit is reached refuse at once with a clear busy answer; refusing costs almost nothing, waiting costs everything
- refuse the least valuable first: background jobs before user requests, and requests that have already waited longer than their caller will
- the clients that are refused back off (B-retry-jitter) instead of coming straight back

**Cost.** Some callers are turned away while the system is up. The limit must be right: too low wastes capacity, too high gives no protection. And refusing needs a client that can cope with a refusal.

**Breaks when.** The limit is a fixed number and the speed of the system changes under it, for instance a slower dependency halves the capacity, so the old limit lets in twice what can be served. The remedy is a limit that follows measured latency. It also breaks when work is refused only after the costly part, such as parsing, has been done; refuse at the front.

**Unlocks.** Nothing stands on it in the tree yet.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Past the knee of the curve extra load lowers the useful work done. Giving up some work early is what keeps the rest inside its time.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. We have not read a documented origin for this, so we do not claim one.

## On AWS

Pointers only: the throttling features of the front door in use (Amazon API Gateway has them), concurrency limits on functions, and a bounded queue in front of workers. Look up which error a client receives when work is refused.

## In numbers

proposed: limit in flight = service rate × target time = 100 × 0.2 = 20; backlog growth = arrivals − service = 130 − 100 = 30 a second.

## Referee

Q03Little checks the rate times time rule that gives the limit.
