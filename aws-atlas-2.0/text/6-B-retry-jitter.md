<!-- V1 · 2026-12-21 20:04 CST -->
# B-retry-jitter · Retry with backoff and jitter

Layer 6 · level 2 · lenses: rel · keep or derive: KEEP

## The pressure

A timeout leaves the caller with nothing. The only way to get an answer is to ask again, but retries are extra load sent exactly when the server is struggling. Three layers that each try three times send 3^3 = 27 calls to the bottom layer for one user click.

## The block

**Picture.** A crowd at a closed door. If everyone knocks again every second, the door never opens. If each person waits longer after each try, and a slightly different time, the knocks spread out.

**Rule.**
- wait before try k = random between 0 and min(cap, base × 2^k)
- retry only operations that are safe to repeat (D07)
- retry at one layer, not at every layer: load at the bottom grows as tries^layers

**Cost.** Added latency for the unlucky callers, and a request can still succeed twice if the operation is not idempotent.

**Breaks when.** Every layer retries. With 5 layers and 3 tries each the bottom sees 3^5 = 243 times the load. With base 0.1 s and no jitter, all callers that failed together wake together at 0.1, 0.2, 0.4, 0.8 and 1.6 s.

**Unlocks.** B-load-shedding, B-saga; placed: DS-013, DS-054.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Retrying is the only answer to silence (D02), and it is safe only for idempotent work (D07). Near full load, extra arrivals make waits explode (Q04), so retries must slow down as failures grow.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. We have not yet read a source on who first added jitter, so we claim no origin.

## On AWS

Pointers only: the AWS SDKs (built-in retry modes with backoff), Step Functions (retry settings per state), SQS (a message reappears after its visibility time and is tried again).

## In numbers

DR-021: 3 tries at each of 3 layers give 3^3 = 27 times the load at the bottom.

## Referee

none: cited. No class in referee/ tests D07 or the multiplication of stacked retries yet.
