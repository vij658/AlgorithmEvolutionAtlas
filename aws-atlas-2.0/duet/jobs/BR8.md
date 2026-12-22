<!-- V2 · 2026-12-22 17:42 CST -->
# Job BR8: block referees for layer 7 (9 blocks)

**CLOSED on Tue 2026-12-22 at 17:43: the lead is writing these referees itself. Never start this seat.** The card stays as the lead's own spec.

ALLOW: referee/Bk*.java referee/INDEX-blocks.csv text/7-B-*.md

## Why

Four blocks have a referee (eviction and lifetime, consistent hashing, idempotent consumer, circuit breaker); the other 86 have none. A referee is a Java program that plays the block's Rule against a model built another way, so that a wrong Rule or a wrong number fails a check. This job writes the nine of layer 7 (agreement), where the Rules are claims about every possible run: so wherever a state space is small, enumerate all of it instead of sampling. `referee/D05Quorum.java` (the axiom referee for two majorities sharing a member) is the model for that style: read it first.

Do not start before the refill on Tue 2026-12-22 at 13:00 CST (see `LEAD-ORDERS.md`).

## Read first

1. `duet/BLOCK-REFEREES.md`: how to write one, the same for every BR seat. Follow it exactly.
2. The four worked examples it names, in `referee/`, and `referee/D05Quorum.java`.
3. For each block below, its page `text/7-B-<name>.md`: the Rule lines and "In numbers" are what the class must test. A number marked (page) below is quoted from the page; if it differs from the page, the page wins, and you say so in `/tmp/unsure.txt`.

## Do

One class per block, in this order. The "model" and the "must show" columns are a starting point: you may build a better model, but every number on the page must come out of it, and each class needs a broken variant or a second model so that a check can fail. The block `B-global-routing` has "none: cited" on its page today: your class replaces that, so edit the Referee part accordingly.

| block | class | model to build | what the program must show |
|---|---|---|---|
| B-atomic-commit | `BkAtomicCommit` | Two-phase commit: a coordinator and 2 or 3 stores, each vote yes or no, the coordinator crashing at every step | For every combination of votes and every crash point, no two stores end in different states (all committed or all aborted); a store that said yes never changes its mind; a coordinator that dies between the phases leaves the stores that said yes in doubt, holding locks (list those states); transactions in doubt = rate × window = 1,000 × 0.005 = 5 (page), by a tick run |
| B-conflict-resolution | `BkConflictResolution` | Two Regions writing one item, clocks that differ, the policies of the page (last writer wins, merge, keep both) | Last writer wins picks the earlier write when the writes are 50 ms apart and the clocks differ by 100 ms (enumerate the offsets); a counter changed by read, add one, write back loses an update (both read 10, both write 11, the item says 11 where 12 was meant); a merge that commutes (grow-only counter, set union) gives the same result in every order of six operations (all permutations); the chance of a conflict 1 − e^(−0.1 × 1) = 9.5 percent (page) against a seeded simulation within mean ± 6 standard deviations |
| B-global-routing | `BkGlobalRouting` | Health checks, caching resolvers with a TTL, a Region that fails at a chosen time; also a front door with fixed addresses | Time to move = detection + TTL: 3 × 10 + 60 = 90 s at worst (page): sweep the failure offset and show the range, as for `BkHealthCheck` in BR2; users keep the old answer up to the TTL; a front door with fixed addresses moves in about the detection time alone; the nearest healthy Region wins; round trip 2 × 16,000 ÷ 200,000 = 0.16 s (DR-114) |
| B-leader-election | `BkLeaderElection` | n voters, terms, one vote per voter per term, groups that split | The majority is ⌊n ÷ 2⌋ + 1 (3 of 5, 2 of 3, 4 of 7); over every assignment of one vote per voter per term, for n up to 5, two candidates never both reach a majority in the same term; failures tolerated = n − majority: 2 for five voters, 1 for four, 1 for three, and 2 for six (DR-156, DR-157); when a group splits, only a side with a majority can elect and the smaller side waits |
| B-lease-fencing | `BkLeaseFencing` | A lease with a rising token, a leader that pauses past its lease, a store that keeps the highest token seen | A leader that pauses 15 s on a 10 s lease wakes 5 s past it (DR-158) still holding token 41; the store has seen 42 and refuses every write it sends: 0 accepted; the variant that does not check tokens accepts them (the broken variant); tokens rise by one for each new lease; the pause is simulated in ticks, no real sleep |
| B-multi-region | `BkMultiRegion` | A home Region copying writes to a second Region with a lag; the home Region is lost at a chosen tick | Writes lost = rate × lag = 500 × 1 = 500 at worst (DR-159); show the whole range of the loss over the loss time and its mean; waiting for the other Region adds a round trip of 160 ms at 16,000 km to every write; two Regions both taking writes need `B-conflict-resolution` (a conflicting pair appears in the model) |
| B-quorum-store | `BkQuorumStore` | n copies, a write to w of them, a read from r, versions from a counter | Exhaustively, for n = 3, 4, 5 and every w and r, over every choice of write set and read set: the read always meets the newest write exactly when r + w > n; the page's cases for n = 3 (w = 2, r = 2 survives one lost copy; w = 3, r = 1 fast reads and writes that fail with one copy down; w = 1, r = 1 can read stale); the smallest read quorum n − w + 1 = 3 for n = 5, w = 3 (DR-012); a version taken from a clock instead of a counter returns an old value under skew (the broken variant) |
| B-replicated-log | `BkReplicatedLog` | A leader and followers, entries committed at a majority | An entry is committed when a majority has stored it; with 5 copies the commit time is the second-fastest follower's reply: replies of 2, 3, 4 and 40 ms commit at 3 ms and the 40 ms copy does not slow it (page); over every choice of storing majority and electing majority a new leader holds every committed entry (two majorities share a member, D05); a leader chosen without that rule can lose a committed entry (the broken variant) |
| B-saga | `BkSaga` | Steps t1 to tn with compensations c1 to cn, a failure at every step, every compensation run twice | If step k fails, running c(k−1) down to c1 returns the state to the start, for every k, even when each compensation is run twice (idempotent); the chance that five steps of 99 percent all succeed = 0.99⁵ = 0.951, so 4.9 percent need compensation, and 9.6 percent for ten steps (DR-160, DR-161): closed form against a seeded simulation within mean ± 6 standard deviations; a step that cannot be undone placed early leaves an unrecoverable state (the broken variant), placed last it cannot be followed by a failure |

## Index

Add one row per class to `referee/INDEX-blocks.csv`: `block-id,class,,`. Then run `python3 -I tools/awsatlas.py referee`: it compiles every class, runs the ones listed and writes `checks` and `status` back. Never type those two columns. Never touch `referee/INDEX.csv`.

## Do not

Do not change a Rule, a number, a Fact or a Story on a page: only its Referee part (see `duet/BLOCK-REFEREES.md`). If the program shows a page is wrong, or a block cannot be decided by code, say so in `/tmp/unsure.txt` as that file describes.

## Done when

Every block above has a passing class or a line in `/tmp/unsure.txt` that says why not; `python3 -I tools/awsatlas.py check` prints `CHECK PASSED`. Push a checkpoint after every three classes (`finish BR8`, then `start BR8` again). Write `/tmp/unsure.txt` and run `finish BR8`.
