<!-- V2 · 2026-12-22 16:45 CST -->
# Job BR9: block referees for layer 8 (11 blocks)

**CLOSED on Tue 2026-12-22 at 16:46: the lead is writing these referees itself. Never start this seat.** The card stays as the lead's own spec.

ALLOW: referee/Bk*.java referee/INDEX-blocks.csv text/8-B-*.md

## Why

Four blocks have a referee (eviction and lifetime, consistent hashing, idempotent consumer, circuit breaker); the other 86 have none. A referee is a Java program that plays the block's Rule against a model built another way, so that a wrong Rule or a wrong number fails a check. This job writes the eleven of layer 8 (operate). Several of these Rules are arithmetic about money, time and people; for those the referee is a small calculator built in integers or exact decimals plus a time-stepped model that arrives at the same number another way. Some Rules are about people and practice and cannot be decided by code: for those, build only the part that can be decided, say in the class comment what is left out, and write a `block | not code-decidable | why` line in `/tmp/unsure.txt` when nothing can be built.

Do not start before the refill on Tue 2026-12-22 at 13:00 CST (see `LEAD-ORDERS.md`).

## Read first

1. `duet/BLOCK-REFEREES.md`: how to write one, the same for every BR seat. Follow it exactly.
2. The four worked examples it names, in `referee/`.
3. For each block below, its page `text/8-B-<name>.md`: the Rule lines and "In numbers" are what the class must test. A number marked (page) below is quoted from the page; if it differs from the page, the page wins, and you say so in `/tmp/unsure.txt`.

## Do

One class per block, in this order. The "model" and the "must show" columns are a starting point: you may build a better model, but every number on the page must come out of it, and each class needs a broken variant or a second model so that a check can fail. Blocks marked "none: cited" on their pages today (alarm, capacity-planning, cost-levers, encryption-keys, game-day, infra-as-code, least-privilege, safe-deploy, tenant-isolation) have no program behind them yet: your class replaces that, so edit the Referee part accordingly.

| block | class | model to build | what the program must show |
|---|---|---|---|
| B-alarm | `BkAlarm` | A budget draining day by day under a constant error ratio; burn-rate alarms with a fast and a slow window | Burn rate = error ratio now ÷ the ratio the objective allows; the time to empty = period ÷ burn rate: 30 × 0.001 ÷ 0.01 = 3 days, and 0.0144 gives about 2.1 days (page), by stepping the budget; a fast burn pages and a slow steady one opens a ticket, with thresholds you derive from "gone before a person would notice"; an alarm on a very short window alone fires on seeded noise (the broken variant) |
| B-capacity-planning | `BkCapacityPlanning` | A load growing g a month against a limit, stepped month by month | Months to the limit = ln(limit ÷ load) ÷ ln(1 + g) = ln(12.5) ÷ ln(1.2) = 13.9 for the page's invented numbers (DR-163), against the stepped run; headroom = limit ÷ peak; "ask for a change when the time left is shorter than the time a change takes" gives the right moment for several lead times; planning at ten times today's load lists the limits in the order they are met (sorted by months) |
| B-cost-levers | `BkCostLevers` | A bill of lines (integer cents) and the five levers of the page | Saving = share cut × line: 0.3 × 876 = 262.8 and 0.1 × 13,500 = 1,350 dollars (DR-016, DR-017); a small cut of a big line beats a big cut of a small one (rank the levers); over a seeded load that swings between 4 and 12 machines, find by sweeping the commitment level that costs least for a stated discount, and show whether it is at the always-there floor of 4 (the page's rule) or somewhat above it: if above, say so in `/tmp/unsure.txt` as `block | the page says commit to the floor | the sweep shows the least cost at level X for discount d` |
| B-encryption-keys | `BkEncryptionKeys` | Envelope encryption with `javax.crypto` (AES; part of Java 11, no new package): one data key per object, wrapped by a master key | Each object has its own data key stored only wrapped; reading needs the data and the master key; after the master key is replaced and the data keys re-wrapped, every object still decrypts, no object's ciphertext bytes changed, and the old master key no longer unwraps; the bytes moved on a change = objects × key size: 10,000,000 × 32 = 320 MB against 10 TB to re-encrypt everything (DR-164); the broken variant uses one key for every object. Never print keys |
| B-game-day | `BkGameDay` | A plan record and a timing table | Measured recovery = detect + decide + restore + verify = 5 + 10 + 25 + 7 = 47 minutes against 30: a gap of 17 (DR-165); a plan validator rejects a plan that lacks a hypothesis, a blast radius, an abort condition or owners for the signals; fixing the biggest step and running again changes the total by exactly that step's saving. What a rehearsal teaches people is not code-decidable: say so in the class comment |
| B-infra-as-code | `BkInfraAsCode` | A declarative desired state, an applier, a world of resources | Applying the same file twice gives the same world (apply ∘ apply = apply) over seeded states; the plan is the difference between file and world, and a change to one resource touches only that resource; the expected number of manual slips n × p = 2,000 × 0.001 = 2, and the chance of at least one wrong setting = 100 × (1 − 0.999²⁰⁰⁰) = 86.5 percent (DR-166), exact against a seeded simulation within mean ± 6 standard deviations |
| B-least-privilege | `BkLeastPrivilege` | A policy evaluator (see `BkIdentityPermission` in BR1) and a count of permissions held | Permissions held = actions × resources: 200 × 1,000 = 200,000 against 3 × 2 = 6, a ratio of 33,333 (DR-167); allowed = (some allow) AND NOT (any deny), with deny winning in every order, exhaustively on a small universe; a loop that starts from nothing and adds only what a failing seeded request proves is needed ends with exactly the permissions the requests use; a log that the holder cannot change is an append-only model (say in a comment that real protection is not code-decidable) |
| B-safe-deploy | `BkSafeDeploy` | A rollout in steps of traffic share with a bug of a given failure rate; a record format read by two versions | Overall error = share × bug rate: 0.01 × 0.1 = 0.1 percent at 1 percent, 1 percent at 10, 10 percent at 100 (DR-168); the expected time to see a bug of rate r at share s is 1 ÷ (s × r × request rate), so a step held shorter than that can pass a bad version (the broken variant), and the rollout stops when the signal trips; the old version reads what the new one writes (a small forward and backward format test) |
| B-slo-error-budget | `BkSloErrorBudget` | A calculator for budget = 1 − objective, in time and in requests, and for series availability | 99.95 percent over a year allows 262.8 minutes and over 30 days 21.6 minutes (DR-009), exact in integers; budget left = budget − failure so far; a request that needs every part has the product of their availabilities, so the objective cannot be better than that product (sweep a chain of parts); the page's numbers all come out |
| B-tenant-isolation | `BkTenantIsolation` | Tenants with a rate cap each, cells assigned by hash, and per-tenant identities | Without a cap the loss = 1 − 1,000 ÷ 1,592 = 37.2 percent, with a cap of 20 a second the demand is 792 + 20 = 812 and the loss is 0 (DR-169), in a tick run with a per-tenant token bucket; a cell failure takes 1 ÷ k of the tenants, 10 percent for k = 10, within mean ± 6 standard deviations for seeded ids; a tenant's data is reachable only with that tenant's identity: every other pair refused, exhaustively over a small set |
| B-three-signals | `BkThreeSignals` | A metric store (points per series per minute), a log (one record per event), a trace (spans under one id) and a seeded incident | Metric size = series × points: 50 × 1,440 = 72,000 points a day whatever the traffic; log size = rate × bytes × 86,400 = 86.4 GB a day for 2,000 × 500 (DR-135), and doubling the traffic doubles the log and leaves the metric unchanged; a trace across machines has one span per hop under one id; in the seeded incident (a slow dependency) the metric flags the service, the trace names the dependency and the log gives the reason |

## Index

Add one row per class to `referee/INDEX-blocks.csv`: `block-id,class,,`. Then run `python3 -I tools/awsatlas.py referee`: it compiles every class, runs the ones listed and writes `checks` and `status` back. Never type those two columns. Never touch `referee/INDEX.csv`.

## Do not

Do not change a Rule, a number, a Fact or a Story on a page: only its Referee part (see `duet/BLOCK-REFEREES.md`). If the program shows a page is wrong, or a block cannot be decided by code, say so in `/tmp/unsure.txt` as that file describes.

## Done when

Every block above has a passing class or a line in `/tmp/unsure.txt` that says why not; `python3 -I tools/awsatlas.py check` prints `CHECK PASSED`. Push a checkpoint after every three classes (`finish BR9`, then `start BR9` again). Write `/tmp/unsure.txt` and run `finish BR9`.
