<!-- V2 · 2026-12-22 22:47 CST -->
# Job BR2: block referees for layer 2 (9 blocks)

**CLOSED on Tue 2026-12-22 at 22:48: the lead is writing these referees itself. Never start this seat.** The card stays as the lead's own spec.

ALLOW: referee/Bk*.java referee/INDEX-blocks.csv text/2-B-*.md

## Why

Four blocks have a referee (eviction and lifetime, consistent hashing, idempotent consumer, circuit breaker); the other 86 have none. A referee is a Java program that plays the block's Rule against a model built another way, so that a wrong Rule or a wrong number fails a check. This job writes the nine of layer 2, the first layer that has many machines.

Do not start before the refill on Tue 2026-12-22 at 13:00 CST (see `LEAD-ORDERS.md`).

## Read first

1. `duet/BLOCK-REFEREES.md`: how to write one, the same for every BR seat. Follow it exactly.
2. The four worked examples it names, in `referee/`.
3. For each block below, its page `text/2-B-<name>.md`: the Rule lines and "In numbers" are what the class must test. A number marked (page) below is quoted from the page; if it differs from the page, the page wins, and you say so in `/tmp/unsure.txt`.

## Do

One class per block, in this order. The "model" and the "must show" columns are a starting point: you may build a better model, but every number on the page must come out of it, and each class needs a broken variant or a second model so that a check can fail.

| block | class | model to build | what the program must show |
|---|---|---|---|
| B-load-balancer | `BkLoadBalancer` | Three policies (round robin, least outstanding requests, hash of a key) over a fleet whose requests cost unequal amounts; seeded | Round robin is even in count but not in load when costs differ; least outstanding keeps the busiest machine's queue within a bound you derive; a hash sends one key to one machine every time; the machines needed = ⌈6,000 ÷ 700⌉ = 9 (page), found by sweeping the fleet size until the busiest machine is under its limit |
| B-stateless-fleet | `BkStatelessFleet` | n machines, each up with probability a, and k of them needed; a request may go to any of them | The availability of "at least k of n up" by enumerating every up-and-down pattern (small n) equals the binomial sum, and a seeded simulation for larger n agrees within mean ± 6 standard deviations; the page's availability figures (for example 0.99989) come out; losing one machine loses no data, and keeping state on one machine does (the broken variant) |
| B-health-check | `BkHealthCheck` | A probe every 10 s, out after 3 misses in a row, back in after 2 passes: a state machine over a probe stream; a death at every offset inside the probe period | The real detection time for every offset (expected: 20 to 30 s; the page says 3 × 10 = 30 s, so show that 30 s is the worst case and say in `/tmp/unsure.txt` if the page's wording needs "at most"); requests lost before a dead machine is dropped = (6,000 ÷ 9) × 30 ≈ 20,000 (DR-106); a deep probe catches a machine whose dependency is down while a shallow one does not; when every target looks unhealthy, sending to all is better than sending to none (show it on a shared-dependency failure) |
| B-autoscaling | `BkAutoscaling` | A fleet controller on a seeded load curve: target tracking, a start-up lag, a cooldown | Target tracking: 10 machines at 80 percent to hold 50 percent need 10 × 80 ÷ 50 = 16 (page); load growing 10 percent a minute over a six-minute lag has grown 1.1⁶ = 1.77 times when the new machines arrive (page); on a noisy load the fleet size flips direction many times without a cooldown and far fewer with one (count the flips; derive the bound); the broken variant has no cooldown |
| B-zone-spread | `BkZoneSpread` | z zones; a fleet spread evenly against one placed in a single zone; each zone failing in turn | The share of capacity lost when a zone fails is 1 ÷ z if spread and all if not; the fleet survives the loss of one zone only if the others can carry the load, so utilisation u ≤ (z − 1) ÷ z; the page's numbers (the 0.923 and the 67 and 44 percent figures: read what each is) come out of the model |
| B-dns | `BkDns` | Caching resolvers with a time to live, an authority that changes its answer at a chosen time; a seeded population | A user can keep the old answer for at most the TTL after the change (exact over all offsets); the authority's load = resolvers ÷ TTL queries a second (page), by a tick run within a derived bound; a lower TTL moves users sooner and costs more queries: the two curves cross the way the page says |
| B-network-boundary | `BkNetworkBoundary` | An evaluator of allow-only rules over three tiers, named by group; a reachability search from "internet" | Ordered pairs of 3 tiers = 6, allowed = 2 (web to application, application to data) and the other 4 refused, exhaustively (DR-108); anything not allowed is refused; when a list can both allow and deny, deny wins in every order of the rules; the data tier is unreachable from the internet by graph search over the allowed edges. What a subnet or a route table is on AWS is not code-decidable: say so in `/tmp/unsure.txt` and build only the rule evaluator |
| B-quota-throttle | `BkQuotaThrottle` | A token bucket (refill rate, burst size) and a fixed-window counter | A bucket of 1,000 refilling 100 a second under a sustained demand of 200 drains in (1,000 − 200) ÷ 100 = 8 s (page: read the exact statement); the admitted amount over any window T never exceeds rate × T + burst (derive; test over a seeded stream); the fixed window lets through nearly twice the limit around a window edge (the broken variant) |
| B-conditional-write | `BkConditionalWrite` | An item with a version number; writers that read, change and write back, with and without a condition | Without a condition, every interleaving of two read-add-write writers that overlaps loses an update (enumerate them); with compare-and-set plus a retry loop the final value = the number of successful writes; the chance that a write meets a conflicting one = 100 × (1 − e^(−rate × window)) = 39.35 percent for the page's numbers, by a seeded simulation within mean ± 6 standard deviations |

## Index

Add one row per class to `referee/INDEX-blocks.csv`: `block-id,class,,`. Then run `python3 -I tools/awsatlas.py referee`: it compiles every class, runs the ones listed and writes `checks` and `status` back. Never type those two columns. Never touch `referee/INDEX.csv`.

## Do not

Do not change a Rule, a number, a Fact or a Story on a page: only its Referee part (see `duet/BLOCK-REFEREES.md`). If the program shows a page is wrong, or a block cannot be decided by code, say so in `/tmp/unsure.txt` as that file describes.

## Done when

Every block above has a passing class or a line in `/tmp/unsure.txt` that says why not; `python3 -I tools/awsatlas.py check` prints `CHECK PASSED`. Push a checkpoint after every three classes (`finish BR2`, then `start BR2` again). Write `/tmp/unsure.txt` and run `finish BR2`.
