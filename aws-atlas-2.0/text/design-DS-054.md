<!-- V2 · 2026-12-23 08:52 CST -->
# DS-054 · Retry storm

## The ask

An order service calls a pricing service 2,000 times a second. One afternoon the pricing service slows down, every caller retries, and a small slowdown becomes an outage that lasts long after its cause is gone. Stop the failure from growing. The figures are invented and each is worked out.

- 2,000 calls a second, normally 50 ms each; pricing can serve 2,500 a second.
- The order service also calls stock and payment services, which are healthy.
- During the incident pricing slows from 50 ms to 2 s.
- Orders that need no price, such as cancellations, must keep working; orders that need one may fail fast.

DR-021 is the same sum as step 3: three tries at each of three layers is 3^3 = 27 times the load at the bottom.

## Version 1: one machine

One order server calls pricing and waits for the answer, however long it takes. It works on a good day. What breaks first is waiting: with no time limit, every call to a slow pricing service holds a worker, and the server's workers run out for every kind of order, not only those that need a price.

## Then, one pressure at a time

### Step 1 · A time limit on every call

**Pressure.** Workers held = rate × time (Q03): 2,000 × 0.05 = 100 on a normal day, 2,000 × 2 = 4,000 when pricing takes 2 s.
**Block.** B-timeout: every call to pricing gives up after 300 ms, a little above the slowest normal call, say 200 ms (invented), so at most 2,000 × 0.3 = 600 workers are held. The time left is passed down, so pricing stops work its caller has abandoned.
**Cost.** A timed-out call may still have run (D02), so anything that follows must be safe to repeat; and the limit must be chosen again when normal latency changes.
**Next.** 600 workers on pricing can still starve the stock and payment calls.

### Step 2 · Separate pools for separate dependencies

**Pressure.** All three dependencies share one pool, so 600 workers stuck on pricing leave too few for stock and payment, and cancellations fail too (F022).
**Block.** B-bulkhead: give pricing its own pool sized by Q03 with headroom, 2,000 × 0.05 × 1.4 = 140 workers, and the others their own. When pricing is slow, its 140 are busy and further pricing calls are refused at once; stock and payment never notice.
**Cost.** Three pools reserve more than one shared pool would, and the walls must go all the way down: a shared connection limit is a hole in the wall.
**Next.** The failed calls now come back fast, and every caller retries them.

### Step 3 · Retry slowly, in one place, within a budget

**Pressure.** Each failed call is tried three times: 2,000 calls become 6,000 a second offered to the pool (2.4 times pricing's 2,500), and even the 140 / 0.05 = 2,800 a second that the pool of step 2 lets through is above 2,500, so it stays down after the cause has passed. If three layers each retry three times, it is 27 times (DR-021); five layers make 243 (F101).
**Block.** B-retry-jitter: retry only in the order service, not in the layers above or below; wait 100, 200, then 400 ms, each chosen at random between zero and that bound, so callers spread out; stop after three tries; and allow retries to be at most 10 percent of calls, 2,000 × 0.1 = 200 a second (F102).
**Cost.** A caller waits longer when things go wrong, and the sum of the tries must fit inside its own time limit.
**Next.** Even 200 retries a second keep knocking on a service that is plainly down.

### Step 4 · Stop calling a service that is failing

**Pressure.** While pricing is down, its pool of 140 workers is held all the time: 140 / 0.3 = 467 calls a second still go out and each wastes 300 ms of a worker, while the other 1,733 of the 2,200 offered (2,000 plus 200 retries) are refused at once.
**Block.** B-circuit-breaker: when more than half of at least 20 calls in 10 s fail, open the breaker for 30 s and fail pricing calls at once, answering with the last cached price list, marked as such, or with a clear "try again shortly". After 30 s let a few trial calls through; close it if they succeed. Add jitter to the 30 s so a thousand order servers do not test pricing in the same second.
**Cost.** For up to 30 s some good calls are refused though pricing may already be back, and the cached-price answer must be built and tested.
**Next.** The order service now protects itself; pricing must protect itself from all its callers, not only this one.

### Step 5 · Pricing refuses what it cannot finish

**Pressure.** Other callers have no breaker, and when pricing recovers, the queued work of the outage arrives together.
**Block.** B-load-shedding at pricing: cap the work inside at capacity × target time, 2,500 × 0.05 = 125 calls at once, and refuse the rest immediately with a busy answer, before parsing them (F109). Refuse background price refreshes before order calls.
**Cost.** Some callers are turned away while pricing is up, and the cap must follow measured latency: if pricing halves its speed, a fixed cap lets in twice too much.
**Next.** Nothing more: the ask is one dependency's failure; splits, queues and agreement are not needed.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| no call waits for ever | B-timeout | the AWS SDK timeout settings |
| one slow dependency cannot take all workers | B-bulkhead | separate client pools in the order service |
| retries that cannot grow the load | B-retry-jitter | the AWS SDK retry modes |
| stop calling a failing service | B-circuit-breaker | the order service's own code |
| the dependency refuses excess early | B-load-shedding | the pricing service's own code, behind an Application Load Balancer |

When pricing slows to 2 s again, orders that need a price fail or use the cached list within 300 ms, cancellations keep working, retries stay under 200 a second, and when pricing recovers it sees at most 125 calls at once instead of a wall of 6,000.

## Alternatives not taken

- No retries at all: no storm, but every brief glitch becomes a failed order. It wins when the caller is a person who can press again.
- Retry at every layer, quickly: fixes single lost packets, but multiplies load 27 or 243 times in an outage. It never wins under load.
- Make pricing big enough for any storm: costly, and the next storm is bigger. It wins only for a dependency that is cheap to over-provision.

## The six lenses, one line each

- Operational excellence: alarm on breaker openings, the retry share and shed requests, each per dependency.
- Security: the busy answer reveals nothing about pricing's internals.
- Reliability: time limits, separate pools, a retry budget, a breaker and shedding at the source.
- Performance efficiency: 140 workers serve pricing on a normal day instead of 4,000 on a bad one.
- Cost optimization: no capacity bought for storms that retries would have made.
- Sustainability: no work is done for callers who have already given up.

## Referee

Q04Queue shows waits climbing without bound as a server nears full load, which is why 6,000 calls against 2,500 never drain. Q03Little checks that the number inside equals rate times time, which gives the 4,000, 600 and 125. D07Idempotency checks that retries through a lossy channel are safe only when the operation repeats harmlessly. The budget and breaker settings are proposed: sums.
