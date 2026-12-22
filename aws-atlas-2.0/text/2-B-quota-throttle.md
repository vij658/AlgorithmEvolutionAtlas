<!-- V8 · 2026-12-22 11:47 CST -->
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

**Fact** (AWS, dated). F014: A service quota is the most resources or operations a service allows; some apply to a whole account, some to each Region. Every service sets defaults, and an adjustable quota can be raised on request, which AWS may approve, deny or partly approve. F015: EC2 throttles API requests for each account in each Region with a token bucket; a call over the limit fails with RequestLimitExceeded. The EC2 guide advises retrying throttling and server errors with exponential backoff, a maximum delay, a maximum number of tries and jitter, and fixing client errors before any retry. F406: The Builders' Library article on fairness in multi-tenant systems says calls over a rate limit are generally answered with status code 429, though some AWS services return 503 instead. It describes load shedding as rejecting work cheaply so that the server keeps consistent performance for the requests it does accept. Never guess a limit; look up the one for the call and the Region at the moment of the decision.

**Story** `[label: documented]` `[src: src-dynamodb-2022]`. DynamoDB's engineers first split a table's allowance equally among its partitions, which throttled skewed tables with spare capacity; they replaced it with token buckets refilled from a central count (F498, F319).

## On AWS

Pointers only: Service Quotas (see the limits and ask for a change) and Amazon API Gateway (throttling for the APIs you offer). Look up the default and the adjustable limits of each service you call.

## In numbers

DR-109: time to push 1,000 items at 100 a second with a burst of 200 = (1,000 − 200) ÷ 100 = 8 s.

## Referee

BkQuotaThrottle plays the bucket tick by tick and confirms the 200, 8 s and 10 s; immediate retries cost 321,400 attempts, and five callers each under the limit are refused together. Q04Queue covers the waiting; M05 has no class.
