<!-- V2 · 2026-12-22 23:45 CST -->
# Job BR1: block referees for layer 1 (12 blocks)

**CLOSED on Tue 2026-12-22 at 23:46: the lead is writing these referees itself. Never start this seat.** The card stays as the lead's own spec.

ALLOW: referee/Bk*.java referee/INDEX-blocks.csv text/1-B-*.md

## Why

Four blocks (eviction and lifetime, consistent hashing, idempotent consumer, circuit breaker) have a referee: a Java program that plays the block's Rule against a model built another way, so that a wrong Rule or a wrong number fails a check. The other 86 have none. This job writes the twelve of layer 1. Layer 1 is the ground floor: its numbers are the ones every later page leans on.

Do not start before the refill on Tue 2026-12-22 at 13:00 CST (see `LEAD-ORDERS.md`).

## Read first

1. `duet/BLOCK-REFEREES.md`: how to write one, the same for every BR seat. Follow it exactly.
2. The four worked examples it names, in `referee/`.
3. For each block below, its page `text/1-B-<name>.md`: the Rule lines and "In numbers" are what the class must test. A number marked (page) below is quoted from the page; if it differs from the page, the page wins, and you say so in `/tmp/unsure.txt`.

## Do

One class per block, in this order. The "model" and the "must show" columns are a starting point: you may build a better model, but every number on the page must come out of it, and each class needs a broken variant or a second model so that a check can fail.

| block | class | model to build | what the program must show |
|---|---|---|---|
| B-sizing | `BkSizing` | A seeded population of users with action counts over a 24-hour day with a peak shape; compute the rates three ways | Average = users × actions ÷ 86,400 equals the mean of the log (exact, by cross-multiplying integers); the busiest second of the log is within the page's peak factor (derive the factor from the shape you built, never tune it); requests in flight = rate × seconds, by a tick run with a fixed service time (within mean + 6 standard deviations); stored per year = events × bytes × 365 against a day-by-day tally; DR-001 gives 2,314.81 |
| B-request-response | `BkRequestResponse` | A caller and a callee over a link with seeded loss; enumerate the four worlds (worked, request lost, ran but reply lost, still running) | All four worlds occur; the caller cannot tell three of them apart (silence); the round trip is never below d ÷ 100 ms for fibre at 200,000 km a second, for several d; a retry without a key repeats the work in the world where the reply was lost; a deadline turns "still running" into a decision |
| B-worker-pool | `BkWorkerPool` | A discrete-event queue: k workers, seeded arrivals, fixed and exponential service times | The least k that keeps the backlog bounded equals rate × time (400 for the page's numbers; DR-006: 100); the most the pool takes is workers ÷ time (2,000 and 1,600 a second); one server's mean time in the system tracks 1 ÷ (μ − λ): 10 times the service time at 90 percent busy, 100 times at 99 percent, within a derived tolerance over a long run; above capacity the backlog grows without bound |
| B-block-storage | `BkBlockStorage` | A disk model: time = access + n ÷ throughput; a seeded mix of read sizes | The formula equals the model for sizes from 1 KB to 1 GB; the cross-over size where throughput starts to dominate = access time × throughput; yearly storage 2,000,000 uploads × 3 MB × 365 = 2,190 TB (decimal), by a day-by-day tally; one disk is one failure domain: blocks on one disk are all lost together in a seeded run, copies on different disks survive one failure |
| B-object-storage | `BkObjectStorage` | A whole-object store (put, get, delete) as a map, with interleaved readers and writers | Changing an object is a new put under the same key; a reader sees the whole old or the whole new object, never a mix (all interleavings of a small schedule); expected loss = objects × (1 − durability): 0.1 object a year for 10,000,000,000 × 10⁻¹¹ by exact arithmetic, and a scaled Monte Carlo at a higher loss rate within mean ± 6 standard deviations; unreachable time = (1 − availability) × the year |
| B-record-store | `BkRecordStore` | A sorted array with an ordered page index of fan-out f, a hash index, and a plain scan | Page reads = ⌈log base f of n⌉ on a real built index at smaller n, and 4 for n = 100,000,000 and f = 100 by integer arithmetic (DR-102); a hash index finds a key in one step but a range "all keys between a and b" cannot be answered without a scan (show it); a scan reads up to n records |
| B-identity-permission | `BkIdentityPermission` | A policy evaluator: statements with allow or deny, action and resource patterns with wildcards | allowed = (some statement allows) AND NOT (any statement denies), over every combination of a small universe (exhaustive); a deny wins and the order of statements never matters (all permutations of six statements); patterns describe 50 × 200 × 1,000 = 10,000,000 combinations (DR-101) with a handful of lines; the same policy gives different answers for different holders of the badge |
| B-metered-bill | `BkMeteredBill` | A bill as the sum over lines of price × quantity, in integer cents | 0.10 × 730 × 12 = 876 and 0.09 × 5 × 1,000 × 30 = 13,500 dollars (DR-016, DR-017) exactly; the sum does not depend on the order of lines; the largest line is set by the shape of the design, not by the sticker price: two designs where the ranking of lines flips when only the quantities change |
| B-serialization-framing | `BkSerializationFraming` | A length-prefix framer and a delimiter framer; a stream reader fed byte chunks of random size | decode(encode(v)) = v for 100,000 seeded values, including the empty body and the largest body the header allows; the stream decodes correctly for every split point of a short stream and for random chunking; the reader keeps the leftover bytes for the next message; a delimiter framing without escaping breaks on a body that holds the delimiter (the broken variant); overhead 4 ÷ (4 + 200) = 1.96 percent; the largest body is 2³² − 1 bytes |
| B-resource-pool | `BkResourcePool` | A pool with a free list and a min-heap of free ids; a seeded log of requests and holding times | Items held at once = rate × holding time: 3,000 × 0.02 = 60 (DR-032), by a tick run (mean + 6 standard deviations); the min-heap hands out the smallest free id and agrees with a sorted-set model over a long seeded sequence (the shape of LC-1845 and LC-0379); rooms needed for a list of meetings = the largest overlap (LC-0253): a sweep equals brute force on random lists; an item is never handed out twice (broken variant: a pool that is not given back correctly) |
| B-thread-coordination | `BkThreadCoordination` | A model of two or three threads as lists of small steps; enumerate every interleaving (do not rely on real threads racing: a check must never be flaky) | Without a lock some interleavings lose an update, with a lock none does; two locks taken in different orders give a cycle in the wait-for graph (deadlock) in some interleaving, and never when every thread takes them in the same fixed order; with a serial share s the speed-up is at most 1 ÷ s: 2 times at s = 0.5 (DR-127), from a schedule of the work |
| B-content-dedup | `BkContentDedup` | A chunk store keyed by name = a hash of the bytes; files as lists of chunk names | Two files that share chunks share storage; the same bytes give the same name; a file is rebuilt exactly from its list of names; storage saved = 100 × (1 − 1 ÷ copies): 99.9999 percent for 1,000,000 identical files, by exact arithmetic, and on a scaled run; a weak hash (the broken variant: the first byte only) gives two chunks one name, and the file comes back wrong |

## Index

Add one row per class to `referee/INDEX-blocks.csv`: `block-id,class,,`. Then run `python3 -I tools/awsatlas.py referee`: it compiles every class, runs the ones listed and writes `checks` and `status` back. Never type those two columns. Never touch `referee/INDEX.csv`.

## Do not

Do not change a Rule, a number, a Fact or a Story on a page: only its Referee part (see `duet/BLOCK-REFEREES.md`). If the program shows a page is wrong, or a block cannot be decided by code, say so in `/tmp/unsure.txt` as that file describes.

## Done when

Every block above has a passing class or a line in `/tmp/unsure.txt` that says why not; `python3 -I tools/awsatlas.py check` prints `CHECK PASSED`. Push a checkpoint after every three classes (`finish BR1`, then `start BR1` again). Write `/tmp/unsure.txt` and run `finish BR1`.
