<!-- V6 · 2026-12-21 22:00 CST -->
# B-retry-jitter · Retry with backoff and jitter

Layer 6 · level 2 · lenses: rel · keep or derive: KEEP

## The pressure

Silence is answered with a retry, since a lost request is lost for good unless someone asks again. But a retry is more load on the thing that is already struggling. If every caller retries at once, the pause ends in a wave. And retries stack: with 3 tries at each of 3 layers, the bottom layer can see up to 3 × 3 × 3 = 27 times the load it was meant to (DR-021).

## The block

**Picture.** A crowd at a door that has just reopened. If everyone pushes at the same instant nobody gets in; if each person waits a random time, longer each time they fail, the crowd drains.

**Rule.**
- retry only what is safe to repeat (D07), and only on errors that may pass, such as a timeout or a busy signal, never on a request that is wrong
- wait longer after each failure: base × 2 to the power k, up to a cap (100 ms, 200 ms, 400 ms, and so on up to 10 s)
- add jitter: choose the wait at random between 0 and that bound, so 1,000 callers spread across the interval instead of arriving together
- cap the tries and the share of calls that may be retries (say 10 percent), and retry in one layer only, since the layers multiply

**Cost.** Each caller waits longer when things go wrong, and the sum of all tries must fit inside the caller's own time limit (B-timeout). A retry budget adds state to keep.

**Breaks when.** The dependency is overloaded and the retries keep it overloaded. Past the knee of the curve each extra request makes all the others slower (Q04), so a retry wave can hold a service down after the original cause is gone. B-circuit-breaker and B-load-shedding exist to stop that.

**Unlocks.** Nothing stands on it in the tree yet.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Randomness is how many independent callers avoid acting as one. Growing waits reduce the load on a sick part in the time it needs to recover, and the cap and budget keep the total bounded.

**Fact** (AWS, dated). F101: Amazon prefers to retry at a single point in a call stack, because retries at every layer multiply: the Builders' Library article on timeouts and retries gives a five-layer stack with three tries per layer that puts 243 times the load on the database. F102: Amazon caps retries locally with a token bucket: a client retries freely while tokens last and then only at a fixed rate. The Builders' Library article on timeouts and retries says this behaviour was added to the AWS SDK in 2016. F103: Amazon adds jitter to backoff and to periodic timers and delayed work, and prefers a fixed per-host jitter value to a fresh random one so that overload repeats in a pattern that can be diagnosed.

**Story** `[label: documented]` `[src: src-jacobson-1988]`. Exponential backoff between retransmissions goes back at least to Jacobson and Karels' 1988 SIGCOMM paper on TCP congestion, which argued that stability needs it (F522). That row does not cover jitter itself.

## On AWS

Pointers only: the AWS SDKs include retry behaviour with backoff, and some services retry on your behalf. Look up what each layer in your path retries, so that you do not stack them without knowing.

## In numbers

DR-021: three tries over three layers = 3 to the power 3 = 27 times the load at the bottom.

## Referee

D07Idempotency lets clients retry payments through a lossy channel with a server that can crash after applying, and checks that the effect stays single only when the record is stored with the effect (D07). Q04Queue runs a one-server queue customer by customer against the formula, and also shows the counter-case of a fixed service time (Q04).
