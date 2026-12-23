<!-- V6 · 2026-12-23 14:49 CST -->
# AR-07 · Survive partial failure

## How we got here

At 211 machines something fails every 4.74 days, and most failures are partial: one call slow or lost while the rest work. Take a feed load to call 8 stores, each slow one time in a hundred. It is slow when any one is, with chance 1 − 0.99^8 = 7.7 percent, nearly one load in thirteen (Q07). Waiting is the danger: a stuck call holds a worker, the callers behind it pile up, and one sick part brings down the parts that are well.

## The design

The type does not change; each call to another part is now guarded. Every call has a deadline, set a little above the slow end of normal, from the rate of false timeouts one will accept (**B-timeout**, F100). The deadline is a guess about silence, never a fact (D02), so what follows must be safe to repeat (D07). A failed call may be tried again, but in one layer only, waiting longer each time by a random amount, and with a cap on the share of calls that may be retries (**B-retry-jitter**; F101, F102). When too many recent calls to a part fail, a breaker stops calling it for a cooldown and answers from a cache or with a plain error, which also lets the part recover (**B-circuit-breaker**, F449). Each part has a pool of workers of its own, so one slow store fills only its pool and calls to the others still find a worker (**B-bulkhead**, F022). When the work inside reaches a limit worked out from the target latency, new requests are refused at once, background work first (**B-load-shedding**, F109). Each caller of our own front door gets a token bucket, a rate and a burst, so one noisy caller cannot take everyone's capacity (**B-quota-throttle**); AWS meets us the same way, since EC2 throttles API requests for each account in each Region with a token bucket (F015), so our own callers must expect a refusal and back off.

## The numbers

These figures are assumptions of the walk, not facts about AWS. A call to a store is slow one time in a hundred, invented.

- A feed load that waits for 8 stores is slow with chance 1 − 0.99^8 = 0.0772553, 7.73 percent, against 1 percent for one store (DR-323).

Retries at the worst moment. A store stops answering at the peak, 10,000,000 × 24 × 3 / 86,400 = 8,333.3 feed loads a second, each calling it once. Three tries at one point send it 3 × 8,333.3 = 25,000 calls a second; three tries at each of two layers send 9 × 8,333.3 = 75,000 (DR-341); a retry budget of 10 percent holds it to 1.1 × 8,333.3 = 9,167 (DR-342).

One retry. If slow calls are independent, both tries are slow with chance 0.01 × 0.01 = 0.0001, so a load of 8 calls is left with a part missing with chance 1 − 0.9999^8 = 0.0008, 0.08 percent (DR-343). The 7.73 percent still wait one deadline longer, and when one store is sick every try is slow, which is the case the breaker is for.

No breaking point is stated: this rung hardens the type and does not move its limit.

## What breaks next

D02 says silence is ambiguous. A deadline that passes does not say whether the post was saved, so a retry may save it twice, and a caller may report a failure for work that was done. The same doubt hits the 33 shards: at one failover in 1,000 days each, one comes every 1,000 / 33 = 30.3 days, and a standby that takes over while the old primary is merely slow leaves two that both take writes. D01 makes this routine, not rare. AR-08 makes the parts agree on who leads and what happened.

## Alternatives and skips

- Check what the platform already does before adding a retry: the AWS SDK retries with a token bucket (F102), and a second layer of retries multiplies the first.
- Skip the breaker where there is no fallback to build, since a breaker that opens onto nothing turns a slow answer into a certain error.
- Skip the wall while there are few parts: separate pools reserve more workers than one shared pool needs (120 against 105 for three parts), and a deadline with a shed limit bounds the damage.

## Referee

ArLadder lists every pattern of slow and quick calls for S = 1 to 16 stores and matches 1 − 0.99^S, with 0.0772553 at 8. It replays the retry storm, counting 3 calls for each original in one layer, 9 in two and 1.1 with a budget of 10 percent, and lists the one-retry chance of 0.0008. The same sums are the drills DR-341 to DR-343, which the check recomputes.
