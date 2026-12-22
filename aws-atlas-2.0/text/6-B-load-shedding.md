<!-- V1 · 2026-12-21 20:04 CST -->
# B-load-shedding · Load shedding

Layer 6 · level 3 · lenses: rel · keep or derive: KEEP

## The pressure

Backpressure (layer 5) asks producers to slow down, but users and retries do not always listen. When arrivals approach what the server can do, waits explode (Q04): a server that handles 100 requests a second answers in 0.1 s at 90 arriving, and in 1 s at 99. Clients time out, retry, and the server spends its time on answers nobody is waiting for.

## The block

**Picture.** A restaurant that is full turns new guests away at the door, so the guests already seated still get their food.

**Rule.** Measure goodput, the requests answered correctly and in time. When in-flight work or queue time passes a limit, refuse new work at once with a cheap error, choosing by priority, so goodput stays flat as offered load rises.

**Cost.** Some users get an error on purpose. Fast rejections make latency graphs look better than they are, and shedding can hide the signal that autoscaling waits for.

**Breaks when.** The rejection itself is expensive, or it happens too late. If refusing a request costs a tenth of serving it, a server offered 10 times its capacity spends its whole capacity just refusing.

**Unlocks.** placed: DS-054.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). For one server with random arrivals, time inside is 1 ÷ (service rate − arrival rate), so the last few percent of load cost the most (Q04). Keeping arrivals below that point keeps every accepted request fast.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. We have not read a documented origin.

## On AWS

Pointers only: API Gateway (request-rate limits in front of a service), AWS WAF (rate rules), ALB (connections refused when targets are full).

## In numbers

proposed: mu = 100, lam = 99; 1 ÷ (mu − lam) = 1 s in the system, against 1 ÷ (100 − 90) = 0.1 s at 90.

## Referee

none: cited. No class in referee/ tests Q04 yet; a queue simulation would.
