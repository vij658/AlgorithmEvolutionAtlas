<!-- V1 · 2026-12-21 21:45 CST -->
# DS-002 · API rate limiter

## The ask

Stop any caller from going over the request rate it agreed to, even though its requests land on many servers at once. The figures are invented and each is worked out.

- 50,000 callers, each with a limit of 100 requests a second and a burst of 200.
- All callers together send 5,000 requests a second on average, 15,000 at three times the average (B-sizing).
- One counter per caller at about 64 bytes is 50,000 × 64 = 3.2 MB: the data is tiny, the rate is not.
- The check may add at most 2 ms to a request, a caller may never get more than its limit plus its burst, and the loss of one counter machine must not stop the API.

proposed: lookups in flight = 15000 × 0.001 = 15 (Q03), at about 1 ms per counter lookup inside a zone (Q02).

## Version 1: one machine

One server keeps a token bucket per caller in memory: a request takes a token or gets "slow down". It is exact and free. It breaks at the second server: with 20 servers each counting alone, a caller spread across them gets 20 × 100 = 2,000 a second, twenty times its limit.

## Then, one pressure at a time

### Step 1 · One count, shared by the fleet

**Pressure.** Twenty servers each count alone, so the limit is multiplied by the fleet size.
**Block.** B-stateless-fleet and B-session-state: the servers keep nothing between requests, and each caller's count lives in one shared store that every server asks. B-quota-throttle sets the rule the store enforces: a rate and a burst per caller.
**Cost.** One store call per request, 15,000 a second at the peak, about 15 in flight. The store is now the thing that can fail.
**Next.** The store holds counts, but a count of what period?

### Step 2 · Count in windows

**Pressure.** A plain per-second counter lets a caller send 100 in the last moment of one second and 100 in the first moment of the next: 200 inside a few milliseconds, twice the limit.
**Block.** B-time-window: keep a counter for the current second and the one before, and estimate the rolling rate as current + previous × (share of the previous second still inside the last 1,000 ms). Each counter expires after 2 s.
**Cost.** Two counters per caller and an estimate: a caller at the limit may get a few percent more or less.
**Next.** One store machine takes all 15,000 updates; growth needs more than one.

### Step 3 · Split the counters

**Pressure.** Suppose one counter machine is planned at 70 percent of 10,000 updates a second, so 7,000. The peak of 15,000 needs ceil(15,000 ÷ 7,000) = 3 machines, and five times the traffic needs ceil(75,000 ÷ 7,000) = 11.
**Block.** B-hash-partition: place each caller's counters by a hash of the caller id, so every server computes the same machine for the same caller and one caller's count is never split.
**Cost.** One machine's loss drops the counts of a third of the callers. The largest caller is one key on one machine.
**Next.** Some callers do not slow down when told.

### Step 4 · Refuse at the front

**Pressure.** A broken client ignores the "slow down" answer and sends 30,000 requests a second, twice the whole peak. Each refusal still costs a store call, so the throttle itself is overloaded by the caller it throttles.
**Block.** B-load-shedding: refuse before the costly part. A server that has just refused a caller remembers it for the rest of that second and refuses again without asking the store, and every server caps its own work in flight.
**Cost.** The memory is per server, so a blocked caller costs at most 20 store calls a second, not 30,000. Honest callers must back off with jitter.
**Next.** The counter store can still be slow or gone.

### Step 5 · Decide what a silent store means

**Pressure.** The counter machine for a third of the callers stops answering. If every request waits for it, 15,000 requests a second pile up behind a dead call.
**Block.** B-timeout: give the counter call 5 ms, so at most 15,000 × 0.005 = 75 calls are waiting at once. On a timeout, let the request through and count it locally until the store returns.
**Cost.** During the outage the limit is per server, up to 20 times the rate: the API stays up and the limit goes soft. An API that must never exceed a limit would refuse instead.
**Next.** Nothing more of our own: the ask has one Region and no billing on the counts, so no logs of counts and no agreement across Regions.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| any server answers | B-stateless-fleet | EC2 Auto Scaling behind an Application Load Balancer |
| one count per caller, shared | B-session-state, B-quota-throttle | ElastiCache |
| no double burst at the window edge | B-time-window | counters with a lifetime in ElastiCache |
| room to grow | B-hash-partition | ElastiCache with several shards |
| abusive callers cost almost nothing | B-load-shedding | AWS WAF rate-based rules in front |
| a slow store does not stop the API | B-timeout | client settings in the service code |

When a counter shard fails, its callers are limited per server until it returns; the others are untouched. The soft limit meanwhile is the weak spot the alarms must show.

## Alternatives not taken

- Each server enforces limit ÷ servers alone: no store, but a caller reaching few servers gets far less. It wins when callers spread evenly and the fleet never changes.
- A managed API front door with usage plans: no code, coarser limits. It wins for a public API with simple tiers.
- An exact count under a lock per caller: never over, but every request waits. It wins at a few hundred a second.

## The six lenses, one line each

- Operational excellence: refusals per caller on a dashboard; an alarm on requests let through by the timeout path.
- Security: limits keyed on a signed caller id, never on an address the caller controls.
- Reliability: the API survives a counter store failure, with a soft limit meanwhile.
- Performance efficiency: one 1 ms lookup per request, none for a caller already refused.
- Cost optimization: 3.2 MB needs a small store; the 15,000 calls a second are the cost.
- Sustainability: refusing at the front spends no work on doomed requests.

## Referee

Q03Little checks that the number in flight equals the rate times the time each one takes, which gives the 15 lookups and the 75 waiting calls. D08Hashing checks that distinct keys spread evenly over buckets, which is why callers spread over the counter shards. The window estimate and the shard counts are proposed: sums.
