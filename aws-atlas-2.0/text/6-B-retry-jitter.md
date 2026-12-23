<!-- V8 · 2026-12-23 03:54 CST -->
# B-retry-jitter · Retry with backoff and jitter

Layer 6 · level 2 · lenses: rel · keep or derive: KEEP

## The pressure

Silence is answered with a retry, since a lost request is lost for good unless someone asks again. But a retry is more load on the thing that is already struggling. If every caller retries at once, the pause ends in a wave. And retries stack: with 3 tries at each of 3 layers, the bottom layer sees 27 times the load when every call fails and 2 when half do (3 × 3 × 3, DR-021).

## The block

**Picture.** A crowd at a door that has just reopened. If all push together, all push again together; if each waits a random time, longer each time they fail, the crowd drains.

**Rule.**
- retry only what is safe to repeat (D07), and only on errors that may pass, such as a timeout or a busy signal, never on a request that is wrong
- wait longer after each failure: base × 2 to the power k, up to a cap (100 ms, 200 ms, 400 ms, and so on up to 10 s)
- add jitter: choose the wait at random between 0 and that bound, so 1,000 callers spread across the interval; backoff alone leaves them in step
- cap the tries and the share of calls that may be retries (say 10 percent), and retry in one layer only, since the layers multiply

**Cost.** Each caller waits longer when things go wrong, and the sum of all tries must fit inside the caller's own time limit (B-timeout). A retry budget adds state to keep.

**Breaks when.** Retries keep an overloaded dependency overloaded. A server that does 100 a second and still works on calls whose caller has gone, given 80 a second with 3 tries each, faces 240 once calls time out: after a 5 s outage its line never drains, and jitter only spreads the 240. A 10 percent budget holds it near 88 and it recovers, if normal load × 1.1 is under capacity. B-circuit-breaker and B-load-shedding exist to stop that.

**Unlocks.** Nothing stands on it in the tree yet.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Randomness is how many independent callers avoid acting as one. Growing waits give a sick part time to recover; only the cap and the budget bound the total load.

**Fact** (AWS, dated). F101: For low-cost control-plane and data-plane calls Amazon prefers to retry at a single point in a call stack, because retries at every layer multiply: the Builders' Library article on timeouts and retries gives five layers of three tries, 243 times the load on the database. F102: Amazon caps retries locally with a token bucket: a client retries freely while tokens last and then only at a fixed rate. The Builders' Library article on timeouts and retries says this behaviour was added to the AWS SDK in 2016. F103: Amazon adds random jitter to retry backoff and considers it for timers and delayed work; for scheduled work each host gets the same jitter value every time, so that overload repeats in a pattern that can be diagnosed.

**Story** `[label: documented]` `[src: src-jacobson-1988]`. Exponential backoff between retransmissions goes back at least to Jacobson and Karels' 1988 SIGCOMM paper on TCP congestion, which argued that stability needs it (F522). That row does not cover jitter itself.

## On AWS

Pointers only: the AWS SDKs include retry behaviour with backoff, and some services retry on your behalf. Look up what each layer in your path retries, so that you do not stack them without knowing.

## In numbers

DR-021: three tries over three layers = 3 to the power 3 = 27 times the load at the bottom.

## Referee

D07Idempotency retries payments through a lossy channel and checks that the effect stays single only when the record is stored with the effect (D07). BkRetryJitter runs the layers, 1,000 callers against a server that takes 20 calls per 10 ms (25,500 calls over 433 s with backoff alone, about 3,400 in 1.5 s with jitter) and the storm above.
