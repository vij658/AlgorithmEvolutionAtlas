<!-- V1 · 2026-12-21 20:04 CST -->
# B-timeout · Timeout

Layer 6 · level 1 · lenses: rel · keep or derive: KEEP

## The pressure

Layer 5 put queues and worker pools between parts, and they hide trouble. A pool of 40 workers serving 1,600 requests a second is fine while each call takes 25 ms. If one dependency stops answering and calls hang for 30 s, Little's law asks for 1,600 × 30 = 48,000 workers. The 40 are gone in a fraction of a second, and the whole service stops for one silent neighbour.

## The block

**Picture.** A kitchen timer next to every phone call. When it rings you hang up, even though the other side may still be talking.

**Rule.** Pick the timeout from the downstream latency you can accept: a timeout at percentile q gives about (1 − q) false timeouts per call. A request that makes n calls sees at least one false timeout with chance 1 − q^n.

**Cost.** Every timeout is a guess (D02): the call may have run and only its reply was late. So what follows a timeout, a retry or an error, must be safe to do even if the work happened.

**Breaks when.** The timeout is set per call but the request fans out. At q = 0.999 and n = 20 calls, 1 − 0.999^20 = 1.98 percent of requests hit a false timeout, twenty times the per-call rate.

**Unlocks.** B-retry-jitter, B-circuit-breaker; placed: DS-013.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Silence cannot be told apart from slowness, so a time limit is the only way to free the resources a call holds. The fan-out rule Q07 multiplies the per-call error.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. We have not read where the practice started, so we claim no origin.

## On AWS

Pointers only: the AWS SDKs (connection and request time limits on every client), Lambda (a function time limit set per function), API Gateway (a time limit on the integration behind it).

## In numbers

proposed: p = 0.001, n = 20; 100 × (1 − (1 − p)^n) = 1.98 percent of requests see a false timeout.

## Referee

none: cited. No class in referee/ tests Q07 yet; a fan-out simulation would.
