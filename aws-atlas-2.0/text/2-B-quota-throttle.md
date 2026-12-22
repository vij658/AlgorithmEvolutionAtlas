<!-- V1 · 2026-12-21 20:02 CST -->
# B-quota-throttle · Quotas and throttling

Layer 2 · level 1 · lenses: ops, rel · keep or derive: KEEP

## The pressure

A fleet can now absorb far more than one machine could, and so can its callers. One buggy client in a retry loop can send ten times its normal rate and starve everyone else. Every shared service, ours and the ones we call, has to cap what any one caller may take.

## The block

**Picture.** A bucket of tokens that refills at a steady rate. Each request takes one token; when the bucket is empty, the request is slowed or refused until tokens return.

**Rule.**
- most a caller can send in t seconds = burst + rate × t
- a caller over the limit is told to slow down, and should wait before trying again

**Cost.** Some legitimate requests are refused on a spike. Callers need retry logic that backs off, and the limits themselves must be watched and raised before growth meets them.

**Breaks when.** Callers retry at once when refused: the refusals then add load instead of shedding it. It also breaks when the limit is checked on each machine separately, so a caller spread over 14 machines gets 14 times its share.

**Unlocks.** B-capacity-planning; LC-0359 and DS-002 stand on it.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Waits explode near full load, so a service protects itself by refusing early rather than queueing forever. A bucket with 200 tokens refilling at 100 a second lets through at most 200 + 100 × 10 = 1,200 requests in 10 seconds.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. We have not read a documented origin, so we do not claim one.

## On AWS

Pointers only: Service Quotas (where the limits on an account are listed and raised), API Gateway (lets you set rate and burst limits on an API you publish).

## In numbers

proposed: most = burst+rate*t with burst=200, rate=100, t=10 gives 1,200 requests in 10 seconds.

## Referee

none: cited
