<!-- V8 · 2026-12-23 15:00 CST -->
# B-load-shedding · Load shedding

Layer 6 · level 3 · lenses: rel · keep or derive: KEEP

## The pressure

A server can do 100 requests a second. As the arrivals approach that, the wait grows without bound (Q04): the mean time in the system is 1 ÷ (service rate − arrival rate), 0.1 s at 90 a second, 1 s at 99. Now 130 a second arrive. The backlog grows by 30 each second; after 10 s, 300 are queued and a new request waits 3 s. If clients give up after 1 s, every answer after about 3.3 s is too late and the useful work done is nothing.

## The block

**Picture.** A restaurant host who says "full, come back later" to the twentieth party, so that those already seated are served on time.

**Rule.**
- cap the work inside the system at a limit found from Q03: 100 a second × 0.2 s target = 20 requests at a time (not a bound: with random service times about 1 answer in 100 takes over 0.3 s)
- when the limit is reached refuse at once with a clear busy answer; refusing costs almost nothing, waiting costs everything
- refuse the least valuable first: background jobs before user requests, and requests that cannot be answered before their caller gives up
- the clients that are refused back off (B-retry-jitter) instead of coming straight back

**Cost.** Some callers are turned away while the system is up. And refusing needs a client that can cope with a refusal.

**Breaks when.** Too low a limit refuses work the server could do: with random service times at 90 percent load a limit of 2 refuses 30 percent. Too high (above rate × the callers' timeout, 100 here) it protects little. Fixed while the system slows (half the capacity), the old limit of 20 lets an answer take 0.4 s, twice the target. The remedy is a limit that follows measured latency. Refusal that comes after the costly part, such as parsing, saves little; refuse before it.

**Unlocks.** Nothing stands on it in the tree yet.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Past the knee of the curve extra load lowers the useful work done. Giving up some work early is what keeps the rest inside its time.

**Fact** (AWS, dated). F109: Amazon services reject excess requests early so that the requests they accept keep low latency, and they give load-balancer health pings the highest priority so that an overloaded fleet is not shrunk further. F110: Amazon measures goodput, the requests answered without error and fast enough to be useful, beside throughput, and load-tests services well past their breaking point, aiming for goodput that stays flat as offered load keeps rising. F111: Amazon keeps shed requests out of latency metrics, logs the client and operation rejected, alarms on large volumes, warns that misconfigured shedding can mask CPU autoscaling signals, and plans zone-failover headroom around shedding.

**Story** `[label: documented]` `[src: bl-16]`. The article's author, on Amazon's Service Frameworks team, describes struggling to pick default connection limits for servers and load balancers: too low and requests were cut off with capacity to spare, too high and servers slowed to a crawl, and a value that suited one workload failed when the workload or its dependencies changed (F486). That is the need. An overloaded server keeps accepting work, passes the client's timeout, and its clients retry and multiply the load (F487); rejecting early, with health pings first, is the answer in F109.

## On AWS

Pointers only: the throttling features of the front door in use (Amazon API Gateway has them), concurrency limits on functions, and a bounded queue in front of workers. Look up the error a client receives when work is refused.

## In numbers

DR-150: limit in flight = service rate × target time = 100 × 0.2 = 20. Backlog growth = arrivals − service = 130 − 100 = 30 a second.

## Referee

BkLoadShedding runs one server request by request and matches the figures above to a seeded run or the closed form of a queue with room for the limit.
