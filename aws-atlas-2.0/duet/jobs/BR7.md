<!-- V2 · 2026-12-22 17:52 CST -->
# Job BR7: block referees for layer 6 (11 blocks)

**CLOSED on Tue 2026-12-22 at 17:53: the lead is writing these referees itself. Never start this seat.** The card stays as the lead's own spec.

ALLOW: referee/Bk*.java referee/INDEX-blocks.csv text/6-B-*.md

## Why

Four blocks have a referee (eviction and lifetime, consistent hashing, idempotent consumer, circuit breaker); the other 86 have none. A referee is a Java program that plays the block's Rule against a model built another way, so that a wrong Rule or a wrong number fails a check. This job writes the eleven other blocks of layer 6 (failure). `BkCircuitBreaker` is already there: read it first, because the timeout, the retry and the load-shedding blocks use the same tick model.

Do not start before the refill on Tue 2026-12-22 at 13:00 CST (see `LEAD-ORDERS.md`).

## Read first

1. `duet/BLOCK-REFEREES.md`: how to write one, the same for every BR seat. Follow it exactly.
2. The four worked examples it names, in `referee/`.
3. For each block below, its page `text/6-B-<name>.md`: the Rule lines and "In numbers" are what the class must test. A number marked (page) below is quoted from the page; if it differs from the page, the page wins, and you say so in `/tmp/unsure.txt`.

## Do

One class per block, in this order. The "model" and the "must show" columns are a starting point: you may build a better model, but every number on the page must come out of it, and each class needs a broken variant or a second model so that a check can fail. The blocks marked "none: cited" on their pages today (backup-restore, recovery-ladder, static-stability) have no program behind them yet: your class replaces that, so edit the Referee part accordingly.

| block | class | model to build | what the program must show |
|---|---|---|---|
| B-backup-restore | `BkBackupRestore` | A store with periodic backups, writes between them, a loss, a restore | The writes lost on a restore = rate × time since the last backup, at worst the whole interval (the recovery point); restoring gives exactly the data as of the backup, nothing newer; the restore time = size ÷ throughput (the page's 25,000 s: read its inputs); a backup that was never restored may be bad: a checksum written with the backup catches a corrupt copy, and without it only a restore finds out (the broken variant) |
| B-bulkhead | `BkBulkhead` | A shared pool of workers against separate pools per dependency, one dependency slow, in ticks | With one shared pool a slow dependency B takes every worker and calls to A fail too; with separate pools of 40 only B's pool fills, and the slow B costs one third of capacity (page: read its inputs); the broken variant is the shared pool |
| B-capacity-floor | `BkCapacityFloor` | A fleet of n machines in z zones with a load; fail each zone in turn | The least fleet that still serves the load after any one zone is lost is ⌈30,000 ÷ 500 ÷ (2 ÷ 3)⌉ = 90 (page), found by sweeping n and failing every zone; one machine fewer fails for some zone |
| B-cell | `BkCell` | Tenants assigned to cells by hash; one cell fails; one poisonous tenant | A failed cell takes 1 ÷ cells of the tenants (5 percent for 20 cells: read the page's inputs) in a seeded assignment, within mean ± 6 standard deviations; a tenant is in exactly one cell; a poison tenant's requests never reach another cell; moving one tenant changes only that tenant's cell |
| B-load-shedding | `BkLoadShedding` | A server with a capacity, a limit on requests in flight, arrivals above capacity, in ticks | Without a limit the backlog grows at the excess rate (30 a second for the page's numbers: read them), latency rises without bound and, once waits pass the callers' timeouts, goodput collapses; with a limit of in-flight requests (the page's 20) the excess is refused at once, accepted requests keep their latency and goodput stays at capacity; the broken variant has no limit |
| B-multi-az-service | `BkMultiAzService` | n machines over z zones, k needed; each machine and each zone up with a stated probability | Availability by enumerating every pattern of zone and machine states equals the page's figures (read them: for example 0.99989 and 0.923); after losing one zone (z − 1) ÷ z of the capacity remains, so utilisation must stay under that; seeded simulation agrees within mean ± 6 standard deviations |
| B-recovery-ladder | `BkRecoveryLadder` | The four rungs (backup and restore, pilot light, warm standby, both live) as parameters of recovery time, data lost and monthly cost taken from the page | Each rung recovers faster and costs more than the one before (monotone over the page's parameters); the cheapest rung that meets a stated recovery time and a stated data loss is chosen correctly over a grid of needs; the downtime allowances 525.6, 262.8 and 52.6 minutes a year (read which availabilities) come out; prices are the page's invented ones: say so in a comment |
| B-recovery-objectives | `BkRecoveryObjectives` | A calculator for recovery time and recovery point objectives against availability targets | (1 − availability) × 525,600 minutes for 99.9, 99.95 and 99.99 percent = 525.6, 262.8, 52.56 (exact, in integers); n incidents of x minutes fit a year if n × x ≤ the allowance; data lost = rate × gap; the page's numbers all come out |
| B-retry-jitter | `BkRetryJitter` | Clients retrying after failures with exponential backoff, with and without jitter, in ticks | Delays are base × 2^k up to a cap; tries multiply across layers: 3 tries at each of 3 layers send 3³ = 27 calls to the bottom one (page); 1,000 clients that fail together retry at the same instants without jitter (peak 1,000 in a second) and spread with jitter, peak under a bound you derive (compare `BkEvictionTtl`); a retry budget caps the extra load at its stated share |
| B-static-stability | `BkStaticStability` | A service that must create machines to recover against one that already runs spare capacity; the control plane that creates machines is down at the time of a zone loss | The first cannot recover during the outage, the second does, because it uses only what already runs; the spare capacity needed to lose one zone of z is the share (z − 1) ÷ z rule of the page; the two designs differ only in whether recovery needs a call to the control plane |
| B-timeout | `BkTimeout` | Calls to a slow dependency with and without a deadline, in ticks | Workers tied up = rate × timeout = 2,000 × 5 = 10,000 (page); a shorter timeout frees workers sooner; a timeout below the dependency's normal slow responses (say its 99th percentile) turns healthy calls into failures and retries: compute the share from a seeded latency distribution; a callee that keeps working after its caller gave up wastes capacity (show it with and without a propagated deadline) |

## Index

Add one row per class to `referee/INDEX-blocks.csv`: `block-id,class,,`. Then run `python3 -I tools/awsatlas.py referee`: it compiles every class, runs the ones listed and writes `checks` and `status` back. Never type those two columns. Never touch `referee/INDEX.csv`.

## Do not

Do not change a Rule, a number, a Fact or a Story on a page: only its Referee part (see `duet/BLOCK-REFEREES.md`). If the program shows a page is wrong, or a block cannot be decided by code, say so in `/tmp/unsure.txt` as that file describes.

## Done when

Every block above has a passing class or a line in `/tmp/unsure.txt` that says why not; `python3 -I tools/awsatlas.py check` prints `CHECK PASSED`. Push a checkpoint after every three classes (`finish BR7`, then `start BR7` again). Write `/tmp/unsure.txt` and run `finish BR7`.
