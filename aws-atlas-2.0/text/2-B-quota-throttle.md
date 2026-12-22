<!-- V1 · 2026-12-21 20:36 CST -->
# B-quota-throttle · Quotas and throttling

Layer 2 · level 1 · lenses: ops, rel · keep or derive: KEEP

## The pressure

Every API has a limit, and a caller above it is slowed or refused (M05). A batch job that sends 1,000 requests at once to an API that allows 100 a second, with a burst of 200, sees 200 go through and 800 refused. Retried at once, the 800 meet the same limit again. Limits are part of the machine, not an accident of it.

## The block

**Picture.** A bucket of tokens under a tap. The tap adds 100 tokens a second up to 200; each request takes one; with an empty bucket the next request waits.

**Rule.**
- a token bucket has a rate and a burst size; a request takes a token or is throttled with a clear "slow down" answer
- the minimum time to push n items at rate r is n ÷ r: 1,000 ÷ 100 = 10 s; with a full bucket of 200 it is (1,000 − 200) ÷ 100 = 8 s
- a throttled caller backs off with jitter (B-retry-jitter) and spreads its work out; an immediate retry only adds to the pile
- the limit is usually shared by everything in the account and Region that makes the same call, so add up all the callers, not one
- some limits can be raised on request and some are fixed; find out which before the day it matters

**Cost.** Batch jobs run slower than the hardware could manage, and a design must hold work in a queue while it waits for tokens. A limit raised for one Region does not follow you to the next.

**Breaks when.** Retries are immediate and many callers share one limit: each refusal makes more traffic and the refusals continue. Or the limit sits on a call that you do not make yourself, because a service makes it for you, once per item.

**Unlocks.** B-capacity-planning.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). A shared resource with a limit must have a rule for who waits, and the rule is usually a rate with a burst. Respecting it is cheaper than finding out what the platform does to a caller that ignores it (Q04).

**Fact** (AWS, dated). none yet. Never guess a limit; look up the one for the call and the Region at the moment of the decision.

**Story** `[label: unknown]`. We have not read a documented origin for this, so we do not claim one.

## On AWS

Pointers only: Service Quotas (see the limits and ask for a change) and Amazon API Gateway (throttling for the APIs you offer). Look up the default and the adjustable limits of each service you call.

## In numbers

proposed: time to push 1,000 items at 100 a second with a burst of 200 = (1,000 − 200) ÷ 100 = 8 s.

## Referee

none: cited. The page rests on M05, which has no checker class yet.
